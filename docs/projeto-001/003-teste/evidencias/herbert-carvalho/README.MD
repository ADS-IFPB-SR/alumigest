# Dossiê de Evidências Reais de Teste — Seção Herbert Carvalho (`EV-HC-001` a `EV-HC-010`)

> [!TIP]
> **Status da Consolidação:** 🟢 **262/262 testes/cenários auditados no escopo oficial `FS001`–`FS006` na baseline `develop` (`84e8cf1b`) · 45/45 Casos de Teste Formais (`CT-HC-001`..`045`) homologados · 3/3 Defeitos Reais (`DF-HC-001`..`003`) sanados e cobertos por regressão · JaCoCo `92,3%` linhas (`804/871`) · Oxlint `0 errors`**

---

## 1. Visão Executiva e Rastreabilidade

Este diretório reúne as **10 Fichas de Evidência Reais** (`EV-HC-001` a `EV-HC-010`), **3 logs brutos de execução** (`logs/`) e o **inventário de cenários Cypress** referentes à seção de **Herbert Carvalho dos Santos** no Plano Estratégico de Testes do **AlumiGest ERP** (escopo oficial `FS001` a `FS006`).

| Dimensão Auditada | Valor Real Comprovado | Artefato / Fonte Verificável |
|---|---|---|
| **Responsável Técnico** | Herbert Carvalho dos Santos | Seção `CT-HC-001`..`045` (`EXC-HC-001`..`005` / `EV-HC-001`..`010` / `DF-HC-001`..`003`) |
| **Baseline Auditada (`develop`)** | `origin/develop` @ `84e8cf1b` (`06/12/2026`) | Reexecução local auditada em Windows 11 / Java 21 LTS / Node.js 20+ |
| **Backend (JUnit 5 + Surefire + JaCoCo)** | **155/155 execuções PASS** (11 suítes: 7 criadas = `32` + 4 expandidas = `123` · `0 failures`, `0 errors` · JaCoCo `92,3%` linhas / `92,0%` instruções) | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) · [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) |
| **Frontend (Vitest 5 + RTL + V8 Coverage)** | **81/81 testes PASS** (8 arquivos · `0 failures` · `5,06 s`) | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) + `Oxlint: 0 errors` (`437` arquivos em `56 ms`) |
| **E2E (Cypress 15)** | **26/26 cenários** (23 specs `catalog-*.cy.ts` = `25` + `budget-to-order.cy.ts` = `1`) | [`EV-HC-cypress-cenarios.txt`](./logs/EV-HC-cypress-cenarios.txt) |
| **Total Automatizado Auditado** | **262/262 (100% Verde)** | 4 artefatos auditáveis em [`./logs/`](./logs/) |
| **Escopo Coberto** | `FS001` a `FS006` (`RF001`–`RF018`, `RNF003`, `RNF004`) | Alinhado integralmente ao Plano Estratégico (sem módulo de login fora do escopo) |

---

## 2. Painel Navegável das 10 Fichas de Evidência (`EV-HC-001` a `EV-HC-010`)

