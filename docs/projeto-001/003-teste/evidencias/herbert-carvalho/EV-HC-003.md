# EV-HC-003 — Ordens de Serviço e Etiquetas Térmicas Filtradas (`OrderServiceImpl` e `ThermalLabelDataResolver`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-HC-be-escopo.log`)](./logs/EV-HC-be-escopo.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO *(revalidado após `DF-HC-001` e `DF-HC-002`)* — 75/75 execuções nas duas suítes (`OrderServiceImplTest`: 43 + `ThermalLabelDataResolverTest`: 32) · 0 falhas · JaCoCo `96,0%` linhas em `ThermalLabelDataResolver` (`100%` métodos) e `92,4%` linhas em `OrderServiceImpl`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-003` |
| **Casos de Teste Cobertos** | `CT-HC-008`, `CT-HC-023`, `CT-HC-024` (**3 CTs**) |
| **Registro de Execução** | `EXC-HC-002` (Revalidado na baseline `develop` em `06/12/2026 15:03 -03:00`) |
| **Requisitos Relacionados** | `FS004` — `RF010`, `RF011` (Conversão de orçamento com endereço formatado e etiquetas térmicas 100×60mm filtradas) |
| **Defeitos Associados** | `DF-HC-001` (`US-17` — commit `91ffbb70`) e `DF-HC-002` (`#442` — commit `28512e82`) — **Resolvidos e Revalidados** |
| **Técnicas de Teste** | Tabela de decisão, Valor limite, Equivalência e Cobertura (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` |

---

## 2. Execução Real Backend (JUnit 5 `@ParameterizedTest` + `@Nested` + JaCoCo)

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd clean test "-Dtest=GlassServiceTest,GlassControllerTest,BudgetOrderEventListenerTest,OrderServiceImplTest,ThermalLabelDataResolverTest,MaterialOnboardingServiceTest,StockControllerTest,StockServiceTest,GlassPartCalculatorTest,FilmPartCalculatorTest,PartSaleValidationServiceTest" jacoco:report
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Adições HC | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|:---:|---|
| [`OrderServiceImplTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/OrderServiceImplTest.java) | Unidade (`@ParameterizedTest`) | **43** | **11** (`9` `@CsvSource` + `2` `#517`) | 0 | 0 | `3,049 s` | [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) |
| [`ThermalLabelDataResolverTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/pdf/ThermalLabelDataResolverTest.java) | Unidade (`@Nested`) | **32** | **2** (`FiltragemDeItensTestes`) | 0 | 0 | `0,171 s` | [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) |
| **TOTAL `EV-HC-003`** | **Backend (Unidade)** | **75** | **13** | **0** | **0** | **`3,220 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — JaCoCo 0.8.13 (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`OrderServiceImpl.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/orders/service/OrderServiceImpl.java) | **90,6% (`783/864`)** | **92,4% (`182/197`)** | **76,0% (`79/104`)** | **87,9% (`29/33`)** |
| [`ThermalLabelDataResolver.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/orders/service/pdf/ThermalLabelDataResolver.java) | **95,8% (`937/978`)** | **96,0% (`215/224`)** | **78,9% (`131/166`)** | **100,0% (`31/31`)** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| Camada | Classe / Método | Cenários Validados | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **Unidade** | `deveFormatarEnderecoDoClienteCorretamenteNaConversao` (9 `@CsvSource`) | 9 combinações de `(Rua, Número, Cidade, UF)` completos, parciais, `null` e espaços em branco → `'Rua Central, 123 - Sapê/PB'`, `'Rua Central - Sapê/PB'`, `'123 - Sapê/PB'`, `'Rua Central - PB'`, `'Sapê/PB'`, `'PB'`, `'Rua Central, 123'`, `null` e `null` | [`OrderServiceImplTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/OrderServiceImplTest.java) | 🟢 PASS |
| **Unidade** | `FiltragemDeItensTestes#deveGerarApenasParaOItemFiltradoComNumeracaoGlobal` | Em O.S. com 3 itens (`2 + 1 + 3 = 6` peças), filtrar o Item 2 retorna `1` etiqueta com `pieceNumber = 3` e `totalPieces = 6` | [`ThermalLabelDataResolverTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/pdf/ThermalLabelDataResolverTest.java) | 🟢 PASS |
| **Unidade** | `FiltragemDeItensTestes#deveLancarExcecaoSeItemNaoPertencerAOs` | Passar `itemId` inexistente ou alheio à O.S. lança `ResourceNotFoundException` (`"Item do Pedido"`) | [`ThermalLabelDataResolverTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/pdf/ThermalLabelDataResolverTest.java) | 🟢 PASS |

---

## 5. Registro de Defeitos da 1ª Rodada e Revalidação (`DF-HC-001` e `DF-HC-002`)

> [!IMPORTANT]
> **`DF-HC-001` — Perda da Numeração Global ao Filtrar Etiquetas Térmicas (`US-17` / Commit `91ffbb70`)**
> - **Problema:** Filtrar PDF de etiquetas para um único item reiniciava a contagem (`1/1`) em vez de preservar a numeração sequencial e o total da O.S. completa (`3/6`).
> - **Correção:** Preservação da totalização global antes da filtragem, travada por regressão em `ThermalLabelDataResolverTest$FiltragemDeItensTestes`.

> [!IMPORTANT]
> **`DF-HC-002` (Parte Endereço `#442`) — Formatação Quebrada de Endereços Parciais (Commit `28512e82`)**
> - **Problema:** Campos ausentes ou em branco no endereço do cliente produziam separadores órfãos (`","`, `"-"`, `"/"`) ao converter orçamento em O.S.
> - **Correção:** Tratamento condicional de segmentos nulos/em branco, travado por 9 cenários `@CsvSource` em `OrderServiceImplTest`.

---

## 6. Artefatos e Links Diretos

- 📄 **Log completo Backend Escopo (123/123):** [`logs/EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)