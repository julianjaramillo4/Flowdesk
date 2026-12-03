package com.runtimedynamic.printflow.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.printflow.model.User;
import com.runtimedynamic.printflow.utils.PasswordEncryptor;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class UserDAO implements IGenericDAO<User> {

    private final MongoConnection connection = MongoConnection.getInstance();
    private final List<User> memory = new ArrayList<>();

    public UserDAO() {
        ensureDefaultProfiles();
    }

    public final void ensureDefaultProfiles() {
        if (!connection.isConnected()) {
            if (memory.isEmpty()) {
                memory.add(new User("U-ADMIN", "admin", PasswordEncryptor.encrypt("admin123"), "ADMIN"));
                memory.add(new User("U-MANAGER", "gerente1", PasswordEncryptor.encrypt("gerente123"), "MANAGER"));
                memory.add(new User("U-CASHIER", "cajero1", PasswordEncryptor.encrypt("cajero123"), "CASHIER"));
                memory.add(new User("U-EMPLOYEE", "empleado1", PasswordEncryptor.encrypt("empleado123"), "EMPLOYEE"));
            }
            return;
        }
        if (findByRole("ADMIN") == null) {
            create(new User("U-ADMIN", "admin", "admin123", "ADMIN"));
        }
        if (findByRole("MANAGER") == null) {
            create(new User("U-MANAGER", "gerente1", "gerente123", "MANAGER"));
        }
        if (findByRole("CASHIER") == null) {
            create(new User("U-CASHIER", "cajero1", "cajero123", "CASHIER"));
        }
        if (findByRole("EMPLOYEE") == null) {
            create(new User("U-EMPLOYEE", "empleado1", "empleado123", "EMPLOYEE"));
        }
    }

    @Override
    public void create(User user) {
        user.setPassword(PasswordEncryptor.encrypt(user.getPassword()));
        if (connection.isConnected()) {
            getCollection().replaceOne(
                    Filters.eq("userId", user.getUserId()),
                    toDocument(user),
                    new ReplaceOptions().upsert(true));
        } else {
            memory.add(user);
        }
    }

    @Override
    public List<User> findAll() {
        if (!connection.isConnected()) {
            return new ArrayList<>(memory);
        }
        List<User> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        return list;
    }

    @Override
    public User findById(String id) {
        for (User user : findAll()) {
            if (user.getUserId().equalsIgnoreCase(id)) {
                return user;
            }
        }
        return null;
    }

    public User findByUsername(String username) {
        for (User user : findAll()) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    public User findByRole(String role) {
        for (User user : findAll()) {
            if (user.getRole().equalsIgnoreCase(role)) {
                return user;
            }
        }
        return null;
    }

    public List<User> findAllByRole(String role) {
        List<User> result = new ArrayList<>();
        for (User user : findAll()) {
            if (user.getRole().equalsIgnoreCase(role)) {
                result.add(user);
            }
        }
        return result;
    }

    @Override
    public void update(User user) {
        user.setPassword(PasswordEncryptor.encrypt(user.getPassword()));
        if (connection.isConnected()) {
            getCollection().replaceOne(Filters.eq("userId", user.getUserId()), toDocument(user));
        } else {
            delete(user.getUserId());
            memory.add(user);
        }
    }

    @Override
    public boolean delete(String id) {
        if (connection.isConnected()) {
            return getCollection().deleteOne(Filters.eq("userId", id)).getDeletedCount() > 0;
        }
        return memory.removeIf(u -> u.getUserId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection("users");
    }

    private Document toDocument(User user) {
        return new Document("userId", user.getUserId())
                .append("username", user.getUsername())
                .append("password", user.getPassword())
                .append("role", user.getRole());
    }

    private User fromDocument(Document doc) {
        return new User(
                doc.getString("userId"),
                doc.getString("username"),
                doc.getString("password"),
                doc.getString("role"));
    }
}
