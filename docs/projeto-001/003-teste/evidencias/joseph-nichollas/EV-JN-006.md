# EV-JN-006 — Painel Kanban de Produção, Filtros, Métricas, Hooks `useOrders` e Cliente `ordersApi`

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Frontend + V8 Coverage (`EV-JN-006-fe.log`)](./logs/EV-JN-006-fe.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 37/37 testes Vitest · 0 falhas · 0 erros · 100,0% Stmts/Funcs/Lines em `ProductionKanbanFilters` e `ProductionKanbanMetrics` · 91,11% Lines em `useOrders.ts`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-006` |
| **Casos de Teste Cobertos** | `CT-JN-006` (**1 CT formal** cobrindo Kanban, filtros, métricas, hooks TanStack Query e downloads PDF/BPLB) |
| **Registro de Execução** | `EXC-JN-002` (Revalidado na baseline `develop` em `05/12/2026 22:58:14 -03:00`) |
| **Requisitos Relacionados** | `RF011`, `RF012` (Painel Kanban de Produção US-18.5, Fluxo de O.S. e Invalidação Reativa de Estoque US-21.2) |
| **Defeito Associado** | Nenhum em aberto (`—`; regressão `BUG-485` de desserialização de erro Blob HTTP 422/404 coberta em `ordersApi.test.ts`) |
| **Técnicas de Teste** | Transição de Estados, Particionamento em Classes de Equivalência (PCE) e Teste de Integração de Hooks/API |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Execução Real Vitest 5 e Cobertura V8

### Comando Executado
```powershell
Set-Location frontend
npx vitest run src/__tests__/pages/ProductionKanbanPage.test.tsx src/__tests__/features/orders/useOrders.test.tsx src/__tests__/features/orders/services/ordersApi.test.ts --reporter=verbose --coverage
```

### Resultado por Suíte (Execução Real — `logs/EV-JN-006-fe.log`)

| Arquivo de Teste (Permalink `develop`) | Camada | Testes | Falhas | Status |
|---|:---:|:---:|:---:|:---:|
| [`ProductionKanbanPage.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/ProductionKanbanPage.test.tsx) | Componente / Página React | **13** *(12 originais US-18.5 + 1 banner de alerta de estoque na `develop`)* | 0 | 🟢 **PASS** |
| [`useOrders.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/useOrders.test.tsx) | Hooks TanStack Query | **16** *(14 da baseline inicial + 2 de invalidação reativa de estoque US-21.2)* | 0 | 🟢 **PASS** |
| [`ordersApi.test.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/services/ordersApi.test.ts) | Serviço HTTP (`axios-mock-adapter`) | **8** | 0 | 🟢 **PASS** |
| **TOTAL `EV-JN-006`** | **Vitest 5 + RTL + Happy-DOM** | **37** | **0** | 🟢 **100% PASS (`12,19 s`)** |

### Cobertura de Código V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`ProductionKanbanFilters.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/production/components/ProductionKanbanFilters.tsx) | **100,0%** | **100,0%** | **100,0%** | **100,0%** |
| [`ProductionKanbanMetrics.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/production/components/ProductionKanbanMetrics.tsx) | **100,0%** | **86,66%** | **100,0%** | **100,0%** |
| [`useOrders.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/hooks/useOrders.ts) | **85,41%** | **39,13%** | **94,73%** | **91,11%** |
| [`deadlineUtils.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/production/utils/deadlineUtils.ts) | **83,33%** | **70,00%** | **100,0%** | **92,85%** |
| [`ProductionStockAlertBanner.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/production/components/ProductionStockAlertBanner.tsx) | **76,19%** | **48,57%** | **66,66%** | **80,00%** |
| [`kanbanUtils.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/production/utils/kanbanUtils.ts) | **66,66%** | **45,45%** | **66,66%** | **75,00%** |
| [`ordersApi.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/services/ordersApi.ts) | **43,10%** | **30,76%** | **35,00%** | **44,64%** |

