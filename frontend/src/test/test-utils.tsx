import { createElement, type ReactElement, type ReactNode } from 'react'
import type { RenderOptions } from '@testing-library/react'
import { render } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter, type InitialEntry } from 'react-router-dom'
import { AuthProvider } from '@/features/auth/context/AuthContext'
import { clearAuthSession, saveAuthSession } from '@/features/auth/services/authStorage'
import type { AuthUser } from '@/features/auth/types/auth.types'

const DEFAULT_TEST_USER: AuthUser = {
  id: '00000000-0000-0000-0000-000000000001',
  name: 'Operador AlumiGest',
  email: 'admin@alumigest.com',
}

export function createTestQueryClient() {
  return new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
        gcTime: 0,
      },
      mutations: {
        retry: false,
      },
    },
  })
}

export interface RenderWithProvidersOptions extends Omit<RenderOptions, 'wrapper'> {
  route?: InitialEntry
  queryClient?: QueryClient
  authenticated?: boolean
  authUser?: AuthUser
  authToken?: string
  skipInitialVerification?: boolean
}

export function renderWithProviders(
  ui: ReactElement,
  {
    route = '/',
    queryClient = createTestQueryClient(),
    authenticated = true,
    authUser = DEFAULT_TEST_USER,
    authToken = 'test-jwt-token',
    skipInitialVerification = authenticated,
    ...renderOptions
  }: RenderWithProvidersOptions = {}
) {
  if (authenticated) {
    saveAuthSession(authToken, authUser)
  } else {
    clearAuthSession()
  }

  function createProvidersWrapper({ children }: { readonly children: ReactNode }) {
    return createElement(
      QueryClientProvider,
      { client: queryClient },
      createElement(
        MemoryRouter,
        { initialEntries: [route] },
        createElement(
          AuthProvider,
          { skipInitialVerification },
          children
        )
      )
    )
  }

  return {
    ...render(ui, { wrapper: createProvidersWrapper, ...renderOptions }),
    queryClient,
  }
}

// oxlint-disable-next-line react/only-export-components
export * from '@testing-library/react'
export { default as userEvent } from '@testing-library/user-event'
