# EV-JN-008 — Suíte E2E Cypress da Central 360° do Cliente (`US-47`: Busca, KPIs, Orçamentos, O.S., Esquadrias em mm, PDF, Etiquetas e Dark Mode)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Cypress E2E (`EV-JN-008-cypress.log`)](./logs/EV-JN-008-cypress.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 12/12 cenários Cypress E2E (`TC-47-HP01..07`, `SP01..03`, `EC01..02`) · 0 falhas · `19 s` em Electron 138 headless contra build de produção (`vite preview`) · 3 capturas visuais reais anexadas**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-008` |
| **Casos de Teste Cobertos** | `CT-JN-008`, `CT-JN-035`, `CT-JN-036`, `CT-JN-037`, `CT-JN-038`, `CT-JN-039`, `CT-JN-040`, `CT-JN-041` (**8 CTs**) |
| **Registro de Execução** | `EXC-JN-003` (Revalidado na baseline `develop` em `05/12/2026 22:58:02 -03:00`) |
| **Requisitos Relacionados** | `RF004`, `RF005`, `RF006`, `RNF004` (Central 360° do Cliente `US-47` / Issue [#496](https://github.com/ADS-IFPB-SR/alumigest/issues/496) e Task `US-47.5`) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Teste de Sistema Ponta a Ponta (E2E) com Caminhos Feliz (*Happy Path*), Caminhos Tristes (*Sad Path* / Resiliência) e Casos de Borda (*Edge Cases* / Dark Mode M3) |
| **Documentos Vinculados** | [Matriz de Casos de Teste US-47](../../../../qualidade/casos-de-teste-us47-central-360-clientes.md) · [RET Sprint 08](../../sprint-08/RET-Relatorio_Execucao_Testes_Sprint08.md) |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Execução Real Cypress E2E (`us47_hub_360_cliente.cy.ts`)

### Comando e Ambiente Executados
```powershell
Set-Location frontend
# 1. Build de produção servido localmente:
npx vite preview --host 127.0.0.1 --port 5173 --strictPort

# 2. Execução headless com autenticação mockada (intercepts da suíte):
$env:CYPRESS_mockAuth = "true"
$env:CYPRESS_BASE_URL = "http://127.0.0.1:5173"
npx cypress run --spec "cypress/e2e/customers/us47_hub_360_cliente.cy.ts"
```

### Resumo Real da Execução (`logs/EV-JN-008-cypress.log`)

| Métrica | Valor Real Medido |
|---|---|
| **Spec Executada** | [`frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts) |
| **Framework / Navegador / Runtime** | Cypress `15.21.1` · Electron `138` (headless) · Node `v24.16.0` |
| **Data/Hora Real da Revalidação** | `05/12/2026 22:58:02 -03:00` |
| **Resultado Consolidado** | **12 passing** · **0 failing** · **0 pending** · **0 skipped** (`Duration: 19 seconds`) |

---

## 3. Matriz Completa dos 12 Cenários E2E e Permalinks (`develop`)

| CT (Plano) | Cenário US-47 | Categoria | Descrição Validada no Navegador | Tempo | Permalink Real (`develop`) | Status |
|:---:|:---:|:---:|---|:---:|---|:---:|
| **`CT-JN-035`** | `TC-47-HP01` | Happy Path | Busca dinâmica, seleção na sidebar Master e carregamento do Hero Card + 3 KPIs (`R$ 4.500,00`, `2 O.S.`, `2 Propostas`) | `2560 ms` | [`us47_hub_360_cliente.cy.ts#L264-L289`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L264-L289) | 🟢 PASS |
| **`CT-JN-036`** | `TC-47-HP02` | Happy Path | Aba **Orçamentos** com tabela completa (`ORC-2026-1024`, `ORC-2026-1030`), botão Proposta PDF e link WhatsApp (`wa.me`) | `739 ms` | [`us47_hub_360_cliente.cy.ts#L291-L319`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L291-L319) | 🟢 PASS |
| **`CT-JN-037`** | `TC-47-HP03` | Happy Path | Tabela de **Ordens de Serviço (O.S.)** sem compressão visual em `1366×768` e `1920×1080` | `898 ms` | [`us47_hub_360_cliente.cy.ts#L321-L348`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L321-L348) | 🟢 PASS |
| **`CT-JN-037`** | `TC-47-HP04` | Happy Path | Expansão do cartão de **Esquadrias da O.S.** (`OS-2026-0001`, 2 peças) com medidas nominais (`📐 1200 x 2100 mm`, `📐 600 x 600 mm`) | `982 ms` | [`us47_hub_360_cliente.cy.ts#L350-L374`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L350-L374) | 🟢 PASS |
| **`CT-JN-038`** | `TC-47-HP05` | Happy Path | Emissão e download da **Ficha Técnica A4** (`GET /orders/{id}/production-sheet/pdf`) com toast de sucesso | `962 ms` | [`us47_hub_360_cliente.cy.ts#L376-L391`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L376-L391) | 🟢 PASS |
| **`CT-JN-038`** | `TC-47-HP06` | Happy Path | Abertura e fechamento do modal de **Etiquetas Térmicas (`100×60mm` Elgin L42)** (`[data-testid="thermal-label-modal"]`) | `981 ms` | [`us47_hub_360_cliente.cy.ts#L393-L414`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L393-L414) | 🟢 PASS |
| **`CT-JN-039`** | `TC-47-HP07` | Happy Path | Atalho `"+ Novo Orçamento"` no Hero Card redirecionando para `/orcamentos/novo?clienteId={id}` | `754 ms` | [`us47_hub_360_cliente.cy.ts#L416-L425`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L416-L425) | 🟢 PASS |
| **`CT-JN-040`** | `TC-47-SP01` | Sad Path | Cliente sem histórico comercial (`Beatriz Vasconcelos Nova`): KPIs zerados (`R$ 0,00`, `0 O.S.`, `0 Propostas`) e empty states nas abas | `679 ms` | [`us47_hub_360_cliente.cy.ts#L431-L485`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L431-L485) | 🟢 PASS |
| **`CT-JN-040`** | `TC-47-SP02` | Sad Path | Resiliência a erro HTTP `500` no dashboard preservando a sidebar mestre e exibindo fallback elegante | `7697 ms` | [`us47_hub_360_cliente.cy.ts#L487-L504`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L487-L504) | 🟢 PASS |
| **`CT-JN-040`** | `TC-47-SP03` | Sad Path | Busca inexistente (`InexistenteXYZ`) no `searchbox` da sidebar exibindo `"Nenhum cliente encontrado."` | `1046 ms` | [`us47_hub_360_cliente.cy.ts#L506-L528`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L506-L528) | 🟢 PASS |
| **`CT-JN-041`** | `TC-47-EC01` | Edge Case | O.S. volumosa (`OS-2026-VOL9`, 9 peças físicas) com rolagem fluida do item 1 (`1000×1200 mm`) ao item 9 (`1400×1600 mm`) | `1053 ms` | [`us47_hub_360_cliente.cy.ts#L534-L579`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L534-L579) | 🟢 PASS |
| **`CT-JN-041`** | `TC-47-EC02` | Edge Case | Consistência visual em **Modo Escuro M3** (`html.dark`, sidebar `bg-surface` em `rgb(45, 49, 51)`) com contraste preservado | `651 ms` | [`us47_hub_360_cliente.cy.ts#L581-L597`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/customers/us47_hub_360_cliente.cy.ts#L581-L597) | 🟢 PASS |

> [!NOTE]
> Em complemento aos 12 cenários E2E (`CT-JN-008`), os componentes React da Central 360° possuem suítes unitárias dedicadas em [`frontend/src/__tests__/features/customers/components/`](https://github.com/ADS-IFPB-SR/alumigest/tree/develop/frontend/src/__tests__/features/customers/components) (`CustomerHubPage`, `CustomerMasterSidebar`, `CustomerHeroCard`, `CustomerKpiGrid`, `CustomerBudgetsTab` e `CustomerOrdersTab`), além dos 17 testes backend documentados em [`EV-JN-007.md`](./EV-JN-007.md).

---

## 4. Evidências Visuais Reais do Hub 360° (Capturas Cypress no Build de Produção)

### 4.1 Visão Principal — Sidebar Master, Hero Card, 3 KPIs e Aba Orçamentos (`TC-47-HP01` / `TC-47-HP02`)
![Hub 360° em modo claro exibindo Sidebar Master, Hero Card, 3 KPIs e Aba Orçamentos](./anexos/ev-jn-008-hub360-kpis-orcamentos.png)

### 4.2 Aba Ordens de Serviço (O.S.) e Detalhamento de Esquadrias em Milímetros (`TC-47-HP03` / `TC-47-HP04`)
![Hub 360° exibindo tabela de Ordens de Serviço e expansão das esquadrias com medidas em milímetros](./anexos/ev-jn-008-hub360-os-esquadrias-mm.png)

### 4.3 Consistência Visual em Modo Escuro com Tokens Semânticos M3 (`TC-47-EC02`)
![Hub 360° em modo escuro M3 comprovando tokens semânticos e contraste adequado](./anexos/ev-jn-008-hub360-dark-mode.png)

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Cypress (12/12 passing, `19 s`):** [`logs/EV-JN-008-cypress.log`](./logs/EV-JN-008-cypress.log)
- 📋 **Matriz de Casos de Teste US-47:** [`docs/qualidade/casos-de-teste-us47-central-360-clientes.md`](../../../../qualidade/casos-de-teste-us47-central-360-clientes.md)
- 📊 **Relatório de Execução de Testes (RET Sprint 08):** [`docs/projeto-001/003-teste/sprint-08/RET-Relatorio_Execucao_Testes_Sprint08.md`](../../sprint-08/RET-Relatorio_Execucao_Testes_Sprint08.md)
- 📑 **Evidência complementar Backend (`ClientHubService` / `ClientHubController`):** [`EV-JN-007.md`](./EV-JN-007.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
