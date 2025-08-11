package com.example.demo.mapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import lombok.Data;

@Data
public class CounterAggRow {
    private String manageId;
    private String baseId;
    private String k1;
    private String k2;
    private long cnt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private static final DateTimeFormatter DT2_7 = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss.SSSSSSS",
            Locale.ROOT);

    public String csvLine() {
        return String.join(",",
                csvCell(manageId),
                csvCell(baseId),
                csvCell(k1),
                csvCell(k2),
                csvCell(Long.toString(cnt)),
                csvCell(DT2_7.format(createdAt)),
                csvCell(DT2_7.format(updatedAt)));
    }

    private static String csvCell(String s) {
        if (s == null)
            return "null";
        boolean needsQuote = s.contains(",") || s.contains("\n") || s.contains("\r") || s.contains("\"")
                || (!s.isEmpty() && "=+-@".indexOf(s.charAt(0)) >= 0);
        String escaped = s.replace("\"", "\"\"");
        return needsQuote ? ("\"" + escaped + "\"") : escaped;
    }
}
