package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Repository.CertificadoRepository;
import java.util.List;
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

@Service
@RequiredArgsConstructor
public class CertificadoService {

    private final CertificadoRepository certificadoRepository;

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
       public byte[] pdf(Certificado certificado) {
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
        documento.add(new Paragraph("Certificado de " + texto(certificado.getTipoCertificado()), fSub));
        documento.add(new Paragraph(" "));

        // 2. Datos del certificado y de la empresa
        PdfPTable datos = new PdfPTable(2);
        datos.setWidthPercentage(100);
        fila(datos, "Código", certificado.getCodigoCertificado(), fNegrita, fTexto);
        fila(datos, "Empresa", certificado.getEmpresa().getNombre(), fNegrita, fTexto);
        fila(datos, "Cédula jurídica", certificado.getEmpresa().getCedulaJuridica(), fNegrita, fTexto);
        fila(datos, "Fecha de emisión", fecha(certificado.getFechaEmision()), fNegrita, fTexto);
        fila(datos, "Fecha de vencimiento", fecha(certificado.getFechaVencimiento()), fNegrita, fTexto);
        fila(datos, "Estado", certificado.getEstado(), fNegrita, fTexto);
        documento.add(datos);
        documento.add(new Paragraph(" "));

        // 3. Datos de la medición (si existe)
        Medicion m = certificado.getMedicion();
        if (m != null) {
            documento.add(new Paragraph("Resultados de la medición", fNegrita));
            documento.add(new Paragraph(" "));
            PdfPTable medicion = new PdfPTable(2);
            medicion.setWidthPercentage(100);
            fila(medicion, "Equipo", m.getEquipoDescripcion(), fNegrita, fTexto);
            fila(medicion, "Número de serie", m.getNumeroSerie(), fNegrita, fTexto);
            fila(medicion, "kVp", numero(m.getKvp()), fNegrita, fTexto);
            fila(medicion, "mA", numero(m.getMa()), fNegrita, fTexto);
            fila(medicion, "Tiempo de exposición", numero(m.getTiempoExposicion()), fNegrita, fTexto);
            fila(medicion, "Dosis", numero(m.getDosis()), fNegrita, fTexto);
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

    private String fecha(LocalDate valor) {
        return valor == null ? "-" : valor.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String numero(BigDecimal valor) {
        return valor == null ? "-" : valor.toString();
    }
}
