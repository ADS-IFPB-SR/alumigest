# EV-HC-007 — Frontend Vitest: O.S., Kanban, Venda Avulsa e Interceptor HTTP/Blob (`DF-HC-003` + Oxlint)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Frontend (`EV-HC-fe-vitest.log`)](./logs/EV-HC-fe-vitest.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO *(revalidado após `DF-HC-003`)* — 57/57 testes Vitest `5.0.0` (5 arquivos) · 0 falhas · `OrderProductionCard` e `OrderFinancialSummaryCard` com `100,0%` Lines · `lib/api.ts` com `93,47%` Lines · `usePartCalculation` com `86,48%` Lines · Oxlint `0 errors`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-007` |
| **Casos de Teste Cobertos** | `CT-HC-009`, `CT-HC-012`, `CT-HC-030`, `CT-HC-031`, `CT-HC-032`, `CT-HC-033`, `CT-HC-034` (**7 CTs**) |
| **Registro de Execução** | `EXC-HC-003` (Revalidado integralmente na baseline `develop` em `06/12/2026 15:06 -03:00`) |
| **Requisitos Relacionados** | `FS004` (`RF010`, `RF011`), `FS005` (`RF013`), `FS006` (`RF018`), `RNF003` e `RNF004` |
| **Defeito Associado** | `DF-HC-003` — **Resolvido e Revalidado** (`#439` enum condição de pagamento e `BUG-485` erro JSON em `Blob` sem MIME) |
| **Técnicas de Teste** | Equivalência, Valor limite, Tabela de decisão, Transição de estados, Cobertura e Descoberta de erro (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` |

---

## 2. Execução Real Frontend (Vitest 5 + RTL + V8 Coverage + Oxlint)

### Comandos Executados
```powershell
Set-Location frontend
npx.cmd vitest run src/__tests__/features/orders/OrderFinancialSummaryCard.test.tsx src/__tests__/features/production/OrderProductionCard.test.tsx src/__tests__/features/part-sales/GlassItemFields.test.tsx src/__tests__/features/part-sales/usePartCalculation.test.tsx src/__tests__/lib/api.test.ts --reporter=verbose --coverage
npm.cmd run lint
```

### Qualidade Estática (`oxlint`)
```text
> frontend@0.0.0 lint
> oxlint

Found 1 warning and 0 errors.
Finished in 56ms on 437 files with 166 rules using 12 threads.
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Log |
|---|:---:|:---:|:---:|:---:|---|
| [`OrderFinancialSummaryCard.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/OrderFinancialSummaryCard.test.tsx) | Componente O.S. (`#439`) | **3** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| [`OrderProductionCard.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/production/OrderProductionCard.test.tsx) | Componente Kanban (`#500`, `#504`, `US-21.4`) | **25** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| [`GlassItemFields.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/GlassItemFields.test.tsx) | Componente Venda Avulsa (`US-46.3`) | **6** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| [`usePartCalculation.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/usePartCalculation.test.tsx) | Hook Reativo (`AbortController`) | **5** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| [`api.test.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/lib/api.test.ts) | Cliente HTTP / Interceptors (`BUG-485`) | **18** | 0 | 0 | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) |
| **TOTAL `EV-HC-007`** | **Frontend (Vitest 5 + RTL)** | **57** | **0** | **0** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — Vitest V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`OrderProductionCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/production/components/OrderProductionCard.tsx) | **100,0%** | **86,36%** | **100,0%** | **100,0%** |
| [`OrderFinancialSummaryCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/OrderFinancialSummaryCard.tsx) | **100,0%** | **68,42%** | **100,0%** | **100,0%** |
| [`lib/api.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/lib/api.ts) | **93,47%** | **92,30%** | **100,0%** | **93,47%** |
| [`usePartCalculation.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/part-sales/hooks/usePartCalculation.ts) | **86,48%** | **69,44%** | **100,0%** | **86,48%** |
| [`GlassItemFields.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/part-sales/components/GlassItemFields.tsx) | **60,00%** | **62,50%** | **60,00%** | **60,00%** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| CT | Arquivo / Escopo | Comportamentos Validados | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **`CT-HC-009` / `030`** | `OrderFinancialSummaryCard.test.tsx` (3) | Formatação de `A_VISTA_PIX` (`'À Vista (PIX / Dinheiro)'`), fallback seguro exibindo enum desconhecido (`CARTAO_BNDES_10X_SEM_JUROS`) e omissão da seção quando ausente (`#439`) | [`OrderFinancialSummaryCard.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/OrderFinancialSummaryCard.test.tsx) | 🟢 PASS |
| **`CT-HC-009` / `031`** | `OrderProductionCard.test.tsx` (13 cenários) | Soma real de peças físicas (`10 PEÇAS`, `BUG #500`), singular/plural, badges de prazo (`Atrasado`, `Prazo Crítico`, oculto em `COMPLETED`) e robustez defensiva para `items: []` / quantidade ausente | [`OrderProductionCard.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/production/OrderProductionCard.test.tsx) | 🟢 PASS |
| **`CT-HC-009` / `032`** | `OrderProductionCard.test.tsx` (12 cenários) | Drag-and-drop (`draggable`, `dragstart`/`dragend`), botão touch `'Iniciar Produção'`/`'Finalizar'` com `stopPropagation` (`BUG-504`) e tags/tooltips Make-to-Order (`NEED_PURCHASE`, `IN_STOCK`, `ORDER_POINT` — `US-21.4`) | [`OrderProductionCard.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/production/OrderProductionCard.test.tsx) | 🟢 PASS |
| **`CT-HC-012` / `033`** | `GlassItemFields.test.tsx` (6) + `usePartCalculation.test.tsx` (5) | Badge `Vidro (m²)`, aviso de piso mínimo `0,25 m²`, painel de área/BRL, inputs `disabled`, debounce, `AbortController` descartando respostas stale/unmount e erro amigável | [`GlassItemFields.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/GlassItemFields.test.tsx) | 🟢 PASS |
| **`CT-HC-012` / `034`** | `api.test.ts` (18 execuções na suíte) | Desenvelopamento de `ApiResponse`, preservação de `Blob` PDF válido e extração de JSON de erro HTTP `422` em `Blob` com `type: ''` / `octet-stream` (`BUG-485`) | [`api.test.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/lib/api.test.ts) | 🟢 PASS |

---

## 5. Registro de Defeito da 1ª Rodada e Revalidação (`DF-HC-003`)

> [!IMPORTANT]
> **`DF-HC-003` — Enum Cru de Condição de Pagamento (`#439`) e Falha na Extração de Erro JSON em `Blob` (`BUG-485`)**
> - **Problemas:** (1) `OrderFinancialSummaryCard` exibia o enum cru `A_VISTA_PIX` na interface da O.S.; (2) respostas HTTP `422` em downloads `responseType: 'blob'` com `type: ''` não tinham a mensagem JSON extraída pelo interceptor Axios.
> - **Correção e Regressão:** Mapeamento de rótulos com fallback seguro em `OrderFinancialSummaryCard.test.tsx` (`3/3`, `100%` linhas) e parser resiliente de `Blob` em `api.test.ts` (`93,47%` linhas).

---

## 6. Artefatos e Links Diretos

- 📄 **Log completo Frontend (81/81 Vitest + V8 Coverage + Oxlint 0 erros):** [`logs/EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log)
- 📑 **Evidência complementar Backend (Venda Avulsa `0,25 m²`):** [`EV-HC-005.md`](./EV-HC-005.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)