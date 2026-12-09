# EV-JN-005 — Conversão de Orçamento em O.S., Detalhes do Pedido, Comprovante PDF e Etiquetas Térmicas

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-JN-005-be.log`)](./logs/EV-JN-005-be.log) · [Log Frontend (`EV-JN-005-fe.log`)](./logs/EV-JN-005-fe.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 62/62 execuções automatizadas (37 execuções / 34 métodos JUnit 5 + 25 testes Vitest) · 0 falhas · 100,0% linhas em `OrderDetailHeader.tsx` e cards de detalhe · 11 capturas reais de homologação US-13 arquivadas**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-005` |
| **Caso de Teste Coberto** | `CT-JN-005` — Conversão de Orçamento em Ordem de Serviço e Emissão de Comprovante PDF |
| **Registro de Execução** | `EXC-JN-002` (Revalidado na baseline `develop` em `05/12/2026`) |
| **Requisitos Relacionados** | `RF010` (Conversão de Orçamento em O.S. `US-13`, Comprovante PDF `US-16.1`, Etiquetas Térmicas `US-17.4/17.5` e Ficha de Fabricação) |
| **Defeito Associado** | Nenhum em aberto (`—`; regressão `BUG #487` de escopo de etiquetas `itemId` vs `ALL` travada em `OrderDetailPage.test.tsx`) |
| **Relatório de Homologação US-13** | [`RTE-QA-US-13-Revisao_Criterios_Aceitacao.md`](../../sprint-06/RTE-QA-US-13-Revisao_Criterios_Aceitacao.md) |
| **Técnicas de Teste** | Particionamento em Classes de Equivalência (PCE), Transição de Estados e Teste de Integração WebMvc / UI |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Execução Real Full-Stack (Backend MockMvc + Frontend Vitest 5)

### Comandos Executados
```powershell
# Backend (JUnit 5 / MockMvc + JaCoCo)
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="OrderControllerTest" jacoco:report

# Frontend (Vitest 5 + V8 Coverage)
Set-Location frontend
npx vitest run src/__tests__/pages/OrderDetailPage.test.tsx src/__tests__/features/orders/OrderDetailHeader.test.tsx --reporter=verbose --coverage
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Métodos / Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`OrderControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java) | WebMvc (MockMvc — 8 classes `@Nested`) | **34 métodos / 37 execuções** | 0 | 0 | `3,451 s` | [`EV-JN-005-be.log`](./logs/EV-JN-005-be.log) |
| [`OrderDetailPage.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/OrderDetailPage.test.tsx) | Página React (`US-13.5`) | **15** | 0 | 0 | `7,910 s` *(conjunto FE)* | [`EV-JN-005-fe.log`](./logs/EV-JN-005-fe.log) |
| [`OrderDetailHeader.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/OrderDetailHeader.test.tsx) | Componente React (`US-16.1`/`17.4`) | **10** | 0 | 0 | *(incluído acima)* | [`EV-JN-005-fe.log`](./logs/EV-JN-005-fe.log) |
| **TOTAL `EV-JN-005`** | **Full-Stack (BE + FE)** | **62 execuções** | **0** | **0** | **`11,361 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real (JaCoCo 0.8.13 + Vitest V8)

### 3.1 Backend — JaCoCo (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`OrderController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/orders/controller/OrderController.java) | **61,4%** (`223/363`) | **62,4%** (`58/93`) | **41,7%** (`10/24`) | **63,6%** (`14/22`) |

### 3.2 Frontend — Vitest V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`OrderDetailHeader.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/OrderDetailHeader.tsx) | **100,0%** | **88,23%** | **100,0%** | **100,0%** |
| [`OrderFinancialSummaryCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/OrderFinancialSummaryCard.tsx) | **100,0%** | **84,21%** | **100,0%** | **100,0%** |
| [`OrderDeliveryTimelineCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/OrderDeliveryTimelineCard.tsx) | **100,0%** | **75,00%** | **100,0%** | **100,0%** |
| [`OrderOriginBudgetCard.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/OrderOriginBudgetCard.tsx) | **100,0%** | **75,00%** | **100,0%** | **100,0%** |
| [`OrderStatusBadge.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/OrderStatusBadge.tsx) | **100,0%** | **50,00%** | **100,0%** | **100,0%** |
| [`CancelOrderModal.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/CancelOrderModal.tsx) | **72,72%** | **53,33%** | **66,66%** | **75,00%** |
| [`ThermalLabelModal.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/orders/components/ThermalLabelModal.tsx) | **57,50%** | **43,70%** | **72,00%** | **57,52%** |

---

