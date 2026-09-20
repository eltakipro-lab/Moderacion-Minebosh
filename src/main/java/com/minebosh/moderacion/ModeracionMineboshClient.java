package com.minebosh.moderacion;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ModeracionMineboshClient implements ClientModInitializer {
    public static final String MOD_ID = "moderacionminebosh";

    private static KeyBinding abrirPanel;

    @Override
    public void onInitializeClient() {
        abrirPanel = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.moderacionminebosh.abrir",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.moderacionminebosh"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (abrirPanel.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new ModeracionScreen());
                }
            }
        });
    }
}
