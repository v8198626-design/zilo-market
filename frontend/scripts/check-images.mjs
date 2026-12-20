import { existsSync, readFileSync } from 'node:fs';
import { writeFile } from 'node:fs/promises';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { getCarImageCandidates } from '../src/utils/carImage.js';

const frontendRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const repositoryRoot = path.resolve(frontendRoot, '..');
const envPath = path.join(frontendRoot, '.env');
const localEnv = existsSync(envPath)
  ? Object.fromEntries(readFileSync(envPath, 'utf8').split(/\r?\n/).flatMap((line) => {
    const match = line.match(/^\s*(?:export\s+)?([A-Z_][A-Z0-9_]*)\s*=\s*(.*?)\s*$/);
    if (!match) return [];
    return [[match[1], match[2].replace(/^(['"])(.*)\1$/, '$2')]];
  }))
  : {};
const apiBase = (process.env.VITE_API_BASE_URL ?? localEnv.VITE_API_BASE_URL ?? 'http://localhost:8081').replace(/\/+$/, '');
const apiKey = process.env.VITE_CAR_IMAGE_KEY ?? localEnv.VITE_CAR_IMAGE_KEY ?? '';
const pageSize = 100;

async function loadModels() {
  const models = [];
  for (let page = 0; ; page += 1) {
    const url = new URL('/api/catalog/models', apiBase);
    url.searchParams.set('page', String(page));
    url.searchParams.set('size', String(pageSize));
    const response = await fetch(url);
    if (!response.ok) throw new Error(`Catalog API returned ${response.status} for ${url}`);
    const result = await response.json();
    if (!Array.isArray(result.content)) throw new Error('Catalog API response did not contain a content array');
    models.push(...result.content);
    if (result.content.length < pageSize) return models;
  }
}

async function candidateWorks(candidate, make, model) {
  if (candidate.source === 'silhouette' || candidate.source === 'local' || candidate.source === 'fallback') {
    return true;
  }
  if (candidate.source === 'public-local') {
    const relativePath = candidate.url.replace(/^\/+/, '').split('/').join(path.sep);
    return existsSync(path.join(frontendRoot, 'public', relativePath));
  }
  try {
    const url = /^https?:\/\//i.test(candidate.url) ? candidate.url : new URL(candidate.url, apiBase).toString();
    const response = await fetch(url, { method: 'HEAD', signal: AbortSignal.timeout(8000) });
    const contentType = response.headers.get('content-type') ?? '';
    if (!response.ok) {
      console.warn(`${make} ${model}: ${candidate.source} returned HTTP ${response.status}`);
      return false;
    }
    return !contentType || contentType.toLowerCase().startsWith('image/');
  } catch (error) {
    console.warn(`${make} ${model}: ${candidate.source} check failed (${error instanceof Error ? error.message : String(error)})`);
    return false;
  }
}

function csvCell(value) {
  return `"${String(value ?? '').replaceAll('"', '""')}"`;
}

async function resolveModel(model) {
  const make = model.brand?.name ?? '';
  const name = model.name ?? 'Car';
  const candidates = getCarImageCandidates(make, name, {
    bodyType: model.bodyType,
    imageUrl: model.imageUrl,
    imageSource: model.imageSource,
    apiKey,
  });
  for (const candidate of candidates) {
    if (await candidateWorks(candidate, make, name)) return { model, candidate };
  }
  return { model, candidate: candidates.at(-1) };
}

async function main() {
  const models = await loadModels();
  const results = [];
  for (let start = 0; start < models.length; start += 8) {
    results.push(...await Promise.all(models.slice(start, start + 8).map(resolveModel)));
  }

  const counts = new Map();
  const missing = results.filter(({ candidate }) => candidate.source === 'silhouette');
  for (const { candidate } of results) {
    counts.set(candidate.source, (counts.get(candidate.source) ?? 0) + 1);
  }
  const header = 'make,model,body_type,years,reason';
  const rows = missing.map(({ model }) => [
    model.brand?.name ?? '',
    model.name ?? '',
    model.bodyType ?? '',
    model.launchYear ?? '',
    'No real image URL resolved; showing generated body-type silhouette.',
  ].map(csvCell).join(','));
  const reportPath = path.join(repositoryRoot, 'missing_real_images.csv');
  await writeFile(reportPath, `${header}\r\n${rows.join('\r\n')}${rows.length ? '\r\n' : ''}`, 'utf8');

  console.log(`Models checked: ${results.length}`);
  console.log(`Models with real photos: ${results.length - missing.length}`);
  console.log(`Models using silhouette: ${missing.length}`);
  console.log('Resolved sources:');
  for (const [source, count] of [...counts].sort(([left], [right]) => left.localeCompare(right))) {
    console.log(`  ${source}: ${count}`);
  }
  console.log(`Silhouette-only models: ${missing.map(({ model }) => `${model.brand?.name ?? ''} ${model.name ?? ''}`.trim()).join(', ') || 'none'}`);
  console.log(`CSV report: ${reportPath}`);
}

main().catch((error) => {
  console.error(`Image audit failed: ${error instanceof Error ? error.message : String(error)}`);
  process.exitCode = 1;
});
