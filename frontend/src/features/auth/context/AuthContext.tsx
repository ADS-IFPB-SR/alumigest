import axios from 'axios';
import {
  useCallback,
  useEffect,
  useMemo,
  useState,
  type Dispatch,
  type ReactNode,
  type SetStateAction,
} from 'react';
import { useQueryClient } from '@tanstack/react-query';
import type { AuthUser, LoginRequest, LoginResponse } from '../types/auth.types';
import { authApi } from '../services/authApi';
import {
  AUTH_TOKEN_STORAGE_KEY,
  AUTH_UNAUTHORIZED_EVENT,
  clearAuthSession,
  getStoredToken,
  getStoredUser,
  getTokenExpirationDelayMs,
  isTokenExpired,
  saveAuthSession,
} from '../services/authStorage';
import { AuthContext, type AuthContextValue } from './authContextInstance';

const MAX_TIMEOUT_MS = 2_147_483_647;

interface AuthProviderProps {
  readonly children: ReactNode;
  readonly skipInitialVerification?: boolean;
}

interface SessionState {
  readonly token: string | null;
  readonly user: AuthUser | null;
  readonly isLoading: boolean;
  readonly isVerified: boolean;
}

const ANONYMOUS_SESSION: SessionState = {
  token: null,
  user: null,
  isLoading: false,
  isVerified: false,
};

type SessionSyncAction =
  | { readonly type: 'noop' }
  | { readonly type: 'reset' }
  | { readonly type: 'switch'; readonly token: string };

function resolveInitialSession(skipInitialVerification: boolean): SessionState {
  const storedToken = getStoredToken();
  if (!storedToken) {
    return ANONYMOUS_SESSION;
  }
  const storedUser = getStoredUser();
  const isVerified = Boolean(skipInitialVerification && storedUser);
  return {
    token: storedToken,
    user: storedUser,
    isLoading: !isVerified,
    isVerified,
  };
}

function resolveStorageSyncAction(
  event: StorageEvent,
  currentToken: string | null
): SessionSyncAction {
  if (event.key === null) {
    return { type: 'reset' };
  }
  if (event.key !== AUTH_TOKEN_STORAGE_KEY) {
    return { type: 'noop' };
  }
  if (!event.newValue?.trim() || isTokenExpired(event.newValue)) {
    return { type: 'reset' };
  }
  if (event.newValue !== currentToken) {
    return { type: 'switch', token: event.newValue };
  }
  return { type: 'noop' };
}

function resolvePageShowSyncAction(
  event: PageTransitionEvent,
  currentToken: string | null
): SessionSyncAction {
  if (!event.persisted) {
    return { type: 'noop' };
  }
  const current = getStoredToken();
  if (!current) {
    return currentToken ? { type: 'reset' } : { type: 'noop' };
  }
  if (current !== currentToken) {
    return { type: 'switch', token: current };
  }
  return { type: 'noop' };
}

function applySyncAction(
  action: SessionSyncAction,
  setSession: Dispatch<SetStateAction<SessionState>>,
  resetSession: () => void
): void {
  if (action.type === 'reset') {
    resetSession();
    return;
  }
  if (action.type === 'switch') {
    setSession({
      token: action.token,
      user: getStoredUser(),
      isLoading: true,
      isVerified: false,
    });
  }
}

function useSessionVerification(
  token: string | null,
  isVerified: boolean,
  setSession: Dispatch<SetStateAction<SessionState>>,
  resetSession: () => void
): void {
  useEffect(() => {
    if (!token || isVerified) {
      return;
    }

    const controller = new AbortController();

    const verifySession = async () => {
      setSession((prev) => (prev.isLoading ? prev : { ...prev, isLoading: true }));
      try {
        const me = await authApi.getMe(controller.signal);
        if (controller.signal.aborted) {
          return;
        }
        saveAuthSession(token, me);
        setSession({
          token,
          user: me,
          isLoading: false,
          isVerified: true,
        });
      } catch (error) {
        if (controller.signal.aborted || axios.isCancel(error)) {
          return;
        }
        resetSession();
      }
    };

    void verifySession();

    return () => {
      controller.abort();
    };
  }, [token, isVerified, setSession, resetSession]);
}

