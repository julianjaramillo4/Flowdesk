package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.runtimedynamic.models.PersistenceException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.bson.Document;

public final class MongoConnection implements AutoCloseable {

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
    private final MongoConfig config;
    private MongoClient client;
    private MongoDatabase database;
    private boolean connected;
    private String lastError;

    private MongoConnection(MongoConfig config) {
        this.config = config;
    }

    public static synchronized MongoConnection getInstance() {
        if (instance == null) {
            instance = new MongoConnection(MongoConfig.load());
        }
        return instance;
    }

    public static synchronized void resetInstance() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    public synchronized boolean connect() {
        if (connected && database != null) {
            return true;
        }
        if (!config.isConfigured()) {
            lastError = "Archivo config/mongodb.properties no configurado.";
            connected = false;
            return false;
        }
        try {
            ConnectionString connectionString = new ConnectionString(config.getUri());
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
            database = client.getDatabase(config.getDatabaseName());
            database.runCommand(new Document("ping", 1));
            connected = true;
            lastError = null;
            ensureAllCollections();
            return true;
        } catch (RuntimeException exception) {
            lastError = exception.getMessage();
            connected = false;
            close();
            return false;
        }
    }

    public synchronized void ensureAllCollections() {
        if (!connected || database == null) {
            throw new PersistenceException("No hay conexion activa con MongoDB.");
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

    public MongoDatabase getDatabase() {
        if (!connected || database == null) {
            throw new PersistenceException("No hay conexion activa con MongoDB.");
        }
        return database;
    }

    public boolean isConnected() {
        return connected;
    }

    public String getDatabaseName() {
        return config.getDatabaseName();
    }

    public String getLastError() {
        return lastError;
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
