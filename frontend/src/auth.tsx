import { useMemo, useState, type ReactNode } from 'react';
import type { User } from './api';
import { AuthContext, type AuthContextValue } from './auth-context';

function storedUser(): User | null {
  const value = localStorage.getItem('cardekho_user');
  if (!value) return null;
  try {
    return JSON.parse(value) as User;
  } catch {
    localStorage.removeItem('cardekho_user');
    return null;
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(storedUser);
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('cardekho_token'));

  const value = useMemo<AuthContextValue>(() => ({
    user,
    token,
    loginWithResponse: (response) => {
      localStorage.setItem('cardekho_token', response.token);
      localStorage.setItem('cardekho_user', JSON.stringify(response.user));
      setToken(response.token);
      setUser(response.user);
    },
    logout: () => {
      localStorage.removeItem('cardekho_token');
      localStorage.removeItem('cardekho_user');
      setToken(null);
      setUser(null);
    },
  }), [user, token]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

