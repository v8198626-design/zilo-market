import { useEffect, useMemo, useState } from 'react';
import { CarFront } from 'lucide-react';
import { apiAssetUrl, marketplaceApi, type CarImageResolution } from '../api';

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

type ImageState = {
  key: string;
  resolution: CarImageResolution;
  excluded: string[];
};

function silhouetteResolution(make: string, model: string, bodyType: string): CarImageResolution {
  const params = new URLSearchParams({ make, model });
  return {
    imageUrl: `/api/catalog/silhouettes/${encodeURIComponent(bodyType.toLowerCase())}?${params.toString()}`,
    imageSource: 'silhouette',
    bodyType,
    reason: 'Generated body-type silhouette.',
    attribution: null,
    licenseUrl: null,
  };
}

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
  const key = `${slug ?? ''}:${make ?? ''}:${model ?? ''}:${year ?? ''}:${imageUrl ?? ''}`;
  const [imageState, setImageState] = useState<ImageState | null>(null);
  const currentState = imageState?.key === key ? imageState : null;
  const fallback = useMemo(
    () => silhouetteResolution(make ?? '', model ?? '', bodyType ?? 'suv'),
    [bodyType, make, model],
  );
  const resolution = currentState?.resolution ?? (
    imageUrl
      ? { ...fallback, imageUrl, imageSource: imageSource ?? 'local' }
      : fallback
  );
  const [terminalFailure, setTerminalFailure] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    if (slug && !imageUrl) {
      void marketplaceApi.modelImage(slug).then((next) => {
        if (active) setImageState({ key, resolution: next, excluded: [] });
      }).catch(() => {
        if (active) setImageState({ key, resolution: fallback, excluded: [] });
      });
    }
    return () => {
      active = false;
    };
  }, [fallback, imageUrl, key, slug]);

  const handleImageError = async () => {
    if (resolution.imageSource === 'silhouette') {
      setTerminalFailure(key);
      return;
    }
    const excluded = [...(currentState?.excluded ?? []), resolution.imageUrl];
    if (slug) {
      try {
        const next = await marketplaceApi.modelImage(slug, excluded);
        setImageState({ key, resolution: next, excluded });
        return;
      } catch {
        setImageState({ key, resolution: fallback, excluded });
        return;
      }
    }
    setImageState({ key, resolution: fallback, excluded });
  };

  if (terminalFailure === key) {
    return (
      <div className={`car-image-fallback ${className}`} role="img" aria-label={alt}>
        <CarFront size={48} />
        <span>{[make, model].filter(Boolean).join(' ') || 'Car'}</span>
      </div>
    );
  }

  return (
    <div className="car-image-frame">
      <img
        className={`car-image ${className}`}
        src={apiAssetUrl(resolution.imageUrl)}
        alt={alt}
        loading="lazy"
        referrerPolicy="no-referrer"
        onError={() => void handleImageError()}
      />
      {(resolution.imageSource === 'fallback' || resolution.imageSource === 'silhouette') && (
        <span className="representative-image-label">Representative image</span>
      )}
    </div>
  );
}
