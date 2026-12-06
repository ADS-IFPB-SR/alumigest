# EV-JN-001 — Catálogo de Produtos e Materiais (Backend WebMvc/DataJpa + Frontend `FamilyAutocompleteInput`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md) · [Log Backend (`EV-JN-001-be.log`)](./logs/EV-JN-001-be.log) · [Log Frontend (`EV-JN-001-fe.log`)](./logs/EV-JN-001-fe.log)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 30/30 testes automatizados (20 JUnit 5 + 10 Vitest) · 0 falhas · 0 erros · JaCoCo 100,0% linhas em `ProductController` e `MaterialController` · V8 94,44% linhas em `FamilyAutocompleteInput.tsx`**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-JN-001` |
| **Caso de Teste Coberto** | `CT-JN-001` — Catálogo de Produtos e Materiais — Consulta, Busca Textual e Filtro por Grupo |
| **Registro de Execução** | `EXC-JN-002` (Revalidado integralmente na baseline `develop` em `05/12/2026`) |
| **Requisitos Relacionados** | `RF001`, `RF002` (Manutenção de Catálogo, Categorias `GLASS`/`PROFILE`/`HARDWARE`/`FILM`, Busca Textual e Famílias) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Particionamento em Classes de Equivalência (PCE) e Teste de Integração WebMvc / DataJpa / Componente React |
| **Responsável** | Joseph Nichollas Abreu Cavalcante |
| **Branch / Baseline** | `docs/evidencias-testes-jn` (base `origin/develop` @ `adbe6ac0`) |
| **CI Pipeline (`develop`)** | [Run #47570432559 (CI Pipeline — Success)](https://github.com/ADS-IFPB-SR/alumigest/actions/runs/47570432559) |

---

## 2. Execução Real Full-Stack (Backend JUnit 5 + Frontend Vitest 5)

### Comandos Executados
```powershell
# Backend (JUnit 5 + JaCoCo)
Set-Location backend
.\mvnw.cmd checkstyle:check test -Dtest="ProductControllerTest,MaterialControllerTest,MaterialRepositoryTest,MaterialGroupRepositoryTest" jacoco:report

# Frontend (Vitest 5 + V8 Coverage)
Set-Location frontend
npx vitest run src/__tests__/features/catalog/FamilyAutocompleteInput.test.tsx --reporter=verbose --coverage
```

### Resultado Consolidado por Suíte

| Suíte de Teste (Permalink `develop`) | Camada | Execuções | Falhas | Erros | Tempo | Log |
|---|:---:|:---:|:---:|:---:|:---:|---|
| [`ProductControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/controller/ProductControllerTest.java) | WebMvc (MockMvc) | **7** | 0 | 0 | `0,700 s` | [`EV-JN-001-be.log`](./logs/EV-JN-001-be.log) |
| [`MaterialControllerTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/controller/MaterialControllerTest.java) | WebMvc (MockMvc) | **6** | 0 | 0 | `0,601 s` | [`EV-JN-001-be.log`](./logs/EV-JN-001-be.log) |
| [`MaterialRepositoryTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/repository/MaterialRepositoryTest.java) | DataJpa (H2) | **4** | 0 | 0 | `0,218 s` | [`EV-JN-001-be.log`](./logs/EV-JN-001-be.log) |
| [`MaterialGroupRepositoryTest.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/repository/MaterialGroupRepositoryTest.java) | DataJpa (H2) | **3** | 0 | 0 | `4,934 s` | [`EV-JN-001-be.log`](./logs/EV-JN-001-be.log) |
| [`FamilyAutocompleteInput.test.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/catalog/FamilyAutocompleteInput.test.tsx) | Componente React (Vitest) | **10** | 0 | 0 | `9,840 s` | [`EV-JN-001-fe.log`](./logs/EV-JN-001-fe.log) |
| **TOTAL `EV-JN-001`** | **Full-Stack (BE + FE)** | **30** | **0** | **0** | **`16,293 s`** | 🟢 **100% PASS** |

---

## 3. Cobertura de Código Real (JaCoCo 0.8.13 + Vitest V8)

### 3.1 Backend — JaCoCo (`backend/target/site/jacoco/jacoco.csv`)

| Classe de Produção (Permalink `develop`) | Instruções | Linhas | Branches | Métodos |
|---|:---:|:---:|:---:|:---:|
| [`ProductController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/catalog/controller/ProductController.java) | **100,0%** (`58/58`) | **100,0%** (`14/14`) | `N/A` | **100,0%** (`6/6`) |
| [`MaterialController.java`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/main/java/br/edu/ifpb/alumigest/catalog/controller/MaterialController.java) | **100,0%** (`50/50`) | **100,0%** (`16/16`) | **75,0%** (`3/4`) | **100,0%** (`3/3`) |

### 3.2 Frontend — Vitest V8 (`@vitest/coverage-v8`)

| Arquivo de Produção (Permalink `develop`) | % Stmts | % Branch | % Funcs | % Lines |
|---|:---:|:---:|:---:|:---:|
| [`FamilyAutocompleteInput.tsx`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/features/catalog/components/FamilyAutocompleteInput.tsx) | **94,73%** | **82,00%** | **87,50%** | **94,44%** |

---

## 4. Matriz Detalhada de Cenários e Permalinks (`develop`)

### 4.1 Backend — Controllers REST e Repositórios JPA (20/20)

| Camada | Classe / Escopo | Cenários Validados | Permalink Real (`develop`) | Status |
|:---:|---|---|---|:---:|
| **WebMvc** | `ProductControllerTest` (7) | CRUD completo de produtos com template (`201 Created`, `400 Bad Request` sem nome, `200 OK` listagem/busca/update, `404 Not Found`, `204 No Content`) | [`ProductControllerTest.java#L64-L209`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/controller/ProductControllerTest.java#L64-L209) | 🟢 PASS |
| **WebMvc** | `MaterialControllerTest` (6) | Listagem de insumos ativos, famílias distintas com/sem `groupCode`, filtro por categoria `GLASS`, alias `ALUMINUM` → `PROFILE` e erro `400` para categoria inválida | [`MaterialControllerTest.java#L53-L213`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/controller/MaterialControllerTest.java#L53-L213) | 🟢 PASS |
| **DataJpa** | `MaterialRepositoryTest` (4) | Persistência de vidro e perfil comercial, busca textual (`shouldSearchMaterialsByQuery` em `#L90`) e filtragem de insumos ativos por grupo (`shouldFilterActiveMaterialsByGroup` em `#L123`) | [`MaterialRepositoryTest.java#L42-L123`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/repository/MaterialRepositoryTest.java#L42-L123) | 🟢 PASS |
| **DataJpa** | `MaterialGroupRepositoryTest` (3) | Listagem ordenada de grupos ativos, busca `findByCodeIgnoreCase` e extensibilidade para novos setores industriais | [`MaterialGroupRepositoryTest.java#L25-L64`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/backend/src/test/java/br/edu/ifpb/alumigest/catalog/repository/MaterialGroupRepositoryTest.java#L25-L64) | 🟢 PASS |

### 4.2 Frontend — `FamilyAutocompleteInput.test.tsx` (10/10)

| # | Comportamento de UI / Acessibilidade Validado | Permalink Real (`develop`) | Status |
|:---:|---|---|:---:|
| 1–2 | Renderização de label, placeholder e contagem plural/singular de famílias cadastradas | [`FamilyAutocompleteInput.test.tsx#L31-L47`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/catalog/FamilyAutocompleteInput.test.tsx#L31-L47) | 🟢 PASS |
| 3–4 | Abertura do dropdown no foco, filtragem dinâmica e normalização em maiúsculas (`onChange`) | [`FamilyAutocompleteInput.test.tsx#L49-L67`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/catalog/FamilyAutocompleteInput.test.tsx#L49-L67) | 🟢 PASS |
| 5–6 | Seleção por clique em família existente e criação/seleção de nova família inédita | [`FamilyAutocompleteInput.test.tsx#L69-L92`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/catalog/FamilyAutocompleteInput.test.tsx#L69-L92) | 🟢 PASS |
| 7–10 | Navegação por teclado (`Enter` seleciona 1ª opção, `Escape` fecha), limpeza pelo botão `✕` e clique fora | [`FamilyAutocompleteInput.test.tsx#L94-L135`](https://github.com/ADS-IFPB-SR/alumigest/blob/develop/frontend/src/__tests__/features/catalog/FamilyAutocompleteInput.test.tsx#L94-L135) | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📄 **Log completo Backend (20/20 JUnit 5 + JaCoCo):** [`logs/EV-JN-001-be.log`](./logs/EV-JN-001-be.log)
- 📄 **Log completo Frontend (10/10 Vitest + V8 Coverage):** [`logs/EV-JN-001-fe.log`](./logs/EV-JN-001-fe.log)
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)
