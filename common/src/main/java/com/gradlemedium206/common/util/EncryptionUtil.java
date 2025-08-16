package com.gradlemedium206.common.util;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Arrays;
import java.util.Base64;

/**
 * Utility class for encryption, decryption, hashing, and security-related operations.
 * Provides methods for symmetric encryption/decryption, various hashing algorithms,
 * salt generation, and Base64 encoding/decoding.
 */
public class EncryptionUtil {

    /**
     * Default encryption algorithm used for symmetric encryption/decryption operations.
     */
    public static final String DEFAULT_ALGORITHM = "AES/CBC/PKCS5Padding";
    
    /**
     * Default hashing algorithm used for password hashing.
     */
    public static final String DEFAULT_HASH_ALGORITHM = "PBKDF2WithHmacSHA256";
    
    /**
     * Default salt length in bytes for hashing operations.
     */
    public static final int SALT_LENGTH = 16;
    
    // Private constants
    private static final int DEFAULT_KEY_LENGTH = 32; // 256 bits
    private static final int DEFAULT_ITERATION_COUNT = 65536;
    private static final int DEFAULT_KEY_SIZE = 256;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    
    /**
     * Encrypts plain text with the given key using the default encryption algorithm.
     *
     * @param plainText The text to encrypt
     * @param key The encryption key
     * @return Base64 encoded encrypted string
     * @throws RuntimeException if encryption fails
     */
    public static String encrypt(String plainText, String key) {
        try {
            // Generate random initialization vector
            byte[] iv = new byte[16];
            SECURE_RANDOM.nextBytes(iv);
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            
            // Create secret key
            SecretKeySpec secretKey = createSecretKey(key);
            
            // Initialize cipher for encryption
            Cipher cipher = Cipher.getInstance(DEFAULT_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivParameterSpec);
            
            // Encrypt the data
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            
            // Combine IV and encrypted data and return as Base64 string
            byte[] combined = new byte[iv.length + encryptedBytes.length];
            System.arraycopy(iv, 0, combined, 0, iv.length);
            System.arraycopy(encryptedBytes, 0, combined, iv.length, encryptedBytes.length);
            
            return Base64.getEncoder().encodeToString(combined);
        } catch (Exception e) {
            throw new RuntimeException("Error during encryption", e);
        }
    }
    
    /**
     * Decrypts encrypted text with the given key.
     *
     * @param encryptedText Base64 encoded encrypted text
     * @param key The decryption key (must be the same as the encryption key)
     * @return Decrypted plain text
     * @throws RuntimeException if decryption fails
     */
    public static String decrypt(String encryptedText, String key) {
        try {
            // Decode from Base64
            byte[] combined = Base64.getDecoder().decode(encryptedText);
            
            // Extract IV and encrypted data
            byte[] iv = new byte[16];
            byte[] encryptedBytes = new byte[combined.length - 16];
            System.arraycopy(combined, 0, iv, 0, iv.length);
            System.arraycopy(combined, 16, encryptedBytes, 0, encryptedBytes.length);
            
            // Create initialization vector and secret key
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            SecretKeySpec secretKey = createSecretKey(key);
            
            // Initialize cipher for decryption
            Cipher cipher = Cipher.getInstance(DEFAULT_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec);
            
            // Decrypt the data
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Error during decryption", e);
        }
    }
    
    /**
     * Creates a hash of input string using the default algorithm.
     *
     * @param input The input string to hash
     * @return Base64 encoded hash string
     */
    public static String hash(String input) {
        String salt = generateSalt();
        return hash(input, salt);
    }
    
