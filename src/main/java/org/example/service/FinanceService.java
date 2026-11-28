package org.example.service;

import org.example.model.Budget;
import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.Wallet;

import java.math.BigDecimal;

public class FinanceService {

    // Создание новой категории
    public Category addCategory(
            Wallet wallet,
            String name,
            TransactionType type
    ) {

        validateWallet(wallet);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Название категории не может быть пустым"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Необходимо указать тип категории"
            );
        }

        name = name.trim();

        for (Category category : wallet.getCategories()) {

            if (category.getName().equalsIgnoreCase(name)
                    && category.getType() == type) {

                throw new IllegalArgumentException(
                        "Такая категория уже существует"
                );
            }
        }

        Category category = new Category(name, type);

        wallet.addCategory(category);

        return category;
    }

    // Переименование категории
    public Category renameCategory(
            Wallet wallet,
            String oldName,
            String newName,
            TransactionType type
    ) {

        validateWallet(wallet);

        if (oldName == null || oldName.trim().isEmpty()
                || newName == null || newName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Название категории не может быть пустым"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Не указан тип категории"
            );
        }

        oldName = oldName.trim();
        newName = newName.trim();

        Category target = null;

        // Ищем старую категорию
        for (Category category : wallet.getCategories()) {

            if (category.getName().equalsIgnoreCase(oldName)
                    && category.getType() == type) {

                target = category;
                break;
            }
        }

        if (target == null) {
            throw new IllegalArgumentException(
                    "Категория не найдена: " + oldName
            );
        }

        // Проверяем, существует ли новое название
        for (Category category : wallet.getCategories()) {

            if (category != target
                    && category.getName().equalsIgnoreCase(newName)
                    && category.getType() == type) {

                throw new IllegalArgumentException(
                        "Категория с таким названием уже существует"
                );
            }
        }

        // Изменяем название категории
        target.setName(newName);

        // Обновляем связанные финансовые операции
        for (Transaction transaction : wallet.getTransactions()) {

            if (transaction.getType() == type
                    && transaction.getCategory()
                    .equalsIgnoreCase(oldName)) {

                transaction.setCategory(newName);
            }
        }

        // Обновляем бюджет категории расходов
        if (type == TransactionType.EXPENSE) {

            for (Budget budget : wallet.getBudgets()) {

                if (budget.getCategoryName()
                        .equalsIgnoreCase(oldName)) {

                    budget.setCategoryName(newName);
                }
            }
        }

        return target;
    }

    // Добавление дохода
    public Transaction addIncome(
            Wallet wallet,
            String category,
            BigDecimal amount,
            String description
    ) {

        return addTransaction(
                wallet,
                category,
                amount,
                description,
                TransactionType.INCOME
        );
    }

    // Добавление расхода
    public Transaction addExpense(
            Wallet wallet,
            String category,
            BigDecimal amount,
            String description
    ) {

        Transaction transaction = addTransaction(
                wallet,
                category,
                amount,
                description,
                TransactionType.EXPENSE
        );

        // Проверяем, не превысили ли расходы доходы
        if (wallet.getBalance().compareTo(BigDecimal.ZERO) < 0) {

            System.out.println();
            System.out.println("ВНИМАНИЕ!");
            System.out.println(
                    "Ваши расходы превысили общие доходы!"
            );
            System.out.println(
                    "Текущий баланс: " + wallet.getBalance()
            );
        }

        return transaction;
    }

    // Общий метод добавления финансовой операции
    private Transaction addTransaction(
            Wallet wallet,
            String categoryName,
            BigDecimal amount,
            String description,
            TransactionType type
    ) {

        validateWallet(wallet);
        validateAmount(amount);

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Необходимо указать категорию"
            );
        }

        if (type == null) {
            throw new IllegalArgumentException(
                    "Не указан тип операции"
            );
        }

        // Проверяем существование категории
        boolean categoryExists = false;

        for (Category category : wallet.getCategories()) {

            if (category.getName().equalsIgnoreCase(categoryName.trim())
                    && category.getType() == type) {

                categoryExists = true;
                break;
            }
        }

        if (!categoryExists) {
            throw new IllegalArgumentException(
                    "Категория '" + categoryName + "' не найдена"
            );
        }

        // Создаём финансовую операцию
        Transaction transaction = new Transaction(
                type,
                categoryName.trim(),
                amount,
                description == null ? "" : description.trim()
        );

        wallet.addTransaction(transaction);

        return transaction;
    }

    // Проверка кошелька
    private void validateWallet(Wallet wallet) {

        if (wallet == null) {
            throw new IllegalArgumentException(
                    "Кошелёк не найден"
            );
        }
    }

    // Проверка суммы операции
    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Сумма должна быть больше нуля"
            );
        }
    }
}