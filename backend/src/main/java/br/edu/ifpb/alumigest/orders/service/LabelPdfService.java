package br.edu.ifpb.alumigest.orders.service;

import br.edu.ifpb.alumigest.budgets.config.CompanyProperties;
import br.edu.ifpb.alumigest.common.exception.BusinessException;
import br.edu.ifpb.alumigest.common.port.CompanyBranding;
import br.edu.ifpb.alumigest.common.port.CompanySettingsQueryPort;
import br.edu.ifpb.alumigest.orders.domain.Order;
import br.edu.ifpb.alumigest.orders.service.pdf.ThermalLabelData;
import br.edu.ifpb.alumigest.orders.service.pdf.ThermalLabelDataResolver;
import br.edu.ifpb.alumigest.orders.service.pdf.ThermalLabelPdfRenderer;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Serviço orquestrador responsável pela geração de etiquetas adesivas térmicas em PDF (100mm x 60mm).
 * Coordena a resolução de dados da O.S. e a renderização do layout térmico OpenPDF.
 * Gera uma página dedicada para cada exemplar físico de esquadria de uma Ordem de Serviço.
 * US-17.1 — Serviço LabelPdfService com layout térmico industrial (#448).
 */
@Service
public class LabelPdfService {

    private static final Logger log = LoggerFactory.getLogger(LabelPdfService.class);

    /** Largura da etiqueta térmica em pontos (100 mm = 283.46 pt). */
    public static final float LARGURA_ETIQUETA_PT = 283.46f;
    /** Altura da etiqueta térmica em pontos (60 mm = 170.08 pt). */
    public static final float ALTURA_ETIQUETA_PT = 170.08f;

    private static final float MARGEM_ESQUERDA = 7.0f;
    private static final float MARGEM_DIREITA = 3.0f;
    private static final float MARGEM_SUPERIOR = 5.0f;
    private static final float MARGEM_INFERIOR = 2.0f;

    private final ThermalLabelDataResolver dataResolver;
    private final ThermalLabelPdfRenderer pdfRenderer;

    @Autowired
    public LabelPdfService(ThermalLabelDataResolver dataResolver, ThermalLabelPdfRenderer pdfRenderer) {
        this.dataResolver = dataResolver;
        this.pdfRenderer = pdfRenderer;
    }

    public LabelPdfService(CompanySettingsQueryPort companySettingsQueryPort) {
        this(new ThermalLabelDataResolver(companySettingsQueryPort), new ThermalLabelPdfRenderer());
    }

    /**
     * Construtor de compatibilidade para consumidores legados com {@link CompanyProperties}.
     *
     * @param companyProps propriedades estáticas da empresa
     */
    public LabelPdfService(CompanyProperties companyProps) {
        this(toLegacyQueryPort(companyProps));
    }

    private static CompanySettingsQueryPort toLegacyQueryPort(CompanyProperties companyProps) {
        if (companyProps == null) {
            return null;
        }
        return () -> new CompanyBranding(
                companyProps.getRazaoSocial(),
                companyProps.getRazaoSocial(),
                companyProps.getCnpj(),
                companyProps.getInscricaoEstadual(),
                companyProps.getTelefone(),
                null,
                null,
                companyProps.getEndereco(),
                companyProps.getCidadeUf()
        );
    }

    /**
     * Gera o documento PDF com etiquetas adesivas térmicas (100mm x 60mm) para todos os
     * exemplares físicos dos itens de uma ordem de serviço.
     *
     * @param order ordem de serviço de origem
     * @return array de bytes contendo o PDF gerado
     * @throws NullPointerException se order for nulo
     * @throws BusinessException se order não tiver itens ou ocorrer erro de geração
     */
    public byte[] gerarEtiquetas(Order order) {
        return gerarEtiquetas(order, null);
    }

    /**
     * Gera o documento PDF com etiquetas adesivas térmicas (100mm x 60mm) para os
     * exemplares físicos de uma ordem de serviço, com suporte a filtro opcional por item.
     *
     * @param order  ordem de serviço de origem
     * @param itemId identificador opcional de um item específico para filtragem
     * @return array de bytes contendo o PDF gerado
     * @throws NullPointerException se order for nulo
     * @throws BusinessException se order não tiver itens ou ocorrer erro de geração
     */
    public byte[] gerarEtiquetas(Order order, UUID itemId) {
        return gerarEtiquetas(order, itemId, null);
    }

    /**
     * Gera o documento PDF com etiquetas adesivas térmicas (100mm x 60mm) para os
     * exemplares físicos de uma ordem de serviço, considerando folhas customizadas pelo operador.
     *
     * @param order               ordem de serviço de origem
     * @param itemId              identificador opcional de um item específico para filtragem
     * @param customLeavesPerItem mapa opcional de quantidade customizada de folhas por item
     * @return array de bytes contendo o PDF gerado
     */
    public byte[] gerarEtiquetas(Order order, UUID itemId, Map<UUID, Integer> customLeavesPerItem) {
        List<ThermalLabelData> etiquetas = dataResolver.resolveLabels(order, itemId, customLeavesPerItem);
        return gerarEtiquetasDeDados(etiquetas);
    }

    /**
     * Gera o documento PDF com etiquetas adesivas térmicas (100mm x 60mm) a partir de uma lista
     * de snapshots de dados de etiquetas térmicas.
     *
     * @param etiquetas lista de dados das etiquetas a serem impressas
     * @return array de bytes contendo o PDF gerado
     */
    public byte[] gerarEtiquetasDeDados(List<ThermalLabelData> etiquetas) {
        if (etiquetas == null || etiquetas.isEmpty()) {
            throw new BusinessException("Nenhuma etiqueta disponível para geração.");
        }

        Rectangle pageSize = new Rectangle(LARGURA_ETIQUETA_PT, ALTURA_ETIQUETA_PT);
        Document document = new Document(pageSize, MARGEM_ESQUERDA, MARGEM_DIREITA,
                MARGEM_SUPERIOR, MARGEM_INFERIOR);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PdfWriter.getInstance(document, out);
            document.open();

            float larguraUtil = LARGURA_ETIQUETA_PT - MARGEM_ESQUERDA - MARGEM_DIREITA;

            for (int i = 0; i < etiquetas.size(); i++) {
                if (i > 0) {
                    document.newPage();
                }
                PdfPTable card = pdfRenderer.renderLabelCard(etiquetas.get(i), larguraUtil);
                document.add(card);
            }

            document.close();
            log.info("PDF de etiquetas térmicas gerado com sucesso: {} páginas", etiquetas.size());
            return out.toByteArray();
        } catch (DocumentException e) {
            log.error("Erro ao estruturar documento PDF de etiquetas térmicas: {}", e.getMessage(), e);
            throw new BusinessException("Falha na geração do documento PDF de etiquetas térmicas.", e);
        } catch (IOException e) {
            log.error("Erro de I/O na geração do PDF de etiquetas térmicas: {}", e.getMessage(), e);
            throw new BusinessException("Falha de I/O ao gerar PDF de etiquetas.", e);
        } finally {
            if (document.isOpen()) {
                try {
                    document.close();
                } catch (Exception e) {
                    log.debug("Exceção ignorada ao fechar Document defensivamente: {}", e.getMessage());
                }
            }
        }
    }
}
