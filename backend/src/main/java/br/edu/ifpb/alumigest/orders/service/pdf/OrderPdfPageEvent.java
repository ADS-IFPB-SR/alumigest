package br.edu.ifpb.alumigest.orders.service.pdf;

import br.edu.ifpb.alumigest.common.port.CompanyBranding;
import br.edu.ifpb.alumigest.common.port.CompanySettingsQueryPort;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.net.URL;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import org.slf4j.Logger;

/**
 * Evento de ciclo de vida de página OpenPDF para comprovante de Pedido de Venda.
 * Responsável por:
 * 1. Cabeçalho repetido em páginas subsequentes (página > 1);
 * 2. Rodapé padronizado em todas as páginas com numeração dinâmica ("Página X de Y"),
 *    código do pedido, data de geração e identificação da empresa.
 * Cenário 3 da US-16 (#140).
 */
public class OrderPdfPageEvent extends PdfPageEventHelper {

  private static final Font FONTE_RODAPE =
      FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(105, 110, 120));
  private static final Font FONTE_CABECALHO =
      FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(105, 110, 120));
  private static final Color COR_LINHA = new Color(225, 230, 235);
  private static final String SUFIXO_RODAPE_EMPRESA = " — Comprovante Oficial de Venda";
  private static final String TEXTO_RODAPE_PADRAO = "Comprovante Oficial de Venda";
  private static final String RETICENCIAS = "...";
  private static final float PADDING_HORIZONTAL_RODAPE = 10f;
  private static final float LARGURA_BLOCO_PAGINACAO = 60f;
  private static final float DESLOCAMENTO_TEMPLATE_PAGINAS = 48f;
  private static final CompanyBranding EMPTY_BRANDING =
      new CompanyBranding(null, null, null, null, null, null, null, null, null);

  private final String codigoPedido;
  private final String nomeCliente;
  private final String razaoSocialEmpresa;

  private PdfTemplate templateTotalPaginas;

  /**
   * Construtor do evento de página para comprovante de pedido.
   *
   * @param codigoPedido código oficial da ordem de serviço/pedido
   * @param nomeCliente nome do cliente vinculado
   * @param razaoSocialEmpresa razão social institucional da empresa
   */
  public OrderPdfPageEvent(String codigoPedido, String nomeCliente, String razaoSocialEmpresa) {
    this.codigoPedido = codigoPedido != null ? codigoPedido : "";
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
    float rodapeY = document.bottomMargin() - 25f;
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
        2, 2, 0
    );
  }

  private void adicionarCabecalhoRepetido(PdfContentByte canvas, PdfWriter writer,
                                           Rectangle paginaRect, float margemEsq, float margemDir) {
    if (writer.getPageNumber() <= 1) {
      return;
    }

    float cabecalhoY = paginaRect.getHeight() - 25f;
    float larguraPagina = paginaRect.getWidth() - margemEsq - margemDir;

    String textoCabecalho = "Pedido de Venda #" + codigoPedido + "  |  Cliente: " + nomeCliente;
    Phrase fraseCabecalho = new Phrase(textoCabecalho, FONTE_CABECALHO);

    ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT, fraseCabecalho,
        margemEsq, cabecalhoY, 0);

    if (!razaoSocialEmpresa.isBlank()) {
      float larguraCabecalho = medirLarguraTexto(textoCabecalho, FONTE_CABECALHO);
      float larguraDisponivelEmpresa = Math.max(
          0f, larguraPagina - larguraCabecalho - PADDING_HORIZONTAL_RODAPE);
      String empresaCabecalho = truncarParaLargura(
          razaoSocialEmpresa, larguraDisponivelEmpresa, FONTE_CABECALHO);
      if (!empresaCabecalho.isEmpty()) {
        Phrase fraseEmpresa = new Phrase(empresaCabecalho, FONTE_CABECALHO);

        ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, fraseEmpresa,
            margemEsq + larguraPagina, cabecalhoY, 0);
      }
    }

    canvas.saveState();
    canvas.setColorStroke(COR_LINHA);
    canvas.setLineWidth(0.5f);
    canvas.moveTo(margemEsq, cabecalhoY - 4f);
    canvas.lineTo(margemEsq + larguraPagina, cabecalhoY - 4f);
    canvas.stroke();
    canvas.restoreState();
  }

  private void adicionarRodapeComPaginacao(PdfContentByte canvas, PdfWriter writer,
                                            float margemEsq,
                                            float rodapeY, float larguraPagina) {
    float linhaY = rodapeY + 12f;
    canvas.saveState();
    canvas.setColorStroke(COR_LINHA);
    canvas.setLineWidth(0.5f);
    canvas.moveTo(margemEsq, linhaY);
    canvas.lineTo(margemEsq + larguraPagina, linhaY);
    canvas.stroke();
    canvas.restoreState();

    String dataHoraGeracao = ZonedDateTime.now(ZoneId.of("America/Sao_Paulo"))
        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

    Phrase fraseNumero = new Phrase("Página " + writer.getPageNumber() + " de ", FONTE_RODAPE);
    float pontoDireita = margemEsq + larguraPagina;
    float inicioTextoX = pontoDireita - LARGURA_BLOCO_PAGINACAO;

    String textoPedido = truncarParaLargura(
        "Pedido " + codigoPedido + "  |  Gerado em: " + dataHoraGeracao,
        Math.max(0f, inicioTextoX - margemEsq - PADDING_HORIZONTAL_RODAPE),
        FONTE_RODAPE);
    ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
        new Phrase(textoPedido, FONTE_RODAPE),
        margemEsq, rodapeY, 0);

    ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
        fraseNumero, inicioTextoX, rodapeY, 0);

    canvas.addTemplate(templateTotalPaginas, inicioTextoX + DESLOCAMENTO_TEMPLATE_PAGINAS, rodapeY);

    float limiteEsqCentro =
        margemEsq + medirLarguraTexto(textoPedido, FONTE_RODAPE) + PADDING_HORIZONTAL_RODAPE;
    float limiteDirCentro = inicioTextoX - PADDING_HORIZONTAL_RODAPE;
    float larguraDisponivel = Math.max(0f, limiteDirCentro - limiteEsqCentro);

    String textoEmpresa = resolverTextoEmpresaRodape(larguraDisponivel);
    if (!textoEmpresa.isEmpty()) {
      float larguraTextoEmpresa = medirLarguraTexto(textoEmpresa, FONTE_RODAPE);
      float centroPagina = margemEsq + (larguraPagina / 2f);
      float meiaLargura = larguraTextoEmpresa / 2f;
      boolean cabeNoCentroDaPagina = (centroPagina - meiaLargura >= limiteEsqCentro)
          && (centroPagina + meiaLargura <= limiteDirCentro);
      float centroEmpresaX = cabeNoCentroDaPagina
          ? centroPagina
          : (limiteEsqCentro + limiteDirCentro) / 2f;

      ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER,
          new Phrase(textoEmpresa, FONTE_RODAPE),
          centroEmpresaX, rodapeY, 0);
    }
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

    float larguraSufixo = medirLarguraTexto(SUFIXO_RODAPE_EMPRESA, FONTE_RODAPE);
    float larguraParaEmpresa = larguraDisponivel - larguraSufixo;
    if (larguraParaEmpresa > medirLarguraTexto(RETICENCIAS, FONTE_RODAPE)) {
      String empresaTruncada = truncarParaLargura(
          razaoSocialEmpresa, larguraParaEmpresa, FONTE_RODAPE);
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

  /**
   * Consulta a porta de configurações da empresa garantindo fallback nulo-seguro.
   *
   * @param queryPort porta dinâmica de leitura institucional
   * @return instância válida de {@link CompanyBranding} (vazia se a porta ou retorno forem nulos)
   */
  public static CompanyBranding resolveSafeBranding(CompanySettingsQueryPort queryPort) {
    if (queryPort == null) {
      return EMPTY_BRANDING;
    }
    return safeBranding(queryPort.getEffectiveBranding());
  }

  private static CompanyBranding safeBranding(CompanyBranding branding) {
    return branding != null ? branding : EMPTY_BRANDING;
  }

  /**
   * Resolve a razão social efetiva da empresa para cabeçalhos e rodapés institucionais.
   *
   * @param branding snapshot dinâmico dos dados institucionais
   * @return razão social normalizada ou nome fantasia, ou string vazia se ausente
   */
  public static String resolveCompanyLegalName(CompanyBranding branding) {
    CompanyBranding safe = safeBranding(branding);
    return firstNonBlank(safe.companyName(), safe.tradeName(), "");
  }

  /**
   * Resolve o nome de exibição da empresa para fallback da logomarca.
   *
   * @param branding snapshot dinâmico dos dados institucionais
   * @return nome fantasia, razão social ou "AlumiGest" como fallback
   */
  public static String resolveCompanyDisplayName(CompanyBranding branding) {
    CompanyBranding safe = safeBranding(branding);
    return firstNonBlank(safe.tradeName(), safe.companyName(), "AlumiGest");
  }

  /**
   * Resolve o nome da empresa exibido no bloco de assinatura formal.
   *
   * @param branding snapshot dinâmico dos dados institucionais
   * @return razão social, nome fantasia ou "Empresa" como fallback
   */
  public static String resolveSignatureCompanyName(CompanyBranding branding) {
    CompanyBranding safe = safeBranding(branding);
    return firstNonBlank(safe.companyName(), safe.tradeName(), "Empresa");
  }

  /**
   * Preenche a célula da logomarca fixa ou aplica fallback textual dinâmico.
   *
   * @param cellLogo célula alvo da logomarca
   * @param resourceAnchor classe de referência para resolução do recurso estático
   * @param branding snapshot dinâmico dos dados institucionais
   * @param fallbackFont fonte aplicada no fallback textual
   * @param log logger para registro de falha no carregamento da imagem
   */
  public static void populateLogoCell(
      PdfPCell cellLogo,
      Class<?> resourceAnchor,
      CompanyBranding branding,
      Font fallbackFont,
      Logger log) {
    URL logoUrl = resourceAnchor.getResource("/static/logo-alumiportas.png");
    if (logoUrl != null) {
      try {
        Image logo = Image.getInstance(logoUrl);
        logo.scaleToFit(120, 50);
        cellLogo.addElement(logo);
        return;
      } catch (Exception e) {
        log.warn(
            "Falha ao carregar logo ({}), utilizando nome da empresa como fallback",
            e.getMessage());
      }
    }
    cellLogo.addElement(new Paragraph(resolveCompanyDisplayName(branding), fallbackFont));
  }

  /**
   * Preenche a célula de dados institucionais da empresa omitindo campos opcionais vazios.
   *
   * @param cell célula alvo no cabeçalho PDF
   * @param branding snapshot dinâmico dos dados institucionais
   * @param titleFont fonte em destaque para o nome da empresa
   * @param detailFont fonte secundária para CNPJ, endereço e contatos
   */
  public static void populateCompanyDetailsCell(
      PdfPCell cell, CompanyBranding branding, Font titleFont, Font detailFont) {
    CompanyBranding safe = safeBranding(branding);
    addCompanyNames(cell, safe, titleFont, detailFont);
    addLineIfPresent(cell, formatFiscalLine(safe), detailFont);
    addLineIfPresent(cell, safe.address(), detailFont);
    addLineIfPresent(cell, formatLocationLine(safe), detailFont);
    addPrefixedLineIfPresent(cell, "Fone: ", safe.phone(), detailFont);
    addPrefixedLineIfPresent(cell, "E-mail: ", safe.email(), detailFont);
  }

  private static void addCompanyNames(
      PdfPCell cell, CompanyBranding branding, Font titleFont, Font detailFont) {
    String nomeFantasia = trimToNull(branding.tradeName());
    String razaoSocial = trimToNull(branding.companyName());
    if (nomeFantasia != null) {
      addLineIfPresent(cell, nomeFantasia, titleFont);
      if (razaoSocial != null && !razaoSocial.equalsIgnoreCase(nomeFantasia)) {
        addLineIfPresent(cell, razaoSocial, detailFont);
      }
    } else if (razaoSocial != null) {
      addLineIfPresent(cell, razaoSocial, titleFont);
    }
  }

  private static String formatFiscalLine(CompanyBranding branding) {
    String cnpj = trimToNull(branding.cnpj());
    String ie = trimToNull(branding.stateRegistration());
    if (cnpj != null && ie != null) {
      return "CNPJ: " + cnpj + " - IE: " + ie;
    }
    if (cnpj != null) {
      return "CNPJ: " + cnpj;
    }
    return ie != null ? "IE: " + ie : null;
  }

  private static String formatLocationLine(CompanyBranding branding) {
    String cidadeUf = trimToNull(branding.cityState());
    String cep = trimToNull(branding.zipCode());
    if (cidadeUf != null && cep != null) {
      return cidadeUf + " - CEP " + cep;
    }
    if (cidadeUf != null) {
      return cidadeUf;
    }
    return cep != null ? "CEP " + cep : null;
  }

  private static void addPrefixedLineIfPresent(
      PdfPCell cell, String prefix, String value, Font font) {
    String normalized = trimToNull(value);
    if (normalized != null) {
      cell.addElement(new Phrase(prefix + normalized + "\n", font));
    }
  }

  /**
   * Normaliza texto removendo espaços externos e convertendo valores em branco para {@code null}.
   *
   * @param value texto de entrada
   * @return texto aparado ou {@code null} se nulo/em branco
   */
  public static String trimToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }

  private static void addLineIfPresent(PdfPCell cell, String text, Font font) {
    String normalized = trimToNull(text);
    if (normalized != null) {
      cell.addElement(new Phrase(normalized + "\n", font));
    }
  }

  private static String firstNonBlank(String primary, String secondary, String fallback) {
    String p = trimToNull(primary);
    if (p != null) {
      return p;
    }
    String s = trimToNull(secondary);
    return s != null ? s : fallback;
  }
}
