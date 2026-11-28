package org.example;

import org.example.repository.FileUserRepository;
import org.example.repository.FileWalletRepository;

import org.example.repository.UserRepository;
import org.example.repository.WalletRepository;

import org.example.service.AuthService;
import org.example.service.FinanceService;
import org.example.service.BudgetService;
import org.example.service.StatisticsService;
import org.example.service.TransferService;

import org.example.ui.ConsoleApp;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Папка для хранения данных
        Path dataDirectory = Paths.get("data");

        // Создание хранилищ
        UserRepository userRepository =
                new FileUserRepository(
                        dataDirectory.resolve("users.json")
                );

        WalletRepository walletRepository =
                new FileWalletRepository(
                        dataDirectory.resolve("wallets")
                );

        // Создание сервисов
        AuthService authService = new AuthService(
                userRepository,
                walletRepository
        );

        FinanceService financeService = new FinanceService();

        BudgetService budgetService = new BudgetService();

        StatisticsService statisticsService =
                new StatisticsService();

        TransferService transferService =
                new TransferService(walletRepository);

        // Запуск консольного приложения
        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleApp consoleApp = new ConsoleApp(
                    authService,
                    financeService,
                    budgetService,
                    statisticsService,
                    transferService,
                    scanner
            );

            consoleApp.run();

        } catch (Exception e) {

            System.out.println(
                    "Ошибка приложения: " + e.getMessage()
            );
        }
    }
}