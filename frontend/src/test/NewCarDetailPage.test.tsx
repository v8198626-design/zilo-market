import { afterEach, describe, expect, it, vi } from 'vitest';
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import { AuthProvider } from '../auth';

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

describe('new car detail page', () => {
  it('shows the car overview and filters its variant specifications', async () => {
    vi.spyOn(globalThis, 'fetch').mockImplementation(async (input) => {
      const url = String(input);
      if (url.includes('/api/catalog/models/fronx/variants')) {
        return new Response(JSON.stringify([{
          id: 11,
          name: 'Delta 1.2 MT',
          exShowroomPrice: 881000,
          fuelType: 'Petrol',
          transmission: 'Manual',
          engineCc: 1197,
          mileageKmpl: 21.79,
          seating: 5,
          powerBhp: 88,
          powerRpm: 6000,
          torqueNm: 113,
          torqueRpm: 4400,
          drivetrain: 'FWD',
          lengthMm: 3995,
          widthMm: 1765,
          heightMm: 1550,
          fuelTankL: 37,
        }]), { status: 200, headers: { 'Content-Type': 'application/json' } });
      }
      if (url.includes('/api/catalog/models/fronx')) {
        return new Response(JSON.stringify({
          id: 1,
          name: 'FRONX',
          slug: 'fronx',
          brand: { id: 1, name: 'Maruti Suzuki' },
          bodyType: 'SUV',
          imageUrl: '/api/catalog/silhouettes/suv?make=Maruti%20Suzuki&model=FRONX',
          imageSource: 'silhouette',
          category: 'Compact SUV',
          launchYear: 2026,
          isElectric: false,
          indicativeStartPrice: 787000,
          priceIsApprox: false,
        }), { status: 200, headers: { 'Content-Type': 'application/json' } });
      }
      return new Response(JSON.stringify({ query: { pages: {} } }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    render(
      <MemoryRouter initialEntries={['/new-cars/fronx']}>
        <AuthProvider><App /></AuthProvider>
      </MemoryRouter>,
    );

    expect(await screen.findByRole('heading', { name: 'Maruti Suzuki FRONX' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Variants and prices' })).toBeInTheDocument();
    expect(screen.getByText('Starts at ₹7,87,000')).toBeInTheDocument();
    expect(screen.getByText('Delta 1.2 MT')).toBeInTheDocument();

    await userEvent.click(screen.getByText('View full specifications'));
    expect(screen.getByText('3995 × 1765 × 1550 mm')).toBeInTheDocument();
  });
});
