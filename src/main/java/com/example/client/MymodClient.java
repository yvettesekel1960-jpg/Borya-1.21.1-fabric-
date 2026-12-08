package com.example.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class MymodClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        PlayerAnimationHelper.register();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mymod.open_animations",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.mymod.general"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new AnimationsScreen());
                }
            }
        });
    }
}