## 4. Matriz Detalhada de Testes e Permalinks (`develop`)

### 4.1 Backend — `OrderControllerTest.java` (37 execuções / 34 métodos)

| Grupo `@Nested` | Qtd | Rotas / Regras Validadas | Permalink Real (`develop`) | Status |
|---|:---:|---|---|:---:|
| `FindAllEndpointTests` | 7 | `GET /api/v1/orders`, filtros (`status`, `canal`, `search`, alias `busca`) e aliases legados | [`OrderControllerTest.java#L74-L157`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L74-L157) | 🟢 PASS |
| `ConvertBudgetEndpointTests` | 3 | `POST /api/v1/orders/convert/{budgetId}` e aliases `/from-budget/{budgetId}` e `/api/orders` | [`OrderControllerTest.java#L177-L271`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L177-L271) | 🟢 PASS |
| `FindByIdEndpointTests` | 2 | Consulta individual `200 OK` e `404 Not Found` para UUID inexistente | [`OrderControllerTest.java#L314-L364`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L314-L364) | 🟢 PASS |
| `GerarPdfComprovanteTests` | 2 | `GET /api/v1/orders/{id}/pdf/comprovante` (`200 application/pdf` e `404 Not Found`) | [`OrderControllerTest.java#L377-L397`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L377-L397) | 🟢 PASS |
| `GerarPdfEtiquetasTests` | 7 | Etiquetas térmicas (`200 PDF`, filtro `itemId`, `422` cancelado/sem itens, `404` inexistente) | [`OrderControllerTest.java#L409-L498`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L409-L498) | 🟢 PASS |
| `CancelOrderEndpointTests` | 5 | Cancelamento com justificativa (`200`), validação `< min` / em branco (`400`), `404` e `422` | [`OrderControllerTest.java#L510-L595`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L510-L595) | 🟢 PASS |
| `UpdateProductionStatusEndpointTests` | 8 | Transições `WAITING_PRODUCTION → IN_PRODUCTION → COMPLETED`, `400`, `404` e `422` | [`OrderControllerTest.java#L610-L748`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L610-L748) | 🟢 PASS |
| `ProductionSheetEndpointTests` | 3 | Ficha de Fabricação JSON e PDF (`200 OK` e `404 Not Found`) | [`OrderControllerTest.java#L760-L809`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/controller/OrderControllerTest.java#L760-L809) | 🟢 PASS |

### 4.2 Frontend — `OrderDetailPage.test.tsx` (15) e `OrderDetailHeader.test.tsx` (10)

| Arquivo | Cenários Validados | Permalink Real (`develop`) | Status |
|---|---|---|:---:|
| `OrderDetailPage.test.tsx` (15) | Loading (`#L97`), erro (`#L115`), lock imutável (`#L135`), alerta `CANCELLED` (`#L164`), Ficha de Fabricação (`#L191`), modal/cancelamento sucesso e erro (`#L241`–`#L347`), comprovante PDF (`#L349`), modal etiquetas (`#L372`), CTAs de transição (`#L402`–`#L501`) e regressões `BUG #487` (`itemId` vs `ALL`, `#L503`–`#L591`) | [`OrderDetailPage.test.tsx#L97-L591`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/pages/OrderDetailPage.test.tsx#L97-L591) | 🟢 PASS |
| `OrderDetailHeader.test.tsx` (10) | CTAs contextuais por status (`CREATED`, `WAITING_PRODUCTION`, `IN_PRODUCTION` em `#L28`–`#L115`), comprovante PDF ativo/loading/oculto em `CANCELLED` (`#L117`–`#L167`) e botões de etiquetas térmicas `US-17.4/17.5` (`#L169`–`#L245`) | [`OrderDetailHeader.test.tsx#L28-L245`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/orders/OrderDetailHeader.test.tsx#L28-L245) | 🟢 PASS |

---

## 5. Evidências Visuais Reais — Conversão de Orçamento em O.S. (`US-13` / Sprint 06)

Abaixo estão os 5 registros visuais mais representativos da homologação real de conversão em O.S. ([`RTE-QA-US-13-Revisao_Criterios_Aceitacao.md`](../../sprint-06/RTE-QA-US-13-Revisao_Criterios_Aceitacao.md)), seguidos do índice completo das 11 capturas versionadas em `docs/projeto-001/003-teste/sprint-06/evidencias/us-13/`:

### 5.1 Fluxo Feliz — Orçamento Elegível → Modal de Aprovação → Ordem de Serviço Gerada
![Cenário 1.01 — Orçamento elegível pronto para conversão](../../sprint-06/evidencias/us-13/cenario-1-01-orcamento-elegivel-pronto-para-conversao.png)
![Cenário 1.02 — Modal de aprovação preenchido](../../sprint-06/evidencias/us-13/cenario-1-02-modal-aprovacao-preenchido.png)
![Cenário 1.03 — Ordem de serviço gerada em visualização detalhada](../../sprint-06/evidencias/us-13/cenario-1-03-ordem-servico-gerada-detalhes.png)

### 5.2 Regras Defensivas — Rejeição de Duplicidade (HTTP 409) e Validação de Data Retroativa
![Cenário 3.02 — Rejeição HTTP 409 em tentativa de conversão duplicada](../../sprint-06/evidencias/us-13/cenario-3-02-rejeicao-409-conflito-duplicidade.png)
![Cenário 5.02 — Validação bloqueando data de entrega retroativa](../../sprint-06/evidencias/us-13/cenario-5-02-validacao-data-retroativa-erro.png)

### 5.3 Catálogo Completo das 11 Capturas de Homologação (`sprint-06/evidencias/us-13/`)

| # | Cenário US-13 | Captura Versionada |
|:---:|---|---|
| 1 | Orçamento elegível pronto para conversão | [`cenario-1-01-orcamento-elegivel-pronto-para-conversao.png`](../../sprint-06/evidencias/us-13/cenario-1-01-orcamento-elegivel-pronto-para-conversao.png) |
| 2 | Modal de aprovação preenchido | [`cenario-1-02-modal-aprovacao-preenchido.png`](../../sprint-06/evidencias/us-13/cenario-1-02-modal-aprovacao-preenchido.png) |
| 3 | Ordem de Serviço gerada — tela de detalhes | [`cenario-1-03-ordem-servico-gerada-detalhes.png`](../../sprint-06/evidencias/us-13/cenario-1-03-ordem-servico-gerada-detalhes.png) |
| 4 | Sugestão automática de prazo de 15 dias | [`cenario-2-01-sugestao-automatica-prazo-15-dias.png`](../../sprint-06/evidencias/us-13/cenario-2-01-sugestao-automatica-prazo-15-dias.png) |
| 5 | Edição manual do prazo de entrega | [`cenario-2-02-edicao-manual-prazo-entrega.png`](../../sprint-06/evidencias/us-13/cenario-2-02-edicao-manual-prazo-entrega.png) |
| 6 | Bloqueio na UI para orçamento já convertido | [`cenario-3-01-bloqueio-ui-orcamento-ja-convertido.png`](../../sprint-06/evidencias/us-13/cenario-3-01-bloqueio-ui-orcamento-ja-convertido.png) |
| 7 | Rejeição HTTP 409 — conflito de duplicidade | [`cenario-3-02-rejeicao-409-conflito-duplicidade.png`](../../sprint-06/evidencias/us-13/cenario-3-02-rejeicao-409-conflito-duplicidade.png) |
| 8 | Orçamento cancelado — botão desabilitado | [`cenario-4-01-orcamento-cancelado-botao-desabilitado.png`](../../sprint-06/evidencias/us-13/cenario-4-01-orcamento-cancelado-botao-desabilitado.png) |
| 9 | Orçamento expirado — bloqueio de conversão | [`cenario-4-02-orcamento-expirado-bloqueio.png`](../../sprint-06/evidencias/us-13/cenario-4-02-orcamento-expirado-bloqueio.png) |
| 10 | Validação de campo obrigatório vazio | [`cenario-5-01-validacao-campo-obrigatorio-vazio.png`](../../sprint-06/evidencias/us-13/cenario-5-01-validacao-campo-obrigatorio-vazio.png) |
| 11 | Validação de data retroativa com erro | [`cenario-5-02-validacao-data-retroativa-erro.png`](../../sprint-06/evidencias/us-13/cenario-5-02-validacao-data-retroativa-erro.png) |

---

## 6. Artefatos e Links Diretos

- 📄 **Log completo Backend (37 execuções / 34 métodos + JaCoCo):** [`logs/EV-JN-005-be.log`](./logs/EV-JN-005-be.log)
- 📄 **Log completo Frontend (25/25 Vitest + V8 Coverage):** [`logs/EV-JN-005-fe.log`](./logs/EV-JN-005-fe.log)
- 📋 **Relatório de Revisão US-13 (Sprint 06):** [`RTE-QA-US-13-Revisao_Criterios_Aceitacao.md`](../../sprint-06/RTE-QA-US-13-Revisao_Criterios_Aceitacao.md)
- 📑 **Evidência complementar de Kanban e Hooks (`useOrders`):** [`EV-JN-006.md`](./EV-JN-006.md)
