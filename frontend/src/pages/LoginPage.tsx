import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';
import { isAxiosError } from 'axios';
import toast from 'react-hot-toast';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { loginSchema, type LoginFormValues } from '@/features/auth/schemas/authSchema';
import { useAuth } from '@/features/auth/hooks/useAuth';
import { parseApiError } from '@/utils/error';
import { useTheme } from '@/utils/useTheme';

const NETWORK_ERROR_MESSAGE =
  'Não foi possível conectar ao servidor. Verifique sua conexão e tente novamente.';
const SERVER_ERROR_MESSAGE = 'Erro interno no servidor. Tente novamente mais tarde.';
const INVALID_CREDENTIALS_MESSAGE = 'E-mail ou senha inválidos';
const GENERIC_AUTH_ERROR_MESSAGE = 'Não foi possível concluir a autenticação. Tente novamente.';

function resolveLoginErrorMessage(error: unknown): string {
  if (!isAxiosError(error)) {
    return parseApiError(error, NETWORK_ERROR_MESSAGE) || NETWORK_ERROR_MESSAGE;
  }
  if (!error.response) {
    return NETWORK_ERROR_MESSAGE;
  }
  const { status } = error.response;
  if (status >= 500) {
    return parseApiError(error, SERVER_ERROR_MESSAGE);
  }
  if (status === 401 || status === 400) {
    return parseApiError(error, INVALID_CREDENTIALS_MESSAGE);
  }
  return parseApiError(error, GENERIC_AUTH_ERROR_MESSAGE);
}

function resolveRedirectTarget(state: unknown): string {
  if (!state || typeof state !== 'object' || !('from' in state)) {
    return '/orcamentos';
  }
  const from = (state as { readonly from?: unknown }).from;
  if (!from || typeof from !== 'object') {
    return '/orcamentos';
  }
  const { pathname, search, hash } = from as {
    readonly pathname?: unknown;
    readonly search?: unknown;
    readonly hash?: unknown;
  };
  if (
    typeof pathname !== 'string' ||
    pathname === '/login' ||
    pathname.startsWith('/login/') ||
    !/^\/(?![/\\])/.test(pathname)
  ) {
    return '/orcamentos';
  }
  const safeSearch = typeof search === 'string' && search.startsWith('?') ? search : '';
  const safeHash = typeof hash === 'string' && hash.startsWith('#') ? hash : '';
  return `${pathname}${safeSearch}${safeHash}`;
}

/**
 * Tela pública de autenticação do operador único do AlumiGest ERP (`/login`).
 * Utiliza tokens semânticos M3 (claro/escuro), React Hook Form + Zod e bloqueia auto-cadastro (RN-01).
 */
