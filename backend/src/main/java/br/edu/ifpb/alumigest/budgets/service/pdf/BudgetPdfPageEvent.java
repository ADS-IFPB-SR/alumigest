package br.edu.ifpb.alumigest.budgets.service.pdf;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Evento de ciclo de vida de página OpenPDF para Proposta Comercial de Orçamento (A4).
 *
 * <p>Renderiza cabeçalho repetido a partir da segunda página e rodapé paginado em todas as
 * páginas, aplicando medição e truncamento por largura em pontos para evitar sobreposição
 * horizontal quando a razão social atinge até 150 caracteres (US-50.3).
 */
public class BudgetPdfPageEvent extends PdfPageEventHelper {

  private static final Color COR_TEXTO_METADADOS = new Color(105, 110, 120);
  private static final Font FONTE_RODAPE =
      FontFactory.getFont(FontFactory.HELVETICA, 8, COR_TEXTO_METADADOS);
  private static final Font FONTE_CABECALHO =
      FontFactory.getFont(FontFactory.HELVETICA, 8, COR_TEXTO_METADADOS);
  private static final ZoneId ZONA_SAO_PAULO = ZoneId.of("America/Sao_Paulo");
  private static final DateTimeFormatter FORMATTER_GERACAO =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  private static final String SUFIXO_RODAPE_EMPRESA = " — Documento confidencial";
  private static final String TEXTO_RODAPE_PADRAO = "Documento confidencial";
  private static final String RETICENCIAS = "...";
  private static final float PADDING_HORIZONTAL = 10f;
  private static final float LARGURA_BLOCO_PAGINACAO = 60f;
  private static final float DESLOCAMENTO_TEMPLATE_PAGINAS = 48f;

  private final String codigoOrcamento;
  private final String nomeCliente;
  private final String razaoSocialEmpresa;

  private PdfTemplate templateTotalPaginas;

  /**
   * Constrói o evento de página para proposta comercial de orçamento.
   *
   * @param codigoOrcamento código identificador do orçamento
   * @param nomeCliente nome do cliente vinculado ao orçamento
   * @param razaoSocialEmpresa razão social ou nome de exibição institucional
   */
  public BudgetPdfPageEvent(
      String codigoOrcamento, String nomeCliente, String razaoSocialEmpresa) {
    this.codigoOrcamento = codigoOrcamento != null ? codigoOrcamento : "";
    this.nomeCliente = nomeCliente != null ? nomeCliente : "";
    this.razaoSocialEmpresa = razaoSocialEmpresa != null ? razaoSocialEmpresa : "";
  }

  @Override
  public void onOpenDocument(PdfWriter writer, Document document) {
    templateTotalPaginas = writer.getDirectContent().createTemplate(30, 16);
  }

  @Override
  public void onEndPage(PdfWriter writer, Document document) {
    PdfContentByte canvas = writer.getDirectContent();
    Rectangle paginaRect = document.getPageSize();

    float margemEsq = document.leftMargin();
    float margemDir = document.rightMargin();
    float rodapeY = document.bottomMargin() - 10f;
    float larguraPagina = paginaRect.getWidth() - margemEsq - margemDir;

    adicionarCabecalhoRepetido(canvas, writer, paginaRect, margemEsq, margemDir);
    adicionarRodapeComPaginacao(canvas, writer, margemEsq, rodapeY, larguraPagina);
  }

  @Override
  public void onCloseDocument(PdfWriter writer, Document document) {
    ColumnText.showTextAligned(
        templateTotalPaginas,
        Element.ALIGN_LEFT,
        new Phrase(String.valueOf(writer.getPageNumber() - 1), FONTE_RODAPE),
        2,
        2,
        0);
  }

  private void adicionarCabecalhoRepetido(
      PdfContentByte canvas,
      PdfWriter writer,
      Rectangle paginaRect,
      float margemEsq,
      float margemDir) {
    if (writer.getPageNumber() <= 1) {
      return;
    }

    float cabecalhoY = paginaRect.getHeight() - 20f;
    float larguraPagina = paginaRect.getWidth() - margemEsq - margemDir;

    String textoCabecalho = "Orçamento #" + codigoOrcamento + "  |  Cliente: " + nomeCliente;
    Phrase fraseCabecalho = new Phrase(textoCabecalho, FONTE_CABECALHO);
    ColumnText.showTextAligned(
        canvas, Element.ALIGN_LEFT, fraseCabecalho, margemEsq, cabecalhoY, 0);

    if (razaoSocialEmpresa.isBlank()) {
      return;
    }

    float larguraCabecalho = medirLarguraTexto(textoCabecalho, FONTE_CABECALHO);
    float larguraDisponivelEmpresa =
        Math.max(0f, larguraPagina - larguraCabecalho - PADDING_HORIZONTAL);
    String empresaCabecalho =
        truncarParaLargura(razaoSocialEmpresa, larguraDisponivelEmpresa, FONTE_CABECALHO);
    if (!empresaCabecalho.isEmpty()) {
      Phrase fraseEmpresa = new Phrase(empresaCabecalho, FONTE_CABECALHO);
      ColumnText.showTextAligned(
          canvas, Element.ALIGN_RIGHT, fraseEmpresa, margemEsq + larguraPagina, cabecalhoY, 0);
    }
  }

