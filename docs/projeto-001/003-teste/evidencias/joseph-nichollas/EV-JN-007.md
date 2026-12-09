# EV-JN-007 — Central 360° do Cliente (Backend: Agregação de KPIs, Orçamentos e O.S.)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Backend (`EV-JN-007-be.log`)](./logs/EV-JN-007-be.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO (17/17 testes JUnit 5 · 0 falhas · 0 erros · 100,0% linhas em `ClientHubService` e `ClientHubController`)**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-007` |
| **Caso de Teste Coberto** | `CT-JN-007` — Central 360° do Cliente — Agregação de KPIs e Estado Vazio (`getClientDashboard`) |
| **Registro de Execução** | `EXC-JN-003` (Revalidado na baseline `develop` em `05/12/2026`) |
| **Requisito Relacionado** | `RF005` (Central 360° de Clientes — US-47.1) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Particionamento em Classes de Equivalência (PCE) e Análise de Valor Limite (zero registros / estado vazio) |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Escopo Validado

Esta evidência atesta as três camadas de teste do backend da Central 360° de Clientes (`ClientHubService` e `ClientHubController`), garantindo:
1. **Agregação exata de KPIs** (`totalContracted`, `totalOrders`, `totalBudgets`) via `GET /api/v1/clients/{id}/dashboard` e alias legado `/api/clients/{id}/dashboard`.
2. **Estado vazio seguro (zero registros):** clientes sem orçamentos nem O.S. retornam `R$ 0,00`, `0` e `0` sem `NullPointerException`.
3. **Listagens contextuais:** propostas paginadas (`/budgets`) e ordens de serviço com itens e medidas nominais (`/orders`).
4. **Tratamento de erro HTTP 404:** UUID inexistente lança `ResourceNotFoundException` mapeado para `404 Not Found`.

---

## 3. Execução Real JUnit 5 e Cobertura JaCoCo

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="ClientHubServiceTest,ClientHubControllerTest,ClientHubControllerIntegrationTest" jacoco:report
```
*(Executado na bateria consolidada de `05/12/2026 22:56:02 -03:00` — log completo em [`logs/EV-JN-007-be.log`](./logs/EV-JN-007-be.log).)*

### Resultado por Suíte (Surefire XML Real)

| Classe de Teste (Permalink `develop`) | Camada | Testes | Falhas | Erros | Tempo | Status |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| [`ClientHubServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java) | Unidade (Mockito) | **7** | 0 | 0 | `0,562 s` | 🟢 **PASS** |
| [`ClientHubControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java) | WebMvc (MockMvc) | **6** | 0 | 0 | `0,357 s` | 🟢 **PASS** |
| [`ClientHubControllerIntegrationTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerIntegrationTest.java) | Integração (`@SpringBootTest`) | **4** | 0 | 0 | `0,717 s` | 🟢 **PASS** |
| **TOTAL `EV-JN-007`** | **Unit + WebMvc + Int** | **17** | **0** | **0** | **`1,636 s`** | 🟢 **100% PASS** |

### Cobertura de Código (JaCoCo 0.8.13 — `target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`ClientHubService.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/clients/service/ClientHubService.java) | **97,2%** (`209/215`) | **100,0%** (`63/63`) | **57,1%** (`8/14`) | **100,0%** (`11/11`) |
| [`ClientHubController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/clients/controller/ClientHubController.java) | **100,0%** (`31/31`) | **100,0%** (`9/9`) | `N/A` | **100,0%** (`4/4`) |

---

## 4. Matriz Detalhada de Testes e Permalinks

### 4.1 Unidade — `ClientHubServiceTest.java` (7/7)
| Método (Permalink `develop`) | Cenário Validado | Status |
|---|---|:---:|
| [`getClientDashboard_ShouldReturnDashboardWithAggregatedKpis`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L80) | Agregação correta de Total Contratado, O.S. e Orçamentos | 🟢 PASS |
| [`getClientDashboard_ShouldReturnZeroKpis_WhenNoOrdersOrBudgets`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L105) | BVA estado vazio: retorna `0,00`, `0`, `0` sem `NPE` | 🟢 PASS |
| [`getClientDashboard_ShouldThrowException_WhenClientNotFound`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L121) | Cliente inexistente lança `ResourceNotFoundException` | 🟢 PASS |
| [`getClientBudgets_ShouldReturnPageOfBudgets`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L131) | Paginação de propostas comerciais do cliente | 🟢 PASS |
| [`getClientBudgets_ShouldThrowException_WhenClientNotFound`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L162) | Propostas de UUID inexistente lança `ResourceNotFoundException` | 🟢 PASS |
| [`getClientOrders_ShouldReturnOrdersWithItems`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L173) | Listagem de O.S. com esquadrias e itens técnicos | 🟢 PASS |
| [`getClientOrders_ShouldThrowException_WhenClientNotFound`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/service/ClientHubServiceTest.java#L228) | O.S. de UUID inexistente lança `ResourceNotFoundException` | 🟢 PASS |

### 4.2 WebMvc — `ClientHubControllerTest.java` (6/6) e Integração — `ClientHubControllerIntegrationTest.java` (4/4)
| Classe / Método (Permalink `develop`) | Rota / Verificação | Status |
|---|---|:---:|
| [`ClientHubControllerTest#getDashboard_ShouldReturn200_WhenClientExists`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java#L62) | `200 OK` com JSON de KPIs | 🟢 PASS |
| [`ClientHubControllerTest#getDashboard_ShouldSupportV1ClientsRoute`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java#L98) | Suporte explícito à rota `/api/v1/clients/{id}/dashboard` | 🟢 PASS |
| [`ClientHubControllerTest#getDashboard_ShouldReturn404_WhenClientNotFound`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java#L124) | `404 Not Found` para cliente inexistente | 🟢 PASS |
| [`ClientHubControllerTest#getBudgets_ShouldReturn200_WhenClientExists`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java#L135) | `200 OK` na listagem paginada de orçamentos | 🟢 PASS |
| [`ClientHubControllerTest#getOrders_ShouldReturn200_WithOrdersAndItems`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java#L173) | `200 OK` com O.S. e itens vinculados | 🟢 PASS |
| [`ClientHubControllerTest#getOrders_ShouldReturn404_WhenClientNotFound`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerTest.java#L212) | `404 Not Found` ao consultar O.S. de cliente inexistente | 🟢 PASS |
| [`ClientHubControllerIntegrationTest` (`#L181`–`#L243`)](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/clients/controller/ClientHubControllerIntegrationTest.java#L181-L248) | Fluxo completo JPA/H2: Dashboard KPIs, Orçamentos paginados, O.S. com medidas em mm e `404` | 🟢 PASS (4/4) |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo da execução:** [`logs/EV-JN-007-be.log`](./logs/EV-JN-007-be.log)
- 📑 **Evidência complementar E2E Cypress (US-47):** [`EV-JN-008.md`](./EV-JN-008.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
