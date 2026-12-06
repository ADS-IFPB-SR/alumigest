# EV-JN-003 — Motor de Precificação, Isolamento de Mão de Obra e Esquadria sem Ferragem (`DF-JN-004`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Backend (`EV-JN-003-be.log`)](./logs/EV-JN-003-be.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO *(Revalidado após correção de `DF-JN-004` / Issue `#335`)* — 13/13 execuções JUnit 5 (11 métodos) · 0 falhas · 95,8% instruções / 97,0% linhas JaCoCo**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-003` |
| **Caso de Teste Coberto** | `CT-JN-003` — Motor de Precificação — Isolamento de Mão de Obra, Esquadria sem Ferragem e Limites de Desconto |
| **Registro de Execução** | `EXC-JN-001` (Revalidado na baseline `develop` em `05/12/2026`) |
| **Requisito Relacionado** | `RF008` (Precificação, Mão de Obra e Descontos) |
| **Defeito Associado** | **`DF-JN-004`** — [Issue #335](https://github.com/ADS-IFPB-SR/alumigest/issues/335) *(Resolvido e Revalidado — branch `fix/335-esquadria-sem-ferragem`)* |
| **Relatório de Defeito (RRF)** | [`RRF-QA-08-Resolucao_Bug_335_Esquadria_Sem_Ferragem.md`](../../sprint-05/RRF-QA-08-Resolucao_Bug_335_Esquadria_Sem_Ferragem.md) |
| **Técnicas de Teste** | Análise de Valor Limite (BVA), Particionamento em Classes de Equivalência (PCE) e Regressão (`#333`, `#335`, `#372`) |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Histórico do Defeito `DF-JN-004` (Issue `#335`) e Revalidação

> [!NOTE]
> **Ciclo 1ª Rodada → Correção → Revalidação (`DF-JN-004`):**
> - **Falha detectada na 1ª rodada:** No Studio CAD (`WindowBuilderModal`), era possível forçar ferragem com quantidade `0`, porém o fluxo bloqueava avançar ou precificar quando nenhuma ferragem era selecionada ([Issue #335](https://github.com/ADS-IFPB-SR/alumigest/issues/335)).
> - **Correção aplicada (`fix/335-esquadria-sem-ferragem`):** Categorias `HARDWARE` e `FILM` tornaram-se opcionais com botão de remoção rápida `✕`, sincronização automática do puxador para `NONE` ("Sem Puxador") e cobertura de regressão no motor `BudgetPricingService` para esquadrias sem ferragens e com ferragem de quantidade zero.
> - **Revalidação final:** `13/13` execuções JUnit 5 aprovadas + homologação visual passo a passo no sistema real (`localhost:5173`).

---

## 3. Execução Real JUnit 5 e Cobertura JaCoCo

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="BudgetPricingServiceTest" jacoco:report
```
*(Executado na bateria consolidada de `05/12/2026 22:56:02 -03:00` — log integral em [`logs/EV-JN-003-be.log`](./logs/EV-JN-003-be.log).)*

### Resultado por Suíte (Surefire XML Real)

| Classe de Teste (Permalink `develop`) | Métodos | Execuções Surefire | Falhas | Erros | Tempo | Status |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| [`BudgetPricingServiceTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java) | **11** | **13** *(parametrização `{1, 3, 5}`)* | 0 | 0 | `1,086 s` | 🟢 **PASS** |

### Cobertura de Código (JaCoCo 0.8.13 — `target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`BudgetPricingService.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingService.java) | **95,8%** (`158/165`) | **97,0%** (`32/33`) | **75,0%** (`12/16`) | **100,0%** (`4/4`) |

---

## 4. Matriz Detalhada de Testes e Permalinks

| # | Método de Teste (Permalink `develop`) | Regra / Regressão Validada | Status |
|:---:|---|---|:---:|
| 1 | [`calculatePricing_Success_WithoutDiscount`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L75) | Precificação padrão sem desconto (materiais + mão de obra) | 🟢 PASS |
| 2 | [`calculatePricing_Success_With15PercentDiscount`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L101) | Desconto percentual de `15%` com arredondamento `HALF_UP` | 🟢 PASS |
| 3 | [`calculatePricing_ShouldNotEmbedLaborCostInItemSubtotal_Issue333Scenario`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L124) | Regressão `#333`: isolamento de mão de obra fora do subtotal do item | 🟢 PASS |
| 4 | [`calculatePricing_ShouldMultiplyMaterialsByItemQuantity`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L164) | Multiplicação correta dos insumos pela quantidade da esquadria | 🟢 PASS |
| 5 | [`calculatePricing_ThrowsException_WhenDiscountExceeds100`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L194) | BVA negativo: desconto `> 100%` lança `IllegalArgumentException` | 🟢 PASS |
| 6 | [`calculatePricing_ThrowsException_WhenMaterialNotFound`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L211) | Material inexistente no catálogo lança `ResourceNotFoundException` | 🟢 PASS |
| 7 | [`calculatePricing_Success_WithoutHardware`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L224-L251) | **Regressão `DF-JN-004` (`#335`):** precifica esquadria sem ferragem (`subtotal = 202.50`, `total = 402.50`) | 🟢 PASS |
| 8 | [`calculatePricing_Success_WithZeroQuantityHardware`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L254-L283) | **Regressão `DF-JN-004` (`#335`):** tolera ferragem com quantidade `0` (`totalPrice = 0.00`) | 🟢 PASS |
| 9 | [`calculatePricing_ShouldAddLaborCostOncePerLine_RegardlessOfQuantity`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L294) | **Regressão `#372` (`@ParameterizedTest` para qty = `1`, `3`, `5`):** MO fixa por linha, nunca multiplicada | 🟢 PASS (3/3) |
| 10 | [`calculatePricing_ShouldTreatNullLaborCostAsZero`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L314) | Regressão `#372`: trata `laborCost = null` como `0` sem `NullPointerException` | 🟢 PASS |
| 11 | [`calculatePricing_ShouldSumLaborCostPerLine_WithMultipleItems`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L330) | Soma correta de MO por linha em orçamento multi-itens | 🟢 PASS |

### Asserção de Regressão `DF-JN-004` (`BudgetPricingServiceTest.java#L223-L251`)
```java
@Test
@DisplayName("[Partição de Equivalência] Deve precificar esquadria sem ferragem (#335)")
void calculatePricing_Success_WithoutHardware() {
    // Apenas Vidro (material1) e Perfil (material2), sem nenhuma opção de ferragem
    budgetPricingService.calculatePricing(b);

    assertEquals(new BigDecimal("202.50"), esquadria.getSubtotal());
    assertEquals(new BigDecimal("402.50"), b.getSubtotal());
    assertEquals(new BigDecimal("402.50"), b.getTotal());
}
```

---

## 5. Evidências Visuais de Homologação Real (`DF-JN-004` / Issue `#335`)

### Painel Consolidado da Correção
![Evidência consolidada — Esquadria sem ferragem (Issue #335)](../../sprint-05/evidencias/evidencia-fix-335-esquadria-sem-ferragem.png)

### Passo a Passo no Sistema Real (`localhost:5173`)

| Etapa | Captura Homologada |
|---|---|
| **Passo 2 — Botão `✕` e tag `(Opcional)` em Ferragens** | ![Passo 2 com botão X](../../sprint-05/evidencias/evidencia-fix-335-localhost-passo2-com-botao-x.png) |
| **Passo 2 — Ferragem removida e subtotal recalculado** | ![Passo 2 sem ferragem](../../sprint-05/evidencias/evidencia-fix-335-localhost-passo2-sem-ferragem.png) |
| **Passo 3 — Transição automática para "Sem Puxador"** | ![Passo 3 sem puxador](../../sprint-05/evidencias/evidencia-fix-335-localhost-passo3-sem-puxador.png) |
| **Passo 4 — Resumo final e salvamento com sucesso** | ![Passo 4 resumo sucesso](../../sprint-05/evidencias/evidencia-fix-335-localhost-passo4-resumo-sucesso.png) |

---

## 6. Artefatos e Links Diretos

- 📄 **Log completo da execução:** [`logs/EV-JN-003-be.log`](./logs/EV-JN-003-be.log)
- 🛠️ **Relatório de Resolução de Defeito:** [`RRF-QA-08-Resolucao_Bug_335_Esquadria_Sem_Ferragem.md`](../../sprint-05/RRF-QA-08-Resolucao_Bug_335_Esquadria_Sem_Ferragem.md)
- 🔗 **Issue no GitHub:** [ADS-IFPB-SR/alumigest#335](https://github.com/ADS-IFPB-SR/alumigest/issues/335)
- 💻 **Código de teste (`develop`):** [`BudgetPricingServiceTest.java#L223-L283`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPricingServiceTest.java#L223-L283)
