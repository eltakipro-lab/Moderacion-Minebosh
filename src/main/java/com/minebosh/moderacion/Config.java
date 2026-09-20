package com.minebosh.moderacion;

/** Ajustes del mod. Edita aquí y recompila. */
public final class Config {
    private Config() {}

    /** Un motivo de mute con el tiempo de cada nivel (#1, #2, #3). */
    public record Motivo(String nombre, String t1, String t2, String t3) {
        public String tiempo(int nivel) {
            return switch (nivel) {
                case 0 -> t1;
                case 1 -> t2;
                default -> t3;
            };
        }
    }

    /** Motivos y tiempos. Cambia nombres o tiempos aquí. */
    public static final Motivo[] MOTIVOS = {
            new Motivo("Lenguaje Ofensivo",        "2h",  "6h",  "1d"),
            new Motivo("Flood",                    "30m", "1h",  "2h"),
            new Motivo("Insultos Al Servidor",     "8h",  "16h", "1d"),
            new Motivo("Falta de Respeto al Staff", "4h",  "12h", "1d"),
            new Motivo("Nombrar servidores Externos", "30m", "1h", "2h"),
            new Motivo("Tradeos Externos",         "2h",  "6h",  "15h"),
    };

    /** true = el motivo lleva el nivel al final, p. ej. "Flood #2". */
    public static final boolean INCLUIR_NIVEL_EN_MOTIVO = true;

    /**
     * true = los espacios del motivo se cambian por "_" (Falta_de_Respeto_al_Staff_#1)
     * para que el plugin no confunda el motivo con el tiempo.
     * Ponlo en false si tu plugin acepta motivos con espacios.
     */
    public static final boolean ESPACIOS_A_GUION_BAJO = true;

    /**
     * true  = el comando se envía directamente al servidor al hacer clic.
     * false = se abre el chat con el comando ya escrito para que pulses Enter.
     */
    public static final boolean ENVIAR_DIRECTO = true;

    /** Construye: mute usuario Motivo Tiempo (sin la barra inicial). */
    public static String comandoMute(String usuario, Motivo motivo, int nivel) {
        String texto = motivo.nombre();
        if (INCLUIR_NIVEL_EN_MOTIVO) {
            texto += " #" + (nivel + 1);
        }
        if (ESPACIOS_A_GUION_BAJO) {
            texto = texto.replace(' ', '_');
        }
        return "mute " + usuario + " " + texto + " " + motivo.tiempo(nivel);
    }

    /** Texto para copiar y pegar (espacios normales y siempre con el nivel #N). */
    public static String textoCopiable(String usuario, Motivo motivo, int nivel) {
        return "Nick: " + usuario + "\n"
                + "Razón: " + motivo.nombre() + " #" + (nivel + 1) + "\n"
                + "Tiempo: " + motivo.tiempo(nivel);
    }
}
