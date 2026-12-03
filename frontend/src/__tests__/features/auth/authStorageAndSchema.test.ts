import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest';
import MockAdapter from 'axios-mock-adapter';
import { api } from '@/lib/api';
import { loginSchema } from '@/features/auth/schemas/authSchema';
import { authApi } from '@/features/auth/services/authApi';
import {
  AUTH_TOKEN_STORAGE_KEY,
  AUTH_UNAUTHORIZED_EVENT,
  AUTH_USER_STORAGE_KEY,
  clearAuthSession,
  getStoredToken,
  getStoredUser,
  getTokenExpirationDelayMs,
  isTokenExpired,
  saveAuthSession,
} from '@/features/auth/services/authStorage';

function encodeBase64UrlRaw(json: string): string {
  return btoa(json).replaceAll('+', '-').replaceAll('/', '_').replace(/=+$/, '');
}

function encodeBase64Url(value: unknown): string {
  return encodeBase64UrlRaw(JSON.stringify(value));
}

function createUnsignedJwtWithPayload(payloadObj: unknown): string {
  const header = encodeBase64Url({ alg: 'HS256', typ: 'JWT' });
  const payload = encodeBase64Url(payloadObj);
  return `${header}.${payload}.signature`;
}

function createUnsignedJwtWithExp(expSeconds: number): string {
  return createUnsignedJwtWithPayload({ sub: 'admin@alumigest.com', exp: expSeconds });
}

