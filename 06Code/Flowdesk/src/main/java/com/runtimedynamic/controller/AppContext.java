package com.runtimedynamic.controller;

import com.runtimedynamic.dao.DataManager;
import com.runtimedynamic.dao.IGenericDAO;
import com.runtimedynamic.dao.MongoConnection;
import com.runtimedynamic.dao.MongoCustomerDAO;
import com.runtimedynamic.dao.MongoUserDAO;
import com.runtimedynamic.models.Customer;
import com.runtimedynamic.models.User;
import com.runtimedynamic.utils.IPasswordEncryptor;
import com.runtimedynamic.utils.Sha256PasswordEncryptor;

public final class AppContext implements AutoCloseable {

    private final MongoConnection mongoConnection;
    private final AuthController authController;
    private final CustomerController customerController;

    private AppContext(
            MongoConnection mongoConnection,
            AuthController authController,
            CustomerController customerController) {
        this.mongoConnection = mongoConnection;
        this.authController = authController;
        this.customerController = customerController;
    }

    public static AppContext initialize() {
        IPasswordEncryptor encryptor = new Sha256PasswordEncryptor();
        MongoConnection connection = MongoConnection.getInstance();
        boolean connected = connection.connect();

        IGenericDAO<User> userDAO;
        IGenericDAO<Customer> customerDAO;

        if (connected) {
            connection.initializeDataIfEmpty(encryptor);
            userDAO = new MongoUserDAO(connection, encryptor);
            customerDAO = new MongoCustomerDAO(connection);
        } else {
            try {
                DataManager.loadAll();
            } catch (RuntimeException ignored) {
            }
            userDAO = DataManager.createJsonUserDAO(encryptor);
            customerDAO = DataManager.createJsonCustomerDAO();
        }

        return new AppContext(
                connection,
                new AuthController(userDAO, encryptor),
                new CustomerController(customerDAO));
    }

    public AuthController getAuthController() {
        return authController;
    }

    public CustomerController getCustomerController() {
        return customerController;
    }

    @Override
    public void close() {
        if (mongoConnection != null) {
            mongoConnection.close();
        }
    }
}
