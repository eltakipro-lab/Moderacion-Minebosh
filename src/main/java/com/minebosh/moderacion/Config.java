package com.minebosh.moderacion;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class Config {
    private Config() {}

    // ── Autenticación ──────────────────────────────────────────────────────────
    public enum Nivel { NINGUNO, HELPER, ADMIN }

    private static final String HASH_ADMIN  = "0805604cd35290671b6cd956d58f130bb5bb1927825f9b79f7eacb9c734b3dfc";
    private static final String HASH_HELPER = "0805604cd35290671b6cd956d58f130bb5bb1927825f9b79f7eacb9c734b3dfc";

    public static Nivel nivelPara(String clave) {
        String h = sha256(clave == null ? "" : clave.trim());
        if (h.equals(HASH_ADMIN))  return Nivel.ADMIN;
        if (h.equals(HASH_HELPER)) return Nivel.HELPER;
        return Nivel.NINGUNO;
    }

    // ── Motivos ────────────────────────────────────────────────────────────────
    public record Motivo(String nombre, String[] tiempos) {
        public String tiempo(int nivel) {
            return tiempos[Math.min(nivel, tiempos.length - 1)];
        }
    }

    public static final Motivo[] MOTIVOS = {
        new Motivo("Lenguaje Ofensivo",      new String[]{"15m", "30m", "1h"}),
        new Motivo("Flood",                  new String[]{"15m", "30m", "1h"}),
        new Motivo("Spam",                   new String[]{"30m", "1h",  "2h"}),
        new Motivo("Toxicidad",              new String[]{"30m", "1h",  "3h"}),
        new Motivo("Faltas de Respeto",      new String[]{"1h",  "2h",  "6h"}),
        new Motivo("Menciones Innecesarias", new String[]{"15m", "30m", "1h"}),
    };

    // ── Comportamiento ─────────────────────────────────────────────────────────
    /** true = envía el comando directo; false = abre el chat pre-relleno */
    public static final boolean ENVIAR_DIRECTO = true;

    // ── Comandos ───────────────────────────────────────────────────────────────
    public static String comandoMute(String usuario, Motivo motivo, int nivel) {
        return "tempmute " + usuario + " " + motivo.tiempo(nivel) + " " + motivo.nombre();
    }

    public static String textoCopiable(String nick, Motivo motivo, int nivel) {
        return "Mute a " + nick + " | Motivo: " + motivo.nombre() + " | Tiempo: " + motivo.tiempo(nivel);
    }

    // ── Utilidad ───────────────────────────────────────────────────────────────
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
