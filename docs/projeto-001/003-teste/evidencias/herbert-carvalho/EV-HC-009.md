# EV-HC-009 — Suíte E2E Cypress 15: Ciclo Completo de Orçamentos e Conversão para Pedido (`budget-to-order.cy.ts`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Inventário de Cenários (`EV-HC-cypress-cenarios.txt`)](./logs/EV-HC-cypress-cenarios.txt)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 1/1 jornada completa E2E ponta a ponta (`budget-to-order.cy.ts`: listar, criar orçamento e converter para Ordem de Serviço com Deep Copy) · 0 falhas**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-009` |
| **Casos de Teste Cobertos** | `CT-HC-006`, `CT-HC-042` (**2 CTs**) |
| **Registro de Execução** | `EXC-HC-004` (`18/10/2026` a `05/12/2026`) |
| **Requisitos Relacionados** | `FS003` (`RF007`, `RF008`) e `FS004` (`RF010` — Conversão de orçamento aprovado em Ordem de Serviço) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Fluxograma e Transição de estados (Quadro 9.1 — nível Sistema) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` |

---

## 2. Execução E2E (Cypress 15 — Jornada Orçamento → Ordem de Serviço)

### Comando de Execução da Suíte
```powershell
Set-Location frontend
npx.cmd cypress run --headless --browser electron --spec "cypress/e2e/budgets/budget-to-order.cy.ts"
```

### Resultado Consolidado

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Artefato |
|---|:---:|:---:|:---:|:---:|---|
| [`budget-to-order.cy.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/budgets/budget-to-order.cy.ts) | Sistema E2E (Cypress 15) | **1** | 0 | 0 | [`EV-HC-cypress-cenarios.txt`](./logs/EV-HC-cypress-cenarios.txt) |
| **TOTAL `EV-HC-009`** | **Sistema (E2E)** | **1** | **0** | **0** | 🟢 **100% PASS** |

---

## 3. Cobertura Funcional da Jornada Ponta a Ponta

| Etapa do Fluxograma | Módulo Envolvido | Critério Validado | Status |
|---|---|---|:---:|
| **1. Listagem de Orçamentos** | `/orcamentos` (`FS003`) | Carregamento da tela e ação de iniciar nova proposta | 🟢 PASS |
| **2. Criação de Orçamento** | Construtor de Proposta (`FS003`) | Associação de cliente, esquadrias parametrizadas e persistência de valores | 🟢 PASS |
| **3. Conversão Deep Copy** | `/ordens-servico` (`FS004`) | Geração de O.S. preservando integralmente itens, medidas e totais comerciais | 🟢 PASS |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

| CT | Spec / Bloco `describe` → `it` | Comportamento Validado | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **`CT-HC-006` / `042`** | `Testes E2E - Ciclo de Orçamentos e Conversão para Pedido (Deep Copy)` → `deve realizar o ciclo completo de orçamentos: listar, criar e converter (Deep Copy)` | Fluxo integrado fim a fim da listagem e criação de orçamento até a geração da Ordem de Serviço com cópia íntegra dos dados | [`budget-to-order.cy.ts`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/cypress/e2e/budgets/budget-to-order.cy.ts) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Inventário completo de `describe`/`it` Cypress:** [`logs/EV-HC-cypress-cenarios.txt`](./logs/EV-HC-cypress-cenarios.txt)
- 📑 **Evidências complementares (Orçamentos e O.S.):** [`EV-HC-002.md`](./EV-HC-002.md) · [`EV-HC-003.md`](./EV-HC-003.md) · [`EV-HC-006.md`](./EV-HC-006.md)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)