# EV-JN-011 — Modal de Perdas/Sucata (`ScrapLossModal`), `StockAlertBadge`, Hooks/API de Estoque, Oxlint, Build e Inspeção ao Vivo (PR #604 / DF-JN-005)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Vitest + V8 + Oxlint + Build (`EV-JN-011-fe.log`)](./logs/EV-JN-011-fe.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO *(revalidado após correção de `DF-JN-005`)* — 50/50 testes Vitest · 0 falhas · `ScrapLossModal.tsx` com 98,70% Stmts / 100,0% Lines · `stockSchema.ts` com 100,0% · Oxlint `0 errors` · Build `tsc -b && vite build` OK · Inspeção ao vivo no Chromium validada**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-011` |
| **Casos de Teste Cobertos** | `CT-JN-012`, `CT-JN-031`, `CT-JN-032`, `CT-JN-033`, `CT-JN-034`, `CT-JN-045` (**6 CTs**) |
| **Registros de Execução** | `EXC-JN-004` (Automatizado) e `EXC-JN-005` (Validação Manual ao Vivo no Chromium em `19/11/2026`, revalidado na `develop` em `05/12/2026 23:00:20 -03:00`) |
| **Requisitos Relacionados** | `RF016`, `RNF003`, `RNF004` (Modal de Perdas/Sucata US-21.7, Badges de Alerta Make-to-Order US-21.4/US-22.1 e Acessibilidade/Tema Escuro) |
| **Pull Request de Origem** | [PR #604 — `feat(stock): [US-21.7] Endpoint de Movimentações Manuais & Modal de Perdas/Sucata (#577)`](https://github.com/ADS-IFPB-SR/alumigest/pull/604) *(MERGED em `19/11/2026`, merge commit `6bacb57a`; correções de review nos commits `3636b0ad` e `0b0cdffb`)* |
| **Defeito Associado (1ª Rodada)** | `DF-JN-005` — **Resolvido e Revalidado** *(aviso falso RN-03 sem insumo selecionado, ausência de loading/erro no `<select>`, autofill em dark mode e acessibilidade `<dialog>` / SonarQube `S3776` & `S6819`)* |
| **Técnicas de Teste** | Análise de Valor Limite (BVA), Particionamento em Classes de Equivalência (PCE), Transição de Estados, Suposição de Erro e Inspeção Manual Exploratória ao Vivo |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Qualidade Estática (`oxlint`) e Build de Produção (`tsc -b && vite build`)

Saída real capturada na baseline `develop` (`adbe6ac0`) em `05/12/2026 23:00:20 -03:00` (integral em [`logs/EV-JN-011-fe.log`](./logs/EV-JN-011-fe.log)):

```text
> frontend@0.0.0 lint
> oxlint

Found 1 warning and 0 errors.
Finished in 278ms on 437 files with 166 rules using 12 threads.

> frontend@0.0.0 build
> tsc -b && vite build

vite v8.2.1 building client environment for production...
transforming...✓ 2206 modules transformed.
dist/index.html                     0.47 kB │ gzip:   0.30 kB
dist/assets/index-1z6xvGPT.css     89.10 kB │ gzip:  15.55 kB
dist/assets/index-CHw6CwB2.js   1,201.26 kB │ gzip: 305.39 kB
✓ built in 7.50s
```

---

## 3. Execução Real Vitest 5 e Cobertura V8

### Comando Executado
```powershell
Set-Location frontend
npx vitest run src/__tests__/features/stock/ScrapLossModal.test.tsx src/__tests__/features/stock/StockAlertBadge.test.tsx src/__tests__/features/stock/stockApi.test.ts src/__tests__/features/stock/useStock.test.tsx --reporter=verbose --coverage
```

### Resultado por Suíte (Execução Real — `logs/EV-JN-011-fe.log`)

| Arquivo de Teste (Permalink `develop`) | Camada | Testes | Falhas | Status |
|---|:---:|:---:|:---:|:---:|
| [`ScrapLossModal.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx) | Componente React (`US-21.7`) | **15** | 0 | 🟢 **PASS** |
| [`StockAlertBadge.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/StockAlertBadge.test.tsx) | Componente React (`US-21.1`/`21.4`/`22.1`) | **15** *(4 modo padrão do PR `#604` + 11 de Catálogo/Kanban na `develop`)* | 0 | 🟢 **PASS** |
| [`stockApi.test.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/stockApi.test.ts) | Cliente HTTP | **8** *(7 do PR `#604` + 1 alerta de O.S. `US-21.4`)* | 0 | 🟢 **PASS** |
| [`useStock.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/useStock.test.tsx) | Hooks TanStack Query | **12** *(7 do PR `#604` + 5 Kardex/alerta O.S. na `develop`)* | 0 | 🟢 **PASS** |
| **TOTAL `EV-JN-011`** | **Vitest 5 + RTL + Happy-DOM** | **50** *(33 no PR `#604` → 50 na `develop`)* | **0** | 🟢 **100% PASS (`7,08 s`)** |

### Cobertura de Código V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`stockSchema.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/stock/schemas/stockSchema.ts) | **100,0%** | **100,0%** | **100,0%** | **100,0%** |
| [`ScrapLossModal.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/stock/components/ScrapLossModal.tsx) | **98,70%** | **91,00%** | **100,0%** | **100,0%** |
| [`StockAlertBadge.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/stock/components/StockAlertBadge.tsx) | **94,59%** | **84,05%** | **100,0%** | **95,83%** |
| [`stockApi.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/stock/api/stockApi.ts) | **87,50%** | **50,00%** | **88,88%** | **87,50%** |
| [`useStock.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/stock/hooks/useStock.ts) | **63,95%** | **42,85%** | **70,96%** | **63,95%** |
| **Agregado dos 5 módulos-alvo** | **85,03%** | **82,81%** | **84,84%** | **85,24%** |

---

## 4. Matriz Detalhada por Caso de Teste e Permalinks (`develop`)

| CT | Cenário / Regra Validada | Permalink Real no Código (`develop`) | Asserção / Resultado | Status |
|:---:|---|---|---|:---:|
| **`CT-JN-012`** | Renderização do `<dialog>` nativo (`role="dialog"`, `aria-modal="true"`, `aria-labelledby="scrap-loss-title"`), BVA de quantidade `0`, aviso visual RN-03 (`15 > 10`), presets de motivo, submissão `onConfirm` / `stockApi.registerMovement`, `Escape` e seleção dinâmica de insumo | [`ScrapLossModal.test.tsx#L51-L364`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L51-L364) | 11/11 cenários base aprovados | 🟢 PASS |
| **`CT-JN-031`** | `StockAlertBadge` renderizando os 4 estados padrão (`Em Dia`, `Ponto de Pedido`, `Comprar (12 m²)` e `Comprar`), além das variantes `catalog` e `kanban` com tooltip via portal e modo escuro | [`StockAlertBadge.test.tsx#L10-L44`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/StockAlertBadge.test.tsx#L10-L44) *(+ `#L46-L242`)* | 15/15 badges/tooltips aprovados | 🟢 PASS |
| **`CT-JN-032`** | **Regressão `DF-JN-005`:** Digitar quantidade `2` sem `materialId` selecionado **não** dispara aviso falso RN-03; exibe `"Aguardando seleção de insumo"` | [`ScrapLossModal.test.tsx#L366-L398`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L366-L398) | `queryByText(/é maior que o saldo físico/)` ausente | 🟢 PASS |
| **`CT-JN-033`** | **Regressão `DF-JN-005`:** Estados assíncronos de `useStockBalances`: `<select>` desabilitado em `isLoading`; erro inline (`[data-testid="select-scrap-error"]`) e botão `"Tentar novamente"` (`btn-retry-balances`) recuperando a lista | [`ScrapLossModal.test.tsx#L400-L451`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L400-L451) | Loading + retry 100% validados | 🟢 PASS |
| **`CT-JN-034`** | Bloqueio de botões/inputs durante `onConfirm` assíncrono (`formState.isSubmitting` → `"Registrando..."`) e rejeição BVA de justificativa com 4 caracteres (`"Erro"`) | [`ScrapLossModal.test.tsx#L132-L157`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L132-L157) e [`#L453-L487`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L453-L487) | Anti-duplo clique e BVA `< 5` chars aprovados | 🟢 PASS |
| **`CT-JN-045`** | Inspeção manual ao vivo no Chromium em `http://localhost:5173/estoque` contra API `localhost:8081` + PostgreSQL 16.14 (`VID-TEMP-8MM-INC` 25 M2 e `ALU-SUP-BRANCO` 40 METRO): `<dialog open>` ARIA, dark mode sem flash de autofill, aviso RN-03 e HTTP `422` real | Captura ao vivo abaixo (`./anexos/ev-jn-011-scrap-loss-modal-chromium.png`) | Validado ao vivo (`EXC-JN-005`) | 🟢 PASS |

---

## 5. Registro de Defeito da 1ª Rodada e Revalidação (`DF-JN-005`)

> [!IMPORTANT]
> **`DF-JN-005` — Resolvido e Revalidado no Code Review do [PR #604](https://github.com/ADS-IFPB-SR/alumigest/pull/604) (Commits `3636b0ad` e `0b0cdffb`)**
>
> - **Defeitos detectados na 1ª rodada (`EXC-JN-004`/`EXC-JN-005`):**
>   1. Ao digitar `2` no campo de quantidade antes de escolher um insumo no `<select>`, o modal disparava aviso falso de saldo insuficiente (`RN-03`, `0 UN`);
>   2. `useStockBalances` não tratava os estados `isLoading` e `isError` no seletor de insumos;
>   3. O autofill do navegador clareava o campo de documento de referência em modo escuro;
>   4. O SonarQube apontou complexidade cognitiva `18` (`S3776`) e uso de `div[role="dialog"]` em vez do elemento semântico nativo (`S6819`).
> - **Correções aplicadas e travadas por regressão automatizada:**
>   - Guarda explícita `hasMaterialSelected` (coberta por [`CT-JN-032` / `ScrapLossModal.test.tsx#L366-L398`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L366-L398));
>   - Estados de carregamento, erro inline e botão `"Tentar novamente"` (cobertos por [`CT-JN-033` / `ScrapLossModal.test.tsx#L400-L451`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/stock/ScrapLossModal.test.tsx#L400-L451));
>   - Migração para elemento nativo `<dialog open>` com `aria-modal="true"` e `aria-labelledby="scrap-loss-title"`, extração de helpers reduzindo complexidade cognitiva e `autoComplete="off"` preservando o tema escuro.

---

## 6. Evidência Visual Real ao Vivo no Chromium (`CT-JN-045` / `EXC-JN-005`)

Captura real obtida no navegador **Chromium** em `http://localhost:5173/estoque` conectado à API local `http://localhost:8081/api/v1/stock` e PostgreSQL 16.14, comprovando o `<dialog>` em modo escuro M3, a seleção dinâmica do insumo real (`VID-TEMP-8MM-INC`), os presets de justificativa e o feedback visual imediato de validação `RN-03`:

![Inspeção ao vivo no Chromium do ScrapLossModal em modo escuro com validação RN-03](./anexos/ev-jn-011-scrap-loss-modal-chromium.png)

### Galeria Completa da Inspeção ao Vivo (`localhost:5173/estoque` — Light/Dark Mode & RN-03)

1. **Tela Unificada de Materiais & Estoque (`/estoque`):**
   ![Tela Unificada de Materiais e Estoque em localhost](./anexos/ev-jn-011-estoque-unificado.jpg)
2. **Registro de Perda / Sucata (`ALU-SUP-BRANCO`, Light Mode):**
   ![Modal Registrar Perda e Sucata em modo claro](./anexos/ev-jn-011-modal-perda-light.png)
3. **Alerta Preventivo RN-03 (`39 > 38 METRO`, Light Mode):**
   ![Validação preventiva RN-03 no modal em modo claro](./anexos/ev-jn-011-modal-rn03-light.png)
4. **Alerta Preventivo RN-03 (`399 > 38 METRO`, Dark Mode) & Correção de Autofill:**
   ![Validação preventiva RN-03 no modal em modo escuro](./anexos/ev-jn-011-modal-rn03-dark.png)
   ![Detalhe da correção de autofill no campo Doc. Referência em modo escuro](./anexos/ev-jn-011-autofill-dark-fix.png)

---

## 7. Artefatos e Links Diretos

- 📄 **Log completo da execução (50/50 Vitest + V8 + Oxlint 0 erros + Build OK):** [`logs/EV-JN-011-fe.log`](./logs/EV-JN-011-fe.log)
- 🖼️ **Captura real ao vivo no Chromium (`ScrapLossModal`):** [`anexos/ev-jn-011-scrap-loss-modal-chromium.png`](./anexos/ev-jn-011-scrap-loss-modal-chromium.png)
- 🔀 **Pull Request no GitHub:** [PR #604 (MERGED)](https://github.com/ADS-IFPB-SR/alumigest/pull/604)
- 📑 **Evidência complementar Backend + Checkstyle (US-21.1 / US-21.7):** [`EV-JN-010.md`](./EV-JN-010.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
