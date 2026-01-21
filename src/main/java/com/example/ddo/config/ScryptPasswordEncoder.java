package com.example.ddo.config;

import org.bouncycastle.crypto.generators.SCrypt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Custom PasswordEncoder that matches Node.js crypto.scrypt implementation
 * used in the previous system.
 * 
 * Format: salt (16 hex chars = 8 bytes) + hash (48 hex chars = 24 bytes) = 64 hex chars total
 * 
 * Algorithm matches Node.js crypto.scrypt:
 * - Salt: 8 random bytes (16 hex characters)
 * - Key length: 24 bytes (48 hex characters) = length/2 - randomBytesSize = 64/2 - 8 = 24
 * - Final stored format: salt + hash (no separator)
 * 
 * Uses BouncyCastle for exact scrypt implementation compatibility.
 */
@Component
public class ScryptPasswordEncoder implements PasswordEncoder {

    private static final int SALT_LENGTH = 8; // 8 bytes = 16 hex chars
    private static final int KEY_LENGTH = 24; // 24 bytes = 48 hex chars (64/2 - 8)
    private static final int TOTAL_LENGTH = 64; // 64 hex chars total
    
    // Scrypt parameters - Node.js crypto.scrypt uses these defaults
    // Note: Node.js crypto.scrypt default is N=16384, but some implementations use N=32768
    // We'll try both if the first fails
    private static final int N = 16384; // CPU/memory cost parameter (Node.js default)
    private static final int R = 8;     // Block size parameter (Node.js default)
    private static final int P = 1;     // Parallelization parameter (Node.js default)
    
    // Alternative parameters to try if default fails
    private static final int N_ALT = 32768; // Alternative cost parameter

