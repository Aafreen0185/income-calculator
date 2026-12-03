package com.income;

import java.util.List;

public class Applicant {
    public String name;
    public String job;
    public String location;
    public List<IncomeItem> incomeItems;
    public List<Debt> debts;
    public String paystub;   // optional path to a paystub PDF
}