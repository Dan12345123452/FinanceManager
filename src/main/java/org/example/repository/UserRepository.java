package org.example.repository;

import org.example.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    void save(User user);

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);

    List<User> findAll();
}