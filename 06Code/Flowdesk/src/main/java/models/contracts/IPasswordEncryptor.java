package models.contracts;

public interface IPasswordEncryptor {
    String encrypt(String rawPassword);

    boolean matches(String rawPassword, String storedPassword);

    boolean isEncrypted(String value);
}
