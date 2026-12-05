package br.edu.ifpb.alumigest.orders.service.production;

import br.edu.ifpb.alumigest.common.port.CompanyBranding;
import br.edu.ifpb.alumigest.common.port.CompanySettingsQueryPort;
import br.edu.ifpb.alumigest.orders.dto.production.AccessoryDto;
import br.edu.ifpb.alumigest.orders.dto.production.AluminumCutDto;
import br.edu.ifpb.alumigest.orders.dto.production.GlassCutDto;
import br.edu.ifpb.alumigest.orders.dto.production.ProductionSheetResponse;
import com.lowagie.text.pdf.PdfReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Testes Unitários: ProductionSheetPdfService [US-47.3 / US-50.3]")
class ProductionSheetPdfServiceTest {

    private CompanySettingsQueryPort companySettingsQueryPort;
    private ProductionSheetPdfService pdfService;

    @BeforeEach
    void setUp() {
        companySettingsQueryPort = mock(CompanySettingsQueryPort.class);
        when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                "AlumiGest Esquadrias e Vidros LTDA",
                "AlumiGest Esquadrias",
                "11.222.333/0001-81",
                "12345678-9",
                "(83) 98888-7777",
                "producao@alumigest.com.br",
                "58800-000",
                "Rua Industrial, 250 - Distrito Industrial",
                "Sousa - PB"));

        pdfService = new ProductionSheetPdfService(companySettingsQueryPort);
    }

    @Test
    @DisplayName("Partição de Equivalência: Deve gerar PDF válido contendo tabelas de cortes e cabeçalho institucional")
    void generatePdf_ShouldGenerateValidPdfBytes_WithCuts() throws IOException {
        ProductionSheetResponse data = criarFichaComCortes();

        byte[] pdfBytes = pdfService.generatePdf(data);

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");

        try (PdfReader reader = new PdfReader(pdfBytes)) {
            String texto = extrairStreamsDeTexto(reader);
            assertThat(texto)
                    .contains("FICHA TÉCNICA DE PRODUÇÃO")
                    .contains("AlumiGest Esquadrias")
                    .contains("AlumiGest Esquadrias e Vidros LTDA")
                    .contains("11.222.333/0001-81")
                    .contains("OS-2026-0042")
                    .contains("Maria Oliveira")
                    .contains("SU-001");
        }
    }

    @Test
    @DisplayName("Partição de Equivalência: Deve gerar PDF válido mesmo quando não houver cortes cadastrados")
    void generatePdf_ShouldGenerateValidPdfBytes_WhenNoCuts() {
        ProductionSheetResponse data = new ProductionSheetResponse(
                "OS-2026-0042",
                "Maria Oliveira",
                List.of(),
                List.of(),
                List.of()
        );

        byte[] pdfBytes = pdfService.generatePdf(data);

        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
    }

    @Test
    @DisplayName("Partição de Equivalência: Deve refletir atualização dinâmica de CompanyBranding no PDF da ficha técnica")
    void generatePdf_ShouldReflectUpdatedCompanyBrandingDynamically() throws IOException {
        ProductionSheetResponse data = criarFichaComCortes();

        byte[] primeiroPdf = pdfService.generatePdf(data);
        try (PdfReader reader = new PdfReader(primeiroPdf)) {
            assertThat(extrairStreamsDeTexto(reader))
                    .contains("AlumiGest Esquadrias e Vidros LTDA")
                    .contains("11.222.333/0001-81");
        }

        when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                "Esquadrias Horizonte LTDA",
                "Horizonte Fabril",
                "98.765.432/0001-10",
                "9876543-2",
                "(83) 97777-6666",
                "fabrica@horizonte.com.br",
                "58805-000",
                "Rodovia BR-230, Km 10",
                "Pombal - PB"));

        byte[] segundoPdf = pdfService.generatePdf(data);
        try (PdfReader reader = new PdfReader(segundoPdf)) {
            String textoAtualizado = extrairStreamsDeTexto(reader);
            assertThat(textoAtualizado)
                    .contains("Esquadrias Horizonte LTDA")
                    .contains("Horizonte Fabril")
                    .contains("98.765.432/0001-10")
                    .contains("IE: 9876543-2")
                    .contains("(83) 97777-6666")
                    .contains("fabrica@horizonte.com.br")
                    .contains("CEP 58805-000")
                    .contains("Rodovia BR-230, Km 10")
                    .contains("Pombal - PB")
                    .doesNotContain("AlumiGest Esquadrias e Vidros LTDA")
                    .doesNotContain("11.222.333/0001-81");
        }

        verify(companySettingsQueryPort, times(2)).getEffectiveBranding();
    }

    @Test
    @DisplayName("Tabela de Decisão: Deve omitir campos opcionais nulos ou em branco sem renderizar 'null' no PDF")
    void generatePdf_ShouldOmitBlankOptionalFieldsWithoutRenderingNull() throws IOException {
        when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(new CompanyBranding(
                "Fábrica Central LTDA",
                null,
                "22.333.444/0001-55",
                null,
                "(83) 3521-9090",
                "   ",
                "",
                "Rua das Flores, 50",
                "Sousa - PB"));

        byte[] pdfBytes = pdfService.generatePdf(criarFichaComCortes());

        assertThat(pdfBytes).isNotEmpty();
        try (PdfReader reader = new PdfReader(pdfBytes)) {
            String texto = extrairStreamsDeTexto(reader);
            assertThat(texto)
                    .contains("Fábrica Central LTDA")
                    .contains("CNPJ: 22.333.444/0001-55")
                    .contains("Rua das Flores, 50")
                    .contains("Sousa - PB")
                    .contains("Fone: (83) 3521-9090")
                    .doesNotContain("null")
                    .doesNotContain("IE:")
                    .doesNotContain("CEP")
                    .doesNotContain("E-mail:");
        }
    }

    @Test
    @DisplayName("Análise de Valor Limite: Deve aplicar fallback seguro quando getEffectiveBranding retornar nulo")
    void generatePdf_ShouldApplySafeFallback_WhenBrandingReturnsNull() throws IOException {
        when(companySettingsQueryPort.getEffectiveBranding()).thenReturn(null);

        byte[] pdfBytes = pdfService.generatePdf(criarFichaComCortes());

        assertThat(pdfBytes).isNotEmpty();
        try (PdfReader reader = new PdfReader(pdfBytes)) {
            String texto = extrairStreamsDeTexto(reader);
            assertThat(texto)
                    .contains("FICHA TÉCNICA DE PRODUÇÃO")
                    .contains("OS-2026-0042")
                    .doesNotContain("null")
                    .doesNotContain("CNPJ:")
                    .doesNotContain("Fone:");
        }
    }

    @Test
    @DisplayName("Análise de Valor Limite: Deve lançar NullPointerException quando dados da ficha técnica forem nulos")
    void generatePdf_ShouldThrowException_WhenDataIsNull() {
        assertThatThrownBy(() -> pdfService.generatePdf(null))
                .isInstanceOf(NullPointerException.class);
    }

    private ProductionSheetResponse criarFichaComCortes() {
        List<AluminumCutDto> aluminumCuts = List.of(
                new AluminumCutDto("SU-001", "Marco Lateral", 1000, "90°", 2),
                new AluminumCutDto("SU-002", "Marco Superior", 1200, "90°", 2)
        );

        List<GlassCutDto> glassCuts = List.of(
                new GlassCutDto("Incolor 8mm", 600, 950, 2)
        );

        List<AccessoryDto> accessories = List.of(
                new AccessoryDto("ROL-112", "Roldana Dupla", 4, "UN")
        );

        return new ProductionSheetResponse(
                "OS-2026-0042",
                "Maria Oliveira",
                aluminumCuts,
                glassCuts,
                accessories
        );
    }

    private String extrairStreamsDeTexto(PdfReader reader) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= reader.getNumberOfPages(); i++) {
            byte[] pageBytes = reader.getPageContent(i);
            if (pageBytes != null) {
                String raw = new String(pageBytes, StandardCharsets.ISO_8859_1);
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

