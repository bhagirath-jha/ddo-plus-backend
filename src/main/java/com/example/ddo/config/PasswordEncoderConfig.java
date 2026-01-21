package com.example.ddo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

    /**
     * Use custom ScryptPasswordEncoder that matches the Node.js implementation
     * This encoder uses the same format as the previous system:
     * - Salt: 8 bytes (16 hex chars)
     * - Hash: 24 bytes (48 hex chars)
     * - Total: 64 hex chars (salt + hash, no separator)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new ScryptPasswordEncoder();
    }
}
