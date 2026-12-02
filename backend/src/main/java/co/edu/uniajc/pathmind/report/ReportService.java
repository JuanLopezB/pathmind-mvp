package co.edu.uniajc.pathmind.report;

import co.edu.uniajc.pathmind.catalog.Program;
import co.edu.uniajc.pathmind.recommendation.Recommendation;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    public byte[] recommendationsPdf(String studentName, List<Recommendation> list) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 36, 36);
        PdfWriter.getInstance(doc, out);
        doc.open();
        doc.add(new Paragraph("PathMind - Programas recomendados", new Font(Font.HELVETICA, 16, Font.BOLD)));
        doc.add(new Paragraph("Estudiante: " + studentName));
        doc.add(new Paragraph("Es un apoyo para explorar opciones; no reemplaza la orientación escolar.",
                new Font(Font.HELVETICA, 9, Font.ITALIC)));
        PdfPTable table = new PdfPTable(new float[]{1f, 3f, 3f, 1.3f, 5f});
        table.setWidthPercentage(100);
        table.setSpacingBefore(12);
        table.setHeaderRows(1);
        for (String h : new String[]{"Afinidad", "Programa", "Institución", "Modalidad", "Explicación"}) {
            table.addCell(new Phrase(h, new Font(Font.HELVETICA, 10, Font.BOLD)));
        }
        Font body = new Font(Font.HELVETICA, 9);
        for (Recommendation r : list) {
            for (String v : new String[]{r.affinity() + " %", r.program().getName(),
                    r.program().getUniversity().getName(), r.program().getModality().getLabel(), r.explanation()}) {
                table.addCell(new Phrase(v, body));
            }
        }
        doc.add(table);
        doc.close();
        return out.toByteArray();
    }

    public byte[] recommendationsExcel(List<Recommendation> list) {
        String[] header = {"Afinidad", "Programa", "Institución", "Área", "Modalidad", "Explicación"};
        return workbook("Recomendaciones", header, list.stream().map(r -> new Object[]{r.affinity(),
                r.program().getName(), r.program().getUniversity().getName(), r.program().getArea().getName(),
                r.program().getModality().getLabel(), r.explanation()}).toList());
    }

    public byte[] programsExcel(List<Program> list) {
        String[] header = {"Programa", "Institución", "Ciudad", "Área", "Modalidad", "Semestres", "Costo semestre", "Fuente", "Activo"};
        return workbook("Programas", header, list.stream().map(p -> new Object[]{p.getName(),
                p.getUniversity().getName(), p.getUniversity().getCity(), p.getArea().getName(),
                p.getModality().getLabel(), p.getSemesters(), p.getSemesterCost().doubleValue(), p.getSource(),
                p.isActive() ? "Sí" : "No"}).toList());
    }

    /** Los textos se escriben como celdas de texto, nunca como formulas. */
    private byte[] workbook(String name, String[] header, List<Object[]> rows) {
        try (Workbook book = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = book.createSheet(name);
            CellStyle bold = book.createCellStyle();
            org.apache.poi.ss.usermodel.Font font = book.createFont();
            font.setBold(true);
            bold.setFont(font);
            Row head = sheet.createRow(0);
            for (int i = 0; i < header.length; i++) {
                Cell c = head.createCell(i);
                c.setCellValue(header[i]);
                c.setCellStyle(bold);
            }
            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                Object[] values = rows.get(r);
                for (int i = 0; i < values.length; i++) {
                    if (values[i] instanceof Number n) row.createCell(i).setCellValue(n.doubleValue());
                    else row.createCell(i).setCellValue(String.valueOf(values[i]));
                }
            }
            for (int i = 0; i < header.length; i++) sheet.setColumnWidth(i, (i == header.length - 1 ? 60 : 24) * 256);
            sheet.createFreezePane(0, 1);
            book.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
