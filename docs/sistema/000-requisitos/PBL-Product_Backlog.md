# 📋 PBL — Product Backlog (AlumiGest)

**Projeto:** AlumiGest — Sistema de Gestão para Vidraçaria e Esquadrias  
**Cliente:** Alumiportas | **PO:** José Guylherme dos Santos Melo | **Tech Lead:** Italo Jefferson Lima dos Santos  
**Versão:** 5.0 (Alinhado com o Corte Oficial da **1ª Release em Produção `v1.0.0`** — Sprints 01 a 10, até **`US-50`**)  
**Data:** 01 de Dezembro de 2026  

---

## 🎯 Ponto de Corte Oficial da 1ª Release em Produção (`v1.0.0`)

O **Primeiro Release oficial em produção (`v1.0.0`)** abrange **da Sprint 01 até a Sprint 10**, encerrando exatamente no item **`US-50`** (**22 User Stories funcionais entregues** + Homologação Integrada incorporada no *Definition of Done*):

- **Incluído na Release `v1.0.0`:** `US-01` a `US-11` (Sprints 01–05), `US-13` a `US-18` (Sprints 06–07), `US-46` e `US-47` (Sprint 08), `US-21` e `US-22` (Sprint 09) e **`US-48`, `US-49` e `US-50`** (Sprint 10 — ponto de corte).
- **Fora da Release `v1.0.0` (Backlog Pós-Release / Evoluções Futuras):** `US-19`, `US-20` (refinamentos extras), `US-24` a `US-26` (PIX), `US-30` (Fluxo de Caixa Mensal), `US-33` (O.S. em campo), `US-37` (PWA Offline), `US-40` (Importador CSV), `US-43` a `US-45` (Sustentação/Auditoria) e itens de segurança avançada (`RF-005` lockout e `RF-006` auditoria).

---

## 1. 🎯 Visão Geral das Releases e Sprints

O backlog do AlumiGest é executado em **Sprints quinzenais**, priorizado dinamicamente junto ao Product Owner:

```mermaid
gantt
    title Cronograma Real de Sprints e Releases — AlumiGest
    dateFormat  YYYY-MM-DD
    section 1º Release em Produção (v1.0.0 — Sprints 01 a 10)
    Sprint 01 - Iniciação & Governança (US-01)                   :done, s1, 2026-07-28, 2026-08-15
    Sprint 02 - Catálogo de Materiais & Fichas (US-02, US-03)    :done, s2, 2026-08-04, 2026-08-17
    Sprint 03 - Clientes, Orçamentos & Templates (US-04..US-08)  :done, s3, 2026-08-18, 2026-08-31
    Sprint 04 - Templates SVG, Descontos & SonarQube (US-09 P1)  :done, s4, 2026-09-01, 2026-09-14
    Sprint 05 - Descontos & PDFs Comercial/Técnico (US-09..11)   :done, s5, 2026-09-15, 2026-09-28
    Sprint 06 - Pedidos/O.S., Lock de Preços & PDF (US-13..16)   :done, s6, 2026-09-29, 2026-10-12
    Sprint 07 - Etiquetas Térmicas & Kanban Fabril (US-17, 18)   :done, s7, 2026-10-13, 2026-10-26
    Sprint 08 - Venda Avulsa (US-46) & Central 360° (US-47)      :done, s8, 2026-10-27, 2026-11-09
    Sprint 09 - Estoque Make-to-Order & Kardex (US-21, US-22)    :done, s9, 2026-11-10, 2026-11-23
    Sprint 10 - Login JWT, Senha, Config/PDF & DoD (US-48..50)   :active, s10, 2026-11-24, 2026-12-07
    section Evoluções Pós-Release 1.0 (Financeiro, PIX & PWA)
    Sprints Futuras - PIX, Fluxo de Caixa (US-30), OS PDF & PWA  :s11, 2026-12-08, 2027-01-31
    section Sustentação & Governança Corporativa
    Sustentação - Backup, Auditoria & Monitoramento (US-43..45)  :s16, 2027-02-01, 2027-02-28
```

