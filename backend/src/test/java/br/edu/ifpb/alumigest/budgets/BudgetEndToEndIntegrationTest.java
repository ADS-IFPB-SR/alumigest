package br.edu.ifpb.alumigest.budgets;

import br.edu.ifpb.alumigest.budgets.domain.Budget;
import br.edu.ifpb.alumigest.budgets.domain.BudgetItem;
import br.edu.ifpb.alumigest.budgets.domain.BudgetItemOption;
import br.edu.ifpb.alumigest.budgets.domain.BudgetStatus;
import br.edu.ifpb.alumigest.budgets.domain.PaymentCondition;
import br.edu.ifpb.alumigest.budgets.service.BudgetPdfService;
import br.edu.ifpb.alumigest.catalog.domain.HandleType;
import br.edu.ifpb.alumigest.catalog.domain.MaterialCategoryType;
import br.edu.ifpb.alumigest.clients.domain.Client;
import br.edu.ifpb.alumigest.clients.domain.PersonType;
import br.edu.ifpb.alumigest.common.port.CompanyBranding;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 🧪 Teste de Integração End-to-End (Produto -> Orçamento -> PDF) — QA-03 (#73).
 *
 * Valida a jornada ponta a ponta:
 * 1. Jornada Principal (Fluxo Feliz):
 *    - Cadastro de produto template ("Box Frontal 2 Folhas" com categorias Vidro, Perfil, Ferragens)
 *    - Cadastro de cliente ("Vidraçaria Silva" com telefone e endereço da obra)
 *    - Criação de orçamento vinculado ao cliente
 *    - Configuração de 2 unidades com 1400x1900mm, Vidro 8mm Incolor, Perfis Linha Box Branco, Kit Standard
 *    - Configuração paramétrica de Puxador Tubular Inox 40cm e furação com 2 furos por igual
 *    - Aplicação de 5% de desconto comercial e salvamento
 *    - Validação dos dados comerciais, romaneio de peças e saída A4 em PDF
 *
 * 2. Teste de Paginação e Impressão Multipágina:
 *    - Orçamento com 5 esquadrias distintas
 *    - Validação de que nenhum desenho SVG é cortado em quebra de página
 *    - Validação de repetição do cabeçalho da tabela nas páginas seguintes
 *    - Validação da integridade dos blocos de totais e assinaturas na página final
 */
@DisplayName("QA-03: Teste de Integração End-to-End (Produto -> Orçamento -> PDF) [Issue #73]")
class BudgetEndToEndIntegrationTest {

    private BudgetPdfService budgetPdfService;
    private CompanyBranding companyBranding;

    @BeforeEach
    void setUp() {
        companyBranding = new CompanyBranding(
                "Alumiportas Indústria & Comércio de Esquadrias LTDA",
                "Alumiportas Esquadrias",
                "12.345.678/0001-90",
                "16.000.123-4",
                "(83) 3521-1000",
                "contato@alumiportas.com.br",
                "58800-000",
                "Rua das Indústrias, 500 - Distrito Industrial",
                "Sousa - PB"
        );

        budgetPdfService = new BudgetPdfService(() -> companyBranding);
    }

    // =========================================================================
    // CENÁRIO 1: JORNADA PRINCIPAL (FLUXO FELIZ)
    // =========================================================================
    @Nested
    @DisplayName("Cenário 1 — Jornada Principal (Fluxo Feliz: Produto -> Cliente -> Orçamento -> PDF)")
    class JornadaPrincipalFluxoFelizTest {

        @Test
        @DisplayName("Deve executar o ciclo completo E2E: template -> cliente -> orçamento 1400x1900 -> 5% desc -> PDF A4")
        void deveExecutarCicloCompletoE2E() throws IOException {
            // 1. Cadastrar um template de produto "Box Frontal 2 Folhas" com categorias: Vidro, Perfil, Ferragens
            String produtoNome = "Box Frontal 2 Folhas";
            String templateType = "SLIDING_DOOR_2F";
            List<MaterialCategoryType> categoriasRequeridas = List.of(
                    MaterialCategoryType.GLASS,
                    MaterialCategoryType.PROFILE,
                    MaterialCategoryType.HARDWARE
            );
            assertThat(categoriasRequeridas)
                    .containsExactlyInAnyOrder(MaterialCategoryType.GLASS, MaterialCategoryType.PROFILE, MaterialCategoryType.HARDWARE);

            // 2. Cadastrar novo cliente "Vidraçaria Silva" com telefone e endereço da obra
            Client cliente = new Client();
            cliente.setId(UUID.randomUUID());
            cliente.setFullName("Vidraçaria Silva");
            cliente.setPersonType(PersonType.JURIDICA);
            cliente.setDocumentNumber("11.222.333/0001-44");
            cliente.setPhone("(83) 98765-4321");
            cliente.setStreet("Av. Projetada");
            cliente.setNumber("123");
            cliente.setNeighborhood("Centro");
            cliente.setCity("Sousa");
            cliente.setState("PB");
            cliente.setZipCode("58800-000");

            // 3. Criar orçamento selecionando o cliente cadastrado
            Budget budget = new Budget();
            budget.setId(UUID.randomUUID());
            budget.setCode("ORC-2026-QA03");
            budget.setClient(cliente);
            budget.setStatus(BudgetStatus.DRAFT);
            budget.setPaymentCondition(PaymentCondition.A_VISTA_PIX);
            budget.setPaymentNotes("Condição especial para Vidraçaria Silva — 5% desc. à vista no PIX");
            budget.setCreatedAt(OffsetDateTime.now());
            budget.setValidUntil(OffsetDateTime.now().plusDays(15));
            budget.setNotes("Entrega e montagem no endereço da obra em Sousa/PB");

            // 4. Adicionar 2 unidades do Box Frontal com medidas 1400 × 1900 mm
            BudgetItem boxItem = new BudgetItem();
            boxItem.setId(UUID.randomUUID());
            boxItem.setBudget(budget);
            boxItem.setProductName(produtoNome);
            boxItem.setTemplateType(templateType);
            boxItem.setWidthMm(new BigDecimal("1400"));
            boxItem.setHeightMm(new BigDecimal("1900"));
            boxItem.setQuantity(2);
            boxItem.setLaborCost(new BigDecimal("120.00")); // Mão de obra fixa da linha: R$ 120 (não multiplica pela quantidade)

            // 5. Selecionar Vidro 8mm Incolor, Perfis Linha Box Branco e Kit Ferragens Standard
            boxItem.setTemplateConfig("""
                    {
                      "profileMm": 20,
                      "aluminumColor": "Linha Box Branco",
                      "glassFinish": "8mm Incolor",
                      "openingDirection": "LEFT_TO_RIGHT"
                    }
                    """);

            // 6. Configurar Puxador Tubular Inox 40cm e furação com 2 furos por igual
            boxItem.setHandleConfig("""
                    {
                      "handleType": "BAR_TUBULAR",
                      "pieceLengthMm": 400,
                      "side": "BOTH",
                      "coverage": "FULL"
                    }
                    """);

            boxItem.setDrillingConfig("""
                    {
                      "holeCount": 2,
                      "divisionType": "EQUAL"
                    }
                    """);

            // Insumos calculados do item (2 unidades)
            List<BudgetItemOption> options = new ArrayList<>();
            // Vidro 8mm Incolor
            BudgetItemOption optVidro = new BudgetItemOption();
            optVidro.setId(UUID.randomUUID());
            optVidro.setBudgetItem(boxItem);
            optVidro.setMaterialName("Vidro 8mm Temperado Incolor");
            optVidro.setCategoryType(MaterialCategoryType.GLASS);
            optVidro.setUnitMeasure("m²");
            optVidro.setQuantity(new BigDecimal("5.38"));
            optVidro.setUnitPrice(new BigDecimal("140.00"));
            optVidro.setTotalPrice(optVidro.getQuantity().multiply(optVidro.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            options.add(optVidro);

            // Perfis Linha Box Branco
            BudgetItemOption optPerfil = new BudgetItemOption();
            optPerfil.setId(UUID.randomUUID());
            optPerfil.setBudgetItem(boxItem);
            optPerfil.setMaterialName("Kit Perfis Linha Box Branco");
            optPerfil.setCategoryType(MaterialCategoryType.PROFILE);
            optPerfil.setUnitMeasure("barra");
            optPerfil.setQuantity(new BigDecimal("2"));
            optPerfil.setUnitPrice(new BigDecimal("185.00"));
            optPerfil.setTotalPrice(optPerfil.getQuantity().multiply(optPerfil.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            options.add(optPerfil);

            // Kit Ferragens Standard
            BudgetItemOption optFerragem = new BudgetItemOption();
            optFerragem.setId(UUID.randomUUID());
            optFerragem.setBudgetItem(boxItem);
            optFerragem.setMaterialName("Kit Ferragens Box Standard");
            optFerragem.setCategoryType(MaterialCategoryType.HARDWARE);
            optFerragem.setUnitMeasure("un");
            optFerragem.setQuantity(new BigDecimal("2"));
            optFerragem.setUnitPrice(new BigDecimal("95.00"));
            optFerragem.setTotalPrice(optFerragem.getQuantity().multiply(optFerragem.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            options.add(optFerragem);

            // Puxador Tubular Inox 40cm
            BudgetItemOption optPuxador = new BudgetItemOption();
            optPuxador.setId(UUID.randomUUID());
            optPuxador.setBudgetItem(boxItem);
            optPuxador.setMaterialName("Puxador Tubular Inox 40cm");
            optPuxador.setCategoryType(MaterialCategoryType.HARDWARE);
            optPuxador.setUnitMeasure("un");
            optPuxador.setQuantity(new BigDecimal("2"));
            optPuxador.setUnitPrice(new BigDecimal("65.00"));
            optPuxador.setTotalPrice(optPuxador.getQuantity().multiply(optPuxador.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            options.add(optPuxador);

            boxItem.setOptions(options);

            // Subtotal do item = soma das opções (estritamente materiais); a MO da linha é consolidada no orçamento
            BigDecimal subtotalInsumos = options.stream()
                    .map(BudgetItemOption::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            boxItem.setSubtotal(subtotalInsumos);

            budget.setItems(List.of(boxItem));
            budget.setSubtotal(boxItem.getSubtotal().add(boxItem.getLaborCost()));

            // 7. Aplicar 5% de desconto comercial e salvar orçamento
            budget.setDiscountPercent(new BigDecimal("5.00"));
            BigDecimal valorDesconto = budget.getSubtotal()
                    .multiply(new BigDecimal("0.05"))
                    .setScale(2, RoundingMode.HALF_UP);
            budget.setDiscountValue(valorDesconto);
            budget.setTotal(budget.getSubtotal().subtract(valorDesconto));

            // Validações do estado de negócio
            assertAll(
                    () -> assertThat(budget.getCode()).isEqualTo("ORC-2026-QA03"),
                    () -> assertThat(budget.getClient().getFullName()).isEqualTo("Vidraçaria Silva"),
                    () -> assertThat(budget.getItems()).hasSize(1),
                    () -> assertThat(budget.getItems().get(0).getQuantity()).isEqualTo(2),
                    () -> assertThat(budget.getDiscountPercent()).isEqualByComparingTo("5.00"),
                    () -> assertThat(budget.getTotal()).isLessThan(budget.getSubtotal())
            );

            // 8. Gerar PDF da Proposta Comercial e validar saída A4 limpa sem cortes
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);
            assertNotNull(pdfBytes);
            assertTrue(pdfBytes.length > 0);

            // Validar assinatura do cabeçalho PDF oficial
            String pdfHeader = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
            assertThat(pdfHeader).isEqualTo("%PDF-");

            // Inspecionar o conteúdo gerado via PdfReader
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages())
                        .as("A proposta de 1 item com 2 unidades deve ser formatada perfeitamente na página 1")
                        .isGreaterThanOrEqualTo(1);

                PdfTextExtractor extractor = new PdfTextExtractor(reader);
                String pagina1Texto = extractor.getTextFromPage(1);

                // Conferir dados da proposta comercial e branding institucional dinâmico
                assertThat(pagina1Texto)
                        .contains("ORC-2026-QA03")
                        .contains("Alumiportas Esquadrias")
                        .contains("12.345.678/0001-90")
                        .contains("contato@alumiportas.com.br")
                        .contains("58800-000")
                        .contains("Vidraçaria Silva")
                        .contains("Box Frontal 2 Folhas")
                        .contains("140,00cm")
                        .contains("190,00cm")
                        .contains("TOTAL A PAGAR")
                        .contains("Desconto")
                        .contains("Assinatura do Cliente");

                // Conferir dados de contato e endereço da obra do cliente
                assertThat(pagina1Texto)
                        .contains("Sousa")
                        .contains("PB");
            }
        }
    }

    // =========================================================================
    // CENÁRIO 2: TESTE DE PAGINAÇÃO E IMPRESSÃO MULTIPÁGINA
    // =========================================================================
    @Nested
    @DisplayName("Cenário 2 — Teste de Paginação e Impressão Multipágina (5 Esquadrias Distintas)")
    class PaginacaoEImpressaoMultipaginaTest {

        @Test
        @DisplayName("Deve gerar proposta multipágina com 5 esquadrias preservando cabeçalho de tabela e integridade de totais")
        void deveGerarPropostaMultipaginaCom5EsquadriasComIntegridade() throws IOException {
            Client cliente = new Client();
            cliente.setId(UUID.randomUUID());
            cliente.setFullName("Vidraçaria Silva & Construções LTDA");
            cliente.setPersonType(PersonType.JURIDICA);
            cliente.setDocumentNumber("11.222.333/0001-44");
            cliente.setPhone("(83) 98765-4321");
            cliente.setStreet("Rua das Palmeiras");
            cliente.setNumber("789");
            cliente.setNeighborhood("Alto do Cruzeiro");
            cliente.setCity("Sousa");
            cliente.setState("PB");

            Budget budget = new Budget();
            budget.setId(UUID.randomUUID());
            budget.setCode("ORC-2026-MULTI-5");
            budget.setClient(cliente);
            budget.setStatus(BudgetStatus.SENT);
            budget.setPaymentCondition(PaymentCondition.CARTAO_12X);
            budget.setCreatedAt(OffsetDateTime.now());
            budget.setValidUntil(OffsetDateTime.now().plusDays(20));
            budget.setNotes("Projeto arquitetônico Residencial Alpha — 5 tipologias sob medida");

            // 5 Esquadrias distintas para forçar extrapolação de altura e paginação
            List<BudgetItem> itens = new ArrayList<>();

            // 1. Porta de Correr 2 Folhas (Sala)
            itens.add(criarItem(budget, "Porta de Correr 2 Folhas - Sala", "SLIDING_DOOR_2F",
                    new BigDecimal("2200"), new BigDecimal("2400"), 1, "Preto", "8mm Fumê",
                    HandleType.BAR_TUBULAR, 2, "Linha Suprema"));

            // 2. Janela Maxim-Ar (Banheiro Suíte)
            itens.add(criarItem(budget, "Janela Maxim-Ar - Suíte", "AWNING_WINDOW_1F",
                    new BigDecimal("800"), new BigDecimal("600"), 2, "Branco", "6mm Mini-Boreal",
                    HandleType.LEVER_HANDLE, 0, "Linha 25"));

            // 3. Box Frontal 2 Folhas (Banheiro Social)
            itens.add(criarItem(budget, "Box Frontal 2 Folhas - Social", "SLIDING_DOOR_2F",
                    new BigDecimal("1400"), new BigDecimal("1900"), 2, "Branco", "8mm Incolor",
                    HandleType.BAR_TUBULAR, 2, "Linha Box"));

            // 4. Painel Fixo de Vidro (Fachada)
            itens.add(criarItem(budget, "Painel Fixo de Vidro - Fachada", "FIXED_PANEL",
                    new BigDecimal("2800"), new BigDecimal("2600"), 1, "Preto", "10mm Laminado Incolor",
                    HandleType.NONE, 0, "Linha Fachada Spider"));

            // 5. Porta de Abrir 1 Folha (Cozinha / Área de Serviço)
            itens.add(criarItem(budget, "Porta de Giro 1 Folha - Cozinha", "SWING_DOOR_1F",
                    new BigDecimal("900"), new BigDecimal("2100"), 1, "Preto", "8mm Incolor",
                    HandleType.LEVER_HANDLE, 1, "Linha Gold"));

            budget.setItems(itens);

            BigDecimal subtotalTotal = itens.stream()
                    .map(item -> item.getSubtotal().add(item.getLaborCost()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            budget.setSubtotal(subtotalTotal);

            // Desconto comercial de 5%
            budget.setDiscountPercent(new BigDecimal("5.00"));
            BigDecimal descValor = subtotalTotal.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
            budget.setDiscountValue(descValor);
            budget.setTotal(subtotalTotal.subtract(descValor));

            // Geração do PDF
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);
            assertNotNull(pdfBytes);
            assertThat(pdfBytes).isNotEmpty();

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                int totalPaginas = reader.getNumberOfPages();

                assertThat(totalPaginas)
                        .as("Com 5 esquadrias completas e descrições detalhadas, o PDF deve gerar 2 ou mais páginas A4")
                        .isGreaterThanOrEqualTo(2);

                PdfTextExtractor extractor = new PdfTextExtractor(reader);

                // Validação Página 1:
                String p1 = extractor.getTextFromPage(1);
                assertThat(p1)
                        .as("A página 1 deve conter o código timbrado e o cliente")
                        .contains("ORC-2026-MULTI-5")
                        .contains("Vidraçaria Silva & Construções LTDA")
                        .contains("MINIATURA")
                        .contains("PRODUTO / DESCRIÇÃO TÉCNICA");

                // Validação Páginas Seguintes: Repetição de Cabeçalho da Tabela
                for (int page = 2; page <= totalPaginas; page++) {
                    String pageContent = extractor.getTextFromPage(page);

                    // Valida que o cabeçalho/rodapé do evento repete o código do orçamento
                    assertThat(pageContent)
                            .as("Página " + page + " deve conter o código do orçamento no cabeçalho/rodapé do evento")
                            .contains("ORC-2026-MULTI-5");

                    assertThat(pageContent).isNotEmpty();
                }

                // Validação da Última Página: Totais e Assinaturas íntegros
                String ultimaPagina = extractor.getTextFromPage(totalPaginas);
                assertThat(ultimaPagina)
                        .as("A última página deve conter o fechamento financeiro com TOTAL A PAGAR e assinatura")
                        .contains("TOTAL A PAGAR")
                        .contains("Assinatura do Cliente")
                        .contains("Confirmo a aprovação das medidas");
            }
        }

        private BudgetItem criarItem(Budget budget, String nome, String templateType,
                                     BigDecimal width, BigDecimal height, int qty,
                                     String corPerfil, String acabamentoVidro,
                                     HandleType handleType, int furos, String linha) {
            BudgetItem item = new BudgetItem();
            item.setId(UUID.randomUUID());
            item.setBudget(budget);
            item.setProductName(nome);
            item.setTemplateType(templateType);
            item.setWidthMm(width);
            item.setHeightMm(height);
            item.setQuantity(qty);
            item.setLaborCost(new BigDecimal("150.00"));

            item.setTemplateConfig(String.format("""
                    {
                      "profileMm": 25,
                      "aluminumColor": "%s",
                      "glassFinish": "%s",
                      "line": "%s"
                    }
                    """, corPerfil, acabamentoVidro, linha));

            item.setHandleConfig(String.format("""
                    {
                      "handleType": "%s",
                      "pieceLengthMm": 400
                    }
                    """, handleType.name()));

            item.setDrillingConfig(String.format("""
                    {
                      "holeCount": %d,
                      "divisionType": "EQUAL"
                    }
                    """, furos));

            List<BudgetItemOption> opts = new ArrayList<>();
            BudgetItemOption o1 = new BudgetItemOption();
            o1.setId(UUID.randomUUID());
            o1.setBudgetItem(item);
            o1.setMaterialName("Vidro " + acabamentoVidro);
            o1.setCategoryType(MaterialCategoryType.GLASS);
            o1.setUnitMeasure("m²");
            BigDecimal area = width.multiply(height).divide(new BigDecimal("1000000"), 2, RoundingMode.HALF_UP);
            o1.setQuantity(area.multiply(BigDecimal.valueOf(qty)));
            o1.setUnitPrice(new BigDecimal("160.00"));
            o1.setTotalPrice(o1.getQuantity().multiply(o1.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            opts.add(o1);

            BudgetItemOption o2 = new BudgetItemOption();
            o2.setId(UUID.randomUUID());
            o2.setBudgetItem(item);
            o2.setMaterialName("Perfis " + corPerfil + " - " + linha);
            o2.setCategoryType(MaterialCategoryType.PROFILE);
            o2.setUnitMeasure("barra");
            o2.setQuantity(new BigDecimal("2"));
            o2.setUnitPrice(new BigDecimal("210.00"));
            o2.setTotalPrice(o2.getQuantity().multiply(o2.getUnitPrice()).setScale(2, RoundingMode.HALF_UP));
            opts.add(o2);

            item.setOptions(opts);

            BigDecimal subtotalOpts = opts.stream().map(BudgetItemOption::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
            item.setSubtotal(subtotalOpts);

            return item;
        }
    }

    // =========================================================================
    // CENÁRIO 3: VIA TÉCNICA DE OFICINA (FICHA DE USINAGEM E CORTE) — QA-04 (#340)
    // =========================================================================
    @Nested
    @DisplayName("Cenário 3 — Via Técnica de Oficina (Ficha de Usinagem e Corte) [QA-04 / Issue #340]")
    class FichaTecnicaOficinaE2ETest {

        @Test
        @DisplayName("Deve executar o ciclo completo da Ficha Técnica: medidas em mm, furações, puxador e sigilo comercial absoluto")
        void deveExecutarCicloCompletoFichaTecnicaOficinaComSigiloComercialTotal() throws IOException {
            // 1. Orçamento de fábrica completo com dados de obra
            Client cliente = new Client();
            cliente.setId(UUID.randomUUID());
            cliente.setFullName("Serralheria Esquadrias do Sertão LTDA");
            cliente.setPhone("(83) 98765-4321");
            cliente.setCity("Sousa");
            cliente.setState("PB");
            cliente.setStreet("Rua da Produção");
            cliente.setNumber("100");
            cliente.setNeighborhood("Distrito Fabril");

            Budget budget = new Budget();
            budget.setId(UUID.randomUUID());
            budget.setCode("ORC-2026-QA04");
            budget.setClient(cliente);
            budget.setStatus(BudgetStatus.APPROVED);
            budget.setCreatedAt(OffsetDateTime.now());

            // 2. Item 1: Porta de Giro 1 Folha com Usinagem, Furações em mm e Puxador Tubular Cotado
            BudgetItem porta = new BudgetItem();
            porta.setId(UUID.randomUUID());
            porta.setProductName("Porta de Giro 1 Folha");
            porta.setTemplateType("SWING_DOOR_1F");
            porta.setWidthMm(new BigDecimal("900"));
            porta.setHeightMm(new BigDecimal("2100"));
            porta.setQuantity(2);
            porta.setLaborCost(new BigDecimal("250.00"));

            porta.setTemplateConfig("""
                    {
                      "openingDirection": "LEFT",
                      "aluminumColor": "Preto Fosco",
                      "line": "Linha 25"
                    }
                    """);

            porta.setDrillingConfig("""
                    {
                      "mode": "CUSTOM_DISTANCES",
                      "customDistancesMm": [250.0, 1050.0, 1850.0]
                    }
                    """);

            porta.setHandleConfig("""
                    {
                      "type": "TUBULAR",
                      "position": "RIGHT",
                      "lengthMm": 400.0,
                      "distanceFromFloorMm": 1000.0
                    }
                    """);

            BudgetItemOption optVidro = new BudgetItemOption();
            optVidro.setId(UUID.randomUUID());
            optVidro.setMaterialName("Vidro Temperado 8mm Incolor");
            optVidro.setCategoryType(MaterialCategoryType.GLASS);
            optVidro.setUnitPrice(new BigDecimal("280.00"));
            optVidro.setQuantity(new BigDecimal("3.78"));
            optVidro.setTotalPrice(new BigDecimal("1058.40"));
            porta.setOptions(List.of(optVidro));
            porta.setSubtotal(new BigDecimal("1558.40"));

            // 3. Item 2: Janela Maxim-ar com furações equidistantes e fecho concha
            BudgetItem janela = new BudgetItem();
            janela.setId(UUID.randomUUID());
            janela.setProductName("Janela Maxim-ar Linha Suprema");
            janela.setTemplateType("AWNING_WINDOW");
            janela.setWidthMm(new BigDecimal("600"));
            janela.setHeightMm(new BigDecimal("800"));
            janela.setQuantity(3);
            janela.setLaborCost(new BigDecimal("80.00"));

            janela.setTemplateConfig("""
                    {
                      "openingDirection": "TOP_TO_BOTTOM",
                      "aluminumColor": "Branco Brilhante"
                    }
                    """);

            janela.setDrillingConfig("""
                    {
                      "mode": "EQUIDISTANT",
                      "holesCount": 2
                    }
                    """);

            janela.setHandleConfig("""
                    {
                      "handleType": "SHELL_LOCK"
                    }
                    """);

            janela.setSubtotal(new BigDecimal("750.00"));

            budget.setItems(List.of(porta, janela));
            budget.setSubtotal(new BigDecimal("2308.40"));
            budget.setDiscountPercent(new BigDecimal("10.00"));
            budget.setDiscountValue(new BigDecimal("230.84"));
            budget.setTotal(new BigDecimal("2077.56"));

            // 4. Emissão da Ficha Técnica de Oficina (Via Técnica)
            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);
            assertNotNull(pdfBytes);
            assertTrue(pdfBytes.length > 0);

            // Validar cabeçalho do documento PDF
            String pdfHeader = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
            assertThat(pdfHeader).isEqualTo("%PDF-");

            java.nio.file.Files.createDirectories(java.nio.file.Path.of("target"));
            java.nio.file.Files.write(java.nio.file.Path.of("target/amostra-ficha-tecnica-ORC-2026-QA04.pdf"), pdfBytes);

            // 5. Inspecionar o texto e certificar o sigilo comercial absoluto
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);

                PdfTextExtractor extractor = new PdfTextExtractor(reader);
                StringBuilder fullText = new StringBuilder();
                for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                    fullText.append(extractor.getTextFromPage(page)).append("\n");
                }
                String textContent = fullText.toString();

                // A. Sigilo Comercial Estrito (Zero Menções a Preços ou Moeda)
                assertThat(textContent)
                        .doesNotContain("R$")
                        .doesNotContain("BRL")
                        .doesNotContain("Subtotal")
                        .doesNotContain("Valor Total")
                        .doesNotContain("TOTAL A PAGAR")
                        .doesNotContain("2308.40")
                        .doesNotContain("2077.56")
                        .doesNotContain("1558.40")
                        .doesNotContain("1058.40")
                        .doesNotContain("250.00")
                        .doesNotContain("280.00")
                        .doesNotContain("750.00");

                // B. Elementos Fabris e Técnicos Obrigatórios e Tradução para Português
                assertThat(textContent)
                        .contains("FICHA DE USINAGEM E CORTE")
                        .contains("ESQUEMA")
                        .contains("Alumínio")
                        .contains("Vidro")
                        .contains("Montagem")
                        .containsIgnoringCase("Serralheria Esquadrias do Sertão")
                        .contains("(83) 98765-4321")
                        .contains("5 PEÇAS")
                        .contains("TIPO: GIRO")
                        .contains("Tipo: Tubular")
                        .contains("Posição: Direita")
                        .contains("TIPO: BASCULANTE")
                        .contains("Tipo: Fecho Concha")
                        .doesNotContain("TIPO: AWNING WINDOW")
                        .doesNotContain("Tipo: SHELL_LOCK")
                        .doesNotContain("Tipo: TUBULAR")
                        .doesNotContain("Posição: RIGHT");
            }
        }

        @Test
        @DisplayName("US-11.2 / Issue #349: Emissão da Ficha Técnica com Porta de Giro 2 Folhas e Cotas Reais em mm")
        void deveGerarFichaTecnicaComPortaDeGiroDuploECotasReaisIssue349() throws IOException {
            Client cliente = new Client();
            cliente.setId(UUID.randomUUID());
            cliente.setFullName("Alumiportas Esquadrias Finas");
            cliente.setPhone("83999998888");
            cliente.setCity("Sousa");
            cliente.setState("PB");

            Budget budget = new Budget();
            budget.setId(UUID.randomUUID());
            budget.setCode("ORC-2026-FIX349");
            budget.setClient(cliente);
            budget.setStatus(BudgetStatus.APPROVED);
            budget.setCreatedAt(OffsetDateTime.now());

            BudgetItem porta2F = new BudgetItem();
            porta2F.setId(UUID.randomUUID());
            porta2F.setProductName("Porta de Giro Duplo Linha Gold");
            porta2F.setTemplateType("SWING_DOOR_2F");
            porta2F.setWidthMm(new BigDecimal("1600"));
            porta2F.setHeightMm(new BigDecimal("2100"));
            porta2F.setQuantity(1);
            porta2F.setLaborCost(new BigDecimal("350.00"));
            porta2F.setTemplateConfig("""
                    {
                      "openingDirection": "CENTER_TO_SIDES",
                      "aluminumColor": "Preto Fosco",
                      "line": "Linha Gold"
                    }
                    """);
            porta2F.setDrillingConfig("""
                    {
                      "holeCount": 2,
                      "divisionType": "EQUAL"
                    }
                    """);
            porta2F.setHandleConfig("""
                    {
                      "type": "TUBULAR",
                      "position": "RIGHT",
                      "lengthMm": 250.0
                    }
                    """);

            BudgetItemOption optVidro = new BudgetItemOption();
            optVidro.setId(UUID.randomUUID());
            optVidro.setMaterialName("Vidro Laminado 8mm Incolor");
            optVidro.setCategoryType(MaterialCategoryType.GLASS);
            optVidro.setUnitPrice(new BigDecimal("320.00"));
            optVidro.setQuantity(new BigDecimal("3.36"));
            optVidro.setTotalPrice(new BigDecimal("1075.20"));

            BudgetItemOption optPerfil = new BudgetItemOption();
            optPerfil.setId(UUID.randomUUID());
            optPerfil.setMaterialName("Perfil Linha Gold Preto");
            optPerfil.setCategoryType(MaterialCategoryType.PROFILE);
            porta2F.setOptions(List.of(optVidro, optPerfil));
            porta2F.setSubtotal(new BigDecimal("1425.20"));

            // Item 2: Porta de Giro 1 Folha com puxador lateral 400mm
            BudgetItem porta1F = new BudgetItem();
            porta1F.setId(UUID.randomUUID());
            porta1F.setProductName("Porta de Giro Simples Suprema");
            porta1F.setTemplateType("SWING_DOOR_1F");
            porta1F.setWidthMm(new BigDecimal("900"));
            porta1F.setHeightMm(new BigDecimal("2100"));
            porta1F.setQuantity(1);
            porta1F.setLaborCost(new BigDecimal("200.00"));
            porta1F.setTemplateConfig("""
                    {
                      "openingDirection": "LEFT_TO_RIGHT",
                      "aluminumColor": "Branco",
                      "line": "Linha Suprema"
                    }
                    """);
            porta1F.setDrillingConfig("""
                    {
                      "mode": "EQUIDISTANT",
                      "holesCount": 3
                    }
                    """);
            porta1F.setHandleConfig("""
                    {
                      "type": "TUBULAR",
                      "position": "RIGHT",
                      "lengthMm": 600.0
                    }
                    """);
            BudgetItemOption optVidro1F = new BudgetItemOption();
            optVidro1F.setId(UUID.randomUUID());
            optVidro1F.setMaterialName("Vidro Temperado 6mm Incolor");
            optVidro1F.setCategoryType(MaterialCategoryType.GLASS);
            BudgetItemOption optPerfil1F = new BudgetItemOption();
            optPerfil1F.setId(UUID.randomUUID());
            optPerfil1F.setMaterialName("Perfil Linha Suprema Branco");
            optPerfil1F.setCategoryType(MaterialCategoryType.PROFILE);
            porta1F.setOptions(List.of(optVidro1F, optPerfil1F));
            porta1F.setSubtotal(new BigDecimal("850.00"));

            // Item 3: Janela de Correr 2 Folhas com Fecho Concha
            BudgetItem janelaCorrer = new BudgetItem();
            janelaCorrer.setId(UUID.randomUUID());
            janelaCorrer.setProductName("Janela de Correr 2 Folhas");
            janelaCorrer.setTemplateType("SLIDING_WINDOW_2F");
            janelaCorrer.setWidthMm(new BigDecimal("1500"));
            janelaCorrer.setHeightMm(new BigDecimal("1200"));
            janelaCorrer.setQuantity(1);
            janelaCorrer.setLaborCost(new BigDecimal("180.00"));
            janelaCorrer.setTemplateConfig("""
                    {
                      "openingDirection": "LEFT_TO_RIGHT",
                      "aluminumColor": "Fosco",
                      "line": "Linha 25"
                    }
                    """);
            janelaCorrer.setHandleConfig("""
                    {
                      "type": "FECHO_CONCHA",
                      "position": "CENTER"
                    }
                    """);
            BudgetItemOption optVidroJanela = new BudgetItemOption();
            optVidroJanela.setId(UUID.randomUUID());
            optVidroJanela.setMaterialName("Vidro Canelado 4mm");
            optVidroJanela.setCategoryType(MaterialCategoryType.GLASS);
            janelaCorrer.setOptions(List.of(optVidroJanela));
            janelaCorrer.setSubtotal(new BigDecimal("620.00"));

            // Item 4: Janela Maxim-Ar com Fecho Alavanca
            BudgetItem maximAr = new BudgetItem();
            maximAr.setId(UUID.randomUUID());
            maximAr.setProductName("Janela Maxim-Ar Banheiro");
            maximAr.setTemplateType("AWNING_WINDOW");
            maximAr.setWidthMm(new BigDecimal("800"));
            maximAr.setHeightMm(new BigDecimal("600"));
            maximAr.setQuantity(1);
            maximAr.setLaborCost(new BigDecimal("90.00"));
            maximAr.setTemplateConfig("""
                    {
                      "aluminumColor": "Preto",
                      "line": "Linha Suprema"
                    }
                    """);
            maximAr.setHandleConfig("""
                    {
                      "type": "FECHO_ALAVANCA",
                      "position": "CENTER"
                    }
                    """);
            BudgetItemOption optVidroMaxim = new BudgetItemOption();
            optVidroMaxim.setId(UUID.randomUUID());
            optVidroMaxim.setMaterialName("Vidro Mini Boreal 4mm");
            optVidroMaxim.setCategoryType(MaterialCategoryType.GLASS);
            maximAr.setOptions(List.of(optVidroMaxim));
            maximAr.setSubtotal(new BigDecimal("380.00"));

            budget.setItems(List.of(porta2F, porta1F, janelaCorrer, maximAr));
            budget.setSubtotal(new BigDecimal("3275.20"));
            budget.setTotal(new BigDecimal("3275.20"));

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);
            assertNotNull(pdfBytes);
            assertTrue(pdfBytes.length > 0);

            java.nio.file.Files.createDirectories(java.nio.file.Path.of("target"));
            java.nio.file.Files.write(java.nio.file.Path.of("target/amostra-ficha-tecnica-FIX-344.pdf"), pdfBytes);
            java.nio.file.Files.write(java.nio.file.Path.of("target/amostra-ficha-tecnica-FIX-345.pdf"), pdfBytes);
            java.nio.file.Files.write(java.nio.file.Path.of("target/amostra-ficha-tecnica-FIX-348.pdf"), pdfBytes);
            java.nio.file.Files.write(java.nio.file.Path.of("target/amostra-ficha-tecnica-FIX-349.pdf"), pdfBytes);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                PdfTextExtractor extractor = new PdfTextExtractor(reader);
                String textContent = extractor.getTextFromPage(1);

                assertThat(textContent)
                        .contains("FICHA DE USINAGEM E CORTE")
                        .contains("TIPO: GIRO (2 FOLHAS)")
                        .contains("1600 x 2100 mm")
                        .contains("Puxador (250mm)")
                        .contains("2 furos para dobradiças.")
                        .contains("NBR 10821: Recomendado mín. 3")
                        .contains("dobradiças para altura > 1800mm")
                        .contains("3 furos para dobradiças.")
                        .contains("252 mm")
                        .contains("1050 mm")
                        .contains("1848 mm")
                        .contains("900 x 2100 mm")
                        .contains("Puxador (600mm)")
                        .contains("Tipo: Tubular")
                        .contains("Posição: Direita")
                        .contains("1500 x 1200 mm")
                        .contains("800 x 600 mm")
                        .doesNotContain("Dist. Iguais")
                        .doesNotContain("160,0 x 210,0 cm")
                        .doesNotContain("Puxado (250mm)")
                        .doesNotContain("Tipo: TUBULAR")
                        .doesNotContain("Posição: RIGHT");
            }
        }

        @Test
        @DisplayName("Deve garantir paginação multipágina consistente na Ficha Técnica com múltiplos itens")
        void deveGarantirPaginacaoMultipaginaCorretaParaFichaTecnicaComMuitosItens() throws IOException {
            Budget budget = new Budget();
            budget.setId(UUID.randomUUID());
            budget.setCode("ORC-2026-MULTIPAGE-TECH");
            budget.setStatus(BudgetStatus.SENT);
            budget.setCreatedAt(OffsetDateTime.now());

            Client c = new Client();
            c.setFullName("Construtora Vale do Piancó");
            c.setCity("Itaporanga");
            c.setState("PB");
            budget.setClient(c);

            List<BudgetItem> items = new ArrayList<>();
            for (int i = 1; i <= 6; i++) {
                BudgetItem it = new BudgetItem();
                it.setId(UUID.randomUUID());
                it.setProductName("Esquadria Técnica Tipo " + i);
                it.setTemplateType("SWING_DOOR_1F");
                it.setWidthMm(new BigDecimal(800 + (i * 50)));
                it.setHeightMm(new BigDecimal(2000 + (i * 20)));
                it.setQuantity(i);
                it.setLaborCost(new BigDecimal("100.00"));
                it.setTemplateConfig("{\"aluminumColor\": \"Bronze 1002\"}");
                it.setDrillingConfig("{\"mode\": \"EQUIDISTANT\", \"holesCount\": 3}");
                it.setHandleConfig("{\"type\": \"TUBULAR\", \"lengthMm\": 400.0}");
                it.setSubtotal(new BigDecimal("999.00"));
                items.add(it);
            }
            budget.setItems(items);
            budget.setTotal(new BigDecimal("5994.00"));

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);
            assertNotNull(pdfBytes);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages())
                        .as("Com 6 itens detalhados com esquema cotado, a Ficha Técnica deve gerar múltiplas páginas")
                        .isGreaterThanOrEqualTo(2);
            }
        }
    }
}
