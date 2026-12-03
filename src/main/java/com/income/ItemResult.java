package com.income;

import java.math.BigDecimal;

public class ItemResult {
    public final IncomeItem item;
    public final BigDecimal monthly; // null if rejected
    public final String formula;
    public final String error;       // null if OK
    public final String warning;     // null if nothing to flag

    private ItemResult(IncomeItem item, BigDecimal monthly, String formula,
                       String error, String warning) {
        this.item = item;
        this.monthly = monthly;
        this.formula = formula;
        this.error = error;
        this.warning = warning;
    }

    public static ItemResult ok(IncomeItem item, BigDecimal monthly, String formula) {
        return new ItemResult(item, monthly, formula, null, null);
    }

    public static ItemResult okWithWarning(IncomeItem item, BigDecimal monthly,
                                           String formula, String warning) {
        return new ItemResult(item, monthly, formula, null, warning);
    }

    public static ItemResult rejected(IncomeItem item, String error) {
        return new ItemResult(item, null, null, error, null);
    }

    public boolean isValid() {
        return error == null;
    }
}