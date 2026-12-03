import type { AuthUser } from '../types/auth.types';

export const AUTH_TOKEN_STORAGE_KEY = 'alumigest_auth_token';
export const AUTH_USER_STORAGE_KEY = 'alumigest_auth_user';
export const AUTH_UNAUTHORIZED_EVENT = 'alumigest:auth-unauthorized';

export interface GetStoredTokenOptions {
  readonly notifyIfExpired?: boolean;
}

function safeGetItem(key: string): string | null {
  try {
    return localStorage.getItem(key);
  } catch {
    return null;
  }
}

function safeSetItem(key: string, value: string): void {
  try {
    localStorage.setItem(key, value);
  } catch {
    // Ignora falhas de persistência em ambientes com armazenamento restrito ou cheio
  }
}

function safeRemoveItem(key: string): void {
  try {
    localStorage.removeItem(key);
  } catch {
    // Ignora falhas de acesso ao armazenamento local
  }
}

function decodeBase64Url(segment: string): string {
  const base64 = segment.replaceAll('-', '+').replaceAll('_', '/');
  const paddingLength = (4 - (base64.length % 4)) % 4;
  const padded = `${base64}${'='.repeat(paddingLength)}`;
  return globalThis.atob(padded);
}

function extractTokenExpirationMs(token: string): number | null {
  const parts = token.split('.');
  if (parts.length !== 3) {
    return null;
  }
  try {
    const payloadJson = decodeBase64Url(parts[1]);
    const payload: unknown = JSON.parse(payloadJson);
    if (
      payload !== null &&
      typeof payload === 'object' &&
      'exp' in payload &&
      typeof payload.exp === 'number' &&
      Number.isFinite(payload.exp)
    ) {
      return payload.exp * 1000;
    }
    return null;
  } catch {
    return null;
  }
}

/**
 * Calcula o tempo restante em milissegundos até a expiração do token JWT pela claim `exp`.
 * Retorna `null` quando o token for opaco ou não possuir `exp` numérico finito.
 */
export function getTokenExpirationDelayMs(token: string): number | null {
  const expirationMs = extractTokenExpirationMs(token);
  if (expirationMs === null) {
    return null;
  }
  return expirationMs - Date.now();
}

/**
 * Verifica se um token JWT possui claim `exp` expirada.
 * Tokens opacos (sem 3 segmentos ou sem `exp`) são tratados como não expirados localmente,
 * delegando a validação definitiva ao backend.
 */
export function isTokenExpired(token: string): boolean {
  const expirationMs = extractTokenExpirationMs(token);
  return expirationMs !== null && expirationMs <= Date.now();
}

function isValidAuthUser(value: unknown): value is AuthUser {
  if (!value || typeof value !== 'object') {
    return false;
  }
  const candidate = value as Record<string, unknown>;
  return (
    typeof candidate.id === 'string' &&
    typeof candidate.name === 'string' &&
    typeof candidate.email === 'string'
  );
}

export function getStoredToken(options?: GetStoredTokenOptions): string | null {
  const token = safeGetItem(AUTH_TOKEN_STORAGE_KEY);
  if (!token?.trim()) {
    return null;
  }
  if (isTokenExpired(token)) {
    clearAuthSession();
    if (options?.notifyIfExpired) {
      notifyUnauthorized();
    }
    return null;
  }
  return token;
}

export function getStoredUser(): AuthUser | null {
  const raw = safeGetItem(AUTH_USER_STORAGE_KEY);
  if (!raw) {
    return null;
  }
  try {
    const parsed: unknown = JSON.parse(raw);
    if (!isValidAuthUser(parsed)) {
      safeRemoveItem(AUTH_USER_STORAGE_KEY);
      return null;
    }
    return parsed;
  } catch {
    safeRemoveItem(AUTH_USER_STORAGE_KEY);
    return null;
  }
}

export function saveAuthSession(token: string, user: AuthUser): void {
  safeSetItem(AUTH_TOKEN_STORAGE_KEY, token);
  safeSetItem(AUTH_USER_STORAGE_KEY, JSON.stringify(user));
}

export function clearAuthSession(): void {
  safeRemoveItem(AUTH_TOKEN_STORAGE_KEY);
  safeRemoveItem(AUTH_USER_STORAGE_KEY);
}

export function notifyUnauthorized(): void {
  if (typeof globalThis.dispatchEvent === 'function') {
    globalThis.dispatchEvent(new CustomEvent(AUTH_UNAUTHORIZED_EVENT));
  }
}

