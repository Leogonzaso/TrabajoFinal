package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Repository.CertificadoRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.TrabajoFinal.Domain.Medicion;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

@Service
@RequiredArgsConstructor
public class CertificadoService {

    private final CertificadoRepository certificadoRepository;
    private final MessageSource mensajes;

    @Transactional(readOnly = true)
    public List<Certificado> getCertificados(Empresa empresa) {
        return certificadoRepository.findByEmpresaAndEstadoOrderByFechaEmisionDesc(empresa, Certificado.APROBADO);
    }
      @Transactional(readOnly = true)
    public Certificado getCertificado(Long idCertificado, Empresa empresa) {
        Certificado certificado = certificadoRepository.findById(idCertificado).orElseThrow(
                () -> new IllegalArgumentException("El certificado no existe."));
        if (!certificado.getEmpresa().getIdEmpresa().equals(empresa.getIdEmpresa())) {
            throw new IllegalArgumentException("El certificado no pertenece a su empresa.");
        }
        if (!Certificado.APROBADO.equals(certificado.getEstado())) {
            throw new IllegalArgumentException("El certificado todavía no está aprobado.");
        }
        return certificado;
    }

    // Genera el certificado aprobado en el idioma de la sesión.
    public byte[] pdf(Certificado certificado, Locale locale) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(documento, salida);
        documento.open();

        // Fuentes del documento
        Font fTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(34, 34, 34));
        Font fSub = new Font(Font.HELVETICA, 11, Font.NORMAL, new Color(100, 100, 100));
        Font fNegrita = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
        Font fTexto = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);

        // 1. Encabezado
        documento.add(new Paragraph("Radiation Group", fTitulo));
        String tipo = certificado.getTipoCertificado();
        if ("Buen Funcionamiento".equals(tipo)) {
            tipo = etiqueta("certificados.tipo.buenFuncionamiento", locale);
        }
        documento.add(new Paragraph(mensajes.getMessage("certificados.pdf.titulo", new Object[]{texto(tipo)}, locale), fSub));
        documento.add(new Paragraph(" "));

        // 2. Datos del certificado y de la empresa
        PdfPTable datos = new PdfPTable(2);
        datos.setWidthPercentage(100);
        fila(datos, etiqueta("tabla.codigo", locale), certificado.getCodigoCertificado(), fNegrita, fTexto);
        fila(datos, etiqueta("tabla.empresa", locale), certificado.getEmpresa().getNombre(), fNegrita, fTexto);
        fila(datos, etiqueta("empresa.cedulaJuridica", locale), certificado.getEmpresa().getCedulaJuridica(), fNegrita, fTexto);
        fila(datos, etiqueta("tabla.emision", locale), fecha(certificado.getFechaEmision(), locale), fNegrita, fTexto);
        fila(datos, etiqueta("tabla.vencimiento", locale), fecha(certificado.getFechaVencimiento(), locale), fNegrita, fTexto);
        fila(datos, etiqueta("tabla.estado", locale), etiqueta("certificados.aprobado", locale), fNegrita, fTexto);
        documento.add(datos);
        documento.add(new Paragraph(" "));

        // 3. Datos de la medición (si existe)
        Medicion m = certificado.getMedicion();
        if (m != null) {
            documento.add(new Paragraph(etiqueta("certificados.pdf.resultados", locale), fNegrita));
            documento.add(new Paragraph(" "));
            PdfPTable medicion = new PdfPTable(2);
            medicion.setWidthPercentage(100);
            fila(medicion, etiqueta("tabla.equipo", locale), m.getEquipoDescripcion(), fNegrita, fTexto);
            fila(medicion, etiqueta("supervisor.detalle.numeroSerie", locale), m.getNumeroSerie(), fNegrita, fTexto);
            fila(medicion, "kVp", numero(m.getKvp()), fNegrita, fTexto);
            fila(medicion, "mA", numero(m.getMa()), fNegrita, fTexto);
            fila(medicion, etiqueta("mediciones.tiempoExposicion", locale), numero(m.getTiempoExposicion()), fNegrita, fTexto);
            fila(medicion, etiqueta("certificados.dosis", locale), numero(m.getDosis()), fNegrita, fTexto);
            documento.add(medicion);
        }

        documento.close();
        return salida.toByteArray();
    }

    private void fila(PdfPTable tabla, String etiqueta, String valor, Font fEtiqueta, Font fValor) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fEtiqueta));
        c1.setPadding(6);
        c1.setBackgroundColor(new Color(240, 240, 240));
        tabla.addCell(c1);
        PdfPCell c2 = new PdfPCell(new Phrase(texto(valor), fValor));
        c2.setPadding(6);
        tabla.addCell(c2);
    }

    private String texto(String valor) {
        return valor == null ? "-" : valor;
    }

    // Da formato a la fecha según el idioma del certificado.
    private String fecha(LocalDate valor, Locale locale) {
        return valor == null ? "-" : valor.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale));
    }

    // Busca el texto de la etiqueta en el catálogo del idioma solicitado.
    private String etiqueta(String clave, Locale locale) {
        return mensajes.getMessage(clave, null, locale);
    }

    private String numero(BigDecimal valor) {
        return valor == null ? "-" : valor.toString();
    }
}
