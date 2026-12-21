package com.runtimedynamic.flowdesk.dao;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.WriteConcern;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReplaceOptions;
import com.runtimedynamic.flowdesk.utils.PasswordEncryptor;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.bson.Document;

public final class MongoConnection {

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_CUSTOMERS = "customers";
    public static final String COLLECTION_CATEGORIES = "categories";
    public static final String COLLECTION_PRODUCTS = "products";
    public static final String COLLECTION_SERVICES = "services";
    public static final String COLLECTION_CUSTOM_ITEMS = "custom_items";
    public static final String COLLECTION_ORDERS = "orders";
    public static final String COLLECTION_ORDER_DETAILS = "order_details";
    public static final String COLLECTION_ORDER_PAYMENTS = "order_payments";
    public static final String COLLECTION_MOVEMENTS = "movements";
    public static final String COLLECTION_CASH_REGISTERS = "cash_registers";
    private static final String LEGACY_COLLECTION_CASH_REGISTER = "cash_register";
    public static final String COLLECTION_QUOTES = "quotes";
    public static final String COLLECTION_REPORTS_HISTORY = "reports_history";
    public static final String COLLECTION_AUDIT_LOGS = "audit_logs";

    private static final Map<String, String> COLLECTION_KEY_FIELDS = createCollectionSchema();
    private static final String DEFAULT_DB = "flowdesk_db";
    private static final AtomicLong CACHE_EPOCH = new AtomicLong(1L);
    private static volatile MongoConnection instance;

    private MongoClient client;
    private MongoDatabase database;
    private String databaseName = DEFAULT_DB;
    private boolean connected;

