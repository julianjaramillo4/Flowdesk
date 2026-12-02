package com.runtimedynamic.dao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonWriter;
import com.runtimedynamic.models.CashMovement;
import com.runtimedynamic.models.CashRegister;
import com.runtimedynamic.models.CatalogItem;
import com.runtimedynamic.models.Category;
import com.runtimedynamic.models.CustomItem;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.PersistenceException;
import com.runtimedynamic.models.Product;
import com.runtimedynamic.models.Service;
import com.runtimedynamic.models.User;
import com.runtimedynamic.models.ValidationException;
import com.runtimedynamic.models.WorkOrder;
import com.runtimedynamic.utils.IPasswordEncryptor;
import com.runtimedynamic.utils.Validation;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class DataManager {

    private static final JsonSerializer<CatalogItem> itemSerializer =
            (src, typeOfSrc, context) -> {
                JsonObject jsonObject = context.serialize(src).getAsJsonObject();
                jsonObject.addProperty("type", src.getItemType());
                return jsonObject;
            };

    private static final JsonDeserializer<CatalogItem> itemDeserializer =
            (json, typeOfT, context) -> {
                JsonObject jsonObject = json.getAsJsonObject();
                String type = jsonObject.get("type").getAsString();
                if ("PRODUCTO".equals(type)) return context.deserialize(jsonObject, Product.class);
                if ("SERVICIO".equals(type)) return context.deserialize(jsonObject, Service.class);
                if ("PERSONALIZADO".equals(type))
                    return context.deserialize(jsonObject, CustomItem.class);
                throw new JsonParseException("Tipo desconocido: " + type);
            };

    private static final Gson gson =
            new GsonBuilder()
                    .setPrettyPrinting()
                    .registerTypeAdapter(CatalogItem.class, itemSerializer)
                    .registerTypeAdapter(CatalogItem.class, itemDeserializer)
                    .create();

    private static void writeJson(Object data, Writer writer) throws IOException {
        JsonWriter jsonWriter = gson.newJsonWriter(writer);
        jsonWriter.setIndent("    ");
        gson.toJson(data, data.getClass(), jsonWriter);
        jsonWriter.flush();
    }

    public static Path getDataDirectory() {
        String configuredDirectory = System.getProperty("flowdesk.dataDirectory");
        if (configuredDirectory != null && !configuredDirectory.isBlank()) {
            return Path.of(configuredDirectory).toAbsolutePath().normalize();
        }
        try {
            Path codeLocation =
                    Path.of(
                            DataManager.class
                                    .getProtectionDomain()
                                    .getCodeSource()
                                    .getLocation()
                                    .toURI());
            Path projectDirectory = findProjectDirectory(codeLocation);
            if (projectDirectory != null) {
                return projectDirectory.resolve("datos_flowdesk");
            }
        } catch (URISyntaxException exception) {
            throw new PersistenceException("No se pudo localizar la carpeta de datos.", exception);
        }
        Path workingDirectory =
                Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
        Path projectDirectory = findProjectDirectory(workingDirectory);
        return (projectDirectory == null ? workingDirectory : projectDirectory)
                .resolve("datos_flowdesk");
    }

    private static Path findProjectDirectory(Path location) {
        Path current = Files.isDirectory(location) ? location : location.getParent();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("pom.xml"))
                    && Files.isDirectory(current.resolve("src"))) {
                return current;
            }
            Path nestedProject = current.resolve("06Code/Flowdesk");
            if (Files.isRegularFile(nestedProject.resolve("pom.xml"))) {
                return nestedProject;
            }
            current = current.getParent();
        }
        return null;
    }

    public static void init() {
        try {
            Files.createDirectories(getDataDirectory());
        } catch (IOException exception) {
            throw new PersistenceException("No se pudo crear la carpeta de datos.", exception);
        }
    }

    public static void saveUsers() {
        init();
        Path temporaryFile = null;
        try {
            Path directory = getDataDirectory();
            temporaryFile = Files.createTempFile(directory, "users-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                writeJson(User.getAll(), writer);
            }
            Path destination = directory.resolve("users.json");
            try {
                Files.move(
                        temporaryFile,
                        destination,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new PersistenceException(
                    "No se pudieron guardar las cuentas. Intente nuevamente.", exception);
        } finally {
            if (temporaryFile != null) temporaryFile.toFile().delete();
        }
    }

    public static void loadUsers() {
        init();
        Path file = getDataDirectory().resolve("users.json");
        if (!Files.exists(file)) {
            User.setAll(new ArrayList<>());
            return;
        }
        ArrayList<User> previousUsers = new ArrayList<>(User.getAll());
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Type usersType = new TypeToken<ArrayList<User>>() {}.getType();
            ArrayList<User> loadedUsers = gson.fromJson(reader, usersType);
            if (loadedUsers == null || loadedUsers.contains(null)) {
                throw new ValidationException("El archivo de cuentas no es valido.");
            }
            User.setAll(new ArrayList<>());
            for (User user : loadedUsers) {
                user.register();
            }
        } catch (IOException | JsonParseException | ValidationException exception) {
            User.setAll(previousUsers);
            throw new PersistenceException(
                    "No se pudieron cargar las cuentas. Revise el archivo de usuarios.", exception);
        }
    }

    public static <T> void saveList(List<T> items, String fileName) {
        init();
        try (Writer writer =
                new FileWriter(
                        getDataDirectory().resolve(fileName + ".json").toFile(),
                        StandardCharsets.UTF_8)) {
            writeJson(items, writer);
        } catch (IOException e) {
            throw new PersistenceException("Error al guardar " + fileName + ".json", e);
        }
    }

    public static <T> List<T> loadList(String fileName, Type listType) {
        init();
        File file = getDataDirectory().resolve(fileName + ".json").toFile();
        if (!file.exists()) return new ArrayList<>();
        try (Reader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            List<T> items = gson.fromJson(reader, listType);
            return items != null ? items : new ArrayList<>();
        } catch (IOException | JsonParseException e) {
            throw new PersistenceException(
                    "Error critico al cargar " + fileName + ".json.", e);
        }
    }

    public static void saveAll() {
        saveUsers();
        saveList(Customer.getAll(), "customers");
        saveList(Category.getAll(), "categories");
        saveList(Product.getAll(), "products");
        saveList(Service.getAll(), "services");
        saveList(WorkOrder.getAll(), "orders");
        saveList(CashMovement.getAll(), "movements");
    }

    public static void loadAll() {
        loadUsers();
        Customer.setAll(loadList("customers", new TypeToken<ArrayList<Customer>>() {}.getType()));
        Category.setAll(loadList("categories", new TypeToken<ArrayList<Category>>() {}.getType()));
        Product.setAll(loadList("products", new TypeToken<ArrayList<Product>>() {}.getType()));
        Service.setAll(loadList("services", new TypeToken<ArrayList<Service>>() {}.getType()));
        WorkOrder.setAll(loadList("orders", new TypeToken<ArrayList<WorkOrder>>() {}.getType()));
        CashMovement.setAll(
                loadList("movements", new TypeToken<ArrayList<CashMovement>>() {}.getType()));
    }

    public static void saveCashRegister(CashRegister cashRegister) {
        init();
        try (Writer writer =
                new FileWriter(
                        getDataDirectory().resolve("cash_register.json").toFile(),
                        StandardCharsets.UTF_8)) {
            writeJson(cashRegister, writer);
        } catch (IOException e) {
            throw new PersistenceException("Error al guardar cash_register.json", e);
        }
    }

    public static CashRegister loadCashRegister() {
        init();
        File file = getDataDirectory().resolve("cash_register.json").toFile();
        if (!file.exists()) return new CashRegister();
        try (Reader reader = new FileReader(file, StandardCharsets.UTF_8)) {
            CashRegister cashRegister = gson.fromJson(reader, CashRegister.class);
            return cashRegister != null ? cashRegister : new CashRegister();
        } catch (IOException | JsonParseException e) {
            throw new PersistenceException("Error critico al cargar cash_register.json.", e);
        }
    }

    public static IGenericDAO<Customer> createJsonCustomerDAO() {
        return new IGenericDAO<>() {
            @Override
            public void create(Customer entity) {
                Validation.requireValue(entity, "cliente");
                entity.register();
                saveList(Customer.getAll(), "customers");
            }

            @Override
            public List<Customer> findAll() {
                return new ArrayList<>(Customer.getAll());
            }

            @Override
            public Customer findById(String id) {
                if (id == null || id.isBlank()) {
                    return null;
                }
                for (Customer customer : Customer.getAll()) {
                    if (Validation.sameIdentifier(customer.getCustomerId(), id)) {
                        return customer;
                    }
                }
                return null;
            }

            @Override
            public List<Customer> search(String query) {
                List<Customer> all = findAll();
                if (query == null || query.isBlank()) {
                    return all;
                }
                String normalized = query.strip().toLowerCase();
                List<Customer> result = new ArrayList<>();
                for (Customer customer : all) {
                    if (customer.getCustomerId().toLowerCase().contains(normalized)
                            || customer.getName().toLowerCase().contains(normalized)
                            || customer.getIdNumber().toLowerCase().contains(normalized)
                            || customer.getPhone().toLowerCase().contains(normalized)
                            || customer.getAddress().toLowerCase().contains(normalized)) {
                        result.add(customer);
                    }
                }
                return result;
            }

            @Override
            public void update(Customer entity) {
                Validation.requireValue(entity, "cliente");
                entity.validate();
                List<Customer> customers = Customer.getAll();
                int targetIndex = -1;
                for (int i = 0; i < customers.size(); i++) {
                    Customer current = customers.get(i);
                    if (Validation.sameIdentifier(current.getCustomerId(), entity.getCustomerId())) {
                        targetIndex = i;
                    } else if (Validation.sameIdentifier(
                            current.getIdNumber(), entity.getIdNumber())) {
                        throw new ValidationException("Ya existe otro cliente con esa cedula.");
                    }
                }
                if (targetIndex < 0) {
                    throw new ValidationException("Cliente no encontrado.");
                }
                customers.set(targetIndex, entity);
                saveList(customers, "customers");
            }

            @Override
            public boolean delete(String id) {
                if (id == null || id.isBlank()) {
                    return false;
                }
                boolean removed =
                        Customer.getAll()
                                .removeIf(
                                        customer ->
                                                Validation.sameIdentifier(
                                                        customer.getCustomerId(), id));
                if (removed) {
                    saveList(Customer.getAll(), "customers");
                }
                return removed;
            }
        };
    }

    public static IGenericDAO<User> createJsonUserDAO(IPasswordEncryptor encryptor) {
        return new IGenericDAO<>() {
            @Override
            public void create(User entity) {
                Validation.requireValue(entity, "usuario");
                entity.validate();
                String encrypted = encryptor.encrypt(entity.getPassword());
                User secured =
                        new User(entity.getUserId(), entity.getUsername(), encrypted, entity.getRole());
                secured.register();
                saveUsers();
            }

            @Override
            public List<User> findAll() {
                return new ArrayList<>(User.getAll());
            }

            @Override
            public User findById(String id) {
                if (id == null || id.isBlank()) {
                    return null;
                }
                for (User user : User.getAll()) {
                    if (Validation.sameIdentifier(user.getUserId(), id)) {
                        return user;
                    }
                }
                return null;
            }

            @Override
            public List<User> search(String query) {
                List<User> all = findAll();
                if (query == null || query.isBlank()) {
                    return all;
                }
                String normalized = query.strip().toLowerCase();
                List<User> result = new ArrayList<>();
                for (User user : all) {
                    if (user.getUserId().toLowerCase().contains(normalized)
                            || user.getUsername().toLowerCase().contains(normalized)) {
                        result.add(user);
                    }
                }
                return result;
            }

            @Override
            public void update(User entity) {
                Validation.requireValue(entity, "usuario");
                entity.validate();
                List<User> users = User.getAll();
                int index = -1;
                for (int i = 0; i < users.size(); i++) {
                    User current = users.get(i);
                    if (Validation.sameIdentifier(current.getUserId(), entity.getUserId())) {
                        index = i;
                    } else if (Validation.sameIdentifier(
                            current.getUsername(), entity.getUsername())) {
                        throw new ValidationException("Ese nombre de usuario ya esta en uso.");
                    }
                }
                if (index < 0) {
                    throw new ValidationException("Usuario no encontrado.");
                }
                String encrypted = encryptor.encrypt(entity.getPassword());
                users.set(
                        index,
                        new User(entity.getUserId(), entity.getUsername(), encrypted, entity.getRole()));
                saveUsers();
            }

            @Override
            public boolean delete(String id) {
                if (id == null || id.isBlank()) {
                    return false;
                }
                boolean removed =
                        User.getAll()
                                .removeIf(user -> Validation.sameIdentifier(user.getUserId(), id));
                if (removed) {
                    saveUsers();
                }
                return removed;
            }
        };
    }
}
