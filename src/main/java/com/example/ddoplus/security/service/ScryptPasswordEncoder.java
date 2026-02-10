package com.example.ddoplus.security.service;

import org.bouncycastle.crypto.generators.SCrypt;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.HexFormat;

@Component
public class ScryptPasswordEncoder implements PasswordEncoder {

    private static final int SALT_LENGTH = 8;
    private static final int KEY_LENGTH = 24;
    private static final int TOTAL_LENGTH = 64;
    private static final int N = 16384;
    private static final int R = 8;
    private static final int P = 1;
    private static final int N_ALT = 32768;

    private final HexFormat hexFormat = HexFormat.of();
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public String encode(CharSequence rawPassword) {
        try {
            byte[] salt = generateSalt();
            String saltHex = hexFormat.formatHex(salt);
            byte[] hash = deriveKey(rawPassword.toString(), salt, KEY_LENGTH);
            return saltHex + hexFormat.formatHex(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error encoding password", e);
        }
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        try {
            System.out.println("=== PASSWORD VERIFICATION DEBUG ===");
            System.out.println("Encoded password length: " + (encodedPassword != null ? encodedPassword.length() : "null"));
            System.out.println("Expected length: " + TOTAL_LENGTH);

            if (encodedPassword == null) {
                System.err.println("ERROR: Encoded password is null");
                return false;
            }

            if (encodedPassword.length() != TOTAL_LENGTH) {
                System.err.println("ERROR: Encoded password length mismatch. Got: " + encodedPassword.length() + ", Expected: " + TOTAL_LENGTH);
                System.err.println("Encoded password (first 32 chars): " + encodedPassword.substring(0, Math.min(32, encodedPassword.length())));
                if (encodedPassword.length() < 16) {
                    return false;
                }
            }

            String saltHex = encodedPassword.substring(0, SALT_LENGTH * 2);
            String keyHex = encodedPassword.substring(SALT_LENGTH * 2);

            System.out.println("Salt (hex): " + saltHex);
            System.out.println("Key (hex, first 32 chars): " + keyHex.substring(0, Math.min(32, keyHex.length())));
            System.out.println("Key length (hex chars): " + keyHex.length());
            System.out.println("Expected key length: " + (KEY_LENGTH * 2) + " hex chars (" + KEY_LENGTH + " bytes)");

            byte[] salt = hexFormat.parseHex(saltHex);
            byte[] saltAsUtf8 = saltHex.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            int keyLengthBytes = (TOTAL_LENGTH / 2) - SALT_LENGTH;

            System.out.println("Stored key (hex): " + keyHex);
            System.out.println("Stored key length (hex chars): " + keyHex.length());
            System.out.println("Expected key length (bytes): " + keyLengthBytes);
            System.out.println("Attempting password verification with scrypt parameters: N=" + N + ", R=" + R + ", P=" + P);

            System.out.println("Trying salt as hex bytes...");
            byte[] computedKeyBytes = deriveKey(rawPassword.toString(), salt, keyLengthBytes, N, R, P);
            String computedKeyHex = hexFormat.formatHex(computedKeyBytes);
            System.out.println("Computed key (hex): " + computedKeyHex);
            boolean matches = keyHex.equals(computedKeyHex);

            if (!matches) {
                System.out.println("Hex salt failed, trying salt as UTF-8 bytes...");
                computedKeyBytes = deriveKey(rawPassword.toString(), saltAsUtf8, keyLengthBytes, N, R, P);
                computedKeyHex = hexFormat.formatHex(computedKeyBytes);
                System.out.println("Computed key with UTF-8 salt (hex): " + computedKeyHex);
                matches = keyHex.equals(computedKeyHex);
            }

            if (!matches && N != N_ALT) {
                System.out.println("Default parameters failed, trying alternative N=" + N_ALT + " with hex salt");
                computedKeyBytes = deriveKey(rawPassword.toString(), salt, keyLengthBytes, N_ALT, R, P);
                computedKeyHex = hexFormat.formatHex(computedKeyBytes);
                matches = keyHex.equals(computedKeyHex);
                if (matches) {
                    System.out.println("Match found with alternative N=" + N_ALT);
                }
            }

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

    private byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }

    private byte[] deriveKey(String password, byte[] salt, int keyLength) {
        return deriveKey(password, salt, keyLength, N, R, P);
    }

    private byte[] deriveKey(String password, byte[] salt, int keyLength, int n, int r, int p) {
        try {
            byte[] derivedKey = SCrypt.generate(
                password.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                salt,
                n, r, p,
                keyLength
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
}
