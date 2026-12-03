import { useContext } from 'react';
import { AuthContext, type AuthContextValue } from '../context/authContextInstance';

/**
 * Hook obrigatório para acessar a sessão de autenticação dentro de {@code AuthProvider}.
 */
export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth deve ser utilizado dentro de um AuthProvider.');
  }
  return context;
}

/**
 * Variante opcional para componentes compartilhados de layout testados isoladamente sem {@code AuthProvider}.
 */
export function useOptionalAuth(): AuthContextValue | null {
  return useContext(AuthContext);
}

