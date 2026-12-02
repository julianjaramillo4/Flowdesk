package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.runtimedynamic.models.Role;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.runtimedynamic.models.Category;
import com.runtimedynamic.models.CustomItem;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.IPasswordEncryptor;
import org.bson.Document;

public final class MongoCollectionSeeder {

    private final MongoConnection connection;
    private final IPasswordEncryptor encryptor;

    public MongoCollectionSeeder(MongoConnection connection, IPasswordEncryptor encryptor) {
        this.connection = connection;
        this.encryptor = encryptor;
    }

    public void seedAllCollections() {
        if (!connection.isConnected()) {
            return;
        }
        connection.ensureAllCollections();
        seedEncryptedUsers();
        seedCustomers();
        seedJsonCollectionIfEmpty("categories", "categories.json");
        seedJsonCollectionIfEmpty("products", "products.json");
        seedJsonCollectionIfEmpty("services", "services.json");
        seedCustomItems();
        seedJsonCollectionIfEmpty("orders", "orders.json");
        seedJsonCollectionIfEmpty("movements", "movements.json");
        seedJsonObjectIfEmpty("cash_register", "cash_register.json");
        exportCollectionsToJsonDirectory();
    }

    private void seedEncryptedUsers() {
        MongoUserRepository userRepository = new MongoUserRepository(connection, encryptor);
        List<User> existing = userRepository.findAll();
        if (!existing.isEmpty()) {
            for (User user : existing) {
                if (!encryptor.isEncrypted(user.getPassword())) {
                    userRepository.update(user);
                }
            }
            return;
        }
        List<User> sourceUsers = loadSourceUsers();
        for (User user : sourceUsers) {
            if (userRepository.findByUsername(user.getUsername()) == null) {
                userRepository.create(user);
            }
        }
    }

    private List<User> loadSourceUsers() {
        List<User> defaults = new ArrayList<>();
        defaults.add(new User("U_MANAGER", "gerente", "gerente123", Role.MANAGER));
        defaults.add(new User("U_CASHIER", "cajero", "cajero123", Role.CASHIER));
        defaults.add(new User("U_EMPLOYEE", "empleado", "empleado123", Role.EMPLOYEE));
        return defaults;
    }

    private void seedCustomers() {
        MongoCustomerRepository customerRepository = new MongoCustomerRepository(connection);
        if (!customerRepository.findAll().isEmpty()) {
            return;
        }
        List<Customer> seedList = new ArrayList<>();
        seedList.add(
                new Customer(
                        "C-001",
                        "Papeleria Aurora",
                        "0984281659",
                        "1712345678",
                        "Av. Oswaldo Guayasamin Km 16, Tumbaco",
                        "1992-04-15"));
        seedList.add(
                new Customer(
                        "C-002",
                        "Hospital Urgencias Medicas Tumbaco",
                        "0984717076",
                        "1723456789",
                        "Tumbaco Centro y Rosa Zarate",
                        "1988-09-21"));
        seedList.add(
                new Customer(
                        "C-003",
                        "Distribuidora Del Valle",
                        "0995123456",
                        "1734567890",
                        "Via Interoceanica Km 14, Tumbaco",
                        "1995-11-08"));
        for (Customer customer : seedList) {
            try {
                customerRepository.create(customer);
            } catch (RuntimeException ignored) {
            }
        }
    }

    private void seedCustomItems() {
        MongoDatabase database = connection.getDatabase();
        MongoCollection<Document> collection = database.getCollection("custom_items");
        if (collection.countDocuments() > 0) {
            return;
        }
        Category category =
                new Category("CAT-PUB", "Publicidad Exterior", "Rotulos, vallas y corte laser");
        CustomItem banner =
                new CustomItem(
                        "ESP-001",
                        "Rotulo Luminoso Personalizado",
                        "Fabricacion e instalacion de rotulo luminoso en lona",
                        120.0,
                        25.0,
                        category);
        Document doc =
                new Document("id", banner.getId())
                        .append("name", banner.getName())
                        .append("description", banner.getDescription())
                        .append("price", banner.getPrice())
                        .append("setupFee", banner.getSetupFee())
                        .append("type", banner.getItemType())
                        .append(
                                "category",
                                new Document("categoryId", category.getCategoryId())
                                        .append("name", category.getName())
                                        .append("description", category.getDescription()));
        collection.insertOne(doc);
    }

    private void seedJsonCollectionIfEmpty(String collectionName, String fileName) {
        MongoDatabase database = connection.getDatabase();
        MongoCollection<Document> collection = database.getCollection(collectionName);
        if (collection.countDocuments() > 0) {
            return;
        }
        Path file = DataManager.getDataDirectory().resolve(fileName);
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(content);
            if (!parsed.isJsonArray()) {
                return;
            }
            JsonArray array = parsed.getAsJsonArray();
            List<Document> docs = new ArrayList<>();
            for (JsonElement element : array) {
                if (element.isJsonObject()) {
                    JsonObject obj = element.getAsJsonObject();
                    if ("orders".equals(collectionName) && obj.has("user")) {
                        JsonObject userObj = obj.getAsJsonObject("user");
                        if (userObj != null && userObj.has("password")) {
                            userObj.addProperty(
                                    "password",
                                    encryptor.encrypt(userObj.get("password").getAsString()));
                        }
                    }
                    docs.add(Document.parse(obj.toString()));
                }
            }
            if (!docs.isEmpty()) {
                collection.insertMany(docs);
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    private void seedJsonObjectIfEmpty(String collectionName, String fileName) {
        MongoDatabase database = connection.getDatabase();
        MongoCollection<Document> collection = database.getCollection(collectionName);
        if (collection.countDocuments() > 0) {
            return;
        }
        Path file = DataManager.getDataDirectory().resolve(fileName);
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(content);
            if (parsed.isJsonObject()) {
                collection.insertOne(Document.parse(parsed.getAsJsonObject().toString()));
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    public void exportCollectionsToJsonDirectory() {
        if (!connection.isConnected()) {
            return;
        }
        Path exportDir = DataManager.getDataDirectory().resolve("mongodb_collections");
        try {
            Files.createDirectories(exportDir);
            Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();
            MongoDatabase database = connection.getDatabase();
            for (String collectionName : MongoConnection.ALL_COLLECTIONS) {
                JsonArray array = new JsonArray();
                for (Document doc : database.getCollection(collectionName).find()) {
                    Document copy = new Document(doc);
                    copy.remove("_id");
                    array.add(JsonParser.parseString(copy.toJson()));
                }
                Files.writeString(
                        exportDir.resolve(collectionName + ".json"),
                        prettyGson.toJson(array),
                        StandardCharsets.UTF_8);
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    public static void main(String[] args) {
        MongoConnection connection = MongoConnection.getInstance();
        boolean ok = connection.connect();
        System.out.println("CONNECTED=" + ok);
        if (!ok) {
            System.out.println("ERROR=" + connection.getLastError());
            return;
        }
        MongoCollectionSeeder seeder =
                new MongoCollectionSeeder(connection, new Sha256PasswordEncryptor());
        seeder.seedAllCollections();
        MongoDatabase database = connection.getDatabase();
        for (String name : MongoConnection.ALL_COLLECTIONS) {
            System.out.println(name + "=" + database.getCollection(name).countDocuments());
        }
        connection.close();
    }
}