describe('Auth Schema, Storage e authApi (US-48.3)', () => {
  let mock: MockAdapter | null = null;

  beforeEach(() => {
    localStorage.clear();
    vi.restoreAllMocks();
  });

  afterEach(() => {
    mock?.restore();
    mock = null;
    vi.unstubAllGlobals();
    vi.restoreAllMocks();
  });

  describe('loginSchema', () => {
    it('deve validar e-mail e senha válidos aplicando trim no e-mail', () => {
      const result = loginSchema.safeParse({
        email: '  admin@alumigest.com  ',
        password: 'AlumiGest@2026',
      });

      expect(result.success).toBe(true);
      if (result.success) {
        expect(result.data.email).toBe('admin@alumigest.com');
      }
    });

    it('deve rejeitar e-mail vazio, inválido, acima de 150 caracteres e senha vazia/espaços', () => {
      const emptyResult = loginSchema.safeParse({ email: '', password: '' });
      expect(emptyResult.success).toBe(false);

      const blankPasswordResult = loginSchema.safeParse({
        email: 'admin@alumigest.com',
        password: '   ',
      });
      expect(blankPasswordResult.success).toBe(false);
      if (!blankPasswordResult.success) {
        expect(blankPasswordResult.error.issues[0]?.message).toBe('A senha é obrigatória');
      }

      const invalidEmailResult = loginSchema.safeParse({
        email: 'nao-e-email',
        password: '123',
      });
      expect(invalidEmailResult.success).toBe(false);

      const tooLongEmail = `${'a'.repeat(137)}@alumigest.com`;
      expect(tooLongEmail).toHaveLength(151);
      expect(
        loginSchema.safeParse({ email: tooLongEmail, password: '123' }).success
      ).toBe(false);

      const maxLenEmail = `${'a'.repeat(136)}@alumigest.com`;
      expect(maxLenEmail).toHaveLength(150);
      expect(
        loginSchema.safeParse({ email: maxLenEmail, password: '123' }).success
      ).toBe(true);
    });

    it('deve aceitar senha com exatamente 72 caracteres e rejeitar acima de 72', () => {
      expect(
        loginSchema.safeParse({
          email: 'admin@alumigest.com',
          password: 'a'.repeat(72),
        }).success
      ).toBe(true);

      const result = loginSchema.safeParse({
        email: 'admin@alumigest.com',
        password: 'a'.repeat(73),
      });
      expect(result.success).toBe(false);
    });
  });

  describe('authStorage', () => {
    it('deve salvar e recuperar token e usuário válidos', () => {
      const user = { id: 'u-1', name: 'Operador AlumiGest', email: 'admin@alumigest.com' };
      saveAuthSession('opaque-jwt-token', user);

      expect(getStoredToken()).toBe('opaque-jwt-token');
      expect(getStoredUser()).toEqual(user);

      clearAuthSession();
      expect(getStoredToken()).toBeNull();
      expect(getStoredUser()).toBeNull();
    });

    it('deve retornar null quando token armazenado contiver apenas espaços em branco', () => {
      localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, '   ');
      expect(getStoredToken()).toBeNull();
    });

    it('deve detectar token JWT expirado, limpar sessão e notificar apenas quando solicitado', () => {
      const expiredToken = createUnsignedJwtWithExp(Math.floor(Date.now() / 1000) - 60);
      const user = { id: 'u-1', name: 'Operador AlumiGest', email: 'admin@alumigest.com' };
      const unauthorizedListener = vi.fn();
      window.addEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);

      try {
        saveAuthSession(expiredToken, user);
        expect(isTokenExpired(expiredToken)).toBe(true);
        expect(getStoredToken()).toBeNull();
        expect(unauthorizedListener).not.toHaveBeenCalled();
        expect(localStorage.getItem(AUTH_TOKEN_STORAGE_KEY)).toBeNull();
        expect(localStorage.getItem(AUTH_USER_STORAGE_KEY)).toBeNull();

        saveAuthSession(expiredToken, user);
        expect(getStoredToken({ notifyIfExpired: true })).toBeNull();
        expect(unauthorizedListener).toHaveBeenCalledTimes(1);
      } finally {
        window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);
      }
    });

    it('deve aceitar JWT com expiração futura, sem exp ou com payload inválido sem lançar erro', () => {
      const validToken = createUnsignedJwtWithExp(Math.floor(Date.now() / 1000) + 3600);
      expect(isTokenExpired(validToken)).toBe(false);

      const delay = getTokenExpirationDelayMs(validToken);
      expect(delay).not.toBeNull();
      expect(delay as number).toBeGreaterThan(0);

      const withoutExp = createUnsignedJwtWithPayload({ sub: 'admin@alumigest.com' });
      const nonNumericExp = createUnsignedJwtWithPayload({ sub: 'admin', exp: 'nao-numero' });
      const nullPayload = createUnsignedJwtWithPayload(null);
      const invalidBase64 = 'header.!!!invalido!!!.signature';
      const nonJsonPayload = `header.${encodeBase64UrlRaw('nao-json')}.signature`;

      expect(isTokenExpired(withoutExp)).toBe(false);
      expect(isTokenExpired(nonNumericExp)).toBe(false);
      expect(isTokenExpired(nullPayload)).toBe(false);
      expect(isTokenExpired(invalidBase64)).toBe(false);
      expect(isTokenExpired(nonJsonPayload)).toBe(false);
      expect(getTokenExpirationDelayMs('opaque-token')).toBeNull();
      expect(getTokenExpirationDelayMs(withoutExp)).toBeNull();
    });

    it('deve limpar JSON corrompido, primitivos ou usuário fora do contrato sem lançar erro', () => {
      localStorage.setItem(AUTH_USER_STORAGE_KEY, '{invalido');
      expect(getStoredUser()).toBeNull();
      expect(localStorage.getItem(AUTH_USER_STORAGE_KEY)).toBeNull();

      localStorage.setItem(AUTH_USER_STORAGE_KEY, 'null');
      expect(getStoredUser()).toBeNull();
      expect(localStorage.getItem(AUTH_USER_STORAGE_KEY)).toBeNull();

      localStorage.setItem(AUTH_USER_STORAGE_KEY, '123');
      expect(getStoredUser()).toBeNull();
      expect(localStorage.getItem(AUTH_USER_STORAGE_KEY)).toBeNull();

      localStorage.setItem(
        AUTH_USER_STORAGE_KEY,
        JSON.stringify({ id: 123, name: 'Operador' })
      );
      expect(getStoredUser()).toBeNull();
      expect(localStorage.getItem(AUTH_USER_STORAGE_KEY)).toBeNull();
    });

    it('deve resistir a exceções de localStorage bloqueado (SecurityError)', () => {
      vi.stubGlobal('localStorage', {
        getItem: () => {
          throw new Error('SecurityError');
        },
        setItem: () => {
          throw new Error('QuotaExceededError');
        },
        removeItem: () => {
          throw new Error('SecurityError');
        },
        clear: () => {},
        length: 0,
        key: () => null,
      } as Storage);

      try {
        expect(() =>
          saveAuthSession('jwt', { id: 'u-1', name: 'Op', email: 'op@alumigest.com' })
        ).not.toThrow();
        expect(getStoredToken()).toBeNull();
        expect(getStoredUser()).toBeNull();
        expect(() => clearAuthSession()).not.toThrow();
      } finally {
        vi.unstubAllGlobals();
      }
    });
  });

  describe('authApi', () => {
    it('deve enviar payload em POST /auth/login, Bearer e AbortSignal em GET /auth/me', async () => {
      mock = new MockAdapter(api);
      const expectedResponse = {
        token: 'jwt-ok',
        tokenType: 'Bearer',
        expiresIn: 28800,
        user: { id: 'u-1', name: 'Operador AlumiGest', email: 'admin@alumigest.com' },
      };

      mock.onPost('/auth/login').reply((config) => {
        expect(JSON.parse(config.data as string)).toEqual({
          email: 'admin@alumigest.com',
          password: 'secret',
        });
        return [200, expectedResponse];
      });

      const controller = new AbortController();
      mock.onGet('/auth/me').reply((config) => {
        expect(config.headers?.Authorization).toBe('Bearer jwt-ok');
        expect(config.signal).toBe(controller.signal);
        return [200, expectedResponse.user];
      });

      const loginResult = await authApi.login({
        email: 'admin@alumigest.com',
        password: 'secret',
      });
      expect(loginResult).toEqual(expectedResponse);

      saveAuthSession(expectedResponse.token, expectedResponse.user);
      const meResult = await authApi.getMe(controller.signal);
      expect(meResult).toEqual(expectedResponse.user);
    });

    it('deve propagar erro HTTP quando /auth/login ou /auth/me falharem', async () => {
      mock = new MockAdapter(api);
      mock.onPost('/auth/login').reply(401, { message: 'E-mail ou senha inválidos' });
      mock.onGet('/auth/me').reply(401, { message: 'Token inválido' });

      await expect(
        authApi.login({ email: 'admin@alumigest.com', password: 'errada' })
      ).rejects.toMatchObject({
        response: { status: 401 },
      });

      await expect(authApi.getMe()).rejects.toMatchObject({
        response: { status: 401 },
      });
    });
  });
});

