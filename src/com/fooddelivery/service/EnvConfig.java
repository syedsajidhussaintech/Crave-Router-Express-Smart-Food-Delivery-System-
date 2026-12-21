package com.fooddelivery.service;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Reads configuration from .env file in the project root and provides SHA-256 password hashing.
 */
public final class EnvConfig {
    private static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private EnvConfig() {
    }

    public static String getAdminPassword() {
        File envFile = locateEnvFile();
        if (envFile == null) {
            return DEFAULT_ADMIN_PASSWORD;
        }
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(envFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                int eq = trimmed.indexOf('=');
                if (eq > 0) {
                    String key = trimmed.substring(0, eq).trim();
                    String val = trimmed.substring(eq + 1).trim();
                    // Strip optional surrounding quotes
                    if ((val.startsWith("\"") && val.endsWith("\""))
                            || (val.startsWith("'") && val.endsWith("'"))) {
                        if (val.length() >= 2) {
                            val = val.substring(1, val.length() - 1);
                        }
                    }
                    if ("ADMIN_PASSWORD".equals(key) && !val.isEmpty()) {
                        return val;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return DEFAULT_ADMIN_PASSWORD;
    }

    private static File locateEnvFile() {
        File direct = new File(".env");
        if (direct.isFile()) {
            return direct;
        }
        File parent = new File("../.env");
        if (parent.isFile()) {
            return parent;
        }
        return null;
    }

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            return "";
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            return String.valueOf(rawPassword.hashCode());
        }
    }
}
