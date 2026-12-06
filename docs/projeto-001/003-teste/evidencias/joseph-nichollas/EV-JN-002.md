# EV-JN-002 — Cálculo Paramétrico de Perfis de Alumínio para Esquadrias

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Bruto Backend (`EV-JN-002-be.log`)](./logs/EV-JN-002-be.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO (10/10 testes JUnit 5 · 0 falhas · 0 erros · 100,0% de cobertura JaCoCo em `ProfileQuantityCalculator`)**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-002` |
| **Caso de Teste Coberto** | `CT-JN-002` — Cálculo Paramétrico de Perfis de Alumínio para Esquadrias |
| **Registro de Execução** | `EXC-JN-002` (Revalidado integralmente na baseline `develop` em `05/12/2026`) |
| **Requisito Relacionado** | `RF007` (Orçamentos & Motor Paramétrico de Esquadrias) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnica de Teste** | Particionamento em Classes de Equivalência (PCE) |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Escopo Validado e Regras Geométricas

Esta evidência comprova a exatidão matemática do motor `ProfileQuantityCalculator` (`br.edu.ifpb.alumigest.budgets.calculator`) no cálculo de metragem linear de perfis de alumínio para todas as tipologias homologadas do AlumiGest, incluindo a resolução de aliases em `TemplateType.from(...)` e a multiplicação exata pela quantidade de unidades da linha do orçamento:

- **Giro 1 Folha (`SWING_1_LEAF`):** $2W + 2H$
- **Giro 2 Folhas (`SWING_2_LEAF`):** $2W + 4H$ — validando o caso real de produção (`1600 × 2150 mm` → `11.80 m`)
- **Correr 1 a 4 Folhas (`SLIDING_1..4_LEAF`):** $2W + 2H$, $2W + 4H$, $2W + 6H$, $2W + 8H$
- **Maxim-Ar 1 Folha (`MAX_AR_WINDOW_1_LEAF`), Frente de Gaveta (`DRAWER_FRONT`) e Painel Fixo (`FIXED_PANEL`):** $2W + 2H$

---

## 3. Execução Real JUnit 5 e Cobertura JaCoCo

### Comando Executado
```powershell
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="ProfileQuantityCalculatorTest" jacoco:report
```
*(Executado na bateria consolidada de 19 suítes backend em `05/12/2026 22:56:02 -03:00` — `BUILD SUCCESS`, log completo em [`logs/EV-JN-002-be.log`](./logs/EV-JN-002-be.log).)*

### Resultado por Suíte (Surefire XML Real)

| Classe de Teste (Permalink `develop`) | Execuções | Falhas | Erros | Tempo | Status |
|---|:---:|:---:|:---:|:---:|:---:|
| [`ProfileQuantityCalculatorTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java) | **10** | 0 | 0 | `0,514 s` | 🟢 **PASS** |

### Cobertura de Código (JaCoCo 0.8.13 — `target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`ProfileQuantityCalculator.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculator.java) | **100,0%** (`86/86`) | **100,0%** (`12/12`) | **100,0%** (`5/5`) | **100,0%** (`3/3`) |
| [`TemplateType.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/budgets/calculator/TemplateType.java) | **99,2%** (`262/264`) | **96,7%** (`29/30`) | **80,0%** (`16/20`) | **100,0%** (`6/6`) |

---

## 4. Matriz Detalhada de Testes e Permalinks

| # | Método de Teste (Permalink `develop`) | Fórmula / Cenário Validado | Resultado Esperado e Obtido | Tempo |
|:---:|---|---|---|:---:|
| 1 | [`testSwing1Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L22-L27) | `SWING_1_LEAF` (`800 × 2100 mm`) | `5.80 m` (`PASS`) | `0,324 s` |
| 2 | [`testSwing2Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L31-L46) | `SWING_2_LEAF` (`1600 × 2150 mm`, `600 × 2150 mm`, `1200 × 2100 mm`) | **`11.80 m`**, `9.80 m`, `10.80 m` (`PASS`) | `0,003 s` |
| 3 | [`testSliding1Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L50-L55) | `SLIDING_1_LEAF` (`1000 × 2000 mm`) | `6.00 m` (`PASS`) | `0,005 s` |
| 4 | [`testSliding2Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L59-L64) | `SLIDING_2_LEAF` (`1600 × 2100 mm`) | `11.60 m` (`PASS`) | `0,001 s` |
| 5 | [`testSliding3Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L68-L73) | `SLIDING_3_LEAF` (`2400 × 2100 mm`) | `17.40 m` (`PASS`) | `0,003 s` |
| 6 | [`testSliding4Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L77-L82) | `SLIDING_4_LEAF` (`3200 × 2100 mm`) | `23.20 m` (`PASS`) | `0,001 s` |
| 7 | [`testMaxAr1Leaf`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L86-L91) | `MAX_AR_WINDOW_1_LEAF` (`600 × 600 mm`) | `2.40 m` (`PASS`) | `0,004 s` |
| 8 | [`testDrawerAndFixedPanel`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L95-L103) | `DRAWER_FRONT` (`500 × 200 mm`) e `FIXED_PANEL` (`1000 × 1000 mm`) | `1.40 m` e `4.00 m` (`PASS`) | `0,002 s` |
| 9 | [`testMultipleUnitsQuantity`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L107-L111) | `SLIDING_2_LEAF` (`1600 × 2100 mm`, `qty = 3`) | `34.80 m` (`PASS`) | `0,002 s` |
| 10 | [`testTemplateTypeFromAliases`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L115-L122) | Aliases (`SWING_DOOR_2F`, `SLIDING_DOOR_2F..4F`, `AWNING_WINDOW_1F`, `FRONT_DRAWER`) | Mapeamento canônico sem erro (`PASS`) | `0,002 s` |

### Asserção-Chave Auditada (`ProfileQuantityCalculatorTest.java#L31-L35`)
```java
@Test
@DisplayName("Giro 2 Folhas: 2W + 4H")
void testSwing2Leaf() {
    // W = 1600mm (1.6m), H = 2150mm (2.15m) -> Caso de teste real do usuário (11.80m ~ 12m)
    // 2 * 1.6 + 4 * 2.15 = 3.20 + 8.60 = 11.80m
    BigDecimal result1600 = calculator.calculate(TemplateType.SWING_2_LEAF, 1600, 2150, 1, null);
    assertEquals(new BigDecimal("11.80"), result1600);
```

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo da execução:** [`logs/EV-JN-002-be.log`](./logs/EV-JN-002-be.log)
- 💻 **Código de teste no GitHub (`develop`):** [`ProfileQuantityCalculatorTest.java#L31-L46`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/budgets/calculator/ProfileQuantityCalculatorTest.java#L31-L46)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
