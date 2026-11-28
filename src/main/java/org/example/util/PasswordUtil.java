package org.example.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

import java.util.HexFormat;

public class PasswordUtil {

    private static final int ITERATIONS = 210000;
    private static final int SALT_LENGTH = 16;
    private static final int KEY_LENGTH = 256;

    private static final SecureRandom RANDOM = new SecureRandom();

    private static final HexFormat HEX = HexFormat.of();

    // Создание хеша пароля
    public static String hash(String password) {

        if (password == null) {
            throw new IllegalArgumentException(
                    "Пароль не может быть пустым"
            );
        }

        byte[] salt = new byte[SALT_LENGTH];

        RANDOM.nextBytes(salt);

        byte[] hashedPassword = generateHash(
                password,
                salt,
                ITERATIONS
        );

        return "pbkdf2$"
                + ITERATIONS + "$"
                + HEX.formatHex(salt) + "$"
                + HEX.formatHex(hashedPassword);
    }

    // Проверка пароля
    public static boolean verify(
            String password,
            String storedPassword
    ) {

        if (password == null || storedPassword == null) {
            return false;
        }

        if (!isHashed(storedPassword)) {

            return MessageDigest.isEqual(
                    password.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                    storedPassword.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );
        }

        String[] parts = storedPassword.split("\\$");

        if (parts.length != 4) {
            return false;
        }

        try {

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100000 || iterations > 1000000) {
                return false;
            }

            byte[] salt = HEX.parseHex(parts[2]);
            byte[] expectedHash = HEX.parseHex(parts[3]);

            if (salt.length != SALT_LENGTH
                    || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = generateHash(
                    password,
                    salt,
                    iterations
            );

            return MessageDigest.isEqual(
                    expectedHash,
                    actualHash
            );

        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    // Проверка, является ли значение хешем
    public static boolean isHashed(String password) {

        return password != null
                && password.startsWith("pbkdf2$");
    }

    // Генерация хеша с помощью PBKDF2
    private static byte[] generateHash(
            String password,
            byte[] salt,
            int iterations
    ) {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                iterations,
                KEY_LENGTH
        );

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            return factory.generateSecret(spec).getEncoded();

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                    "Не удалось создать хеш пароля", e
            );

        } finally {

            spec.clearPassword();
        }
    }
}