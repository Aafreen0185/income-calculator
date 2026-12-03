package com.income;

import com.google.gson.Gson;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java Main <applicant.json> [benchmarks.csv]");
            return;
        }
        String benchPath = args.length > 1 ? args[1] : "data/oews_benchmarks.csv";

        Applicant app = new Gson().fromJson(new FileReader(args[0]), Applicant.class);
        List<String> stubFlags = new ArrayList<>(); List<IncomeItem> items = new ArrayList<>(app.incomeItems != null ? app.incomeItems : new ArrayList<IncomeItem>()); PaystubChecker.apply(app, items, stubFlags);
        List<ItemResult> results = IncomeCalculator.convertAll(items);
        List<String> flags = new ArrayList<>(stubFlags);

        System.out.println("Applicant: " + app.name + " | " + app.job + " | " + app.location);
        System.out.println();
        System.out.println("---- Income trail ----");

        for (ItemResult r : results) {
            String label = r.item.type + " (" + (r.item.history != null ? "2-yr history" : r.item.frequency) + ")";
            if (r.isValid()) {
                String mark = r.warning != null ? "  [FLAG]" : "";
                System.out.printf("%-30s %10s   %s%s%n", label, r.monthly.toPlainString(), r.formula, mark);
                if (r.warning != null) flags.add(r.warning);
            } else {
                System.out.printf("%-30s %10s   %s%n", label, "REJECTED", r.error);
                flags.add("Rejected " + label + ": " + r.error);
            }
        }

        BigDecimal total = IncomeCalculator.total(results);

        // ---- DTI ----
        String dtiText;
        if (app.debts == null || app.debts.isEmpty()) {
            dtiText = "no debts listed";
        } else {
            for (Debt d : app.debts) {
                if (d.monthly == null || d.monthly.signum() < 0) {
                    flags.add("Invalid debt payment for " + d.name + ", left out of DTI");
                }
            }
            BigDecimal debt = Underwriting.totalDebt(app.debts);
            BigDecimal pct = Underwriting.dtiPercent(debt, total);
            if (pct == null) {
                dtiText = "cannot compute, qualifying income is zero";
                flags.add("DTI cannot be computed because qualifying income is zero");
            } else {
                dtiText = pct.toPlainString() + "% (debt " + debt.toPlainString()
                        + " / income " + total.toPlainString() + ")";
                if (Underwriting.dtiTooHigh(debt, total)) {
                    flags.add("DTI " + pct.toPlainString() + "% is above the 45% limit");
                }
            }
        }

        // ---- Benchmark ----
        BigDecimal annualBase = IncomeCalculator.annualBase(results);
        String benchText;
        List<BenchmarkChecker.Row> rows = null;
        try {
            rows = BenchmarkChecker.load(benchPath);
        } catch (IOException e) {
            benchText = "benchmark file not found: " + benchPath;
            flags.add("Benchmark check skipped, file not found: " + benchPath);
            rows = null;
            printSummary(total, dtiText, benchText, flags);
            return;
        }
        BenchmarkChecker.Row row = BenchmarkChecker.find(rows, app.job);
        if (row == null) {
            benchText = "no benchmark row for job '" + app.job + "'";
            flags.add("Benchmark check skipped, no data for job '" + app.job + "'");
        } else if (annualBase.signum() == 0) {
            benchText = "no base pay to compare";
            flags.add("No valid base pay, benchmark check skipped");
        } else {
            benchText = "annual base " + annualBase.toPlainString() + " vs " + row.occupation
                    + " (" + row.area + "): P10 " + row.p10.toPlainString()
                    + ", median " + row.median.toPlainString()
                    + ", P90 " + row.p90.toPlainString();
            flags.addAll(BenchmarkChecker.check(annualBase, row));
        }

        printSummary(total, dtiText, benchText, flags);
    }

    private static void printSummary(BigDecimal total, String dti, String bench, List<String> flags) {
        System.out.println();
        System.out.println("==== SUMMARY ====");
        System.out.println("Qualifying monthly income: " + total.toPlainString());
        System.out.println("DTI:       " + dti);
        System.out.println("Benchmark: " + bench);
        if (flags.isEmpty()) {
            System.out.println("Status:    NO FLAGS");
        } else {
            System.out.println("Status:    REVIEW NEEDED (" + flags.size() + " flag(s))");
            for (String f : flags) {
                System.out.println("  - " + f);
            }
        }
    }
}