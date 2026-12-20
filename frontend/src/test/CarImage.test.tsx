import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react';
import { CarImage } from '../components/CarImage';

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe('car image resolution UI', () => {
  it('cascades a failed image to the backend silhouette and labels representative art', async () => {
    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(JSON.stringify({
      imageUrl: '/api/catalog/silhouettes/suv?make=Honda&model=City',
      imageSource: 'silhouette',
      bodyType: 'suv',
      reason: 'Generated body-type silhouette.',
      attribution: null,
      licenseUrl: null,
    }), { status: 200, headers: { 'Content-Type': 'application/json' } }));
    render(
      <CarImage
        make="Honda"
        model="City"
        slug="city"
        imageUrl="https://licensed.example/city.png"
        imageSource="api"
        alt="Honda City"
      />,
    );

    fireEvent.error(screen.getByRole('img', { name: 'Honda City' }));

    const silhouette = await screen.findByRole('img', { name: 'Honda City' });
    await waitFor(() => expect(silhouette).toHaveAttribute(
      'src',
      'http://localhost:8081/api/catalog/silhouettes/suv?make=Honda&model=City',
    ));
    expect(screen.getByText('Representative image')).toBeInTheDocument();
    expect(fetchMock).toHaveBeenCalledWith(
      expect.stringContaining('/api/catalog/models/city/image?exclude='),
      expect.any(Object),
    );
  });

  it('shows a named fallback rather than an empty box if the final image fails', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue(new Response(JSON.stringify({
      imageUrl: '/api/catalog/silhouettes/suv?make=Honda&model=City',
      imageSource: 'silhouette',
      bodyType: 'suv',
      reason: 'Generated body-type silhouette.',
      attribution: null,
      licenseUrl: null,
    }), { status: 200, headers: { 'Content-Type': 'application/json' } }));
    render(
      <CarImage
        make="Honda"
        model="City"
        imageUrl="/api/catalog/silhouettes/suv?make=Honda&model=City"
        imageSource="silhouette"
        alt="Honda City"
      />,
    );

    fireEvent.error(screen.getByRole('img', { name: 'Honda City' }));

    expect(screen.getByText('Honda City')).toBeInTheDocument();
    expect(screen.queryByText('Image coming soon')).not.toBeInTheDocument();
  });
});
