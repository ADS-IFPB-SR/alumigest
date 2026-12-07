# EV-HC-010 — Validação Exploratória Manual ao Vivo (`Venda Avulsa 0,25 m²` e `Etiquetas Térmicas 100×60mm`)

[← Voltar ao Índice do Dossiê](./README.md) · [Plano Geral de Testes (PLT)](../../PLT-Plano_Geral_de_Testes.md)

> [!TIP]
> **Veredito Final:** 🟢 **APROVADO — 2/2 cenários exploratórios de aceitação validados ao vivo no navegador Chromium contra API local (`:8081`) + PostgreSQL 16**

---

## 1. Metadados e Rastreabilidade

| Campo | Valor |
|---|---|
| **ID da Evidência** | `EV-HC-010` |
| **Casos de Teste Cobertos** | `CT-HC-044`, `CT-HC-045` (**2 CTs**) |
| **Registro de Execução** | `EXC-HC-005` (`04/11/2026` a `06/12/2026`) |
| **Requisitos Relacionados** | `FS004` (`RF011`), `FS006` (`RF018`) e `RNF004` (Aceitação em tela real e conferência de PDF 100×60mm) |
| **Defeito Associado** | Nenhum (`—`) |
| **Técnicas de Teste** | Exploratório e Descoberta de erro (Quadro 9.1 — nível Sistema / Aceitação) |
| **Responsável** | Herbert Carvalho dos Santos |
| **Branch / Baseline** | `origin/develop` @ `84e8cf1b` |

---

## 2. Ambiente e Condições da Inspeção Manual

| Dimensão | Configuração Validada |
|---|---|
| **Frontend** | React 19 + Vite em `http://localhost:5173` (Chromium) |
| **Backend** | Spring Boot 3.4.2 em `http://localhost:8081/api/v1` |
| **Banco de Dados** | PostgreSQL 16 com migrations Flyway ativas |
| **Foco da Sessão Exploratória** | Regras físicas/financeiras de Venda Avulsa de Vidros (`0,25 m²` / chapa jumbo) e emissão filtrada de Etiquetas Térmicas 100×60mm |

---

## 3. Cobertura de Aceitação Exploratória

| Fluxo Validado | Critério de Aceitação Verificado | Resultado |
|---|---|:---:|
| **Venda Avulsa (`/vendas/avulsa/nova`)** | Piso mínimo compulsório de `0,25 m²` e bloqueio de medidas excedentes à chapa jumbo (`3210×6000 mm`) | 🟢 PASS |
| **Etiquetas Térmicas (`/clientes` e `/ordens-servico`)** | Filtro por item específico preservando numeração global (`N/Total`) e feedback amigável de erro `Blob` | 🟢 PASS |

---

## 4. Matriz Detalhada de Cenários Exploratórios

| CT | Fluxo Inspecionado | Passos Executados ao Vivo | Resultado Observado | Status |
|:---:|---|---|---|:---:|
| **`CT-HC-044`** | Venda Avulsa de Vidros (`FS006`) | 1. Informar peça `300×400 mm` (`0,12 m²`) e conferir aviso de piso mínimo.<br>2. Informar `3500×2000 mm` e `1000×6500 mm` acima da chapa `3210×6000 mm`. | Alerta visual de piso `0,25 m²` exibido com subtotal correto; dimensões excedentes rejeitadas com feedback amigável. | 🟢 PASS |
| **`CT-HC-045`** | Etiquetas Térmicas Filtradas (`FS004`) | 1. Abrir `ThermalLabelModal` em O.S. multi-itens e filtrar apenas um item.<br>2. Baixar PDF 100×60mm e validar numeração e tratamento de falha. | PDF exibiu numeração sequencial global (`N/Total`) íntegra e mensagens de erro legíveis em falhas HTTP `422`. | 🟢 PASS |

---

## 5. Artefatos e Links Diretos

- 📑 **Evidências automatizadas complementares:** [`EV-HC-003.md`](./EV-HC-003.md) · [`EV-HC-005.md`](./EV-HC-005.md) · [`EV-HC-007.md`](./EV-HC-007.md)
- 🖼️ **Anexos visuais (opcional):** salvar capturas `.png` das telas inspecionadas em `./anexos/`
- 📐 **Plano Geral de Testes do Projeto (PLT):** [`PLT-Plano_Geral_de_Testes.md`](../../PLT-Plano_Geral_de_Testes.md)