package app;

import controller.AuthController;
import controller.CustomerController;
import data.DataManager;
import data.JsonCustomerRepository;
import data.JsonUserRepository;
import data.MongoCollectionSeeder;
import data.MongoConnection;
import data.MongoCustomerRepository;
import data.MongoUserRepository;
import data.Sha256PasswordEncryptor;
import models.Customer;
import models.User;
import models.contracts.ICrudRepository;
import models.contracts.IPasswordEncryptor;

public final class AppContext implements AutoCloseable {

    private final MongoConnection mongoConnection;
    private final IPasswordEncryptor passwordEncryptor;
    private final AuthController authController;
    private final CustomerController customerController;
    private final boolean mongoActive;
    private final String connectionMessage;

    private AppContext(
            MongoConnection mongoConnection,
            IPasswordEncryptor passwordEncryptor,
            AuthController authController,
            CustomerController customerController,
            boolean mongoActive,
            String connectionMessage) {
        this.mongoConnection = mongoConnection;
        this.passwordEncryptor = passwordEncryptor;
        this.authController = authController;
        this.customerController = customerController;
        this.mongoActive = mongoActive;
        this.connectionMessage = connectionMessage;
    }

    public static AppContext initialize() {
        IPasswordEncryptor encryptor = new Sha256PasswordEncryptor();
        MongoConnection connection = MongoConnection.getInstance();
        boolean connected = connection.connect();

        ICrudRepository<User> userRepository;
        ICrudRepository<Customer> customerRepository;
        String message;

        if (connected) {
            MongoCollectionSeeder seeder = new MongoCollectionSeeder(connection, encryptor);
            seeder.seedAllCollections();
            userRepository = new MongoUserRepository(connection, encryptor);
            customerRepository = new MongoCustomerRepository(connection);
            message = "Conectado a MongoDB Atlas (" + connection.getDatabaseName() + ")";
        } else {
            try {
                DataManager.loadAll();
            } catch (RuntimeException ignored) {
            }
            userRepository = new JsonUserRepository(encryptor);
            customerRepository = new JsonCustomerRepository();
            message = "Modo respaldo JSON local (MongoDB no disponible)";
        }

        AuthController auth = new AuthController(userRepository, encryptor);
        CustomerController customers = new CustomerController(customerRepository);
        return new AppContext(connection, encryptor, auth, customers, connected, message);
    }

    public AuthController getAuthController() {
        return authController;
    }

    public CustomerController getCustomerController() {
        return customerController;
    }

    public IPasswordEncryptor getPasswordEncryptor() {
        return passwordEncryptor;
    }

    public boolean isMongoActive() {
        return mongoActive;
    }

    public String getConnectionMessage() {
        return connectionMessage;
    }

    @Override
    public void close() {
        if (mongoConnection != null) {
            mongoConnection.close();
        }
    }
}
