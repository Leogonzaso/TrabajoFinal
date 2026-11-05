package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Producto;
import com.TrabajoFinal.Dto.FilaInventario;
import com.TrabajoFinal.Dto.ReporteInventario;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

/**
 * Exporta el reporte de inventario (HU-017) a PDF (OpenPDF) y Excel (Apache POI).
 */
@Service
public class ExportService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Mismas columnas para el PDF y el Excel
    private static final String[] COLUMNAS = {
        "Código", "Producto", "Categoría", "Ubicación", "Stock",
        "Mínimo", "Entradas", "Salidas", "Nivel"
    };

    /* ============================ EXCEL ============================ */

    public byte[] excel(ReporteInventario reporte) throws IOException {
        // try-with-resources para que el libro y el stream se cierren solos
        try (Workbook libro = new XSSFWorkbook();
                ByteArrayOutputStream salida = new ByteArrayOutputStream()) {

            Sheet hoja = libro.createSheet("Inventario");

            org.apache.poi.ss.usermodel.Font negrita = libro.createFont();
            negrita.setBold(true);

            // ---- Estilos de las celdas ----
            CellStyle titulo = libro.createCellStyle();
            org.apache.poi.ss.usermodel.Font fuenteTitulo = libro.createFont();
            fuenteTitulo.setBold(true);
            fuenteTitulo.setFontHeightInPoints((short) 14);
            titulo.setFont(fuenteTitulo);

            CellStyle encabezado = libro.createCellStyle();
            org.apache.poi.ss.usermodel.Font fuenteBlanca = libro.createFont();
            fuenteBlanca.setBold(true);
            fuenteBlanca.setColor(IndexedColors.WHITE.getIndex());
            encabezado.setFont(fuenteBlanca);
            encabezado.setFillForegroundColor(IndexedColors.GREY_80_PERCENT.getIndex());
            encabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Colores tipo semáforo para la columna Nivel
            CellStyle critico = estiloRelleno(libro, IndexedColors.ROSE);
            CellStyle bajo = estiloRelleno(libro, IndexedColors.LIGHT_YELLOW);
            CellStyle optimo = estiloRelleno(libro, IndexedColors.LIGHT_GREEN);

            // r lleva el número de fila donde vamos escribiendo
            int r = 0;
            Row filaTitulo = hoja.createRow(r++);
            Cell celdaTitulo = filaTitulo.createCell(0);
            celdaTitulo.setCellValue("Radiation Group - Reporte de inventario");
            celdaTitulo.setCellStyle(titulo);

            hoja.createRow(r++).createCell(0).setCellValue("Periodo: "
                    + reporte.getPeriodoDesde().format(FECHA) + " al "
                    + reporte.getPeriodoHasta().format(FECHA)
                    + "   |   Generado: " + LocalDateTime.now().format(FECHA_HORA));

            Row metricas = hoja.createRow(r++);
            metricas.createCell(0).setCellValue("Críticos: " + reporte.getCriticos());
            metricas.createCell(2).setCellValue("Stock bajo: " + reporte.getBajos());
            metricas.createCell(4).setCellValue("Óptimos: " + reporte.getOptimos());
            r++;

            // Encabezados de la tabla
            Row cabecera = hoja.createRow(r++);
            for (int i = 0; i < COLUMNAS.length; i++) {
                Cell c = cabecera.createCell(i);
                c.setCellValue(COLUMNAS[i]);
                c.setCellStyle(encabezado);
            }

            // Una fila de Excel por cada producto del reporte
            for (FilaInventario fila : reporte.getFilas()) {
                Producto p = fila.getProducto();
                Row row = hoja.createRow(r++);
                row.createCell(0).setCellValue(texto(p.getItem().getCodigo()));
                row.createCell(1).setCellValue(texto(p.getItem().getNombre()));
                row.createCell(2).setCellValue(texto(p.getItem().getCategoria()));
                row.createCell(3).setCellValue(texto(p.getUbicacion()));
                row.createCell(4).setCellValue(numero(p.getStockActual()));
                row.createCell(5).setCellValue(numero(p.getStockMinimo()));
                row.createCell(6).setCellValue(fila.getEntradas());
                row.createCell(7).setCellValue(fila.getSalidas());
                Cell nivel = row.createCell(8);
                nivel.setCellValue(fila.getNivelTexto());
                switch (fila.getNivel()) {
                    case "CRITICO":
                        nivel.setCellStyle(critico);
                        break;
                    case "BAJO":
                        nivel.setCellStyle(bajo);
                        break;
                    default:
                        nivel.setCellStyle(optimo);
                }
            }

            // Ajusta el ancho de cada columna al contenido
            for (int i = 0; i < COLUMNAS.length; i++) {
                hoja.autoSizeColumn(i);
            }

            libro.write(salida);
            return salida.toByteArray();
        }
    }

    private CellStyle estiloRelleno(Workbook libro, IndexedColors color) {
        CellStyle estilo = libro.createCellStyle();
        estilo.setFillForegroundColor(color.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estilo;
    }

    /* ============================= PDF ============================= */

    public byte[] pdf(ReporteInventario reporte) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        // Hoja A4 horizontal (rotate) porque la tabla tiene muchas columnas
        Document documento = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        PdfWriter.getInstance(documento, salida);
        documento.open();

        // Fuentes del documento
        Font fTitulo = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(34, 34, 34));
        Font fSub = new Font(Font.HELVETICA, 10, Font.NORMAL, new Color(100, 100, 100));
        Font fEncabezado = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
        Font fCelda = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

        documento.add(new Paragraph("Radiation Group - Reporte de inventario", fTitulo));
        documento.add(new Paragraph("Periodo: "
                + reporte.getPeriodoDesde().format(FECHA) + " al "
                + reporte.getPeriodoHasta().format(FECHA)
                + "    Generado: " + LocalDateTime.now().format(FECHA_HORA), fSub));
        documento.add(new Paragraph("Productos: " + reporte.getTotalProductos()
                + "    Críticos: " + reporte.getCriticos()
                + "    Stock bajo: " + reporte.getBajos()
                + "    Óptimos: " + reporte.getOptimos(), fSub));
        documento.add(new Paragraph(" "));

        // Tabla con una columna por cada elemento de COLUMNAS
        PdfPTable tabla = new PdfPTable(COLUMNAS.length);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{1.1f, 2.6f, 1.6f, 1.8f, 0.8f, 0.8f, 0.9f, 0.9f, 1.2f});

        for (String col : COLUMNAS) {
            PdfPCell c = new PdfPCell(new Phrase(col, fEncabezado));
            c.setBackgroundColor(new Color(34, 34, 34));
            c.setPadding(6);
            tabla.addCell(c);
        }

        for (FilaInventario fila : reporte.getFilas()) {
            Producto p = fila.getProducto();
            tabla.addCell(celda(texto(p.getItem().getCodigo()), fCelda, null));
            tabla.addCell(celda(texto(p.getItem().getNombre()), fCelda, null));
            tabla.addCell(celda(texto(p.getItem().getCategoria()), fCelda, null));
            tabla.addCell(celda(texto(p.getUbicacion()), fCelda, null));
            tabla.addCell(celda(String.valueOf(numero(p.getStockActual())), fCelda, null));
            tabla.addCell(celda(String.valueOf(numero(p.getStockMinimo())), fCelda, null));
            tabla.addCell(celda(String.valueOf(fila.getEntradas()), fCelda, null));
            tabla.addCell(celda(String.valueOf(fila.getSalidas()), fCelda, null));

            // La celda del nivel se pinta según el color del semáforo
            Color fondo;
            switch (fila.getNivel()) {
                case "CRITICO":
                    fondo = new Color(248, 215, 218);
                    break;
                case "BAJO":
                    fondo = new Color(255, 243, 205);
                    break;
                default:
                    fondo = new Color(209, 231, 221);
            }
            tabla.addCell(celda(fila.getNivelTexto(), fCelda, fondo));
        }

        documento.add(tabla);
        documento.close();
        return salida.toByteArray();
    }

    private PdfPCell celda(String valor, Font fuente, Color fondo) {
        PdfPCell c = new PdfPCell(new Phrase(valor, fuente));
        c.setPadding(5);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (fondo != null) {
            c.setBackgroundColor(fondo);
        }
        return c;
    }

    private String texto(String valor) {
        return valor == null ? "-" : valor;
    }

    private int numero(Integer valor) {
        return valor == null ? 0 : valor;
    }
}
