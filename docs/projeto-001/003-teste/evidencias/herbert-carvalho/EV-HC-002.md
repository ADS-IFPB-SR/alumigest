# EV-HC-002 — Evento Assíncrono de Reabertura de Orçamento (`BudgetOrderEventListener` / `#517`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Criados (`EV-HC-be-criados.log`)](./logs/EV-HC-be-criados.log) · [Log Escopo (`EV-HC-be-escopo.log`)](./logs/EV-HC-be-escopo.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO *(revalidado após correção de `DF-HC-002` / `#517`)* — 4/4 testes em `BudgetOrderEventListenerTest` + publicação/omissão de `OrderCancelledEvent` em `OrderServiceImplTest` · 0 falhas · JaCoCo `100,0%` em instruções, linhas, branches e métodos em `BudgetOrderEventListener`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-002` |
| **Casos de Teste Cobertos** | `CT-HC-007`, `CT-HC-022` (**2 CTs**) |
| **Registros de Execução** | `EXC-HC-001` (`06/12/2026 14:48 -03:00`) e `EXC-HC-002` (`06/12/2026 15:03 -03:00`) |
| **Requisitos Relacionados** | `FS003` / `FS004` — `RF012` (Cancelamento formal de O.S. com reabertura automática resiliente do orçamento vinculado) |
| **Defeito Associado** | `DF-HC-002` — **Resolvido e Revalidado** (`#517` — commits `9e7eb289` e `b14111f6`) |
| **Técnicas de Teste** | Tabela de decisão, Transição de estados e Cobertura (Quadro 9.1) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` |

---

## 2. Execução Real Backend (JUnit 5 + Mockito + JaCoCo)

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd clean test "-Dtest=GlassServiceTest,GlassControllerTest,BudgetOrderEventListenerTest,OrderServiceImplTest,ThermalLabelDataResolverTest,MaterialOnboardingServiceTest,StockControllerTest,StockServiceTest,GlassPartCalculatorTest,FilmPartCalculatorTest,PartSaleValidationServiceTest" jacoco:report
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`BudgetOrderEventListenerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetOrderEventListenerTest.java) | Unidade (Listener de Evento) | **4** | 0 | 0 | `1,780 s` | [`EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log) |
| [`OrderServiceImplTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/OrderServiceImplTest.java) *(bloco `#517` dentro de 43 execs)* | Unidade (Publicação de Evento) | **2** *(+4 asserções)* | 0 | 0 | `3,049 s` | [`EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log) |
| **TOTAL `EV-HC-002`** | **Backend (Unidade)** | **6** *(47 totais nas suítes)* | **0** | **0** | **`4,829 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real — JaCoCo 0.8.13 (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`BudgetOrderEventListener.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/service/BudgetOrderEventListener.java) | **100,0% (`28/28`)** | **100,0% (`10/10`)** | **100,0% (`6/6`)** | **100,0% (`3/3`)** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| Camada | Classe / Método | Comportamento Validado | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **Unidade** | `shouldReopenBudgetWhenOrcamentoIdIsNotNullAndEligible` | `OrderCancelledEvent(orcamentoId)` elegível aciona `budgetService.reabrirOrcamentoSeElegivel(orcamentoId)` retornando `true` sem exceções | [`BudgetOrderEventListenerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetOrderEventListenerTest.java) | 🟢 PASS |
| **Unidade** | `shouldCompleteGracefullyWhenBudgetIsNotEligible` | Orçamento não elegível (`false`) conclui graciosamente sem lançar erro | [`BudgetOrderEventListenerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetOrderEventListenerTest.java) | 🟢 PASS |
| **Unidade** | `shouldNotReopenBudgetWhenOrcamentoIdIsNull` & `WhenEventIsNull` | `orcamentoId = null` ou `event = null` protegem o serviço com `verifyNoInteractions(budgetService)` | [`BudgetOrderEventListenerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetOrderEventListenerTest.java) | 🟢 PASS |
| **Unidade** | `shouldCancelOrderAndPublishOrderCancelledEvent` & `WithoutPublishingEventWhenOrcamentoIdIsNull` | Publica `OrderCancelledEvent(budgetId)` apenas quando `orcamentoId != null` e o cancelamento é válido; omite em pedido avulso ou rejeitado | [`OrderServiceImplTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/orders/service/OrderServiceImplTest.java) | 🟢 PASS |

---

## 5. Registro de Defeito da 1ª Rodada e Revalidação (`DF-HC-002` — `#517`)

> [!IMPORTANT]
> **`DF-HC-002` (Parte Evento `#517`) — Resolvido e Revalidado nos Commits `9e7eb289` e `b14111f6`**
> - **Problema:** O cancelamento de O.S. não publicava `OrderCancelledEvent` de forma desacoplada e resiliente para reabrir orçamentos elegíveis sem impactar pedidos sem orçamento vinculado (`orcamentoId = null`).
> - **Correção e Regressão:** Injeção de `ApplicationEventPublisher` em `OrderServiceImpl` e criação da suíte `BudgetOrderEventListenerTest` (4 cenários cobrindo elegível, inelegível, `orcamentoId` nulo e evento nulo, atingindo `100,0%` em todos os indicadores JaCoCo).

---

## 6. Artefatos e Links Diretos

- 📄 **Log completo Backend Criados (32/32):** [`logs/EV-HC-be-criados.log`](./logs/EV-HC-be-criados.log)
- 📄 **Log completo Backend Escopo (123/123):** [`logs/EV-HC-be-escopo.log`](./logs/EV-HC-be-escopo.log)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)