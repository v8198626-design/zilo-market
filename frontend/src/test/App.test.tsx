import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { cleanup } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from '../App';
import { AuthProvider } from '../auth';

beforeEach(() => {
  localStorage.clear();
});

afterEach(cleanup);

describe('authentication pages', () => {
  it('validates a login form before submission', async () => {
    render(
      <MemoryRouter initialEntries={['/login']}>
        <AuthProvider><App /></AuthProvider>
      </MemoryRouter>,
    );
    await userEvent.click(screen.getByRole('button', { name: 'Log in' }));
    expect(await screen.findByRole('alert')).toHaveTextContent('Enter a valid email address');
  });

  it('renders protected routes behind authentication', () => {
    render(
      <MemoryRouter initialEntries={['/profile']}>
        <AuthProvider><App /></AuthProvider>
      </MemoryRouter>,
    );
    expect(screen.getByRole('heading', { name: 'Log in' })).toBeInTheDocument();
  });

  it('renders the EMI calculator route', () => {
    render(
      <MemoryRouter initialEntries={['/emi-calculator']}>
        <AuthProvider><App /></AuthProvider>
      </MemoryRouter>,
    );
    expect(screen.getByRole('heading', { name: 'EMI calculator' })).toBeInTheDocument();
  });
});
