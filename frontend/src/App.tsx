import axios from 'axios';
import { BrowserRouter, Routes, Route, Navigate, useParams, useLocation } from 'react-router-dom';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { Toaster } from 'react-hot-toast';
import { DashboardLayout } from './components/layout/DashboardLayout';
import { AuthProvider } from './features/auth/context/AuthContext';
import { ProtectedRoute } from './features/auth/components/ProtectedRoute';
import { LoginPage } from './pages/LoginPage';
import { CatalogPage } from './pages/CatalogPage';
import { BudgetsPage } from './pages/BudgetsPage';
import { BudgetNewPage } from './pages/BudgetNewPage';
import { BudgetDetailPage } from './pages/BudgetDetailPage';
import { BudgetEditor } from './features/budgets/components/BudgetEditor';
import { PlaceholderPage } from './pages/PlaceholderPage';
import { CustomerHubPage } from './pages/CustomerHubPage';
import { SeparateSalePage } from './pages/SeparateSalePage';
import { PartSaleFormPage } from './pages/PartSaleFormPage';
import { PartSaleListPage } from './pages/PartSaleListPage';
import { ProductTab as ProductsPage } from './pages/ProductsPage';
import { ProductBuilderPage } from './pages/ProductBuilderPage';
import { OrderListPage } from './pages/OrderListPage';
import { OrderDetailPage } from './pages/OrderDetailPage';
import { ProductionKanbanPage } from './pages/ProductionKanbanPage';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: (failureCount, error) => {
        if (
          axios.isAxiosError(error) &&
          (error.response?.status === 401 || error.response?.status === 403)
        ) {
          return false;
        }
        return failureCount < 3;
      },
    },
  },
});

/**
 * Redireciona a listagem legada preservando query params e hash.
 * Ex.: /pedidos?status=APPROVED → /ordens-servico?status=APPROVED
 */
function OrderListRedirect() {
  const location = useLocation();
  return <Navigate to={`/ordens-servico${location.search}${location.hash}`} replace />;
}

/**
 * Redireciona rotas alias de detalhe preservando o parâmetro :id, query params e hash.
 * Ex.: /pedidos/abc-123 → /ordens-servico/abc-123
 */
function OrderDetailRedirect() {
  const { id } = useParams<{ id: string }>();
  const location = useLocation();
  const target = id ? `/ordens-servico/${id}` : '/ordens-servico';
  return <Navigate to={`${target}${location.search}${location.hash}`} replace />;
}

/**
 * Redireciona a rota legada /estoque para a experiência unificada /catalogo,
 * preservando query params (ex.: ?needsPurchase=true) e hash.
 */
function CatalogRedirect() {
  const location = useLocation();
  return <Navigate to={`/catalogo${location.search}${location.hash}`} replace />;
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route element={<ProtectedRoute />}>
        <Route path="/" element={<DashboardLayout />}>
          <Route index element={<CatalogPage />} />
          <Route path="catalogo" element={<CatalogPage />} />

          <Route path="orcamentos" element={<BudgetsPage />} />
          <Route path="orcamentos/venda-avulsa" element={<SeparateSalePage />} />
          {/* Módulo de Venda Avulsa de Partes (US-46) */}
          <Route path="venda-avulsa" element={<Navigate to="/vendas/avulsa" replace />} />
          <Route path="vendas/avulsa" element={<PartSaleListPage />} />
          <Route path="vendas/avulsa/nova" element={<PartSaleFormPage />} />
          <Route path="vendas/avulsa/:id" element={<PartSaleFormPage />} />
          <Route path="vendas/partes/nova" element={<Navigate to="/vendas/avulsa/nova" replace />} />
          <Route path="orcamentos/novo" element={<BudgetNewPage />} />
          <Route path="orcamentos/:id" element={<BudgetDetailPage />} />
          <Route path="orcamentos/:id/editar" element={<BudgetEditor />} />
          <Route path="ordens-servico" element={<OrderListPage />} />
          <Route path="ordens-servico/:id" element={<OrderDetailPage />} />
          {/* Aliases legados → redirecionam para a URL canônica /ordens-servico preservando parâmetros */}
          <Route path="pedidos" element={<OrderListRedirect />} />
          <Route path="pedidos/:id" element={<OrderDetailRedirect />} />
          <Route path="work-orders" element={<OrderListRedirect />} />
          <Route path="work-orders/:id" element={<OrderDetailRedirect />} />

          {/* Rotas oficiais da Gestão Fabril / Painel Kanban (US-18) */}
          <Route path="producao" element={<ProductionKanbanPage />} />
          <Route path="producao/kanban" element={<ProductionKanbanPage />} />

          <Route
            path="dashboard"
            element={
              <PlaceholderPage
                title="Dashboard Gerencial"
                icon="dashboard"
                description="Painel com visão geral dos orçamentos gerados, taxas de conversão e indicadores de desempenho."
              />
            }
          />
          <Route
            path="kanban"
            element={
              <PlaceholderPage
                title="Kanban de Orçamentos"
                icon="view_kanban"
                description="Fluxo visual para acompanhamento de propostas em elaboração, enviadas, aprovadas e em fabricação."
              />
            }
          />
          <Route path="estoque" element={<CatalogRedirect />} />

          <Route path="produtos" element={<ProductsPage />} />
          <Route path="produtos/novo" element={<ProductBuilderPage />} />
          <Route path="produtos/:id/editar" element={<ProductBuilderPage />} />

          <Route path="clientes" element={<CustomerHubPage />} />
          <Route
            path="financeiro"
            element={
              <PlaceholderPage
                title="Módulo Financeiro"
                icon="payments"
                description="Controle de contas a receber, faturamento de projetos, custos de insumos e margens de lucro."
              />
            }
          />
          <Route
            path="configuracoes"
            element={
              <PlaceholderPage
                title="Configurações do Sistema"
                icon="settings"
                description="Parâmetros gerais do AlumiGest, dados da empresa, permissões de usuários e preferências."
              />
            }
          />

          <Route
            path="*"
            element={
              <PlaceholderPage
                title="Página em Desenvolvimento"
                icon="construction"
                description="Esta funcionalidade está programada para implementação nas próximas etapas do AlumiGest."
              />
            }
          />
        </Route>
      </Route>
    </Routes>
  );
}

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <Toaster
        position="top-right"
        toastOptions={{ style: { zIndex: 999999 } }}
        containerStyle={{ zIndex: 999999 }}
      />
      <BrowserRouter>
        <AuthProvider>
          <AppRoutes />
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  );
}

export default App;
