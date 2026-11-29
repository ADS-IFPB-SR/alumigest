import { describe, it, expect, beforeEach, vi } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Route, Routes } from 'react-router-dom';
import { AxiosError, AxiosHeaders } from 'axios';
import toast from 'react-hot-toast';
import { LoginPage } from '@/pages/LoginPage';
import { authApi } from '@/features/auth/services/authApi';
import { getStoredToken, getStoredUser } from '@/features/auth/services/authStorage';
import { renderWithProviders } from '@/test/test-utils';

vi.mock('react-hot-toast', () => ({
  default: {
    success: vi.fn(),
    error: vi.fn(),
  },
  Toaster: () => null,
}));

vi.mock('@/features/auth/services/authApi', () => ({
  authApi: {
    login: vi.fn(),
    getMe: vi.fn(),
  },
}));

describe('LoginPage (/login) - [US-48.3]', () => {
  beforeEach(() => {
    localStorage.clear();
    document.documentElement.classList.remove('dark');
    vi.clearAllMocks();
  });

  it('deve renderizar o formulário de login sem links de auto-cadastro ou recuperação (RN-01)', () => {
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>,
      { route: '/login', authenticated: false }
    );

    expect(screen.getByLabelText(/e-mail/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/^senha/i)).toBeInTheDocument();
    expect(screen.getByTestId('login-submit-button')).toHaveTextContent('Entrar');
    expect(screen.queryByText(/criar conta/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/cadastre-se/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/esqueci minha senha/i)).not.toBeInTheDocument();
  });

  it('deve validar campos obrigatórios, espaços em senha e associar aria-invalid/aria-describedby via Zod', async () => {
    const user = userEvent.setup();
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>,
      { route: '/login', authenticated: false }
    );

    await user.click(screen.getByTestId('login-submit-button'));

    const emailError = await screen.findByText('O e-mail é obrigatório');
    const passwordError = screen.getByText('A senha é obrigatória');
    expect(emailError).toBeInTheDocument();
    expect(passwordError).toBeInTheDocument();
    expect(screen.getByTestId('login-email-input')).toHaveAttribute('aria-invalid', 'true');
    expect(screen.getByTestId('login-email-input')).toHaveAttribute(
      'aria-describedby',
      emailError.id
    );
    expect(screen.getByTestId('login-password-input')).toHaveAttribute('aria-invalid', 'true');
    expect(screen.getByTestId('login-password-input')).toHaveAttribute(
      'aria-describedby',
      passwordError.id
    );
    expect(authApi.login).not.toHaveBeenCalled();

    await user.type(screen.getByTestId('login-email-input'), 'admin@alumigest.com');
    await user.type(screen.getByTestId('login-password-input'), '   ');
    await user.click(screen.getByTestId('login-submit-button'));
    await waitFor(() => {
      expect(screen.queryByText('O e-mail é obrigatório')).not.toBeInTheDocument();
    });
    expect(screen.getByText('A senha é obrigatória')).toBeInTheDocument();
    expect(authApi.login).not.toHaveBeenCalled();
  });

  it('deve alternar visibilidade da senha e alternar tema claro/escuro', async () => {
    const user = userEvent.setup();
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>,
      { route: '/login', authenticated: false }
    );

    const passwordInput = screen.getByTestId('login-password-input');
    const toggleBtn = screen.getByTestId('toggle-password-visibility');
    expect(passwordInput).toHaveAttribute('type', 'password');
    expect(toggleBtn).toHaveAttribute('aria-pressed', 'false');

    await user.click(toggleBtn);
    expect(passwordInput).toHaveAttribute('type', 'text');
    expect(toggleBtn).toHaveAttribute('aria-pressed', 'true');

    await user.click(screen.getByTestId('login-theme-toggle'));
    expect(document.documentElement.classList.contains('dark')).toBe(true);
    expect(localStorage.getItem('theme')).toBe('dark');
  });

  it('deve exibir "Carregando sessão..." enquanto valida token pendente via /auth/me', () => {
    vi.mocked(authApi.getMe).mockImplementationOnce(() => new Promise(() => {}));

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>,
      { route: '/login', authenticated: true, skipInitialVerification: false }
    );

    expect(screen.getByText('Carregando sessão...')).toBeInTheDocument();
  });

  it('deve autenticar com sucesso aplicando trim, exibir estado Entrando..., disparar toast e redirecionar para state.from', async () => {
    const user = userEvent.setup();
    let resolveLogin!: (value: Awaited<ReturnType<typeof authApi.login>>) => void;
    vi.mocked(authApi.login).mockReturnValueOnce(
      new Promise((resolve) => {
        resolveLogin = resolve;
      })
    );

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route
          path="/clientes"
          element={<div data-testid="clientes-destino">Clientes Destino</div>}
        />
      </Routes>,
      {
        route: {
          pathname: '/login',
          state: { from: { pathname: '/clientes', search: '?id=123', hash: '#pedidos' } },
        },
        authenticated: false,
      }
    );

    await user.type(screen.getByTestId('login-email-input'), '  admin@alumigest.com  ');
    await user.type(screen.getByTestId('login-password-input'), 'AlumiGest@2026');
    await user.click(screen.getByTestId('login-submit-button'));

    await waitFor(() => {
      expect(screen.getByTestId('login-submit-button')).toBeDisabled();
      expect(screen.getByTestId('login-submit-button')).toHaveTextContent('Entrando...');
    });

    resolveLogin({
      token: 'jwt-valido-8h',
      tokenType: 'Bearer',
      expiresIn: 28800,
      user: {
        id: 'op-1',
        name: 'Operador AlumiGest',
        email: 'admin@alumigest.com',
      },
    });

    await waitFor(() => {
      expect(screen.getByTestId('clientes-destino')).toBeInTheDocument();
    });

    expect(authApi.login).toHaveBeenCalledWith({
      email: 'admin@alumigest.com',
      password: 'AlumiGest@2026',
    });
    expect(toast.success).toHaveBeenCalledWith('Autenticação realizada com sucesso!');
    expect(getStoredToken()).toBe('jwt-valido-8h');
    expect(getStoredUser()?.name).toBe('Operador AlumiGest');
  });

  it('deve diferenciar erro 401, erro de rede e erro HTTP 502 sem salvar sessão', async () => {
    const user = userEvent.setup();
    const axios401 = new AxiosError(
      'Request failed with status code 401',
      'ERR_BAD_REQUEST',
      undefined,
      undefined,
      {
        status: 401,
        statusText: 'Unauthorized',
        headers: new AxiosHeaders(),
        config: { headers: new AxiosHeaders() },
        data: { message: 'E-mail ou senha inválidos' },
      }
    );
    const networkError = new AxiosError('Network Error', 'ERR_NETWORK');
    const badGateway502 = new AxiosError(
      'Bad Gateway',
      'ERR_BAD_RESPONSE',
      undefined,
      undefined,
      {
        status: 502,
        statusText: 'Bad Gateway',
        headers: new AxiosHeaders(),
        config: { headers: new AxiosHeaders() },
        data: {},
      }
    );

    vi.mocked(authApi.login)
      .mockRejectedValueOnce(axios401)
      .mockRejectedValueOnce(networkError)
      .mockRejectedValueOnce(badGateway502);

    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
      </Routes>,
      { route: '/login', authenticated: false }
    );

    await user.type(screen.getByTestId('login-email-input'), 'admin@alumigest.com');
    await user.type(screen.getByTestId('login-password-input'), 'senha-errada');
    await user.click(screen.getByTestId('login-submit-button'));

    expect(await screen.findByTestId('login-error-alert')).toHaveTextContent(
      'E-mail ou senha inválidos'
    );

    await user.click(screen.getByTestId('login-submit-button'));
    expect(await screen.findByTestId('login-error-alert')).toHaveTextContent(
      'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.'
    );

    await user.click(screen.getByTestId('login-submit-button'));
    expect(await screen.findByTestId('login-error-alert')).toHaveTextContent(
      'Erro interno no servidor. Tente novamente mais tarde.'
    );
    expect(getStoredToken()).toBeNull();
  });

  it('deve redirecionar automaticamente usuário já autenticado para /orcamentos', () => {
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/orcamentos" element={<div data-testid="orcamentos-home">Orçamentos</div>} />
      </Routes>,
      { route: '/login', authenticated: true }
    );

    expect(screen.getByTestId('orcamentos-home')).toBeInTheDocument();
  });

  it.each([
    '//evil.example.com',
    '/\\evil.example.com',
    'https://evil.example.com',
    '/login',
    '/login/',
  ])('deve bloquear open redirect ou loop em state.from (%s) redirecionando para /orcamentos', (unsafePath) => {
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/orcamentos" element={<div data-testid="orcamentos-home">Orçamentos</div>} />
      </Routes>,
      {
        route: {
          pathname: '/login',
          state: { from: { pathname: unsafePath } },
        },
        authenticated: true,
      }
    );

    expect(screen.getByTestId('orcamentos-home')).toBeInTheDocument();
  });
});

