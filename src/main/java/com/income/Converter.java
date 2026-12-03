package com.income;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

public class Converter {

    private static final Set<String> TYPES =
            Set.of("base", "overtime", "bonus", "commission", "rental", "other");
    private static final Set<String> VARIABLE = Set.of("overtime", "bonus", "commission");

    public static ItemResult convert(IncomeItem item) {
        if (item.type == null || !TYPES.contains(item.type.trim().toLowerCase())) {
            return ItemResult.rejected(item, "Unknown income type: " + item.type);
        }
        String type = item.type.trim().toLowerCase();
        boolean variable = VARIABLE.contains(type);

        // Tier 2: variable income with 2 years of history gets averaged
        if (variable && item.history != null) {
            return averageHistory(item);
        }

        ItemResult r = convertFaceValue(item);

        // Variable income with no history: still counted, but flagged
        if (variable && r.isValid()) {
            return ItemResult.okWithWarning(item, r.monthly, r.formula,
                    "No 2-year history for " + type + ", counted at face value. Ask for 2 years of records.");
        }
        return r;
    }

    private static ItemResult averageHistory(IncomeItem item) {
        History h = item.history;
        if (h.priorYear == null || h.recentYear == null) {
            return ItemResult.rejected(item, "History needs both priorYear and recentYear");
        }
        if (h.priorYear.signum() < 0 || h.recentYear.signum() < 0) {
            return ItemResult.rejected(item, "Negative amount in history");
        }
        String prior = h.priorYear.toPlainString();
        String recent = h.recentYear.toPlainString();

        if (h.recentYear.compareTo(h.priorYear) < 0) {
            BigDecimal m = h.recentYear.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);
            return ItemResult.okWithWarning(item, m,
                    recent + " / 12 (most recent year only)",
                    "DECLINING " + item.type + ": fell from " + prior + " to " + recent
                            + ". Used the recent year only.");
        }
        BigDecimal m = h.priorYear.add(h.recentYear)
                .divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);
        return ItemResult.ok(item, m, "(" + prior + " + " + recent + ") / 24");
    }

    private static ItemResult convertFaceValue(IncomeItem item) {
        if (item.amount == null) {
            return ItemResult.rejected(item, "Missing amount");
        }
        if (item.amount.signum() < 0) {
            return ItemResult.rejected(item, "Negative amount: " + item.amount.toPlainString());
        }
        if (item.frequency == null) {
            return ItemResult.rejected(item, "Missing frequency");
        }

        String freq = item.frequency.trim().toLowerCase();
        String amt = item.amount.toPlainString();

        switch (freq) {
            case "annual":
                return ok(item, item.amount, 1, 12, amt + " / 12");
            case "weekly":
                return ok(item, item.amount, 52, 12, amt + " x 52 / 12");
            case "bi-weekly":
                return ok(item, item.amount, 26, 12, amt + " x 26 / 12");
            case "semi-monthly":
                return ok(item, item.amount, 24, 12, amt + " x 24 / 12");
            case "monthly":
                return ok(item, item.amount, 1, 1, amt + " (already monthly)");
            case "hourly":
                if (item.hoursPerWeek == null || item.hoursPerWeek.signum() <= 0) {
                    return ItemResult.rejected(item, "Hourly pay needs hours per week");
                }
                BigDecimal weekly = item.amount.multiply(item.hoursPerWeek);
                String f = amt + " x " + item.hoursPerWeek.toPlainString() + " x 52 / 12";
                return ok(item, weekly, 52, 12, f);
            default:
                return ItemResult.rejected(item, "Unknown frequency: " + item.frequency);
        }
    }

    // value x multiplier / divisor, rounded once at the end to 2 decimals
    private static ItemResult ok(IncomeItem item, BigDecimal value, int multiplier,
                                 int divisor, String formula) {
        BigDecimal monthly = value
                .multiply(BigDecimal.valueOf(multiplier))
                .divide(BigDecimal.valueOf(divisor), 2, RoundingMode.HALF_UP);
        return ItemResult.ok(item, monthly, formula);
    }
}