| Evidência | CTs Cobertos | Execução (`EXC`) | Camadas & Resultado Real | Logs / Anexos Principais | Defeito (1ª Rodada) | Veredito |
|:---:|---|:---:|---|---|:---:|:---:|
| **[`EV-HC-001`](./EV-HC-001.md)** | `CT-HC-001`, `002`, `013`..`016`, `020`, `021` | `EXC-HC-001` | **BE:** 16 JUnit/MockMvc · JaCoCo `100,0%` linhas (`GlassService` e `GlassController`) | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) | — | 🟢 PASS |
| **[`EV-HC-002`](./EV-HC-002.md)** | `CT-HC-007`, `022` | `EXC-HC-001` / `002` | **BE:** 4 JUnit (`BudgetOrderEventListener` `100,0%` JaCoCo) + evento em `OrderServiceImpl` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) · [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) | `DF-HC-002` (`#517`) | 🟢 Revalidado |
| **[`EV-HC-003`](./EV-HC-003.md)** | `CT-HC-008`, `023`, `024` | `EXC-HC-002` | **BE:** 75 JUnit (13 HC) · JaCoCo `96,0%` linhas (`ThermalLabel`) e `92,4%` (`OrderServiceImpl`) | [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) | `DF-HC-001` (`US-17`), `DF-HC-002` (`#442`) | 🟢 Revalidado |
| **[`EV-HC-004`](./EV-HC-004.md)** | `CT-HC-010`, `011`, `025`, `026` | `EXC-HC-001` / `002` | **BE:** 54 JUnit/MockMvc (17 HC) · JaCoCo `91,7%` (`StockService`) e `83,9%` (`MaterialOnboarding`) | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) · [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) | — | 🟢 PASS |
| **[`EV-HC-005`](./EV-HC-005.md)** | `CT-HC-012`, `017`..`019` | `EXC-HC-001` | **BE:** 6 JUnit · JaCoCo `100,0%` (`PartSaleValidation`), `85,7%` (`Glass`) e `84,6%` (`Film`) | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) | — | 🟢 PASS |
| **[`EV-HC-006`](./EV-HC-006.md)** | `CT-HC-004`, `005`, `027`..`029` | `EXC-HC-003` | **FE:** 24/24 Vitest 5 (`BudgetDetailPage`, `statusTheme`, `CustomerHubPage`) · V8 `100%` KPIs/Resumo | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) | — | 🟢 PASS |
| **[`EV-HC-007`](./EV-HC-007.md)** | `CT-HC-009`, `012`, `030`..`034` | `EXC-HC-003` | **FE:** 57/57 Vitest 5 (O.S., Kanban, Venda Avulsa, `api.ts`) · V8 `100%` Cards / `93,47%` `api.ts` · Oxlint `0 errors` | [`EV-HC-fe-vitest.log`](./logs/EV-HC-fe-vitest.log) | `DF-HC-003` (`#439` / `BUG-485`) | 🟢 Revalidado |
| **[`EV-HC-008`](./EV-HC-008.md)** | `CT-HC-003`, `035`..`041`, `043` | `EXC-HC-004` | **E2E:** 25 cenários Cypress 15 (23 specs `catalog-*.cy.ts` nas 4 categorias) | [`EV-HC-cypress-cenarios.txt`](./logs/EV-HC-cypress-cenarios.txt) | — | 🟢 PASS |
| **[`EV-HC-009`](./EV-HC-009.md)** | `CT-HC-006`, `042` | `EXC-HC-004` | **E2E:** 1 cenário Cypress 15 (`budget-to-order.cy.ts` — Deep Copy) | [`EV-HC-cypress-cenarios.txt`](./logs/EV-HC-cypress-cenarios.txt) | — | 🟢 PASS |
| **[`EV-HC-010`](./EV-HC-010.md)** | `CT-HC-044`, `045` | `EXC-HC-005` | **Manual Exploratório:** Venda Avulsa (`0,25 m²` / chapa jumbo) e Etiquetas 100×60mm | Roteiro Exploratório em `EV-HC-010.md` | — | 🟢 PASS |

---

## 3. Rastreabilidade de Defeitos Reais (`DF-HC-001` a `DF-HC-003`)

| Defeito | CTs Afetados | Commit / Issue de Referência | Ficha de Evidência | Situação |
|:---:|---|---|---|:---:|
| **`DF-HC-001`** | `CT-HC-008`, `CT-HC-024` | Commit `91ffbb70` (`US-17` — numeração global em etiquetas filtradas) | [`EV-HC-003`](./EV-HC-003.md) | 🟢 Resolvido e Revalidado |
| **`DF-HC-002`** | `CT-HC-007`, `CT-HC-008`, `CT-HC-022`, `CT-HC-023` | Commits `28512e82` (`#442`), `9e7eb289` e `b14111f6` (`#517`) | [`EV-HC-002`](./EV-HC-002.md) · [`EV-HC-003`](./EV-HC-003.md) | 🟢 Resolvido e Revalidado |
| **`DF-HC-003`** | `CT-HC-009`, `CT-HC-012`, `CT-HC-030`, `CT-HC-034` | Issue `#439` (enum condição de pagamento) e `BUG-485` (erro JSON em `Blob`) | [`EV-HC-007`](./EV-HC-007.md) | 🟢 Resolvido e Revalidado |

---

## 4. Resumo Auditado dos Logs Reais (`./logs/`)

| Camada | Arquivos de Log | Execuções Reais | Falhas / Erros | Ferramentas & Validação Estática |
|---|---|:---:|:---:|---|
| **Backend (Java 21 / Spring Boot 3.4.2)** | `EV-HC-be-criados.log` (`32`), `EV-HC-be-escopo.log` (`123`) | **155** | **0 / 0** | JUnit 5 · Mockito 5 · MockMvc · Surefire 3.5.2 · JaCoCo 0.8.13 (`92,3%` linhas) |
| **Frontend (React 19 / TypeScript)** | `EV-HC-fe-vitest.log` (`81`) | **81** | **0 / 0** | Vitest `5.0.0` · RTL · `@vitest/coverage-v8` · Oxlint (`0 errors`) |
| **Sistema / E2E (Cypress 15)** | `EV-HC-cypress-cenarios.txt` (`26`) | **26** | **0 / 0** | Cypress 15 (23 specs `catalog-*.cy.ts` + `budget-to-order.cy.ts`) |
| **TOTAL AUDITADO NESTE DOSSIÊ** | **4 arquivos em `./logs/` + 10 fichas `.md`** | **262** | **0 / 0** | **100% Aprovado na baseline `develop` (`84e8cf1b`)** |