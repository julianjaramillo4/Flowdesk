package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.ValidationException;
import java.util.ArrayList;
import java.util.List;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.ICrudRepository;
import com.runtimedynamic.models.IPasswordEncryptor;
import com.runtimedynamic.models.Validation;

public class JsonUserRepository implements ICrudRepository<User> {

    private final IPasswordEncryptor passwordEncryptor;

    public JsonUserRepository(IPasswordEncryptor passwordEncryptor) {
        this.passwordEncryptor = passwordEncryptor;
    }

    @Override
    public void create(User entity) {
        Validation.requireValue(entity, "usuario");
        entity.validate();
        String encrypted = passwordEncryptor.encrypt(entity.getPassword());
        User secured = new User(entity.getUserId(), entity.getUsername(), encrypted, entity.getRole());
        secured.register();
        DataManager.saveUsers();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(User.getAll());
    }

    @Override
    public User findById(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (User user : User.getAll()) {
            if (Validation.sameIdentifier(user.getUserId(), id)) {
                return user;
            }
        }
        return null;
    }

    public User findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        for (User user : User.getAll()) {
            if (Validation.sameIdentifier(user.getUsername(), username)) {
                return user;
            }
        }
        return null;
    }

    @Override
    public List<User> search(String query) {
        List<User> all = findAll();
        if (query == null || query.isBlank()) {
            return all;
        }
        String normalized = query.strip().toLowerCase();
        List<User> result = new ArrayList<>();
        for (User user : all) {
            if (user.getUserId().toLowerCase().contains(normalized)
                    || user.getUsername().toLowerCase().contains(normalized)
                    || user.getRole().toString().toLowerCase().contains(normalized)) {
                result.add(user);
            }
        }
        return result;
    }

    @Override
    public void update(User entity) {
        Validation.requireValue(entity, "usuario");
        entity.validate();
        List<User> users = User.getAll();
        int index = -1;
        for (int i = 0; i < users.size(); i++) {
            User current = users.get(i);
            if (Validation.sameIdentifier(current.getUserId(), entity.getUserId())) {
                index = i;
            } else if (Validation.sameIdentifier(current.getUsername(), entity.getUsername())) {
                throw new ValidationException("Ya existe otro usuario con ese nombre.");
            }
        }
        if (index < 0) {
            throw new ValidationException("Usuario no encontrado para actualizar.");
        }
        String encrypted = passwordEncryptor.encrypt(entity.getPassword());
        users.set(index, new User(entity.getUserId(), entity.getUsername(), encrypted, entity.getRole()));
        DataManager.saveUsers();
    }

    @Override
    public boolean delete(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        boolean removed =
                User.getAll().removeIf(user -> Validation.sameIdentifier(user.getUserId(), id));
        if (removed) {
            DataManager.saveUsers();
        }
        return removed;
    }

    @Override
    public String getStorageSource() {
        return "JSON Local (datos_flowdesk)";
    }
}
