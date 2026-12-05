import { createContext } from 'react';
import type { AuthUser, LoginRequest, LoginResponse } from '../types/auth.types';

export interface AuthContextValue {
  readonly user: AuthUser | null;
  readonly token: string | null;
  readonly isAuthenticated: boolean;
  readonly isLoading: boolean;
  readonly login: (credentials: LoginRequest) => Promise<LoginResponse>;
  readonly logout: () => void;
  readonly updateSessionToken: (token: string) => void;
}

export const AuthContext = createContext<AuthContextValue | null>(null);

