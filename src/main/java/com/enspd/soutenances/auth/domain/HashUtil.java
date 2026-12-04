package com.enspd.soutenances.auth.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class HashUtil {
    private HashUtil() {}

    public static String sha256(String valeur) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(valeur.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte octet : bytes) {
                hex.append(String.format("%02x", octet));
            }
            return hex.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("Impossible de calculer le hachage SHA-256", exception);
        }
    }
}
