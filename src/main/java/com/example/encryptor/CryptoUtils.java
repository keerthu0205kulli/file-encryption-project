package com.example.encryptor;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;

public class CryptoUtils {
    // constants
    private static final int SALT_LEN = 16;
    private static final int IV_LEN = 12; // 12 bytes for GCM recommended
    private static final int KEY_LEN = 256;
    private static final int ITERATIONS = 390_000;
    private static final String KDF_ALGO = "PBKDF2WithHmacSHA256";
    private static final String CIPHER_ALGO = "AES/GCM/NoPadding";

    private static final SecureRandom RANDOM = new SecureRandom();

    public static void encryptFile(Path in, Path out, char[] password) throws Exception {
        byte[] salt = new byte[SALT_LEN];
        RANDOM.nextBytes(salt);

        byte[] iv = new byte[IV_LEN];
        RANDOM.nextBytes(iv);

        SecretKey key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, key, spec);

        byte[] plaintext = Files.readAllBytes(in);
        byte[] ciphertext = cipher.doFinal(plaintext);

        // store: salt (16) || iv (12) || ciphertext
        byte[] outBytes = new byte[salt.length + iv.length + ciphertext.length];
        System.arraycopy(salt, 0, outBytes, 0, salt.length);
        System.arraycopy(iv, 0, outBytes, salt.length, iv.length);
        System.arraycopy(ciphertext, 0, outBytes, salt.length + iv.length, ciphertext.length);

        Files.write(out, outBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        // zero sensitive arrays
        Arrays.fill(plaintext, (byte)0);
        Arrays.fill(password, '\0');
    }

    public static void decryptFile(Path in, Path out, char[] password) throws Exception {
        byte[] content = Files.readAllBytes(in);
        if (content.length < SALT_LEN + IV_LEN + 1) throw new IllegalArgumentException("File too small or invalid format.");

        byte[] salt = Arrays.copyOfRange(content, 0, SALT_LEN);
        byte[] iv = Arrays.copyOfRange(content, SALT_LEN, SALT_LEN + IV_LEN);
        byte[] ciphertext = Arrays.copyOfRange(content, SALT_LEN + IV_LEN, content.length);

        SecretKey key = deriveKey(password, salt);
        Cipher cipher = Cipher.getInstance(CIPHER_ALGO);
        GCMParameterSpec spec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        byte[] plaintext = cipher.doFinal(ciphertext);
        Files.write(out, plaintext, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        // zero sensitive arrays
        Arrays.fill(plaintext, (byte)0);
        Arrays.fill(password, '\0');
    }

    private static SecretKey deriveKey(char[] password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LEN);
        SecretKeyFactory skf = SecretKeyFactory.getInstance(KDF_ALGO);
        byte[] keyBytes = skf.generateSecret(spec).getEncoded();
        SecretKey key = new SecretKeySpec(keyBytes, "AES");

        // zero keyBytes
        Arrays.fill(keyBytes, (byte)0);
        spec.clearPassword();
        return key;
    }
}
