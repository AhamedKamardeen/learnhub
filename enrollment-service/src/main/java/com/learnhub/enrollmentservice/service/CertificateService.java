package com.learnhub.enrollmentservice.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
public class CertificateService {

    public byte[] generateCertificate(String studentName, String courseTitle, java.time.LocalDateTime completedAt) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try (PdfWriter writer = new PdfWriter(out);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc, PageSize.A4.rotate())) {

            document.setMargins(40, 40, 40, 40);

            Paragraph border = new Paragraph()
                    .setBorder(new SolidBorder(ColorConstants.DARK_GRAY, 3))
                    .setHeight(UnitValue.createPercentValue(100));
            document.add(border);

            document.add(new Paragraph("LearnHub")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(20)
                    .setBold()
                    .setFontColor(ColorConstants.DARK_GRAY)
                    .setMarginTop(-500));

            document.add(new Paragraph("Certificate of Completion")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(32)
                    .setBold()
                    .setMarginTop(20));

            document.add(new Paragraph("This certifies that")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(14)
                    .setMarginTop(30));

            document.add(new Paragraph(studentName)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(26)
                    .setBold()
                    .setFontColor(ColorConstants.BLUE)
                    .setMarginTop(10));

            document.add(new Paragraph("has successfully completed the course")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(14)
                    .setMarginTop(20));

            document.add(new Paragraph(courseTitle)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(22)
                    .setBold()
                    .setMarginTop(10));

            String dateStr = completedAt != null
                    ? completedAt.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))
                    : "";
            document.add(new Paragraph("Completed on " + dateStr)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(12)
                    .setFontColor(ColorConstants.GRAY)
                    .setMarginTop(40));

        } catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

        return out.toByteArray();
    }
}
