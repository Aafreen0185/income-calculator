package com.income;

import com.google.gson.Gson;
import java.io.FileReader;
import java.math.BigDecimal;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java Main <applicant.json>");
            return;
        }

        Applicant app = new Gson().fromJson(new FileReader(args[0]), Applicant.class);
        List<ItemResult> results = IncomeCalculator.convertAll(app.incomeItems);

        System.out.println("Applicant: " + app.name + " | " + app.job + " | " + app.location);
        System.out.println();

        for (ItemResult r : results) {
            String label = r.item.type + " (" + r.item.frequency + ")";
            if (r.isValid()) {
                System.out.printf("%-26s %10s   %s%n", label, r.monthly.toPlainString(), r.formula);
            } else {
                System.out.printf("%-26s %10s   WARNING: %s%n", label, "REJECTED", r.error);
            }
        }

        BigDecimal total = IncomeCalculator.total(results);
        System.out.println();
        System.out.println("Qualifying monthly income: " + total.toPlainString());

        long rejected = results.stream().filter(r -> !r.isValid()).count();
        if (rejected > 0) {
            System.out.println(rejected + " item(s) rejected and left out of the total.");
        }
    }
}