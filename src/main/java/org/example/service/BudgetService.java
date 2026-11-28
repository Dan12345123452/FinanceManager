package org.example.service;

import org.example.model.Budget;
import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.Wallet;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class BudgetService {

    // Установка нового бюджета
    public void setBudget(
            Wallet wallet,
            String categoryName,
            BigDecimal limitAmount
    ) {

        validateWallet(wallet);
        validateLimit(limitAmount);
        validateCategory(wallet, categoryName);

        if (findBudget(wallet, categoryName) != null) {
            throw new IllegalArgumentException(
                    "Бюджет для этой категории уже установлен. " +
                            "Используйте изменение бюджета."
            );
        }

        Budget budget = new Budget(
                categoryName.trim(),
                limitAmount
        );

        wallet.addBudget(budget);
    }

    // Изменение существующего бюджета
    public void updateBudget(
            Wallet wallet,
            String categoryName,
            BigDecimal newLimit
    ) {

        validateWallet(wallet);
        validateLimit(newLimit);

        Budget budget = findBudget(wallet, categoryName);

        if (budget == null) {
            throw new IllegalArgumentException(
                    "Бюджет для категории не найден"
            );
        }

        budget.setLimitAmount(newLimit);
    }

    // Подсчёт расходов по категории
    public BigDecimal getCategoryExpenses(
            Wallet wallet,
            String categoryName
    ) {

        validateWallet(wallet);
        validateCategory(wallet, categoryName);

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : wallet.getTransactions()) {

            if (transaction.getType() == TransactionType.EXPENSE
                    && transaction.getCategory()
                    .equalsIgnoreCase(categoryName.trim())) {

                total = total.add(transaction.getAmount());
            }
        }

        return total;
    }

    // Подсчёт оставшегося бюджета
    public BigDecimal getRemainingBudget(
            Wallet wallet,
            String categoryName
    ) {

        Budget budget = findBudget(wallet, categoryName);

        if (budget == null) {
            throw new IllegalArgumentException(
                    "Бюджет для категории не найден"
            );
        }

        BigDecimal expenses = getCategoryExpenses(
                wallet,
                categoryName
        );

        return budget.getLimitAmount().subtract(expenses);
    }

    // Проверка состояния бюджета и вывод предупреждений
    public void checkBudget(
            Wallet wallet,
            String categoryName
    ) {

        Budget budget = findBudget(wallet, categoryName);

        if (budget == null) {
            return;
        }

        BigDecimal expenses = getCategoryExpenses(
                wallet,
                categoryName
        );

        BigDecimal remaining = budget.getLimitAmount()
                .subtract(expenses);

        BigDecimal eightyPercent = budget.getLimitAmount()
                .multiply(new BigDecimal("0.80"));

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {

            System.out.println();
            System.out.println("ВНИМАНИЕ! Бюджет превышен!");
            System.out.println("Категория: " + categoryName);
            System.out.println("Лимит: " + budget.getLimitAmount());
            System.out.println("Расходы: " + expenses);
            System.out.println("Превышение: " +
                    remaining.abs());

        } else if (expenses.compareTo(eightyPercent) >= 0) {

            System.out.println();
            System.out.println("ВНИМАНИЕ! Использовано 80% бюджета!");
            System.out.println("Категория: " + categoryName);
            System.out.println("Остаток: " + remaining);
        }
    }

    // Поиск бюджета
    private Budget findBudget(
            Wallet wallet,
            String categoryName
    ) {

        if (wallet == null || categoryName == null) {
            return null;
        }

        for (Budget budget : wallet.getBudgets()) {

            if (budget.getCategoryName()
                    .equalsIgnoreCase(categoryName.trim())) {

                return budget;
            }
        }

        return null;
    }

    // Проверка существования категории расходов
    private void validateCategory(
            Wallet wallet,
            String categoryName
    ) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Название категории не может быть пустым"
            );
        }

        for (Category category : wallet.getCategories()) {

            if (category.getName()
                    .equalsIgnoreCase(categoryName.trim())
                    && category.getType() == TransactionType.EXPENSE) {

                return;
            }
        }

        throw new IllegalArgumentException(
                "Категория расходов не найдена: " + categoryName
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

    // Проверка суммы бюджета
    private void validateLimit(BigDecimal limit) {

        if (limit == null ||
                limit.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Бюджет должен быть больше нуля"
            );
        }
    }
}