# EV-JN-004 — Via Técnica de Oficina (PDF A4), Motor Vetorial de Usinagem, Regra NBR 10821 e Jornada E2E (`DF-JN-001` a `DF-JN-003`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-JN-004-be.log`)](./logs/EV-JN-004-be.log) · [Log Cypress (`EV-JN-004-cypress.log`)](./logs/EV-JN-004-cypress.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO *(Revalidado após correção de `DF-JN-001`, `DF-JN-002` e `DF-JN-003`)* — 132/132 execuções JUnit 5 + 4/4 E2E Cypress (`technical_pdf_journey.cy.ts`) · 0 falhas · 0 erros**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-004` |
| **Casos de Teste Cobertos** | `CT-JN-004`, `CT-JN-013`, `CT-JN-014`, `CT-JN-015`, `CT-JN-016`, `CT-JN-017`, `CT-JN-018`, `CT-JN-042` (**8 CTs**) |
| **Registro de Execução** | `EXC-JN-001` (Revalidado na baseline `develop` em `05/12/2026`) |
| **Requisitos Relacionados** | `RF009`, `RNF001` (Sigilo Comercial Absoluto e Ficha Técnica de Oficina — US-11) |
| **Defeitos Associados** | **`DF-JN-001`** ([Issue #349](https://github.com/ADS-IFPB-SR/alumigest/issues/349)), **`DF-JN-002`** ([Issue #348](https://github.com/ADS-IFPB-SR/alumigest/issues/348)), **`DF-JN-003`** ([Issue #344](https://github.com/ADS-IFPB-SR/alumigest/issues/344)) — *todos resolvidos e revalidados* |
| **Relatórios Técnicos Sprint 05** | [`RTE-QA-04`](../../sprint-05/RTE-QA-04-Relatorio_Testes_Ficha_Tecnica_Oficina.md) · [`RRF-QA-04 (#349)`](../../sprint-05/RRF-QA-04-Resolucao_Bug_349_Ficha_Tecnica.md) · [`RRF-QA-05 (#348)`](../../sprint-05/RRF-QA-05-Resolucao_Bug_348_Inconsistencia_Furacao.md) · [`RRF-QA-07 (#344)`](../../sprint-05/RRF-QA-07-Resolucao_Bug_344_Termos_Ingles_Detalhamento_PDF.md) |
| **Técnicas de Teste** | Tabela de Decisão, Análise de Valor Limite (`1800 mm` vs `2100 mm`), Transição de Estados, Teste Negativo e Sistema E2E |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Execução Real Backend (JUnit 5 + JaCoCo) e E2E (Cypress 15)

### Comandos Executados
```powershell
# Backend (JUnit 5 + JaCoCo)
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="TechnicalMachiningResolverTest,BudgetPdfDrawingHelperTest,BudgetControllerIntegrationTest" jacoco:report

# Frontend E2E (Cypress 15.21.1 / Electron 138 headless)
Set-Location frontend
$env:CYPRESS_mockAuth="true"
npx cypress run --spec "cypress/e2e/budgets/technical_pdf_journey.cy.ts"
```

### Resultados Consolidados (XMLs Surefire Reais + Cypress)

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`TechnicalMachiningResolverTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java) | Unidade BE | **18** | 0 | 0 | `0,044 s` | [`EV-JN-004-be.log`](./logs/EV-JN-004-be.log) |
| [`BudgetPdfDrawingHelperTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/BudgetPdfDrawingHelperTest.java) | Unidade BE (OpenPDF) | **90** *(42 métodos parametrizados)* | 0 | 0 | `0,929 s` | [`EV-JN-004-be.log`](./logs/EV-JN-004-be.log) |
| [`BudgetControllerIntegrationTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/controller/BudgetControllerIntegrationTest.java) | Integração BE (Spring Boot) | **24** *(6 classes `@Nested`)* | 0 | 0 | `60,544 s` | [`EV-JN-004-be.log`](./logs/EV-JN-004-be.log) |
| [`technical_pdf_journey.cy.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/budgets/technical_pdf_journey.cy.ts) | E2E Cypress 15 | **4** | 0 | 0 | `5,000 s` | [`EV-JN-004-cypress.log`](./logs/EV-JN-004-cypress.log) |
| **TOTAL `EV-JN-004`** | **Full-Stack** | **136** | **0** | **0** | **`66,517 s`** | 🟢 **100% PASS** |

### Cobertura de Código Backend (JaCoCo 0.8.13 — `target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`BudgetPdfDrawingHelper.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/service/pdf/BudgetPdfDrawingHelper.java) | **93,8%** (`1532/1633`) | **94,5%** (`307/325`) | **83,6%** (`112/134`) | **100,0%** (`44/44`) |
| [`TechnicalMachiningResolver.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolver.java) | **90,3%** (`723/801`) | **88,2%** (`149/169`) | **73,8%** (`127/172`) | **95,0%** (`19/20`) |
| [`TechnicalMachiningContext.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningContext.java) | **86,9%** (`185/213`) | **94,4%** (`34/36`) | **59,6%** (`31/52`) | **83,3%** (`10/12`) |
| [`BudgetController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/controller/BudgetController.java) | **60,3%** (`120/199`) | **64,2%** (`34/53`) | `N/A` | **58,8%** (`10/17`) |

*(Nota: `BudgetController` reflete exclusivamente a cobertura da suíte `BudgetControllerIntegrationTest` desta ficha, sem incluir `BudgetControllerTest`.)*

---

## 3. Rastreabilidade por Caso de Teste (`CT-JN-004`, `CT-JN-013`..`018`, `CT-JN-042`)

| CT | Cenário Validado | Permalink Real no Código (`develop`) | Defeito (1ª Rodada) | Status |
|:---:|---|---|:---:|:---:|
| **`CT-JN-004`** | `GET /api/budgets/{id}/pdf/tecnico` (`200 OK`, alias `/api/orcamentos/...`), bloqueio `CANCELLED` (`422`), ID inexistente (`404`) + sigilo comercial e tradução 100% PT-BR | [`BudgetControllerIntegrationTest.java#L606-L659`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/controller/BudgetControllerIntegrationTest.java#L606-L659) · [`BudgetPdfServiceTest.java#L926-L1152`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/BudgetPdfServiceTest.java#L926-L1152) | `DF-JN-003` (`#344`) | 🟢 Revalidado |
| **`CT-JN-013`** | Fallback defensivo seguro para `BudgetItem = null` (`hasDrilling = false`, `hasHandle = false`, `aspectRatio = 0.75f`) | [`TechnicalMachiningResolverTest.java#L26-L35`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L26-L35) | — | 🟢 Aprovado |
| **`CT-JN-014`** | Eliminação de `"Dist. Iguais"` e cálculo de cotas milimétricas reais a partir da base (`240/1000/1760 mm` em `2000 mm` e `252/1050/1848 mm` em `2100 mm`) | [`TechnicalMachiningResolverTest.java#L50-L63`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L50-L63) · [`#L232-L247`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L232-L247) | `DF-JN-001` (`#349`) | 🟢 Revalidado |
| **`CT-JN-015`** | Furações `CUSTOM_DISTANCES` (`[250.0, 1050.0, 1850.0]`) e chave frontend `customPositionsMm` | [`TechnicalMachiningResolverTest.java#L86-L114`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L86-L114) | — | 🟢 Aprovado |
| **`CT-JN-016`** | `mode: NONE` omite furações (`0` furos) vs `drillingConfig` vazio aplica fallback de 3 furos em `SWING_DOOR_1F` | [`TechnicalMachiningResolverTest.java#L117-L143`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L117-L143) | — | 🟢 Aprovado |
| **`CT-JN-017`** | Sincronia 2 vs 3 furos (`divisionType: "EQUAL"`, `holeCount`) + regra normativa **ABNT NBR 10821** (`> 1800 mm` com 2 dobradiças → `true`; `3` dobradiças ou `<= 1800 mm` ou `SLIDING_DOOR_2F` → `false`) | [`TechnicalMachiningResolverTest.java#L250-L297`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L250-L297) | `DF-JN-002` (`#348`) | 🟢 Revalidado |
| **`CT-JN-018`** | Puxador tubular `400mm` (`onRightSide = true`, `centerYRatio = 0.50f`) + mapeamento `OpeningDirection` (`LEFT` / `RIGHT`) | [`TechnicalMachiningResolverTest.java#L146-L184`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/service/pdf/technical/TechnicalMachiningResolverTest.java#L146-L184) | — | 🟢 Aprovado |
| **`CT-JN-042`** | 4 cenários E2E Cypress: fluxo feliz com loading/anti-duplo clique (`3299ms`), bloqueio `CANCELLED` (`547ms`), resiliência erro 422 (`840ms`) e aba Romaneio Técnico (`698ms`) | [`technical_pdf_journey.cy.ts#L103-L222`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/budgets/technical_pdf_journey.cy.ts#L103-L222) | — | 🟢 Aprovado |

### Asserções de Regressão `DF-JN-001` e `DF-JN-002` (`TechnicalMachiningResolverTest.java#L232-L264`)
```java
@Test
@DisplayName("US-11.2 / Issue #349: furações equidistantes não contêm 'Dist. Iguais' e são precisas")
void deveEliminarDistIguaisEFormatarMilimetrosReais() {
    // ...
    assertEquals("252 mm", ctx.drillingHoles().get(0).label());
    assertEquals("1050 mm", ctx.drillingHoles().get(1).label());
    assertEquals("1848 mm", ctx.drillingHoles().get(2).label());
}

@Test
@DisplayName("US-11.2 / Issue #348: resolve furação com payload divisionType e holeCount")
void deveResolverFuracaoComDivisionTypeEHoleCount() {
    // ...
    assertEquals(2, ctx.drillingHoles().size(), "Deve resolver exatamente 2 furos");
    assertTrue(ctx.hasNbr10821Warning(), "Porta de giro > 1800mm com 2 dobradiças deve alertar NBR 10821");
}
```

---

## 4. Defeitos Corrigidos (`DF-JN-001` a `DF-JN-003`) e Evidências Visuais (300 DPI)

### `DF-JN-001` — Cotas Milimétricas Reais e Puxador Duplo Central ([Issue #349](https://github.com/ADS-IFPB-SR/alumigest/issues/349) · [`RRF-QA-04`](../../sprint-05/RRF-QA-04-Resolucao_Bug_349_Ficha_Tecnica.md))
Substituição de `"Dist. Iguais"` por cotas reais acumuladas em `mm`, padronização de unidades (`mm`) e reposicionamento com máscara opaca (*pill background*) do rótulo do puxador duplo em `SWING_DOOR_2F`.

![Evidência visual — Fix Issue #349 (Cotas reais em mm e puxador duplo)](../../sprint-05/evidencias/evidencia-fix-349-ficha-tecnica.png)

### `DF-JN-002` — Sincronia Texto × Desenho (2 vs 3 Furos) e Alerta ABNT NBR 10821 ([Issue #348](https://github.com/ADS-IFPB-SR/alumigest/issues/348) · [`RRF-QA-05`](../../sprint-05/RRF-QA-05-Resolucao_Bug_348_Inconsistencia_Furacao.md))
Eliminação do texto estático `"3 furos"` em favor do contexto dinâmico `TechnicalMachiningContext` + inclusão do alerta consultivo vermelho `[!] NBR 10821: Recomendado mín. 3 dobradiças para altura > 1800mm`.

![Evidência visual — Fix Issue #348 (Sincronia de furação e alerta NBR 10821)](../../sprint-05/evidencias/evidencia-fix-348-ficha-tecnica.png)

### `DF-JN-003` — Tradução Estrita 100% Português na Via Técnica ([Issue #344](https://github.com/ADS-IFPB-SR/alumigest/issues/344) · [`RRF-QA-07`](../../sprint-05/RRF-QA-07-Resolucao_Bug_344_Termos_Ingles_Detalhamento_PDF.md))
Remoção de todos os enums brutos em inglês (`AWNING WINDOW`, `TUBULAR`, `RIGHT`, `SHELL_LOCK`) via dicionário unificado em `BudgetPdfService.java`.

![Evidência visual — Fix Issue #344 (100% localizado em português)](../../sprint-05/evidencias/evidencia-fix-344-ficha-tecnica.png)

---

## 5. Artefatos e Links Diretos

- 📄 **Log Backend (132 execuções JUnit 5 + JaCoCo):** [`logs/EV-JN-004-be.log`](./logs/EV-JN-004-be.log)
- 📄 **Log Cypress E2E (4/4 passing):** [`logs/EV-JN-004-cypress.log`](./logs/EV-JN-004-cypress.log)
- 📑 **Relatório Técnico QA-04:** [`RTE-QA-04-Relatorio_Testes_Ficha_Tecnica_Oficina.md`](../../sprint-05/RTE-QA-04-Relatorio_Testes_Ficha_Tecnica_Oficina.md)
- 📑 **Homologação Manual A4 complementar:** [`EV-JN-012.md`](./EV-JN-012.md)
