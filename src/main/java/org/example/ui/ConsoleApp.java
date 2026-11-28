package org.example.ui;

import org.example.util.ReportImporter;
import org.example.model.Category;
import org.example.model.TransactionType;
import org.example.model.Wallet;

import org.example.service.AuthService;
import org.example.service.FinanceService;
import org.example.service.BudgetService;
import org.example.service.StatisticsService;
import org.example.service.TransferService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.example.util.ReportExporter;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ConsoleApp {

    private final AuthService authService;
    private final FinanceService financeService;
    private final BudgetService budgetService;
    private final StatisticsService statisticsService;
    private final TransferService transferService;

    private final InputValidator inputValidator;

    private boolean running = true;

    public ConsoleApp(
            AuthService authService,
            FinanceService financeService,
            BudgetService budgetService,
            StatisticsService statisticsService,
            TransferService transferService,
            Scanner scanner
    ) {

        this.authService = authService;
        this.financeService = financeService;
        this.budgetService = budgetService;
        this.statisticsService = statisticsService;
        this.transferService = transferService;

        this.inputValidator = new InputValidator(scanner);
    }

    // Запуск приложения
    public void run() {

        System.out.println("==================================");
        System.out.println("   FINANCE MANAGER");
        System.out.println("   Управление личными финансами");
        System.out.println("==================================");

        while (running) {

            System.out.println();
            System.out.println("ГЛАВНОЕ МЕНЮ");
            System.out.println("1. Регистрация");
            System.out.println("2. Авторизация");
            System.out.println("0. Выход");

            try {

                int choice = inputValidator.readMenuChoice(0, 2);

                switch (choice) {

                    case 1:
                        register();
                        break;

                    case 2:
                        login();
                        break;

                    case 0:
                        running = false;
                        break;

                    default:
                        System.out.println("Неизвестная команда");
                }

            } catch (IllegalStateException e) {

                System.out.println("\nВвод завершён.");
                running = false;
            }
        }

        System.out.println("Программа завершена. До свидания!");
    }

    // Регистрация пользователя
    private void register() {

        try {

            System.out.println("\nРЕГИСТРАЦИЯ");

            String login = inputValidator.readLogin();

            String password = inputValidator.readPassword();

            Wallet wallet = authService.register(login, password);

            System.out.println("Регистрация успешно завершена!");

            walletMenu(wallet);

        } catch (IllegalArgumentException e) {

            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Авторизация пользователя
    private void login() {

        try {

            System.out.println("\nАВТОРИЗАЦИЯ");

            String login = inputValidator.readLogin();

            String password = inputValidator.readPassword();

            Wallet wallet = authService.login(login, password);

            System.out.println(
                    "Добро пожаловать, " + wallet.getOwnerLogin() + "!"
            );

            walletMenu(wallet);

        } catch (IllegalArgumentException e) {

            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Главное меню авторизованного пользователя
    private void walletMenu(Wallet wallet) {

        boolean loggedIn = true;

        while (running && loggedIn) {

            System.out.println();
            System.out.println("==================================");
            System.out.println("ПОЛЬЗОВАТЕЛЬ: " + wallet.getOwnerLogin());
            System.out.println("Баланс: " + wallet.getBalance());
            System.out.println("==================================");

            System.out.println("1. Добавить доход");
            System.out.println("2. Добавить расход");
            System.out.println("3. Создать категорию");
            System.out.println("4. Установить бюджет");
            System.out.println("5. Изменить бюджет");
            System.out.println("6. Финансовая статистика");
            System.out.println("7. Расчёт по выбранным категориям");
            System.out.println("8. Перевод другому пользователю");
            System.out.println("9. Помощь");
            System.out.println("10. Выйти из аккаунта");
            System.out.println("11. Редактировать категорию");
            System.out.println("12. Экспортировать отчёт в CSV");
            System.out.println("13. Импортировать отчёт из CSV");
            System.out.println("0. Завершить программу");

            try {

                int choice = inputValidator.readMenuChoice(0, 13);

                switch (choice) {

                    case 1:
                        addIncome(wallet);
                        break;

                    case 2:
                        addExpense(wallet);
                        break;

                    case 3:
                        addCategory(wallet);
                        break;

                    case 4:
                        setBudget(wallet);
                        break;

                    case 5:
                        updateBudget(wallet);
                        break;

                    case 6:
                        showStatistics(wallet);
                        break;

                    case 7:
                        showSelectedCategories(wallet);
                        break;

                    case 8:
                        transferMoney(wallet);
                        break;

                    case 9:
                        showHelp();
                        break;

                    case 10:
                        authService.logout(wallet);
                        System.out.println("Вы вышли из аккаунта.");
                        loggedIn = false;
                        break;

                    case 11:
                        editCategory(wallet);
                        break;

                    case 12:
                        exportReport(wallet);
                        break;

                    case 13:
                        importReport(wallet);
                        break;

                    case 0:
                        authService.logout(wallet);
                        running = false;
                        loggedIn = false;
                        break;

                    default:
                        System.out.println("Неизвестная команда");
                }

            } catch (IllegalArgumentException e) {

                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    // Добавление дохода
    private void addIncome(Wallet wallet) {

        System.out.println("\nДОБАВЛЕНИЕ ДОХОДА");

        String category = inputValidator.readNonEmptyString(
                "Категория дохода: "
        );

        BigDecimal amount = inputValidator.readAmount();

        String description = readDescription();

        financeService.addIncome(
                wallet,
                category,
                amount,
                description
        );

        System.out.println("Доход успешно добавлен!");
    }

    // Добавление расхода
    private void addExpense(Wallet wallet) {

        System.out.println("\nДОБАВЛЕНИЕ РАСХОДА");

        String category = inputValidator.readNonEmptyString(
                "Категория расхода: "
        );

        BigDecimal amount = inputValidator.readAmount();

        String description = readDescription();

        financeService.addExpense(
                wallet,
                category,
                amount,
                description
        );

        // Проверяем бюджет после добавления расхода
        budgetService.checkBudget(wallet, category);

        System.out.println("Расход успешно добавлен!");
    }

    // Создание категории
    private void addCategory(Wallet wallet) {

        System.out.println("\nСОЗДАНИЕ КАТЕГОРИИ");

        String name = inputValidator.readNonEmptyString(
                "Название категории: "
        );

        System.out.println("1. Доход");
        System.out.println("2. Расход");

        int choice = inputValidator.readMenuChoice(1, 2);

        TransactionType type = choice == 1
                ? TransactionType.INCOME
                : TransactionType.EXPENSE;

        Category category = financeService.addCategory(
                wallet,
                name,
                type
        );

        System.out.println(
                "Категория создана: " + category.getName()
        );
    }

    // Установка бюджета
    private void setBudget(Wallet wallet) {

        System.out.println("\nУСТАНОВКА БЮДЖЕТА");

        String category = inputValidator.readNonEmptyString(
                "Название категории расходов: "
        );

        BigDecimal amount = inputValidator.readAmount();

        budgetService.setBudget(
                wallet,
                category,
                amount
        );

        System.out.println("Бюджет успешно установлен!");
    }

    // Изменение бюджета
    private void updateBudget(Wallet wallet) {

        System.out.println("\nИЗМЕНЕНИЕ БЮДЖЕТА");

        String category = inputValidator.readNonEmptyString(
                "Название категории: "
        );

        BigDecimal amount = inputValidator.readAmount();

        budgetService.updateBudget(
                wallet,
                category,
                amount
        );

        System.out.println("Бюджет успешно изменён!");
    }

    // Вывод статистики
    private void showStatistics(Wallet wallet) {

        statisticsService.printSummary(wallet);
    }

    // Расчёт по нескольким категориям
    private void showSelectedCategories(Wallet wallet) {

        System.out.println("\nРАСЧЁТ ПО КАТЕГОРИЯМ");

        System.out.println("1. Доходы");
        System.out.println("2. Расходы");

        int typeChoice = inputValidator.readMenuChoice(1, 2);

        String input = inputValidator.readNonEmptyString(
                "Введите названия категорий через запятую: "
        );

        List<String> categories = new ArrayList<>();

        for (String category : input.split(",")) {

            if (!category.trim().isEmpty()) {
                categories.add(category.trim());
            }
        }

        BigDecimal total;

        if (typeChoice == 1) {

            total = statisticsService.getIncomeByCategories(
                    wallet,
                    categories
            );

            System.out.println("Общий доход выбранных категорий: " + total);

        } else {

            total = statisticsService.getExpensesByCategories(
                    wallet,
                    categories
            );

            System.out.println("Общие расходы выбранных категорий: " + total);
        }
    }

    // Перевод денег
    private void transferMoney(Wallet wallet) {

        System.out.println("\nПЕРЕВОД ДЕНЕГ");

        String recipientLogin = inputValidator.readLogin();

        BigDecimal amount = inputValidator.readAmount();

        transferService.transfer(
                wallet,
                recipientLogin,
                amount
        );
    }

    // Ввод описания операции
    private String readDescription() {

        String description = inputValidator.readNonEmptyString(
                "Описание (введите - если не нужно): "
        );

        return description.equals("-") ? "" : description;
    }

    // Редактирование категории
    private void editCategory(Wallet wallet) {

        System.out.println("\nРЕДАКТИРОВАНИЕ КАТЕГОРИИ");

        String oldName = inputValidator.readNonEmptyString(
                "Текущее название категории: "
        );

        System.out.println("1. Доход");
        System.out.println("2. Расход");

        int choice = inputValidator.readMenuChoice(1, 2);

        TransactionType type = choice == 1
                ? TransactionType.INCOME
                : TransactionType.EXPENSE;

        String newName = inputValidator.readNonEmptyString(
                "Новое название категории: "
        );

        financeService.renameCategory(
                wallet,
                oldName,
                newName,
                type
        );

        System.out.println("Категория успешно переименована!");
    }

    // Экспорт финансового отчёта
    private void exportReport(Wallet wallet) {

        try {

            ReportExporter exporter = new ReportExporter();

            Path file = Paths.get(
                    "data",
                    "reports",
                    wallet.getOwnerLogin() + "_report.csv"
            );

            exporter.exportWallet(wallet, file);

            System.out.println();
            System.out.println("Отчёт успешно экспортирован!");
            System.out.println("Файл: " + file.toAbsolutePath());

        } catch (IOException e) {

            System.out.println(
                    "Ошибка при экспорте отчёта: " + e.getMessage()
            );
        }
    }

    // Импорт финансового отчёта
    private void importReport(Wallet wallet) {

        System.out.println("\nИМПОРТ ФИНАНСОВОГО ОТЧЁТА");

        System.out.println(
                "ВНИМАНИЕ! Импорт заменит все текущие операции, " +
                        "категории и бюджеты."
        );

        String confirmation = inputValidator.readNonEmptyString(
                "Продолжить? Введите ДА или НЕТ: "
        );

        if (!confirmation.equalsIgnoreCase("ДА")) {
            System.out.println("Импорт отменён.");
            return;
        }

        String pathText = inputValidator.readNonEmptyString(
                "Путь к CSV-файлу: "
        );

        try {

            Path file = Paths.get(pathText);

            ReportImporter importer = new ReportImporter();

            importer.importWallet(wallet, file);

            authService.logout(wallet);

            System.out.println();
            System.out.println("Импорт успешно выполнен!");
            System.out.println("Данные кошелька обновлены.");

        } catch (IOException | IllegalArgumentException
                 | IllegalStateException e) {

            System.out.println(
                    "Ошибка импорта: " + e.getMessage()
            );
        }
    }

    // Справка
    private void showHelp() {

        System.out.println();
        System.out.println("==================================");
        System.out.println("             СПРАВКА");
        System.out.println("==================================");

        System.out.println("1 — Добавить доход");
        System.out.println("2 — Добавить расход");
        System.out.println("3 — Создать категорию");
        System.out.println("4 — Установить бюджет");
        System.out.println("5 — Изменить бюджет");
        System.out.println("6 — Посмотреть статистику");
        System.out.println("7 — Рассчитать сумму по категориям");
        System.out.println("8 — Перевести деньги другому пользователю");
        System.out.println("10 — Выйти из аккаунта");
        System.out.println("11 — Редактировать категорию");
        System.out.println("12 — Экспортировать отчёт в CSV");
        System.out.println("13 — Импортировать отчёт из CSV");
        System.out.println("0 — Завершить программу");

        System.out.println("==================================");
    }
}