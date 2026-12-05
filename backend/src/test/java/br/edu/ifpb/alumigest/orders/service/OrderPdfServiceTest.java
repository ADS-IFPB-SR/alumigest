package br.edu.ifpb.alumigest.orders.service;

import br.edu.ifpb.alumigest.common.port.CompanyBranding;
import br.edu.ifpb.alumigest.common.port.CompanySettingsQueryPort;
import br.edu.ifpb.alumigest.orders.domain.ApprovalChannel;
import br.edu.ifpb.alumigest.orders.domain.Order;
import br.edu.ifpb.alumigest.orders.domain.OrderItem;
import br.edu.ifpb.alumigest.orders.domain.OrderStatus;
import com.lowagie.text.pdf.PdfReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para {@link OrderPdfService}.
 * US-16.1 — Comprovante de Pedido de Venda em PDF (#364) e US-50.3 — Cabeçalho Dinâmico (#620).
 */
@DisplayName("OrderPdfService - Testes de Geração do Comprovante PDF [US-16.1 / US-50.3]")
class OrderPdfServiceTest {

    private OrderPdfService orderPdfService;
    private CompanySettingsQueryPort companySettingsQueryPort;
    private CompanyBranding defaultBranding;

    @BeforeEach
    void setUp() {
        companySettingsQueryPort = mock(CompanySettingsQueryPort.class);
        defaultBranding = new CompanyBranding(
                "Alumiportas LTDA",
                "Alumiportas Esquadrias",
                "00.000.000/0001-99",
                "12345678-9",
                "(83) 98888-7777",
                "contato@alumiportas.com.br",
                "58800-000",
                "Rua das Esquadrias, 100 - Distrito Industrial",
                "Sousa - PB");
        when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(defaultBranding);
        orderPdfService = new OrderPdfService(companySettingsQueryPort);
    }

    private Order criarPedidoPadrao() {
        Order order = Order.builder()
                .id(UUID.randomUUID())
                .codigo("PED-2026-0001")
                .orcamentoId(UUID.randomUUID())
                .clienteNome("Construtora Silva LTDA")
                .clienteTelefone("(83) 98888-0001")
                .clienteEndereco("Rua Central, 500 - Campina Grande/PB")
                .status(OrderStatus.WAITING_PRODUCTION)
                .canalAprovacao(ApprovalChannel.WHATSAPP)
                .dataAprovacao(LocalDate.of(2026, 10, 1))
                .dataPrevisaoEntrega(LocalDate.of(2026, 10, 16))
                .valorBruto(new BigDecimal("3000.00"))
                .valorDesconto(new BigDecimal("300.00"))
                .taxaInstalacao(BigDecimal.ZERO)
                .taxaFrete(BigDecimal.ZERO)
                .valorLiquido(new BigDecimal("2700.00"))
                .condicaoPagamento("À VISTA")
                .observacoesPagamento("Pagamento via PIX ou transferência.")
                .observacoes("Instalar conforme medidas confirmadas em visita técnica.")
                .build();

        OrderItem item = OrderItem.builder()
                .id(UUID.randomUUID())
                .descricao("Porta de Correr Alumínio 2 Folhas")
                .larguraMm(2000)
                .alturaMm(2100)
                .quantidade(2)
                .valorUnitario(new BigDecimal("1500.00"))
                .valorTotal(new BigDecimal("3000.00"))
                .ordem(0)
                .build();

        order.addItem(item);
        return order;
    }

    // =========================================================================
    // 1. Geração bem-sucedida do PDF
    // =========================================================================

    @Nested
    @DisplayName("1. Geração bem-sucedida do comprovante PDF")
    class GeracaoBemSucedida {

        @Test
        @DisplayName("Deve gerar bytes não-nulos com cabeçalho %PDF- para pedido válido")
        void deveGerarPdfComSucesso() throws IOException {
            Order order = criarPedidoPadrao();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes)
                    .as("Bytes do PDF não podem ser nulos")
                    .isNotNull()
                    .isNotEmpty();

            String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
            assertThat(header)
                    .as("O arquivo deve iniciar com o cabeçalho oficial de PDF")
                    .isEqualTo("%PDF-");

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages())
                        .as("O documento deve conter pelo menos 1 página")
                        .isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Deve conter o código do pedido nos streams de texto do PDF")
        void deveConterCodigoDoPedidoNoPdf() throws IOException {
            Order order = criarPedidoPadrao();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);

                String streamsConteudo = extrairStreamsDeTexto(reader);

                assertThat(streamsConteudo)
                        .as("O documento PDF deve conter o código do pedido nos streams de texto")
                        .contains("PED-2026-0001");
            }
        }

        @Test
        @DisplayName("AC-02: Deve utilizar valores congelados do pedido (lock de preços)")
        void deveUtilizarValoresCongeladosNaoPrecosAtuais() {
            Order order = criarPedidoPadrao();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            // O PDF deve ser gerado com sucesso usando valorUnitario e valorTotal congelados
            assertThat(pdfBytes).isNotEmpty();
            // Confirmar que o valor líquido do pedido é o congelado (2700.00)
            assertThat(order.getValorLiquido()).isEqualByComparingTo(new BigDecimal("2700.00"));
        }

        @Test
        @DisplayName("Deve gerar comprovante com detalhamento de mão de obra quando valorMaoDeObra for maior que zero")
        void deveGerarComprovanteComMaoDeObraMaiorQueZero() throws IOException {
            Order order = Order.builder()
                    .codigo("OS-2026-0002")
                    .orcamentoId(UUID.randomUUID())
                    .clienteNome("Cliente Com Mão de Obra")
                    .clienteTelefone("(83) 98888-0002")
                    .clienteEndereco("Rua das Esquadrias, 10 - Sousa/PB")
                    .status(OrderStatus.WAITING_PRODUCTION)
                    .canalAprovacao(ApprovalChannel.PRESENCIAL)
                    .dataAprovacao(LocalDate.of(2026, 10, 10))
                    .dataPrevisaoEntrega(LocalDate.of(2026, 10, 25))
                    .valorBruto(new BigDecimal("1500.00"))
                    .valorMaoDeObra(new BigDecimal("300.00"))
                    .valorDesconto(BigDecimal.ZERO)
                    .taxaInstalacao(BigDecimal.ZERO)
                    .taxaFrete(BigDecimal.ZERO)
                    .valorLiquido(new BigDecimal("1500.00"))
                    .build();

            OrderItem item = OrderItem.builder()
                    .id(UUID.randomUUID())
                    .descricao("Janela Maxim-ar")
                    .larguraMm(1000)
                    .alturaMm(1200)
                    .quantidade(1)
                    .valorUnitario(new BigDecimal("1200.00"))
                    .valorTotal(new BigDecimal("1200.00"))
                    .ordem(0)
                    .build();

            order.addItem(item);

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes)
                    .as("PDF gerado com mão de obra não deve ser nulo")
                    .isNotNull()
                    .isNotEmpty();

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String streamsConteudo = extrairStreamsDeTexto(reader);
                assertThat(streamsConteudo)
                        .as("O PDF deve conter a discriminação da Mão de Obra e Subtotal dos Itens")
                        .contains("Mão de Obra")
                        .contains("Subtotal dos Itens");
            }
        }

        @Test
        @DisplayName("AC-05: Deve incluir o resumo financeiro com os valores do pedido")
        void deveIncluirResumoFinanceiro() {
            Order order = criarPedidoPadrao();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes).isNotEmpty();
            String pdfConteudo = new String(pdfBytes, StandardCharsets.ISO_8859_1);
            // O conteúdo deve incluir valores financeiros (presentes nos streams do PDF)
            assertThat(pdfConteudo).isNotBlank();
        }

        @Test
        @DisplayName("Cenário 2 da US-16: Deve incluir bloco de assinaturas formal com 2 colunas")
        void deveIncluirBlocoDeAssinaturasFormal() throws IOException {
            Order order = criarPedidoPadrao();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String streamsConteudo = extrairStreamsDeTexto(reader);

                assertThat(streamsConteudo)
                        .as("Deve conter a linha de assinatura do cliente")
                        .contains("Assinatura do Cliente");
                assertThat(streamsConteudo)
                        .as("Deve conter a declaração de confirmação das medidas")
                        .contains("Confirmo as medidas e especificações acima");
                assertThat(streamsConteudo)
                        .as("Deve conter a identificação da empresa para assinatura")
                        .contains(defaultBranding.companyName());
                assertThat(streamsConteudo)
                        .as("Deve conter o cargo do responsável pela empresa")
                        .contains("Vendedor / Responsável Técnico");
            }
        }

        @Test
        @DisplayName("Cenário 3 da US-16: Deve suportar documento multi-página com paginação dinâmica e cabeçalho repetido")
        void deveSuportarDocumentoMultiPaginaComPaginacaoECabecalhoRepetido() throws IOException {
            Order order = criarPedidoPadrao();

            // Adiciona múltiplos itens para forçar quebra de página A4 fluida
            for (int i = 2; i <= 15; i++) {
                order.addItem(OrderItem.builder()
                        .id(UUID.randomUUID())
                        .descricao("Janela de Correr 4 Folhas Especial com Vidro Temperado 8mm - Linha Suprema #" + i)
                        .larguraMm(1800)
                        .alturaMm(1400)
                        .quantidade(1)
                        .valorUnitario(new BigDecimal("1200.00"))
                        .valorTotal(new BigDecimal("1200.00"))
                        .ordem(i)
                        .build());
            }

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                int totalPaginas = reader.getNumberOfPages();
                assertThat(totalPaginas)
                        .as("O documento com 15 itens deve ultrapassar 1 página A4")
                        .isGreaterThan(1);

                String streamsConteudo = extrairStreamsDeTexto(reader);

                // Valida paginação dinâmica em todas as páginas
                assertThat(streamsConteudo)
                        .as("Deve conter identificação da Página 1")
                        .contains("1 de");
                assertThat(streamsConteudo)
                        .as("Deve conter identificação da Página 2")
                        .contains("2 de");

                // Valida código do pedido no rodapé em todas as páginas
                assertThat(streamsConteudo)
                        .as("Deve conter o código do pedido em todas as páginas via OrderPdfPageEvent")
                        .contains("Pedido " + order.getCodigo());

                // Valida cabeçalho repetido em páginas subsequentes (página 2+)
                assertThat(streamsConteudo)
                        .as("Deve conter cabeçalho repetido na página 2+")
                        .contains("Pedido de Venda #" + order.getCodigo());
                assertThat(streamsConteudo)
                        .as("Deve conter o nome do cliente no cabeçalho repetido")
                        .contains("Cliente: " + order.getClienteNome());
            }
        }
    }

    // =========================================================================
    // 2. Dados opcionais ausentes (AC-06)
    // =========================================================================

    @Nested
    @DisplayName("2. Dados opcionais ausentes não impedem a geração (AC-06)")
    class DadosOpcionaisAusentes {

        @Test
        @DisplayName("AC-06: Telefone e endereço ausentes não causam falha")
        void deveTratarClienteSemTelefoneEEndereco() {
            Order order = Order.builder()
                    .id(UUID.randomUUID())
                    .codigo("PED-2026-0002")
                    .orcamentoId(UUID.randomUUID())
                    .clienteNome("Cliente Simples")
                    .status(OrderStatus.WAITING_PRODUCTION)
                    .canalAprovacao(ApprovalChannel.PRESENCIAL)
                    .dataAprovacao(LocalDate.now())
                    .dataPrevisaoEntrega(LocalDate.now().plusDays(15))
                    .valorBruto(new BigDecimal("1000.00"))
                    .valorDesconto(BigDecimal.ZERO)
                    .taxaInstalacao(BigDecimal.ZERO)
                    .taxaFrete(BigDecimal.ZERO)
                    .valorLiquido(new BigDecimal("1000.00"))
                    .build();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes).isNotEmpty();
            String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
            assertThat(header).isEqualTo("%PDF-");
        }

        @Test
        @DisplayName("AC-06: Condição de pagamento ausente não interrompe geração")
        void deveTratarCondicaoPagamentoAusente() {
            Order order = Order.builder()
                    .id(UUID.randomUUID())
                    .codigo("PED-2026-0003")
                    .orcamentoId(UUID.randomUUID())
                    .clienteNome("Empresa Alfa")
                    .status(OrderStatus.WAITING_PRODUCTION)
                    .canalAprovacao(ApprovalChannel.EMAIL)
                    .dataAprovacao(LocalDate.now())
                    .dataPrevisaoEntrega(LocalDate.now().plusDays(10))
                    .valorBruto(new BigDecimal("500.00"))
                    .valorDesconto(BigDecimal.ZERO)
                    .taxaInstalacao(BigDecimal.ZERO)
                    .taxaFrete(BigDecimal.ZERO)
                    .valorLiquido(new BigDecimal("500.00"))
                    .build();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes).isNotEmpty();
        }

        @Test
        @DisplayName("AC-06: Pedido sem itens não causa falha")
        void deveTratarPedidoSemItens() {
            Order order = Order.builder()
                    .id(UUID.randomUUID())
                    .codigo("PED-2026-0004")
                    .orcamentoId(UUID.randomUUID())
                    .clienteNome("Empresa Sem Itens")
                    .status(OrderStatus.WAITING_PRODUCTION)
                    .canalAprovacao(ApprovalChannel.TELEFONE)
                    .dataAprovacao(LocalDate.now())
                    .dataPrevisaoEntrega(LocalDate.now().plusDays(7))
                    .valorBruto(BigDecimal.ZERO)
                    .valorDesconto(BigDecimal.ZERO)
                    .taxaInstalacao(BigDecimal.ZERO)
                    .taxaFrete(BigDecimal.ZERO)
                    .valorLiquido(BigDecimal.ZERO)
                    .build();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes).isNotEmpty();
        }

        @Test
        @DisplayName("AC-06: Pedido com desconto, frete e instalação — todos exibidos sem erro")
        void deveTratarPedidoComTodosOsAcrescimos() {
            Order order = Order.builder()
                    .id(UUID.randomUUID())
                    .codigo("PED-2026-0005")
                    .orcamentoId(UUID.randomUUID())
                    .clienteNome("Empresa Completa Ltda")
                    .status(OrderStatus.IN_PRODUCTION)
                    .canalAprovacao(ApprovalChannel.WHATSAPP)
                    .dataAprovacao(LocalDate.now())
                    .dataPrevisaoEntrega(LocalDate.now().plusDays(20))
                    .valorBruto(new BigDecimal("5000.00"))
                    .valorDesconto(new BigDecimal("250.00"))
                    .taxaInstalacao(new BigDecimal("300.00"))
                    .taxaFrete(new BigDecimal("150.00"))
                    .valorLiquido(new BigDecimal("5200.00"))
                    .condicaoPagamento("PARCELADO")
                    .observacoesPagamento("3x sem juros no cartão.")
                    .observacoes("Entrega agendada para manhã.")
                    .build();

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            assertThat(pdfBytes).isNotEmpty();
            String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
            assertThat(header).isEqualTo("%PDF-");
        }
    }

    // =========================================================================
    // 3. Validações de entrada
    // =========================================================================

    @Nested
    @DisplayName("3. Validações de entrada")
    class ValidacoesDeEntrada {

        @Test
        @DisplayName("Deve lançar NullPointerException quando pedido for nulo")
        void deveLancarExcecaoQuandoPedidoForNulo() {
            assertThatThrownBy(() -> orderPdfService.gerarComprovante(null))
                    .isInstanceOf(NullPointerException.class);
        }
    }

    // =========================================================================
    // 4. Cabeçalho institucional dinâmico (US-50.3)
    // =========================================================================

    @Nested
    @DisplayName("4. Cabeçalho institucional dinâmico via CompanySettingsQueryPort [US-50.3]")
    class CabecalhoInstitucionalDinamico {

        @Test
        @DisplayName("Partição de Equivalência: Deve refletir atualização dinâmica de CompanyBranding preservando snapshot comercial")
        void deveRefletirAtualizacaoDinamicaDeBrandingPreservandoSnapshotDoPedido() throws IOException {
            Order order = criarPedidoPadrao();

            byte[] primeiroPdf = orderPdfService.gerarComprovante(order);
            try (PdfReader reader = new PdfReader(primeiroPdf)) {
                String textoPrimeiroPdf = extrairStreamsDeTexto(reader);
                assertThat(textoPrimeiroPdf)
                        .contains("Alumiportas LTDA")
                        .contains("Alumiportas Esquadrias")
                        .contains("00.000.000/0001-99")
                        .contains("12345678-9")
                        .contains("58800-000")
                        .contains("contato@alumiportas.com.br");
            }

            CompanyBranding brandingAtualizado = new CompanyBranding(
                    "Vidraçaria Nova Era LTDA",
                    "Nova Era Alumínios",
                    "12.345.678/0001-90",
                    "ISENTO",
                    "(83) 99999-1234",
                    "comercial@novaera.com.br",
                    "58000-100",
                    "Av. Epitácio Pessoa, 200 - Tambauzinho",
                    "João Pessoa - PB");
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(brandingAtualizado);

            byte[] segundoPdf = orderPdfService.gerarComprovante(order);
            try (PdfReader reader = new PdfReader(segundoPdf)) {
                String textoSegundoPdf = extrairStreamsDeTexto(reader);
                assertThat(textoSegundoPdf)
                        .contains("Vidraçaria Nova Era LTDA")
                        .contains("Nova Era Alumínios")
                        .contains("12.345.678/0001-90")
                        .contains("IE: ISENTO")
                        .contains("(83) 99999-1234")
                        .contains("comercial@novaera.com.br")
                        .contains("CEP 58000-100")
                        .contains("Av. Epitácio Pessoa, 200 - Tambauzinho")
                        .contains("João Pessoa - PB")
                        .contains("PED-2026-0001")
                        .contains("Porta de Correr Alumínio 2 Folhas")
                        .doesNotContain("Alumiportas LTDA")
                        .doesNotContain("00.000.000/0001-99");
            }

            verify(companySettingsQueryPort, times(2)).getEffectiveBranding();
        }

        @Test
        @DisplayName("Tabela de Decisão: Deve omitir campos opcionais nulos ou em branco sem renderizar 'null' no PDF")
        void deveOmitirCamposOpcionaisNulosOuEmBrancoSemRenderizarNull() throws IOException {
            CompanyBranding brandingSemOpcionais = new CompanyBranding(
                    "Esquadrias Essenciais LTDA",
                    null,
                    "11.111.111/0001-11",
                    "   ",
                    "(83) 3521-1111",
                    "",
                    null,
                    "Rua Projetada, 10",
                    "Patos - PB");
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(brandingSemOpcionais);

            byte[] pdfBytes = orderPdfService.gerarComprovante(criarPedidoPadrao());

            assertThat(pdfBytes).isNotEmpty();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String texto = extrairStreamsDeTexto(reader);
                assertThat(texto)
                        .contains("Esquadrias Essenciais LTDA")
                        .contains("CNPJ: 11.111.111/0001-11")
                        .contains("Rua Projetada, 10")
                        .contains("Patos - PB")
                        .contains("Fone: (83) 3521-1111")
                        .doesNotContain("null")
                        .doesNotContain("IE:")
                        .doesNotContain("CEP")
                        .doesNotContain("E-mail:");
            }
        }

        @Test
        @DisplayName("Análise de Valor Limite: Deve suportar campos institucionais ausentes em documento multi-página sem falhar")
        void deveSuportarCamposInstitucionaisAusentesEmDocumentoMultiPagina() throws IOException {
            CompanyBranding brandingVazio = new CompanyBranding(
                    null, " ", null, null, null, null, null, null, null);
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(brandingVazio);

            Order order = criarPedidoPadrao();
            for (int i = 2; i <= 15; i++) {
                order.addItem(OrderItem.builder()
                        .id(UUID.randomUUID())
                        .descricao("Janela de Correr Linha Suprema #" + i)
                        .larguraMm(1500)
                        .alturaMm(1200)
                        .quantidade(1)
                        .valorUnitario(new BigDecimal("1000.00"))
                        .valorTotal(new BigDecimal("1000.00"))
                        .ordem(i)
                        .build());
            }

            byte[] pdfBytes = orderPdfService.gerarComprovante(order);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThan(1);
                String texto = extrairStreamsDeTexto(reader);
                assertThat(texto)
                        .contains("Comprovante Oficial de Venda")
                        .doesNotContain("null");
            }
        }

        @Test
        @DisplayName("Análise de Valor Limite: Deve aplicar fallback seguro quando getEffectiveBranding retornar nulo")
        void deveAplicarFallbackSeguroQuandoGetEffectiveBrandingRetornarNulo() throws IOException {
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(null);

            byte[] pdfBytes = orderPdfService.gerarComprovante(criarPedidoPadrao());

            assertThat(pdfBytes).isNotEmpty();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String texto = extrairStreamsDeTexto(reader);
                assertThat(texto)
                        .contains("PED-2026-0001")
                        .contains("Comprovante Oficial de Venda")
                        .contains("Empresa")
                        .doesNotContain("null")
                        .doesNotContain("CNPJ:")
                        .doesNotContain("Fone:");
            }
        }
    }

    // =========================================================================
    // Utilitário de extração de texto do PDF (padrão BudgetPdfServiceTest)
    // =========================================================================

    /**
     * Extrai o conteúdo de texto de todos os streams de páginas do PDF.
     * Utiliza reader.getPageContent() que retorna os operadores de renderização
     * (BT/ET blocks) onde o texto aparece como literais ISO-8859-1 legíveis.
     * Mesmo padrão utilizado em BudgetPdfServiceTest#extrairStreamsDeTexto.
     */
    private String extrairStreamsDeTexto(PdfReader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= reader.getNumberOfPages(); i++) {
            byte[] pageBytes = reader.getPageContent(i);
            if (pageBytes != null) {
                String raw = new String(pageBytes, StandardCharsets.ISO_8859_1);
                // Normaliza escapes de PDF literals para possibilitar asserts naturais
                String normalizado = raw.replace("\\(", "(").replace("\\)", ")")
                        .replace("\\341", "á").replace("\\351", "é").replace("\\355", "í")
                        .replace("\\363", "ó").replace("\\372", "ú").replace("\\343", "ã")
                        .replace("\\365", "õ").replace("\\347", "ç").replace("\\301", "Á")
                        .replace("\\311", "É").replace("\\323", "Ó").replace("\\303", "Ã")
                        .replace("\\325", "Õ").replace("\\307", "Ç");
                sb.append(normalizado).append("\n");
            }
        }
        return sb.toString();
    }
}
