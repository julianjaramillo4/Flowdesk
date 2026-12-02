package com.runtimedynamic.models;

public interface IPasswordEncryptor {
    String encrypt(String rawPassword);

    boolean matches(String rawPassword, String storedPassword);

    boolean isEncrypted(String value);
}