    private static Map<String, String> createCollectionSchema() {
        Map<String, String> schema = new LinkedHashMap<>();
        schema.put(COLLECTION_USERS, "userId");
        schema.put(COLLECTION_CUSTOMERS, "customerId");
        schema.put(COLLECTION_CATEGORIES, "categoryId");
        schema.put(COLLECTION_PRODUCTS, "id");
        schema.put(COLLECTION_SERVICES, "id");
        schema.put(COLLECTION_CUSTOM_ITEMS, "id");
        schema.put(COLLECTION_ORDERS, "orderId");
        schema.put(COLLECTION_ORDER_DETAILS, "detailId");
        schema.put(COLLECTION_ORDER_PAYMENTS, "paymentId");
        schema.put(COLLECTION_MOVEMENTS, "movementId");
        schema.put(COLLECTION_CASH_REGISTERS, "registerId");
        schema.put(COLLECTION_QUOTES, "quoteId");
        schema.put(COLLECTION_REPORTS_HISTORY, "reportId");
        schema.put(COLLECTION_AUDIT_LOGS, "logId");
        return java.util.Collections.unmodifiableMap(schema);
    }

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
                conn.ensureCollectionsAndIndexes();
                new UserDAO();
                new CategoryDAO();
                new CatalogDAO();
                new CustomerDAO().findAll();
            }
        }, "flowdesk-mongo-warmup");
        worker.setDaemon(true);
        worker.start();
    }

    public static boolean isCurrentlyConnected() {
        MongoConnection current = instance;
        return current != null && current.isConnected();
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
            databaseName = config[1];
            database = client.getDatabase(databaseName);
            database.runCommand(new Document("ping", 1));
            connected = true;
            ensureCollectionsAndIndexes();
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
        Path file = resolveMongoConfigFile();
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
            } catch (IOException | RuntimeException ex) {
                System.err.println("[MongoConnection] No se pudo leer o descifrar la configuración de MongoDB: " + ex.getMessage());
            }
        }
        return new String[]{"", DEFAULT_DB};
    }

    private static Path resolveMongoConfigFile() {
        List<Path> candidates = new ArrayList<>();
        String userDir = System.getProperty("user.dir", ".");
        candidates.add(Path.of(userDir, "config", "mongodb.properties"));
        candidates.add(Path.of(userDir, "app", "config", "mongodb.properties"));
        candidates.add(Path.of(userDir, "Flowdesk", "config", "mongodb.properties"));
        candidates.add(Path.of(userDir, "06Code", "Flowdesk", "config", "mongodb.properties"));
        Path baseDir = null;
        try {
            var codeSource = MongoConnection.class.getProtectionDomain().getCodeSource();
            if (codeSource != null && codeSource.getLocation() != null) {
                Path location = Path.of(codeSource.getLocation().toURI());
                baseDir = Files.isRegularFile(location) ? location.getParent() : location;
            }
        } catch (Exception ignored) {
        }
        for (Path anchor : new Path[]{Path.of(userDir).toAbsolutePath().normalize(), baseDir}) {
            Path current = anchor;
            for (int depth = 0; depth < 6 && current != null; depth++) {
                candidates.add(current.resolve("config").resolve("mongodb.properties"));
                current = current.getParent();
            }
        }
        String localAppData = System.getenv("LOCALAPPDATA");
        if (localAppData != null && !localAppData.isBlank()) {
            candidates.add(Path.of(localAppData, "FlowDesk", "config", "mongodb.properties"));
        }
        for (Path candidate : candidates) {
            if (candidate != null && Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        return candidates.get(0);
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

    public MongoClient getClient() {
        return client;
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public boolean ping() {
        if (database == null) {
            connected = false;
            return false;
        }
        try {
            database.runCommand(new Document("ping", 1));
            connected = true;
            return true;
        } catch (RuntimeException ex) {
            connected = false;
            return false;
        }
    }

    public synchronized boolean reconnect() {
        close();
        connect();
        return isConnected();
    }

    public static List<String> getRegisteredCollections() {
        return List.copyOf(COLLECTION_KEY_FIELDS.keySet());
    }

    public static Map<String, String> getCollectionSchema() {
        return COLLECTION_KEY_FIELDS;
    }

    public List<String> listCollectionNames() {
        if (!isConnected()) {
            return getRegisteredCollections();
        }
        List<String> names = new ArrayList<>();
        for (String name : database.listCollectionNames()) {
            names.add(name);
        }
        return names;
    }

    public synchronized void ensureCollectionsAndIndexes() {
        if (!isConnected()) {
            return;
        }
        Set<String> existing = new LinkedHashSet<>();
        try {
            for (String name : database.listCollectionNames()) {
                existing.add(name);
            }
        } catch (RuntimeException ignored) {
        }
        for (Map.Entry<String, String> entry : COLLECTION_KEY_FIELDS.entrySet()) {
            String collectionName = entry.getKey();
            String keyField = entry.getValue();
            try {
                if (!existing.contains(collectionName)) {
                    database.createCollection(collectionName);
                }
            } catch (RuntimeException ignored) {
            }
            try {
                database.getCollection(collectionName).createIndex(Indexes.ascending(keyField));
            } catch (RuntimeException ignored) {
            }
        }
        migrateLegacyCashRegisterCollection(existing);
    }

    private void migrateLegacyCashRegisterCollection(Set<String> existing) {
        if (!existing.contains(LEGACY_COLLECTION_CASH_REGISTER)) {
            return;
        }
        try {
            MongoCollection<Document> legacy = database.getCollection(LEGACY_COLLECTION_CASH_REGISTER);
            MongoCollection<Document> target = database.getCollection(COLLECTION_CASH_REGISTERS);
            int seq = 1;
            for (Document doc : legacy.find()) {
                Document copy = new Document(doc);
                Object originalId = copy.remove("_id");
                String registerId = extractString(copy, "registerId").trim();
                if (registerId.isEmpty()) {
                    String fallbackId = extractString(copy, "id").trim();
                    if (!fallbackId.isEmpty()) {
                        registerId = fallbackId;
                    } else if (originalId != null && !originalId.toString().isBlank()) {
                        registerId = originalId.toString().trim();
                    } else {
                        registerId = String.format("CR-LEGACY-%03d", seq);
                    }
                    copy.put("registerId", registerId);
                }
                target.replaceOne(
                        Filters.eq("registerId", registerId),
                        copy,
                        new ReplaceOptions().upsert(true));
                seq++;
            }
            legacy.drop();
            existing.remove(LEGACY_COLLECTION_CASH_REGISTER);
            invalidateAllCaches();
        } catch (RuntimeException ex) {
            System.err.println("[MongoConnection] No se pudo migrar colección legacy cash_register: " + ex.getMessage());
        }
    }

    public MongoCollection<Document> getCollection(String name) {
        if (!isConnected()) {
            throw new IllegalStateException("No hay una conexión activa a MongoDB.");
        }
        return database.getCollection(name);
    }

    public static String extractString(Document doc, String key) {
        if (doc == null) {
            return "";
        }
        Object value = doc.get(key);
        return value == null ? "" : value.toString();
    }

    public static int extractInt(Document doc, String key, int defaultValue) {
        if (doc == null) {
            return defaultValue;
        }
        Object value = doc.get(key);
        if (value instanceof Number num) {
            return num.intValue();
        }
        return defaultValue;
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
            int y = extractInt(d, "year", 2026);
            int m = extractInt(d, "month", 1);
            int day = extractInt(d, "day", 1);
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
