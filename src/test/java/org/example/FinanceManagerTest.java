package org.example;

import org.example.util.ReportExporter;
import org.example.util.ReportImporter;
import org.example.model.Budget;
import org.example.model.Category;
import org.example.model.Transaction;
import org.example.model.TransactionType;
import org.example.model.User;
import org.example.model.Wallet;

import org.example.repository.FileWalletRepository;
import org.example.repository.InMemoryUserRepository;
import org.example.repository.WalletRepository;

import org.example.service.AuthService;
import org.example.service.BudgetService;
import org.example.service.FinanceService;
import org.example.service.StatisticsService;
import org.example.service.TransferService;

import org.example.util.PasswordUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinanceManagerTest {

    @TempDir
    Path tempDir;

    private Wallet wallet;

    private FinanceService financeService;
    private BudgetService budgetService;
    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() {

        wallet = new Wallet("alex123");

        financeService = new FinanceService();
        budgetService = new BudgetService();
        statisticsService = new StatisticsService();
    }

    // 1. Проверка регистрации пользователя
    @Test
    void registerCreatesUserAndHashesPassword() {

        InMemoryUserRepository users =
                new InMemoryUserRepository();

        WalletRepository wallets =
                new FileWalletRepository(
                        tempDir.resolve("register-wallets")
                );

        AuthService auth = new AuthService(users, wallets);

        auth.register("alex123", "123456");

        User user = users.findByLogin("alex123").orElseThrow();

        assertTrue(PasswordUtil.isHashed(user.getPassword()));

        assertTrue(wallets.findByOwnerLogin("alex123").isPresent());
    }

    // 2. Проверка регистрации существующего пользователя
    @Test
    void registerRejectsDuplicateLogin() {

        InMemoryUserRepository users =
                new InMemoryUserRepository();

        WalletRepository wallets =
                new FileWalletRepository(
                        tempDir.resolve("duplicate-wallets")
                );

        AuthService auth = new AuthService(users, wallets);

        auth.register("alex123", "123456");

        assertThrows(
                IllegalArgumentException.class,
                () -> auth.register("alex123", "654321")
        );
    }

    // 3. Проверка успешной авторизации
    @Test
    void loginWithCorrectPassword() {

        InMemoryUserRepository users =
                new InMemoryUserRepository();

        WalletRepository wallets =
                new FileWalletRepository(
                        tempDir.resolve("login-wallets")
                );

        AuthService auth = new AuthService(users, wallets);

        auth.register("alex123", "123456");

        Wallet result = auth.login("alex123", "123456");

        assertEquals("alex123", result.getOwnerLogin());
    }

    // 4. Проверка неправильного пароля
    @Test
    void loginRejectsWrongPassword() {

        InMemoryUserRepository users =
                new InMemoryUserRepository();

        WalletRepository wallets =
                new FileWalletRepository(
                        tempDir.resolve("wrong-password-wallets")
                );

        AuthService auth = new AuthService(users, wallets);

        auth.register("alex123", "123456");

        assertThrows(
                IllegalArgumentException.class,
                () -> auth.login("alex123", "wrong123")
        );
    }

    // 5. Проверка авторизации несуществующего пользователя
    @Test
    void loginRejectsUnknownUser() {

        InMemoryUserRepository users =
                new InMemoryUserRepository();

        WalletRepository wallets =
                new FileWalletRepository(
                        tempDir.resolve("unknown-wallets")
                );

        AuthService auth = new AuthService(users, wallets);

        assertThrows(
                IllegalArgumentException.class,
                () -> auth.login("unknown", "123456")
        );
    }

    // 6. Проверка добавления дохода
    @Test
    void addIncomeIncreasesBalance() {

        financeService.addCategory(
                wallet,
                "Зарплата",
                TransactionType.INCOME
        );

        financeService.addIncome(
                wallet,
                "Зарплата",
                new BigDecimal("1500"),
                "Зарплата"
        );

        assertMoney("1500", wallet.getBalance());
    }

    // 7. Проверка добавления расхода
    @Test
    void addExpenseDecreasesBalance() {

        financeService.addCategory(
                wallet,
                "Зарплата",
                TransactionType.INCOME
        );

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        financeService.addIncome(
                wallet,
                "Зарплата",
                new BigDecimal("1000"),
                "Доход"
        );

        financeService.addExpense(
                wallet,
                "Еда",
                new BigDecimal("250"),
                "Покупки"
        );

        assertMoney("750", wallet.getBalance());
    }

    // 8. Проверка неизвестной категории
    @Test
    void addIncomeRejectsUnknownCategory() {

        assertThrows(
                IllegalArgumentException.class,
                () -> financeService.addIncome(
                        wallet,
                        "Неизвестная",
                        new BigDecimal("1000"),
                        "Доход"
                )
        );
    }

    // 9. Проверка нулевой суммы
    @Test
    void addExpenseRejectsZeroAmount() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> financeService.addExpense(
                        wallet,
                        "Еда",
                        BigDecimal.ZERO,
                        "Покупки"
                )
        );
    }

    // 10. Проверка дублирования категорий
    @Test
    void addCategoryRejectsDuplicate() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> financeService.addCategory(
                        wallet,
                        "Еда",
                        TransactionType.EXPENSE
                )
        );
    }

    // 11. Проверка установки бюджета
    @Test
    void setBudgetCalculatesRemainingAmount() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        budgetService.setBudget(
                wallet,
                "Еда",
                new BigDecimal("4000")
        );

        financeService.addExpense(
                wallet,
                "Еда",
                new BigDecimal("800"),
                "Покупки"
        );

        BigDecimal remaining =
                budgetService.getRemainingBudget(wallet, "Еда");

        assertMoney("3200", remaining);
    }

    // 12. Проверка изменения бюджета
    @Test
    void updateBudgetChangesRemainingAmount() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        budgetService.setBudget(
                wallet,
                "Еда",
                new BigDecimal("4000")
        );

        financeService.addExpense(
                wallet,
                "Еда",
                new BigDecimal("800"),
                "Покупки"
        );

        budgetService.updateBudget(
                wallet,
                "Еда",
                new BigDecimal("5000")
        );

        assertMoney(
                "4200",
                budgetService.getRemainingBudget(wallet, "Еда")
        );
    }

    // 13. Проверка превышения бюджета
    @Test
    void budgetCanBeExceeded() {

        financeService.addCategory(
                wallet,
                "Зарплата",
                TransactionType.INCOME
        );

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        financeService.addIncome(
                wallet,
                "Зарплата",
                new BigDecimal("10000"),
                "Доход"
        );

        budgetService.setBudget(
                wallet,
                "Еда",
                new BigDecimal("4000")
        );

        financeService.addExpense(
                wallet,
                "Еда",
                new BigDecimal("5000"),
                "Покупки"
        );

        assertMoney(
                "-1000",
                budgetService.getRemainingBudget(wallet, "Еда")
        );
    }

    // 14. Проверка подсчёта нескольких категорий
    @Test
    void calculateExpensesForMultipleCategories() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        financeService.addCategory(
                wallet,
                "Такси",
                TransactionType.EXPENSE
        );

        financeService.addExpense(
                wallet,
                "Еда",
                new BigDecimal("300"),
                "Продукты"
        );

        financeService.addExpense(
                wallet,
                "Такси",
                new BigDecimal("200"),
                "Поездка"
        );

        BigDecimal total =
                statisticsService.getExpensesByCategories(
                        wallet,
                        List.of("Еда", "Такси")
                );

        assertMoney("500", total);
    }

    // 15. Проверка сохранения и загрузки кошелька
    @Test
    void walletCanBeSavedAndLoaded() {

        Path directory = tempDir.resolve("test-wallets");

        FileWalletRepository repository =
                new FileWalletRepository(directory);

        wallet.addCategory(
                new Category(
                        "Еда",
                        TransactionType.EXPENSE
                )
        );

        wallet.addTransaction(
                new Transaction(
                        TransactionType.EXPENSE,
                        "Еда",
                        new BigDecimal("500"),
                        "Покупки"
                )
        );

        wallet.addBudget(
                new Budget(
                        "Еда",
                        new BigDecimal("2000")
                )
        );

        repository.save(wallet);

        FileWalletRepository anotherRepository =
                new FileWalletRepository(directory);

        Wallet loaded = anotherRepository
                .findByOwnerLogin("alex123")
                .orElseThrow();

        assertEquals("alex123", loaded.getOwnerLogin());

        assertMoney("500", loaded.getTotalExpenses());

        assertEquals(1, loaded.getCategories().size());

        assertEquals(1, loaded.getBudgets().size());
    }

    // 16. Проверка перевода между пользователями
    @Test
    void transferRecordsIncomeAndExpense() {

        WalletRepository repository =
                new FileWalletRepository(
                        tempDir.resolve("transfer-wallets")
                );

        Wallet sender = new Wallet("sender1");

        Wallet recipient = new Wallet("receiver1");

        repository.save(sender);
        repository.save(recipient);

        TransferService transferService =
                new TransferService(repository);

        transferService.transfer(
                sender,
                "receiver1",
                new BigDecimal("100")
        );

        Wallet savedSender = repository
                .findByOwnerLogin("sender1")
                .orElseThrow();

        Wallet savedRecipient = repository
                .findByOwnerLogin("receiver1")
                .orElseThrow();

        assertMoney("100", savedSender.getTotalExpenses());

        assertMoney("100", savedRecipient.getTotalIncome());
    }

    // 17. Проверка перевода несуществующему пользователю
    @Test
    void transferRejectsUnknownRecipient() {

        WalletRepository repository =
                new FileWalletRepository(
                        tempDir.resolve("missing-recipient-wallets")
                );

        Wallet sender = new Wallet("sender1");

        repository.save(sender);

        TransferService transferService =
                new TransferService(repository);

        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(
                        sender,
                        "receiver1",
                        new BigDecimal("100")
                )
        );
    }

    // 18. Проверка запрета перевода самому себе
    @Test
    void transferRejectsSelfTransfer() {

        WalletRepository repository =
                new FileWalletRepository(
                        tempDir.resolve("self-transfer-wallets")
                );

        Wallet sender = new Wallet("sender1");

        TransferService transferService =
                new TransferService(repository);

        assertThrows(
                IllegalArgumentException.class,
                () -> transferService.transfer(
                        sender,
                        "sender1",
                        new BigDecimal("100")
                )
        );
    }

    // Вспомогательная проверка денежных значений
    private void assertMoney(
            String expected,
            BigDecimal actual
    ) {

        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual)
        );
    }

    // 19. Проверка переименования категории и бюджета
    @Test
    void renameCategoryUpdatesTransactionsAndBudget() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        budgetService.setBudget(
                wallet,
                "Еда",
                new BigDecimal("12000")
        );

        financeService.addExpense(
                wallet,
                "Еда",
                new BigDecimal("15500"),
                "Покупки"
        );

        financeService.renameCategory(
                wallet,
                "Еда",
                "Продукты",
                TransactionType.EXPENSE
        );

        assertEquals(
                "Продукты",
                wallet.getCategories().get(0).getName()
        );

        assertEquals(
                "Продукты",
                wallet.getTransactions().get(0).getCategory()
        );

        assertEquals(
                "Продукты",
                wallet.getBudgets().get(0).getCategoryName()
        );

        assertMoney(
                "-3500",
                budgetService.getRemainingBudget(wallet, "Продукты")
        );
    }

    // 20. Проверка запрета дублирования при переименовании
    @Test
    void renameCategoryRejectsDuplicateName() {

        financeService.addCategory(
                wallet,
                "Еда",
                TransactionType.EXPENSE
        );

        financeService.addCategory(
                wallet,
                "Такси",
                TransactionType.EXPENSE
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> financeService.renameCategory(
                        wallet,
                        "Еда",
                        "Такси",
                        TransactionType.EXPENSE
                )
        );

        assertEquals(
                "Еда",
                wallet.getCategories().get(0).getName()
        );
    }

    // 21. Проверка экспорта и импорта CSV
    @Test
    void csvExportAndImportRestoresWallet() throws Exception {

        Wallet original = new Wallet("alex123");

        financeService.addCategory(
                original,
                "Зарплата",
                TransactionType.INCOME
        );

        financeService.addCategory(
                original,
                "Еда",
                TransactionType.EXPENSE
        );

        financeService.addIncome(
                original,
                "Зарплата",
                new BigDecimal("20000"),
                "Зарплата"
        );

        financeService.addExpense(
                original,
                "Еда",
                new BigDecimal("3500"),
                "Покупки"
        );

        budgetService.setBudget(
                original,
                "Еда",
                new BigDecimal("5000")
        );

        // Экспорт
        Path file = tempDir.resolve(
                "reports/alex123_report.csv"
        );

        ReportExporter exporter = new ReportExporter();

        exporter.exportWallet(original, file);

        // Импорт в новый кошелёк
        Wallet restored = new Wallet("alex123");

        ReportImporter importer = new ReportImporter();

        importer.importWallet(restored, file);

        // Проверяем восстановленные данные
        assertEquals("alex123", restored.getOwnerLogin());

        assertMoney("20000", restored.getTotalIncome());

        assertMoney("3500", restored.getTotalExpenses());

        assertMoney("16500", restored.getBalance());

        assertEquals(2, restored.getCategories().size());

        assertEquals(2, restored.getTransactions().size());

        assertEquals(1, restored.getBudgets().size());

        assertMoney(
                "1500",
                budgetService.getRemainingBudget(restored, "Еда")
        );
    }

    // 22. Проверка запрета импорта чужого отчёта
    @Test
    void csvImportRejectsAnotherUsersReport() throws Exception {

        Wallet original = new Wallet("alex123");

        financeService.addCategory(
                original,
                "Еда",
                TransactionType.EXPENSE
        );

        financeService.addExpense(
                original,
                "Еда",
                new BigDecimal("500"),
                "Покупки"
        );

        Path file = tempDir.resolve("alex123_report.csv");

        ReportExporter exporter = new ReportExporter();

        exporter.exportWallet(original, file);

        // Создаём кошелёк другого пользователя
        Wallet anotherUser = new Wallet("maria123");

        anotherUser.addCategory(
                new Category(
                        "Такси",
                        TransactionType.EXPENSE
                )
        );

        ReportImporter importer = new ReportImporter();

        assertThrows(
                IllegalArgumentException.class,
                () -> importer.importWallet(anotherUser, file)
        );

        // Проверяем, что данные другого пользователя не изменились
        assertEquals(1, anotherUser.getCategories().size());

        assertEquals(
                "Такси",
                anotherUser.getCategories().get(0).getName()
        );

        assertEquals(0, anotherUser.getTransactions().size());
    }
}