# EV-JN-009 — Venda Avulsa de Perfil de Alumínio (Metro Linear, Perda 5% e Limite `6000 mm` — Backend + Frontend)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-JN-009-be.log`)](./logs/EV-JN-009-be.log) · [Log Frontend (`EV-JN-009-fe.log`)](./logs/EV-JN-009-fe.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 66/66 execuções automatizadas (43 execuções / 31 métodos JUnit 5 + 23 testes Vitest) · 0 falhas · JaCoCo 100,0% linhas em `AluminumProfilePartCalculator`, `PartCalculatorFactory` e `PartSaleController` · V8 94,44% linhas em `AluminumItemFields.tsx`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-009` |
| **Casos de Teste Cobertos** | `CT-JN-009`, `CT-JN-019`, `CT-JN-020`, `CT-JN-021`, `CT-JN-022`, `CT-JN-023`, `CT-JN-024`, `CT-JN-025`, `CT-JN-026` (**9 CTs**) |
| **Registro de Execução** | `EXC-JN-003` (Revalidado na baseline `develop` em `05/12/2026`) |
| **Requisitos Relacionados** | `RF017` (Venda Avulsa de Perfis de Alumínio em Metro Linear — `US-46.2` e `US-46.5`) |
| **Defeito Associado** | Nenhum (`—`) |
| **Matriz de Casos de Teste US-46** | [`docs/qualidade/casos-de-teste-us46-venda-avulsa.md`](../../../../qualidade/casos-de-teste-us46-venda-avulsa.md) |
| **Técnicas de Teste** | Análise de Valor Limite (BVA: `<= 0 mm`, `6000 mm`, `6001 mm`), Particionamento em Classes de Equivalência (PCE) e Transição de Estados |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Execução Real Full-Stack (Backend JUnit 5 + Frontend Vitest 5)

### Comandos Executados
```powershell
# Backend (JUnit 5 + JaCoCo)
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="AluminumProfilePartCalculatorTest,PartCalculatorFactoryTest,PartSaleControllerTest" jacoco:report

# Frontend (Vitest 5 + V8 Coverage)
Set-Location frontend
npx vitest run src/__tests__/features/part-sales/PartSaleForm.test.tsx src/__tests__/features/part-sales/AluminumItemFields.test.tsx --reporter=verbose --coverage
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Métodos / Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`AluminumProfilePartCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java) | Unidade BE (BVA / PCE) | **10 métodos / 14 execuções** | 0 | 0 | `0,040 s` | [`EV-JN-009-be.log`](./logs/EV-JN-009-be.log) |
| [`PartCalculatorFactoryTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/PartCalculatorFactoryTest.java) | Unidade BE (Strategy Factory) | **4** | 0 | 0 | `0,040 s` | [`EV-JN-009-be.log`](./logs/EV-JN-009-be.log) |
| [`PartSaleControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/controller/PartSaleControllerTest.java) | WebMvc (MockMvc — 7 classes `@Nested`) | **17 métodos / 25 execuções** | 0 | 0 | `1,876 s` | [`EV-JN-009-be.log`](./logs/EV-JN-009-be.log) |
| [`PartSaleForm.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/PartSaleForm.test.tsx) | Componente React (`US-46.2/46.5`) | **15** | 0 | 0 | `12,860 s` *(conjunto FE)* | [`EV-JN-009-fe.log`](./logs/EV-JN-009-fe.log) |
| [`AluminumItemFields.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/AluminumItemFields.test.tsx) | Componente React (`US-46.2`) | **8** | 0 | 0 | *(incluído acima)* | [`EV-JN-009-fe.log`](./logs/EV-JN-009-fe.log) |
| **TOTAL `EV-JN-009`** | **Full-Stack (BE + FE)** | **66 execuções** | **0** | **0** | **`14,816 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real (JaCoCo 0.8.13 + Vitest V8)

### 3.1 Backend — JaCoCo (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`AluminumProfilePartCalculator.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculator.java) | **100,0%** (`123/123`) | **100,0%** (`25/25`) | **80,0%** (`16/20`) | **100,0%** (`4/4`) |
| [`PartCalculatorFactory.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/partsale/calculator/PartCalculatorFactory.java) | **100,0%** (`36/36`) | **100,0%** (`10/10`) | **100,0%** (`4/4`) | **100,0%** (`2/2`) |
| [`PartSaleController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/partsale/controller/PartSaleController.java) | **100,0%** (`165/165`) | **100,0%** (`45/45`) | **75,0%** (`3/4`) | **100,0%** (`12/12`) |