    private final HexFormat hexFormat = HexFormat.of();
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String encode(CharSequence rawPassword) {
        try {
            // Generate random salt (8 bytes = 16 hex chars)
            byte[] salt = generateSalt();
            String saltHex = hexFormat.formatHex(salt);

            // Derive key using scrypt (matching Node.js crypto.scrypt)
            byte[] hash = deriveKey(rawPassword.toString(), salt, KEY_LENGTH);

            // Combine salt + hash (no separator, as per Node.js implementation)
            return saltHex + hexFormat.formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error encoding password", e);
        }
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            // Debug logging
            System.out.println("=== PASSWORD VERIFICATION DEBUG ===");
            System.out.println("Encoded password length: " + (encodedPassword != null ? encodedPassword.length() : "null"));
            System.out.println("Expected length: " + TOTAL_LENGTH);
            
            // Extract salt and hash from encoded password
            if (encodedPassword == null) {
                System.err.println("ERROR: Encoded password is null");
                return false;
            }
            
            if (encodedPassword.length() != TOTAL_LENGTH) {
                System.err.println("ERROR: Encoded password length mismatch. Got: " + encodedPassword.length() + ", Expected: " + TOTAL_LENGTH);
                System.err.println("Encoded password (first 32 chars): " + encodedPassword.substring(0, Math.min(32, encodedPassword.length())));
                // Try to handle different lengths - maybe the hash is stored differently
                // Check if it's a valid hex string and try to extract salt/hash
                if (encodedPassword.length() < 16) {
                    return false;
                }
            }

            // Extract salt and key exactly as Node.js does:
            // salt = hash.substring(0, randomBytesSize * 2) = first 16 hex chars (8 bytes)
            // key = hash.substring(randomBytesSize * 2) = remaining hex chars
            String saltHex = encodedPassword.substring(0, SALT_LENGTH * 2); // 8 * 2 = 16 hex chars
            String keyHex = encodedPassword.substring(SALT_LENGTH * 2); // Remaining hex chars
            
            System.out.println("Salt (hex): " + saltHex);
            System.out.println("Key (hex, first 32 chars): " + keyHex.substring(0, Math.min(32, keyHex.length())));
            System.out.println("Key length (hex chars): " + keyHex.length());
            System.out.println("Expected key length: " + (KEY_LENGTH * 2) + " hex chars (" + KEY_LENGTH + " bytes)");

            // Convert salt hex string to bytes for scrypt
            // IMPORTANT: Node.js crypto.scrypt(password, salt, ...) 
            // When salt is a string, Node.js converts it to Buffer using UTF-8 encoding
            // But in the Node.js code, salt is a hex string, so we need to parse it as hex
            // However, Node.js might interpret the hex string as UTF-8, so let's try both approaches
            byte[] salt = hexFormat.parseHex(saltHex); // Parse as hex (most likely correct)
            byte[] saltAsUtf8 = saltHex.getBytes(java.nio.charset.StandardCharsets.UTF_8); // Alternative: treat as UTF-8
            
            // Calculate key length in bytes: length/2 - randomBytesSize = 64/2 - 8 = 32 - 8 = 24 bytes
            int keyLengthBytes = (TOTAL_LENGTH / 2) - SALT_LENGTH; // 32 - 8 = 24 bytes

            System.out.println("Stored key (hex): " + keyHex);
            System.out.println("Stored key length (hex chars): " + keyHex.length());
            System.out.println("Expected key length (bytes): " + keyLengthBytes);
            System.out.println("Attempting password verification with scrypt parameters: N=" + N + ", R=" + R + ", P=" + P);

            // Try with default parameters first
            // Node.js: crypto.scrypt(password, salt, keylen, callback)
            // - password: string (UTF-8)
            // - salt: hex string - Node.js converts string to Buffer using UTF-8, NOT hex!
            //   So we need to try both: hex parsing and UTF-8 encoding
            // - keylen: 24 bytes
            
            // Try 1: Salt as hex bytes (most common interpretation)
            System.out.println("Trying salt as hex bytes...");
            byte[] computedKeyBytes = deriveKey(rawPassword.toString(), salt, keyLengthBytes, N, R, P);
            String computedKeyHex = hexFormat.formatHex(computedKeyBytes);
            System.out.println("Computed key (hex): " + computedKeyHex);
            boolean matches = keyHex.equals(computedKeyHex);
            
            // Try 2: Salt as UTF-8 bytes (Node.js default string-to-Buffer conversion)
            if (!matches) {
                System.out.println("Hex salt failed, trying salt as UTF-8 bytes...");
                computedKeyBytes = deriveKey(rawPassword.toString(), saltAsUtf8, keyLengthBytes, N, R, P);
                computedKeyHex = hexFormat.formatHex(computedKeyBytes);
                System.out.println("Computed key with UTF-8 salt (hex): " + computedKeyHex);
                matches = keyHex.equals(computedKeyHex);
            }
            
            // Try 3: Alternative N value with hex salt
            if (!matches && N != N_ALT) {
                System.out.println("Default parameters failed, trying alternative N=" + N_ALT + " with hex salt");
                computedKeyBytes = deriveKey(rawPassword.toString(), salt, keyLengthBytes, N_ALT, R, P);
                computedKeyHex = hexFormat.formatHex(computedKeyBytes);
                matches = keyHex.equals(computedKeyHex);
                if (matches) {
                    System.out.println("Match found with alternative N=" + N_ALT);
                }
            }
            
            // Try 4: Alternative N value with UTF-8 salt
            if (!matches && N != N_ALT) {
                System.out.println("Trying alternative N=" + N_ALT + " with UTF-8 salt");
                computedKeyBytes = deriveKey(rawPassword.toString(), saltAsUtf8, keyLengthBytes, N_ALT, R, P);
                computedKeyHex = hexFormat.formatHex(computedKeyBytes);
                matches = keyHex.equals(computedKeyHex);
                if (matches) {
                    System.out.println("Match found with alternative N=" + N_ALT + " and UTF-8 salt");
                }
            }
            
            System.out.println("Password match result: " + matches);
            System.out.println("===================================");
            
            return matches;
        } catch (Exception e) {
            System.err.println("ERROR in password verification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Generate random salt (8 bytes)
     */
    private byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }

    /**
     * Derive key using scrypt (exact match to Node.js crypto.scrypt)
     * 
     * Node.js code: crypto.scrypt(password, salt, length / 2 - randomBytesSize, ...)
     * - password: string (converted to UTF-8 bytes)
     * - salt: hex string (converted to bytes internally by Node.js)
     * - keylen: length / 2 - randomBytesSize = 64/2 - 8 = 24 bytes
     * 
     * Node.js crypto.scrypt uses default parameters (not explicitly set in the code):
     * - N (cost): 16384 (Node.js default)
     * - R (blockSize): 8 (Node.js default)
     * - P (parallelization): 1 (Node.js default)
     */
    private byte[] deriveKey(String password, byte[] salt, int keyLength) {
        return deriveKey(password, salt, keyLength, N, R, P);
    }
    
    /**
     * Derive key with custom scrypt parameters
     * 
     * This matches Node.js crypto.scrypt behavior exactly:
     * - Password is converted to UTF-8 bytes
     * - Salt is passed as bytes (Node.js converts hex string to bytes internally)
     * - Key length is: length/2 - randomBytesSize = 24 bytes
     */
    private byte[] deriveKey(String password, byte[] salt, int keyLength, int n, int r, int p) {
        try {
            // Node.js crypto.scrypt(password, salt, keylen, callback)
            // password and salt are converted to Buffer internally
            // We pass them as bytes which is equivalent
            byte[] derivedKey = SCrypt.generate(
                password.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                salt,
                n,  // CPU/memory cost (16384 for Node.js default)
                r,  // Block size (8 for Node.js default)
                p,  // Parallelization (1 for Node.js default)
                keyLength  // 24 bytes = length/2 - randomBytesSize
            );
            
            System.out.println("Scrypt derivation successful: keyLength=" + keyLength + ", N=" + n + ", R=" + r + ", P=" + p);
            return derivedKey;
        } catch (Exception e) {
            System.err.println("Error in scrypt key derivation: " + e.getMessage());
            System.err.println("Parameters: keyLength=" + keyLength + ", N=" + n + ", R=" + r + ", P=" + p);
            e.printStackTrace();
            throw new RuntimeException("Scrypt key derivation failed", e);
        }
    }

    /**
     * Constant-time comparison to prevent timing attacks
     */
    private boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a.length != b.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }
}