> 💡 **Referência de Sincronização**: Consulte a [Tabela De-Para Oficial](../../planejamento/de-para-user-stories.md), o [Pacote da Sprint 10](../../planejamento/sprint-10/README.md) e o [Backlog Centralizado](../../planejamento/backlog/README.md).

---

## 2. 📦 Estrutura de Épicos e User Stories (`US-01` a `US-50`)

### 🏆 Primeiro Release em Produção (`v1.0.0` — Sprints 01 a 10 | Corte na `US-50`)

#### 🟢 Bloco 1: Fundação, Catálogo & Orçamentos Comerciais (Sprints 01 a 05 — `v0.1.0` a `v0.5.0`)
* **EP-01: Governança & Infraestrutura Base (Sprint 01)**
  * `US-01`: Configurar Infraestrutura Monorepo, Docker e Governança *(Concluída)*
* **EP-02: Catálogo de Materiais & Fichas Técnicas (Sprint 02)**
  * `US-02`: Gerenciar Catálogo de Materiais Genérico (Vidros, Perfis, Ferragens, Películas) *(Concluída)*
  * `US-03`: Gerenciar Produtos e Fichas Técnicas de Esquadrias *(Concluída)*
* **EP-03: Clientes, Motor de Precificação & Templates Paramétricos (Sprint 03)**
  * `US-04`: Gerenciar Clientes PF e PJ *(Concluída)*
  * `US-05`: Refatorar Produtos com Templates Paramétricos de Esquadrias *(Concluída)*
  * `US-06`: Criar e Gerenciar Orçamentos de Venda *(Concluída)*
  * `US-07`: Motor de Cálculo Físico e Precificação de Orçamentos *(Concluída)*
  * `US-08`: Pipeline CI/CD com SonarQube e Testes E2E Cypress *(Concluída)*
* **EP-04: Condições Comerciais & Propostas em PDF (Sprints 04 e 05)**
  * `US-09`: Aplicar Descontos e Condições Comerciais no Orçamento *(Concluída)*
  * `US-10`: Emitir e Exportar Orçamento em PDF - Via Comercial e WhatsApp *(Concluída)*
  * `US-11`: Emitir Orçamento em PDF - Via Técnica de Oficina *(Concluída)*
  * *Nota (`US-12`):* Homologação incorporada no *Definition of Done (DoD)* de `US-10` e `US-11`.

#### 🟢 Bloco 2: Pedidos/O.S., Chão de Fábrica, Expansão Comercial & Estoque (Sprints 06 a 09 — `v0.6.0` a `v0.9.0`)
* **EP-05: Pedidos de Venda / O.S. & Lock de Preços (Sprint 06 — `v0.6.0`)**
  * `US-13`: Aprovar Orçamento e Converter em Pedido de Venda / O.S. *(Concluída)*
  * `US-14`: Snapshot Imutável e Lock de Preços do Pedido *(Concluída)*
  * `US-15`: Gestão de Status, Prazos e Cancelamento de Pedidos *(Concluída)*
  * `US-16`: Emissão do Comprovante do Pedido de Venda *(Concluída)*
* **EP-06: Identificação no Chão de Fábrica & Kanban Operacional (Sprint 07 — `v0.7.0`)**
  * `US-17`: Emitir Etiquetas de Identificação de Peças por Item do Pedido (100×60mm PDF & BPLB) *(Concluída)*
  * `US-18`: Acompanhar Produção via Painel Kanban de Pedidos de Venda *(Concluída)*
* **EP-07: Expansão Comercial, Atendimento 360° & Ficha Técnica (Sprint 08 — `v0.8.0`)**
  * `US-46`: Módulo de Venda Avulsa de Partes (Vidro m², Alumínio Metro Linear, Ferragens e Películas) *(Concluída)*
  * `US-47`: Central 360° do Cliente com Gestão Unificada de Orçamentos, O.S., Ficha Técnica A4 e Etiquetas *(Concluída)*
