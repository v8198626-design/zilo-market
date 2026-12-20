import { useEffect, useState } from 'react';
import { CarFront } from 'lucide-react';

type CarImageProps = {
  make?: string | null;
  model?: string | null;
  year?: number | string | null;
  className?: string;
  alt: string;
};

export function CarImage({ make, model, year, className = '', alt }: CarImageProps) {
  const [failed, setFailed] = useState(false);
  const [source, setSource] = useState<string | null>(null);

  useEffect(() => {
    let active = true;

    const lookup = async () => {
      if (!make || !model) {
        setFailed(true);
        return;
      }

      const query = `${make} ${model}`;
      const buildSearchParams = (search: string) => new URLSearchParams({
        action: 'query',
        generator: 'search',
        gsrsearch: search,
        gsrnamespace: '6',
        gsrlimit: '20',
        prop: 'imageinfo',
        iiprop: 'url',
        iiurlwidth: '800',
        iiurlheight: '520',
        format: 'json',
        origin: '*',
      });

      try {
        const response = await fetch(`https://commons.wikimedia.org/w/api.php?${buildSearchParams(query).toString()}`);
        if (!response.ok) throw new Error('Image search failed');
        const data = await response.json();
        const pages = data?.query?.pages ? Object.values(data.query.pages) as Array<{
          title?: string;
          imageinfo?: Array<{ thumburl?: string; url?: string }>;
        }> : [];

        const normalizedModel = model.toLowerCase().replace(/[^a-z0-9]/g, '');
        const outdoorTerms = [
          'road', 'street', 'outdoor', 'parking', 'driving', 'drive', 'race',
          'rally', 'track', 'highway', 'tarmac', 'offroad', 'snow', 'motorway',
        ];
        const showroomTerms = [
          'showroom', 'studio', 'museum', 'exhibition', 'salon', 'static',
          'press', 'car show', 'auto show', 'dealership',
        ];

        const candidates = pages.filter((page) => {
          const title = (page.title ?? '').toLowerCase();
          const normalizedTitle = title.replace(/[^a-z0-9]/g, '');
          const matchesModel = normalizedTitle.includes(normalizedModel);
          const matchesMake = title.includes(make.toLowerCase());
          const isOutdoor = outdoorTerms.some((term) => title.includes(term));
          return matchesModel && matchesMake && !isOutdoor;
        });

        const selected =
          candidates.find((page) => showroomTerms.some((term) => (page.title ?? '').toLowerCase().includes(term))) ??
          candidates[0];
        const imageUrl = selected?.imageinfo?.[0]?.thumburl ?? selected?.imageinfo?.[0]?.url;

        if (active) {
          if (imageUrl) setSource(imageUrl);
          else setFailed(true);
        }
      } catch {
        if (active) setFailed(true);
      }
    };

    void lookup();
    return () => {
      active = false;
    };
  }, [make, model, year]);

  if (!source && !failed) {
    return (
      <div className={`car-image-fallback ${className}`} role="img" aria-label={alt}>
        <span className="image-loading">Loading image...</span>
      </div>
    );
  }

  if (failed) {
    return (
      <div className={`car-image-fallback ${className}`} role="img" aria-label={alt}>
        <CarFront size={48} />
        <span>Image coming soon</span>
      </div>
    );
  }

  if (!source) return null;

  return (
    <img
      className={`car-image ${className}`}
      src={source}
      alt={alt}
      loading="lazy"
      referrerPolicy="no-referrer"
      onError={() => setFailed(true)}
    />
  );
}
