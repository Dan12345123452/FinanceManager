package org.example.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import org.example.model.Wallet;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.io.UncheckedIOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Optional;

public class FileWalletRepository implements WalletRepository {

    private final Path directory;

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public FileWalletRepository(Path directory) {
        this.directory = directory.toAbsolutePath().normalize();
    }

    @Override
    public void save(Wallet wallet) {

        if (wallet == null || wallet.getOwnerLogin() == null) {
            throw new IllegalArgumentException(
                    "Кошелёк или логин владельца не указан"
            );
        }

        try {
            Files.createDirectories(directory);

            Path file = getFilePath(wallet.getOwnerLogin());

            try (Writer writer = Files.newBufferedWriter(
                    file, StandardCharsets.UTF_8)) {

                gson.toJson(wallet, writer);
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Не удалось сохранить кошелёк", e
            );
        }
    }

    @Override
    public Optional<Wallet> findByOwnerLogin(String login) {

        Path file = getFilePath(login);

        if (!Files.exists(file)) {
            return Optional.empty();
        }

        try (Reader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            Wallet wallet = gson.fromJson(reader, Wallet.class);

            return Optional.ofNullable(wallet);

        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException(
                    "Не удалось загрузить кошелёк пользователя: " + login,
                    e
            );
        }
    }

    private Path getFilePath(String login) {

        if (login == null || !login.matches("[a-zA-Z0-9_-]{3,20}")) {
            throw new IllegalArgumentException(
                    "Некорректный логин"
            );
        }

        return directory.resolve(login + ".json");
    }
}