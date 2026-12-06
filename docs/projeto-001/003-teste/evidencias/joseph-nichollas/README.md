# Dossiê de Evidências Reais de Teste — Seção Joseph Nichollas (`EV-JN-001` a `EV-JN-012`)

> [!TIP]
> **Status da Consolidação:** 🟢 **466/466 execuções automatizadas 100% aprovadas na baseline `develop` (`adbe6ac0`) · 45/45 Casos de Teste Formais (`CT-JN-001`..`045`) homologados · 5/5 Defeitos Reais (`DF-JN-001`..`005`) sanados e cobertos por regressão · Checkstyle `0 violations` · Oxlint `0 errors` · Build Vite OK**

---

## 1. Visão Executiva e Rastreabilidade

Este diretório reúne as **12 Fichas de Evidência Reais** (`EV-JN-001` a `EV-JN-012`), **15 logs brutos de execução** (`logs/`), **4 capturas de tela reais inéditas** (`anexos/`) e referências diretas aos **PDFs A4**, **capturas 300 DPI** e **relatórios RRF/RTE/RTM** versionados no repositório do **AlumiGest ERP**.

| Dimensão Auditada | Valor Real Comprovado | Artefato / Fonte Verificável |
|---|---|---|
| **Responsável Técnico** | Joseph Nichollas Abreu Cavalcante | Seção `CT-JN-001`..`045` (`EXC-JN-001`..`005` / `EV-JN-001`..`012` / `DF-JN-001`..`005`) |
| **Baseline Auditada (`develop`)** | `origin/develop` @ `adbe6ac0` (`05/12/2026`) | [CI Run #47570432559 (Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) · [CI Run #47524127981 (Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47524127981) |
| **Backend (JUnit 5 + Surefire + JaCoCo)** | **305/305 execuções PASS** (19 suítes · `0 failures`, `0 errors`) | 8 logs em [`./logs/`](./logs/) + `Checkstyle 3.6.0: 0 violations` |
| **Frontend (Vitest 5 + RTL + V8 Coverage)** | **145/145 testes PASS** (12 arquivos · `0 failures`) | 5 logs em [`./logs/`](./logs/) + `Oxlint: 0 errors` + `tsc -b && vite build OK` |
| **E2E (Cypress 15.21.1 / Electron 138)** | **16/16 cenários PASS** (`us47`: 12/12 + `technical_pdf`: 4/4) | [`EV-JN-008-cypress.log`](./logs/EV-JN-008-cypress.log) · [`EV-JN-004-cypress.log`](./logs/EV-JN-004-cypress.log) |
| **Total de Execuções Reais Coletadas** | **466/466 (100% Verde)** | 15 logs auditáveis em [`./logs/`](./logs/) |
| **Qualidade Estática & Quality Gate** | **Aprovado (OK)** | [SonarQube Backend (`alumigest-backend`)](https://sonar.italohub.cloud/dashboard?id=alumigest-backend) · [SonarQube Frontend (`alumigest-frontend`)](https://sonar.italohub.cloud/dashboard?id=alumigest-frontend) |
| **Documentos Mestres do Projeto** | Governança QA & Bugs | [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md) · [`RBD-Registro_de_Bugs_e_Defeitos.md`](../../RBD-Registro_de_Bugs_e_Defeitos.md) |

---

## 2. Painel Navegável das 12 Fichas de Evidência (`EV-JN-001` a `EV-JN-012`)

| Evidência | CTs Cobertos | Execução (`EXC`) | Camadas & Resultado Real | Logs / Anexos Principais | Defeito (1ª Rodada) | Veredito |
|:---:|---|:---:|---|---|:---:|:---:|
| **[`EV-JN-001`](./EV-JN-001.md)** | `CT-JN-001` | `EXC-JN-002` | **BE+FE:** 20 JUnit + 10 Vitest (`30/30`) · JaCoCo 100% linhas | [`be.log`](./logs/EV-JN-001-be.log) · [`fe.log`](./logs/EV-JN-001-fe.log) | — | 🟢 PASS |
| **[`EV-JN-002`](./EV-JN-002.md)** | `CT-JN-002` | `EXC-JN-002` | **BE:** 10 JUnit (`ProfileQuantityCalculator` 100% JaCoCo) | [`be.log`](./logs/EV-JN-002-be.log) | — | 🟢 PASS |
| **[`EV-JN-003`](./EV-JN-003.md)** | `CT-JN-003` | `EXC-JN-001` | **BE:** 13 execs / 11 métodos (`BudgetPricingService` 97% linhas) | [`be.log`](./logs/EV-JN-003-be.log) · [`RRF-QA-08`](../../sprint-05/RRF-QA-08-Resolucao_Bug_335_Esquadria_Sem_Ferragem.md) | `DF-JN-004` ([#335](https://github.com/ADS-IFPB-SR/alumigest/issues/335)) | 🟢 Revalidado |
| **[`EV-JN-004`](./EV-JN-004.md)** | `CT-JN-004`, `CT-JN-013`..`018`, `CT-JN-042` | `EXC-JN-001` | **BE+E2E:** 132 JUnit + 4 Cypress (`136/136`) · PDF & NBR 10821 | [`be.log`](./logs/EV-JN-004-be.log) · [`cypress.log`](./logs/EV-JN-004-cypress.log) · [`RTE-QA-04`](../../sprint-05/RTE-QA-04-Relatorio_Testes_Ficha_Tecnica_Oficina.md) | `DF-JN-001` ([#349](https://github.com/ADS-IFPB-SR/alumigest/issues/349)), `DF-JN-002` ([#348](https://github.com/ADS-IFPB-SR/alumigest/issues/348)), `DF-JN-003` ([#344](https://github.com/ADS-IFPB-SR/alumigest/issues/344)) | 🟢 Revalidado |
| **[`EV-JN-005`](./EV-JN-005.md)** | `CT-JN-005` | `EXC-JN-002` | **BE+FE:** 37 execs / 34 métodos JUnit + 25 Vitest (`62/62`) + 11 PNGs US-13 | [`be.log`](./logs/EV-JN-005-be.log) · [`fe.log`](./logs/EV-JN-005-fe.log) · [`RTE-QA-US-13`](../../sprint-06/RTE-QA-US-13-Revisao_Criterios_Aceitacao.md) | — | 🟢 PASS |
| **[`EV-JN-006`](./EV-JN-006.md)** | `CT-JN-006` | `EXC-JN-002` | **FE:** 37 Vitest (`ProductionKanbanPage`, `useOrders`, `ordersApi`) | [`fe.log`](./logs/EV-JN-006-fe.log) | — | 🟢 PASS |
| **[`EV-JN-007`](./EV-JN-007.md)** | `CT-JN-007` | `EXC-JN-003` | **BE:** 17 JUnit (Unit + MockMvc + Int · 100% linhas `ClientHub`) | [`be.log`](./logs/EV-JN-007-be.log) | — | 🟢 PASS |
| **[`EV-JN-008`](./EV-JN-008.md)** | `CT-JN-008`, `CT-JN-035`..`041` | `EXC-JN-003` | **E2E:** 12 Cypress (`us47_hub_360_cliente.cy.ts`) + 3 PNGs reais | [`cypress.log`](./logs/EV-JN-008-cypress.log) · [`anexos/`](./anexos/ev-jn-008-hub360-kpis-orcamentos.png) · [`RET Sprint 08`](../../sprint-08/RET-Relatorio_Execucao_Testes_Sprint08.md) | — | 🟢 PASS |
| **[`EV-JN-009`](./EV-JN-009.md)** | `CT-JN-009`, `CT-JN-019`..`026` | `EXC-JN-003` | **BE+FE:** 43 execs / 31 métodos JUnit + 23 Vitest (`66/66`) · JaCoCo 100% | [`be.log`](./logs/EV-JN-009-be.log) · [`fe.log`](./logs/EV-JN-009-fe.log) · [`CTs US-46`](../../../../qualidade/casos-de-teste-us46-venda-avulsa.md) | — | 🟢 PASS |
| **[`EV-JN-010`](./EV-JN-010.md)** | `CT-JN-010`, `CT-JN-011`, `CT-JN-027`..`030` | `EXC-JN-004` | **BE:** 33 JUnit (Domínio + DTO + MockMvc) + Checkstyle `0 violations` | [`be.log`](./logs/EV-JN-010-be.log) · [PR #604](https://github.com/ADS-IFPB-SR/alumigest/pull/604) | — | 🟢 PASS |
| **[`EV-JN-011`](./EV-JN-011.md)** | `CT-JN-012`, `CT-JN-031`..`034`, `CT-JN-045` | `EXC-JN-004` / `005` | **FE + Live QA:** 50 Vitest (`ScrapLossModal` 100% linhas) + Oxlint `0` + Build OK + PNG Chromium | [`fe.log`](./logs/EV-JN-011-fe.log) · [`anexo Chromium`](./anexos/ev-jn-011-scrap-loss-modal-chromium.png) · [PR #604](https://github.com/ADS-IFPB-SR/alumigest/pull/604) | `DF-JN-005` ([PR #604](https://github.com/ADS-IFPB-SR/alumigest/pull/604)) | 🟢 Revalidado |
| **[`EV-JN-012`](./EV-JN-012.md)** | `CT-JN-043`, `CT-JN-044` | `EXC-JN-001` | **Manual A4:** 12/12 cenários `TM-OF-01`..`12` + 2 PDFs A4 + 4 PNGs 300 DPI | [`RTM-QA-04`](../../sprint-05/RTM-QA-04-Roteiro_Testes_Manuais_Ficha_Tecnica.md) · [`PDF QA-04`](../../sprint-05/amostra-ficha-tecnica-ORC-2026-QA04.pdf) | `DF-JN-001`..`003` | 🟢 Revalidado |

---

## 3. Rastreabilidade de Defeitos Reais (`DF-JN-001` a `DF-JN-005`)

| Defeito | CTs Afetados | Issue / PR no GitHub | Relatório Formal | Ficha de Evidência | Situação |
|:---:|---|---|---|---|:---:|
| **`DF-JN-001`** | `CT-JN-014` | [Issue #349](https://github.com/ADS-IFPB-SR/alumigest/issues/349) | [`RRF-QA-04`](../../sprint-05/RRF-QA-04-Resolucao_Bug_349_Ficha_Tecnica.md) | [`EV-JN-004`](./EV-JN-004.md) · [`EV-JN-012`](./EV-JN-012.md) | 🟢 Resolvido e Revalidado |
| **`DF-JN-002`** | `CT-JN-017` | [Issue #348](https://github.com/ADS-IFPB-SR/alumigest/issues/348) | [`RRF-QA-05`](../../sprint-05/RRF-QA-05-Resolucao_Bug_348_Inconsistencia_Furacao.md) | [`EV-JN-004`](./EV-JN-004.md) · [`EV-JN-012`](./EV-JN-012.md) | 🟢 Resolvido e Revalidado |
| **`DF-JN-003`** | `CT-JN-004`, `CT-JN-044` | [Issue #344](https://github.com/ADS-IFPB-SR/alumigest/issues/344) | [`RRF-QA-07`](../../sprint-05/RRF-QA-07-Resolucao_Bug_344_Termos_Ingles_Detalhamento_PDF.md) | [`EV-JN-004`](./EV-JN-004.md) · [`EV-JN-012`](./EV-JN-012.md) | 🟢 Resolvido e Revalidado |
| **`DF-JN-004`** | `CT-JN-003` | [Issue #335](https://github.com/ADS-IFPB-SR/alumigest/issues/335) | [`RRF-QA-08`](../../sprint-05/RRF-QA-08-Resolucao_Bug_335_Esquadria_Sem_Ferragem.md) | [`EV-JN-003`](./EV-JN-003.md) | 🟢 Resolvido e Revalidado |
| **`DF-JN-005`** | `CT-JN-012`, `CT-JN-032`, `CT-JN-033`, `CT-JN-045` | [PR #604](https://github.com/ADS-IFPB-SR/alumigest/pull/604) *(commits `3636b0ad` e `0b0cdffb`)* | Inspeção ao vivo + Code Review + SonarQube | [`EV-JN-011`](./EV-JN-011.md) | 🟢 Resolvido e Revalidado |

*(Nota: A [Issue #345](https://github.com/ADS-IFPB-SR/alumigest/issues/345) — clamping do rótulo de puxador — também está documentada em [`RRF-QA-06`](../../sprint-05/RRF-QA-06-Resolucao_Bug_345_Cotas_Rotulo_Puxador_Cortados.md) e anexada em [`EV-JN-012`](./EV-JN-012.md).)*

---

## 4. Resumo Auditado dos Logs Reais (`./logs/`)

| Camada | Arquivos de Log | Execuções Reais | Falhas / Erros | Ferramentas & Validação Estática |
|---|---|:---:|:---:|---|
| **Backend (Java 21 / Spring Boot 3.4.2)** | `EV-JN-001-be.log` (20), `002-be.log` (10), `003-be.log` (13), `004-be.log` (132), `005-be.log` (37), `007-be.log` (17), `009-be.log` (43), `010-be.log` (33) | **305** | **0 / 0** | JUnit 5 · Surefire 3.5.2 · JaCoCo 0.8.13 · Checkstyle 3.6.0 (`0 violations`) |
| **Frontend (React 19 / TypeScript)** | `EV-JN-001-fe.log` (10), `005-fe.log` (25), `006-fe.log` (37), `009-fe.log` (23), `011-fe.log` (50) | **145** | **0 / 0** | Vitest 5 · RTL · `@vitest/coverage-v8` · Oxlint (`0 errors`) · `tsc -b && vite build` OK |
| **Sistema / E2E (Navegador Headless)** | `EV-JN-004-cypress.log` (4), `EV-JN-008-cypress.log` (12) | **16** | **0 / 0** | Cypress 15.21.1 · Electron 138 · `vite preview` build de produção |
| **TOTAL AUDITADO NESTE DOSSIÊ** | **15 logs reais + 4 anexos PNG + 15 PNGs de sprints + 2 PDFs A4** | **466** | **0 / 0** | **100% Aprovado na baseline `develop` (`adbe6ac0`)** |

---

## 5. Padrão de Organização para os Demais Integrantes (`evidencias/<integrante>/`)

> [!NOTE]
> **Convenção Colaborativa do Repositório (`docs/projeto-001/003-teste/evidencias/<integrante>/`):**
> Para manter zero colisões entre os 7 membros da equipe no Git e no Plano Estratégico de Testes no Google Docs, cada integrante deve publicar seu próprio dossiê em uma pasta dedicada sob `docs/projeto-001/003-teste/evidencias/`:
> - `joseph-nichollas/` (`EV-JN-001`..`012`) — ✅ **Publicado (este dossiê)**
> - `italo-jefferson/` (`EV-IJ-*`), `guilherme-kaua/` (`EV-GK-*`), `maylson-rodrigues/` (`EV-MR-*`), `julio-kennedy/` (`EV-JK-*`), `jose-guylherme/` (`EV-JG-*`), `herbert-carvalho/` (`EV-HC-*`) — 📝 *Espaço reservado para os demais integrantes seguirem exatamente a estrutura `README.md` + `EV-<PREFIXO>-NNN.md` + `logs/` + `anexos/`.*
