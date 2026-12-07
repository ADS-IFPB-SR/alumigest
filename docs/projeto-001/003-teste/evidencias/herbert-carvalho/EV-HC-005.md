# EV-HC-005 — Venda Avulsa de Vidros, Películas e Validação Física (`US-46.3`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-HC-be-criados.log`)](./logs/EV-HC-be-criados.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 6/6 testes automatizados JUnit 5 (`GlassPartCalculatorTest`: 2 + `FilmPartCalculatorTest`: 1 + `PartSaleValidationServiceTest`: 3) · 0 falhas · JaCoCo `100,0%` linhas/instruções/métodos em `PartSaleValidationService`, `85,7%` linhas em `GlassPartCalculator` e `84,6%` linhas em `FilmPartCalculator`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-005` |
| **Casos de Teste Cobertos** | `CT-HC-012`, `CT-HC-017`, `CT-HC-018`, `CT-HC-019` (**4 CTs**) |
| **Registro de Execução** | `EXC-HC-001` (Revalidado integralmente na baseline `develop` em `06/12/2026 14:48 -03:00`) |
| **Requisitos Relacionados** | `FS006` — `RF001`, `RF018` (Piso mínimo compulsório `0,2500 m²` em vidros, perda de bobina em películas e limites de chapa jumbo `3210×6000 mm`) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Valor limite, Equivalência e Cobertura (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` (Commit de criação: `e5d4bfc6`) |

---

## 2. Execução Real Backend (JUnit 5 + JaCoCo)

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd clean test "-Dtest=GlassServiceTest,GlassControllerTest,BudgetOrderEventListenerTest,OrderServiceImplTest,ThermalLabelDataResolverTest,MaterialOnboardingServiceTest,StockControllerTest,StockServiceTest,GlassPartCalculatorTest,FilmPartCalculatorTest,PartSaleValidationServiceTest" jacoco:report
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`GlassPartCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/GlassPartCalculatorTest.java) | Unidade (Calculadora) | **2** | 0 | 0 | `0,005 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| [`FilmPartCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/FilmPartCalculatorTest.java) | Unidade (Calculadora) | **1** | 0 | 0 | `0,005 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| [`PartSaleValidationServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/service/PartSaleValidationServiceTest.java) | Unidade (Validação Física) | **3** | 0 | 0 | `0,010 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| **TOTAL `EV-HC-005`** | **Backend (Unidade)** | **6** | **0** | **0** | **`0,020 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — JaCoCo 0.8.13 (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`PartSaleValidationService.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/partsale/service/PartSaleValidationService.java) | **100,0% (`70/70`)** | **100,0% (`12/12`)** | **66,7% (`8/12`)** | **100,0% (`2/2`)** |
| [`GlassPartCalculator.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/partsale/calculator/GlassPartCalculator.java) | **92,6% (`88/95`)** | **85,7% (`12/14`)** | **60,0% (`6/10`)** | **75,0% (`3/4`)** |
| [`FilmPartCalculator.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/partsale/calculator/FilmPartCalculator.java) | **90,8% (`79/87`)** | **84,6% (`11/13`)** | **50,0% (`5/10`)** | **75,0% (`3/4`)** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| CT | Classe / Método | Entrada e Asserção Validada | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **`CT-HC-017`** | `GlassPartCalculatorTest#shouldApplyMinimumBillableAreaWhenPieceIsTooSmall` | Vidro `300×400 mm` (`0,12 m²`) a `R$ 100,00/m²` → `calculatedUnitMeasure = 0.2500`, `totalPrice = 25.00` | [`GlassPartCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/GlassPartCalculatorTest.java) | 🟢 PASS |
| **`CT-HC-017`** | `GlassPartCalculatorTest#shouldBillExactAreaWhenPieceIsLargerThanMinimum` | Vidro `1000×2000 mm` (`2,00 m²`) a `R$ 100,00/m²` → `calculatedUnitMeasure = 2.0000`, `totalPrice = 200.00` | [`GlassPartCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/GlassPartCalculatorTest.java) | 🟢 PASS |
| **`CT-HC-018`** | `FilmPartCalculatorTest#shouldBillAreaWithLossFactorApplied` | Película `1000×1000 mm` (`1,00 m²`) a `R$ 50,00/m²` com `lossFactor = 0.15` → `1.1500 m²` e `R$ 57,50` | [`FilmPartCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/FilmPartCalculatorTest.java) | 🟢 PASS |
| **`CT-HC-019`** | `PartSaleValidationServiceTest` (3 métodos) | Chapa jumbo `3210×6000 mm`: `1500×2000 mm` aceito; `3500×2000 mm` (largura) e `1000×6500 mm` (altura) lançam `BusinessException` (`"excede o limite máximo"`) | [`PartSaleValidationServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/service/PartSaleValidationServiceTest.java) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Backend (32/32 JUnit 5 + JaCoCo):** [`logs/EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log)
- 📑 **Evidência complementar Frontend (`GlassItemFields` + `usePartCalculation`):** [`EV-HC-007.md`](./EV-HC-007.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)