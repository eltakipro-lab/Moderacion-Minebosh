package com.minebosh.moderacion;

public final class Config {
    private Config() {}

    // ── Autenticación ──────────────────────────────────────────────────────────
    public enum Nivel { NINGUNO, HELPER, ADMIN }

    private static final String CLAVE = "67staffs";

    public static Nivel nivelPara(String clave) {
        if (CLAVE.equals(clave == null ? "" : clave.trim())) return Nivel.ADMIN;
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
    public static final boolean ENVIAR_DIRECTO = true;

    // ── Comandos ───────────────────────────────────────────────────────────────
    public static String comandoMute(String usuario, Motivo motivo, int nivel) {
        return "tempmute " + usuario + " " + motivo.tiempo(nivel) + " " + motivo.nombre();
    }

    public static String textoCopiable(String nick, Motivo motivo, int nivel) {
        return "Mute a " + nick + " | Motivo: " + motivo.nombre() + " | Tiempo: " + motivo.tiempo(nivel);
    }
}
