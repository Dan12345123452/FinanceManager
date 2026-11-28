package org.example.service;

import org.example.model.User;
import org.example.model.Wallet;

import org.example.repository.UserRepository;
import org.example.repository.WalletRepository;

import org.example.util.PasswordUtil;

public class AuthService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    public AuthService(
            UserRepository userRepository,
            WalletRepository walletRepository
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
    }

    // Регистрация нового пользователя
    public Wallet register(String login, String password) {

        validateLogin(login);
        validatePassword(password);

        if (userRepository.existsByLogin(login)) {
            throw new IllegalArgumentException(
                    "Пользователь с таким логином уже существует"
            );
        }

        // Сохраняем хеш пароля вместо исходного пароля
        User user = new User(
                login,
                PasswordUtil.hash(password)
        );

        userRepository.save(user);

        Wallet wallet = new Wallet(login);

        walletRepository.save(wallet);

        return wallet;
    }

    // Авторизация пользователя
    public Wallet login(String login, String password) {

        validateLogin(login);
        validatePassword(password);

        User user = userRepository.findByLogin(login)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Пользователь не найден"
                        )
                );

        // Проверяем пароль
        if (!PasswordUtil.verify(password, user.getPassword())) {
            throw new IllegalArgumentException(
                    "Неверный пароль"
            );
        }

        // Обновляем старые пароли до защищённого формата
        if (!PasswordUtil.isHashed(user.getPassword())) {

            user.setPassword(PasswordUtil.hash(password));

            userRepository.save(user);
        }

        return walletRepository.findByOwnerLogin(login)
                .orElseGet(() -> new Wallet(login));
    }

    // Проверка логина
    private void validateLogin(String login) {

        if (login == null ||
                !login.matches("[a-zA-Z0-9_-]{3,20}")) {

            throw new IllegalArgumentException(
                    "Логин должен содержать от 3 до 20 символов: " +
                            "латинские буквы, цифры, _ или -"
            );
        }
    }

    // Проверка пароля
    private void validatePassword(String password) {

        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException(
                    "Пароль должен содержать минимум 4 символа"
            );
        }
    }

    // Сохранение кошелька при выходе
    public void logout(Wallet wallet) {

        if (wallet != null) {
            walletRepository.save(wallet);
        }
    }
}