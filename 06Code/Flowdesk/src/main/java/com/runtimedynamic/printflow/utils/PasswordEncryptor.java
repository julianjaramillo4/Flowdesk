package com.runtimedynamic.printflow.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;

public class PasswordEncryptor {

    private static final String PREFIX = "SHA256$";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String encrypt(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException("Ingrese una contraseña.");
        }
        if (isEncrypted(rawPassword)) {
            return rawPassword;
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltHex = HexFormat.of().formatHex(salt);
        return PREFIX + saltHex + "$" + digest(saltHex, rawPassword);
    }

    public static boolean matches(String rawPassword, String storedPassword) {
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
        String expected = digest(parts[1], rawPassword);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8));
    }

    public static boolean isEncrypted(String value) {
        return value != null && value.startsWith(PREFIX) && value.split("\\$").length == 3;
    }

    private static String digest(String saltHex, String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest((saltHex + ":" + rawPassword).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
