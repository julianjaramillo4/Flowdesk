package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.ValidationException;
import java.util.List;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.ICrudRepository;
import com.runtimedynamic.models.IPasswordEncryptor;
import com.runtimedynamic.models.Validation;

public class AuthController extends AbstractController<User> {

    private final IPasswordEncryptor passwordEncryptor;
    private User currentUser;

    public AuthController(
            ICrudRepository<User> userRepository, IPasswordEncryptor passwordEncryptor) {
        super(userRepository);
        this.passwordEncryptor = passwordEncryptor;
    }

    public User login(String username, String rawPassword) {
        Validation.requireText(username, "usuario");
        Validation.requireText(rawPassword, "contrasena");
        String cleanUsername = username.strip();
        for (User candidate : repository.findAll()) {
            if (Validation.sameIdentifier(candidate.getUsername(), cleanUsername)) {
                if (passwordEncryptor.matches(rawPassword, candidate.getPassword())) {
                    if (!passwordEncryptor.isEncrypted(candidate.getPassword())) {
                        User upgraded =
                                new User(
                                        candidate.getUserId(),
                                        candidate.getUsername(),
                                        passwordEncryptor.encrypt(rawPassword),
                                        candidate.getRole());
                        repository.update(upgraded);
                        candidate = upgraded;
                    }
                    this.currentUser = candidate;
                    return candidate;
                }
                throw new ValidationException("Usuario o contrasena incorrectos.");
            }
        }
        throw new ValidationException("Usuario o contrasena incorrectos.");
    }

    public User registerAccount(String username, String rawPassword, Role role) {
        Validation.requireText(username, "usuario");
        Validation.requireText(rawPassword, "contrasena");
        Validation.requireValue(role, "rol");
        if (rawPassword.length() < 4) {
            throw new ValidationException("La contrasena debe tener al menos 4 caracteres.");
        }
        String cleanUsername = username.strip();
        for (User existing : repository.findAll()) {
            if (Validation.sameIdentifier(existing.getUsername(), cleanUsername)) {
                throw new ValidationException("Ya existe una cuenta con ese nombre de usuario.");
            }
        }
        String userId = generateNextUserId(role);
        String encryptedPassword = passwordEncryptor.encrypt(rawPassword);
        User created = new User(userId, cleanUsername, encryptedPassword, role);
        repository.create(created);
        return created;
    }

    private String generateNextUserId(Role role) {
        List<User> all = repository.findAll();
        int counter = all.size() + 1;
        String candidate = "U_" + role.name() + "_" + String.format("%03d", counter);
        while (repository.findById(candidate) != null) {
            counter++;
            candidate = "U_" + role.name() + "_" + String.format("%03d", counter);
        }
        return candidate;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAuthenticated() {
        return currentUser != null;
    }

    @Override
    public int countRecords() {
        return repository.findAll().size();
    }
}
