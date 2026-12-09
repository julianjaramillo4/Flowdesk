package com.runtimedynamic.flowdesk.utils;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class PasswordEncryptor {

    private static final String PREFIX = "SHA256$";
    private static final String SECRET_PREFIX = "ENC(";
    private static final String SECRET_SUFFIX = ")";
    private static final String DEFAULT_KEY_SEED = "FlowDesk-ImprentaTumbaco-AES256-Key-v1";
    private static final int GCM_IV_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;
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

    public static boolean isEncryptedSecret(String value) {
        return value != null && value.startsWith(SECRET_PREFIX) && value.endsWith(SECRET_SUFFIX) && value.length() > SECRET_PREFIX.length() + SECRET_SUFFIX.length();
    }

    public static String encryptSecret(String plainText) {
        if (plainText == null || plainText.isBlank()) {
            throw new IllegalArgumentException("El secreto a cifrar no puede estar vacío.");
        }
        if (isEncryptedSecret(plainText.trim())) {
            return plainText.trim();
        }
        try {
            byte[] iv = new byte[GCM_IV_BYTES];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, deriveAesKey(), new GCMParameterSpec(GCM_TAG_BITS, iv));
            byte[] encrypted = cipher.doFinal(plainText.trim().getBytes(StandardCharsets.UTF_8));
            byte[] combined = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);
            return SECRET_PREFIX + Base64.getEncoder().encodeToString(combined) + SECRET_SUFFIX;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("No se pudo cifrar el secreto de configuración.", ex);
        }
    }

    public static String decryptSecret(String storedValue) {
        if (storedValue == null || storedValue.isBlank()) {
            return "";
        }
        String trimmed = storedValue.trim();
        if (!isEncryptedSecret(trimmed)) {
            return trimmed;
        }
        try {
            String base64 = trimmed.substring(SECRET_PREFIX.length(), trimmed.length() - SECRET_SUFFIX.length());
            byte[] combined = Base64.getDecoder().decode(base64);
            if (combined.length <= GCM_IV_BYTES) {
                throw new IllegalArgumentException("Secreto cifrado inválido.");
            }
            byte[] iv = new byte[GCM_IV_BYTES];
            byte[] cipherBytes = new byte[combined.length - GCM_IV_BYTES];
            System.arraycopy(combined, 0, iv, 0, GCM_IV_BYTES);
            System.arraycopy(combined, GCM_IV_BYTES, cipherBytes, 0, cipherBytes.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, deriveAesKey(), new GCMParameterSpec(GCM_TAG_BITS, iv));
            return new String(cipher.doFinal(cipherBytes), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            throw new IllegalStateException("No se pudo descifrar las credenciales de configuración.", ex);
        }
    }

    private static SecretKeySpec deriveAesKey() throws NoSuchAlgorithmException {
        String seed = System.getenv("FLOWDESK_SECRET_KEY");
        if (seed == null || seed.isBlank()) {
            seed = DEFAULT_KEY_SEED;
        }
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = md.digest(seed.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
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
