package com.income;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class Underwriting {

    public static final BigDecimal DTI_LIMIT = new BigDecimal("0.45");

    // Sums valid (positive) debt payments only
    public static BigDecimal totalDebt(List<Debt> debts) {
        BigDecimal sum = BigDecimal.ZERO.setScale(2);
        if (debts == null) return sum;
        for (Debt d : debts) {
            if (d.monthly != null && d.monthly.signum() > 0) {
                sum = sum.add(d.monthly);
            }
        }
        return sum;
    }

    // DTI as a percentage with 2 decimals, or null if income is zero
    public static BigDecimal dtiPercent(BigDecimal debt, BigDecimal income) {
        if (income.signum() == 0) return null;
        return debt.multiply(BigDecimal.valueOf(100))
                .divide(income, 2, RoundingMode.HALF_UP);
    }

    // Compared exactly (no rounding), so 45.00% itself is not flagged
    public static boolean dtiTooHigh(BigDecimal debt, BigDecimal income) {
        if (income.signum() == 0) return debt.signum() > 0;
        return debt.compareTo(income.multiply(DTI_LIMIT)) > 0;
    }
}