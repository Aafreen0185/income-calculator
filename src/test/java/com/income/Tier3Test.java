package com.income;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class Tier3Test {

    private Paystub stub(String gross, Integer periods, String ytd, String freq) {
        Paystub p = new Paystub();
        p.grossPerPeriod = gross == null ? null : new BigDecimal(gross);
        p.periodsSoFar = periods;
        p.ytdGross = ytd == null ? null : new BigDecimal(ytd);
        p.frequency = freq;
        return p;
    }

    @Test
    void consistentPaystubHasNoFlags() {
        assertTrue(PaystubChecker.check(stub("4000.00", 12, "48000.00", "bi-weekly")).isEmpty());
    }

    @Test
    void smallDifferenceWithinToleranceIsOk() {
        assertTrue(PaystubChecker.check(stub("4000.00", 12, "48500.00", "bi-weekly")).isEmpty());
    }

    @Test
    void bigMismatchIsFlagged() {
        var flags = PaystubChecker.check(stub("4000.00", 12, "36000.00", "bi-weekly"));
        assertEquals(1, flags.size());
        assertTrue(flags.get(0).contains("YTD"));
    }

    @Test
    void missingFieldsAreFlagged() {
        assertEquals(1, PaystubChecker.check(stub("4000.00", null, "48000.00", "bi-weekly")).size());
    }

    @Test
    void paystubFillsTheCalculator() {
        IncomeItem item = PaystubChecker.toIncomeItem(stub("4000.00", 12, "48000.00", "bi-weekly"));
        assertEquals(new BigDecimal("8666.67"), Converter.convert(item).monthly);
    }

    @Test
    void parsesPaystubText() {
        Paystub p = PaystubReader.parse("Employee: A B\nPay frequency: weekly\nPeriods so far: 5\n"
                + "Gross pay this period: 1,000.50\nYTD gross: 5,002.50\n");
        assertEquals(new BigDecimal("1000.50"), p.grossPerPeriod);
        assertEquals(new BigDecimal("5002.50"), p.ytdGross);
        assertEquals(Integer.valueOf(5), p.periodsSoFar);
        assertEquals("weekly", p.frequency);
    }

    @Test
    void pdfRoundTrip(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("s.pdf");
        MakeSamples.writePdf(f, MakeSamples.stub("Test Person", "48000.00"));
        Paystub p = PaystubReader.read(f.toString());
        assertEquals(new BigDecimal("4000.00"), p.grossPerPeriod);
        assertEquals(Integer.valueOf(12), p.periodsSoFar);
        assertEquals("bi-weekly", p.frequency);
        assertTrue(PaystubChecker.check(p).isEmpty());
    }
}