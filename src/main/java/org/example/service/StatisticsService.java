package org.example.service;

import org.example.model.Budget;
import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.Wallet;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class StatisticsService {

    // Получение доходов по одной категории
    public BigDecimal getIncomeByCategory(
            Wallet wallet,
            String categoryName
    ) {

        return getAmountByCategory(
                wallet,
                categoryName,
                TransactionType.INCOME
        );
    }

    // Получение расходов по одной категории
    public BigDecimal getExpensesByCategory(
            Wallet wallet,
            String categoryName
    ) {

        return getAmountByCategory(
                wallet,
                categoryName,
                TransactionType.EXPENSE
        );
    }

    // Подсчёт доходов по нескольким категориям
    public BigDecimal getIncomeByCategories(
            Wallet wallet,
            List<String> categoryNames
    ) {

        return getAmountByCategories(
                wallet,
                categoryNames,
                TransactionType.INCOME
        );
    }

    // Подсчёт расходов по нескольким категориям
    public BigDecimal getExpensesByCategories(
            Wallet wallet,
            List<String> categoryNames
    ) {

        return getAmountByCategories(
                wallet,
                categoryNames,
                TransactionType.EXPENSE
        );
    }

    // Подсчёт операций по одной категории
    private BigDecimal getAmountByCategory(
            Wallet wallet,
            String categoryName,
            TransactionType type
    ) {

        validateWallet(wallet);

        validateCategory(wallet, categoryName, type);

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : wallet.getTransactions()) {

            if (transaction.getType() == type
                    && transaction.getCategory()
                    .equalsIgnoreCase(categoryName.trim())) {

                total = total.add(transaction.getAmount());
            }
        }

        return total;
    }

    // Подсчёт операций по нескольким категориям
    private BigDecimal getAmountByCategories(
            Wallet wallet,
            List<String> categoryNames,
            TransactionType type
    ) {

        validateWallet(wallet);

        if (categoryNames == null || categoryNames.isEmpty()) {
            throw new IllegalArgumentException(
                    "Необходимо выбрать хотя бы одну категорию"
            );
        }

        Set<String> selectedCategories = new HashSet<>();

        for (String categoryName : categoryNames) {

            validateCategory(wallet, categoryName, type);

            selectedCategories.add(
                    categoryName.trim().toLowerCase(Locale.ROOT)
            );
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : wallet.getTransactions()) {

            String transactionCategory =
                    transaction.getCategory().toLowerCase(Locale.ROOT);

            if (transaction.getType() == type
                    && selectedCategories.contains(transactionCategory)) {

                total = total.add(transaction.getAmount());
            }
        }

        return total;
    }

    // Вывод общей финансовой статистики
    public void printSummary(Wallet wallet) {

        validateWallet(wallet);

        System.out.println();
        System.out.println("==================================");
        System.out.println("       ФИНАНСОВАЯ СТАТИСТИКА");
        System.out.println("==================================");

        System.out.println("Пользователь: " + wallet.getOwnerLogin());

        System.out.println(
                "Общий доход: " + wallet.getTotalIncome()
        );

        System.out.println(
                "Общие расходы: " + wallet.getTotalExpenses()
        );

        System.out.println(
                "Текущий баланс: " + wallet.getBalance()
        );

        // Доходы по категориям
        System.out.println();
        System.out.println("ДОХОДЫ ПО КАТЕГОРИЯМ:");

        for (Category category : wallet.getCategories()) {

            if (category.getType() == TransactionType.INCOME) {

                BigDecimal amount = getIncomeByCategory(
                        wallet,
                        category.getName()
                );

                System.out.println(
                        category.getName() + ": " + amount
                );
            }
        }

        // Расходы по категориям
        System.out.println();
        System.out.println("РАСХОДЫ ПО КАТЕГОРИЯМ:");

        for (Category category : wallet.getCategories()) {

            if (category.getType() == TransactionType.EXPENSE) {

                BigDecimal amount = getExpensesByCategory(
                        wallet,
                        category.getName()
                );

                System.out.println(
                        category.getName() + ": " + amount
                );
            }
        }

        // Бюджеты по категориям
        System.out.println();
        System.out.println("БЮДЖЕТЫ ПО КАТЕГОРИЯМ:");

        if (wallet.getBudgets().isEmpty()) {

            System.out.println("Бюджеты пока не установлены");

        } else {

            for (Budget budget : wallet.getBudgets()) {

                BigDecimal expenses = getExpensesByCategory(
                        wallet,
                        budget.getCategoryName()
                );

                BigDecimal remaining = budget.getLimitAmount()
                        .subtract(expenses);

                System.out.println(
                        budget.getCategoryName()
                                + ": " + budget.getLimitAmount()
                                + ", Потрачено: " + expenses
                                + ", Остаток: " + remaining
                );
            }
        }

        System.out.println("==================================");
    }

    // Проверка существования категории
    private void validateCategory(
            Wallet wallet,
            String categoryName,
            TransactionType type
    ) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Название категории не может быть пустым"
            );
        }

        for (Category category : wallet.getCategories()) {

            if (category.getName().equalsIgnoreCase(categoryName.trim())
                    && category.getType() == type) {

                return;
            }
        }

        throw new IllegalArgumentException(
                "Категория не найдена: " + categoryName
        );
    }

    // Проверка кошелька
    private void validateWallet(Wallet wallet) {

        if (wallet == null) {
            throw new IllegalArgumentException(
                    "Кошелёк не найден"
            );
        }
    }
}