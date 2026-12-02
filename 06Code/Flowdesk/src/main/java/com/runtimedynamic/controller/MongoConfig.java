package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class MongoConfig {

    private static final String DEFAULT_DATABASE = "flowdesk_db";
    private final String uri;
    private final String databaseName;

    private MongoConfig(String uri, String databaseName) {
        this.uri = uri;
        this.databaseName = databaseName;
    }

    public static MongoConfig load() {
        String envUri = System.getenv("FLOWDESK_MONGO_URI");
        String envDb = System.getenv("FLOWDESK_MONGO_DB");
        if (envUri != null && !envUri.isBlank()) {
            return new MongoConfig(
                    envUri.trim(),
                    envDb == null || envDb.isBlank() ? DEFAULT_DATABASE : envDb.trim());
        }

        String propUri = System.getProperty("flowdesk.mongo.uri");
        String propDb = System.getProperty("flowdesk.mongo.db");
        if (propUri != null && !propUri.isBlank()) {
            return new MongoConfig(
                    propUri.trim(),
                    propDb == null || propDb.isBlank() ? DEFAULT_DATABASE : propDb.trim());
        }

        Path configFile = resolveConfigFile();
        if (configFile != null && Files.isRegularFile(configFile)) {
            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(configFile)) {
                properties.load(input);
                String fileUri = properties.getProperty("mongodb.uri", "").trim();
                String fileDb = properties.getProperty("mongodb.database", DEFAULT_DATABASE).trim();
                if (!fileUri.isBlank() && !fileUri.contains("<db_password>")) {
                    return new MongoConfig(
                            fileUri, fileDb.isBlank() ? DEFAULT_DATABASE : fileDb);
                }
            } catch (IOException ignored) {
            }
        }

        return new MongoConfig("", DEFAULT_DATABASE);
    }

    private static Path resolveConfigFile() {
        Path dataDir = DataManager.getDataDirectory();
        Path projectDir = dataDir.getParent();
        if (projectDir != null) {
            Path candidate = projectDir.resolve("config").resolve("mongodb.properties");
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }
        Path workingCandidate =
                Path.of(System.getProperty("user.dir"))
                        .toAbsolutePath()
                        .normalize()
                        .resolve("config")
                        .resolve("mongodb.properties");
        return Files.isRegularFile(workingCandidate) ? workingCandidate : null;
    }

    public boolean isConfigured() {
        return uri != null && !uri.isBlank();
    }

    public String getUri() {
        return uri;
    }

    public String getDatabaseName() {
        return databaseName;
    }
}
