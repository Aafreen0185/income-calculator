package com.income;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class PaystubChecker {

    // YTD gross may differ from (pay per period x periods) by up to 5%
    public static final BigDecimal TOLERANCE = new BigDecimal("0.05");

    public static List<String> check(Paystub p) {
        List<String> flags = new ArrayList<>();
        if (p.grossPerPeriod == null || p.ytdGross == null
                || p.periodsSoFar == null || p.frequency == null) {
            flags.add("Paystub is missing fields (need frequency, gross per period, periods so far, YTD gross). Cross-check skipped.");
            return flags;
        }
        BigDecimal expected = p.grossPerPeriod.multiply(BigDecimal.valueOf(p.periodsSoFar));
        BigDecimal diff = p.ytdGross.subtract(expected).abs();
        if (diff.compareTo(expected.multiply(TOLERANCE)) > 0) {
            String pct = expected.signum() == 0 ? "n/a"
                    : diff.multiply(BigDecimal.valueOf(100))
                            .divide(expected, 1, RoundingMode.HALF_UP).toPlainString() + "%";
            flags.add("Paystub YTD gross " + p.ytdGross.toPlainString()
                    + " does not match pay per period x periods ("
                    + p.grossPerPeriod.toPlainString() + " x " + p.periodsSoFar
                    + " = " + expected.toPlainString() + "), off by " + pct);
        }
        return flags;
    }

    // Auto-fill: the paystub becomes one base pay item
    public static IncomeItem toIncomeItem(Paystub p) {
        if (p.grossPerPeriod == null || p.frequency == null) return null;
        IncomeItem item = new IncomeItem();
        item.type = "base";
        item.amount = p.grossPerPeriod;
        item.frequency = p.frequency;
        return item;
    }

    // Called by Main: reads the applicant's paystub (if any), adds its income, collects flags
    public static void apply(Applicant app, List<IncomeItem> items, List<String> flags) {
        if (app.paystub == null || app.paystub.isBlank()) return;
        try {
            Paystub p = PaystubReader.read(app.paystub);
            System.out.println("Paystub auto-fill from " + app.paystub + ": gross/period "
                    + p.grossPerPeriod + ", periods so far " + p.periodsSoFar
                    + ", YTD " + p.ytdGross + ", frequency " + p.frequency);
            flags.addAll(check(p));
            IncomeItem item = toIncomeItem(p);
            if (item != null) items.add(item);
        } catch (IOException e) {
            flags.add("Could not read paystub " + app.paystub + ": " + e.getMessage());
        }
    }
}