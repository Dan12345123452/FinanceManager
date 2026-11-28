package org.example.service;

import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.Wallet;

import org.example.repository.WalletRepository;

import java.math.BigDecimal;

public class TransferService {

    private final WalletRepository walletRepository;

    public TransferService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    // Перевод денег другому пользователю
    public void transfer(
            Wallet senderWallet,
            String recipientLogin,
            BigDecimal amount
    ) {

        validateTransfer(senderWallet, recipientLogin, amount);

        // Ищем кошелёк получателя
        Wallet recipientWallet = walletRepository
                .findByOwnerLogin(recipientLogin)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Получатель не найден"
                        )
                );

        // Создаём категории переводов при необходимости
        Category senderCategory = getOrCreateCategory(
                senderWallet,
                "Переводы",
                TransactionType.EXPENSE
        );

        Category recipientCategory = getOrCreateCategory(
                recipientWallet,
                "Переводы",
                TransactionType.INCOME
        );

        // Создаём расход отправителя
        Transaction expense = new Transaction(
                TransactionType.EXPENSE,
                senderCategory.getName(),
                amount,
                "Перевод пользователю " + recipientLogin
        );

        // Создаём доход получателя
        Transaction income = new Transaction(
                TransactionType.INCOME,
                recipientCategory.getName(),
                amount,
                "Перевод от пользователя "
                        + senderWallet.getOwnerLogin()
        );

        // Добавляем операции в кошельки
        senderWallet.addTransaction(expense);
        recipientWallet.addTransaction(income);

        // Сохраняем оба кошелька
        walletRepository.save(recipientWallet);
        walletRepository.save(senderWallet);

        System.out.println();
        System.out.println("Перевод успешно выполнен!");
        System.out.println("Получатель: " + recipientLogin);
        System.out.println("Сумма: " + amount);
    }

    // Получение категории или её создание
    private Category getOrCreateCategory(
            Wallet wallet,
            String name,
            TransactionType type
    ) {

        for (Category category : wallet.getCategories()) {

            if (category.getName().equalsIgnoreCase(name)
                    && category.getType() == type) {

                return category;
            }
        }

        Category category = new Category(name, type);

        wallet.addCategory(category);

        return category;
    }

    // Проверка данных перевода
    private void validateTransfer(
            Wallet senderWallet,
            String recipientLogin,
            BigDecimal amount
    ) {

        if (senderWallet == null) {
            throw new IllegalArgumentException(
                    "Кошелёк отправителя не найден"
            );
        }

        if (recipientLogin == null
                || !recipientLogin.matches("[a-zA-Z0-9_-]{3,20}")) {

            throw new IllegalArgumentException(
                    "Некорректный логин получателя"
            );
        }

        if (senderWallet.getOwnerLogin().equals(recipientLogin)) {
            throw new IllegalArgumentException(
                    "Нельзя переводить деньги самому себе"
            );
        }

        if (amount == null
                || amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Сумма перевода должна быть больше нуля"
            );
        }
    }
}