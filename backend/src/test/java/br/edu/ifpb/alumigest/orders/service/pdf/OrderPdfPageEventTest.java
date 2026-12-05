package br.edu.ifpb.alumigest.orders.service.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes unitários para {@link OrderPdfPageEvent}, cobrindo renderização de rodapé
 * e cabeçalho repetido sem sobreposição horizontal para razões sociais extensas.
 */
@DisplayName("OrderPdfPageEvent - Testes de Layout do Rodapé e Paginação")
class OrderPdfPageEventTest {

    private static final float RODAPE_Y = 54f - 25f;
    private static final float CABECALHO_REPETIDO_Y = PageSize.A4.getHeight() - 25f;
    private static final Pattern TM_PATTERN =
            Pattern.compile("1 0 0 1 ([0-9.-]+) ([0-9.-]+) Tm");
    private static final Pattern TJ_PATTERN =
            Pattern.compile("\\(([^)]*)\\)Tj");

    private record TextSegment(float x, float y, String text, float endX) {
    }

    @Test
    @DisplayName("Não deve sobrepor textos no rodapé quando razão social for moderadamente extensa")
    void naoDeveSobreporRodapeComRazaoSocialModeradamenteExtensa() throws Exception {
        String razaoSocial = "AlumiPortas & Esquadrias Dinâmica LTDA";

        byte[] pdfBytes = gerarPdfMultiPagina("OS-2026-0002", "Arquitetura Pontes", razaoSocial);

        try (PdfReader reader = new PdfReader(pdfBytes)) {
            assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(2);

            List<TextSegment> rodapePagina1 = extrairSegmentosPorLinhaY(reader, 1, RODAPE_Y);
            assertThat(rodapePagina1).hasSize(3);
            assertThat(rodapePagina1.get(0).text()).startsWith("Pedido OS-2026-0002");
            assertThat(rodapePagina1.get(1).text()).contains("Comprovante Oficial de Venda");
            assertThat(rodapePagina1.get(2).text()).startsWith("Página 1 de");

            validarNaoSobreposicaoHorizontal(rodapePagina1, 8f);
        }
    }

    @Test
    @DisplayName("Não deve lançar exceção nem sobrepor rodapé ou cabeçalho com razão social de 150 caracteres")
    void naoDeveSobreporComRazaoSocialDe150Caracteres() throws Exception {
        String base = "Indústria e Comércio de Esquadrias Metálicas, Portas de Alumínio e "
                + "Vidros Temperados Dinâmica do Nordeste Brasileiro Sociedade Limitada Filial Norte S/A";
        String razaoSocial150 = base.substring(0, 150);
        assertThat(razaoSocial150).hasSize(150);

        byte[] pdfBytes = gerarPdfMultiPagina(
                "OS-2026-0099", "Construtora Horizonte S/A", razaoSocial150);

        try (PdfReader reader = new PdfReader(pdfBytes)) {
            assertThat(reader.getNumberOfPages()).isGreaterThanOrEqualTo(2);

            List<TextSegment> rodapePagina1 = extrairSegmentosPorLinhaY(reader, 1, RODAPE_Y);
            assertThat(rodapePagina1).hasSize(3);
            assertThat(rodapePagina1.get(1).text())
                    .contains("...")
                    .endsWith("Comprovante Oficial de Venda");
            validarNaoSobreposicaoHorizontal(rodapePagina1, 8f);

            List<TextSegment> cabecalhoPagina2 = extrairSegmentosPorLinhaY(
                    reader, 2, CABECALHO_REPETIDO_Y);
            assertThat(cabecalhoPagina2).hasSize(2);
            assertThat(cabecalhoPagina2.get(0).text())
                    .isEqualTo("Pedido de Venda #OS-2026-0099  |  Cliente: Construtora Horizonte S/A");
            assertThat(cabecalhoPagina2.get(1).text()).endsWith("...");
            validarNaoSobreposicaoHorizontal(cabecalhoPagina2, 8f);
        }
    }

    @Test
    @DisplayName("Deve preservar texto integral no rodapé para razão social curta ou ausente")
    void devePreservarTextoIntegralParaRazaoSocialCurtaOuAusente() throws Exception {
        byte[] pdfCurta = gerarPdfMultiPagina("OS-2026-0001", "Cliente A", "AlumiGest");
        try (PdfReader reader = new PdfReader(pdfCurta)) {
            List<TextSegment> rodape = extrairSegmentosPorLinhaY(reader, 1, RODAPE_Y);
            assertThat(rodape).hasSize(3);
            assertThat(rodape.get(1).text())
                    .startsWith("AlumiGest")
                    .endsWith("Comprovante Oficial de Venda")
                    .doesNotContain("...");
            validarNaoSobreposicaoHorizontal(rodape, 8f);
        }

        byte[] pdfVazia = gerarPdfMultiPagina("OS-2026-0001", "Cliente A", "");
        try (PdfReader reader = new PdfReader(pdfVazia)) {
            List<TextSegment> rodape = extrairSegmentosPorLinhaY(reader, 1, RODAPE_Y);
            assertThat(rodape).hasSize(3);
            assertThat(rodape.get(1).text()).isEqualTo("Comprovante Oficial de Venda");
            validarNaoSobreposicaoHorizontal(rodape, 8f);
        }
    }

