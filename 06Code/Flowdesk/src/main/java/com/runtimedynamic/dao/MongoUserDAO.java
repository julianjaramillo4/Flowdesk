package com.runtimedynamic.dao;

import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.utils.IPasswordEncryptor;
import com.runtimedynamic.utils.Validation;
import org.bson.Document;

public class MongoUserDAO extends AbstractMongoDAO<User> {

    private final IPasswordEncryptor passwordEncryptor;

    public MongoUserDAO(MongoConnection connection, IPasswordEncryptor passwordEncryptor) {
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
                throw new ValidationException("Ya existe una cuenta con ese codigo.");
            }
            if (Validation.sameIdentifier(existing.getUsername(), user.getUsername())) {
                throw new ValidationException("Ese nombre de usuario ya esta en uso.");
            }
        }
        String encryptedPassword = passwordEncryptor.encrypt(user.getPassword());
        User securedUser =
                new User(user.getUserId(), user.getUsername(), encryptedPassword, user.getRole());
        super.create(securedUser);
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
