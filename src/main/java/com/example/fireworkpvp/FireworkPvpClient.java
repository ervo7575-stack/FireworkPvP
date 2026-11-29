package com.example.fireworkpvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class FireworkPvpClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static boolean enabled = false;
    private static int delayMs = 50;
    private static long lastUseTime = 0L;
    private static boolean useWasDown = false;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.fireworkpvp.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                "category.fireworkpvp"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                client.setScreen(new FireworkPvpScreen());
            }

            if (client.player == null || client.world == null || client.interactionManager == null) {
                useWasDown = false;
                return;
            }

            boolean useDown = client.options.useKey.isPressed();
            if (!enabled || !useDown) {
                useWasDown = useDown;
                return;
            }

            // Only trigger when a firework rocket is held in the main hand.
            if (!(client.player.getMainHandStack().getItem() instanceof FireworkRocketItem)) {
                useWasDown = useDown;
                return;
            }

            long now = System.currentTimeMillis();
            long wait = Math.max(0, delayMs);

            // 0 ms means once per client tick (Minecraft's normal tick limit).
            if (now - lastUseTime >= wait && (useDown || useWasDown)) {
                client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                lastUseTime = now;
            }
            useWasDown = useDown;
        });
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static int getDelayMs() {
        return delayMs;
    }

    public static void setDelayMs(int value) {
        delayMs = Math.max(0, Math.min(100, value));
    }
          }
