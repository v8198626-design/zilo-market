const variantSuffix = /\s+(?:LXI|VXI|ZXI|EXI|SXI|GT|GTX|GTI|TDI|TSI|MPI|AT|AMT|DCT|CVT|EV|PLUS|PREMIUM|SPORT|SPORTS|EDITION)\b.*$/i;

const silhouettes = {
  hatchback: 'M105 240 Q125 180 190 160 H330 Q368 160 402 198 L455 210 Q493 220 510 249 V286 H86 V258 Q86 246 105 240Z',
  sedan: 'M82 242 Q100 210 168 197 L245 148 H360 Q397 152 430 200 L486 213 Q516 222 526 250 V286 H74 V256 Q74 246 82 242Z',
  suv: 'M76 236 V180 Q78 158 112 154 H362 Q393 154 422 194 L490 211 Q523 221 532 251 V286 H68 V250Z',
  muv: 'M75 238 V155 Q75 143 96 143 H365 Q396 144 420 190 L490 211 Q523 221 532 251 V286 H68 V251Z',
  coupe: 'M95 240 Q112 197 187 181 L275 136 H370 Q406 141 440 201 L495 214 Q520 222 528 250 V286 H78 V255 Q78 245 95 240Z',
  supercar: 'M78 246 Q120 220 198 211 L290 179 H394 Q424 182 456 211 L511 222 Q531 229 536 253 V286 H67 V258 Q67 250 78 246Z',
};

function slug(value) {
  return String(value ?? '')
    .normalize('NFKD')
    .replace(/\p{Diacritic}/gu, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-|-$/g, '');
}

export function normalizeCarModel(value) {
  return String(value ?? '')
    .normalize('NFKD')
    .replace(/\p{Diacritic}/gu, '')
    .replace(/\s*\[\s*\d{4}(?:\s*-\s*\d{4})?\s*\]/g, '')
    .replace(variantSuffix, '')
    .replace(/\s+/g, ' ')
    .trim()
    .toLowerCase();
}

function bodyTypeKey(value) {
  const type = String(value ?? '').toLowerCase();
  if (/supercar|hypercar/.test(type)) return 'supercar';
  if (/coupe|sports car/.test(type)) return 'coupe';
  if (/hatch/.test(type)) return 'hatchback';
  if (/muv|mpv|minivan|van/.test(type)) return 'muv';
  if (/sedan|saloon/.test(type)) return 'sedan';
  return 'suv';
}

function escapeXml(value) {
  return String(value ?? '').replace(/[<>&'"]/g, (character) => ({
    '<': '&lt;',
    '>': '&gt;',
    '&': '&amp;',
    "'": '&apos;',
    '"': '&quot;',
  })[character]);
}

function silhouetteUrl(make, model, bodyType) {
  const path = silhouettes[bodyTypeKey(bodyType)];
  const label = escapeXml([make, model].filter(Boolean).join(' ') || 'Car');
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 360"><ellipse cx="310" cy="292" rx="220" ry="15" fill="#192336" opacity=".16"/><path d="${path}" fill="#536176" stroke="#293548" stroke-width="8" stroke-linejoin="round"/><path d="M170 202l76-45h106q23 2 47 45z" fill="#dce6f2" stroke="#293548" stroke-width="7" stroke-linejoin="round"/><circle cx="175" cy="278" r="37" fill="#202c3d"/><circle cx="175" cy="278" r="17" fill="#d2dae5"/><circle cx="430" cy="278" r="37" fill="#202c3d"/><circle cx="430" cy="278" r="17" fill="#d2dae5"/><text x="320" y="344" text-anchor="middle" fill="#293548" font-family="Arial,sans-serif" font-size="21" font-weight="700">${label}</text></svg>`;
  return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
}

function imaginUrl(customer, make, model) {
  const url = new URL('https://cdn.imagin.studio/getimage');
  url.searchParams.set('customer', customer);
  if (make) url.searchParams.set('make', make);
  if (model) url.searchParams.set('modelFamily', model);
  url.searchParams.set('angle', '23');
  url.searchParams.set('zoomType', 'fullscreen');
  return url.toString();
}

export function getCarImageCandidates(make, model, options = {}) {
  const {
    bodyType = 'suv',
    imageUrl = null,
    imageSource = null,
    apiKey = '',
  } = options;
  const candidates = [];
  const seen = new Set();
  const add = (url, source, representative = false) => {
    if (url && !seen.has(url)) {
      candidates.push({ url, source, representative });
      seen.add(url);
    }
  };
  const normalizedMake = slug(make);
  const normalizedModel = slug(normalizeCarModel(model));
  const makeForApi = normalizedMake;
  const modelForApi = normalizeCarModel(model);

  if (imageUrl && (imageSource === 'override' || imageSource === 'database' || !imageSource)) {
    add(imageUrl, 'database');
  }
  if (imageUrl && imageSource === 'api') {
    add(imageUrl, 'api');
  }

  if (apiKey.trim()) {
    add(imaginUrl(apiKey.trim(), makeForApi, modelForApi), 'imagin-model');
    add(imaginUrl(apiKey.trim(), null, modelForApi), 'imagin-model-only', true);
    add(imaginUrl(apiKey.trim(), makeForApi, null), 'imagin-make', true);
  }

  if (imageUrl && imageSource === 'local') add(imageUrl, 'local');
  if (imageUrl && imageSource === 'fallback') add(imageUrl, 'fallback', true);
  if (normalizedMake && normalizedModel) {
    add(`/cars/${normalizedMake}-${normalizedModel}.png`, 'public-local');
  }
  add(silhouetteUrl(make, model, bodyType), 'silhouette', true);
  return candidates;
}

export function getCarImage(make, model, options = {}) {
  return getCarImageCandidates(make, model, options)[0].url;
}
