package com.income;

import java.math.BigDecimal;

public class ItemResult {
    public final IncomeItem item;
    public final BigDecimal monthly; // null if rejected
    public final String formula;
    public final String error;       // null if OK

    private ItemResult(IncomeItem item, BigDecimal monthly, String formula, String error) {
        this.item = item;
        this.monthly = monthly;
        this.formula = formula;
        this.error = error;
    }

    public static ItemResult ok(IncomeItem item, BigDecimal monthly, String formula) {
        return new ItemResult(item, monthly, formula, null);
    }

    public static ItemResult rejected(IncomeItem item, String error) {
        return new ItemResult(item, null, null, error);
    }

    public boolean isValid() {
        return error == null;
    }
}