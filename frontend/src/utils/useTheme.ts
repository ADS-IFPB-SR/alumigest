import { useState, useEffect, useCallback } from 'react';

const THEME_STORAGE_KEY = 'theme';

function safeGetStoredTheme(): string | null {
  try {
    return localStorage.getItem(THEME_STORAGE_KEY);
  } catch {
    return null;
  }
}

function safeSetStoredTheme(theme: 'dark' | 'light'): void {
  try {
    localStorage.setItem(THEME_STORAGE_KEY, theme);
  } catch {
    // Ignora falhas de persistência em modos restritos de armazenamento
  }
}

function resolveSystemDarkMode(): boolean {
  return globalThis.matchMedia?.('(prefers-color-scheme: dark)')?.matches ?? false;
}

function resolveInitialDarkMode(): boolean {
  const stored = safeGetStoredTheme();
  if (stored === 'dark') {
    return true;
  }
  if (stored === 'light') {
    return false;
  }
  return resolveSystemDarkMode();
}

function resolveThemeFromStorageEvent(event: StorageEvent): boolean | null {
  if (event.key === null) {
    return resolveSystemDarkMode();
  }
  if (event.key !== THEME_STORAGE_KEY) {
    return null;
  }
  if (event.newValue === 'dark') {
    return true;
  }
  if (event.newValue === 'light') {
    return false;
  }
  return resolveSystemDarkMode();
}

/**
 * Gerencia o tema claro/escuro sincronizado com a classe `dark` no elemento raiz e `localStorage`.
 */
export function useTheme() {
  const [isDarkMode, setIsDarkMode] = useState<boolean>(resolveInitialDarkMode);

  useEffect(() => {
    const root = document.documentElement;
    if (isDarkMode) {
      root.classList.add('dark');
      safeSetStoredTheme('dark');
    } else {
      root.classList.remove('dark');
      safeSetStoredTheme('light');
    }
  }, [isDarkMode]);

  useEffect(() => {
    const handleStorageChange = (event: StorageEvent) => {
      const nextTheme = resolveThemeFromStorageEvent(event);
      if (nextTheme !== null) {
        setIsDarkMode(nextTheme);
      }
    };

    globalThis.addEventListener('storage', handleStorageChange);
    return () => {
      globalThis.removeEventListener('storage', handleStorageChange);
    };
  }, []);

  const toggleTheme = useCallback(() => {
    setIsDarkMode((prev) => !prev);
  }, []);

  return { isDarkMode, toggleTheme };
}