    /**
     * Creates a salted hash of input string.
     *
     * @param input The input string to hash
     * @param salt The salt to use in hashing
     * @return Base64 encoded hash string with salt prefix
     */
    public static String hash(String input, String salt) {
        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            
            // Create PBE key spec and generate key
            KeySpec spec = new PBEKeySpec(input.toCharArray(), saltBytes, DEFAULT_ITERATION_COUNT, DEFAULT_KEY_SIZE);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(DEFAULT_HASH_ALGORITHM);
            byte[] hash = factory.generateSecret(spec).getEncoded();
            
            // Combine salt and hash
            byte[] combined = new byte[saltBytes.length + hash.length];
            System.arraycopy(saltBytes, 0, combined, 0, saltBytes.length);
            System.arraycopy(hash, 0, combined, saltBytes.length, hash.length);
            
            return Base64.getEncoder().encodeToString(combined);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error generating hash", e);
        }
    }
    
    /**
     * Generates a random salt for hashing using default salt length.
     *
     * @return Base64 encoded salt string
     */
    public static String generateSalt() {
        return generateSalt(SALT_LENGTH);
    }
    
    /**
     * Generates a random salt of specified length for hashing.
     *
     * @param length The length of salt in bytes
     * @return Base64 encoded salt string
     */
    public static String generateSalt(int length) {
        byte[] salt = new byte[length];
        SECURE_RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    
    /**
     * Verifies if input matches the hash.
     *
     * @param input The input string to verify
     * @param hash The hash to verify against (must include salt)
     * @return true if input matches the hash, false otherwise
     */
    public static boolean verifyHash(String input, String hash) {
        try {
            byte[] combined = Base64.getDecoder().decode(hash);
            
            // Extract salt from hash
            byte[] saltBytes = Arrays.copyOfRange(combined, 0, SALT_LENGTH);
            String salt = Base64.getEncoder().encodeToString(saltBytes);
            
            // Generate hash with extracted salt and compare
            String newHash = hash(input, salt);
            return hash.equals(newHash);
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Verifies if input with salt matches the hash.
     *
     * @param input The input string to verify
     * @param hash The hash to verify against
     * @param salt The salt to use for verification
     * @return true if input matches the hash, false otherwise
     */
    public static boolean verifyHash(String input, String hash, String salt) {
        String newHash = hash(input, salt);
        return hash.equals(newHash);
    }
    
    /**
     * Generates a random encryption key with default length.
     *
     * @return Base64 encoded key string
     */
    public static String generateKey() {
        return generateKey(DEFAULT_KEY_LENGTH);
    }
    
    /**
     * Generates a random encryption key of specified length.
     *
     * @param length The length of key in bytes
     * @return Base64 encoded key string
     */
    public static String generateKey(int length) {
        byte[] key = new byte[length];
        SECURE_RANDOM.nextBytes(key);
        return Base64.getEncoder().encodeToString(key);
    }
    
    /**
     * Encodes string to Base64.
     *
     * @param input The input string to encode
     * @return Base64 encoded string
     */
    public static String base64Encode(String input) {
        return Base64.getEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
    }
    
    /**
     * Decodes Base64 string.
     *
     * @param encodedInput Base64 encoded string
     * @return Decoded string
     */
    public static String base64Decode(String encodedInput) {
        byte[] decodedBytes = Base64.getDecoder().decode(encodedInput);
        return new String(decodedBytes, StandardCharsets.UTF_8);
    }
    
    /**
     * Creates MD5 hash of input string.
     * 
     * @param input The input string to hash
     * @return Hex string representation of MD5 hash
     * @throws RuntimeException if hashing fails
     */
    public static String md5Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating MD5 hash", e);
        }
    }
    
    /**
     * Creates SHA-256 hash of input string.
     * 
     * @param input The input string to hash
     * @return Hex string representation of SHA-256 hash
     * @throws RuntimeException if hashing fails
     */
    public static String sha256Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error generating SHA-256 hash", e);
        }
    }
    
    /**
     * Helper method to create a secret key from a string key.
     * 
     * @param key The string key
     * @return SecretKeySpec for encryption/decryption
     * @throws Exception if key creation fails
     */
    private static SecretKeySpec createSecretKey(String key) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        keyBytes = sha.digest(keyBytes);
        keyBytes = Arrays.copyOf(keyBytes, 16); // AES key size: 16 bytes for 128 bit encryption
        return new SecretKeySpec(keyBytes, "AES");
    }
    
    /**
     * Convert bytes to hexadecimal string representation.
     * 
     * @param bytes Byte array to convert
     * @return Hexadecimal string representation
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
    
    // Private constructor to prevent instantiation
    private EncryptionUtil() {
        // FIXME: Consider making some methods non-static for better testability
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }
}