* **EP-08: Gestão de Estoque Make-to-Order & Kardex (Sprint 09 — `v0.9.0`)**
  * `US-21`: Reservar e Baixar Matéria-Prima no Estoque Automaticamente (Make-to-Order) *(Concluída)*
  * `US-22`: Consultar Posição de Estoque e Kardex de Movimentações *(Concluída)*

#### 🟡 Bloco 3: Segurança Web, Conta do Operador & Configurações Institucionais (Sprint 10 — **Fechamento da `v1.0.0`**)
* **EP-09: Segurança Stateless JWT, Senha & Identidade Institucional (Sprint 10 Ativa — `v1.0.0`)**
  * `US-48` ([#610](https://github.com/ADS-IFPB-SR/alumigest/issues/610)): Autenticar Operador Único com JWT, Proteger Rotas Privadas e Encerrar Sessão *(🔄 Em Andamento — sub-issues concluídas)*
  * `US-49` ([#611](https://github.com/ADS-IFPB-SR/alumigest/issues/611)): Alterar Senha de Acesso da Conta Autenticada *(🔄 Em Andamento)*
  * `US-50` ([#612](https://github.com/ADS-IFPB-SR/alumigest/issues/612)): Configurar Dados Institucionais da Empresa, Atualizar Cabeçalhos PDF e Higienizar UI da Release 1.0 *(🔄 Em Andamento — **item de corte da `v1.0.0`**)*
  * *Homologação da Release `v1.0.0`:* Incorporada ao *Definition of Done (DoD)* da Sprint 10 (Smoke Test Docker até `V28`, suíte E2E autenticada e tríade `TEA`/`RTM`/`RET`).

---

### 🔵 Backlog Pós-Release 1.0 (Evoluções Futuras — Financeiro, PIX, O.S. em Campo & PWA Offline)

* **Complementos Fabris (Backlog)**
  * `US-19`: Consolidar Lista Linear e Plana de Corte do Pedido *(Backlog)*
  * `US-20`: Gerar Ficha Técnica de Montagem por Item do Pedido *(Base atendida via `ProductionSheetService` na `US-47.3`; refinamentos no Backlog)*
* **EP-10: Pagamentos Instantâneos via PIX**
  * `US-24`: Gerar Cobrança PIX com QR Code Dinâmico e Copia e Cola *(Backlog)*
  * `US-25`: Confirmar Pagamento PIX via Webhook com Liberação Automática *(Backlog)*
  * `US-26`: Modal PIX Interativo no Frontend e Histórico de Transações *(Backlog)*
* **EP-11: Gestão Financeira & Fluxo de Caixa Enxuto**
  * `US-30`: Acompanhar Fluxo de Caixa Mensal e Despesas Operacionais *(Backlog — substitui `US-27`, `US-28`, `US-29`, `US-34`, `US-35` e `US-36`, oficialmente descartadas)*
* **EP-12: Ordem de Serviço em Campo & PWA Offline**
  * `US-33`: Emitir Ordem de Serviço (OS) em PDF Padronizado *(Backlog)*
  * `US-37`: Instalar PWA Desktop/Mobile e Elaborar Rascunhos de Orçamentos Offline via IndexedDB *(Backlog)*
  * `US-40`: Executar Carga Inicial de Dados e Importador de Clientes via CSV *(Backlog)*
  * *Histórias oficialmente descartadas em refinamento (ver `docs/planejamento/backlog/descartadas/`):* `US-27`, `US-28`, `US-29`, `US-31`, `US-32`, `US-34`, `US-35`, `US-36`, `US-38`, `US-39`, `US-42`.

---

### 🟣 Sustentação & Governança Corporativa (Pós-Release 1.0)

* **EP-13: Estabilização, Recuperação de Desastres & Auditoria**
  * `US-43`: Executar Rotinas de Backup Automático e Disaster Recovery *(Backlog)*
  * `US-44`: Registrar Trilha de Auditoria Imutável para Ações Críticas *(Backlog)*
  * `US-45`: Monitorar Saúde do Sistema com Actuator e Publicar Documentação *(Backlog)*
