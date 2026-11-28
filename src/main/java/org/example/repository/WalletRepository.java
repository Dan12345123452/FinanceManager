package org.example.repository;

import org.example.model.Wallet;

import java.util.Optional;

public interface WalletRepository {

    void save(Wallet wallet);

    Optional<Wallet> findByOwnerLogin(String login);
}