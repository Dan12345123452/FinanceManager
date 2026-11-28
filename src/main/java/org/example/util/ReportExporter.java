package org.example.util;

import org.example.model.Budget;
import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.Wallet;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ReportExporter {

    // Экспорт финансового отчёта в CSV
    public void exportWallet(Wallet wallet, Path file)
            throws IOException {

        if (wallet == null || file == null) {
            throw new IllegalArgumentException(
                    "Кошелёк или путь к файлу не указан"
            );
        }

        StringBuilder csv = new StringBuilder();

        csv.append('\uFEFF');

        appendRow(
                csv,
                "Тип записи",
                "Категория",
                "Тип операции",
                "Сумма",
                "Описание",
                "Дата и время",
                "Лимит бюджета",
                "Потрачено",
                "Остаток бюджета"
        );

        // Информация о владельце кошелька
        appendRow(
                csv,
                "Владелец",
                wallet.getOwnerLogin(),
                "", "", "", "", "", "", ""
        );

        // Все категории, включая категории без операций
        for (Category category : wallet.getCategories()) {

            appendRow(
                    csv,
                    "Категория",
                    category.getName(),
                    category.getType().name(),
                    "", "", "", "", "", ""
            );
        }

        // Общая статистика
        appendRow(
                csv,
                "Итог",
                "Доходы",
                "",
                wallet.getTotalIncome().toPlainString(),
                "", "", "", "", ""
        );

        appendRow(
                csv,
                "Итог",
                "Расходы",
                "",
                wallet.getTotalExpenses().toPlainString(),
                "", "", "", "", ""
        );

        appendRow(
                csv,
                "Итог",
                "Баланс",
                "",
                wallet.getBalance().toPlainString(),
                "", "", "", "", ""
        );

        // Финансовые операции
        for (Transaction transaction : wallet.getTransactions()) {

            String type = transaction.getType()
                    == TransactionType.INCOME
                    ? "Доход"
                    : "Расход";

            appendRow(
                    csv,
                    "Операция",
                    transaction.getCategory(),
                    type,
                    transaction.getAmount().toPlainString(),
                    transaction.getDescription(),
                    transaction.getDateTime(),
                    "", "", ""
            );
        }

        // Бюджеты
        for (Budget budget : wallet.getBudgets()) {

            BigDecimal spent = BigDecimal.ZERO;

            for (Transaction transaction : wallet.getTransactions()) {

                if (transaction.getType() == TransactionType.EXPENSE
                        && transaction.getCategory().equalsIgnoreCase(
                        budget.getCategoryName()
                )) {

                    spent = spent.add(transaction.getAmount());
                }
            }

            BigDecimal remaining = budget.getLimitAmount()
                    .subtract(spent);

            appendRow(
                    csv,
                    "Бюджет",
                    budget.getCategoryName(),
                    "",
                    "", "", "",
                    budget.getLimitAmount().toPlainString(),
                    spent.toPlainString(),
                    remaining.toPlainString()
            );
        }

        Path absolutePath = file.toAbsolutePath().normalize();

        Files.createDirectories(absolutePath.getParent());

        Files.writeString(
                absolutePath,
                csv.toString(),
                StandardCharsets.UTF_8
        );
    }

    // Добавление строки CSV
    private void appendRow(
            StringBuilder csv,
            String... values
    ) {

        for (int i = 0; i < values.length; i++) {

            if (i > 0) {
                csv.append(';');
            }

            String value = values[i] == null ? "" : values[i];

            csv.append('"')
                    .append(value.replace("\"", "\"\""))
                    .append('"');
        }

        csv.append(System.lineSeparator());
    }
}