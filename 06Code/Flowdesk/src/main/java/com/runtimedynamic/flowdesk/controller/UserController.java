package com.runtimedynamic.flowdesk.controller;

import com.runtimedynamic.flowdesk.dao.AuditLogDAO;
import com.runtimedynamic.flowdesk.dao.UserDAO;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.Validation;
import java.util.ArrayList;
import java.util.List;

public class UserController {

    private final UserDAO dao;

    public UserController() {
        this(new UserDAO());
    }

    public UserController(UserDAO dao) {
        this.dao = dao;
    }

    public void create(String userId, String username, String password, String role) {
        String id = Validation.requireText(userId, "ID de usuario");
        String name = Validation.requireText(username, "Usuario");
        String pass = Validation.requireText(password, "Contraseña");
        if (pass.length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }
        String cleanRole = AuthController.toRoleCode(Validation.requireText(role, "Rol"));
        if (dao.findById(id) != null) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con el ID " + id + ".");
        }
        if (dao.findByUsername(name) != null) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }
        dao.create(new User(id, name, pass, cleanRole));
        AuditLogDAO.recordSafe("CREATE", "USERS", "Usuario " + name + " (" + id + ", " + cleanRole + ") creado");
    }

    public void update(String userId, String username, String password, String role) {
        String id = Validation.requireText(userId, "ID de usuario");
        String name = Validation.requireText(username, "Usuario");
        String cleanRole = AuthController.toRoleCode(Validation.requireText(role, "Rol"));
        User existing = dao.findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("No se encontró el usuario seleccionado.");
        }
        if ("ADMIN".equalsIgnoreCase(existing.getRole())
                && !"ADMIN".equalsIgnoreCase(cleanRole)
                && dao.findAllByRole("ADMIN").size() <= 1) {
            throw new IllegalArgumentException("No se puede cambiar el rol del único administrador.");
        }
        User duplicate = dao.findByUsername(name);
        if (duplicate != null && !duplicate.getUserId().equalsIgnoreCase(id)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }
        String finalPassword = (password == null || password.isBlank()) ? existing.getPassword() : password;
        if (finalPassword.length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }
        dao.update(new User(id, name, finalPassword, cleanRole));
        AuditLogDAO.recordSafe("UPDATE", "USERS", "Usuario " + name + " (" + id + ", " + cleanRole + ") actualizado");
    }

    public boolean delete(String userId) {
        String id = Validation.requireText(userId, "ID de usuario");
        User target = dao.findById(id);
        if (target != null && "ADMIN".equalsIgnoreCase(target.getRole()) && dao.findAllByRole("ADMIN").size() <= 1) {
            throw new IllegalArgumentException("No se puede eliminar el único administrador.");
        }
        User current = AuthController.getCurrentUser();
        if (current != null && current.getUserId().equalsIgnoreCase(id)) {
            throw new IllegalArgumentException("No puede eliminar su propio usuario con sesión activa.");
        }
        boolean deleted = dao.delete(id);
        if (deleted) {
            AuditLogDAO.recordSafe("DELETE", "USERS", "Usuario " + id + " eliminado");
        }
        return deleted;
    }

    public List<User> findAll() {
        return dao.findAll();
    }

    public List<User> search(String query) {
        if (query == null || query.isBlank()) {
            return findAll();
        }
        String lower = query.trim().toLowerCase();
        List<User> result = new ArrayList<>();
        for (User user : findAll()) {
            String roleLabel = AuthController.toRoleLabel(user.getRole()).toLowerCase();
            if (user.getUserId().toLowerCase().contains(lower)
                    || user.getUsername().toLowerCase().contains(lower)
                    || roleLabel.contains(lower)) {
                result.add(user);
            }
        }
        return result;
    }

    public String nextId() {
        int max = 0;
        for (User user : findAll()) {
            String digits = user.getUserId().replaceAll("\\D+", "");
            if (!digits.isEmpty()) {
                max = Math.max(max, Integer.parseInt(digits));
            }
        }
        return "US-" + String.format("%03d", max + 1);
    }
}
