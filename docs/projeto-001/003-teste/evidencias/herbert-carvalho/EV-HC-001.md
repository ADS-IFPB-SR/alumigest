# EV-HC-001 — Catálogo de Vidros Backend (`GlassService` e `GlassController`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-HC-be-criados.log`)](./logs/EV-HC-be-criados.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 16/16 testes automatizados (11 JUnit 5 + 5 MockMvc) · 0 falhas · 0 erros · JaCoCo `100,0%` linhas em `GlassService` (`91,7%` branches) e `100,0%` linhas/instruções/métodos em `GlassController`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-001` |
| **Casos de Teste Cobertos** | `CT-HC-001`, `CT-HC-002`, `CT-HC-013`, `CT-HC-014`, `CT-HC-015`, `CT-HC-016`, `CT-HC-020`, `CT-HC-021` (**8 CTs**) |
| **Registro de Execução** | `EXC-HC-001` (Revalidado integralmente na baseline `develop` em `06/12/2026 14:48 -03:00`) |
| **Requisitos Relacionados** | `FS001` — `RF001`, `RF002`, `RF003` (Cadastro, consulta filtrada, atualização e inativação lógica de vidros) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Equivalência, Valor limite, Tabela de decisão, Transição de estados e Cobertura (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` (Commit de criação: `0db4cc8a`) |

---

## 2. Execução Real Backend (JUnit 5 + MockMvc + JaCoCo)

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd clean test "-Dtest=GlassServiceTest,GlassControllerTest,BudgetOrderEventListenerTest,OrderServiceImplTest,ThermalLabelDataResolverTest,MaterialOnboardingServiceTest,StockControllerTest,StockServiceTest,GlassPartCalculatorTest,FilmPartCalculatorTest,PartSaleValidationServiceTest" jacoco:report
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`GlassServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/service/GlassServiceTest.java) (`CreateTests`: 3, `FindAllTests`: 1, `UpdateTests`: 4, `DeleteTests`: 3) | Unidade (JUnit 5 + Mockito) | **11** | 0 | 0 | `0,235 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| [`GlassControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/controller/GlassControllerTest.java) | WebMvc Standalone (MockMvc) | **5** | 0 | 0 | `2,423 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| **TOTAL `EV-HC-001`** | **Backend (Unidade + WebMvc)** | **16** | **0** | **0** | **`2,658 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — JaCoCo 0.8.13 (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`GlassService.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/catalog/service/GlassService.java) | **99,7% (`296/297`)** | **100,0% (`72/72`)** | **91,7% (`11/12`)** | **100,0% (`13/13`)** |
| [`GlassController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/catalog/controller/GlassController.java) | **100,0% (`42/42`)** | **100,0% (`11/11`)** | `N/A` | **100,0% (`5/5`)** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| Camada | Classe / `@Nested` | Cenários e Métodos Validados | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **Unidade** | `GlassServiceTest$CreateTests` (3) | `shouldCreateGlassSuccessfully` (`4 mm`, `M2`, `active=true`), `shouldThrowExceptionWhenThicknessIsInvalid` (BVA `5 mm` → `IllegalArgumentException`) e `shouldThrowExceptionWhenGlassGroupNotFound` (`IllegalStateException`) | [`GlassServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/service/GlassServiceTest.java) | 🟢 PASS |
| **Unidade** | `GlassServiceTest$FindAllTests` (1) | `shouldFindAllGlassesWithFilters` — consulta paginada filtrando por espessura (`4 mm`) e cor (`Incolor`) | [`GlassServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/service/GlassServiceTest.java) | 🟢 PASS |
| **Unidade** | `GlassServiceTest$UpdateTests` (4) | `shouldUpdateGlassSuccessfully` (`6 mm`), `shouldKeepFamilyCodeWhenNullInUpdateDto`, `shouldThrowResourceNotFoundWhenUpdatingNonExistingGlass` e `shouldThrowExceptionWhenMaterialGroupIsNotGlass` (`ALUMINIO`) | [`GlassServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/service/GlassServiceTest.java) | 🟢 PASS |
| **Unidade** | `GlassServiceTest$DeleteTests` (3) | `shouldSoftDeleteGlass` (`active=false`), `shouldThrowResourceNotFoundWhenDeletingNonExistingGlass` e `shouldThrowExceptionWhenDeletingNonGlassMaterial` (`FERRAGEM`) | [`GlassServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/service/GlassServiceTest.java) | 🟢 PASS |
| **WebMvc** | `GlassControllerTest` (5) | `shouldReturn201WhenCreatingValidGlass`, `shouldReturn400WhenValidationFails` (nome vazio e custo `-10.00` com `never().create()`), `shouldReturn200WithPagedGlasses`, `shouldReturn200WhenUpdatingGlass` e `shouldReturn204WhenDeletingGlass` | [`GlassControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/controller/GlassControllerTest.java) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Backend (32/32 JUnit 5 + JaCoCo):** [`logs/EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)