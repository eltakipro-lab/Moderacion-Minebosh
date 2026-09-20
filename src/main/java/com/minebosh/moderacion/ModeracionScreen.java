package com.minebosh.moderacion;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ModeracionScreen extends Screen {
    private static final int ANCHO_ETIQUETA = 140;
    private static final int ANCHO_BOTON = 60;
    private static final int SEP = 4;
    private static final int ALTO = 20;
    private static final int FILA = 22;

    // Se recuerda entre aperturas del panel
    private static String ultimoUsuario = "";

    // Último mute enviado, para el botón de copiar
    private static String muteNick;
    private static Config.Motivo muteMotivo;
    private static int muteNivel;

    private TextFieldWidget campoUsuario;
    private int izq;
    private int tituloY;
    private int filasY0;

    public ModeracionScreen() {
        super(Text.literal("Moderacion Minebosh"));
    }

    @Override
    protected void init() {
        int anchoFila = ANCHO_ETIQUETA + SEP + 3 * ANCHO_BOTON + 2 * SEP;
        izq = (this.width - anchoFila) / 2;

        int alturaTotal = 16 + ALTO + 10 + Config.MOTIVOS.length * FILA + 6 + ALTO;
        tituloY = Math.max(4, (this.height - alturaTotal) / 2);
        int y = tituloY + 16;

        // Usuario + botón Historial (misma fila)
        int anchoUsuario = 200;
        campoUsuario = new TextFieldWidget(this.textRenderer, izq, y, anchoUsuario, ALTO, Text.literal("Usuario"));
        campoUsuario.setMaxLength(32);
        campoUsuario.setSuggestion("Nombre del usuario");
        campoUsuario.setText(ultimoUsuario);
        addDrawableChild(campoUsuario);

        addDrawableChild(ButtonWidget.builder(Text.literal("Historial"), b -> ejecutarHistorial())
                .dimensions(izq + anchoUsuario + SEP, y, anchoFila - anchoUsuario - SEP, ALTO)
                .build());

        // Una fila por motivo, con tres botones (#1, #2, #3) que muestran su tiempo
        filasY0 = y + ALTO + 10;
        for (int i = 0; i < Config.MOTIVOS.length; i++) {
            final Config.Motivo motivo = Config.MOTIVOS[i];
            int yy = filasY0 + i * FILA;
            for (int n = 0; n < 3; n++) {
                final int nivel = n;
                Text etiqueta = Text.literal("#" + (n + 1) + " - " + motivo.tiempo(n));
                addDrawableChild(ButtonWidget.builder(etiqueta, b -> ejecutarMute(motivo, nivel))
                        .dimensions(izq + ANCHO_ETIQUETA + SEP + n * (ANCHO_BOTON + SEP), yy, ANCHO_BOTON, ALTO)
                        .build());
            }
        }

        int yBase = filasY0 + Config.MOTIVOS.length * FILA + 6;
        int mitad = (anchoFila - SEP) / 2;

        ButtonWidget copiar = ButtonWidget.builder(Text.literal("Copiar último mute"), b -> copiarUltimoMute())
                .dimensions(izq, yBase, mitad, ALTO)
                .build();
        copiar.active = muteMotivo != null; // se activa tras enviar un mute
        addDrawableChild(copiar);

        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> close())
                .dimensions(izq + mitad + SEP, yBase, anchoFila - mitad - SEP, ALTO)
                .build());

        setInitialFocus(campoUsuario);
    }

    private void ejecutarHistorial() {
        String usuario = campoUsuario.getText().trim();
        if (usuario.isEmpty()) {
            avisar("Escribe primero el usuario.");
            return;
        }
        enviar("hist " + usuario, usuario);
    }

    private void ejecutarMute(Config.Motivo motivo, int nivel) {
        String usuario = campoUsuario.getText().trim();
        if (usuario.isEmpty()) {
            avisar("Escribe primero el usuario.");
            return;
        }
        muteNick = usuario;
        muteMotivo = motivo;
        muteNivel = nivel;
        enviar(Config.comandoMute(usuario, motivo, nivel), usuario);
    }

    /** @param comando comando SIN la barra inicial */
    private void enviar(String comando, String usuario) {
        ultimoUsuario = usuario;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.ENVIAR_DIRECTO) {
            if (mc.player != null) {
                mc.player.networkHandler.sendChatCommand(comando);
            }
            close();
        } else {
            mc.setScreen(new ChatScreen("/" + comando));
        }
    }

    private void copiarUltimoMute() {
        if (muteMotivo == null) {
            return;
        }
        MinecraftClient.getInstance().keyboard.setClipboard(
                Config.textoCopiable(muteNick, muteMotivo, muteNivel));
        avisar("Copiado al portapapeles.");
    }

    private void avisar(String mensaje) {
        if (this.client != null && this.client.player != null) {
            this.client.player.sendMessage(Text.literal(mensaje), true);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, tituloY, 0xFFFFFF);
        for (int i = 0; i < Config.MOTIVOS.length; i++) {
            context.drawTextWithShadow(this.textRenderer, Config.MOTIVOS[i].nombre(),
                    izq, filasY0 + i * FILA + 6, 0xFFFFFF);
        }
    }
}
