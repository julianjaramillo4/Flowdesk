package com.runtimedynamic.flowdesk.dao;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.WriteConcern;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.bson.Document;

public final class MongoConnection {

    private static final String DEFAULT_DB = "flowdesk_db";
    private static final AtomicLong CACHE_EPOCH = new AtomicLong(1L);
    private static volatile MongoConnection instance;

    private MongoClient client;
    private MongoDatabase database;
    private boolean connected;

    private MongoConnection() {
        connect();
    }

    public static MongoConnection getInstance() {
        MongoConnection current = instance;
        if (current == null) {
            synchronized (MongoConnection.class) {
                if (instance == null) {
                    instance = new MongoConnection();
                }
                current = instance;
            }
        }
        return current;
    }

    public static void warmUpAsync() {
        Thread worker = new Thread(() -> {
            MongoConnection conn = getInstance();
            if (conn.isConnected()) {
                new UserDAO();
                new CategoryDAO();
                new CatalogDAO();
                new CustomerDAO().findAll();
            }
        }, "flowdesk-mongo-warmup");
        worker.setDaemon(true);
        worker.start();
    }

    public static long getCacheEpoch() {
        return CACHE_EPOCH.get();
    }

    public static void invalidateAllCaches() {
        CACHE_EPOCH.incrementAndGet();
    }

    private void connect() {
        String[] config = loadConfig();
        if (config[0].isBlank()) {
            connected = false;
            return;
        }
        try {
            String sanitizedUri = config[0].replaceAll("([?&]w=)majority\\.(?=&|$)", "$1majority");
            ConnectionString connectionString = new ConnectionString(sanitizedUri);
            MongoClientSettings.Builder settingsBuilder = MongoClientSettings.builder()
                    .applyConnectionString(connectionString)
                    .applyToConnectionPoolSettings(b -> b.minSize(0).maxSize(10).maxWaitTime(10, TimeUnit.SECONDS))
                    .applyToClusterSettings(b -> b.serverSelectionTimeout(15, TimeUnit.SECONDS))
                    .applyToSocketSettings(b -> b.connectTimeout(10, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS));
            if (connectionString.getWriteConcern() != null
                    && "majority.".equals(connectionString.getWriteConcern().getWString())) {
                settingsBuilder.writeConcern(WriteConcern.MAJORITY);
            }
            client = MongoClients.create(settingsBuilder.build());
            database = client.getDatabase(config[1]);
            database.runCommand(new Document("ping", 1));
            connected = true;
        } catch (RuntimeException ex) {
            System.err.println("[MongoConnection] Error conectando a MongoDB: " + ex.getMessage());
            connected = false;
            close();
        }
    }

    private String[] loadConfig() {
        String envUri = System.getenv("FLOWDESK_MONGO_URI");
        String envDb = System.getenv("FLOWDESK_MONGO_DB");
        if (envUri != null && !envUri.isBlank()) {
            String resolved = PasswordEncryptor.decryptSecret(envUri.trim());
            return new String[]{resolved, envDb == null || envDb.isBlank() ? DEFAULT_DB : envDb.trim()};
        }
        Path file = Path.of(System.getProperty("user.dir"), "config", "mongodb.properties");
        if (!Files.isRegularFile(file)) {
            file = Path.of("config", "mongodb.properties");
        }
        if (!Files.isRegularFile(file)) {
            file = Path.of("06Code", "Flowdesk", "config", "mongodb.properties");
        }
        if (Files.isRegularFile(file)) {
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
                String rawUri = props.getProperty("mongodb.uri", "").trim();
                String db = props.getProperty("mongodb.database", DEFAULT_DB).trim();
                if (!rawUri.isBlank() && !rawUri.contains("<db_password>")) {
                    String resolvedUri;
                    if (PasswordEncryptor.isEncryptedSecret(rawUri)) {
                        resolvedUri = PasswordEncryptor.decryptSecret(rawUri);
                    } else {
                        resolvedUri = rawUri;
                        persistEncryptedUri(file, props, resolvedUri, db);
                    }
                    return new String[]{resolvedUri, db.isBlank() ? DEFAULT_DB : db};
                }
            } catch (IOException | RuntimeException ignored) {
            }
        }
        return new String[]{"", DEFAULT_DB};
    }

    private void persistEncryptedUri(Path file, Properties props, String plainUri, String db) {
        try {
            props.setProperty("mongodb.uri", PasswordEncryptor.encryptSecret(plainUri));
            props.setProperty("mongodb.database", db.isBlank() ? DEFAULT_DB : db);
            try (OutputStream out = Files.newOutputStream(file)) {
                props.store(out, "FlowDesk MongoDB Atlas (URI cifrada con AES-256-GCM)");
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    public boolean isConnected() {
        return connected && database != null;
    }

    public MongoCollection<Document> getCollection(String name) {
        return database.getCollection(name);
    }

    public void close() {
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

    public static String extractDate(Document doc) {
        Object value = doc.get("date");
        if (value instanceof String text) {
            return text;
        }
        if (value instanceof Document d) {
            int y = d.getInteger("year", 2026);
            int m = d.getInteger("month", 1);
            int day = d.getInteger("day", 1);
            return String.format("%04d-%02d-%02d", y, m, day);
        }
        return "";
    }

    public static double extractDouble(Document doc, String key) {
        Object value = doc.get(key);
        if (value instanceof Number num) {
            return num.doubleValue();
        }
        return 0.0;
    }
}
