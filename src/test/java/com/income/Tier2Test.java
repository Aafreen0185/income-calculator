package com.income;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

public class Tier2Test {

    private IncomeItem withHistory(String type, String prior, String recent) {
        IncomeItem i = new IncomeItem();
        i.type = type;
        i.history = new History();
        i.history.priorYear = new BigDecimal(prior);
        i.history.recentYear = new BigDecimal(recent);
        return i;
    }

    private BenchmarkChecker.Row row() {
        BenchmarkChecker.Row r = new BenchmarkChecker.Row();
        r.occupation = "Software Developers";
        r.area = "National";
        r.keywords = new String[]{"software engineer", "developer"};
        r.p10 = new BigDecimal("77020");
        r.median = new BigDecimal("132270");
        r.p90 = new BigDecimal("208620");
        return r;
    }

    @Test
    void growingIncomeUsesTwoYearAverage() {
        ItemResult r = Converter.convert(withHistory("bonus", "10000", "14000"));
        assertEquals(new BigDecimal("1000.00"), r.monthly);
        assertNull(r.warning);
    }

    @Test
    void decliningIncomeUsesRecentYearAndFlags() {
        ItemResult r = Converter.convert(withHistory("overtime", "12000", "9000"));
        assertEquals(new BigDecimal("750.00"), r.monthly);
        assertNotNull(r.warning);
        assertTrue(r.warning.contains("DECLINING"));
    }

    @Test
    void flatIncomeIsNotDeclining() {
        ItemResult r = Converter.convert(withHistory("commission", "12000", "12000"));
        assertEquals(new BigDecimal("1000.00"), r.monthly);
        assertNull(r.warning);
    }

    @Test
    void negativeHistoryRejected() {
        ItemResult r = Converter.convert(withHistory("bonus", "-100", "5000"));
        assertFalse(r.isValid());
    }

    @Test
    void variableIncomeWithoutHistoryIsFlagged() {
        IncomeItem i = new IncomeItem();
        i.type = "overtime";
        i.amount = new BigDecimal("200");
        i.frequency = "bi-weekly";
        ItemResult r = Converter.convert(i);
        assertEquals(new BigDecimal("433.33"), r.monthly);
        assertNotNull(r.warning);
    }

    @Test
    void dtiAbove45IsFlagged() {
        BigDecimal debt = new BigDecimal("1900");
        BigDecimal income = new BigDecimal("2833.33");
        assertTrue(Underwriting.dtiTooHigh(debt, income));
        assertEquals(new BigDecimal("67.06"), Underwriting.dtiPercent(debt, income));
    }

    @Test
    void dtiExactly45IsNotFlagged() {
        assertFalse(Underwriting.dtiTooHigh(new BigDecimal("450"), new BigDecimal("1000.00")));
    }

    @Test
    void benchmarkInsideRangeHasNoFlags() {
        assertTrue(BenchmarkChecker.check(new BigDecimal("120000"), row()).isEmpty());
    }

    @Test
    void benchmarkBelowP10IsFlagged() {
        assertEquals(1, BenchmarkChecker.check(new BigDecimal("50000"), row()).size());
    }

    @Test
    void benchmarkAboveP90AndTwiceMedianIsFlaggedTwice() {
        assertEquals(2, BenchmarkChecker.check(new BigDecimal("300000"), row()).size());
    }

    @Test
    void jobTitleMatchesKeyword() {
        List<BenchmarkChecker.Row> rows = List.of(row());
        assertNotNull(BenchmarkChecker.find(rows, "Senior Software Engineer"));
        assertNull(BenchmarkChecker.find(rows, "Chef"));
    }
}