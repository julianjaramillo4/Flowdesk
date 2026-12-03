package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.UserDAO;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import com.runtimedynamic.flowdesk.utils.Validation;

public class AuthController {

    private static User currentUser;
    private final UserDAO userDAO = new UserDAO();

    public boolean login(String username, String password, String selectedRoleLabel) {
        return loginWithMessage(username, password, selectedRoleLabel) == null;
    }

    public String loginWithMessage(String username, String password, String selectedRoleLabel) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return "Ingrese su usuario y contraseña.";
        }
        String expectedRole = toRoleCode(selectedRoleLabel);
        User user = userDAO.findByUsername(username.trim());
        if (user == null || !PasswordEncryptor.matches(password, user.getPassword())) {
            return "Credenciales incorrectas. Verifique usuario y contraseña.";
        }
        if (!user.getRole().equalsIgnoreCase(expectedRole)) {
            return "Este usuario tiene perfil " + toRoleLabel(user.getRole()) + ". Seleccione ese perfil.";
        }
        currentUser = user;
        return null;
    }

    public boolean verifyAdminPassword(String adminPassword) {
        if (adminPassword == null || adminPassword.isBlank()) {
            return false;
        }
        for (User admin : userDAO.findAllByRole("ADMIN")) {
            if (PasswordEncryptor.matches(adminPassword, admin.getPassword())) {
                return true;
            }
        }
        return false;
    }

    public void registerUserWithAdminPassword(String username, String password, String roleLabel, String adminPassword) {
        String cleanUsername = Validation.requireText(username, "Nuevo usuario");
        String cleanPassword = Validation.requireText(password, "Contraseña");
        if (cleanPassword.length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }
        if (!verifyAdminPassword(adminPassword)) {
            throw new IllegalArgumentException("Contraseña de administrador incorrecta.");
        }
        if (userDAO.findByUsername(cleanUsername) != null) {
            throw new IllegalArgumentException("Ese nombre de usuario ya existe.");
        }
        String roleCode = toRoleCode(roleLabel);
        String newId = "U-" + String.format("%03d", userDAO.findAll().size() + 1);
        userDAO.create(new User(newId, cleanUsername, cleanPassword, roleCode));
    }

    public static boolean hasActiveSession() {
        return currentUser != null;
    }

    public static boolean canManageUsers() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public static boolean canDeleteRecords() {
        if (currentUser == null) {
            return false;
        }
        String role = currentUser.getRole().toUpperCase();
        return "ADMIN".equals(role) || "MANAGER".equals(role);
    }

    public static boolean canAccessCash() {
        if (currentUser == null) {
            return false;
        }
        String role = currentUser.getRole().toUpperCase();
        return "ADMIN".equals(role) || "MANAGER".equals(role) || "CASHIER".equals(role);
    }

    public static String toRoleCode(String label) {
        if (label == null) {
            return "EMPLOYEE";
        }
        return switch (label.trim().toUpperCase()) {
            case "ADMINISTRADOR", "ADMIN" -> "ADMIN";
            case "GERENTE", "MANAGER" -> "MANAGER";
            case "CAJERO", "CASHIER" -> "CASHIER";
            default -> "EMPLOYEE";
        };
    }

    public static String toRoleLabel(String code) {
        if (code == null) {
            return "Empleado";
        }
        return switch (code.trim().toUpperCase()) {
            case "ADMIN" -> "Administrador";
            case "MANAGER" -> "Gerente";
            case "CASHIER" -> "Cajero";
            default -> "Empleado";
        };
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
    }
}
