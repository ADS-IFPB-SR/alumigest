import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest';
import { render, screen, waitFor, act, fireEvent } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { MemoryRouter } from 'react-router-dom';
import { AuthProvider } from '@/features/auth/context/AuthContext';
import { useAuth } from '@/features/auth/hooks/useAuth';
import { authApi } from '@/features/auth/services/authApi';
import {
  AUTH_TOKEN_STORAGE_KEY,
  AUTH_UNAUTHORIZED_EVENT,
  getStoredToken,
  getStoredUser,
  saveAuthSession,
} from '@/features/auth/services/authStorage';

vi.mock('@/features/auth/services/authApi', () => ({
  authApi: {
    login: vi.fn(),
    getMe: vi.fn(),
  },
}));

function encodeBase64Url(value: object): string {
  return btoa(JSON.stringify(value))
    .replaceAll('+', '-')
    .replaceAll('/', '_')
    .replace(/=+$/, '');
}

function createJwtWithExp(expSeconds: number): string {
  const header = encodeBase64Url({ alg: 'HS256', typ: 'JWT' });
  const payload = encodeBase64Url({ sub: 'admin@alumigest.com', exp: expSeconds });
  return `${header}.${payload}.signature`;
}

function AuthProbe() {
  const { user, isAuthenticated, isLoading, login, logout } = useAuth();
  return (
    <div>
      <span data-testid="auth-status">{isAuthenticated ? 'auth' : 'anon'}</span>
      <span data-testid="auth-loading">{isLoading ? 'loading' : 'ready'}</span>
      <span data-testid="auth-user">{user?.name ?? 'none'}</span>
      <button
        type="button"
        onClick={() => {
          void login({ email: 'admin@alumigest.com', password: 'ok' }).catch(() => {});
        }}
      >
        Fazer Login
      </button>
      <button type="button" onClick={logout}>
        Fazer Logout
      </button>
    </div>
  );
}

function renderAuthProbe(queryClient: QueryClient) {
  return render(
    <QueryClientProvider client={queryClient}>
      <MemoryRouter>
        <AuthProvider>
          <AuthProbe />
        </AuthProvider>
      </MemoryRouter>
    </QueryClientProvider>
  );
}

