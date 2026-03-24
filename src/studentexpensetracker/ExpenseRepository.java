package studentexpensetracker;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ExpenseRepository {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final Path filePath;

    public ExpenseRepository(Path filePath) {
        this.filePath = filePath;
    }

    public List<Expense> loadExpenses() throws IOException {
        ensureFileExists();
        List<Expense> expenses = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = splitCsvLine(line);
                if (parts.length != 4) {
                    continue;
                }
                LocalDate date = LocalDate.parse(parts[0], DATE_FORMAT);
                String category = unescape(parts[1]);
                double amount = Double.parseDouble(parts[2]);
                String description = unescape(parts[3]);
                expenses.add(new Expense(date, category, amount, description));
            }
        }

        expenses.sort(Comparator.comparing(Expense::getDate).reversed());
        return expenses;
    }

    public void addExpense(Expense expense) throws IOException {
        ensureFileExists();
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.APPEND)) {
            writer.write(String.format("%s,%s,%.2f,%s%n",
                    expense.getDate().format(DATE_FORMAT),
                    escape(expense.getCategory()),
                    expense.getAmount(),
                    escape(expense.getDescription())));
        }
    }

    private void ensureFileExists() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        if (!Files.exists(filePath)) {
            Files.writeString(filePath, "date,category,amount,description" + System.lineSeparator(), StandardCharsets.UTF_8);
        }
    }

    private String[] splitCsvLine(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean escaping = false;

        for (char value : line.toCharArray()) {
            if (escaping) {
                current.append(value);
                escaping = false;
            } else if (value == '\\') {
                escaping = true;
            } else if (value == ',') {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(value);
            }
        }

        parts.add(current.toString());
        return parts.toArray(new String[0]);
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace(",", "\\,").replace("\n", " ");
    }

    private String unescape(String value) {
        StringBuilder builder = new StringBuilder();
        boolean escaping = false;
        for (char current : value.toCharArray()) {
            if (escaping) {
                builder.append(current);
                escaping = false;
            } else if (current == '\\') {
                escaping = true;
            } else {
                builder.append(current);
            }
        }
        return builder.toString();
    }
}
