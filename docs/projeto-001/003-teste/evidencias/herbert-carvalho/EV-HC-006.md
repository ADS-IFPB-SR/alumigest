# EV-HC-006 — Frontend Vitest: Orçamentos e Central 360° do Cliente (`BudgetDetailPage`, `statusTheme` e `CustomerHubPage`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Frontend (`EV-HC-fe-vitest.log`)](./logs/EV-HC-fe-vitest.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 24/24 testes automatizados Vitest `5.0.0` (`BudgetDetailPage`: 15 + `statusTheme`: 4 + `CustomerHubPage`: 5) · 0 falhas · V8 `100,0%` linhas em `BudgetFinancialSummaryCard` e `CustomerKpiGrid` · `79,71%` linhas em `CustomerHubPage` · Oxlint `0 errors`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-006` |
| **Casos de Teste Cobertos** | `CT-HC-004`, `CT-HC-005`, `CT-HC-027`, `CT-HC-028`, `CT-HC-029` (**5 CTs**) |
| **Registro de Execução** | `EXC-HC-003` (Revalidado integralmente na baseline `develop` em `06/12/2026 15:06 -03:00`) |
| **Requisitos Relacionados** | `FS002` (`RF005`, `RF006`), `FS003` (`RF007`, `RF008`, `RF009`), `RNF003` e `RNF004` |
| **Defeito Associado** | Nenhum (`—`) *(cobre regressões `#333`, `#372` e `US-15.2`)* |
| **Técnicas de Teste** | Equivalência, Tabela de decisão, Transição de estados, Cobertura e Descoberta de erro (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` |

---

## 2. Execução Real Frontend (Vitest 5 + RTL + V8 Coverage + Oxlint)

### Comandos Executados
```powershell
Set-Location frontend
npx.cmd vitest run src/__tests__/features/budgets/BudgetDetailPage.test.tsx src/__tests__/features/budgets/statusTheme.test.ts src/__tests__/features/customers/components/CustomerHubPage.test.tsx src/__tests__/features/orders/OrderFinancialSummaryCard.test.tsx src/__tests__/features/part-sales/GlassItemFields.test.tsx src/__tests__/features/part-sales/usePartCalculation.test.tsx src/__tests__/features/production/OrderProductionCard.test.tsx src/__tests__/lib/api.test.ts --reporter=verbose --coverage
npm.cmd run lint
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Log |
|---|:---:|:---:|:---:|:---:|---|
| [`BudgetDetailPage.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/budgets/BudgetDetailPage.test.tsx) | Página React (`#333`, `#372`, `US-15.2`) | **15** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| [`statusTheme.test.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/budgets/statusTheme.test.ts) | Utilitário de domínio/UI | **4** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| [`CustomerHubPage.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/customers/components/CustomerHubPage.test.tsx) | Página Hub 360° (`US-47.3/47.4`) | **5** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| **TOTAL `EV-HC-006`** | **Frontend (Vitest 5 + RTL)** | **24** | **0** | **0** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — Vitest V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`BudgetFinancialSummaryCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/budgets/components/BudgetFinancialSummaryCard.tsx) | **100,0%** | **66,66%** | **100,0%** | **100,0%** |
| [`CustomerKpiGrid.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/customers/components/CustomerKpiGrid.tsx) | **100,0%** | **50,00%** | **100,0%** | **100,0%** |
| [`customerHubUtils.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/customers/utils/customerHubUtils.ts) | **74,28%** | **50,00%** | **100,0%** | **96,29%** |
| [`CustomerHubPage.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/customers/components/CustomerHubPage.tsx) | **79,72%** | **67,50%** | **76,47%** | **79,71%** |
| [`BudgetProposalItemCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/budgets/components/BudgetProposalItemCard.tsx) | **75,00%** | **54,16%** | **50,00%** | **75,00%** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| CT | Arquivo / Escopo | Comportamentos Validados | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **`CT-HC-005` / `027`** | `BudgetDetailPage.test.tsx` (10 cenários) | Estados `isLoading` e `isError`, detalhes do cliente, desconto percentual vs. absoluto, troca de abas `Proposta Comercial` / `Romaneio de Peças`, ações de PDF Comercial/Via Técnica e paridade de mão de obra fixa sem multiplicação pela quantidade (`#333` e `#372`) | [`BudgetDetailPage.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/budgets/BudgetDetailPage.test.tsx) | 🟢 PASS |
| **`CT-HC-005` / `028`** | `BudgetDetailPage.test.tsx` (5) + `statusTheme.test.ts` (4) | Abertura do modal de resumo WhatsApp, bloqueio do WhatsApp em `CANCELLED`, remoção do botão obsoleto de imprimir, banner de reabertura de orçamento com O.S. cancelada (`US-15.2`), integridade das 6 chaves de status e fallback seguro `DRAFT` | [`statusTheme.test.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/budgets/statusTheme.test.ts) | 🟢 PASS |
| **`CT-HC-004` / `029`** | `CustomerHubPage.test.tsx` (5 cenários) | Renderização integrada de sidebar, Hero Card, KPIs e aba Orçamentos; troca para aba `Ordens de Serviço`; abertura/download/fechamento do `ThermalLabelModal` (`US-47.4`); download `Blob` de Ficha Técnica com toast de sucesso e tratamento de erro de rede (`US-47.3`) | [`CustomerHubPage.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/customers/components/CustomerHubPage.test.tsx) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Frontend (81/81 Vitest + V8 Coverage + Oxlint 0 erros):** [`logs/EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log)
- 📑 **Evidência complementar Frontend (O.S., Kanban, Venda Avulsa e `api.ts`):** [`EV-HC-007.md`](./EV-HC-007.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)