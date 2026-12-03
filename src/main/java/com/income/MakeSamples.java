package com.income;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

// Creates fake paystub PDFs. All data is made up.
public class MakeSamples {

    public static void main(String[] args) throws Exception {
        writePdf(Path.of("samples/paystub_good.pdf"), stub("Priya Demo", "48000.00"));
        writePdf(Path.of("samples/paystub_bad.pdf"), stub("Sam Demo", "36000.00"));
        System.out.println("Wrote samples/paystub_good.pdf and samples/paystub_bad.pdf");
    }

    // 4000 bi-weekly x 12 periods = 48000 expected YTD
    public static List<String> stub(String employee, String ytd) {
        return List.of(
                "SAMPLE PAYSTUB - FAKE DATA FOR TESTING ONLY",
                "Employee: " + employee,
                "Employer: Demo Corp",
                "Pay frequency: bi-weekly",
                "Periods so far: 12",
                "Gross pay this period: 4000.00",
                "YTD gross: " + ytd);
    }

    public static void writePdf(Path path, List<String> lines) throws IOException {
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                cs.beginText();
                cs.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                cs.setLeading(18);
                cs.newLineAtOffset(50, 750);
                for (String line : lines) {
                    cs.showText(line);
                    cs.newLine();
                }
                cs.endText();
            }
            doc.save(path.toFile());
        }
    }
}