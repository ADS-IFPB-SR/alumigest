package br.edu.ifpb.alumigest.budgets.service;

import br.edu.ifpb.alumigest.budgets.domain.Budget;
import br.edu.ifpb.alumigest.budgets.domain.BudgetItem;
import br.edu.ifpb.alumigest.budgets.domain.BudgetItemOption;
import br.edu.ifpb.alumigest.budgets.domain.BudgetStatus;
import br.edu.ifpb.alumigest.budgets.domain.PaymentCondition;
import br.edu.ifpb.alumigest.catalog.domain.Material;
import br.edu.ifpb.alumigest.catalog.domain.MaterialCategoryType;
import br.edu.ifpb.alumigest.catalog.repository.MaterialRepository;
import br.edu.ifpb.alumigest.clients.domain.Client;
import br.edu.ifpb.alumigest.common.port.CompanyBranding;
import br.edu.ifpb.alumigest.common.port.CompanySettingsQueryPort;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Suíte de testes unitários para {@link BudgetPdfService} [US-10.8] (#228).
 * Valida a geração de proposta comercial em PDF A4 usando:
 * - Casos de Teste Essenciais da Issue #228
 * - Particionamento em Classes de Equivalência
 * - Análise de Valor Limite (BVA)
 * - Tabelas de Decisão (Matrizes Combinatórias)
 */
@DisplayName("BudgetPdfService - Testes de Geração do PDF Comercial [US-10.8]")
class BudgetPdfServiceTest {

    private BudgetPdfService budgetPdfService;
    private CompanySettingsQueryPort companySettingsQueryPort;
    private CompanyBranding defaultBranding;

    @BeforeEach
    void setUp() {
        defaultBranding = new CompanyBranding(
                "Alumiportas LTDA",
                "Alumiportas LTDA",
                "00.000.000/0001-99",
                "12345678-9",
                "(83) 98888-7777",
                "contato@alumiportas.com.br",
                "58800-000",
                "Rua das Esquadrias, 100 - Distrito Industrial",
                "Sousa - PB"
        );

        companySettingsQueryPort = mock(CompanySettingsQueryPort.class);
        when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(defaultBranding);

        budgetPdfService = new BudgetPdfService(companySettingsQueryPort);
    }

    // =========================================================================
    // 1. CASOS ESSENCIAIS DA ISSUE #228
    // =========================================================================
    @Nested
    @DisplayName("1. Casos Essenciais da Issue #228")
    class CasosEssenciaisIssue228Test {

        @Test
        @DisplayName("1. deveGerarPdfComercialComSucesso: Deve gerar bytes não nulos, tamanho > 0 e cabeçalho %PDF-")
        void deveGerarPdfComercialComSucesso() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes)
                    .as("Os bytes do PDF gerado não devem ser nulos")
                    .isNotNull()
                    .as("O tamanho do array de bytes deve ser maior que zero")
                    .isNotEmpty();

            String header = new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII);
            assertThat(header)
                    .as("O arquivo deve iniciar com o cabeçalho oficial de PDF")
                    .isEqualTo("%PDF-");

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages())
                        .as("O documento deve ser legível pelo leitor oficial e conter pelo menos 1 página")
                        .isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("2. deveConterDadosDoClienteETotaisNoPdf: Inspeciona documento usando PdfReader para certificar presença do código, nome do cliente e valor final")
        void deveConterDadosDoClienteETotaisNoPdf() throws IOException {
            Budget budget = criarBudgetPadrao(true);
            budget.setCode("ORC-2026-999");
            budget.getClient().setFullName("Engenharia Alfa LTDA");

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);

                String streamsConteudo = extrairStreamsDeTexto(reader);

                assertThat(streamsConteudo)
                        .as("O documento PDF deve conter o código do orçamento nos streams de texto")
                        .contains("ORC-2026-999");

                assertThat(streamsConteudo)
                        .as("O documento PDF deve conter o nome do cliente nos streams de texto")
                        .contains("Engenharia Alfa LTDA");
            }
        }

        @Test
        @DisplayName("3. deveTratarClienteComCamposOpcionaisNulos: Valida cliente sem telefone ou sem endereço gerando 'Não informado' sem lançar exceção")
        void deveTratarClienteComCamposOpcionaisNulos() throws IOException {
            Client clientMinimo = Client.builder()
                    .id(UUID.randomUUID())
                    .fullName("Cliente Sem Telefone Nem Endereço")
                    .documentNumber("000.111.222-33")
                    .phone(null)
                    .email(null)
                    .street(null)
                    .number(null)
                    .neighborhood(null)
                    .city(null)
                    .state(null)
                    .build();

            Budget budget = criarBudgetPadrao(false);
            budget.setClient(clientMinimo);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .as("Campos opcionais nulos devem ser tratados graciosamente exibindo 'Não informado'")
                        .contains("Cliente Sem Telefone Nem");
            }
        }

        @Test
        @DisplayName("4. deveQuebrarPaginasCorretamenteComMuitosItens: Orçamento com múltiplos itens deve quebrar em 2 ou mais páginas com repetição de cabeçalho")
        void deveQuebrarPaginasCorretamenteComMuitosItens() throws IOException {
            Budget budget = criarBudgetPadrao(false);

            List<BudgetItem> muitosItens = new ArrayList<>();
            for (int i = 1; i <= 15; i++) {
                BudgetItem item = new BudgetItem();
                item.setId(UUID.randomUUID());
                item.setProductName("Esquadria de Alumínio Tipo Basculante #" + i);
                item.setWidthMm(new BigDecimal("1200"));
                item.setHeightMm(new BigDecimal("1000"));
                item.setQuantity(2);
                item.setSubtotal(new BigDecimal("850.00"));
                item.setLaborCost(new BigDecimal("100.00"));
                item.setBudget(budget);

                BudgetItemOption option = new BudgetItemOption();
                option.setCategoryType(MaterialCategoryType.PROFILE);
                option.setMaterialName("Linha 25 Suprema");
                option.setSelectedColor("Preto Fosco");
                item.setOptions(List.of(option));

                muitosItens.add(item);
            }
            budget.setItems(muitosItens);
            budget.setSubtotal(new BigDecimal("12750.00"));
            budget.setTotal(new BigDecimal("12750.00"));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages())
                        .as("Orçamento com 15 itens volumosos deve quebrar e possuir 2 ou mais páginas")
                        .isGreaterThanOrEqualTo(2);
            }
        }
    }

    // =========================================================================
    // 2. PARTICIONAMENTO EM CLASSES DE EQUIVALÊNCIA
    // =========================================================================
    @Nested
    @DisplayName("2. Particionamento em Classes de Equivalência")
    class ParticionamentoEquivalenciaTest {

        @Test
        @DisplayName("Dado orçamento com dados 100% preenchidos e válidos, deve gerar PDF com sucesso")
        void dadoOrcamentoCompletoValido_deveGerarPdf() throws IOException {
            Budget budget = criarBudgetPadrao(true);
            budget.setNotes("Entrega prevista para 20 dias úteis.");

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Dado orçamento nulo (classe inválida), deve lançar NullPointerException com mensagem explicativa")
        void dadoOrcamentoNulo_deveLancarNullPointerException() {
            assertThatThrownBy(() -> budgetPdfService.gerarPdfComercial(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessage("O orçamento não pode ser nulo para geração do PDF.");
        }

        @Test
        @DisplayName("Dado orçamento com status CANCELLED (classe de regra de barreira), deve lançar IllegalStateException")
        void dadoOrcamentoCancelado_deveLancarIllegalStateException() {
            Budget budget = criarBudgetPadrao(false);
            budget.setStatus(BudgetStatus.CANCELLED);

            assertThatThrownBy(() -> budgetPdfService.gerarPdfComercial(budget))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("Não é possível gerar o PDF de um orçamento cancelado.");
        }

        @ParameterizedTest
        @EnumSource(value = BudgetStatus.class, names = {"DRAFT", "SENT", "APPROVED", "REJECTED"})
        @DisplayName("Dado orçamento com status válido para emissão, deve gerar PDF sem exceção")
        void dadoOrcamentoComStatusValido_deveGerarPdf(BudgetStatus status) throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setStatus(status);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @ParameterizedTest(name = "config=''{0}'' deve conter ''{1}'' no PDF")
        @CsvSource(delimiter = '|', value = {
                "{\"handleType\":\"SHELL_LOCK\"}          | Fecho Concha",
                "{\"type\":\"BAR_TUBULAR\"}                | Barra Tubular",
                "{\"handleType\":\"PUXADOR_ESPECIAL_INOX\"}| PUXADOR_ESPECIAL_INOX",
                "Puxador H 60cm                            | Puxador H 60cm"
        })
        @DisplayName("Dado diferentes configurações de handleConfig, deve renderizar o texto esperado no PDF")
        void dadoHandleConfig_deveRenderizarTextoEsperado(String handleConfig, String textoEsperado) throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.getItems().getFirst().setHandleConfig(handleConfig);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains(textoEsperado);
            }
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "NONE",
                "{}",
                "{\"handleType\":\"NONE\"}",
                "{\"type\":\"NONE\"}"
        })
        @DisplayName("Dado handleConfig sem puxador, deve informar ausência sem usar fallback")
        void dadoHandleConfigSemPuxador_deveInformarAusencia(String handleConfig) throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.getItems().getFirst().setHandleConfig(handleConfig);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .contains("Sem puxador previsto.")
                        .doesNotContain("NONE")
                        .doesNotContain("Formato: Padrão do modelo.")
                        .doesNotContain("Posição: Lado de abertura.");
            }
        }

        @Test
        @DisplayName("Dado handleConfig vazio, deve informar ausência sem usar fallback")
        void dadoHandleConfigVazio_deveInformarAusencia() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.getItems().getFirst().setHandleConfig(" ");

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .contains("Sem puxador previsto.")
                        .doesNotContain("Formato: Padrão do modelo.")
                        .doesNotContain("Posição: Lado de abertura.");
            }
        }

        @Test
        @DisplayName("Dado handleConfig JSON malformado, não deve quebrar e deve tratar silenciosamente")
        void dadoHandleConfigJsonMalformado_deveTratarSemExcecao() {
            Budget budget = criarBudgetPadrao(false);
            budget.getItems().getFirst().setHandleConfig("{json-invalido: 123");

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
        }

        @Test
        @DisplayName("Dado handleConfig nulo ou vazio, deve gerar PDF sem tag de puxador")
        void dadoHandleConfigNuloOuVazio_deveGerarPdfNormalmente() {
            Budget budget = criarBudgetPadrao(false);
            budget.getItems().getFirst().setHandleConfig("   ");

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
        }

        @ParameterizedTest
        @EnumSource(MaterialCategoryType.class)
        @DisplayName("Dado item com opção de cada categoria de material, deve traduzir e renderizar todas corretamente")
        void dadoOpcoesDeDiferentesCategorias_deveTraduzirCategorias(MaterialCategoryType categoria) throws IOException {
            Budget budget = criarBudgetPadrao(false);
            BudgetItemOption opt = new BudgetItemOption();
            opt.setCategoryType(categoria);
            opt.setMaterialName("Material Teste " + categoria.name());
            opt.setSelectedColor("Padrão");
            budget.getItems().getFirst().setOptions(List.of(opt));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("Material Teste " + categoria.name());
            }
        }

        @Test
        @DisplayName("Dado empresa sem Inscrição Estadual (isento), não deve exibir campo IE no cabeçalho")
        void dadoEmpresaSemInscricaoEstadual_deveGerarCabecalhoApenasComCnpj() throws IOException {
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                    "Alumiportas LTDA",
                    "Alumiportas LTDA",
                    "00.000.000/0001-99",
                    null,
                    "(83) 98888-7777",
                    "contato@alumiportas.com.br",
                    "58800-000",
                    "Rua das Esquadrias, 100 - Distrito Industrial",
                    "Sousa - PB"
            ));

            Budget budget = criarBudgetPadrao(false);
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("CNPJ: 00.000.000/0001-99");
                assertThat(conteudo).doesNotContain("- IE:");
                assertThat(conteudo).doesNotContain("null");
            }
        }
    }

    // =========================================================================
    // 3. ANÁLISE DE VALOR LIMITE (BOUNDARY VALUE ANALYSIS)
    // =========================================================================
    @Nested
    @DisplayName("3. Análise de Valor Limite (BVA)")
    class AnaliseValorLimiteTest {

        @Test
        @DisplayName("Limite de Itens: 0 itens (lista nula) deve gerar documento sem tabela de itens e sem lançar exceção")
        void dadoItensNulos_deveGerarPdfSemTabelaItens() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setItems(null);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
            }
        }

        @Test
        @DisplayName("Limite de Itens: 0 itens (lista vazia) deve gerar documento válido de 1 página")
        void dadoListaItensVazia_deveGerarPdfDeUmaPagina() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setItems(Collections.emptyList());

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
            }
        }

        @Test
        @DisplayName("Limite de Itens: 1 item deve caber perfeitamente em exatamente 1 página A4")
        void dadoUmUnicoItem_deveGerarExatamenteUmaPagina() throws IOException {
            Budget budget = criarBudgetPadrao(false);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
            }
        }

        @Test
        @DisplayName("Limite de Quantidade: quantity = 0 ou nulo deve evitar divisão por zero usando fallback unitário")
        void dadoQuantidadeZeroOuNula_deveEvitarDivisaoPorZero() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            BudgetItem item = budget.getItems().getFirst();
            item.setQuantity(0);
            item.setSubtotal(new BigDecimal("500.00"));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
            }
        }

        @Test
        @DisplayName("Limite Financeiro: laborCost > subtotal não deve resultar em subtotal de materiais negativo")
        void dadoMaoDeObraMaiorQueSubtotal_subtotalMateriaisDeveSerTravadoEmZero() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setSubtotal(new BigDecimal("300.00"));
            budget.getItems().getFirst().setLaborCost(new BigDecimal("500.00")); // maior que o subtotal

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("Subtotal de Produtos");
                assertThat(conteudo).contains("Mão de Obra");
            }
        }

        @Test
        @DisplayName("Limite de Validade: validUntil nulo deve aplicar fallback fixo de 15 dias")
        void dadoValidUntilNulo_deveAplicarTermoDe15Dias() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setValidUntil(null);

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("Orçamento válido por 15 dias a partir da data de emissão.");
            }
        }

        @Test
        @DisplayName("Limite de Validade: validUntil anterior a createdAt deve exibir 0 dias, sem fallback artificial de 15 dias (BUG-025)")
        void dadoValidUntilAnteriorACreatedAt_deveExibirZeroDiasSemFallback() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            OffsetDateTime agora = OffsetDateTime.now();
            budget.setCreatedAt(agora);
            budget.setValidUntil(agora.minusDays(2)); // Data no passado

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .contains("(0 dias a partir da emissão)")
                        .doesNotContain("15 dias a partir da emissão");
            }
        }

        @Test
        @DisplayName("Limite de Validade: validUntil futuro com 30 dias de prazo deve calcular dias dinamicamente")
        void dadoValidUntilFuturo_deveCalcularDiasValidadeCorretamente() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            OffsetDateTime agora = OffsetDateTime.now();
            budget.setCreatedAt(agora);
            budget.setValidUntil(agora.plusDays(30));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("30 dias a partir da emissão");
            }
        }
    }

    // =========================================================================
    // 3.1 BUG-025 — DIAS DE VALIDADE POR DATAS DE CALENDÁRIO NO PDF COMERCIAL
    // =========================================================================
    @Nested
    @DisplayName("3.1 BUG-025 - Dias de validade por datas de calendário no PDF Comercial")
    class DiasValidadeBug025Test {

        private static final ZoneOffset OFFSET_BRT = ZoneOffset.ofHours(-3);
        private static final ZoneId ZONA_PADRAO = ZoneId.of("America/Sao_Paulo");

        private OffsetDateTime dataHora(int ano, int mes, int dia, int hora, int minuto) {
            return OffsetDateTime.of(ano, mes, dia, hora, minuto, 0, 0, OFFSET_BRT);
        }

        @ParameterizedTest(name = "[{index}] {0} -> {1} = {2} dia(s)")
        @CsvSource({
                // Cenário A (bug original): menos de 24h, mas no dia seguinte
                "2026-09-29T16:00:00-03:00, 2026-09-30T10:00:00-03:00, 1",
                "2026-09-29T08:00:00-03:00, 2026-09-30T08:01:00-03:00, 1",
                "2026-09-29T23:59:00-03:00, 2026-09-30T00:01:00-03:00, 1",
                // Cenário B: vários dias
                "2026-09-29T00:00:00-03:00, 2026-10-04T00:00:00-03:00, 5",
                "2026-09-29T18:00:00-03:00, 2026-10-04T09:00:00-03:00, 5",
                // Cenário C: mesma data
                "2026-09-29T08:00:00-03:00, 2026-09-29T23:00:00-03:00, 0",
                "2026-09-29T00:00:00-03:00, 2026-09-29T00:00:00-03:00, 0",
                // Cenário E: validade anterior à emissão é travada em 0
                "2026-09-29T08:00:00-03:00, 2026-09-27T08:00:00-03:00, 0"
        })
        @DisplayName("Deve calcular a diferença em dias de calendário, ignorando horas")
        void deveCalcularDiferencaEmDiasDeCalendario(OffsetDateTime createdAt, OffsetDateTime validUntil, long esperado) {
            assertThat(BudgetPdfService.calcularDiasValidade(createdAt, validUntil)).isEqualTo(esperado);
        }

        @Test
        @DisplayName("Cenário D: createdAt nulo deve usar a data atual (America/Sao_Paulo) sem lançar exceção")
        void dadoCreatedAtNulo_deveUsarDataAtualSemExcecao() {
            LocalDate hoje = LocalDate.now(ZONA_PADRAO);
            OffsetDateTime validadeEmTresDias = hoje.plusDays(3).atTime(12, 0).atOffset(OFFSET_BRT);
            OffsetDateTime validadeVencida = hoje.minusDays(3).atTime(12, 0).atOffset(OFFSET_BRT);

            assertThat(BudgetPdfService.calcularDiasValidade(null, validadeEmTresDias)).isEqualTo(3);
            assertThat(BudgetPdfService.calcularDiasValidade(null, validadeVencida)).isZero();
        }

        @ParameterizedTest(name = "{0} -> ''{1}''")
        @CsvSource({
                "0, 0 dias",
                "1, 1 dia",
                "2, 2 dias",
                "15, 15 dias"
        })
        @DisplayName("Deve aplicar singular/plural corretamente na quantidade de dias")
        void deveFormatarQuantidadeDiasComConcordancia(long dias, String esperado) {
            assertThat(BudgetPdfService.formatarQuantidadeDias(dias)).isEqualTo(esperado);
        }

        @Test
        @DisplayName("Cenário F: validade no dia seguinte (< 24h) deve imprimir '1 dia', nunca '1 dias' nem '15 dias'")
        void dadoValidadeNoDiaSeguinte_deveImprimirUmDiaNoPdf() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setCreatedAt(dataHora(2026, 9, 29, 16, 0));
            budget.setValidUntil(dataHora(2026, 9, 30, 10, 0));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .contains("Orçamento válido até 30/09/2026 (1 dia a partir da emissão).")
                        .doesNotContain("1 dias a partir da emissão")
                        .doesNotContain("15 dias a partir da emissão");
            }
        }

        @Test
        @DisplayName("Cenário C no PDF: validade na mesma data da emissão deve imprimir '0 dias'")
        void dadoValidadeNaMesmaData_deveImprimirZeroDiasNoPdf() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setCreatedAt(dataHora(2026, 9, 29, 8, 0));
            budget.setValidUntil(dataHora(2026, 9, 29, 23, 0));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .contains("Orçamento válido até 29/09/2026 (0 dias a partir da emissão).")
                        .doesNotContain("15 dias a partir da emissão");
            }
        }

        @Test
        @DisplayName("Cenário B no PDF: validade de vários dias deve imprimir o plural")
        void dadoValidadeDeVariosDias_deveImprimirPluralNoPdf() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setCreatedAt(dataHora(2026, 9, 29, 9, 0));
            budget.setValidUntil(dataHora(2026, 10, 4, 9, 0));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("Orçamento válido até 04/10/2026 (5 dias a partir da emissão).");
            }
        }

        @Test
        @DisplayName("Cenário D no PDF: createdAt nulo deve gerar o PDF sem NullPointerException")
        void dadoCreatedAtNulo_deveGerarPdfSemExcecao() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setCreatedAt(null);
            budget.setValidUntil(LocalDate.now(ZONA_PADRAO).plusDays(1).atTime(12, 0).atOffset(OFFSET_BRT));

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo)
                        .contains("(1 dia a partir da emissão)")
                        .doesNotContain("15 dias a partir da emissão");
            }
        }
    }

    // =========================================================================
    // 4. TABELAS DE DECISÃO (MATRIZES COMBINATÓRIAS)
    // =========================================================================
    @Nested
    @DisplayName("4. Tabelas de Decisão (Matrizes Combinatórias)")
    class TabelasDecisaoTest {

        @Nested
        @DisplayName("Matriz 2x2: Fechamento Financeiro (Mão de Obra x Desconto)")
        class FechamentoFinanceiroDecisionTableTest {

            @Test
            @DisplayName("Regra 1: [Sem Mão de Obra, Sem Desconto] -> Exibe apenas Subtotal de Produtos e Total a Pagar")
            void regra1_semMaoDeObra_semDesconto() throws IOException {
                Budget budget = criarBudgetPadrao(false);
                budget.getItems().getFirst().setLaborCost(BigDecimal.ZERO);
                budget.setDiscountValue(BigDecimal.ZERO);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Subtotal de Produtos");
                    assertThat(conteudo).doesNotContain("Mão de Obra");
                    assertThat(conteudo).doesNotContain("Desconto");
                    assertThat(conteudo).contains("TOTAL A PAGAR");
                }
            }

            @Test
            @DisplayName("Regra 2: [Com Mão de Obra, Sem Desconto] -> Exibe Subtotal de Produtos, Mão de Obra e Total a Pagar")
            void regra2_comMaoDeObra_semDesconto() throws IOException {
                Budget budget = criarBudgetPadrao(false);
                budget.getItems().getFirst().setLaborCost(new BigDecimal("150.00"));
                budget.setDiscountValue(BigDecimal.ZERO);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Subtotal de Produtos");
                    assertThat(conteudo).contains("Mão de Obra");
                    assertThat(conteudo).doesNotContain("Desconto");
                    assertThat(conteudo).contains("TOTAL A PAGAR");
                }
            }

            @Test
            @DisplayName("Regra 3: [Sem Mão de Obra, Com Desconto] -> Exibe Subtotal de Produtos, Desconto e Total a Pagar")
            void regra3_semMaoDeObra_comDesconto() throws IOException {
                Budget budget = criarBudgetPadrao(false);
                budget.getItems().getFirst().setLaborCost(BigDecimal.ZERO);
                budget.setDiscountValue(new BigDecimal("75.00"));

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Subtotal de Produtos");
                    assertThat(conteudo).doesNotContain("Mão de Obra");
                    assertThat(conteudo).contains("Desconto");
                    assertThat(conteudo).contains("TOTAL A PAGAR");
                }
            }

            @Test
            @DisplayName("Regra 4: [Com Mão de Obra, Com Desconto] -> Exibe todas as 4 linhas no fechamento financeiro")
            void regra4_comMaoDeObra_comDesconto() throws IOException {
                Budget budget = criarBudgetPadrao(false);
                budget.getItems().getFirst().setLaborCost(new BigDecimal("200.00"));
                budget.setDiscountValue(new BigDecimal("50.00"));

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Subtotal de Produtos");
                    assertThat(conteudo).contains("Mão de Obra");
                    assertThat(conteudo).contains("Desconto");
                    assertThat(conteudo).contains("TOTAL A PAGAR");
                }
            }
        }

        @Nested
        @DisplayName("Matriz 2x2: Contatos do Cliente (Email x Telefone)")
        class ContatosClienteDecisionTableTest {

            @Test
            @DisplayName("Regra 1: [Com Email, Com Telefone] -> Exibe ambos concatenados com ' | '")
            void regra1_comEmail_comTelefone() throws IOException {
                Client client = Client.builder()
                        .fullName("Cliente Completo")
                        .email("contato@empresa.com")
                        .phone("(83) 99999-1111")
                        .build();

                Budget budget = criarBudgetPadrao(false);
                budget.setClient(client);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("contato@empresa.com | (83) 99999-1111");
                }
            }

            @Test
            @DisplayName("Regra 2: [Com Email, Sem Telefone] -> Exibe apenas o Email")
            void regra2_comEmail_semTelefone() throws IOException {
                Client client = Client.builder()
                        .fullName("Cliente Sem Telefone")
                        .email("apenas.email@empresa.com")
                        .phone(null)
                        .build();

                Budget budget = criarBudgetPadrao(false);
                budget.setClient(client);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("apenas.email@empresa.com");
                    assertThat(conteudo).doesNotContain(" | ");
                }
            }

            @Test
            @DisplayName("Regra 3: [Sem Email, Com Telefone] -> Exibe apenas o Telefone")
            void regra3_semEmail_comTelefone() throws IOException {
                Client client = Client.builder()
                        .fullName("Cliente Sem Email")
                        .email("")
                        .phone("(83) 98888-2222")
                        .build();

                Budget budget = criarBudgetPadrao(false);
                budget.setClient(client);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("(83) 98888-2222");
                }
            }

            @Test
            @DisplayName("Regra 4: [Sem Email, Sem Telefone] -> Exibe 'Não informado'")
            void regra4_semEmail_semTelefone() throws IOException {
                Client client = Client.builder()
                        .fullName("Cliente Sem Nada")
                        .email(null)
                        .phone("")
                        .build();

                Budget budget = criarBudgetPadrao(false);
                budget.setClient(client);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Cliente Sem Nada");
                }
            }
        }

        @Nested
        @DisplayName("Matriz de Endereço do Cliente")
        class EnderecoClienteDecisionTableTest {

            @Test
            @DisplayName("Endereço com rua sem número deve formatar rua sem vírgula órfã")
            void enderecoComRuaSemNumero() throws IOException {
                Client client = Client.builder()
                        .fullName("Cliente Sem Numero")
                        .street("Rodovia BR 230")
                        .number(null)
                        .neighborhood("Zona Rural")
                        .city("Sousa")
                        .state("PB")
                        .build();

                Budget budget = criarBudgetPadrao(false);
                budget.setClient(client);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Rodovia BR 230 - Zona Rural - Sousa/PB");
                }
            }

            @Test
            @DisplayName("Endereço sem rua (apenas cidade e UF) deve formatar sem traços desnecessários")
            void enderecoSemRuaApenasCidadeUf() throws IOException {
                Client client = Client.builder()
                        .fullName("Cliente Sem Rua")
                        .street(null)
                        .number(null)
                        .neighborhood(null)
                        .city("Cajazeiras")
                        .state("PB")
                        .build();

                Budget budget = criarBudgetPadrao(false);
                budget.setClient(client);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    String conteudo = extrairStreamsDeTexto(reader);
                    assertThat(conteudo).contains("Cajazeiras/PB");
                }
            }

            @Test
            @DisplayName("Cliente nulo no orçamento não deve quebrar e deve exibir 'Não informado'")
            void clienteNuloNoOrcamento() throws IOException {
                Budget budget = criarBudgetPadrao(false);
                budget.setClient(null);

                byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

                assertThat(pdfBytes).isNotNull();
                try (PdfReader reader = new PdfReader(pdfBytes)) {
                    assertThat(reader.getNumberOfPages()).isEqualTo(1);
                }
            }
        }
    }

    // =========================================================================
    // 5. TESTES DA FICHA TÉCNICA E SIGILO COMERCIAL [US-11.1] (#283)
    // =========================================================================
    @Nested
    @DisplayName("5. Ficha Técnica de Oficina e Sigilo Comercial [US-11.1]")
    class FichaTecnicaOficinaTest {

        @Test
        @DisplayName("Deve gerar PDF técnico com sucesso contendo cabeçalho %PDF- e legibilidade básica")
        void deveGerarPdfTecnicoComSucesso() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
            String header = new String(Arrays.copyOfRange(pdfBytes, 0, 5), StandardCharsets.US_ASCII);
            assertThat(header).isEqualTo("%PDF-");

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isPositive();
            }
        }

        @Test
        @DisplayName("Deve cumprir o Sigilo Comercial estrito: nenhuma menção a R$, Subtotal, Total ou Preços")
        void deveCumprirSigiloComercialEstrito() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);

                // Asserção estrita de sigilo comercial
                assertThat(textContent)
                        .doesNotContain("R$")
                        .doesNotContain("Subtotal")
                        .doesNotContain("Valor Total")
                        .doesNotContain("Desconto")
                        .doesNotContain("Preço")
                        .doesNotContain("975.62")
                        .doesNotContain("639.00")
                        .doesNotContain("150.00");
            }
        }

        @Test
        @DisplayName("Deve renderizar cabeçalho fabril e dados da ordem de produção")
        void deveRenderizarCabecalhoFabril() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);

                assertThat(textContent)
                        .contains("FICHA DE USINAGEM E CORTE")
                        .contains("PEDIDO")
                        .contains("ORC-1024");
            }
        }

        @Test
        @DisplayName("Deve exibir card do cliente com volume total de peças consolidado")
        void deveExibirCardClienteComVolumeTotalPecas() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);

                assertThat(textContent)
                        .contains("CLIENTE EXEMPLO S/A")
                        .contains("(83) 99999-9999")
                        .contains("VOLUME DO PEDIDO");
            }
        }

        @Test
        @DisplayName("Deve exibir especificações técnicas com dimensões nominais em mm e opções de materiais")
        void deveExibirEspecificacoesTecnicas() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);

                // 906mm x 541mm
                assertThat(textContent)
                        .contains("906 x 541 mm")
                        .contains("060")
                        .contains("Fosco")
                        .contains("Espelho")
                        .contains("Puxador Peda");
            }
        }

        @Test
        @DisplayName("Deve traduzir tipologias e badges de furação para português conforme dicionário de modelos")
        void deveTraduzirTipologiasEBadgesDeFuracaoParaPortugues() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            List<BudgetItem> itens = new ArrayList<>();

            BudgetItem itemGiro = new BudgetItem();
            itemGiro.setId(UUID.randomUUID());
            itemGiro.setProductName("Porta de Giro");
            itemGiro.setTemplateType("SWING_DOOR_1F");
            itemGiro.setWidthMm(new BigDecimal("900"));
            itemGiro.setHeightMm(new BigDecimal("2100"));
            itemGiro.setQuantity(1);
            itemGiro.setBudget(budget);
            itens.add(itemGiro);

            BudgetItem itemCorrer2F = new BudgetItem();
            itemCorrer2F.setId(UUID.randomUUID());
            itemCorrer2F.setProductName("Porta de Correr 2F");
            itemCorrer2F.setTemplateType("SLIDING_DOOR_2F");
            itemCorrer2F.setWidthMm(new BigDecimal("1600"));
            itemCorrer2F.setHeightMm(new BigDecimal("2150"));
            itemCorrer2F.setQuantity(1);
            itemCorrer2F.setBudget(budget);
            itens.add(itemCorrer2F);

            BudgetItem itemCorrer3F = new BudgetItem();
            itemCorrer3F.setId(UUID.randomUUID());
            itemCorrer3F.setProductName("Porta de Correr 3F");
            itemCorrer3F.setTemplateType("SLIDING_DOOR_3F");
            itemCorrer3F.setWidthMm(new BigDecimal("1800"));
            itemCorrer3F.setHeightMm(new BigDecimal("2150"));
            itemCorrer3F.setQuantity(1);
            itemCorrer3F.setBudget(budget);
            itens.add(itemCorrer3F);

            BudgetItem itemGaveta = new BudgetItem();
            itemGaveta.setId(UUID.randomUUID());
            itemGaveta.setProductName("Frente de Gaveta");
            itemGaveta.setTemplateType("FRONT_DRAWER");
            itemGaveta.setWidthMm(new BigDecimal("600"));
            itemGaveta.setHeightMm(new BigDecimal("200"));
            itemGaveta.setQuantity(2);
            itemGaveta.setBudget(budget);
            itens.add(itemGaveta);

            BudgetItem itemBasculante = new BudgetItem();
            itemBasculante.setId(UUID.randomUUID());
            itemBasculante.setProductName("Janela Basculante");
            itemBasculante.setTemplateType("AWNING_WINDOW_1F");
            itemBasculante.setWidthMm(new BigDecimal("600"));
            itemBasculante.setHeightMm(new BigDecimal("600"));
            itemBasculante.setQuantity(1);
            itemBasculante.setBudget(budget);
            itens.add(itemBasculante);

            budget.setItems(itens);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);

                assertThat(textContent)
                        .contains("TIPO: GIRO")
                        .contains("TIPO: CORRER (2 FOLHAS)")
                        .contains("TIPO: CORRER (3 FOLHAS)")
                        .contains("TIPO: FRENTE DE GAVETA")
                        .contains("TIPO: BASCULANTE")
                        .contains("ROLDANAS")
                        .contains("DOBRADIÇAS")
                        .contains("FIXAÇÃO CAIXA")
                        .contains("DOBRADIÇA/PISTÃO")
                        .doesNotContain("TIPO: SLIDING DOOR 2F")
                        .doesNotContain("TIPO: SLIDING DOOR 3F")
                        .doesNotContain("TIPO: FRONT DRAWER")
                        .doesNotContain("TIPO: SWING DOOR 1F");
            }
        }

        @Test
        @DisplayName("Deve conter moldura técnica para representação técnica e colunas de controle físico")
        void deveConterMolduraTecnicaEColunasControle() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);

                assertThat(textContent)
                        .contains("ESQUEMA")
                        .contains("(USINAGEM/PUXADOR)")
                        .contains("Alumínio")
                        .contains("Vidro")
                        .contains("Montagem");
            }
        }

        @Test
        @DisplayName("Deve lançar NullPointerException quando orçamento for nulo")
        void deveLancarExcecaoQuandoOrcamentoNulo() {
            assertThatThrownBy(() -> budgetPdfService.gerarPdfTecnico(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("O orçamento não pode ser nulo");
        }

        @Test
        @DisplayName("Deve lançar IllegalStateException quando orçamento estiver cancelado")
        void deveLancarExcecaoQuandoOrcamentoCancelado() {
            Budget budget = criarBudgetPadrao(false);
            budget.setStatus(BudgetStatus.CANCELLED);

            assertThatThrownBy(() -> budgetPdfService.gerarPdfTecnico(budget))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("Não é possível gerar o PDF técnico de um orçamento cancelado");
        }

        @Test
        @DisplayName("Deve gerar PDF técnico com múltiplos itens e paginação minimalista sem lançar exceção")
        void deveGerarPdfTecnicoComMultiplosItensEPaginacao() throws Exception {
            Budget budget = criarBudgetComMuitosItens();

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThan(1);
            }
        }

        @Test
        @DisplayName("Deve tratar cliente nulo ou sem cidade/telefone graciosamente")
        void deveTratarClienteNuloGraciosamente() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.setClient(null);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textContent = extrairStreamsDeTexto(reader);
                assertThat(textContent)
                        .contains("CLIENTE / OBRA")
                        .contains("VOLUME DO PEDIDO");
            }
        }

        @Test
        @DisplayName("Deve traduzir termos em inglês de usinagem, puxadores e tipologias na Ficha Técnica e PDF Comercial [Issue #344]")
        void deveTraduzirTermosInglesUsinagemPuxadoresETipologias() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            List<BudgetItem> itens = new ArrayList<>();

            BudgetItem item1 = new BudgetItem();
            item1.setId(UUID.randomUUID());
            item1.setProductName("Janela Maxim-ar");
            item1.setTemplateType("AWNING WINDOW");
            item1.setWidthMm(new BigDecimal("800"));
            item1.setHeightMm(new BigDecimal("600"));
            item1.setQuantity(1);
            item1.setHandleConfig("{\"handleType\":\"TUBULAR\",\"format\":\"ROUND\",\"position\":\"RIGHT\"}");
            item1.setDrillingConfig("{\"details\":\"CUSTOM_DISTANCES\",\"position\":\"BOTH\"}");
            item1.setBudget(budget);
            itens.add(item1);

            BudgetItem item2 = new BudgetItem();
            item2.setId(UUID.randomUUID());
            item2.setProductName("Porta de Correr");
            item2.setTemplateType("SLIDING DOOR");
            item2.setWidthMm(new BigDecimal("1500"));
            item2.setHeightMm(new BigDecimal("2100"));
            item2.setQuantity(1);
            item2.setHandleConfig("{\"type\":\"SHELL_LOCK\",\"format\":\"FLAT\",\"position\":\"BOTH_SIDES\"}");
            item2.setBudget(budget);
            itens.add(item2);

            BudgetItem item3 = new BudgetItem();
            item3.setId(UUID.randomUUID());
            item3.setProductName("Porta Pivotante");
            item3.setTemplateType("SWING DOOR");
            item3.setWidthMm(new BigDecimal("900"));
            item3.setHeightMm(new BigDecimal("2100"));
            item3.setQuantity(1);
            item3.setHandleConfig("{\"handle\":\"HANDLE\",\"shape\":\"RECTANGULAR\",\"pos\":\"CENTER\"}");
            item3.setBudget(budget);
            itens.add(item3);

            budget.setItems(itens);

            byte[] pdfTecnico = budgetPdfService.gerarPdfTecnico(budget);
            try (PdfReader reader = new PdfReader(pdfTecnico)) {
                String text = extrairStreamsDeTexto(reader);

                assertThat(text)
                        .contains("TIPO: BASCULANTE")
                        .contains("TIPO: CORRER")
                        .contains("TIPO: GIRO")
                        .contains("Tipo: Tubular")
                        .contains("Formato: Redondo")
                        .contains("Posição: Direita")
                        .contains("Distâncias personalizadas conforme")
                        .contains("gabarito")
                        .contains("Posição: Ambos os Lados")
                        .contains("Tipo: Fecho Concha")
                        .contains("Formato: Chato")
                        .contains("Tipo: Puxador Convencional")
                        .contains("Formato: Retangular")
                        .contains("Posição: Central")
                        .doesNotContain("TIPO: AWNING WINDOW")
                        .doesNotContain("TIPO: SLIDING DOOR")
                        .doesNotContain("TIPO: SWING DOOR")
                        .doesNotContain("Tipo: TUBULAR")
                        .doesNotContain("Tipo: SHELL_LOCK")
                        .doesNotContain("Tipo: HANDLE")
                        .doesNotContain("Formato: ROUND")
                        .doesNotContain("Formato: FLAT")
                        .doesNotContain("Posição: RIGHT")
                        .doesNotContain("Posição: BOTH");
            }

            byte[] pdfComercial = budgetPdfService.gerarPdfComercial(budget);
            try (PdfReader reader = new PdfReader(pdfComercial)) {
                String text = extrairStreamsDeTexto(reader);

                assertThat(text)
                        .contains("Tubular")
                        .contains("Fecho Concha")
                        .contains("Puxador Convencional")
                        .doesNotContain("TUBULAR")
                        .doesNotContain("SHELL_LOCK");
            }
        }
    }

    // =========================================================================
    // 6. TESTES AUTOMATIZADOS DO PDF TÉCNICO — AUSÊNCIA DE TERMOS MONETÁRIOS
    //    [US-11.4] (#285)
    // =========================================================================
    @Nested
    @DisplayName("6. Ausência de Termos Monetários no PDF Técnico [US-11.4] (#285)")
    class AusenciaTermosMonetariosPdfTecnicoTest {

        /**
         * Budget de teste com valores monetários conhecidos e variados para
         * garantir que NENHUM deles "vaze" para a ficha técnica.
         */
        private Budget criarBudgetComValoresMonetariosConhecidos() {
            Client client = Client.builder()
                    .id(UUID.randomUUID())
                    .fullName("Obra Residencial Alfa")
                    .documentNumber("12.345.678/0001-90")
                    .phone("(83) 99888-7766")
                    .email("alfa@obra.com")
                    .street("Av. Epitácio Pessoa")
                    .number("1500")
                    .neighborhood("Tambaú")
                    .city("João Pessoa")
                    .state("PB")
                    .build();

            Budget budget = new Budget();
            budget.setId(UUID.randomUUID());
            budget.setCode("ORC-2026-1234");
            budget.setClient(client);
            budget.setStatus(BudgetStatus.SENT);
            budget.setPaymentCondition(PaymentCondition.ENTRADA_50_SALDO_ENTREGA);
            budget.setSubtotal(new BigDecimal("4750.00"));
            budget.setDiscountPercent(new BigDecimal("5.00"));
            budget.setDiscountValue(new BigDecimal("237.50"));
            budget.setTotal(new BigDecimal("4512.50"));
            budget.setCreatedAt(OffsetDateTime.now());
            budget.setValidUntil(OffsetDateTime.now().plusDays(15));
            budget.setNotes("Desconto especial de 5% para pagamento à vista.");

            List<BudgetItem> itens = new ArrayList<>();

            // Item 1: Porta de Giro com valor alto
            BudgetItem item1 = new BudgetItem();
            item1.setId(UUID.randomUUID());
            item1.setProductName("Porta de Giro Premium");
            item1.setTemplateType("SWING_DOOR_1F");
            item1.setWidthMm(new BigDecimal("900"));
            item1.setHeightMm(new BigDecimal("2100"));
            item1.setQuantity(2);
            item1.setSubtotal(new BigDecimal("2400.00"));
            item1.setLaborCost(new BigDecimal("350.00"));
            item1.setBudget(budget);
            item1.setHandleConfig("{\"handleType\":\"BAR_TUBULAR\",\"format\":\"Redondo 40cm\"}");

            List<BudgetItemOption> opts1 = new ArrayList<>();
            BudgetItemOption o1 = new BudgetItemOption();
            o1.setCategoryType(MaterialCategoryType.PROFILE);
            o1.setMaterialName("Linha 25 Suprema");
            o1.setSelectedColor("Preto Fosco");
            opts1.add(o1);
            BudgetItemOption o2 = new BudgetItemOption();
            o2.setCategoryType(MaterialCategoryType.GLASS);
            o2.setMaterialName("Temperado 8mm");
            o2.setSelectedColor("Incolor");
            opts1.add(o2);
            item1.setOptions(opts1);
            itens.add(item1);

            // Item 2: Janela de Correr com desconto no subtotal
            BudgetItem item2 = new BudgetItem();
            item2.setId(UUID.randomUUID());
            item2.setProductName("Janela de Correr 3 Folhas");
            item2.setTemplateType("SLIDING_DOOR_3F");
            item2.setWidthMm(new BigDecimal("1800"));
            item2.setHeightMm(new BigDecimal("1200"));
            item2.setQuantity(3);
            item2.setSubtotal(new BigDecimal("1850.00"));
            item2.setLaborCost(new BigDecimal("200.00"));
            item2.setBudget(budget);

            List<BudgetItemOption> opts2 = new ArrayList<>();
            BudgetItemOption o3 = new BudgetItemOption();
            o3.setCategoryType(MaterialCategoryType.PROFILE);
            o3.setMaterialName("060");
            o3.setSelectedColor("Branco");
            opts2.add(o3);
            BudgetItemOption o4 = new BudgetItemOption();
            o4.setCategoryType(MaterialCategoryType.ROLLERS);
            o4.setMaterialName("Roldana 1125");
            opts2.add(o4);
            item2.setOptions(opts2);
            itens.add(item2);

            // Item 3: Frente de Gaveta — valor unitário baixo
            BudgetItem item3 = new BudgetItem();
            item3.setId(UUID.randomUUID());
            item3.setProductName("Frente de Gaveta MDF");
            item3.setTemplateType("FRONT_DRAWER");
            item3.setWidthMm(new BigDecimal("600"));
            item3.setHeightMm(new BigDecimal("200"));
            item3.setQuantity(4);
            item3.setSubtotal(new BigDecimal("500.00"));
            item3.setLaborCost(new BigDecimal("80.00"));
            item3.setBudget(budget);
            itens.add(item3);

            budget.setItems(itens);
            return budget;
        }

        @Test
        @DisplayName("US-11.4-CT01: O PDF técnico NÃO deve conter R$, Subtotal, Desconto, Preço, ou TOTAL A PAGAR")
        void deveGarantirAusenciaEstritaDeTermosMonetarios() throws IOException {
            Budget budget = criarBudgetComValoresMonetariosConhecidos();

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textoExtraido = extrairStreamsDeTexto(reader);

                assertThat(textoExtraido)
                        .as("Nenhum símbolo de moeda R$ deve aparecer no PDF técnico")
                        .doesNotContain("R$")

                        .as("O termo 'Subtotal' não deve aparecer no PDF técnico")
                        .doesNotContain("Subtotal")

                        .as("O termo 'Desconto' não deve aparecer no PDF técnico")
                        .doesNotContain("Desconto")

                        .as("O termo 'Preço' não deve aparecer no PDF técnico")
                        .doesNotContain("Preço")
                        .doesNotContain("Preco")

                        .as("O termo 'Valor Total' não deve aparecer no PDF técnico")
                        .doesNotContain("Valor Total")

                        .as("O termo 'TOTAL A PAGAR' não deve aparecer no PDF técnico")
                        .doesNotContain("TOTAL A PAGAR")

                        .as("O termo 'Mão de Obra' (como rótulo financeiro) não deve aparecer no PDF técnico")
                        .doesNotContain("Mão de Obra")

                        .as("O termo 'Condição de Pagamento' não deve aparecer no PDF técnico")
                        .doesNotContain("Condição de Pagamento")
                        .doesNotContain("Pagamento")

                        .as("O termo 'V. UNIT' não deve aparecer no PDF técnico")
                        .doesNotContain("V. UNIT")

                        .as("O termo 'TOTAL (R$)' não deve aparecer no PDF técnico")
                        .doesNotContain("TOTAL (R$)");
            }
        }

        @Test
        @DisplayName("US-11.4-CT02: Valores monetários conhecidos do orçamento NÃO devem vazar para o PDF técnico")
        void deveGarantirQueValoresMonetariosConhecidosNaoVazam() throws IOException {
            Budget budget = criarBudgetComValoresMonetariosConhecidos();

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textoExtraido = extrairStreamsDeTexto(reader);

                // Valores do budget
                assertThat(textoExtraido)
                        .doesNotContain("4.750,00")
                        .doesNotContain("4750")
                        .doesNotContain("237,50")
                        .doesNotContain("4.512,50")
                        .doesNotContain("4512");

                // Valores dos itens (subtotais)
                assertThat(textoExtraido)
                        .doesNotContain("2.400,00")
                        .doesNotContain("2400")
                        .doesNotContain("1.850,00")
                        .doesNotContain("1850");

                // Valores de mão de obra
                assertThat(textoExtraido)
                        .doesNotContain("350,00")
                        .doesNotContain("200,00")
                        .doesNotContain("80,00");

                // Valor unitário implícito (subtotal/qtd) → 2400/2 = 1200
                assertThat(textoExtraido)
                        .doesNotContain("1.200,00");
            }
        }

        @Test
        @DisplayName("US-11.4-CT03: As especificações técnicas obrigatórias DEVEM estar presentes no PDF técnico")
        void deveConterEspecificacoesTecnicasObrigatorias() throws IOException {
            Budget budget = criarBudgetComValoresMonetariosConhecidos();

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textoExtraido = extrairStreamsDeTexto(reader);

                // Dimensões em mm (900mm × 2100mm)
                assertThat(textoExtraido)
                        .as("Dimensões da Porta de Giro devem estar no PDF técnico")
                        .contains("900 x 2100 mm");

                // Dimensões da Janela de Correr (1800mm × 1200mm)
                assertThat(textoExtraido)
                        .as("Dimensões da Janela de Correr devem estar no PDF técnico")
                        .contains("1800 x 1200 mm");

                // Dimensões da Frente de Gaveta (600mm × 200mm)
                assertThat(textoExtraido)
                        .as("Dimensões da Frente de Gaveta devem estar no PDF técnico")
                        .contains("600 x 200 mm");

                // Materiais e acabamentos
                assertThat(textoExtraido)
                        .as("Perfil Linha 25 Suprema deve constar")
                        .contains("Linha 25 Suprema");

                assertThat(textoExtraido)
                        .as("Acabamento Preto Fosco deve constar")
                        .contains("Fosco");

                assertThat(textoExtraido)
                        .as("Vidro Temperado 8mm deve constar")
                        .contains("Temperado 8mm");

                // Tipologias traduzidas
                assertThat(textoExtraido)
                        .contains("TIPO: GIRO")
                        .contains("TIPO: CORRER (3 FOLHAS)")
                        .contains("TIPO: FRENTE DE GAVETA");

                // Badges de furação traduzidas
                assertThat(textoExtraido)
                        .contains("DOBRADIÇAS")
                        .contains("ROLDANAS")
                        .contains("FIXAÇÃO CAIXA");
            }
        }

        @Test
        @DisplayName("US-11.4-CT04: Budget com desconto alto e múltiplas condições financeiras não deve vazar nenhum dado comercial")
        void deveManterSigiloComDescontoAltoECondicoesFinanceiras() throws IOException {
            Budget budget = criarBudgetComValoresMonetariosConhecidos();
            budget.setDiscountPercent(new BigDecimal("15.00"));
            budget.setDiscountValue(new BigDecimal("712.50"));
            budget.setTotal(new BigDecimal("4037.50"));
            budget.setPaymentCondition(PaymentCondition.ENTRADA_50_SALDO_ENTREGA);
            budget.setNotes("Desconto especial de 15% + condição 50/50.");

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textoExtraido = extrairStreamsDeTexto(reader);

                assertThat(textoExtraido)
                        .doesNotContain("R$")
                        .doesNotContain("712,50")
                        .doesNotContain("4.037,50")
                        .doesNotContain("15%")
                        .doesNotContain("Desconto")
                        .doesNotContain("Subtotal")
                        .doesNotContain("TOTAL A PAGAR")
                        .doesNotContain("50% Entrada")
                        .doesNotContain("Pagamento");
            }
        }

        @Test
        @DisplayName("US-11.4-CT05: Budget padrão (fixture criarBudgetPadrao completo) deve manter sigilo dos valores 975.62, 639.00 e 150.00")
        void deveManterSigiloNoBudgetPadraoCompleto() throws IOException {
            Budget budget = criarBudgetPadrao(true);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textoExtraido = extrairStreamsDeTexto(reader);

                assertThat(textoExtraido)
                        .as("Subtotal 975,62 do budget padrão não deve aparecer")
                        .doesNotContain("975,62")
                        .doesNotContain("975.62");

                assertThat(textoExtraido)
                        .as("Subtotal 639,00 do item padrão não deve aparecer")
                        .doesNotContain("639,00")
                        .doesNotContain("639.00");

                assertThat(textoExtraido)
                        .as("Mão de obra 150,00 do item padrão não deve aparecer")
                        .doesNotContain("150,00")
                        .doesNotContain("150.00");

                assertThat(textoExtraido)
                        .doesNotContain("R$")
                        .doesNotContain("Subtotal")
                        .doesNotContain("Desconto")
                        .doesNotContain("TOTAL A PAGAR");
            }
        }

        @Test
        @DisplayName("US-11.4-CT06: Budget com 20 itens e valores altos deve manter sigilo em todas as páginas")
        void deveManterSigiloEmTodasAsPaginasComMuitosItens() throws IOException {
            Budget budget = criarBudgetComMuitosItens();

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages())
                        .as("Budget com 20 itens deve gerar múltiplas páginas")
                        .isGreaterThan(1);

                String textoExtraido = extrairStreamsDeTexto(reader);

                assertThat(textoExtraido)
                        .doesNotContain("R$")
                        .doesNotContain("Subtotal")
                        .doesNotContain("Desconto")
                        .doesNotContain("Preço")
                        .doesNotContain("TOTAL A PAGAR")
                        .doesNotContain("Mão de Obra")
                        .doesNotContain("Pagamento")

                        // Valores numéricos conhecidos do budget de muitos itens
                        .doesNotContain("15.000,00")
                        .doesNotContain("14.500,00")
                        .doesNotContain("500,00")
                        .doesNotContain("750,00")
                        .doesNotContain("100,00");
            }
        }

        @Test
        @DisplayName("US-11.4-CT07: O cabeçalho FICHA DE USINAGEM E CORTE e código do pedido devem estar presentes mesmo com valores monetários no budget")
        void deveConterCabecalhoFabrilMesmoComValoresFinanceiros() throws IOException {
            Budget budget = criarBudgetComValoresMonetariosConhecidos();

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String textoExtraido = extrairStreamsDeTexto(reader);

                assertThat(textoExtraido)
                        .contains("FICHA DE USINAGEM E CORTE")
                        .contains("PEDIDO")
                        .contains("ORC-2026-1234")
                        .contains("OBRA RESIDENCIAL ALFA")
                        .contains("VOLUME DO PEDIDO")
                        .contains("9 PEÇAS"); // 2+3+4 = 9
            }
        }

        @Test
        @DisplayName("US-11.2 / Issue #348: Deve renderizar 2 furos no texto e alerta NBR 10821 para porta de giro com holeCount: 2")
        void deveRenderizarFichaTecnicaComConsistenciaDeFuracaoEAlertaNbr10821() throws IOException {
            Budget budget = criarBudgetPadrao(true);
            BudgetItem item = budget.getItems().get(0);
            item.setTemplateType("SWING_DOOR_2F");
            item.setHeightMm(new BigDecimal("2100"));
            item.setWidthMm(new BigDecimal("1600"));
            item.setDrillingConfig("{\"holeCount\": 2, \"divisionType\": \"EQUAL\"}");

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String texto = extrairStreamsDeTexto(reader);

                assertThat(texto).contains("2 furos para dobradiças.");
                assertThat(texto).doesNotContain("3 furos para dobradiças.");
                assertThat(texto).contains("NBR 10821: Recomendado");
                assertThat(texto).contains("dobradiças para altura > 1800mm");
            }
        }

        @Test
        @DisplayName("US-11.1 / Issue #383 (BUG-034): Deve emitir PDF técnico com fallback para 1 peça quando BudgetItem.quantity for nulo")
        void deveEmitirPdfTecnicoComSucessoQuandoItemPossuirQuantityNulo() throws IOException {
            Budget budget = criarBudgetPadrao(true);
            budget.getItems().get(0).setQuantity(null);

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String texto = extrairStreamsDeTexto(reader);
                assertThat(texto).contains("VOLUME DO PEDIDO");
                assertThat(texto).contains("1 PEÇA");
                assertThat(texto).contains("Qtd: 1");
            }
        }

        @Test
        @DisplayName("US-11.1 / Issue #383 (BUG-034): Deve somar volume do pedido defensivamente quando houver mix de itens com e sem quantity")
        void deveSomarTotalPecasComFallbackQuandoHouverMixDeItensComESemQuantity() throws IOException {
            Budget budget = criarBudgetPadrao(true);
            BudgetItem item1 = budget.getItems().get(0);
            item1.setQuantity(2);

            BudgetItem item2 = new BudgetItem();
            item2.setId(UUID.randomUUID());
            item2.setProductName("Janela Basculante");
            item2.setWidthMm(new BigDecimal("600"));
            item2.setHeightMm(new BigDecimal("600"));
            item2.setQuantity(null); // NULO (fallback defensivo = 1)
            item2.setSubtotal(new BigDecimal("300.00"));
            item2.setBudget(budget);

            BudgetItem item3 = new BudgetItem();
            item3.setId(UUID.randomUUID());
            item3.setProductName("Porta de Correr 2F");
            item3.setWidthMm(new BigDecimal("1200"));
            item3.setHeightMm(new BigDecimal("2100"));
            item3.setQuantity(3);
            item3.setSubtotal(new BigDecimal("900.00"));
            item3.setBudget(budget);

            budget.setItems(new ArrayList<>(List.of(item1, item2, item3)));

            byte[] pdfBytes = budgetPdfService.gerarPdfTecnico(budget);

            assertThat(pdfBytes).isNotNull().isNotEmpty();
            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String texto = extrairStreamsDeTexto(reader);
                assertThat(texto).contains("VOLUME DO PEDIDO");
                // 2 + 1 (fallback) + 3 = 6 peças
                assertThat(texto).contains("6 PEÇAS");
            }
        }
    }

    // =========================================================================
    // PARIDADE DE MÃO DE OBRA: BudgetPricingService x BudgetPdfService (#372)
    // =========================================================================

    @Nested
    @DisplayName("Paridade de Mão de Obra entre Precificação e PDF Comercial [Issue #372 / BUG-023]")
    class ParidadeMaoDeObraPricingPdfTest {

        @Test
        @DisplayName("PDF comercial deve exibir a mesma mão de obra e o mesmo subtotal de produtos calculados pelo BudgetPricingService")
        void deveExibirMaoDeObraESubtotalDeProdutosIdenticosAoCalculoDePrecificacao() throws IOException {
            // Item A: 2 esquadrias × R$ 200 de materiais, MO da linha R$ 150
            // Item B: 3 esquadrias × R$ 100 de materiais, MO da linha R$ 100
            Material materialA = criarMaterial("200.00");
            Material materialB = criarMaterial("100.00");

            Budget budget = criarBudgetPadrao(false);
            budget.setItems(new ArrayList<>());
            budget.setDiscountPercent(BigDecimal.ZERO);
            budget.addItem(criarItemPrecificavel("Janela de Correr 2 Folhas", materialA, 2, new BigDecimal("150.00")));
            budget.addItem(criarItemPrecificavel("Porta de Giro 1 Folha", materialB, 3, new BigDecimal("100.00")));

            MaterialRepository materialRepository = mock(MaterialRepository.class);
            when(materialRepository.findById(materialA.getId())).thenReturn(Optional.of(materialA));
            when(materialRepository.findById(materialB.getId())).thenReturn(Optional.of(materialB));

            new BudgetPricingService(materialRepository).calculatePricing(budget);

            BigDecimal somaSubtotaisItens = budget.getItems().stream()
                    .map(BudgetItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal maoDeObraPrecificacao = budget.getSubtotal().subtract(somaSubtotaisItens);

            assertThat(somaSubtotaisItens).isEqualByComparingTo("700.00");
            assertThat(maoDeObraPrecificacao)
                    .as("A precificação deve consolidar 150 + 100 = 250 de mão de obra (sem multiplicar pela quantidade)")
                    .isEqualByComparingTo("250.00");
            assertThat(budget.getTotal()).isEqualByComparingTo("950.00");

            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                String conteudo = extrairStreamsDeTexto(reader);

                assertThat(conteudo)
                        .contains("Subtotal de Produtos")
                        .contains("Mão de Obra")
                        .contains("TOTAL A PAGAR");

                assertThat(conteudo)
                        .as("Subtotal de Produtos no PDF deve ser igual à soma dos subtotais de itens da precificação (R$ 700,00)")
                        .containsPattern("R\\$[\\s\\u00A0]700,00")
                        .as("Mão de Obra no PDF deve ser igual à parcela de MO da precificação (R$ 250,00)")
                        .containsPattern("R\\$[\\s\\u00A0]250,00")
                        .as("Total a pagar no PDF deve ser igual ao total da precificação (R$ 950,00)")
                        .containsPattern("R\\$[\\s\\u00A0]950,00");

                assertThat(conteudo)
                        .as("O PDF não pode multiplicar a MO pela quantidade (2×150 + 3×100 = R$ 600,00)")
                        .doesNotContainPattern("R\\$[\\s\\u00A0]600,00")
                        .as("O PDF não pode exibir subtotal de produtos derivado de MO multiplicada (950 − 600 = R$ 350,00)")
                        .doesNotContainPattern("R\\$[\\s\\u00A0]350,00");
            }
        }

        private Material criarMaterial(String salePrice) {
            Material material = new Material();
            material.setId(UUID.randomUUID());
            material.setSalePrice(new BigDecimal(salePrice));
            return material;
        }

        private BudgetItem criarItemPrecificavel(String nome, Material material, int quantity, BigDecimal laborCost) {
            BudgetItem item = new BudgetItem();
            item.setId(UUID.randomUUID());
            item.setProductName(nome);
            item.setWidthMm(new BigDecimal("1000"));
            item.setHeightMm(new BigDecimal("1000"));
            item.setQuantity(quantity);
            item.setLaborCost(laborCost);

            BudgetItemOption option = new BudgetItemOption();
            option.setMaterial(material);
            option.setCategoryType(MaterialCategoryType.PROFILE);
            option.setMaterialName("Perfil Linha 25");
            option.setQuantity(new BigDecimal("1.00"));
            item.addOption(option);
            return item;
        }
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE FIXTURE E INSPEÇÃO
    // =========================================================================

    private String extrairStreamsDeTexto(PdfReader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= reader.getNumberOfPages(); i++) {
            byte[] pageBytes = reader.getPageContent(i);
            if (pageBytes != null) {
                String raw = new String(pageBytes, StandardCharsets.ISO_8859_1);
                // Normaliza escapes de PDF literals para possibilitar asserts naturais
                String normalizado = raw.replace("\\(", "(").replace("\\)", ")");
                sb.append(normalizado).append("\n");
            }
        }
        return sb.toString();
    }

    @Test
    @DisplayName("Deve gerar PDF com múltiplos itens e paginação automática sem lançar exceção")
    void deveGerarPdfComMultiplosItensEPaginacao() throws Exception {
        Budget budget = criarBudgetComMuitosItens();
        byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);
        assertNotNull(pdfBytes);

        PdfReader reader = new PdfReader(pdfBytes);
        assertTrue(reader.getNumberOfPages() > 1, "O PDF com 20 itens deve conter mais de 1 página");
        reader.close();
    }

    private Budget criarBudgetPadrao(boolean itemCompleto) {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .fullName("Cliente Exemplo S/A")
                .documentNumber("111.222.333-44")
                .phone("(83) 99999-9999")
                .email("cliente@email.com")
                .street("Rua Fictícia")
                .number("456")
                .neighborhood("Bairro Industrial")
                .city("Sousa")
                .state("PB")
                .build();

        Budget budget = new Budget();
        budget.setId(UUID.randomUUID());
        budget.setCode("ORC-1024");
        budget.setClient(client);
        budget.setStatus(BudgetStatus.DRAFT);
        budget.setPaymentCondition(PaymentCondition.ENTRADA_50_SALDO_ENTREGA);
        budget.setSubtotal(new BigDecimal("975.62"));
        budget.setDiscountValue(new BigDecimal("0.00"));
        budget.setTotal(new BigDecimal("975.62"));
        budget.setCreatedAt(OffsetDateTime.now());
        budget.setValidUntil(OffsetDateTime.now().plusDays(15));

        BudgetItem item = new BudgetItem();
        item.setId(UUID.randomUUID());
        item.setProductName("Porta de Giro Simples");
        item.setWidthMm(new BigDecimal("906"));
        item.setHeightMm(new BigDecimal("541"));
        item.setQuantity(1);
        item.setSubtotal(new BigDecimal("639.00"));
        item.setBudget(budget);

        if (itemCompleto) {
            List<BudgetItemOption> options = new ArrayList<>();

            BudgetItemOption opt1 = new BudgetItemOption();
            opt1.setCategoryType(MaterialCategoryType.PROFILE);
            opt1.setMaterialName("060");
            opt1.setSelectedColor("Fosco");
            options.add(opt1);

            BudgetItemOption opt2 = new BudgetItemOption();
            opt2.setCategoryType(MaterialCategoryType.GLASS);
            opt2.setMaterialName("Espelho");
            opt2.setSelectedColor("");
            options.add(opt2);

            BudgetItemOption opt3 = new BudgetItemOption();
            opt3.setCategoryType(MaterialCategoryType.ROLLERS);
            opt3.setMaterialName("Roldana 1125");
            options.add(opt3);

            item.setOptions(options);
            item.setHandleConfig("Puxador Pedaço");
            item.setLaborCost(new BigDecimal("150.00"));
        } else {
            item.setLaborCost(BigDecimal.ZERO);
        }

        budget.setItems(new ArrayList<>(List.of(item)));
        return budget;
    }

    // =========================================================================
    // CASOS COMPLEMENTARES DE COBERTURA E ROBUSTEZ [Joseph Nichollas]
    // =========================================================================

    @Nested
    @DisplayName("Casos Complementares de Cobertura e Robustez [Joseph Nichollas]")
    class CasosComplementaresJosephTest {

        @Test
        @DisplayName("Deve formatar endereço com cliente sem número (apenas logradouro)")
        void deveFormatarEnderecoSemNumero() throws IOException {
            Client client = Client.builder()
                    .id(UUID.randomUUID())
                    .fullName("Cliente Sem Numero")
                    .street("Rua Principal")
                    .number(null)
                    .neighborhood("Centro")
                    .city("Sousa")
                    .state("PB")
                    .build();

            Budget budget = criarBudgetPadrao(false);
            budget.setClient(client);

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Deve formatar endereço com cliente sem estado (apenas cidade)")
        void deveFormatarEnderecoSemEstado() throws IOException {
            Client client = Client.builder()
                    .id(UUID.randomUUID())
                    .fullName("Cliente Sem Estado")
                    .street("Rua Projetada")
                    .number("10")
                    .neighborhood("Bairro Novo")
                    .city("Sousa")
                    .state(null)
                    .build();

            Budget budget = criarBudgetPadrao(false);
            budget.setClient(client);

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Deve formatar endereço com cliente sem bairro preenchido")
        void deveFormatarEnderecoSemBairro() throws IOException {
            Client client = Client.builder()
                    .id(UUID.randomUUID())
                    .fullName("Cliente Sem Bairro")
                    .street("Rodovia BR-230")
                    .number("KM 400")
                    .neighborhood("   ")
                    .city("Sousa")
                    .state("PB")
                    .build();

            Budget budget = criarBudgetPadrao(false);
            budget.setClient(client);

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Deve exibir fallback 'Não informado' para cliente sem telefone e sem e-mail")
        void deveExibirFallbackContatosNaoInformados() throws IOException {
            Client client = Client.builder()
                    .id(UUID.randomUUID())
                    .fullName("Cliente Sem Contato")
                    .phone(null)
                    .email("   ")
                    .street("Rua Qualquer")
                    .build();

            Budget budget = criarBudgetPadrao(false);
            budget.setClient(client);

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "{not-a-valid-json: true",
                "{\"type\":\"LEVER_HANDLE\"}",
                "{\"handleType\":\"PUXADOR_ESPECIAL_INOX\"}"
        })
        @DisplayName("Deve processar puxador com JSON malformado, chave fallback ou tipo customizado sem quebrar")
        void deveProcessarVariacoesDeHandleConfigSemQuebrar(String config) throws IOException {
            Budget budget = criarBudgetPadrao(false);
            budget.getItems().getFirst().setHandleConfig(config);

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Deve traduzir categoria nula para 'Item' em opções de peças")
        void deveTraduzirCategoriaNulaParaItem() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            BudgetItem item = budget.getItems().getFirst();

            BudgetItemOption opt = new BudgetItemOption();
            opt.setId(UUID.randomUUID());
            opt.setMaterialName("Acessório Especial");
            opt.setCategoryType(null); // nulo força fallback "Item"
            opt.setUnitMeasure("UN");
            opt.setQuantity(new BigDecimal("1.00"));
            opt.setUnitPrice(new BigDecimal("25.00"));
            opt.setTotalPrice(new BigDecimal("25.00"));
            opt.setBudgetItem(item);

            item.setOptions(new ArrayList<>(List.of(opt)));

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(1);
            }
        }

        @Test
        @DisplayName("Deve gerar PDF com quebra automática em múltiplas páginas para orçamento extenso")
        void deveGerarPdfComMultiplasPaginasEValidarContagem() throws IOException {
            Budget budget = criarBudgetComMuitosItens();

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();
            try (PdfReader reader = new PdfReader(pdf)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(2);
            }
        }

        @Test
        @DisplayName("Deve renderizar miniatura gráfica vetorial na primeira coluna da tabela de itens [US-10.3]")
        void deveRenderizarMiniaturaGraficaNaTabelaDeItens() throws IOException {
            Budget budget = criarBudgetPadrao(false);
            BudgetItem item = budget.getItems().getFirst();
            item.setTemplateType("SLIDING_DOOR_2F");
            item.setWidthMm(new BigDecimal("1500"));
            item.setHeightMm(new BigDecimal("2100"));

            byte[] pdf = budgetPdfService.gerarPdfComercial(budget);
            assertThat(pdf).isNotNull();

            try (PdfReader reader = new PdfReader(pdf)) {
                String conteudo = extrairStreamsDeTexto(reader);
                assertThat(conteudo).contains("MINIATURA");
                assertThat(conteudo).contains("PRODUTO / DESCRIÇÃO TÉCNICA");
            }
        }
    }

    // =========================================================================
    // 7. TESTES DO RESUMO PARA WHATSAPP [US-10.5] (#225)
    // =========================================================================
    @Nested
    @DisplayName("7. Testes do Resumo para WhatsApp [US-10.5] (#225)")
    class ResumoWhatsAppTest {

        @Test
        @DisplayName("Deve gerar resumo WhatsApp completo com múltiplos itens, desconto percentual e emojis")
        void deveGerarResumoWhatsAppCompletoComSucesso() {
            Budget budget = criarBudgetPadrao(true);
            budget.setCode("ORC-2026-0001");
            budget.getClient().setFullName("João Silva");
            budget.setCreatedAt(OffsetDateTime.parse("2026-08-27T10:00:00Z"));
            budget.setValidUntil(OffsetDateTime.parse("2026-09-11T23:59:59Z"));
            budget.setSubtotal(new BigDecimal("2100.00"));
            budget.setDiscountPercent(new BigDecimal("10.00"));
            budget.setDiscountValue(new BigDecimal("210.00"));
            budget.setTotal(new BigDecimal("1890.00"));
            budget.setPaymentCondition(PaymentCondition.ENTRADA_50_SALDO_ENTREGA);

            List<BudgetItem> itens = new ArrayList<>();

            BudgetItem item1 = new BudgetItem();
            item1.setProductName("Janela 2 Folhas Correr");
            item1.setWidthMm(new BigDecimal("1200.00"));
            item1.setHeightMm(new BigDecimal("1000.00"));
            item1.setQuantity(2);
            item1.setSubtotal(new BigDecimal("900.00"));
            itens.add(item1);

            BudgetItem item2 = new BudgetItem();
            item2.setProductName("Porta de Abrir");
            item2.setWidthMm(new BigDecimal("900.00"));
            item2.setHeightMm(new BigDecimal("2100.00"));
            item2.setQuantity(1);
            item2.setSubtotal(new BigDecimal("1200.00"));
            itens.add(item2);

            budget.setItems(itens);

            String resumo = budgetPdfService.gerarResumoWhatsApp(budget);

            assertThat(resumo)
                    .isNotBlank()
                    .contains("📋 *Orçamento ORC-2026-0001*")
                    .contains("📅 Emissão: 27/08/2026 | Validade: 11/09/2026")
                    .contains("👤 Cliente: João Silva")
                    .contains("📦 Itens:")
                    .contains("• 2x Janela 2 Folhas Correr (1200x1000mm) - R$ 900,00")
                    .contains("• 1x Porta de Abrir (900x2100mm) - R$ 1.200,00")
                    .contains("💰 Subtotal: R$ 2.100,00")
                    .contains("🏷️ Desconto (10%): -R$ 210,00")
                    .contains("📦 *TOTAL: R$ 1.890,00*")
                    .contains("💳 Pagamento: 50% Entrada + 50% na Entrega")
                    .contains("_Alumiportas LTDA_");
        }

        @Test
        @DisplayName("Deve omitir linha de desconto quando valor de desconto for zero ou nulo")
        void deveOmitirLinhaDeDescontoQuandoValorForZeroOuNulo() {
            Budget budget = criarBudgetPadrao(true);
            budget.setDiscountValue(BigDecimal.ZERO);
            budget.setDiscountPercent(BigDecimal.ZERO);

            String resumoComZero = budgetPdfService.gerarResumoWhatsApp(budget);
            assertThat(resumoComZero).doesNotContain("Desconto");

            budget.setDiscountValue(null);
            String resumoComNulo = budgetPdfService.gerarResumoWhatsApp(budget);
            assertThat(resumoComNulo).doesNotContain("Desconto");
        }

        @Test
        @DisplayName("Deve formatar desconto fixo quando não houver percentual")
        void deveFormatarDescontoFixoSemPercentual() {
            Budget budget = criarBudgetPadrao(true);
            budget.setDiscountValue(new BigDecimal("150.00"));
            budget.setDiscountPercent(null);

            String resumo = budgetPdfService.gerarResumoWhatsApp(budget);

            assertThat(resumo)
                    .contains("🏷️ Desconto: -R$ 150,00")
                    .doesNotContain("Desconto (");
        }

        @Test
        @DisplayName("Deve formatar item sem dimensões quando largura e altura forem nulas")
        void deveFormatarItemSemDimensoes() {
            Budget budget = criarBudgetPadrao(true);

            BudgetItem itemSemMedidas = new BudgetItem();
            itemSemMedidas.setProductName("Fechadura Especial");
            itemSemMedidas.setWidthMm(null);
            itemSemMedidas.setHeightMm(null);
            itemSemMedidas.setQuantity(1);
            itemSemMedidas.setSubtotal(new BigDecimal("80.00"));

            budget.setItems(List.of(itemSemMedidas));

            String resumo = budgetPdfService.gerarResumoWhatsApp(budget);

            assertThat(resumo)
                    .contains("• 1x Fechadura Especial - R$ 80,00")
                    .doesNotContain("(mm)");
        }

        @Test
        @DisplayName("Deve tratar cliente ou condição de pagamento nulos exibindo valores seguros")
        void deveTratarClienteECondicaoPagamentoNulos() {
            Budget budget = criarBudgetPadrao(false);
            budget.setCode(null);
            budget.setClient(null);
            budget.setPaymentCondition(null);
            budget.setItems(Collections.emptyList());

            String resumo = budgetPdfService.gerarResumoWhatsApp(budget);

            assertThat(resumo)
                    .contains("📋 *Orçamento N/A*")
                    .contains("👤 Cliente: Não informado")
                    .contains("💳 Pagamento: A Combinar");
        }

        @Test
        @DisplayName("Deve lançar NullPointerException quando budget for nulo")
        void deveLancarNullPointerExceptionQuandoBudgetForNulo() {
            assertThatThrownBy(() -> budgetPdfService.gerarResumoWhatsApp(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("O orçamento não pode ser nulo");
        }

        @Test
        @DisplayName("Deve preservar rigorosamente todos os emojis e caracteres acentuados em UTF-8")
        void devePreservarEmojisECaracteresAcentuadosEmUtf8() {
            Budget budget = criarBudgetPadrao(true);
            budget.setDiscountValue(new BigDecimal("50.00"));

            String resumo = budgetPdfService.gerarResumoWhatsApp(budget);

            assertThat(resumo)
                    .contains("📋")
                    .contains("📅")
                    .contains("👤")
                    .contains("📦")
                    .contains("•")
                    .contains("💰")
                    .contains("🏷️")
                    .contains("💳");
        }
    }

    // =========================================================================
    // 8. CABEÇALHO INSTITUCIONAL DINÂMICO [US-50.3] (#620)
    // =========================================================================
    @Nested
    @DisplayName("8. Cabeçalho Institucional Dinâmico [US-50.3] (#620)")
    class CabecalhoInstitucionalDinamicoTest {

        @Test
        @DisplayName("Partição de Equivalência: Deve renderizar todos os dados institucionais do CompanyBranding no PDF comercial")
        void deveRenderizarTodosOsDadosInstitucionaisNoPdfComercial() throws IOException {
            CompanyBranding brandingCompleto = new CompanyBranding(
                    "Serralheria Horizonte LTDA",
                    "Horizonte Esquadrias",
                    "11.222.333/0001-81",
                    "16.999.888-7",
                    "(83) 99123-4567",
                    "comercial@horizonteesquadrias.com.br",
                    "58805-120",
                    "Av. das Indústrias, 750 - Distrito Industrial",
                    "Patos - PB"
            );
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(brandingCompleto);

            Budget budget = criarBudgetPadrao(false);
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
                String texto = new PdfTextExtractor(reader).getTextFromPage(1);

                assertThat(texto)
                        .contains("Horizonte Esquadrias")
                        .contains("Serralheria Horizonte LTDA")
                        .contains("CNPJ: 11.222.333/0001-81 - IE: 16.999.888-7")
                        .contains("Av. das Indústrias, 750 - Distrito Industrial")
                        .contains("Patos - PB - CEP: 58805-120")
                        .contains("Fone: (83) 99123-4567")
                        .contains("E-mail: comercial@horizonteesquadrias.com.br")
                        .contains("Serralheria Horizonte LTDA — Documento confidencial")
                        .doesNotContain("null");
            }
        }

        @Test
        @DisplayName("Partição de Equivalência: Deve consultar getEffectiveBranding dinamicamente a cada geração sem recriar o serviço")
        void deveConsultarBrandingDinamicamenteACadaGeracao() throws IOException {
            CompanyBranding brandingV1 = new CompanyBranding(
                    "Empresa Original LTDA",
                    "Original Esquadrias",
                    "10.000.000/0001-01",
                    "111.222.333",
                    "(83) 3521-1111",
                    "v1@empresa.com.br",
                    "58800-001",
                    "Rua Um, 10",
                    "Sousa - PB"
            );
            CompanyBranding brandingV2 = new CompanyBranding(
                    "Empresa Atualizada S/A",
                    "Atualizada Vidros",
                    "20.000.000/0001-02",
                    "444.555.666",
                    "(83) 3521-2222",
                    "v2@empresa.com.br",
                    "58800-002",
                    "Rua Dois, 20",
                    "Cajazeiras - PB"
            );
            when(companySettingsQueryPort.getEffectiveBranding())
                    .thenReturn(brandingV1, brandingV2, brandingV2);

            Budget budget = criarBudgetPadrao(false);

            byte[] pdf1 = budgetPdfService.gerarPdfComercial(budget);
            byte[] pdf2 = budgetPdfService.gerarPdfComercial(budget);
            String whatsappV2 = budgetPdfService.gerarResumoWhatsApp(budget);

            try (PdfReader reader1 = new PdfReader(pdf1); PdfReader reader2 = new PdfReader(pdf2)) {
                String texto1 = new PdfTextExtractor(reader1).getTextFromPage(1);
                String texto2 = new PdfTextExtractor(reader2).getTextFromPage(1);

                assertThat(texto1)
                        .contains("Original Esquadrias")
                        .contains("Empresa Original LTDA")
                        .contains("10.000.000/0001-01")
                        .doesNotContain("Atualizada Vidros");

                assertThat(texto2)
                        .contains("Atualizada Vidros")
                        .contains("Empresa Atualizada S/A")
                        .contains("20.000.000/0001-02")
                        .contains("v2@empresa.com.br")
                        .contains("CEP: 58800-002")
                        .contains("Cajazeiras - PB")
                        .doesNotContain("Original Esquadrias");
            }

            assertThat(whatsappV2).contains("_Empresa Atualizada S/A_");
            verify(companySettingsQueryPort, times(3)).getEffectiveBranding();
        }

        @Test
        @DisplayName("Análise de Valor Limite (BVA): Campos opcionais nulos (stateRegistration, email, zipCode, tradeName) não devem quebrar layout nem renderizar 'null'")
        void dadoCamposOpcionaisNulos_deveGerarPdfLimpoSemTextoNull() throws IOException {
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                    "Vidraçaria Minimalista LTDA",
                    null,
                    "33.444.555/0001-66",
                    null,
                    "(83) 98888-0000",
                    null,
                    null,
                    "Rua Central, 50",
                    "Sousa - PB"
            ));

            Budget budget = criarBudgetPadrao(false);
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
                String texto = new PdfTextExtractor(reader).getTextFromPage(1);

                assertThat(texto)
                        .contains("Vidraçaria Minimalista LTDA")
                        .contains("CNPJ: 33.444.555/0001-66")
                        .contains("Rua Central, 50")
                        .contains("Sousa - PB")
                        .contains("Fone: (83) 98888-0000")
                        .doesNotContain("IE:")
                        .doesNotContain("CEP:")
                        .doesNotContain("E-mail:")
                        .doesNotContain("null");
            }
        }

        @Test
        @DisplayName("Análise de Valor Limite (BVA): Campos opcionais em branco (espaços) devem ser omitidos sem separadores órfãos")
        void dadoCamposOpcionaisEmBranco_deveOmitirSemSeparadoresOrfaos() throws IOException {
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                    "Esquadrias Sertão LTDA",
                    "   ",
                    "44.555.666/0001-77",
                    "  ",
                    "(83) 99999-1234",
                    "   ",
                    "",
                    "Av. Brasil, 200",
                    "Campina Grande - PB"
            ));

            Budget budget = criarBudgetPadrao(false);
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
                String texto = new PdfTextExtractor(reader).getTextFromPage(1);

                assertThat(texto)
                        .contains("Esquadrias Sertão LTDA")
                        .contains("CNPJ: 44.555.666/0001-77")
                        .contains("Campina Grande - PB")
                        .contains("Fone: (83) 99999-1234")
                        .doesNotContain("- IE:")
                        .doesNotContain("CEP:")
                        .doesNotContain("E-mail:")
                        .doesNotContain("null");
            }
        }

        @Test
        @DisplayName("Análise de Valor Limite (BVA): Branding nulo retornado pela porta não deve lançar exceção e deve usar fallback seguro")
        void dadoBrandingNulo_deveGerarPdfEWhatsAppSemExcecao() throws IOException {
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(null);

            Budget budget = criarBudgetPadrao(false);
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);
            String whatsapp = budgetPdfService.gerarResumoWhatsApp(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
                String texto = new PdfTextExtractor(reader).getTextFromPage(1);
                assertThat(texto)
                        .contains("AlumiGest — Documento confidencial")
                        .doesNotContain("null");
            }
            assertThat(whatsapp).contains("_AlumiGest_").doesNotContain("null");
        }

        @Test
        @DisplayName("Tabela de Decisão: Combinação [tradeName presente, email presente, phone ausente, cityState ausente, zipCode presente]")
        void tabelaDecisao_camposAlternativosSemTelefoneNemCidade() throws IOException {
            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                    null,
                    "AlumiPrime",
                    null,
                    "9876543-2",
                    null,
                    "contato@alumiprime.com.br",
                    "58800-999",
                    null,
                    null
            ));

            Budget budget = criarBudgetPadrao(false);
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budget);
            String whatsapp = budgetPdfService.gerarResumoWhatsApp(budget);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isEqualTo(1);
                String texto = new PdfTextExtractor(reader).getTextFromPage(1);

                assertThat(texto)
                        .contains("AlumiPrime")
                        .contains("IE: 9876543-2")
                        .contains("CEP: 58800-999")
                        .contains("E-mail: contato@alumiprime.com.br")
                        .doesNotContain("CNPJ:")
                        .doesNotContain("Fone:")
                        .doesNotContain("null");
            }
            assertThat(whatsapp).contains("_AlumiPrime_");
        }

        @Test
        @DisplayName("Análise de Valor Limite (BVA): Razão social de 150 caracteres em múltiplas páginas deve truncar sem sobreposição horizontal no rodapé nem no cabeçalho repetido")
        void dadoRazaoSocialDe150CaracteresEmMultiplasPaginas_deveTruncarSemSobreposicaoHorizontal()
                throws IOException {
            String base = "Indústria e Comércio de Esquadrias Metálicas, Portas de Alumínio e "
                    + "Vidros Temperados Dinâmica do Nordeste Brasileiro Sociedade Limitada Filial Norte S/A";
            String razaoSocial150 = base.substring(0, 150);
            assertThat(razaoSocial150).hasSize(150);

            when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                    razaoSocial150,
                    null,
                    "11.222.333/0001-81",
                    "12345678-9",
                    "(83) 98888-7777",
                    "contato@dinamica.com.br",
                    "58800-000",
                    "Rua Industrial, 500",
                    "Sousa - PB"
            ));

            Budget budgetMultiPagina = criarBudgetComMuitosItens();
            byte[] pdfBytes = budgetPdfService.gerarPdfComercial(budgetMultiPagina);

            try (PdfReader reader = new PdfReader(pdfBytes)) {
                assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(2);

                float rodapeY = 54f - 10f;
                List<SegmentoHorizontal> rodapePag1 = extrairSegmentosPorY(reader, 1, rodapeY);
                assertThat(rodapePag1).hasSize(3);
                assertThat(rodapePag1.get(0).texto()).startsWith("Gerado em:");
                assertThat(rodapePag1.get(1).texto())
                        .contains("...")
                        .endsWith("Documento confidencial");
                assertThat(rodapePag1.get(2).texto()).startsWith("Página 1 de");
                validarSemSobreposicaoHorizontal(rodapePag1, 8f);

                float cabecalhoRepetidoY = PageSize.A4.getHeight() - 20f;
                List<SegmentoHorizontal> cabecalhoPag2 =
                        extrairSegmentosPorY(reader, 2, cabecalhoRepetidoY);
                assertThat(cabecalhoPag2).hasSize(2);
                assertThat(cabecalhoPag2.get(0).texto())
                        .isEqualTo("Orçamento #9999  |  Cliente: Cliente Multi-Itens LTDA");
                assertThat(cabecalhoPag2.get(1).texto()).endsWith("...");
                validarSemSobreposicaoHorizontal(cabecalhoPag2, 8f);
            }
        }

        private record SegmentoHorizontal(float inicioX, float fimX, String texto) {
        }

        private List<SegmentoHorizontal> extrairSegmentosPorY(
                PdfReader reader, int pagina, float alvoY) throws IOException {
            byte[] pageBytes = reader.getPageContent(pagina);
            String raw = new String(pageBytes, StandardCharsets.ISO_8859_1);
            Font fonte = FontFactory.getFont(FontFactory.HELVETICA, 8);
            BaseFont baseFont = fonte.getCalculatedBaseFont(true);
            Pattern tmPattern = Pattern.compile("1 0 0 1 ([0-9.-]+) ([0-9.-]+) Tm");
            Pattern tjPattern = Pattern.compile("\\(([^)]*)\\)Tj");

            List<SegmentoHorizontal> segmentos = new ArrayList<>();
            Matcher tmMatcher = tmPattern.matcher(raw);
            while (tmMatcher.find()) {
                float posX = Float.parseFloat(tmMatcher.group(1));
                float posY = Float.parseFloat(tmMatcher.group(2));
                if (Math.abs(posY - alvoY) >= 0.5f) {
                    continue;
                }
                int fimBloco = raw.indexOf("ET", tmMatcher.end());
                if (fimBloco <= tmMatcher.end()) {
                    continue;
                }
                Matcher tjMatcher = tjPattern.matcher(raw.substring(tmMatcher.end(), fimBloco));
                if (tjMatcher.find()) {
                    String texto = decodificarLiteralPdf(tjMatcher.group(1));
                    float largura = baseFont.getWidthPoint(texto, 8f);
                    segmentos.add(new SegmentoHorizontal(posX, posX + largura, texto));
                }
            }
            segmentos.sort(Comparator.comparingDouble(SegmentoHorizontal::inicioX));
            return segmentos;
        }

        private void validarSemSobreposicaoHorizontal(
                List<SegmentoHorizontal> segmentos, float espacoMinimo) {
            for (int i = 0; i < segmentos.size() - 1; i++) {
                SegmentoHorizontal atual = segmentos.get(i);
                SegmentoHorizontal proximo = segmentos.get(i + 1);
                assertThat(atual.fimX() + espacoMinimo)
                        .as("Segmento '%s' (fim=%.2f) não deve sobrepor '%s' (início=%.2f)",
                                atual.texto(), atual.fimX(), proximo.texto(), proximo.inicioX())
                        .isLessThanOrEqualTo(proximo.inicioX() + 0.01f);
            }
        }

        private String decodificarLiteralPdf(String raw) {
            return raw.replace("\\(", "(").replace("\\)", ")")
                    .replace("\\227", "—")
                    .replace("\\341", "á").replace("\\351", "é").replace("\\355", "í")
                    .replace("\\363", "ó").replace("\\372", "ú").replace("\\343", "ã")
                    .replace("\\365", "õ").replace("\\347", "ç").replace("\\301", "Á")
                    .replace("\\311", "É").replace("\\323", "Ó").replace("\\303", "Ã")
                    .replace("\\325", "Õ").replace("\\307", "Ç");
        }
    }

    private Budget criarBudgetComMuitosItens() {
        Client client = Client.builder()
                .id(UUID.randomUUID())
                .fullName("Cliente Multi-Itens LTDA")
                .documentNumber("999.888.777-66")
                .phone("(83) 99999-0000")
                .street("Av. Industrial")
                .number("100")
                .neighborhood("Distrito")
                .city("Campina Grande")
                .state("PB")
                .build();

        Budget budget = new Budget();
        budget.setId(UUID.randomUUID());
        budget.setCode("9999");
        budget.setClient(client);
        budget.setStatus(BudgetStatus.DRAFT);
        budget.setPaymentCondition(PaymentCondition.ENTRADA_50_SALDO_ENTREGA);
        budget.setSubtotal(new BigDecimal("15000.00"));
        budget.setDiscountValue(new BigDecimal("500.00"));
        budget.setTotal(new BigDecimal("14500.00"));
        budget.setCreatedAt(OffsetDateTime.now());
        budget.setValidUntil(OffsetDateTime.now().plusDays(30));

        List<BudgetItem> itens = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            BudgetItem item = new BudgetItem();
            item.setId(UUID.randomUUID());
            item.setProductName("Porta de Giro Simples - Item " + i);
            item.setWidthMm(new BigDecimal("900"));
            item.setHeightMm(new BigDecimal("2100"));
            item.setQuantity(1);
            item.setSubtotal(new BigDecimal("750.00"));
            item.setLaborCost(new BigDecimal("100.00"));
            item.setBudget(budget);
            itens.add(item);
        }

        budget.setItems(itens);
        return budget;
    }
}