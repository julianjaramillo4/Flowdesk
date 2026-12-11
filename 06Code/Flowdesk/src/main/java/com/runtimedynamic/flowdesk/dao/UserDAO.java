package com.runtimedynamic.flowdesk.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.model.User;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bson.Document;

public class UserDAO implements IGenericDAO<User> {

    private static final long CACHE_TTL_MS = 10_000L;
    private static volatile boolean seeded = false;
    private static volatile List<User> cachedList = null;
    private static volatile long cacheTimestamp = 0L;
    private static volatile long cachedEpoch = -1L;

    private final MongoConnection connection;
    private final boolean memoryOnly;
    private final List<User> memory = new ArrayList<>();

    public UserDAO() {
        this(false);
    }

    public UserDAO(boolean memoryOnly) {
        this.memoryOnly = memoryOnly;
        this.connection = memoryOnly ? null : MongoConnection.getInstance();
        if (!memoryOnly) {
            ensureDefaultProfiles();
        }
    }

    private boolean useMongo() {
        return !memoryOnly && connection != null && connection.isConnected();
    }

    public final void ensureDefaultProfiles() {
        if (!useMongo()) {
            if (memory.isEmpty()) {
                memory.add(new User("U-ADMIN", "admin", PasswordEncryptor.encrypt("admin123"), "ADMIN"));
                memory.add(new User("U-MANAGER", "gerente1", PasswordEncryptor.encrypt("gerente123"), "MANAGER"));
                memory.add(new User("U-CASHIER", "cajero1", PasswordEncryptor.encrypt("cajero123"), "CASHIER"));
                memory.add(new User("U-EMPLOYEE", "empleado1", PasswordEncryptor.encrypt("empleado123"), "EMPLOYEE"));
            }
            return;
        }
        if (seeded) {
            return;
        }
        synchronized (UserDAO.class) {
            if (seeded) {
                return;
            }
            seeded = true;
            Set<String> existingRoles = new HashSet<>();
            for (User u : findAll()) {
                existingRoles.add(u.getRole().toUpperCase());
            }
            if (!existingRoles.contains("ADMIN")) {
                create(new User("U-ADMIN", "admin", "admin123", "ADMIN"));
            }
            if (!existingRoles.contains("MANAGER")) {
                create(new User("U-MANAGER", "gerente1", "gerente123", "MANAGER"));
            }
            if (!existingRoles.contains("CASHIER")) {
                create(new User("U-CASHIER", "cajero1", "cajero123", "CASHIER"));
            }
            if (!existingRoles.contains("EMPLOYEE")) {
                create(new User("U-EMPLOYEE", "empleado1", "empleado123", "EMPLOYEE"));
            }
        }
    }

    private static void invalidateCache() {
        cachedList = null;
        cacheTimestamp = 0L;
    }

    @Override
    public void create(User user) {
        user.setPassword(PasswordEncryptor.encrypt(user.getPassword()));
        if (useMongo()) {
            Document doc = toDocument(user);
            if (getCollection().find(Filters.eq("userId", user.getUserId())).first() == null) {
                getCollection().insertOne(doc);
            } else {
                getCollection().replaceOne(
                        Filters.eq("userId", user.getUserId()),
                        doc,
                        new ReplaceOptions().upsert(true));
            }
            invalidateCache();
        } else {
            memory.add(user);
        }
    }

    @Override
    public List<User> findAll() {
        if (!useMongo()) {
            return new ArrayList<>(memory);
        }
        long now = System.currentTimeMillis();
        long epoch = MongoConnection.getCacheEpoch();
        List<User> cached = cachedList;
        if (cached != null && cachedEpoch == epoch && (now - cacheTimestamp) < CACHE_TTL_MS) {
            return new ArrayList<>(cached);
        }
        List<User> list = new ArrayList<>();
        for (Document doc : getCollection().find()) {
            list.add(fromDocument(doc));
        }
        cachedList = new ArrayList<>(list);
        cacheTimestamp = now;
        cachedEpoch = epoch;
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
        if (useMongo()) {
            getCollection().updateOne(
                    Filters.eq("userId", user.getUserId()),
                    new Document("$set", toDocument(user)));
            invalidateCache();
        } else {
            delete(user.getUserId());
            memory.add(user);
        }
    }

    @Override
    public boolean delete(String id) {
        if (useMongo()) {
            boolean removed = getCollection().deleteOne(Filters.eq("userId", id)).getDeletedCount() > 0;
            invalidateCache();
            return removed;
        }
        return memory.removeIf(u -> u.getUserId().equalsIgnoreCase(id));
    }

    private MongoCollection<Document> getCollection() {
        return connection.getCollection(MongoConnection.COLLECTION_USERS);
    }

    private Document toDocument(User user) {
        return new Document("userId", user.getUserId())
                .append("username", user.getUsername())
                .append("password", user.getPassword())
                .append("role", user.getRole());
    }

    private User fromDocument(Document doc) {
        return new User(
                safe(doc.getString("userId")),
                safe(doc.getString("username")),
                safe(doc.getString("password")),
                safe(doc.getString("role")));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
