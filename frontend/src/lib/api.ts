import axios from 'axios';
import {
  clearAuthSession,
  getStoredToken,
  notifyUnauthorized,
} from '@/features/auth/services/authStorage';

function isLoginEndpoint(url?: string): boolean {
  return Boolean(url && /(?:^|\/)auth\/login\/?(?:\?|#|$)/.test(url));
}

function shouldInvalidateSessionOn401(
  status?: number,
  url?: string,
  headers?: unknown
): boolean {
  if (status !== 401 || isLoginEndpoint(url)) {
    return false;
  }
  const activeToken = getStoredToken();
  const sentAuthHeader = extractAuthorizationHeader(headers);
  if (activeToken && sentAuthHeader && sentAuthHeader !== `Bearer ${activeToken}`) {
    return false;
  }
  return true;
}

function extractAuthorizationHeader(headers: unknown): string | undefined {
  if (!headers || typeof headers !== 'object') {
    return undefined;
  }
  if ('get' in headers && typeof headers.get === 'function') {
    const value: unknown = headers.get('Authorization');
    if (typeof value === 'string') {
      return value;
    }
  }
  const record = headers as Record<string, unknown>;
  if (typeof record.Authorization === 'string') {
    return record.Authorization;
  }
  if (typeof record.authorization === 'string') {
    return record.authorization;
  }
  return undefined;
}

// Instância base do Axios apontando para a API do Backend Java
export const api = axios.create({
  baseURL: '/api/v1',
  headers: {
    'Content-Type': 'application/json',
  },
});

// Interceptor para injeção automática do token JWT Bearer
api.interceptors.request.use((config) => {
  if (!isLoginEndpoint(config.url) && !extractAuthorizationHeader(config.headers)) {
    const token = getStoredToken({ notifyIfExpired: true });
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
}, async (error) => {
  throw error;
});

// Interceptor para extrair o campo "data" do ApiResponse e tratar expiração/falha 401
api.interceptors.response.use(
  (response) => {
    // Preserva Blobs, ArrayBuffers e respostas binárias sem tentar desenvelopar
    if (response.data instanceof Blob || response.config.responseType === 'blob') {
      return response;
    }
    if (
      response.data &&
      typeof response.data === 'object' &&
      'data' in response.data &&
      response.data.data !== undefined
    ) {
      // O backend sempre envelopa a resposta em um ApiResponse { status, message, data }
      response.data = response.data.data;
    }
    return response;
  },
  async (error) => {
    const data = error.response?.data;
    if (data instanceof Blob || (data && typeof data.text === 'function')) {
      try {
        const text = await data.text();
        const json = JSON.parse(text);
        error.response.data = json;
        if (json.message && !error.message) {
          error.message = json.message;
        }
      } catch {
        // Fallback: mantém o Blob intacto se não for possível parsear como JSON
      }
    }

    if (
      shouldInvalidateSessionOn401(
        error?.response?.status,
        error?.config?.url,
        error?.config?.headers
      )
    ) {
      clearAuthSession();
      notifyUnauthorized();
    }

    throw error;
  }
);
