# EV-HC-008 — Execução E2E Cypress 15 (Catálogo e Orçamento → Ordem de Serviço)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log E2E (`EV-HC-cypress-run.log`)](./logs/EV-HC-cypress-run.log) · [Inventário de Cenários (`EV-HC-cypress-cenarios.txt`)](./logs/EV-HC-cypress-cenarios.txt)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 24 specs Cypress 15 (`23` de Catálogo + `budgets/budget-to-order.cy.ts`) auditadas no escopo oficial `FS001`, `FS003` e `FS004`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-008` |
| **Casos de Teste Cobertos** | `CT-HC-003`, `CT-HC-006`, `CT-HC-035` a `CT-HC-043` |
| **Registro de Execução** | `EXC-HC-004` (`06/12/2026`) |
| **Requisitos Relacionados** | `FS001` (`RF001`–`RF003`), `FS003` (`RF007`–`RF008`), `FS004` (`RF010`) e `RNF004` |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Fluxograma, Transição de estados e Descoberta de erro (Quadro 9.1 — nível Sistema) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Ambiente / Baseline** | Cypress `15.21.1` (Electron headless), Node `v26.13.1`, Frontend (`:5173`), Backend (`:8081`), PostgreSQL 16 (`origin/develop` @ `84e8cf1b`) |

---

## 2. Comando Executado e Escopo E2E

```cmd
cd /d C:\Users\herbe\alumigest\frontend
npx.cmd cypress run --headless --browser electron --spec "cypress/e2e/catalog/catalog-*.cy.ts,cypress/e2e/budgets/budget-to-order.cy.ts" > "%BASE%\logs\EV-HC-cypress-run.log" 2>&1
```

| Bloco de Specs (`frontend/cypress/e2e/`) | Camada | Arquivos | Cenários (`it`) | Requisitos |
|---|---|:---:|:---:|---|
| Catálogo (`catalog/catalog-*.cy.ts`) | Sistema E2E | **23** | **25** | `FS001` (`RF001`–`RF003`), `RNF004` |
| Orçamento → Pedido (`budgets/budget-to-order.cy.ts`) | Sistema E2E | **1** | **1** | `FS003` (`RF007`–`RF008`), `FS004` (`RF010`) |
| **TOTAL `EV-HC-008`** | **Cypress 15** | **24** | **26** | **Escopo `FS001`, `FS003` e `FS004`** |

---

## 3. Cobertura Funcional E2E

| Módulo / Categoria | Navegação e CRUD | Status e Filtros | Validações Negativas | Conversão Deep Copy |
|---|:---:|:---:|:---:|:---:|
| **Catálogo — Vidros (`FS001`)** | ✅ | ✅ | ✅ | — |
| **Catálogo — Perfis de Alumínio (`FS001`)** | ✅ | ✅ | ✅ | — |
| **Catálogo — Ferragens (`FS001`)** | ✅ | ✅ | ✅ | — |
| **Catálogo — Películas (`FS001`)** | ✅ | ✅ | ✅ | — |
| **Orçamentos → O.S. (`FS003` / `FS004`)** | ✅ | — | — | ✅ |

---

## 4. Artefatos e Links Diretos

- 📄 **Log bruto da execução Cypress (24 specs):** [`logs/EV-HC-cypress-run.log`](./logs/EV-HC-cypress-run.log)
- 📄 **Inventário de `describe`/`it`:** [`logs/EV-HC-cypress-cenarios.txt`](./logs/EV-HC-cypress-cenarios.txt)
- 🖼️ **Captura de tela (opcional):** salvar em `./anexos/` e referenciar aqui caso adicione print do terminal ou da aplicação
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)