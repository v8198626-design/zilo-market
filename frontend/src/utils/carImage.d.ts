export type CarImageCandidate = {
  url: string;
  source: string;
  representative: boolean;
};

export type CarImageOptions = {
  bodyType?: string | null;
  imageUrl?: string | null;
  imageSource?: string | null;
  apiKey?: string;
};

export function normalizeCarModel(value: string | null | undefined): string;
export function getCarImageCandidates(
  make: string | null | undefined,
  model: string | null | undefined,
  options?: CarImageOptions,
): CarImageCandidate[];
export function getCarImage(
  make: string | null | undefined,
  model: string | null | undefined,
  options?: CarImageOptions,
): string;
