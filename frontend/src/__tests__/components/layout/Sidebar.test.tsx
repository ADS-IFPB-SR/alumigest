import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { Sidebar } from '@/components/layout/Sidebar';
import { renderWithProviders } from '@/test/test-utils';
import { getStoredToken, getStoredUser } from '@/features/auth/services/authStorage';

describe('Sidebar Component - [US-16.2]', () => {
  it('deve renderizar o atalho Ordens de Serviço apontando para /ordens-servico', () => {
    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const osLink = screen.getByRole('link', { name: /ordens de serviço/i });
    expect(osLink).toBeInTheDocument();
    expect(osLink).toHaveAttribute('href', '/ordens-servico');
    expect(osLink).toHaveTextContent('assignment');
  });

  it('deve aplicar estilo de rota ativa quando o usuário estiver em /ordens-servico', () => {
    render(
      <MemoryRouter initialEntries={['/ordens-servico']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const osLink = screen.getByRole('link', { name: /ordens de serviço/i });
    expect(osLink.className).toContain('bg-primary');
    expect(osLink.className).toContain('text-on-primary');
  });

  it('deve manter o item Ordens de Serviço ativo quando o usuário navegar para sub-rota /ordens-servico/:id ou rotas legadas', () => {
    const { unmount } = render(
      <MemoryRouter initialEntries={['/ordens-servico/f47ac10b-58cc-4372-a567-0e02b2c3d479']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    let osLink = screen.getByRole('link', { name: /ordens de serviço/i });
    expect(osLink.className).toContain('bg-primary');
    expect(osLink.className).toContain('text-on-primary');

    unmount();

    render(
      <MemoryRouter initialEntries={['/work-orders']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    osLink = screen.getByRole('link', { name: /ordens de serviço/i });
    expect(osLink.className).toContain('bg-primary');
    expect(osLink.className).toContain('text-on-primary');
  });

  it('deve chamar onClose ao clicar em um item de navegação', () => {
    const onClose = vi.fn();
    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <Sidebar isOpen={true} onClose={onClose} />
      </MemoryRouter>
    );

    const osLink = screen.getByRole('link', { name: /ordens de serviço/i });
    fireEvent.click(osLink);

    expect(onClose).toHaveBeenCalledTimes(1);
  });
});

describe('Sidebar Component - [US-18.6]', () => {
  it('deve renderizar o atalho Produção (Kanban) apontando para /producao', () => {
    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const producaoLink = screen.getByRole('link', { name: /produção \(kanban\)/i });
    expect(producaoLink).toBeInTheDocument();
    expect(producaoLink).toHaveAttribute('href', '/producao');
    expect(producaoLink).toHaveTextContent('precision_manufacturing');
  });

  it('deve aplicar estilo de rota ativa quando o usuário estiver em /producao', () => {
    render(
      <MemoryRouter initialEntries={['/producao']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const producaoLink = screen.getByRole('link', { name: /produção \(kanban\)/i });
    expect(producaoLink.className).toContain('bg-primary');
    expect(producaoLink.className).toContain('text-on-primary');
  });

  it('deve manter o item Produção (Kanban) ativo quando o usuário navegar para /producao/kanban', () => {
    render(
      <MemoryRouter initialEntries={['/producao/kanban']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const producaoLink = screen.getByRole('link', { name: /produção \(kanban\)/i });
    expect(producaoLink.className).toContain('bg-primary');
    expect(producaoLink.className).toContain('text-on-primary');
  });
});

describe('Sidebar Component - [BUG #524]', () => {
  it('não deve renderizar atalho genérico para /kanban na barra lateral', () => {
    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const genericKanbanLink = screen.queryByRole('link', { name: /^kanban$/i });
    expect(genericKanbanLink).not.toBeInTheDocument();

    const producaoLink = screen.getByRole('link', { name: /produção \(kanban\)/i });
    expect(producaoLink).toBeInTheDocument();
    expect(producaoLink).toHaveAttribute('href', '/producao');
  });
});

describe('Sidebar Component - [US-46.1]', () => {
  it('deve renderizar o atalho Venda Avulsa apontando para /vendas/avulsa', () => {
    render(
      <MemoryRouter initialEntries={['/dashboard']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const link = screen.getByRole('link', { name: /venda avulsa/i });
    expect(link).toBeInTheDocument();
    expect(link).toHaveAttribute('href', '/vendas/avulsa');
    expect(link).toHaveTextContent('shopping_cart');
  });

  it('deve aplicar estilo de rota ativa quando o usuário estiver em /vendas/avulsa', () => {
    render(
      <MemoryRouter initialEntries={['/vendas/avulsa']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const link = screen.getByRole('link', { name: /venda avulsa/i });
    expect(link.className).toContain('bg-primary');
    expect(link.className).toContain('text-on-primary');
  });
});

describe('Sidebar Component - [US-48.3] Logout Real', () => {
  it('deve limpar credenciais, cache do QueryClient e redirecionar para /login ao clicar em Sair', () => {
    const onClose = vi.fn();
    const { queryClient } = renderWithProviders(
      <Routes>
        <Route path="/orcamentos" element={<Sidebar isOpen={true} onClose={onClose} />} />
        <Route path="/login" element={<div data-testid="login-redirect-target">Tela de Login</div>} />
      </Routes>,
      { route: '/orcamentos', authenticated: true }
    );

    queryClient.setQueryData(['budgets'], [{ id: 'b-1' }]);
    const clearSpy = vi.spyOn(queryClient, 'clear');

    expect(getStoredToken()).toBe('test-jwt-token');
    expect(getStoredUser()?.name).toBe('Operador AlumiGest');

    fireEvent.click(screen.getByTestId('btn-logout'));

    expect(onClose).toHaveBeenCalledTimes(1);
    expect(clearSpy).toHaveBeenCalledTimes(1);
    expect(getStoredToken()).toBeNull();
    expect(getStoredUser()).toBeNull();
    expect(screen.getByTestId('login-redirect-target')).toBeInTheDocument();
  });

  it('deve suportar clique em Sair fora do AuthProvider e manter aria-label quando recolhida', () => {
    const onClose = vi.fn();
    render(
      <MemoryRouter initialEntries={['/orcamentos']}>
        <Routes>
          <Route path="/orcamentos" element={<Sidebar isOpen={true} onClose={onClose} isCollapsed={true} />} />
          <Route path="/login" element={<div data-testid="login-fallback-target">Login</div>} />
        </Routes>
      </MemoryRouter>
    );

    const logoutBtn = screen.getByRole('button', { name: 'Sair' });
    expect(screen.queryByRole('button', { name: /suporte/i })).not.toBeInTheDocument();
    expect(logoutBtn).toHaveAttribute('title', 'Sair');

    fireEvent.click(logoutBtn);

    expect(onClose).toHaveBeenCalledTimes(1);
    expect(screen.getByTestId('login-fallback-target')).toBeInTheDocument();
  });
});

describe('Sidebar Component - [US-50.4] Higienização Release 1.0', () => {
  it('não deve exibir menus não concluídos (Dashboard, Financeiro, Estoque) nem botão Suporte', () => {
    render(
      <MemoryRouter initialEntries={['/orcamentos']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    expect(screen.queryByRole('link', { name: /dashboard/i })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: /financeiro/i })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: /^estoque$/i })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /suporte/i })).not.toBeInTheDocument();
  });

  it('deve renderizar os 8 itens da Release 1.0 e marcar Catálogo & Estoque ativo em / e /catalogo', () => {
    const { unmount } = render(
      <MemoryRouter initialEntries={['/']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const expectedRoutes = [
      ['/orcamentos', /orçamentos/i],
      ['/ordens-servico', /ordens de serviço/i],
      ['/producao', /produção \(kanban\)/i],
      ['/catalogo', /catálogo & estoque/i],
      ['/vendas/avulsa', /venda avulsa/i],
      ['/produtos', /produtos/i],
      ['/clientes', /clientes/i],
      ['/configuracoes', /configurações/i],
    ] as const;

    expect(screen.getAllByRole('link')).toHaveLength(expectedRoutes.length);
    for (const [href, label] of expectedRoutes) {
      expect(screen.getByRole('link', { name: label })).toHaveAttribute('href', href);
    }

    expect(screen.getByRole('link', { name: /catálogo & estoque/i }).className).toContain('bg-primary');
    unmount();

    render(
      <MemoryRouter initialEntries={['/catalogo']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );
    expect(screen.getByRole('link', { name: /catálogo & estoque/i }).className).toContain('bg-primary');
  });

  it('deve acionar onToggleCollapse e fechar pelo backdrop mobile via clique ou teclado', () => {
    const onClose = vi.fn();
    const onToggleCollapse = vi.fn();

    render(
      <MemoryRouter initialEntries={['/orcamentos']}>
        <Sidebar isOpen={true} onClose={onClose} onToggleCollapse={onToggleCollapse} />
      </MemoryRouter>
    );

    fireEvent.click(screen.getByTestId('btn-toggle-sidebar'));
    expect(onToggleCollapse).toHaveBeenCalledTimes(1);

    const backdrop = screen.getByRole('button', { name: 'Fechar menu' });
    fireEvent.click(backdrop);
    fireEvent.keyDown(backdrop, { key: 'Enter' });
    fireEvent.keyDown(backdrop, { key: ' ' });
    expect(onClose).toHaveBeenCalledTimes(3);
  });
});

describe('Sidebar Component - [US-22.4]', () => {
  it('deve unificar Catálogo e Estoque no atalho Catálogo & Estoque apontando para /catalogo', () => {
    render(
      <MemoryRouter initialEntries={['/orcamentos']}>
        <Sidebar isOpen={true} onClose={vi.fn()} />
      </MemoryRouter>
    );

    const unifiedLink = screen.getByRole('link', { name: /catálogo & estoque/i });
    expect(unifiedLink).toBeInTheDocument();
    expect(unifiedLink).toHaveAttribute('href', '/catalogo');
    expect(unifiedLink).toHaveTextContent('inventory_2');
    expect(screen.getByTestId('sidebar-unified-badge')).toHaveTextContent('Unificado');

    expect(screen.queryByRole('link', { name: /^estoque$/i })).not.toBeInTheDocument();
    expect(
      screen.queryByRole('link', { name: /catálogo de materiais/i })
    ).not.toBeInTheDocument();
  });

  it('deve destacar Catálogo & Estoque nas rotas /catalogo, / e /estoque', () => {
    for (const route of ['/catalogo', '/', '/estoque']) {
      const { unmount } = render(
        <MemoryRouter initialEntries={[route]}>
          <Sidebar isOpen={true} onClose={vi.fn()} />
        </MemoryRouter>
      );

      const unifiedLink = screen.getByRole('link', { name: /catálogo & estoque/i });
      expect(unifiedLink.className).toContain('bg-primary');
      expect(unifiedLink.className).toContain('text-on-primary');
      expect(screen.getByTestId('sidebar-unified-badge').className).toContain('bg-blue-500');
      unmount();
    }
  });

  it('deve ocultar rótulo e badge quando a barra lateral estiver recolhida', () => {
    render(
      <MemoryRouter initialEntries={['/catalogo']}>
        <Sidebar isOpen={true} onClose={vi.fn()} isCollapsed={true} />
      </MemoryRouter>
    );

    const unifiedLink = screen.getByTitle('Catálogo & Estoque');
    expect(unifiedLink).toHaveAttribute('href', '/catalogo');
    expect(screen.queryByTestId('sidebar-unified-badge')).not.toBeInTheDocument();
  });
});
