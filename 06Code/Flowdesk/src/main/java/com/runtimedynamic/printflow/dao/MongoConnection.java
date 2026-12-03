package com.runtimedynamic.printflow.dao;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import org.bson.Document;

public final class MongoConnection {

    private static final String DEFAULT_DB = "printflow_db";
    private static MongoConnection instance;

    private MongoClient client;
    private MongoDatabase database;
    private boolean connected;

    private MongoConnection() {
        connect();
    }

    public static synchronized MongoConnection getInstance() {
        if (instance == null) {
            instance = new MongoConnection();
        }
        return instance;
    }

    private void connect() {
        String[] config = loadConfig();
        if (config[0].isBlank()) {
            connected = false;
            return;
        }
        try {
            MongoClientSettings settings = MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(config[0]))
                    .applyToClusterSettings(b -> b.serverSelectionTimeout(5, TimeUnit.SECONDS))
                    .applyToSocketSettings(b -> b.connectTimeout(5, TimeUnit.SECONDS).readTimeout(8, TimeUnit.SECONDS))
                    .build();
            client = MongoClients.create(settings);
            database = client.getDatabase(config[1]);
            database.runCommand(new Document("ping", 1));
            connected = true;
        } catch (RuntimeException ex) {
            connected = false;
            close();
        }
    }

    private String[] loadConfig() {
        String envUri = System.getenv("PRINTFLOW_MONGO_URI");
        String envDb = System.getenv("PRINTFLOW_MONGO_DB");
        if (envUri != null && !envUri.isBlank()) {
            return new String[]{envUri.trim(), envDb == null || envDb.isBlank() ? DEFAULT_DB : envDb.trim()};
        }
        Path file = Path.of(System.getProperty("user.dir"), "config", "mongodb.properties");
        if (!Files.isRegularFile(file)) {
            file = Path.of("config", "mongodb.properties");
        }
        if (Files.isRegularFile(file)) {
            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(file)) {
                props.load(in);
                String uri = props.getProperty("mongodb.uri", "").trim();
                String db = props.getProperty("mongodb.database", DEFAULT_DB).trim();
                if (!uri.isBlank() && !uri.contains("<db_password>")) {
                    return new String[]{uri, db.isBlank() ? DEFAULT_DB : db};
                }
            } catch (IOException ignored) {
            }
        }
        return new String[]{"", DEFAULT_DB};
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