    @Test
    @DisplayName("Não deve falhar nem sobrepor paginação mesmo quando código do pedido consome espaço central")
    void naoDeveFalharQuandoCodigoPedidoConsomeEspacoCentral() throws Exception {
        String codigoGigante = "OS-2026-" + "X".repeat(90);

        byte[] pdfBytes = gerarPdfMultiPagina(
                codigoGigante, "Cliente", "AlumiPortas & Esquadrias Dinâmica LTDA");

        try (PdfReader reader = new PdfReader(pdfBytes)) {
            List<TextSegment> rodape = extrairSegmentosPorLinhaY(reader, 1, RODAPE_Y);
            assertThat(rodape).hasSizeGreaterThanOrEqualTo(2);
            validarNaoSobreposicaoHorizontal(rodape, 8f);
        }
    }

    @Test
    @DisplayName("Deve degradar graciosamente quando CompanyBranding ou porta retornarem nulo")
    void deveDegradarGraciosamenteQuandoBrandingOuPortaForemNulos() {
        assertThat(OrderPdfPageEvent.resolveSafeBranding(null)).isNotNull();
        assertThat(OrderPdfPageEvent.resolveSafeBranding(() -> null)).isNotNull();
        assertThat(OrderPdfPageEvent.resolveCompanyLegalName(null)).isEmpty();
        assertThat(OrderPdfPageEvent.resolveCompanyDisplayName(null)).isEqualTo("AlumiGest");
        assertThat(OrderPdfPageEvent.resolveSignatureCompanyName(null)).isEqualTo("Empresa");

        PdfPCell cell = new PdfPCell();
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 8);
        OrderPdfPageEvent.populateCompanyDetailsCell(cell, null, font, font);
        assertThat(cell.getCompositeElements()).isNullOrEmpty();
    }

    private byte[] gerarPdfMultiPagina(
            String codigoPedido, String nomeCliente, String razaoSocial) throws Exception {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            try (Document document = new Document(PageSize.A4, 36, 36, 54, 54)) {
                PdfWriter writer = PdfWriter.getInstance(document, outputStream);
                writer.setPageEvent(new OrderPdfPageEvent(codigoPedido, nomeCliente, razaoSocial));
                document.open();
                document.add(new Paragraph("Página 1 - Conteúdo de teste"));
                document.newPage();
                document.add(new Paragraph("Página 2 - Conteúdo de teste"));
            }
            return outputStream.toByteArray();
        }
    }

    private List<TextSegment> extrairSegmentosPorLinhaY(
            PdfReader reader, int pagina, float targetY) throws IOException {
        byte[] pageBytes = reader.getPageContent(pagina);
        String raw = new String(pageBytes, StandardCharsets.ISO_8859_1);
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 8);
        BaseFont baseFont = font.getCalculatedBaseFont(true);

        List<TextSegment> segments = new ArrayList<>();
        Matcher tmMatcher = TM_PATTERN.matcher(raw);
        while (tmMatcher.find()) {
            float x = Float.parseFloat(tmMatcher.group(1));
            float y = Float.parseFloat(tmMatcher.group(2));
            if (Math.abs(y - targetY) >= 0.5f) {
                continue;
            }
            int blockEnd = raw.indexOf("ET", tmMatcher.end());
            if (blockEnd <= tmMatcher.end()) {
                continue;
            }
            Matcher tjMatcher = TJ_PATTERN.matcher(raw.substring(tmMatcher.end(), blockEnd));
            if (tjMatcher.find()) {
                String text = decodificarLiteralPdf(tjMatcher.group(1));
                float width = baseFont.getWidthPoint(text, 8f);
                segments.add(new TextSegment(x, y, text, x + width));
            }
        }
        segments.sort(Comparator.comparingDouble(TextSegment::x));
        return segments;
    }

    private void validarNaoSobreposicaoHorizontal(List<TextSegment> segments, float minGap) {
        for (int i = 0; i < segments.size() - 1; i++) {
            TextSegment atual = segments.get(i);
            TextSegment proximo = segments.get(i + 1);
            assertThat(atual.endX() + minGap)
                    .as("Segmento '%s' (fim=%.2f) não deve sobrepor '%s' (início=%.2f)",
                            atual.text(), atual.endX(), proximo.text(), proximo.x())
                    .isLessThanOrEqualTo(proximo.x() + 0.01f);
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
