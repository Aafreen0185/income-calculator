package com.income;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class IncomeCalculator {

    public static List<ItemResult> convertAll(List<IncomeItem> items) {
        List<ItemResult> results = new ArrayList<>();
        for (IncomeItem item : items) {
            results.add(Converter.convert(item));
        }
        return results;
    }

    // Adds up only the valid items. Rejected items are left out.
    public static BigDecimal total(List<ItemResult> results) {
        BigDecimal sum = BigDecimal.ZERO.setScale(2);
        for (ItemResult r : results) {
            if (r.isValid()) {
                sum = sum.add(r.monthly);
            }
        }
        return sum;
    }
}