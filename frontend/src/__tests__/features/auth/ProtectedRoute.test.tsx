import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest';
import { render, screen, waitFor, act } from '@testing-library/react';
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom';
import { QueryClientProvider } from '@tanstack/react-query';
import MockAdapter from 'axios-mock-adapter';
import { AuthProvider } from '@/features/auth/context/AuthContext';
import { ProtectedRoute } from '@/features/auth/components/ProtectedRoute';
import { AUTH_TOKEN_STORAGE_KEY } from '@/features/auth/services/authStorage';
import { authApi } from '@/features/auth/services/authApi';
import { api } from '@/lib/api';
import { createTestQueryClient, renderWithProviders } from '@/test/test-utils';

interface FromLocationState {
  readonly from?: {
    readonly pathname?: string;
    readonly search?: string;
    readonly hash?: string;
  };
}

function LoginRouteSpy() {
  const location = useLocation();
  const from = (location.state as FromLocationState | null)?.from;
  return (
    <div data-testid="login-screen">
      <span>Login</span>
      {from?.pathname && (
        <span data-testid="redirected-from">
          {`${from.pathname}${from.search ?? ''}${from.hash ?? ''}`}
        </span>
      )}
    </div>
  );
}

describe('ProtectedRoute & Redirecionamento 401 (US-48.3)', () => {
  let mock: MockAdapter | null = null;

  beforeEach(() => {
    localStorage.clear();
    vi.restoreAllMocks();
  });

  afterEach(() => {
    mock?.restore();
    mock = null;
  });

  it('deve redirecionar acesso anônimo preservando pathname, search e hash em state.from', () => {
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginRouteSpy />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/orcamentos" element={<div data-testid="private-budgets">Orçamentos</div>} />
          <Route path="/configuracoes" element={<div>Configurações</div>} />
        </Route>
      </Routes>,
      { route: '/orcamentos?status=APPROVED#resumo', authenticated: false }
    );

    expect(screen.queryByTestId('private-budgets')).not.toBeInTheDocument();
    expect(screen.getByTestId('login-screen')).toBeInTheDocument();
    expect(screen.getByTestId('redirected-from')).toHaveTextContent(
      '/orcamentos?status=APPROVED#resumo'
    );
  });

  it('deve renderizar o conteúdo privado via Outlet e via children quando autenticado', () => {
    const { unmount } = renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginRouteSpy />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/clientes" element={<div data-testid="private-clients">Clientes</div>} />
        </Route>
      </Routes>,
      { route: '/clientes', authenticated: true }
    );

    expect(screen.getByTestId('private-clients')).toBeInTheDocument();
    expect(screen.queryByTestId('login-screen')).not.toBeInTheDocument();

    unmount();

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginRouteSpy />} />
        <Route
          path="/estoque"
          element={
            <ProtectedRoute>
              <div data-testid="private-children">Estoque Protegido</div>
            </ProtectedRoute>
          }
        />
      </Routes>,
      { route: '/estoque', authenticated: true }
    );

    expect(screen.getByTestId('private-children')).toBeInTheDocument();
  });

  it('deve exibir indicador de verificação enquanto valida sessão pendente via /auth/me', async () => {
    let resolveMe!: (user: { id: string; name: string; email: string }) => void;
    vi.spyOn(authApi, 'getMe').mockReturnValueOnce(
      new Promise((resolve) => {
        resolveMe = resolve;
      })
    );
    localStorage.setItem(AUTH_TOKEN_STORAGE_KEY, 'token-pendente');

    const queryClient = createTestQueryClient();
    render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={['/producao']}>
          <AuthProvider>
            <Routes>
              <Route path="/login" element={<LoginRouteSpy />} />
              <Route element={<ProtectedRoute />}>
                <Route path="/producao" element={<div data-testid="private-production">Produção</div>} />
              </Route>
            </Routes>
          </AuthProvider>
        </MemoryRouter>
      </QueryClientProvider>
    );

    expect(screen.getByText('Verificando sessão...')).toBeInTheDocument();
    expect(screen.queryByTestId('private-production')).not.toBeInTheDocument();

    await act(async () => {
      resolveMe({ id: 'u-1', name: 'Operador', email: 'admin@alumigest.com' });
    });

    await waitFor(() => {
      expect(screen.getByTestId('private-production')).toBeInTheDocument();
    });
  });

  it('deve redirecionar automaticamente para /login quando uma chamada Axios retornar HTTP 401', async () => {
    mock = new MockAdapter(api);
    mock.onGet('/orders').reply(401, { message: 'Token JWT inválido ou expirado.' });

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginRouteSpy />} />
        <Route element={<ProtectedRoute />}>
          <Route path="/ordens-servico" element={<div data-testid="private-orders">Ordens</div>} />
        </Route>
      </Routes>,
      { route: '/ordens-servico', authenticated: true }
    );

    expect(screen.getByTestId('private-orders')).toBeInTheDocument();

    await act(async () => {
      await api.get('/orders').catch(() => {});
    });

    await waitFor(() => {
      expect(screen.getByTestId('login-screen')).toBeInTheDocument();
    });
  });
});
