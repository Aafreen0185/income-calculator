package com.income;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ConverterTest {

    private IncomeItem item(String type, String amount, String freq, String hours) {
        IncomeItem i = new IncomeItem();
        i.type = type;
        i.amount = new BigDecimal(amount);
        i.frequency = freq;
        if (hours != null) i.hoursPerWeek = new BigDecimal(hours);
        return i;
    }

    @Test
    void annualA1() {
        ItemResult r = Converter.convert(item("base", "84000", "annual", null));
        assertEquals(new BigDecimal("7000.00"), r.monthly);
    }

    @Test
    void hourlyA2() {
        ItemResult r = Converter.convert(item("base", "25", "hourly", "40"));
        assertEquals(new BigDecimal("4333.33"), r.monthly);
    }

    @Test
    void biWeeklyA3() {
        ItemResult r = Converter.convert(item("base", "2400", "bi-weekly", null));
        assertEquals(new BigDecimal("5200.00"), r.monthly);
    }

    @Test
    void weeklyAndSemiMonthly() {
        assertEquals(new BigDecimal("4333.33"),
                Converter.convert(item("base", "1000", "weekly", null)).monthly);
        assertEquals(new BigDecimal("3000.00"),
                Converter.convert(item("base", "1500", "semi-monthly", null)).monthly);
    }

    @Test
    void monthlyStaysAsIs() {
        assertEquals(new BigDecimal("800.00"),
                Converter.convert(item("rental", "800", "monthly", null)).monthly);
    }

    @Test
    void negativeAmountRejected() {
        ItemResult r = Converter.convert(item("bonus", "-500", "annual", null));
        assertFalse(r.isValid());
    }

    @Test
    void unknownFrequencyRejected() {
        ItemResult r = Converter.convert(item("base", "1000", "yearly", null));
        assertFalse(r.isValid());
    }

    @Test
    void hourlyWithoutHoursRejected() {
        ItemResult r = Converter.convert(item("base", "25", "hourly", null));
        assertFalse(r.isValid());
    }

    @Test
    void totalSkipsRejectedItems() {
        List<IncomeItem> items = List.of(
                item("base", "84000", "annual", null),
                item("bonus", "-500", "annual", null));
        BigDecimal total = IncomeCalculator.total(IncomeCalculator.convertAll(items));
        assertEquals(new BigDecimal("7000.00"), total);
    }
}