import { createContext } from 'react';
import type { AuthResponse, User } from './api';

export type AuthContextValue = {
  user: User | null;
  token: string | null;
  loginWithResponse: (response: AuthResponse) => void;
  logout: () => void;
};

export const AuthContext = createContext<AuthContextValue | null>(null);
