package com.income;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BenchmarkChecker {

    public static class Row {
        public String occupation;
        public String area;
        public String[] keywords;
        public BigDecimal p10;
        public BigDecimal median;
        public BigDecimal p90;
    }

    // CSV columns: occupation,area,keywords,p10,median,p90 (annual wages in USD)
    public static List<Row> load(String path) throws IOException {
        List<Row> rows = new ArrayList<>();
        List<String> lines = Files.readAllLines(Path.of(path));
        for (int i = 1; i < lines.size(); i++) {   // line 0 is the header
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] c = line.split(",");
            Row r = new Row();
            r.occupation = c[0].trim();
            r.area = c[1].trim();
            r.keywords = c[2].trim().toLowerCase().split(";");
            r.p10 = new BigDecimal(c[3].trim());
            r.median = new BigDecimal(c[4].trim());
            r.p90 = new BigDecimal(c[5].trim());
            rows.add(r);
        }
        return rows;
    }

    // Matches the applicant's job title to a row using the keywords column
    public static Row find(List<Row> rows, String job) {
        if (job == null) return null;
        String j = job.toLowerCase();
        for (Row r : rows) {
            for (String k : r.keywords) {
                if (!k.isBlank() && j.contains(k.trim())) return r;
            }
        }
        return null;
    }

    // Flags: below P10, above P90, or more than 2x the median
    public static List<String> check(BigDecimal annualBase, Row row) {
        List<String> flags = new ArrayList<>();
        if (annualBase.compareTo(row.p10) < 0) {
            flags.add("Base pay " + annualBase.toPlainString() + " is below the 10th percentile ("
                    + row.p10.toPlainString() + ") for " + row.occupation);
        }
        if (annualBase.compareTo(row.p90) > 0) {
            flags.add("Base pay " + annualBase.toPlainString() + " is above the 90th percentile ("
                    + row.p90.toPlainString() + ") for " + row.occupation);
        }
        BigDecimal twice = row.median.multiply(BigDecimal.valueOf(2));
        if (annualBase.compareTo(twice) > 0) {
            flags.add("Base pay " + annualBase.toPlainString() + " is more than 2x the median ("
                    + row.median.toPlainString() + ") for " + row.occupation);
        }
        return flags;
    }
}