  private void adicionarRodapeComPaginacao(
      PdfContentByte canvas,
      PdfWriter writer,
      float margemEsq,
      float rodapeY,
      float larguraPagina) {
    String dataHoraGeracao = ZonedDateTime.now(ZONA_SAO_PAULO).format(FORMATTER_GERACAO);
    String textoGeracao = "Gerado em: " + dataHoraGeracao;

    ColumnText.showTextAligned(
        canvas, Element.ALIGN_LEFT, new Phrase(textoGeracao, FONTE_RODAPE), margemEsq, rodapeY, 0);

    Phrase fraseNumero = new Phrase("Página " + writer.getPageNumber() + " de ", FONTE_RODAPE);
    float pontoDireita = margemEsq + larguraPagina;
    float inicioTextoX = pontoDireita - LARGURA_BLOCO_PAGINACAO;

    ColumnText.showTextAligned(
        canvas, Element.ALIGN_LEFT, fraseNumero, inicioTextoX, rodapeY, 0);
    canvas.addTemplate(templateTotalPaginas, inicioTextoX + DESLOCAMENTO_TEMPLATE_PAGINAS, rodapeY);

    float limiteEsqCentro =
        margemEsq + medirLarguraTexto(textoGeracao, FONTE_RODAPE) + PADDING_HORIZONTAL;
    float limiteDirCentro = inicioTextoX - PADDING_HORIZONTAL;
    float larguraDisponivel = Math.max(0f, limiteDirCentro - limiteEsqCentro);

    String textoEmpresa = resolverTextoEmpresaRodape(larguraDisponivel);
    if (!textoEmpresa.isEmpty()) {
      float centroEmpresaX =
          calcularPosicaoCentralRodape(
              textoEmpresa, margemEsq, larguraPagina, limiteEsqCentro, limiteDirCentro);
      ColumnText.showTextAligned(
          canvas,
          Element.ALIGN_CENTER,
          new Phrase(textoEmpresa, FONTE_RODAPE),
          centroEmpresaX,
          rodapeY,
          0);
    }
  }

  private static float calcularPosicaoCentralRodape(
      String textoEmpresa,
      float margemEsq,
      float larguraPagina,
      float limiteEsqCentro,
      float limiteDirCentro) {
    float larguraTexto = medirLarguraTexto(textoEmpresa, FONTE_RODAPE);
    float centroPagina = margemEsq + (larguraPagina / 2f);
    float meiaLargura = larguraTexto / 2f;
    boolean cabeNoCentroDaPagina =
        (centroPagina - meiaLargura >= limiteEsqCentro)
            && (centroPagina + meiaLargura <= limiteDirCentro);
    return cabeNoCentroDaPagina ? centroPagina : (limiteEsqCentro + limiteDirCentro) / 2f;
  }

  private String resolverTextoEmpresaRodape(float larguraDisponivel) {
    if (larguraDisponivel <= 0f) {
      return "";
    }
    if (razaoSocialEmpresa.isBlank()) {
      return truncarParaLargura(TEXTO_RODAPE_PADRAO, larguraDisponivel, FONTE_RODAPE);
    }
    String textoCompleto = razaoSocialEmpresa + SUFIXO_RODAPE_EMPRESA;
    if (medirLarguraTexto(textoCompleto, FONTE_RODAPE) <= larguraDisponivel) {
      return textoCompleto;
    }

    float larguraParaEmpresa =
        larguraDisponivel - medirLarguraTexto(SUFIXO_RODAPE_EMPRESA, FONTE_RODAPE);
    if (larguraParaEmpresa > medirLarguraTexto(RETICENCIAS, FONTE_RODAPE)) {
      String empresaTruncada =
          truncarParaLargura(razaoSocialEmpresa, larguraParaEmpresa, FONTE_RODAPE);
      if (!empresaTruncada.isEmpty()) {
        return empresaTruncada + SUFIXO_RODAPE_EMPRESA;
      }
    }
    return truncarParaLargura(textoCompleto, larguraDisponivel, FONTE_RODAPE);
  }

  private static float medirLarguraTexto(String texto, Font fonte) {
    if (texto == null || texto.isEmpty()) {
      return 0f;
    }
    BaseFont baseFont = fonte.getCalculatedBaseFont(true);
    float tamanho = fonte.getSize() > 0 ? fonte.getSize() : 8f;
    if (baseFont != null) {
      return baseFont.getWidthPoint(texto, tamanho);
    }
    return texto.length() * tamanho * 0.52f;
  }

  private static String truncarParaLargura(String texto, float larguraMaxima, Font fonte) {
    if (texto == null || texto.isBlank() || larguraMaxima <= 0f) {
      return "";
    }
    String normalizado = texto.trim();
    if (medirLarguraTexto(normalizado, fonte) <= larguraMaxima) {
      return normalizado;
    }
    if (medirLarguraTexto(RETICENCIAS, fonte) > larguraMaxima) {
      return "";
    }
    return encontrarMaiorPrefixoComReticencias(normalizado, larguraMaxima, fonte);
  }

  private static String encontrarMaiorPrefixoComReticencias(
      String normalizado, float larguraMaxima, Font fonte) {
    int baixo = 1;
    int alto = normalizado.length();
    String melhor = "";
    while (baixo <= alto) {
      int meio = (baixo + alto) >>> 1;
      String prefixo = normalizado.substring(0, meio).stripTrailing();
      if (prefixo.isEmpty()) {
        baixo = meio + 1;
      } else if (medirLarguraTexto(prefixo + RETICENCIAS, fonte) <= larguraMaxima) {
        melhor = prefixo + RETICENCIAS;
        baixo = meio + 1;
      } else {
        alto = meio - 1;
      }
    }
    return melhor;
  }
}
