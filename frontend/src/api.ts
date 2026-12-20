export type User = {
  id: number;
  fullName: string;
  email: string;
  phone: string | null;
  roles: string[];
};

export type AuthResponse = {
  token: string;
  user: User;
};

export type CatalogVariant = {
  id: number;
  name: string;
  exShowroomPrice: number | null;
  fuelType: string;
  transmission: string;
  engineCc: number | null;
  mileageKmpl: number | null;
  seating: number | null;
  powerBhp: number | null;
  powerRpm: number | null;
  torqueNm: number | null;
  torqueRpm: number | null;
  drivetrain: string | null;
  lengthMm: number | null;
  widthMm: number | null;
  heightMm: number | null;
  fuelTankL: number | null;
};

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8081';

export type CarImageResolution = {
  imageUrl: string;
  imageSource: string;
  bodyType: string;
  reason: string | null;
  attribution: string | null;
  licenseUrl: string | null;
};

export function apiAssetUrl(path: string) {
  return /^https?:\/\//i.test(path) ? path : new URL(path, API_BASE).toString();
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = localStorage.getItem('wheelo_token');
  const headers = new Headers(options.headers);
  headers.set('Content-Type', 'application/json');
  if (token) headers.set('Authorization', `Bearer ${token}`);

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const body = await response.json().catch(() => ({ message: 'The server returned an unreadable response.' }));
  if (!response.ok) {
    if (response.status === 401) {
      localStorage.removeItem('wheelo_token');
      localStorage.removeItem('wheelo_user');
    }
    throw new Error(body.message ?? 'Request failed');
  }
  return body as T;
}

export const authApi = {
  register: (data: { fullName: string; email: string; phone: string; password: string }) =>
    request<AuthResponse>('/api/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  registerDealer: (data: Record<string, string>) =>
    request<AuthResponse>('/api/auth/dealer/register', { method: 'POST', body: JSON.stringify(data) }),
  login: (data: { email: string; password: string }) =>
    request<AuthResponse>('/api/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  me: () => request<User>('/api/auth/me'),
  logout: () => request<{ message: string }>('/api/auth/logout', { method: 'POST' }),
};

export const marketplaceApi = {
  brands: () => request<Array<{ id: number; name: string; slug: string }>>('/api/catalog/brands'),
  cities: () => request<Array<{ id: number; name: string; stateName: string }>>('/api/catalog/cities'),
  models: (brandId?: string, q?: string, size = 12) => {
    const params = new URLSearchParams({ size: String(size) });
    if (brandId) params.set('brandId', brandId);
    if (q) params.set('q', q);
    return request<{ content: Array<Record<string, unknown>> }>(`/api/catalog/models?${params.toString()}`);
  },
  modelImage: (slug: string, exclude: string[] = [], variant?: string) => {
    const params = new URLSearchParams();
    exclude.forEach((url) => params.append('exclude', url));
    if (variant) params.set('variant', variant);
    const encodedParams = params.toString();
    const query = encodedParams ? `?${encodedParams}` : '';
    return request<CarImageResolution>(`/api/catalog/models/${encodeURIComponent(slug)}/image${query}`);
  },
  model: (slug: string) => request<Record<string, unknown>>(`/api/catalog/models/${slug}`),
  modelVariants: (slug: string) => request<CatalogVariant[]>(`/api/catalog/models/${slug}/variants`),
  usedCars: (params = '') => request<{ content: Array<Record<string, unknown>> }>(`/api/used-cars${params}`),
  usedCar: (slug: string) => request<Record<string, unknown>>(`/api/used-cars/${slug}`),
  compare: (ids: number[]) => request<Array<Record<string, unknown>>>('/api/compare', { method: 'POST', body: JSON.stringify(ids) }),
  emi: (principal: number, annualRate: number, tenureMonths: number) =>
    request<Record<string, unknown>>('/api/emi/calculate', { method: 'POST', body: JSON.stringify({ principal, annualRate, tenureMonths }) }),
  generalLead: (data: Record<string, string>) =>
    request<Record<string, unknown>>('/api/leads/general', { method: 'POST', body: JSON.stringify(data) }),
  testDriveLead: (data: Record<string, string>) =>
    request<Record<string, unknown>>('/api/leads/test-drive', { method: 'POST', body: JSON.stringify(data) }),
  plans: () => request<Array<Record<string, unknown>>>('/api/plans'),
  aiChat: (message: string) => request<Record<string, unknown>>('/api/ai/chat', { method: 'POST', body: JSON.stringify({ message }) }),
  aiSuggestions: () => request<string[]>('/api/ai/suggestions'),
  dealerDashboard: () => request<Record<string, number>>('/api/dealer/dashboard'),
  dealerLeads: () => request<Array<Record<string, unknown>>>('/api/dealer/leads'),
  dealerTestDrives: () => request<Array<Record<string, unknown>>>('/api/dealer/test-drives'),
  dealerBookings: () => request<Array<Record<string, unknown>>>('/api/dealer/bookings'),
  adminUsers: () => request<Array<Record<string, unknown>>>('/api/admin/users'),
  adminDealers: () => request<Array<Record<string, unknown>>>('/api/admin/dealers'),
  adminLeads: () => request<Array<Record<string, unknown>>>('/api/admin/leads'),
  adminPayments: () => request<Array<Record<string, unknown>>>('/api/admin/payments'),
  adminAudit: () => request<Array<Record<string, unknown>>>('/api/admin/audit-log'),
  dealerSubscription: () => request<Record<string, unknown>>('/api/dealer/subscription'),
  assets360: () => request<Record<string, unknown>>('/api/assets/360'),
  voiceStatus: () => request<Record<string, unknown>>('/api/integrations/voice/status'),
  createUsedCar: (data: Record<string, unknown>) =>
    request<Record<string, unknown>>('/api/used-cars', { method: 'POST', body: JSON.stringify(data) }),
  updateUsedCar: (id: number, data: Record<string, unknown>) =>
    request<Record<string, unknown>>(`/api/used-cars/${id}`, { method: 'PUT', body: JSON.stringify(data) }),
  createWidget: (data: { name: string; theme: string }) =>
    request<Record<string, unknown>>('/api/widgets', { method: 'POST', body: JSON.stringify(data) }),
};
