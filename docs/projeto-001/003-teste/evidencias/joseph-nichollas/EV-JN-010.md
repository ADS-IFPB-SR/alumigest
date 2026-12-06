# EV-JN-010 — Domínio de Estoque Make-to-Order, Bean Validation, API REST (HTTP 201/422/400/404) e Checkstyle (`0 violations`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Backend + Checkstyle (`EV-JN-010-be.log`)](./logs/EV-JN-010-be.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 33/33 testes JUnit 5 · 0 falhas · 0 erros · Maven Checkstyle 3.6.0: `You have 0 Checkstyle violations.` · 100,0% JaCoCo em Domínio/DTO**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-010` |
| **Casos de Teste Cobertos** | `CT-JN-010`, `CT-JN-011`, `CT-JN-027`, `CT-JN-028`, `CT-JN-029`, `CT-JN-030` (**6 CTs**) |
| **Registro de Execução** | `EXC-JN-004` (Revalidado na baseline `develop` em `05/12/2026`) |
| **Requisitos Relacionados** | `RF013`, `RF014`, `RF015` (Estoque Make-to-Order US-21.1 & Movimentações Manuais/Perdas US-21.7) |
| **Pull Request de Origem** | [PR #604 — `feat(stock): [US-21.7] Endpoint de Movimentações Manuais & Modal de Perdas/Sucata (#577)`](https://github.com/ADS-IFPB-SR/alumigest/pull/604) *(MERGED em `19/11/2026`)* |
| **Defeito Backend Associado** | Nenhum (`—`; defeito de UI `DF-JN-005` documentado em `EV-JN-011`) |
| **Técnicas de Teste** | Particionamento em Classes de Equivalência (PCE), Análise de Valor Limite (BVA) e Teste Negativo / Suposição de Erro |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Auditoria Estática — Maven Checkstyle 3.6.0 (`0 violations`)

Saída real capturada na execução em `05/12/2026 22:56:02 -03:00` (registrada integralmente em [`logs/EV-JN-010-be.log`](./logs/EV-JN-010-be.log)):

```text
[INFO] --- checkstyle:3.6.0:check (default-cli) @ alumigest ---
[INFO] Iniciando a auditoria...
Auditoria completa.
[INFO] You have 0 Checkstyle violations.
```

---

## 3. Execução Real JUnit 5 e Cobertura JaCoCo

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="StockControllerTest,StockMovementRequestDTOTest,StockDomainTest" jacoco:report
```

### Resultado por Suíte (Surefire XML Real)

| Classe de Teste (Permalink `develop`) | Camada | Testes | Falhas | Erros | Tempo | Status |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| [`StockDomainTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/domain/StockDomainTest.java) | Unidade (Domínio) | **3** | 0 | 0 | `0,047 s` | 🟢 **PASS** |
| [`StockMovementRequestDTOTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/dto/StockMovementRequestDTOTest.java) | Unidade (Bean Validation) | **7** | 0 | 0 | `0,186 s` | 🟢 **PASS** |
| [`StockControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java) | Integração WebMvc (MockMvc) | **23** *(10 da US-21.7 + 13 de consultas/onboarding na `develop`)* | 0 | 0 | `0,535 s` | 🟢 **PASS** |
| **TOTAL `EV-JN-010`** | **Unit + WebMvc + Checkstyle** | **33** | **0** | **0** | **`0,768 s`** | 🟢 **100% PASS** |

### Cobertura de Código (JaCoCo 0.8.13 — `target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`StockMovementRequestDTO.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/dto/StockMovementRequestDTO.java) | **100,0%** (`60/60`) | **100,0%** (`6/6`) | **100,0%** (`8/8`) | **100,0%** (`3/3`) |
| [`StockItemResponseDTO.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/dto/StockItemResponseDTO.java) | **100,0%** (`39/39`) | **100,0%** (`1/1`) | `N/A` | **100,0%** (`1/1`) |
| [`StockMovementType.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/domain/StockMovementType.java) | **100,0%** (`39/39`) | **100,0%** (`7/7`) | `N/A` | **100,0%** (`1/1`) |
| [`StockController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/controller/StockController.java) | **66,7%** (`54/81`) | **63,2%** (`12/19`) | `N/A` | **60,0%** (`6/10`) |

---

## 4. Matriz Detalhada por Caso de Teste e Permalinks (`develop`)

| CT | Regra / Cenário Validado | Permalink Real no Código (`develop`) | HTTP / Asserção | Status |
|:---:|---|---|:---:|:---:|
| **`CT-JN-010`** | **RN-01** (`available = physical - reserved`: `25 - 7 = 18`), **RN-05** (déficit Make-to-Order `0 - 12 = -12` → `NEED_PURCHASE`) e **RN-04** (6 enums contratuais) | [`StockDomainTest.java#L16-L78`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/domain/StockDomainTest.java#L16-L78) | 3/3 assertThat | 🟢 PASS |
| **`CT-JN-010`** | Bean Validation de `StockMovementRequestDTO` (`materialId`, `type`, `quantity <= 0` e `@AssertTrue isReasonValid` para `SCRAP_LOSS`/`MANUAL_ADJUSTMENT`) | [`StockMovementRequestDTOTest.java#L29-L185`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/dto/StockMovementRequestDTOTest.java#L29-L185) | 7/7 Validator | 🟢 PASS |
| **`CT-JN-027`** | `POST /api/v1/stock/movements` com `SCRAP_LOSS` e justificativa válida | [`StockControllerTest.java#L580-L625`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java#L580-L625) | **HTTP 201 Created** | 🟢 PASS |
| **`CT-JN-028`** | `POST /api/v1/stock/movements` com `PURCHASE_ENTRY` válido | [`StockControllerTest.java#L630-L673`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java#L630-L673) | **HTTP 201 Created** | 🟢 PASS |
| **`CT-JN-029`** | **RN-03:** `POST /api/v1/stock/movements` com `SCRAP_LOSS` excedendo saldo físico (`BusinessException`) | [`StockControllerTest.java#L677-L704`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java#L677-L704) | **HTTP 422 Unprocessable Entity** | 🟢 PASS |
| **`CT-JN-030`** | `SCRAP_LOSS` / `MANUAL_ADJUSTMENT` com justificativa em branco, `quantity <= 0` ou `materialId == null` | [`StockControllerTest.java#L707-L768`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java#L707-L768) | **HTTP 400 Bad Request** | 🟢 PASS |
| **`CT-JN-011`** | Consultas `GET /api/v1/stock`, `GET /api/v1/stock/materials/{id}` (existente e inexistente) e `GET /api/v1/stock/movements` | [`StockControllerTest.java#L772-L865`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java#L772-L865) | **HTTP 200 OK / 404 Not Found** | 🟢 PASS |

### Asserção Crítica de Negócio — Bloqueio RN-03 (`StockControllerTest.java#L677-L701`)
```java
@Test
@DisplayName("RN-03: Deve retornar 422 Unprocessable Entity quando perda ultrapassar saldo físico")
void shouldReturn422WhenScrapLossExceedsPhysicalQuantity() throws Exception {
    // ...
    mockMvc.perform(post("/api/v1/stock/movements")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnprocessableEntity());
}
```

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo da execução (33 testes + Checkstyle 0 violações + JaCoCo):** [`logs/EV-JN-010-be.log`](./logs/EV-JN-010-be.log)
- 🔀 **Pull Request no GitHub:** [PR #604 (MERGED)](https://github.com/ADS-IFPB-SR/alumigest/pull/604)
- 📑 **Evidência complementar Frontend + Live QA (US-21.7):** [`EV-JN-011.md`](./EV-JN-011.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
