package com.minebosh.moderacion;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class Config {
    private Config() {}

    public enum Nivel { NINGUNO, HELPER, ADMIN }

    // Hash SHA-256 de la clave de admin 
    private static final String HASH_ADMIN  = "0805604cd35290671b6cd956d58f130bb5bb1927825f9b79f7eacb9c734b3dfc";
    // Hash SHA-256 de la clave helper 
    private static final String HASH_HELPER = "0805604cd35290671b6cd956d58f130bb5bb1927825f9b79f7eacb9c734b3dfc";

    public static Nivel nivelPara(String clave) {
        String h = sha256(clave == null ? "" : clave.trim());
        if (h.equals(HASH_ADMIN)) return Nivel.ADMIN;
        if (h.equals(HASH_HELPER)) return Nivel.HELPER;
        return Nivel.NINGUNO;
    }

    private static String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest(s.getBytes(StandardCharsets.UTF_8))) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
