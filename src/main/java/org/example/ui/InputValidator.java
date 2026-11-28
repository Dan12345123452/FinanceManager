package org.example.ui;

import java.math.BigDecimal;
import java.util.Scanner;

public class InputValidator {

    private final Scanner scanner;

    public InputValidator(Scanner scanner) {
        this.scanner = scanner;
    }

    // Ввод непустого текста
    public String readNonEmptyString(String message) {

        while (true) {

            System.out.print(message);

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Ввод завершён");
            }

            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("Ошибка: поле не может быть пустым.");
        }
    }

    // Ввод логина
    public String readLogin() {

        while (true) {

            String login = readNonEmptyString("Введите логин: ");

            if (login.matches("[a-zA-Z0-9_-]{3,20}")) {
                return login;
            }

            System.out.println(
                    "Логин должен содержать от 3 до 20 символов."
            );

            System.out.println(
                    "Разрешены латинские буквы, цифры, _ и -."
            );
        }
    }

    // Ввод пароля
    public String readPassword() {

        while (true) {

            System.out.print("Введите пароль: ");

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Ввод завершён");
            }

            String password = scanner.nextLine();

            if (password.length() >= 4 && !password.isBlank()) {
                return password;
            }

            System.out.println(
                    "Пароль должен содержать минимум 4 символа."
            );
        }
    }

    // Ввод денежной суммы
    public BigDecimal readAmount() {

        while (true) {

            System.out.print("Введите сумму: ");

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Ввод завершён");
            }

            String input = scanner.nextLine().trim();

            try {

                BigDecimal amount = new BigDecimal(
                        input.replace(',', '.')
                );

                if (amount.compareTo(BigDecimal.ZERO) > 0) {
                    return amount;
                }

                System.out.println(
                        "Сумма должна быть больше нуля."
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Ошибка: введите корректное число."
                );
            }
        }
    }

    // Выбор пункта меню
    public int readMenuChoice(int min, int max) {

        while (true) {

            System.out.print("Ваш выбор: ");

            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Ввод завершён");
            }

            String input = scanner.nextLine().trim();

            try {

                int choice = Integer.parseInt(input);

                if (choice >= min && choice <= max) {
                    return choice;
                }

                System.out.println(
                        "Выберите число от " + min + " до " + max
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Ошибка: необходимо ввести целое число."
                );
            }
        }
    }
}