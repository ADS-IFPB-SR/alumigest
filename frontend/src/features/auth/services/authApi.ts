import { api } from '@/lib/api';
import type {
  AuthUser,
  ChangePasswordRequest,
  ChangePasswordResponse,
  LoginRequest,
  LoginResponse,
} from '../types/auth.types';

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

  async changePassword(payload: ChangePasswordRequest): Promise<ChangePasswordResponse> {
    const { data } = await api.put<ChangePasswordResponse>('/auth/password', payload);
    return data;
  },
};

