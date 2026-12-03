package com.income;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class PaystubReader {

    public static Paystub read(String path) throws IOException {
        try (PDDocument doc = Loader.loadPDF(new File(path))) {
            String text = new PDFTextStripper().getText(doc);
            return parse(text);
        }
    }

    // Looks for "Label: value" lines. Anything not found stays null.
    public static Paystub parse(String text) {
        Paystub p = new Paystub();
        p.employee = find(text, "Employee:\\s*(.+)");
        p.frequency = find(text, "Pay frequency:\\s*(\\S+)");
        try {
            String g = find(text, "Gross pay this period:\\s*\\$?([0-9.,]+)");
            String y = find(text, "YTD gross:\\s*\\$?([0-9.,]+)");
            String n = find(text, "Periods so far:\\s*(\\d+)");
            if (g != null) p.grossPerPeriod = new BigDecimal(g.replace(",", ""));
            if (y != null) p.ytdGross = new BigDecimal(y.replace(",", ""));
            if (n != null) p.periodsSoFar = Integer.valueOf(n);
        } catch (NumberFormatException e) {
            // leave the bad field null, the checker will flag it
        }
        return p;
    }

    private static String find(String text, String regex) {
        Matcher m = Pattern.compile(regex).matcher(text);
        return m.find() ? m.group(1).trim() : null;
    }
}