### 3.2 Frontend — Vitest V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`AluminumItemFields.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/part-sales/components/AluminumItemFields.tsx) | **94,44%** | **80,95%** | **100,0%** | **94,44%** |
| [`PartSaleForm.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/part-sales/components/PartSaleForm.tsx) | **65,31%** | **59,45%** | **68,25%** | **67,65%** |
| **Agregado da suíte FE** | **66,98%** | **62,13%** | **70,58%** | **69,33%** |

---

## 4. Rastreabilidade por Caso de Teste (`CT-JN-009`, `CT-JN-019`..`026`) e Permalinks

| CT | Fronteira / Regra Validada | Permalink Real Backend (`develop`) | Permalink Real Frontend (`develop`) | Status |
|:---:|---|---|---|:---:|
| **`CT-JN-019`** | Registro Strategy Pattern para categoria `PROFILE` + resolução na `PartCalculatorFactory` | [`AluminumProfilePartCalculatorTest.java#L28`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L28) · [`PartCalculatorFactoryTest.java#L23-L69`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/PartCalculatorFactoryTest.java#L23-L69) | [`AluminumItemFields.test.tsx#L6-L37`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/AluminumItemFields.test.tsx#L6-L37) | 🟢 PASS |
| **`CT-JN-020`** | Metragem linear simples sem perda (`2500 mm → 2.5000 m`) e transparência `1m × R$ 80 = R$ 80` | [`AluminumProfilePartCalculatorTest.java#L34`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L34) | [`PartSaleForm.test.tsx#L336`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/PartSaleForm.test.tsx#L336) | 🟢 PASS |
| **`CT-JN-021`** | Aplicação do fator de perda industrial de `5%` (`10.5000 m` / `R$ 472,50` / `"inclui 5% de perda"`) | [`AluminumProfilePartCalculatorTest.java#L54`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L54) | [`AluminumItemFields.test.tsx#L107`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/AluminumItemFields.test.tsx#L107) | 🟢 PASS |
| **`CT-JN-022`** | Tratamento defensivo de `lossFactor = null` como `0` sem `NullPointerException` | [`AluminumProfilePartCalculatorTest.java#L74`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L74) | — | 🟢 PASS |
| **`CT-JN-023`** | Fronteira inferior inválida: comprimento `<= 0 mm` rejeitado com exceção e aviso visual | [`AluminumProfilePartCalculatorTest.java#L94`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L94) | [`AluminumItemFields.test.tsx#L91`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/AluminumItemFields.test.tsx#L91) | 🟢 PASS |
| **`CT-JN-024`** | Fronteira superior válida: barra industrial inteira exatamente `6000 mm` aceita | [`AluminumProfilePartCalculatorTest.java#L128`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L128) | [`AluminumItemFields.test.tsx#L39-L73`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/AluminumItemFields.test.tsx#L39-L73) | 🟢 PASS |
| **`CT-JN-025`** | Fronteira superior inválida: comprimento `> 6000 mm` rejeitado com exceção e erro no campo | [`AluminumProfilePartCalculatorTest.java#L111`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L111) | [`AluminumItemFields.test.tsx#L75`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/AluminumItemFields.test.tsx#L75) | 🟢 PASS |
| **`CT-JN-026`** | Rejeição de quantidade `<= 0`, preço unitário `<= 0` e requisição nula | [`AluminumProfilePartCalculatorTest.java#L147-L181`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/calculator/AluminumProfilePartCalculatorTest.java#L147-L181) | [`PartSaleForm.test.tsx#L158-L168`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/PartSaleForm.test.tsx#L158-L168) | 🟢 PASS |
| **`CT-JN-009`** | Integração REST completa (`POST /calculate-item` em `#L110`, CRUD, status, PDF, etiquetas térmicas) e fluxo do formulário (`PartSaleForm.tsx`: inserção, remoção, desconto, reset ao trocar categoria CA 5, salvamento e exportações) | [`PartSaleControllerTest.java#L80-L590`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/partsale/controller/PartSaleControllerTest.java#L80-L590) | [`PartSaleForm.test.tsx#L114-L419`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/part-sales/PartSaleForm.test.tsx#L114-L419) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Backend (43 execuções / 31 métodos + JaCoCo 100% linhas):** [`logs/EV-JN-009-be.log`](./logs/EV-JN-009-be.log)
- 📄 **Log completo Frontend (23/23 Vitest + V8 Coverage):** [`logs/EV-JN-009-fe.log`](./logs/EV-JN-009-fe.log)
- 📋 **Matriz Formal de Casos de Teste US-46 (Venda Avulsa):** [`docs/qualidade/casos-de-teste-us46-venda-avulsa.md`](../../../../qualidade/casos-de-teste-us46-venda-avulsa.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
