
package com.example.fireworkpvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.FireworkRocketItem;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.lwjgl.glfw.GLFW;

public class FireworkPvpClient implements ClientModInitializer {

    private static KeyBinding menuKey;
    private static boolean enabled = false;
    private static int delayMs = 50;
    private static long lastUseTime = 0L;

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

            if (client.player == null || client.world == null
                    || client.interactionManager == null) {
                return;
            }

            if (!enabled || !client.options.useKey.isPressed()) {
                return;
            }

            if (!client.player.isFallFlying()) {
                return;
            }

            if (!client.player.getEquippedStack(EquipmentSlot.CHEST)
                    .isOf(Items.ELYTRA)) {
                return;
            }

            if (!(client.player.getMainHandStack().getItem()
                    instanceof FireworkRocketItem)) {
                return;
            }

            long now = System.currentTimeMillis();

            if (now - lastUseTime >= delayMs) {
                client.interactionManager.interactItem(
                        client.player, client.world, Hand.MAIN_HAND
                );
                lastUseTime = now;
            }
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player != player || client.world != world
                    || client.interactionManager == null
                    || !enabled || hand != Hand.MAIN_HAND
                    || !player.isFallFlying()
                    || !player.getEquippedStack(EquipmentSlot.CHEST)
                    .isOf(Items.ELYTRA)
                    || !(player.getStackInHand(hand).getItem()
                    instanceof FireworkRocketItem)) {
                return ActionResult.PASS;
            }

            return ActionResult.PASS;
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