> [!NOTE]
> Conforme configuração oficial de cobertura do projeto ([`frontend/vitest.config.ts#L34`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/vitest.config.ts#L34)), o diretório `src/pages/**` (onde reside `ProductionKanbanPage.tsx`) é excluído da agregação global de cobertura; os componentes filhos (`ProductionKanbanFilters`, `ProductionKanbanMetrics`, `ProductionStockAlertBanner`) e utilitários exercitados pelos 13 testes da página são medidos diretamente na tabela acima.

---

## 3. Matriz Detalhada de Cenários Validados e Permalinks (`develop`)

| CT | Comportamento / Regra Validada | Permalink Real no Código (`develop`) | Asserção-Chave | Status |
|:---:|---|---|---|:---:|
| **`CT-JN-006`** | Renderização do cabeçalho, breadcrumb, métricas executivas (`20 peças`, `2` urgentes, `66.7%` no prazo), filtros e colunas Kanban | [`ProductionKanbanPage.test.tsx#L113-L139`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/ProductionKanbanPage.test.tsx#L113-L139) | `metric-ontime-rate` = `66.7%` | 🟢 PASS |
| **`CT-JN-006`** | Filtragem reativa em tempo real por código da O.S. (`OS-2026-0001`), nome do cliente (`Alvorada`), prazo (`LATE`/`CRITICAL`/`NORMAL`) e etapa (`IN_PRODUCTION`) | [`ProductionKanbanPage.test.tsx#L141-L196`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/ProductionKanbanPage.test.tsx#L141-L196) | `filter-counter-badge` = `1 de 3` | 🟢 PASS |
| **`CT-JN-006`** | Reset completo dos filtros (`btn-clear-all-filters`), limpeza do campo de texto (`btn-clear-search-text`), `refetchKanban`, `window.print` e navegação para detalhes da O.S. | [`ProductionKanbanPage.test.tsx#L198-L266`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/ProductionKanbanPage.test.tsx#L198-L266) | `mockNavigate('/ordens-servico/ord-1')` | 🟢 PASS |
| **`CT-JN-006`** | Tratamento de falha da API (`kanban-error-state` + retry sem scroll duplo) e faixa de alertas fabris para insumos em falta (`NEED_PURCHASE`) | [`ProductionKanbanPage.test.tsx#L268-L338`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/ProductionKanbanPage.test.tsx#L268-L338) | CTA `/catalogo?needsPurchase=true` | 🟢 PASS |
| **`CT-JN-006`** | Hooks de consulta, conversão de orçamento (`US-13.3`), comprovante PDF (`US-16.1`) e etiquetas térmicas (`US-17.4`) | [`useOrders.test.tsx#L35-L279`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/useOrders.test.tsx#L35-L279) | 12/12 hooks e toasts validados | 🟢 PASS |
| **`CT-JN-006`** | Invalidação reativa do cache de pedidos e estoque (`orders`, `stock-balances`, `stock-item`, `stock-movements`) ao converter, avançar (`WAITING_PRODUCTION`), concluir (`COMPLETED`) ou cancelar O.S. | [`useOrders.test.tsx#L281-L392`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/useOrders.test.tsx#L281-L392) | `invalidateSpy` nas 5 chaves de cache | 🟢 PASS |
| **`CT-JN-006`** | Downloads binários PDF/BPLB (`GET`/`POST` com `customLeaves`) e desserialização de erros HTTP `422`/`404` encapsulados em `Blob` (`BUG-485`) | [`ordersApi.test.ts#L21-L147`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/services/ordersApi.test.ts#L21-L147) | 8/8 cenários HTTP/Blob validados | 🟢 PASS |

### Trecho Auditado — Invalidação Reativa de Cache (`useOrders.test.tsx#L366-L391`)
```ts
it('useUpdateOrderStatus deve invalidar queries de estoque ao avançar O.S. para WAITING_PRODUCTION', async () => {
  // ...
  result.current.mutate('WAITING_PRODUCTION');
  await waitFor(() => expect(result.current.isSuccess).toBe(true));

  expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['orders'] });
  expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['order', 'order-4'] });
  expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['stock-balances'] });
  expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['stock-item'] });
  expect(invalidateSpy).toHaveBeenCalledWith({ queryKey: ['stock-movements'] });
});
```

---

## 4. Artefatos e Links Diretos

- 📄 **Log completo da execução (37/37 testes + tabela V8):** [`logs/EV-JN-006-fe.log`](./logs/EV-JN-006-fe.log)
- 📑 **Evidência complementar de Pedidos & Conversão (BE + FE):** [`EV-JN-005.md`](./EV-JN-005.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
