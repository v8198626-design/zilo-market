import { useMemo, useState } from 'react';
import { apiAssetUrl } from '../api';
import { getCarImageCandidates } from '../utils/carImage.js';

type CarImageProps = {
  make?: string | null;
  model?: string | null;
  slug?: string;
  year?: number | string | null;
  bodyType?: string | null;
  imageUrl?: string | null;
  imageSource?: string | null;
  className?: string;
  alt: string;
};

type ImageAttempt = {
  key: string;
  index: number;
};

export function CarImage({
  make,
  model,
  slug,
  year,
  bodyType,
  imageUrl,
  imageSource,
  className = '',
  alt,
}: CarImageProps) {
  const key = `${slug ?? ''}:${make ?? ''}:${model ?? ''}:${year ?? ''}:${imageUrl ?? ''}:${imageSource ?? ''}`;
  const candidates = useMemo(
    () => getCarImageCandidates(make, model, {
      bodyType,
      imageUrl,
      imageSource,
      apiKey: import.meta.env.VITE_CAR_IMAGE_KEY ?? '',
    }),
    [bodyType, imageSource, imageUrl, make, model],
  );
  const [attempt, setAttempt] = useState<ImageAttempt | null>(null);
  const attemptIndex = attempt?.key === key ? attempt.index : 0;
  const candidate = candidates[Math.min(attemptIndex, candidates.length - 1)];
  const source = candidate.source === 'public-local' ? candidate.url : apiAssetUrl(candidate.url);

  const handleImageError = () => {
    setAttempt({ key, index: Math.min(attemptIndex + 1, candidates.length - 1) });
  };

  return (
    <div className="car-image-frame">
      <img
        className={`car-image ${className} ${candidate.source === 'silhouette' ? 'car-image-silhouette' : ''}`}
        src={source}
        alt={alt}
        loading="lazy"
        referrerPolicy="no-referrer"
        onError={handleImageError}
      />
      {(candidate.representative || candidate.source === 'fallback' || candidate.source === 'silhouette') && (
        <span className="representative-image-label">Representative image</span>
      )}
    </div>
  );
}
