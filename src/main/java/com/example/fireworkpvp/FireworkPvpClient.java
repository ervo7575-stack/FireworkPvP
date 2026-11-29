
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
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player != player
                    || client.world != world
                    || client.interactionManager == null) {
                return ActionResult.PASS;
            }

            if (!enabled || hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }

            if (!player.isFallFlying()) {
                return ActionResult.PASS;
            }

            if (!player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
                return ActionResult.PASS;
            }

            if (!(player.getStackInHand(hand).getItem() instanceof FireworkRocketItem)) {
                return ActionResult.PASS;
            }

            long now = System.currentTimeMillis();

            if (now - lastUseTime < delayMs) {
                return ActionResult.PASS;
            }

            lastUseTime = now;

            client.interactionManager.interactItem(player, world, hand);

            return ActionResult.SUCCESS;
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
