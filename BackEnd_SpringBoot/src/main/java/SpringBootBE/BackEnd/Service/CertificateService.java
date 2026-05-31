package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.model.Enrollment;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Tạo file PDF chứng chỉ hoàn thành khóa học.
 * NOTE: Để hỗ trợ đầy đủ tiếng Việt trong PDF, cần nhúng font Unicode (e.g. NotoSans.ttf).
 */
@Service
public class CertificateService {

    private static final Color DARK_BLUE  = new Color(26, 82, 118);
    private static final Color GOLD       = new Color(180, 140, 20);
    private static final Color LIGHT_GRAY = new Color(240, 240, 240);
    private static final Color TEXT_GRAY  = new Color(80, 80, 80);

    public byte[] generateCertificatePdf(Enrollment enrollment) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            // A4 landscape (842 x 595 pt)
            Rectangle pageSize = new Rectangle(PageSize.A4.getHeight(), PageSize.A4.getWidth());
            Document document = new Document(pageSize, 60, 60, 60, 60);
            PdfWriter writer = PdfWriter.getInstance(document, baos);
            document.open();

            String studentName  = enrollment.getUser()   != null ? enrollment.getUser().getUsername()          : "Hoc vien";
            String courseName   = enrollment.getCourse() != null ? enrollment.getCourse().getCourseName()       : "Khoa hoc";
            String completionDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            // --- Border decorations ---
            PdfContentByte cb = writer.getDirectContent();
            drawDecorations(cb, pageSize);

            // --- Content ---
            // Platform name (top)
            Font platformFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, GOLD);
            Paragraph platform = new Paragraph("KhoaHocOnl — Online Learning Platform", platformFont);
            platform.setAlignment(Element.ALIGN_CENTER);
            platform.setSpacingAfter(4);
            document.add(platform);

            // Horizontal rule (gold line via separator)
            LineSeparator goldLine = new LineSeparator(1.5f, 60f, GOLD, Element.ALIGN_CENTER, -2);
            document.add(new Chunk(goldLine));

            // Spacer
            document.add(Chunk.NEWLINE);

            // Main title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 38, DARK_BLUE);
            Paragraph title = new Paragraph("CHUNG CHI HOAN THANH", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingBefore(16);
            title.setSpacingAfter(10);
            document.add(title);

            // Sub-title
            Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA, 13, TEXT_GRAY);
            Paragraph subtitle = new Paragraph("CERTIFICATE OF COMPLETION", subtitleFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(22);
            document.add(subtitle);

            // "This certifies that"
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 14, TEXT_GRAY);
            Paragraph certify = new Paragraph("Chung nhan rang hoc vien", bodyFont);
            certify.setAlignment(Element.ALIGN_CENTER);
            certify.setSpacingAfter(6);
            document.add(certify);

            // Student name
            Font nameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 34, DARK_BLUE);
            Paragraph nameP = new Paragraph(studentName, nameFont);
            nameP.setAlignment(Element.ALIGN_CENTER);
            nameP.setSpacingAfter(8);
            document.add(nameP);

            // "has successfully completed the course"
            Paragraph completed = new Paragraph("da hoan thanh xuat sac khoa hoc", bodyFont);
            completed.setAlignment(Element.ALIGN_CENTER);
            completed.setSpacingAfter(8);
            document.add(completed);

            // Course name
            Font courseFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, GOLD);
            Paragraph courseP = new Paragraph(courseName, courseFont);
            courseP.setAlignment(Element.ALIGN_CENTER);
            courseP.setSpacingAfter(24);
            document.add(courseP);

            // Divider line
            LineSeparator line2 = new LineSeparator(0.8f, 50f, LIGHT_GRAY, Element.ALIGN_CENTER, -2);
            document.add(new Chunk(line2));
            document.add(Chunk.NEWLINE);

            // Completion date
            Font dateFont = FontFactory.getFont(FontFactory.HELVETICA, 11, TEXT_GRAY);
            Paragraph dateP = new Paragraph("Ngay hoan thanh: " + completionDate, dateFont);
            dateP.setAlignment(Element.ALIGN_CENTER);
            dateP.setSpacingAfter(30);
            document.add(dateP);

            // Signature section
            Font sigNameFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, DARK_BLUE);
            Font sigTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 11, TEXT_GRAY);

            PdfPTable sigTable = new PdfPTable(2);
            sigTable.setWidthPercentage(70);
            sigTable.setSpacingBefore(10);

            // Left: Platform seal
            PdfPCell leftCell = new PdfPCell();
            leftCell.setBorder(PdfPCell.NO_BORDER);
            leftCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            Paragraph sealLabel = new Paragraph("KhoaHocOnl", sigNameFont);
            sealLabel.setAlignment(Element.ALIGN_CENTER);
            Paragraph sealLine = new Paragraph("___________________", sigTitleFont);
            sealLine.setAlignment(Element.ALIGN_CENTER);
            Paragraph sealTitle = new Paragraph("Giam Doc Dao Tao", sigTitleFont);
            sealTitle.setAlignment(Element.ALIGN_CENTER);
            leftCell.addElement(sealLabel);
            leftCell.addElement(sealLine);
            leftCell.addElement(sealTitle);
            sigTable.addCell(leftCell);

            // Right: Student signature area
            PdfPCell rightCell = new PdfPCell();
            rightCell.setBorder(PdfPCell.NO_BORDER);
            rightCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            Paragraph stuLabel = new Paragraph(studentName, sigNameFont);
            stuLabel.setAlignment(Element.ALIGN_CENTER);
            Paragraph stuLine = new Paragraph("___________________", sigTitleFont);
            stuLine.setAlignment(Element.ALIGN_CENTER);
            Paragraph stuTitle = new Paragraph("Hoc Vien", sigTitleFont);
            stuTitle.setAlignment(Element.ALIGN_CENTER);
            rightCell.addElement(stuLabel);
            rightCell.addElement(stuLine);
            rightCell.addElement(stuTitle);
            sigTable.addCell(rightCell);

            document.add(sigTable);

            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Khong the tao chung chi PDF: " + e.getMessage(), e);
        }
    }

    private void drawDecorations(PdfContentByte cb, Rectangle page) {
        float w = page.getWidth();
        float h = page.getHeight();

        // Outer border — dark blue, 4pt
        cb.setColorStroke(DARK_BLUE);
        cb.setLineWidth(4f);
        cb.rectangle(15, 15, w - 30, h - 30);
        cb.stroke();

        // Inner border — gold, 1.5pt
        cb.setColorStroke(GOLD);
        cb.setLineWidth(1.5f);
        cb.rectangle(22, 22, w - 44, h - 44);
        cb.stroke();

        // Corner squares (decorative)
        cb.setColorFill(GOLD);
        float cs = 8f; // corner square size
        cb.rectangle(14, 14, cs, cs);
        cb.rectangle(w - 14 - cs, 14, cs, cs);
        cb.rectangle(14, h - 14 - cs, cs, cs);
        cb.rectangle(w - 14 - cs, h - 14 - cs, cs, cs);
        cb.fill();
    }
}