function useTokenExpirationTimer(
  token: string | null,
  isVerified: boolean,
  resetSession: () => void
): void {
  useEffect(() => {
    if (!token || !isVerified) {
      return;
    }

    let timeoutId: ReturnType<typeof globalThis.setTimeout> | undefined;

    const scheduleExpiration = () => {
      const delayMs = getTokenExpirationDelayMs(token);
      if (delayMs === null) {
        return;
      }
      if (delayMs <= 0) {
        timeoutId = globalThis.setTimeout(resetSession, 0);
        return;
      }
      if (delayMs > MAX_TIMEOUT_MS) {
        timeoutId = globalThis.setTimeout(scheduleExpiration, MAX_TIMEOUT_MS);
        return;
      }
      timeoutId = globalThis.setTimeout(resetSession, delayMs);
    };

    scheduleExpiration();

    return () => {
      if (timeoutId !== undefined) {
        globalThis.clearTimeout(timeoutId);
      }
    };
  }, [token, isVerified, resetSession]);
}

function useAuthSessionListeners(
  token: string | null,
  setSession: Dispatch<SetStateAction<SessionState>>,
  resetSession: () => void
): void {
  useEffect(() => {
    const handleUnauthorized = () => {
      resetSession();
    };
    const handleStorageChange = (event: StorageEvent) => {
      applySyncAction(resolveStorageSyncAction(event, token), setSession, resetSession);
    };
    const handlePageShow = (event: PageTransitionEvent) => {
      applySyncAction(resolvePageShowSyncAction(event, token), setSession, resetSession);
    };
    const handleFocusOrResume = () => {
      if (token && !getStoredToken()) {
        resetSession();
      }
    };
    const handleVisibilityChange = () => {
      if (document.visibilityState === 'visible') {
        handleFocusOrResume();
      }
    };

    globalThis.addEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
    globalThis.addEventListener('storage', handleStorageChange);
    globalThis.addEventListener('pageshow', handlePageShow);
    globalThis.addEventListener('focus', handleFocusOrResume);
    document.addEventListener('visibilitychange', handleVisibilityChange);

    return () => {
      globalThis.removeEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
      globalThis.removeEventListener('storage', handleStorageChange);
      globalThis.removeEventListener('pageshow', handlePageShow);
      globalThis.removeEventListener('focus', handleFocusOrResume);
      document.removeEventListener('visibilitychange', handleVisibilityChange);
    };
  }, [token, setSession, resetSession]);
}

/**
 * Provedor global de sessão autenticada via JWT.
 * Sincroniza estado em memória com `localStorage`, revalida o token contra `/auth/me`
 * na inicialização (fail-closed contra adulteração local), agenda expiração via claim `exp`,
 * reage a eventos 401/multi-aba/BFCache/foco e limpa o cache do `QueryClient` ao encerrar a sessão.
 */
export function AuthProvider({
  children,
  skipInitialVerification = false,
}: Readonly<AuthProviderProps>) {
  const queryClient = useQueryClient();
  const [session, setSession] = useState<SessionState>(() =>
    resolveInitialSession(skipInitialVerification)
  );

  const resetSession = useCallback(() => {
    clearAuthSession();
    setSession(ANONYMOUS_SESSION);
    queryClient.clear();
  }, [queryClient]);

  useSessionVerification(session.token, session.isVerified, setSession, resetSession);
  useTokenExpirationTimer(session.token, session.isVerified, resetSession);
  useAuthSessionListeners(session.token, setSession, resetSession);

  const login = useCallback(async (credentials: LoginRequest): Promise<LoginResponse> => {
    const response = await authApi.login(credentials);
    saveAuthSession(response.token, response.user);
    setSession({
      token: response.token,
      user: response.user,
      isLoading: false,
      isVerified: true,
    });
    return response;
  }, []);

  const logout = useCallback(() => {
    resetSession();
  }, [resetSession]);

  const updateSessionToken = useCallback((nextToken: string) => {
    const trimmedToken = nextToken.trim();
    if (!trimmedToken) {
      return;
    }
    setSession((prev) => {
      const activeUser = prev.user ?? getStoredUser();
      if (activeUser) {
        saveAuthSession(trimmedToken, activeUser);
      }
      return {
        ...prev,
        token: trimmedToken,
        user: activeUser,
        isLoading: false,
        isVerified: Boolean(activeUser),
      };
    });
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      user: session.user,
      token: session.token,
      isAuthenticated: Boolean(session.token && session.user && session.isVerified),
      isLoading: session.isLoading,
      login,
      logout,
      updateSessionToken,
    }),
    [session, login, logout, updateSessionToken]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
