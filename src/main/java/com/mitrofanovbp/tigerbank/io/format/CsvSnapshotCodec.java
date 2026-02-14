package com.mitrofanovbp.tigerbank.io.format;

import com.mitrofanovbp.tigerbank.io.FinanceSnapshot;
import com.mitrofanovbp.tigerbank.model.BankAccount;
import com.mitrofanovbp.tigerbank.model.Category;
import com.mitrofanovbp.tigerbank.model.Operation;
import com.mitrofanovbp.tigerbank.model.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public final class CsvSnapshotCodec implements SnapshotFormatCodec {

    @Override
    public SnapshotFormat format() {
        return SnapshotFormat.CSV;
    }

    @Override
    public String serialize(FinanceSnapshot snapshot) {
        StringBuilder sb = new StringBuilder();

        sb.append("[ACCOUNTS]\n");
        sb.append("id,name,balance\n");
        for (BankAccount a : snapshot.accounts()) {
            sb.append(a.getId()).append(",")
                    .append(escape(a.getName())).append(",")
                    .append(a.getBalance()).append("\n");
        }

        sb.append("[CATEGORIES]\n");
        sb.append("id,type,name\n");
        for (Category c : snapshot.categories()) {
            sb.append(c.getId()).append(",")
                    .append(c.getType()).append(",")
                    .append(escape(c.getName())).append("\n");
        }

        sb.append("[OPERATIONS]\n");
        sb.append("id,type,bankAccountId,amount,date,description,categoryId\n");
        for (Operation o : snapshot.operations()) {
            sb.append(o.getId()).append(",")
                    .append(o.getType()).append(",")
                    .append(o.getBankAccountId()).append(",")
                    .append(o.getAmount()).append(",")
                    .append(o.getDate()).append(",")
                    .append(escape(o.getDescription() == null ? "" : o.getDescription())).append(",")
                    .append(o.getCategoryId()).append("\n");
        }

        return sb.toString();
    }

    @Override
    public FinanceSnapshot deserialize(String text) {
        List<String> lines = text.lines().toList();

        List<BankAccount> accounts = new ArrayList<>();
        List<Category> categories = new ArrayList<>();
        List<Operation> operations = new ArrayList<>();

        String section = "";
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("[") && line.endsWith("]")) {
                section = line;
                i++; // skip header
                continue;
            }

            String[] parts = line.split(",", -1);
            switch (section) {
                case "[ACCOUNTS]" -> accounts.add(new BankAccount(
                        UUID.fromString(parts[0]),
                        unescape(parts[1]),
                        new BigDecimal(parts[2])
                ));
                case "[CATEGORIES]" -> categories.add(new Category(
                        UUID.fromString(parts[0]),
                        TransactionType.valueOf(parts[1]),
                        unescape(parts[2])
                ));
                case "[OPERATIONS]" -> operations.add(new Operation(
                        UUID.fromString(parts[0]),
                        TransactionType.valueOf(parts[1]),
                        UUID.fromString(parts[2]),
                        new BigDecimal(parts[3]),
                        LocalDate.parse(parts[4]),
                        unescape(parts[5]).isBlank() ? null : unescape(parts[5]),
                        UUID.fromString(parts[6])
                ));
                default -> throw new IllegalArgumentException("Unknown or missing section in CSV: " + section);
            }
        }

        return new FinanceSnapshot(accounts, categories, operations);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\n", "\\n").replace(",", "\\,");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\n", "\n").replace("\\,", ",");
    }
}
