package com.runtimedynamic.dao;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.PersistenceException;
import com.runtimedynamic.models.Role;
import com.runtimedynamic.models.User;
import com.runtimedynamic.utils.IPasswordEncryptor;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.bson.Document;

public final class MongoConnection implements AutoCloseable {

    private static final String DEFAULT_DATABASE = "flowdesk_db";
    public static final List<String> ALL_COLLECTIONS =
            List.of(
                    "users",
                    "customers",
                    "categories",
                    "products",
                    "services",
                    "custom_items",
                    "orders",
                    "movements",
                    "cash_register");

    private static MongoConnection instance;
    private final String uri;
    private final String databaseName;
    private MongoClient client;
    private MongoDatabase database;
    private boolean connected;

    private MongoConnection(String uri, String databaseName) {
        this.uri = uri;
        this.databaseName = databaseName;
    }

    public static synchronized MongoConnection getInstance() {
        if (instance == null) {
            String[] config = resolveConfig();
            instance = new MongoConnection(config[0], config[1]);
        }
        return instance;
    }

    private static String[] resolveConfig() {
        String envUri = System.getenv("FLOWDESK_MONGO_URI");
        String envDb = System.getenv("FLOWDESK_MONGO_DB");
        if (envUri != null && !envUri.isBlank()) {
            return new String[] {
                envUri.trim(),
                envDb == null || envDb.isBlank() ? DEFAULT_DATABASE : envDb.trim()
            };
        }
        String propUri = System.getProperty("flowdesk.mongo.uri");
        String propDb = System.getProperty("flowdesk.mongo.db");
        if (propUri != null && !propUri.isBlank()) {
            return new String[] {
                propUri.trim(),
                propDb == null || propDb.isBlank() ? DEFAULT_DATABASE : propDb.trim()
            };
        }
        Path configFile = resolveConfigFile();
        if (configFile != null && Files.isRegularFile(configFile)) {
            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(configFile)) {
                properties.load(input);
                String fileUri = properties.getProperty("mongodb.uri", "").trim();
                String fileDb = properties.getProperty("mongodb.database", DEFAULT_DATABASE).trim();
                if (!fileUri.isBlank() && !fileUri.contains("<db_password>")) {
                    return new String[] {
                        fileUri, fileDb.isBlank() ? DEFAULT_DATABASE : fileDb
                    };
                }
            } catch (IOException ignored) {
            }
        }
        return new String[] {"", DEFAULT_DATABASE};
    }

    private static Path resolveConfigFile() {
        Path projectDir = DataManager.getDataDirectory().getParent();
        if (projectDir != null) {
            Path candidate = projectDir.resolve("config").resolve("mongodb.properties");
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        Path local =
                Path.of(System.getProperty("user.dir"))
                        .toAbsolutePath()
                        .normalize()
                        .resolve("config")
                        .resolve("mongodb.properties");
        return Files.isRegularFile(local) ? local : null;
    }

    public synchronized boolean connect() {
        if (connected && database != null) {
            return true;
        }
        if (uri == null || uri.isBlank()) {
            connected = false;
            return false;
        }
        try {
            ConnectionString connectionString = new ConnectionString(uri);
            MongoClientSettings settings =
                    MongoClientSettings.builder()
                            .applyConnectionString(connectionString)
                            .applyToClusterSettings(
                                    builder -> builder.serverSelectionTimeout(5, TimeUnit.SECONDS))
                            .applyToSocketSettings(
                                    builder ->
                                            builder.connectTimeout(5, TimeUnit.SECONDS)
                                                    .readTimeout(8, TimeUnit.SECONDS))
                            .build();
            client = MongoClients.create(settings);
            database = client.getDatabase(databaseName);
            database.runCommand(new Document("ping", 1));
            connected = true;
            ensureAllCollections();
            return true;
        } catch (RuntimeException exception) {
            connected = false;
            close();
            return false;
        }
    }

    public synchronized void ensureAllCollections() {
        if (!connected || database == null) {
            throw new PersistenceException("No hay conexion disponible.");
        }
        Set<String> existing = new HashSet<>();
        for (String name : database.listCollectionNames()) {
            existing.add(name);
        }
        for (String collectionName : ALL_COLLECTIONS) {
            if (!existing.contains(collectionName)) {
                database.createCollection(collectionName);
            }
        }
    }

    public void initializeDataIfEmpty(IPasswordEncryptor encryptor) {
        if (!connected) {
            return;
        }
        MongoUserDAO userDAO = new MongoUserDAO(this, encryptor);
        List<User> existingUsers = userDAO.findAll();
        if (existingUsers.isEmpty()) {
            userDAO.create(new User("U_MANAGER", "gerente", "gerente123", Role.MANAGER));
            userDAO.create(new User("U_CASHIER", "cajero", "cajero123", Role.CASHIER));
            userDAO.create(new User("U_EMPLOYEE", "empleado", "empleado123", Role.EMPLOYEE));
        } else {
            for (User user : existingUsers) {
                if (!encryptor.isEncrypted(user.getPassword())) {
                    userDAO.update(user);
                }
            }
        }

        MongoCustomerDAO customerDAO = new MongoCustomerDAO(this);
        if (customerDAO.findAll().isEmpty()) {
            customerDAO.create(
                    new Customer(
                            "C-001",
                            "Papeleria Aurora",
                            "0984281659",
                            "1712345678",
                            "Av. Oswaldo Guayasamin Km 16, Tumbaco",
                            "1992-04-15"));
            customerDAO.create(
                    new Customer(
                            "C-002",
                            "Hospital Urgencias Medicas Tumbaco",
                            "0984717076",
                            "1723456789",
                            "Tumbaco Centro y Rosa Zarate",
                            "1988-09-21"));
            customerDAO.create(
                    new Customer(
                            "C-003",
                            "Distribuidora Del Valle",
                            "0995123456",
                            "1734567890",
                            "Via Interoceanica Km 14, Tumbaco",
                            "1995-11-08"));
        }

        seedArrayIfEmpty("categories", "categories.json");
        seedArrayIfEmpty("products", "products.json");
        seedArrayIfEmpty("services", "services.json");
        seedArrayIfEmpty("orders", "orders.json");
        seedArrayIfEmpty("movements", "movements.json");
        seedObjectIfEmpty("cash_register", "cash_register.json");
    }

    private void seedArrayIfEmpty(String collectionName, String fileName) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        if (collection.countDocuments() > 0) {
            return;
        }
        Path file = DataManager.getDataDirectory().resolve(fileName);
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (!parsed.isJsonArray()) {
                return;
            }
            JsonArray array = parsed.getAsJsonArray();
            List<Document> docs = new ArrayList<>();
            for (JsonElement element : array) {
                if (element.isJsonObject()) {
                    JsonObject obj = element.getAsJsonObject();
                    docs.add(Document.parse(obj.toString()));
                }
            }
            if (!docs.isEmpty()) {
                collection.insertMany(docs);
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    private void seedObjectIfEmpty(String collectionName, String fileName) {
        MongoCollection<Document> collection = database.getCollection(collectionName);
        if (collection.countDocuments() > 0) {
            return;
        }
        Path file = DataManager.getDataDirectory().resolve(fileName);
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
            if (parsed.isJsonObject()) {
                collection.insertOne(Document.parse(parsed.getAsJsonObject().toString()));
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    public MongoDatabase getDatabase() {
        if (!connected || database == null) {
            throw new PersistenceException("No hay conexion disponible.");
        }
        return database;
    }

    public boolean isConnected() {
        return connected;
    }

    @Override
    public synchronized void close() {
        if (client != null) {
            try {
                client.close();
            } catch (RuntimeException ignored) {
            }
            client = null;
        }
        database = null;
        connected = false;
    }
}
