package com.runtimedynamic.controller;

import com.runtimedynamic.models.*;

import com.runtimedynamic.models.PersistenceException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;
import com.runtimedynamic.models.IPasswordEncryptor;
import com.runtimedynamic.models.Validation;

public class Sha256PasswordEncryptor implements IPasswordEncryptor {

    private static final String PREFIX = "SHA256$";
    private static final int SALT_BYTES = 16;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String encrypt(String rawPassword) {
        Validation.requireText(rawPassword, "contrasena");
        if (isEncrypted(rawPassword)) {
            return rawPassword;
        }
        byte[] salt = new byte[SALT_BYTES];
        secureRandom.nextBytes(salt);
        String saltHex = HexFormat.of().formatHex(salt);
        String hashHex = digestHex(saltHex, rawPassword);
        return PREFIX + saltHex + "$" + hashHex;
    }

    @Override
    public boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (!isEncrypted(storedPassword)) {
            return storedPassword.equals(rawPassword);
        }
        String[] parts = storedPassword.split("\\$");
        if (parts.length != 3) {
            return false;
        }
        String expectedHash = digestHex(parts[1], rawPassword);
        return MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX) && value.split("\\$").length == 3;
    }

    private String digestHex(String saltHex, String rawPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String saltedInput = saltHex + ":" + rawPassword;
            byte[] hash = digest.digest(saltedInput.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new PersistenceException("No se pudo inicializar el cifrado SHA-256.", exception);
        }
    }
}
