# EV-JN-012 — Homologação Manual Exploratória A4 da Ficha Técnica de Oficina (`TM-OF-01` a `TM-OF-12`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Roteiro Manual `RTM-QA-04`](../../sprint-05/RTM-QA-04-Roteiro_Testes_Manuais_Ficha_Tecnica.md)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO (12/12 cenários manuais `TM-OF-01` a `TM-OF-12` homologados · 2 amostras PDF A4 reais arquivadas · 4 capturas 300 DPI validadas)**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-012` |
| **Casos de Teste Cobertos** | `CT-JN-043` (`TM-OF-01` a `TM-OF-08`) e `CT-JN-044` (`TM-OF-09` a `TM-OF-12`) |
| **Registro de Execução** | `EXC-JN-001` (Sprint 05 — `28/09/2026` a `30/09/2026`) |
| **Requisitos Relacionados** | `RF009`, `RNF001` (Sigilo Comercial Absoluto e Ergonomia de Chão de Fábrica — US-11) |
| **Defeitos Sanados no Ciclo** | `DF-JN-001` ([Issue #349](https://github.com/ADS-IFPB-SR/alumigest/issues/349)), `DF-JN-002` ([Issue #348](https://github.com/ADS-IFPB-SR/alumigest/issues/348)), `DF-JN-003` ([Issue #344](https://github.com/ADS-IFPB-SR/alumigest/issues/344)) e [Issue #345 (`RRF-QA-06`)](https://github.com/ADS-IFPB-SR/alumigest/issues/345) |
| **Técnica de Teste** | Teste Exploratório Manual, Inspeção Visual A4 e Auditoria de Sigilo Comercial |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |

---

## 2. Amostras PDF A4 Oficiais Versionadas no Repositório

Os documentos PDF reais gerados pelo motor vetorial OpenPDF em ambiente homologado encontram-se versionados e acessíveis diretamente no repositório:

| Artefato PDF A4 | Link Relativo | Permalink no GitHub (`develop`) | Finalidade da Amostra |
|---|---|---|---|
| **Amostra Oficial QA-04 (5 peças)** | [`amostra-ficha-tecnica-ORC-2026-QA04.pdf`](../../sprint-05/amostra-ficha-tecnica-ORC-2026-QA04.pdf) | [Abrir PDF no GitHub](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/docs/projeto-001/003-teste/sprint-05/amostra-ficha-tecnica-ORC-2026-QA04.pdf) | Homologação completa da Ficha de Usinagem e Corte (`TM-OF-01`..`12`): cabeçalho fabril, tabela 5 colunas, montantes opostos, checkboxes `[ ] Alumínio / [ ] Vidro / [ ] Montagem` e sigilo comercial absoluto. |
| **Amostra Pós-Correção Issue `#344`** | [`amostra-ficha-tecnica-FIX-344.pdf`](../../sprint-05/amostra-ficha-tecnica-FIX-344.pdf) | [Abrir PDF no GitHub](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/docs/projeto-001/003-teste/sprint-05/amostra-ficha-tecnica-FIX-344.pdf) | Comprovação integral da localização 100% em português (`BASCULANTE`, `Tubular`, `Direita`, `Fecho Concha`, `Ambos os Lados`) sem nenhum termo em inglês residual (`DF-JN-003`). |

---

## 3. Matriz de Homologação Manual (`CT-JN-043` e `CT-JN-044` — `RTM-QA-04`)

### 3.1 `CT-JN-043` — Layout Fabril, Geometria Vetorial e Montantes Opostos (`TM-OF-01` a `TM-OF-08`)

| Cenário (`RTM-QA-04`) | Critério Inspecionado | Resultado Obtido | Status |
|:---:|---|---|:---:|
| **`TM-OF-01`** | Visualização e alinhamento do botão `"Via Técnica"` (`[data-testid="btn-download-pdf-tecnico"]`) | Botão visível e integrado à barra de ações de `/orcamentos/:id` | 🟢 Aprovado |
| **`TM-OF-02`** | Feedback de loading (`animate-spin`, `"Gerando..."`) e prevenção de duplo clique | Estado `disabled` imediato bloqueando cliques concorrentes | 🟢 Aprovado |
| **`TM-OF-03`** | Download do binário `application/pdf` (`ORC-XXXX-tecnico.pdf`) + toast verde | Download concluído em `< 1,2 s` com revogação do Blob URL | 🟢 Aprovado |
| **`TM-OF-04`** | Cabeçalho fabril (`FICHA DE USINAGEM E CORTE`, badge `VIA TÉCNICA - USO INTERNO / OFICINA`) | Tipografia Helvetica fiel ao protótipo `ficha tecninca.html` | 🟢 Aprovado |
| **`TM-OF-05`** | Card de Obra (`CLIENTE / OBRA`, `VENDEDOR / CONTATO`, `VOLUME DO PEDIDO`) | Contraste adequado para impressão monocromática na oficina | 🟢 Aprovado |
| **`TM-OF-06`** | Tabela técnica de 5 colunas (`ITEM`, `ESQUEMA`, `ESPECIFICAÇÕES`, `FURAÇÃO/PUXADOR`, `STATUS`) | Aproveitamento integral da largura A4 (`595 pt`) sem estouro | 🟢 Aprovado |
| **`TM-OF-07`** | Motor gráfico vetorial (moldura `1.4 pt`, folga pontilhada, furos vermelhos, puxador) | Renderização vetorial limpa em OpenPDF sem perda de resolução | 🟢 Aprovado |
| **`TM-OF-08`** | Montantes opostos (furações no montante pivô esquerdo vs puxador no direito) | **Aprovado após correção (`NC-US11-01`):** zero colisão de cotas | 🟢 Aprovado |

### 3.2 `CT-JN-044` — Sigilo Comercial Absoluto, Checkboxes de Oficina e 100% Português (`TM-OF-09` a `TM-OF-12`)

| Cenário (`RTM-QA-04`) | Critério Inspecionado | Resultado Obtido | Status |
|:---:|---|---|:---:|
| **`TM-OF-09`** | Varredura visual de sigilo comercial em todas as células do PDF | **Zero menções** a `R$`, `BRL`, centavos, `"Preço"`, `"Subtotal"`, `"Desconto"` ou `"Total"` | 🟢 Aprovado |
| **`TM-OF-10`** | Checkboxes manuais na coluna `STATUS` para conferência física com caneta | `[ ] Alumínio`, `[ ] Vidro` e `[ ] Montagem` nítidos e bem espaçados | 🟢 Aprovado |
| **`TM-OF-11`** | Bloqueio para orçamento cancelado (`CANCELLED`) na UI e REST | Botão `disabled` com tooltip + rejeição HTTP `422` no backend | 🟢 Aprovado |
| **`TM-OF-12`** | Localização estrita 100% em português (zero enums brutos em inglês) | **Aprovado após correção (`DF-JN-003` / `#344`):** `BASCULANTE`, `Tubular`, `Direita`, `Fecho Concha` | 🟢 Aprovado |

---

## 4. Galeria Visual das Homologações em Alta Resolução (300 DPI)

| Fix / Issue | Relatório RRF | Evidência Visual Homologada |
|---|---|---|
| **`DF-JN-003` — Tradução 100% PT-BR** ([Issue #344](https://github.com/ADS-IFPB-SR/alumigest/issues/344)) | [`RRF-QA-07`](../../sprint-05/RRF-QA-07-Resolucao_Bug_344_Termos_Ingles_Detalhamento_PDF.md) | ![Fix #344 — Ficha Técnica em Português](../../sprint-05/evidencias/evidencia-fix-344-ficha-tecnica.png) |
| **Clamping de Rótulo de Puxador** ([Issue #345](https://github.com/ADS-IFPB-SR/alumigest/issues/345)) | [`RRF-QA-06`](../../sprint-05/RRF-QA-06-Resolucao_Bug_345_Cotas_Rotulo_Puxador_Cortados.md) | ![Fix #345 — Clamping do Rótulo do Puxador](../../sprint-05/evidencias/evidencia-fix-345-ficha-tecnica.png) |
| **`DF-JN-002` — 2 vs 3 Furos & NBR 10821** ([Issue #348](https://github.com/ADS-IFPB-SR/alumigest/issues/348)) | [`RRF-QA-05`](../../sprint-05/RRF-QA-05-Resolucao_Bug_348_Inconsistencia_Furacao.md) | ![Fix #348 — Sincronia de Furação e Alerta NBR 10821](../../sprint-05/evidencias/evidencia-fix-348-ficha-tecnica.png) |
| **`DF-JN-001` — Cotas Milimétricas Reais** ([Issue #349](https://github.com/ADS-IFPB-SR/alumigest/issues/349)) | [`RRF-QA-04`](../../sprint-05/RRF-QA-04-Resolucao_Bug_349_Ficha_Tecnica.md) | ![Fix #349 — Cotas Reais em Milímetros](../../sprint-05/evidencias/evidencia-fix-349-ficha-tecnica.png) |

---

## 5. Artefatos e Links Diretos

- 📋 **Roteiro Manual Exploratório Completo:** [`RTM-QA-04-Roteiro_Testes_Manuais_Ficha_Tecnica.md`](../../sprint-05/RTM-QA-04-Roteiro_Testes_Manuais_Ficha_Tecnica.md)
- 📄 **Amostra PDF Oficial QA-04:** [`amostra-ficha-tecnica-ORC-2026-QA04.pdf`](../../sprint-05/amostra-ficha-tecnica-ORC-2026-QA04.pdf)
- 📄 **Amostra PDF Pós-Fix #344:** [`amostra-ficha-tecnica-FIX-344.pdf`](../../sprint-05/amostra-ficha-tecnica-FIX-344.pdf)
- 📑 **Evidência Automatizada Complementar (Backend + Cypress):** [`EV-JN-004.md`](./EV-JN-004.md)
