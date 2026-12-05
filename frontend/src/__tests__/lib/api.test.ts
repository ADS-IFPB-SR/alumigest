import { describe, it, expect, beforeAll, afterEach, afterAll, vi } from 'vitest';
import MockAdapter from 'axios-mock-adapter';
import { api } from '../../lib/api';
import {
  AUTH_UNAUTHORIZED_EVENT,
  clearAuthSession,
  getStoredToken,
  saveAuthSession,
} from '../../features/auth/services/authStorage';

function createExpiredJwt(): string {
  const encode = (value: object) =>
    btoa(JSON.stringify(value)).replaceAll('+', '-').replaceAll('/', '_').replace(/=+$/, '');
  return `${encode({ alg: 'HS256', typ: 'JWT' })}.${encode({ exp: 1_000_000 })}.sig`;
}

describe('Axios api Instance and Interceptors', () => {
  let mock: MockAdapter;

  beforeAll(() => {
    mock = new MockAdapter(api);
  });

  afterEach(() => {
    mock.reset();
    clearAuthSession();
  });

  afterAll(() => {
    mock.restore();
  });

  it('deve possuir baseURL configurado para /api/v1', () => {
    expect(api.defaults.baseURL).toBe('/api/v1');
    expect(api.defaults.headers['Content-Type']).toBe('application/json');
  });

  describe('Response Interceptor - Desenvelopamento de ApiResponse', () => {
    it('deve desenvelopar response.data quando contiver wrapper data', async () => {
      const responsePayload = {
        status: 'SUCCESS',
        message: 'OK',
        data: { id: 'item-1', name: 'Alumínio' },
      };

      mock.onGet('/items').reply(200, responsePayload);

      const response = await api.get('/items');
      expect(response.data).toEqual({ id: 'item-1', name: 'Alumínio' });
    });

    it('não deve desenvelopar quando responseType for blob', async () => {
      const mockBlob = new Blob(['pdf-content'], { type: 'application/pdf' });
      mock.onGet('/pdf').reply(200, mockBlob);

      const response = await api.get('/pdf', { responseType: 'blob' });
      expect(response.data).toBe(mockBlob);
    });

    it('não deve alterar response quando data não possuir wrapper', async () => {
      const plainPayload = { count: 42 };
      mock.onGet('/count').reply(200, plainPayload);

      const response = await api.get('/count');
      expect(response.data).toEqual({ count: 42 });
    });

    it('deve extrair a mensagem JSON de um erro retornado encapsulado como Blob', async () => {
      const errorPayload = { message: 'Orçamento cancelado. Operação não permitida.' };
      const blob = new Blob([JSON.stringify(errorPayload)], { type: 'application/json' });
      
      mock.onGet('/pdf/tecnico').reply(422, blob);

      const request = api.get('/pdf/tecnico', { responseType: 'blob' });

      await expect(request).rejects.toMatchObject({
        response: {
          data: { message: 'Orçamento cancelado. Operação não permitida.' },
        },
      });
    });

    it('deve extrair o JSON de erro mesmo quando o Blob tiver type vazio ou octet-stream (BUG-485)', async () => {
      const errorPayload = {
        status: 422,
        message: 'A ordem de serviço não possui itens válidos para emissão de etiquetas.',
      };
      // Simula navegador onde o MIME type do Blob é vazio ou genérico
      const blob = new Blob([JSON.stringify(errorPayload)], { type: '' });

      mock.onGet('/orders/order-123/labels-pdf').reply(422, blob);

      const request = api.get('/orders/order-123/labels-pdf', { responseType: 'blob' });

      await expect(request).rejects.toMatchObject({
        response: {
          data: {
            status: 422,
            message: 'A ordem de serviço não possui itens válidos para emissão de etiquetas.',
          },
        },
      });
    });

    it('deve preencher error.message a partir do JSON do Blob quando error.message vier vazio', async () => {
      const responseManager = api.interceptors.response as unknown as {
        handlers?: Array<{ rejected?: (err: unknown) => Promise<never> }>;
      };
      const rejectedHandler = responseManager.handlers?.[0]?.rejected;
      expect(rejectedHandler).toBeDefined();

      const blob = new Blob([JSON.stringify({ message: 'Erro extraído do Blob' })], {
        type: 'application/json',
      });
      const fakeError = {
        message: '',
        response: { status: 422, data: blob },
      };

      await expect(rejectedHandler!(fakeError)).rejects.toMatchObject({
        message: 'Erro extraído do Blob',
        response: { data: { message: 'Erro extraído do Blob' } },
      });
    });

    it('deve manter o Blob intacto se o payload não for um JSON válido', async () => {
      const blob = new Blob(['%PDF-1.4... arquivo corrompido'], { type: 'application/pdf' });
      mock.onGet('/pdf/tecnico').reply(500, blob);

      const request = api.get('/pdf/tecnico', { responseType: 'blob' });

      await expect(request).rejects.toMatchObject({
        response: {
          data: expect.any(Blob),
        },
      });
    });
  });

  describe('Request Interceptor', () => {
    it('deve repassar o config sem Authorization quando não houver token salvo', async () => {
      mock.onGet('/test').reply((config) => {
        expect(config).toBeDefined();
        expect(config.headers?.Authorization).toBeUndefined();
        return [200, { success: true }];
      });

      const response = await api.get('/test');
      expect(response.data).toEqual({ success: true });
    });

    it('deve injetar Authorization Bearer quando houver token válido no localStorage', async () => {
      saveAuthSession('jwt-token-valido', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });

      mock.onGet('/budgets').reply((config) => {
        expect(config.headers?.Authorization).toBe('Bearer jwt-token-valido');
        return [200, { ok: true }];
      });

      const response = await api.get('/budgets');
      expect(response.data).toEqual({ ok: true });
    });

    it('deve preservar Authorization manual quando já informado na requisição', async () => {
      saveAuthSession('jwt-padrao', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });

      mock.onGet('/budgets').reply((config) => {
        expect(config.headers?.Authorization).toBe('Bearer custom-token');
        return [200, { ok: true }];
      });

      const response = await api.get('/budgets', {
        headers: { Authorization: 'Bearer custom-token' },
      });
      expect(response.data).toEqual({ ok: true });
    });

    it('deve limpar sessão e notificar unauthorized se o token estiver expirado ao enviar requisição', async () => {
      saveAuthSession(createExpiredJwt(), {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });
      const unauthorizedListener = vi.fn();
      window.addEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);

      try {
        mock.onGet('/budgets').reply((config) => {
          expect(config.headers?.Authorization).toBeUndefined();
          return [200, { ok: true }];
        });

        await api.get('/budgets');
        expect(getStoredToken()).toBeNull();
        expect(unauthorizedListener).toHaveBeenCalledTimes(1);
      } finally {
        window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);
      }
    });

    it('não deve injetar Authorization Bearer na chamada de login (com ou sem barra inicial)', async () => {
      saveAuthSession('token-antigo', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });

      mock.onPost('/auth/login').reply((config) => {
        expect(config.headers?.Authorization).toBeUndefined();
        return [200, { token: 'novo-token' }];
      });
      mock.onPost('auth/login').reply((config) => {
        expect(config.headers?.Authorization).toBeUndefined();
        return [200, { token: 'novo-token-relativo' }];
      });

      await api.post('/auth/login', { email: 'admin@alumigest.com', password: '123' });
      await api.post('auth/login', { email: 'admin@alumigest.com', password: '123' });
    });

    it('deve propagar erro no handler de rejeição do request interceptor', async () => {
      const requestManager = api.interceptors.request as unknown as {
        handlers?: Array<{ rejected?: (err: unknown) => Promise<never> }>;
      };
      const rejectedHandler = requestManager.handlers?.[0]?.rejected;
      expect(rejectedHandler).toBeDefined();

      const requestError = new Error('Falha ao montar requisição');
      await expect(rejectedHandler!(requestError)).rejects.toThrow('Falha ao montar requisição');
    });
  });

  describe('Response Interceptor - Tratamento de HTTP 401 e Erros (US-48.3)', () => {
    it('deve limpar sessão e notificar evento unauthorized ao receber 401 em rota privada', async () => {
      saveAuthSession('jwt-expirado', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });
      const unauthorizedListener = vi.fn();
      window.addEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);

      try {
        mock.onGet('/orders').reply(401, { message: 'Token JWT inválido ou expirado.' });

        await expect(api.get('/orders')).rejects.toMatchObject({
          response: { status: 401 },
        });

        expect(getStoredToken()).toBeNull();
        expect(unauthorizedListener).toHaveBeenCalledTimes(1);
      } finally {
        window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);
      }
    });

    it('não deve invalidar nova sessão quando 401 vier de requisição antiga com outro token (race condition)', async () => {
      saveAuthSession('TOKEN_B_NOVO', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });
      const unauthorizedListener = vi.fn();
      window.addEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);

      try {
        mock.onGet('/orders').reply(401, { message: 'Token antigo expirado' });

        await expect(
          api.get('/orders', { headers: { Authorization: 'Bearer TOKEN_A_ANTIGO' } })
        ).rejects.toMatchObject({
          response: { status: 401 },
        });

        expect(getStoredToken()).toBe('TOKEN_B_NOVO');
        expect(unauthorizedListener).not.toHaveBeenCalled();
      } finally {
        window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);
      }
    });

    it('não deve limpar sessão nem disparar unauthorized quando 401 vier de /auth/login', async () => {
      saveAuthSession('token-existente', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });
      const unauthorizedListener = vi.fn();
      window.addEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);

      try {
        mock.onPost('/auth/login').reply(401, { message: 'E-mail ou senha inválidos' });

        await expect(
          api.post('/auth/login', { email: 'admin@alumigest.com', password: 'errada' })
        ).rejects.toMatchObject({
          response: { status: 401 },
        });

        expect(getStoredToken()).toBe('token-existente');
        expect(unauthorizedListener).not.toHaveBeenCalled();
      } finally {
        window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);
      }
    });

    it('não deve limpar sessão nem disparar unauthorized em HTTP 403 ou erro de rede', async () => {
      saveAuthSession('token-ativo', {
        id: 'u-1',
        name: 'Operador',
        email: 'admin@alumigest.com',
      });
      const unauthorizedListener = vi.fn();
      window.addEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);

      try {
        mock.onGet('/orders').reply(403, { message: 'Acesso negado' });
        await expect(api.get('/orders')).rejects.toMatchObject({
          response: { status: 403 },
        });

        mock.onGet('/budgets').networkError();
        await expect(api.get('/budgets')).rejects.toBeDefined();

        expect(getStoredToken()).toBe('token-ativo');
        expect(unauthorizedListener).not.toHaveBeenCalled();
      } finally {
        window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, unauthorizedListener);
      }
    });
  });
});
