import { describe, it, expect, beforeEach, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { Topbar } from '@/components/layout/Topbar';
import { renderWithProviders } from '@/test/test-utils';

describe('Topbar Component - [US-48.3]', () => {
  beforeEach(() => {
    localStorage.clear();
    document.documentElement.classList.remove('dark');
  });

  it('deve exibir o nome e e-mail reais do operador autenticado em vez do mock estático', () => {
    renderWithProviders(<Topbar onMenuClick={vi.fn()} />, {
      authenticated: true,
      authUser: {
        id: 'op-99',
        name: 'José Guylherme',
        email: 'jose@alumiportas.com.br',
      },
    });

    expect(screen.getByTestId('topbar-user-name')).toHaveTextContent('José Guylherme');
    expect(screen.getByTestId('topbar-user-email')).toHaveTextContent('jose@alumiportas.com.br');
    expect(screen.queryByText('Gerente')).not.toBeInTheDocument();
  });

  it('deve manter fallback seguro quando renderizado fora do AuthProvider', () => {
    render(<Topbar onMenuClick={vi.fn()} />);
    expect(screen.getByTestId('topbar-user-name')).toHaveTextContent('Operador AlumiGest');
    expect(screen.getByTestId('topbar-user-email')).toHaveTextContent('Operador');
    expect(screen.getByRole('button', { name: 'Perfil de Operador AlumiGest' })).toBeInTheDocument();
  });

  it('deve alternar entre modo claro e escuro e voltar para o modo claro', () => {
    renderWithProviders(<Topbar onMenuClick={vi.fn()} />);

    const toDarkButton = screen.getByRole('button', { name: 'Ativar modo escuro' });
    fireEvent.click(toDarkButton);

    expect(document.documentElement.classList.contains('dark')).toBe(true);
    expect(localStorage.getItem('theme')).toBe('dark');

    const toLightButton = screen.getByRole('button', { name: 'Ativar modo claro' });
    fireEvent.click(toLightButton);

    expect(document.documentElement.classList.contains('dark')).toBe(false);
    expect(localStorage.getItem('theme')).toBe('light');
  });
});

