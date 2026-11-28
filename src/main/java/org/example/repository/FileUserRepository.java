package org.example.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import org.example.model.User;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.io.UncheckedIOException;

import java.lang.reflect.Type;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileUserRepository implements UserRepository {

    private final Path file;

    private final Map<String, User> users = new HashMap<>();

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public FileUserRepository(Path file) {
        this.file = file;
        loadUsers();
    }

    @Override
    public void save(User user) {

        users.put(user.getLogin(), user);

        saveToFile();
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login));
    }

    @Override
    public boolean existsByLogin(String login) {
        return users.containsKey(login);
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    // Загрузка пользователей из файла
    private void loadUsers() {

        if (!Files.exists(file)) {
            return;
        }

        try (Reader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            Type listType = new TypeToken<List<User>>() {
            }.getType();

            List<User> loadedUsers = gson.fromJson(reader, listType);

            if (loadedUsers != null) {

                for (User user : loadedUsers) {
                    users.put(user.getLogin(), user);
                }
            }

        } catch (IOException | JsonParseException e) {

            throw new IllegalStateException(
                    "Не удалось загрузить пользователей",
                    e
            );
        }
    }

    // Сохранение пользователей в файл
    private void saveToFile() {

        try {

            Path parent = file.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (Writer writer = Files.newBufferedWriter(
                    file, StandardCharsets.UTF_8)) {

                gson.toJson(new ArrayList<>(users.values()), writer);
            }

        } catch (IOException e) {

            throw new UncheckedIOException(
                    "Не удалось сохранить пользователей",
                    e
            );
        }
    }
}