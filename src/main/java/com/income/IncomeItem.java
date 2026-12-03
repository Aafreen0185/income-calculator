package com.income;

import java.math.BigDecimal;

public class IncomeItem {
    public String type;            // base, overtime, bonus, commission, rental, other
    public BigDecimal amount;
    public String frequency;       // hourly, weekly, bi-weekly, semi-monthly, monthly, annual
    public BigDecimal hoursPerWeek; // only needed for hourly
    public History history;        // optional, for overtime, bonus, commission
}