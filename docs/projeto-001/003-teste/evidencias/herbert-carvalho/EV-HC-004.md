# EV-HC-004 — Almoxarifado, Custo Unitário (`RN-06`) e Cadastro Integrado 2 em 1 (`US-22.3`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Criados (`EV-HC-be-criados.log`)](./logs/EV-HC-be-criados.log) · [Log Escopo (`EV-HC-be-escopo.log`)](./logs/EV-HC-be-escopo.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 54/54 execuções nas 3 suítes (`MaterialOnboardingServiceTest`: 6 + `StockControllerTest`: 23 + `StockServiceTest`: 25; sendo `17` testes criados/adicionados por HC) · 0 falhas · JaCoCo `91,7%` linhas em `StockService` e `83,9%` linhas (`100%` métodos) em `MaterialOnboardingService`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-004` |
| **Casos de Teste Cobertos** | `CT-HC-010`, `CT-HC-011`, `CT-HC-025`, `CT-HC-026` (**4 CTs**) |
| **Registros de Execução** | `EXC-HC-001` (`06/12/2026 14:48 -03:00`) e `EXC-HC-002` (`06/12/2026 15:03 -03:00`) |
| **Requisitos Relacionados** | `FS005` — `RF001`, `RF013`, `RF014` (Cadastro atômico com estoque inicial `US-22.3`, `RN-05`, `RN-06` e provisionamento) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Tabela de decisão, Equivalência, Valor limite e Cobertura (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` (Commits `1300b02c` e `d3869e23`) |

---

## 2. Execução Real Backend (JUnit 5 + MockMvc + JaCoCo)

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd clean test "-Dtest=GlassServiceTest,GlassControllerTest,BudgetOrderEventListenerTest,OrderServiceImplTest,ThermalLabelDataResolverTest,MaterialOnboardingServiceTest,StockControllerTest,StockServiceTest,GlassPartCalculatorTest,FilmPartCalculatorTest,PartSaleValidationServiceTest" jacoco:report
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Adições HC | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|:---:|---|
| [`MaterialOnboardingServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/service/MaterialOnboardingServiceTest.java) | Unidade (criada por HC) | **6** | **6** | 0 | 0 | `0,145 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| [`StockControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java) | WebMvc Standalone | **23** | **7** | 0 | 0 | `2,948 s` | [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) |
| [`StockServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/service/StockServiceTest.java) | Unidade (`RN-05/06`) | **25** | **4** | 0 | 0 | `0,369 s` | [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) |
| **TOTAL `EV-HC-004`** | **Backend (Unidade + WebMvc)** | **54** | **17** | **0** | **0** | **`3,462 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — JaCoCo 0.8.13 (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`MaterialOnboardingService.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/service/MaterialOnboardingService.java) | **85,5% (`301/352`)** | **83,9% (`78/93`)** | **71,4% (`30/42`)** | **100,0% (`8/8`)** |
| [`StockService.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/service/StockService.java) | **90,5% (`852/941`)** | **91,7% (`189/206`)** | **72,5% (`95/131`)** | **86,1% (`31/36`)** |
| [`StockController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/stock/controller/StockController.java) | **66,7% (`54/81`)** | **63,2% (`12/19`)** | `N/A` | **60,0% (`6/10`)** |

*(Nota: os 4 métodos não exercitados de `StockController` pertencem a endpoints de consulta de alertas/Kardex cobertos por testes de integração de outros integrantes; os endpoints de `EV-HC-004` — `POST /api/v1/stock/movements` e `POST /api/v1/stock/materials` — estão 100% cobertos).*

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| Camada | Classe / Escopo | Métodos e Regras Validadas | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **Unidade** | `MaterialOnboardingServiceTest` (6) | `shouldCreateProfileWithInitialStockAndNormalizeIsHandle` (`isHandle=null -> false` + `PURCHASE_ENTRY`), `shouldCreateGlassWithoutInitialStock`, `shouldCreateHardwarePreservingIsHandleTrue`, `shouldCreateFilmViaCreateFilmMethod`, `shouldRejectMismatchedCategoryAndPayload` e `shouldThrowExceptionWhenCategoryTypeIsNull` | [`MaterialOnboardingServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/service/MaterialOnboardingServiceTest.java) | 🟢 PASS |
| **WebMvc** | `StockControllerTest` (7 adições HC) | `shouldRegisterPurchaseEntryWithFreeDocumentAndUnitCost` (`201`), `shouldReturnUnprocessableEntityWhenPurchaseEntryMissingUnitCost` (`422` `RN-06`), `shouldReturnBadRequestWhenUnitCostIsZero` (`400`), `shouldCreateMaterialWithInitialStock` (`201`), `shouldCreateMaterialWithoutInitialStock` (`201`), `shouldReturnBadRequestWhenInitialStockMissingUnitCost` (`400`) e `shouldReturnBadRequestWhenCategoryTypeIsMissing` (`400`) | [`StockControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/controller/StockControllerTest.java) | 🟢 PASS |
| **Unidade** | `StockServiceTest` (4 adições HC) | `shouldRejectPurchaseEntryWithoutUnitCost` (`RN-06`), `shouldPersistFreeDocumentAndSupplierOnPurchaseEntry` (`trim()` em documento e fornecedor), `shouldProvisionMissingStockItemWithMinimumStock` (`4.0000`) e `shouldRejectNegativeMinimumStockOnProvision` (`-1` → `BusinessException`) | [`StockServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/stock/service/StockServiceTest.java) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Backend Criados (32/32):** [`logs/EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log)
- 📄 **Log completo Backend Escopo (123/123):** [`logs/EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)