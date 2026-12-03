import type { ReactNode } from 'react';
import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

interface ProtectedRouteProps {
  readonly children?: ReactNode;
}

/**
 * Guarda universal de rotas privadas no frontend.
 * Redireciona acessos não autenticados para `/login`, preservando a rota originalmente tentada.
 */
export function ProtectedRoute({ children }: Readonly<ProtectedRouteProps>) {
  const { isAuthenticated, isLoading } = useAuth();
  const location = useLocation();

  if (isLoading) {
    return (
      <output
        aria-live="polite"
        className="min-h-screen bg-background text-on-background flex flex-col items-center justify-center gap-sm p-md"
      >
        <span className="material-symbols-outlined text-[32px] text-primary animate-spin">
          progress_activity
        </span>
        <span className="font-body text-body-sm text-on-surface-variant">
          Verificando sessão...
        </span>
      </output>
    );
  }

  if (!isAuthenticated) {
    return (
      <Navigate
        to="/login"
        state={{
          from: {
            pathname: location.pathname,
            search: location.search,
            hash: location.hash,
          },
        }}
        replace
      />
    );
  }

  return children ? <>{children}</> : <Outlet />;
}

