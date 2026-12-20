import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { CarImage } from '../components/CarImage';
import { getCarImage, getCarImageCandidates, normalizeCarModel } from '../utils/carImage.js';

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe('car image resolution UI', () => {
  it('renders a built-in body-type silhouette when no real image resolves', () => {
    render(
      <CarImage
        make="Honda"
        model="City"
        bodyType="SEDAN"
        imageSource="silhouette"
        alt="Honda City"
      />,
    );

    const image = screen.getByRole('img', { name: 'Honda City' });
    expect(image)
      .toHaveAttribute('src', '/cars/honda-city.png');
    fireEvent.error(image);

    expect(screen.getByRole('img', { name: 'Honda City' }))
      .toHaveAttribute('src', expect.stringContaining('data:image/svg+xml'));
    expect(screen.getByText('Representative image')).toBeInTheDocument();
    expect(screen.queryByText('Image coming soon')).not.toBeInTheDocument();
  });

  it('uses the database image first and cascades to a built-in silhouette after failures', () => {
    render(
      <CarImage
        make="Honda"
        model="City"
        imageUrl="https://licensed.example/city.png"
        imageSource="override"
        alt="Honda City"
      />,
    );

    const image = screen.getByRole('img', { name: 'Honda City' });
    expect(image).toHaveAttribute('src', 'https://licensed.example/city.png');
    fireEvent.error(image);

    expect(screen.getByRole('img', { name: 'Honda City' })).toHaveAttribute('src', expect.stringContaining('/cars/honda-city.png'));
    fireEvent.error(screen.getByRole('img', { name: 'Honda City' }));
    expect(screen.getByRole('img', { name: 'Honda City' })).toHaveAttribute('src', expect.stringContaining('data:image/svg+xml'));
    expect(screen.getByText('Representative image')).toBeInTheDocument();
  });

  it('normalizes year tags and variants and builds ordered Imagin candidates', () => {
    expect(normalizeCarModel('Swift [2017-2019] ZXI')).toBe('swift');
    const candidates = getCarImageCandidates('Maruti Suzuki', 'Swift [2017-2019] ZXI', {
      apiKey: 'public-customer',
    });

    expect(candidates[0].url).toContain('make=maruti-suzuki');
    expect(candidates[0].url).toContain('modelFamily=swift');
    expect(candidates[1].source).toBe('imagin-model-only');
    expect(candidates[2].source).toBe('imagin-make');
    expect(candidates.at(-1)?.source).toBe('silhouette');
    expect(getCarImage('Honda', 'City', { imageUrl: '/licensed-city.png', imageSource: 'override' }))
      .toBe('/licensed-city.png');
  });
});