export function LoginPage() {
  const { isAuthenticated, isLoading, login } = useAuth();
  const { isDarkMode, toggleTheme } = useTheme();
  const navigate = useNavigate();
  const location = useLocation();
  const [showPassword, setShowPassword] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);

  const redirectTarget = resolveRedirectTarget(location.state);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: {
      email: '',
      password: '',
    },
  });

  if (isLoading) {
    return (
      <output
        aria-live="polite"
        className="min-h-screen bg-background text-on-background flex items-center justify-center p-md"
      >
        <span className="font-body text-sm text-on-surface-variant">
          Carregando sessão...
        </span>
      </output>
    );
  }

  if (isAuthenticated) {
    return <Navigate to={redirectTarget} replace />;
  }

  const onSubmit = async (values: LoginFormValues) => {
    setAuthError(null);
    try {
      await login({
        email: values.email,
        password: values.password,
      });
      toast.success('Autenticação realizada com sucesso!');
      navigate(redirectTarget, { replace: true });
    } catch (error) {
      setAuthError(resolveLoginErrorMessage(error));
    }
  };

  return (
    <div className="min-h-screen bg-background text-on-background font-body antialiased flex flex-col p-md gap-md transition-colors duration-200">
      <header className="w-full flex justify-end">
        <button
          type="button"
          onClick={toggleTheme}
          data-testid="login-theme-toggle"
          aria-label={isDarkMode ? 'Ativar modo claro' : 'Ativar modo escuro'}
          title={isDarkMode ? 'Modo Claro' : 'Modo Escuro'}
          className="p-sm rounded-full bg-surface-container-lowest dark:bg-surface-container-low border border-outline-variant text-secondary hover:bg-surface-container-high transition-colors flex items-center justify-center cursor-pointer shadow-sm focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary"
        >
          <span aria-hidden="true" className="material-symbols-outlined text-[20px]">
            {isDarkMode ? 'light_mode' : 'dark_mode'}
          </span>
        </button>
      </header>

      <div className="flex-1 flex items-center justify-center w-full">
        <main className="w-full max-w-md bg-surface-container-lowest dark:bg-surface-container-low border border-outline-variant rounded-xl shadow-md p-lg sm:p-xl">
          <div className="flex flex-col items-center text-center mb-lg">
            <div className="w-12 h-12 rounded-xl bg-primary text-on-primary flex items-center justify-center font-headline font-bold text-lg tracking-tight shadow-sm mb-sm">
              AG
            </div>
            <h1 className="font-headline text-2xl font-bold text-on-surface tracking-tight">
              AlumiGest <span className="font-normal text-sm text-secondary">ERP</span>
            </h1>
            <p className="font-body text-xs sm:text-sm text-on-surface-variant mt-xs">
              Acesso administrativo ao sistema de gestão de esquadrias
            </p>
          </div>

          {authError && (
            <div
              role="alert"
              data-testid="login-error-alert"
              className="mb-md px-sm py-sm rounded-md bg-error-container text-on-error-container border border-[color-mix(in_srgb,var(--color-error)_30%,transparent)] flex items-center gap-sm text-xs sm:text-sm"
            >
              <span aria-hidden="true" className="material-symbols-outlined text-[18px] shrink-0">
                error
              </span>
              <span>{authError}</span>
            </div>
          )}

          <form
            onSubmit={(event) => {
              void handleSubmit(onSubmit)(event);
            }}
            noValidate
            className="flex flex-col gap-md"
          >
            <Input
              id="login-email"
              data-testid="login-email-input"
              label="E-mail"
              type="email"
              autoComplete="email"
              placeholder="admin@alumigest.com"
              required
              aria-invalid={Boolean(errors.email)}
              error={errors.email?.message}
              {...register('email')}
            />

            <Input
              id="login-password"
              data-testid="login-password-input"
              label="Senha"
              type={showPassword ? 'text' : 'password'}
              autoComplete="current-password"
              placeholder="••••••••"
              required
              aria-invalid={Boolean(errors.password)}
              error={errors.password?.message}
              endAdornment={
                <button
                  type="button"
                  data-testid="toggle-password-visibility"
                  onClick={() => setShowPassword((prev) => !prev)}
                  aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
                  aria-pressed={showPassword}
                  className="p-1 rounded-sm text-on-surface-variant hover:text-on-surface transition-colors flex items-center justify-center cursor-pointer focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary"
                >
                  <span aria-hidden="true" className="material-symbols-outlined text-[18px]">
                    {showPassword ? 'visibility_off' : 'visibility'}
                  </span>
                </button>
              }
              {...register('password')}
            />

            <Button
              type="submit"
              variant="primary"
              icon="login"
              data-testid="login-submit-button"
              disabled={isSubmitting}
              className="w-full py-sm mt-xs"
            >
              {isSubmitting ? 'Entrando...' : 'Entrar'}
            </Button>
          </form>

          <div className="mt-lg pt-md border-t border-outline-variant flex items-center justify-center gap-xs text-xs text-on-surface-variant">
            <span aria-hidden="true" className="material-symbols-outlined text-[16px] text-primary">
              shield_lock
            </span>
            <span>Sessão protegida via JWT Stateless</span>
          </div>
        </main>
      </div>
    </div>
  );
}

