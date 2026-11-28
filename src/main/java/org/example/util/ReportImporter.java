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

import java.util.ArrayList;
import java.util.List;

public class ReportImporter {

    // Импорт финансового отчёта
    public void importWallet(Wallet wallet, Path file)
            throws IOException {

        if (wallet == null || file == null) {
            throw new IllegalArgumentException(
                    "Кошелёк или файл не указан"
            );
        }

        if (!Files.isRegularFile(file)) {
            throw new IOException("CSV-файл не найден: " + file);
        }

        List<String> lines = Files.readAllLines(
                file,
                StandardCharsets.UTF_8
        );

        if (lines.isEmpty()) {
            throw new IllegalArgumentException(
                    "CSV-файл пуст"
            );
        }

        // Проверяем заголовок
        List<String> header = parseCsvLine(
                lines.get(0).replace("\uFEFF", "")
        );

        if (header.size() != 9
                || !header.get(0).equals("Тип записи")) {

            throw new IllegalArgumentException(
                    "Неверный формат CSV-файла"
            );
        }

        // Временные списки для загрузки данных
        List<Category> categories = new ArrayList<>();
        List<Transaction> transactions = new ArrayList<>();
        List<Budget> budgets = new ArrayList<>();

        boolean ownerFound = false;

        // Читаем строки файла
        for (int i = 1; i < lines.size(); i++) {

            if (lines.get(i).isBlank()) {
                continue;
            }

            List<String> row = parseCsvLine(lines.get(i));

            if (row.size() != 9) {
                throw new IllegalArgumentException(
                        "Ошибка формата CSV в строке " + (i + 1)
                );
            }

            String recordType = row.get(0);
            String categoryName = row.get(1);

            switch (recordType) {

                case "Владелец":

                    if (ownerFound) {
                        throw new IllegalArgumentException(
                                "В CSV несколько владельцев"
                        );
                    }

                    if (!wallet.getOwnerLogin().equals(row.get(1))) {
                        throw new IllegalArgumentException(
                                "Отчёт принадлежит другому пользователю: "
                                        + row.get(1)
                        );
                    }

                    ownerFound = true;
                    break;

                case "Категория":

                    TransactionType categoryType =
                            parseType(row.get(2));

                    addCategoryIfMissing(
                            categories,
                            categoryName,
                            categoryType
                    );

                    break;

                case "Операция":

                    TransactionType transactionType =
                            parseType(row.get(2));

                    BigDecimal amount = parseAmount(row.get(3));

                    // Проверяем наличие категории
                    addCategoryIfMissing(
                            categories,
                            categoryName,
                            transactionType
                    );

                    Transaction transaction = new Transaction(
                            transactionType,
                            categoryName,
                            amount,
                            row.get(4)
                    );

                    if (!row.get(5).isBlank()) {
                        transaction.setDateTime(row.get(5));
                    }

                    transactions.add(transaction);

                    break;

                case "Бюджет":

                    BigDecimal limit = parseAmount(row.get(6));

                    addCategoryIfMissing(
                            categories,
                            categoryName,
                            TransactionType.EXPENSE
                    );

                    if (findBudget(budgets, categoryName) != null) {
                        throw new IllegalArgumentException(
                                "Повторяющийся бюджет: " + categoryName
                        );
                    }

                    budgets.add(
                            new Budget(categoryName, limit)
                    );

                    break;

                case "Итог":

                    // Итоговые суммы рассчитываются автоматически
                    break;

                default:

                    throw new IllegalArgumentException(
                            "Неизвестный тип записи: " + recordType
                    );
            }
        }

        if (!ownerFound) {
            throw new IllegalArgumentException(
                    "В CSV отсутствует информация о владельце. " +
                            "Создайте новый отчёт через экспорт."
            );
        }

        // Заменяем данные кошелька после успешного чтения файла
        wallet.setCategories(categories);
        wallet.setTransactions(transactions);
        wallet.setBudgets(budgets);
    }

    // Добавление категории без дублирования
    private void addCategoryIfMissing(
            List<Category> categories,
            String name,
            TransactionType type
    ) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название категории не может быть пустым"
            );
        }

        for (Category category : categories) {

            if (category.getName().equalsIgnoreCase(name)
                    && category.getType() == type) {

                return;
            }
        }

        categories.add(new Category(name, type));
    }

    // Поиск бюджета
    private Budget findBudget(
            List<Budget> budgets,
            String categoryName
    ) {

        for (Budget budget : budgets) {

            if (budget.getCategoryName()
                    .equalsIgnoreCase(categoryName)) {

                return budget;
            }
        }

        return null;
    }

    // Проверка типа операции
    private TransactionType parseType(String value) {

        if ("INCOME".equalsIgnoreCase(value)
                || "Доход".equalsIgnoreCase(value)) {

            return TransactionType.INCOME;
        }

        if ("EXPENSE".equalsIgnoreCase(value)
                || "Расход".equalsIgnoreCase(value)) {

            return TransactionType.EXPENSE;
        }

        throw new IllegalArgumentException(
                "Неизвестный тип операции: " + value
        );
    }

    // Проверка денежной суммы
    private BigDecimal parseAmount(String value) {

        try {

            BigDecimal amount = new BigDecimal(value);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Сумма должна быть больше нуля"
                );
            }

            return amount;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Некорректная денежная сумма: " + value
            );
        }
    }

    // Разбор CSV с поддержкой кавычек и разделителей
    private List<String> parseCsvLine(String line) {

        List<String> values = new ArrayList<>();

        StringBuilder value = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char current = line.charAt(i);

            if (current == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    value.append('"');
                    i++;

                } else {

                    insideQuotes = !insideQuotes;
                }

            } else if (current == ';' && !insideQuotes) {

                values.add(value.toString());
                value.setLength(0);

            } else {

                value.append(current);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException(
                    "Некорректные кавычки в CSV"
            );
        }

        values.add(value.toString());

        return values;
    }
}