describe('AuthContext & useAuth (US-48.3)', () => {
  beforeEach(() => {
    localStorage.clear();
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.useRealTimers();
    vi.restoreAllMocks();
  });

  it('deve lançar erro quando useAuth for chamado fora do AuthProvider', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    expect(() => render(<AuthProbe />)).toThrow(
      'useAuth deve ser utilizado dentro de um AuthProvider.'
    );
    consoleSpy.mockRestore();
  });

  it('deve hidratar usuário via GET /auth/me quando houver apenas token salvo', async () => {
    localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, 'token-somente');
    vi.mocked(authApi.getMe).mockResolvedValueOnce({
      id: 'u-1',
      name: 'Operador AlumiGest',
      email: 'admin@alumigest.com',
    });

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');
    });

    expect(authApi.getMe).toHaveBeenCalledWith(expect.any(AbortSignal));
    expect(screen.getByTestId('auth-user')).toHaveTextContent('Operador AlumiGest');
    expect(getStoredUser()?.email).toBe('admin@alumigest.com');
  });

  it('deve abortar verificação /auth/me ao desmontar e ignorar rejeição após cancelamento', async () => {
    localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, 'token-em-voo');
    let capturedSignal: AbortSignal | undefined;
    let rejectMe!: (reason?: unknown) => void;
    vi.mocked(authApi.getMe).mockImplementationOnce((signal) => {
      capturedSignal = signal;
      return new Promise((_, reject) => {
        rejectMe = reject;
      });
    });

    const queryClient = new QueryClient();
    const { unmount } = renderAuthProbe(queryClient);

    expect(capturedSignal).toBeDefined();
    expect(capturedSignal?.aborted).toBe(false);

    unmount();
    expect(capturedSignal?.aborted).toBe(true);

    await act(async () => {
      rejectMe(new Error('canceled'));
      await Promise.resolve();
    });
    expect(localStorage.getItem(AUTH_TOKEN_STORAGE_KEY)).toBe('token-em-voo');
  });

  it('deve limpar sessão se a hidratação via GET /auth/me falhar', async () => {
    localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, 'token-invalido');
    vi.mocked(authApi.getMe).mockRejectedValueOnce(new Error('401'));

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    await waitFor(() => {
      expect(screen.getByTestId('auth-loading')).toHaveTextContent('ready');
    });

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
    expect(getStoredToken()).toBeNull();
  });

  it('deve autenticar, encerrar sessão pelo botão logout e limpar cache', async () => {
    vi.mocked(authApi.login).mockResolvedValueOnce({
      token: 'novo-jwt',
      tokenType: 'Bearer',
      expiresIn: 28800,
      user: { id: 'u-1', name: 'Maria Operadora', email: 'admin@alumigest.com' },
    });

    const queryClient = new QueryClient();
    queryClient.setQueryData(['clients'], [{ id: 'c-1' }]);
    const clearSpy = vi.spyOn(queryClient, 'clear');

    renderAuthProbe(queryClient);

    fireEvent.click(screen.getByText('Fazer Login'));

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');
    });
    expect(screen.getByTestId('auth-user')).toHaveTextContent('Maria Operadora');
    expect(getStoredToken()).toBe('novo-jwt');

    fireEvent.click(screen.getByText('Fazer Logout'));

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
    expect(screen.getByTestId('auth-user')).toHaveTextContent('none');
    expect(clearSpy).toHaveBeenCalledTimes(1);
    expect(getStoredToken()).toBeNull();
  });

  it('deve manter estado anônimo se login() falhar e reagir a evento 401 unauthorized', async () => {
    vi.mocked(authApi.login).mockRejectedValueOnce(new Error('401 Unauthorized'));

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    fireEvent.click(screen.getByText('Fazer Login'));

    await waitFor(() => {
      expect(authApi.login).toHaveBeenCalledTimes(1);
    });
    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
    expect(getStoredToken()).toBeNull();

    vi.mocked(authApi.login).mockResolvedValueOnce({
      token: 'jwt-valido',
      tokenType: 'Bearer',
      expiresIn: 28800,
      user: { id: 'u-1', name: 'Maria Operadora', email: 'admin@alumigest.com' },
    });
    fireEvent.click(screen.getByText('Fazer Login'));

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');
    });

    act(() => {
      window.dispatchEvent(new CustomEvent(AUTH_UNAUTHORIZED_EVENT));
    });

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
    expect(getStoredToken()).toBeNull();
  });

  it('deve encerrar sessão automaticamente quando o timer de expiração (exp) vencer', async () => {
    vi.useFakeTimers();
    try {
      vi.setSystemTime(new Date('2026-11-30T12:00:00Z'));

      const expIn5Sec = Math.floor(Date.now() / 1000) + 5;
      const shortLivedJwt = createJwtWithExp(expIn5Sec);

      vi.mocked(authApi.login).mockResolvedValueOnce({
        token: shortLivedJwt,
        tokenType: 'Bearer',
        expiresIn: 5,
        user: { id: 'u-1', name: 'Operador Temporário', email: 'admin@alumigest.com' },
      });

      const queryClient = new QueryClient();
      renderAuthProbe(queryClient);

      await act(async () => {
        fireEvent.click(screen.getByText('Fazer Login'));
        await Promise.resolve();
      });

      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');

      await act(async () => {
        await vi.advanceTimersByTimeAsync(5_100);
      });

      expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
      expect(getStoredToken()).toBeNull();
    } finally {
      vi.useRealTimers();
    }
  });

  it('deve encerrar sessão ao retornar ao foco ou visibilidade quando o token não estiver mais válido', async () => {
    saveAuthSession('jwt-foco', {
      id: 'u-1',
      name: 'Operador',
      email: 'admin@alumigest.com',
    });
    vi.mocked(authApi.getMe).mockResolvedValueOnce({
      id: 'u-1',
      name: 'Operador',
      email: 'admin@alumigest.com',
    });

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');
    });

    localStorage.removeItem(AUTH_TOKEN_STORAGE_KEY);
    Object.defineProperty(document, 'visibilityState', {
      value: 'visible',
      configurable: true,
    });

    act(() => {
      document.dispatchEvent(new Event('visibilitychange'));
    });

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
  });

  it('deve sincronizar remoção, clear() (key: null) e troca de token entre abas (evento storage)', async () => {
    saveAuthSession('jwt-aba-1', {
      id: 'u-1',
      name: 'Operador 1',
      email: 'admin@alumigest.com',
    });
    vi.mocked(authApi.getMe)
      .mockResolvedValueOnce({
        id: 'u-1',
        name: 'Operador 1',
        email: 'admin@alumigest.com',
      })
      .mockResolvedValueOnce({
        id: 'u-2',
        name: 'Operador 2',
        email: 'op2@alumigest.com',
      });

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');
    });

    // Mudança de chave não relacionada não deve desconectar
    act(() => {
      window.dispatchEvent(
        new StorageEvent('storage', { key: 'theme', newValue: 'dark' })
      );
    });
    expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');

    // Troca de token em outra aba deve revalidar via /auth/me
    act(() => {
      window.dispatchEvent(
        new StorageEvent('storage', {
          key: AUTH_TOKEN_STORAGE_KEY,
          newValue: 'jwt-aba-2',
        })
      );
    });

    await waitFor(() => {
      expect(screen.getByTestId('auth-user')).toHaveTextContent('Operador 2');
    });

    // localStorage.clear() em outra aba (key: null) deve encerrar sessão
    act(() => {
      window.dispatchEvent(
        new StorageEvent('storage', {
          key: null,
          newValue: null,
        })
      );
    });
    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
  });

  it('deve rejeitar token adulterado no localStorage mesmo se houver user em cache (fail-closed)', async () => {
    saveAuthSession('token-forjado-devtools', {
      id: 'fake-id',
      name: 'Hacker',
      email: 'fake@alumigest.com',
    });
    vi.mocked(authApi.getMe).mockRejectedValueOnce(new Error('401 Unauthorized'));

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');

    await waitFor(() => {
      expect(screen.getByTestId('auth-loading')).toHaveTextContent('ready');
    });

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
    expect(getStoredToken()).toBeNull();
    expect(getStoredUser()).toBeNull();
  });

  it('deve tratar BFCache (pageshow): ignorar persisted=false, sincronizar token novo e resetar se ausente', async () => {
    saveAuthSession('jwt-bfcache-1', {
      id: 'u-1',
      name: 'Operador 1',
      email: 'admin@alumigest.com',
    });
    vi.mocked(authApi.getMe)
      .mockResolvedValueOnce({
        id: 'u-1',
        name: 'Operador 1',
        email: 'admin@alumigest.com',
      })
      .mockResolvedValueOnce({
        id: 'u-2',
        name: 'Operador BFCache 2',
        email: 'op2@alumigest.com',
      });

    const queryClient = new QueryClient();
    renderAuthProbe(queryClient);

    await waitFor(() => {
      expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');
    });

    // persisted=false não deve alterar sessão mesmo com storage modificado
    act(() => {
      const event = new Event('pageshow') as PageTransitionEvent;
      Object.defineProperty(event, 'persisted', { value: false });
      window.dispatchEvent(event);
    });
    expect(screen.getByTestId('auth-status')).toHaveTextContent('auth');

    // persisted=true com token diferente no storage sincroniza e revalida
    localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, 'jwt-bfcache-2');
    act(() => {
      const event = new Event('pageshow') as PageTransitionEvent;
      Object.defineProperty(event, 'persisted', { value: true });
      window.dispatchEvent(event);
    });
    await waitFor(() => {
      expect(screen.getByTestId('auth-user')).toHaveTextContent('Operador BFCache 2');
    });

    // persisted=true sem token no storage encerra sessão
    localStorage.removeItem(AUTH_TOKEN_STORAGE_KEY);
    act(() => {
      const event = new Event('pageshow') as PageTransitionEvent;
      Object.defineProperty(event, 'persisted', { value: true });
      window.dispatchEvent(event);
    });

    expect(screen.getByTestId('auth-status')).toHaveTextContent('anon');
  });
});

