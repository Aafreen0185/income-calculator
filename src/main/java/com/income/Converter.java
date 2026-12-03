package com.income;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Set;

public class Converter {

    private static final Set<String> TYPES =
            Set.of("base", "overtime", "bonus", "commission", "rental", "other");

    public static ItemResult convert(IncomeItem item) {
        // ---- validation ----
        if (item.type == null || !TYPES.contains(item.type.trim().toLowerCase())) {
            return ItemResult.rejected(item, "Unknown income type: " + item.type);
        }
        if (item.amount == null) {
            return ItemResult.rejected(item, "Missing amount");
        }
        if (item.amount.signum() < 0) {
            return ItemResult.rejected(item, "Negative amount: " + item.amount.toPlainString());
        }
        if (item.frequency == null) {
            return ItemResult.rejected(item, "Missing frequency");
        }

        // ---- conversion ----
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