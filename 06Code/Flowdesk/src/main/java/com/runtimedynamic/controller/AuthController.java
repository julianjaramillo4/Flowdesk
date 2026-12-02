package com.runtimedynamic.controller;

import com.runtimedynamic.dao.IGenericDAO;
import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.utils.IPasswordEncryptor;
import com.runtimedynamic.utils.Validation;
import java.util.List;

public class AuthController {

    private final IGenericDAO<User> userDAO;
    private final IPasswordEncryptor passwordEncryptor;
    private User currentUser;

    public AuthController(IGenericDAO<User> userDAO, IPasswordEncryptor passwordEncryptor) {
        this.userDAO = userDAO;
        this.passwordEncryptor = passwordEncryptor;
    }

    public User login(String username, String rawPassword) {
        Validation.requireText(username, "usuario");
        Validation.requireText(rawPassword, "contrasena");
        String cleanUsername = username.strip();
        for (User candidate : userDAO.findAll()) {
            if (Validation.sameIdentifier(candidate.getUsername(), cleanUsername)) {
                if (passwordEncryptor.matches(rawPassword, candidate.getPassword())) {
                    if (!passwordEncryptor.isEncrypted(candidate.getPassword())) {
                        User upgraded =
                                new User(
                                        candidate.getUserId(),
                                        candidate.getUsername(),
                                        passwordEncryptor.encrypt(rawPassword),
                                        candidate.getRole());
                        userDAO.update(upgraded);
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
        for (User existing : userDAO.findAll()) {
            if (Validation.sameIdentifier(existing.getUsername(), cleanUsername)) {
                throw new ValidationException("Ese nombre de usuario ya esta en uso.");
            }
        }
        String userId = generateNextUserId(role);
        String encryptedPassword = passwordEncryptor.encrypt(rawPassword);
        User created = new User(userId, cleanUsername, encryptedPassword, role);
        userDAO.create(created);
        return created;
    }

    private String generateNextUserId(Role role) {
        List<User> all = userDAO.findAll();
        int counter = all.size() + 1;
        String candidate = "U_" + role.name() + "_" + String.format("%03d", counter);
        while (userDAO.findById(candidate) != null) {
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
}
