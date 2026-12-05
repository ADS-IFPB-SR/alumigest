import { api } from '@/lib/api';
import type { AuthUser, LoginRequest, LoginResponse } from '../types/auth.types';

/**
 * Cliente HTTP do módulo de autenticação JWT stateless.
 */
export const authApi = {
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    const { data } = await api.post<LoginResponse>('/auth/login', credentials);
    return data;
  },

  async getMe(signal?: AbortSignal): Promise<AuthUser> {
    const { data } = signal
      ? await api.get<AuthUser>('/auth/me', { signal })
      : await api.get<AuthUser>('/auth/me');
    return data;
  },
};

