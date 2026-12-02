package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.IPasswordEncryptor;
import org.bson.Document;
import com.runtimedynamic.models.Validation;

public class MongoUserRepository extends AbstractMongoRepository<User> {

    private final IPasswordEncryptor passwordEncryptor;

    public MongoUserRepository(MongoConnection connection, IPasswordEncryptor passwordEncryptor) {
        super(connection);
        this.passwordEncryptor = passwordEncryptor;
    }

    @Override
    protected String getCollectionName() {
        return "users";
    }

    @Override
    protected String getIdFieldName() {
        return "userId";
    }

    @Override
    public void create(User user) {
        Validation.requireValue(user, "usuario");
        user.validate();
        for (User existing : findAll()) {
            if (Validation.sameIdentifier(existing.getUserId(), user.getUserId())) {
                throw new ValidationException("Ya existe un usuario con ese ID.");
            }
            if (Validation.sameIdentifier(existing.getUsername(), user.getUsername())) {
                throw new ValidationException("Ya existe un usuario con ese nombre de usuario.");
            }
        }
        String encryptedPassword = passwordEncryptor.encrypt(user.getPassword());
        User securedUser =
                new User(user.getUserId(), user.getUsername(), encryptedPassword, user.getRole());
        super.create(securedUser);
    }

    public User findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        for (User user : findAll()) {
            if (Validation.sameIdentifier(user.getUsername(), username)) {
                return user;
            }
        }
        return null;
    }

    @Override
    protected Document toDocument(User entity) {
        String storedPassword = passwordEncryptor.encrypt(entity.getPassword());
        return new Document("userId", entity.getUserId())
                .append("username", entity.getUsername())
                .append("password", storedPassword)
                .append("role", entity.getRole().name());
    }

    @Override
    protected User fromDocument(Document document) {
        String userId = document.getString("userId");
        String username = document.getString("username");
        String password = document.getString("password");
        String roleName = document.getString("role");
        if (userId == null || username == null || password == null || roleName == null) {
            return null;
        }
        return new User(userId, username, password, Role.valueOf(roleName));
    }

    @Override
    protected boolean matchesQuery(User entity, String normalizedQuery) {
        return entity.getUserId().toLowerCase().contains(normalizedQuery)
                || entity.getUsername().toLowerCase().contains(normalizedQuery)
                || entity.getRole().toString().toLowerCase().contains(normalizedQuery);
    }
}
