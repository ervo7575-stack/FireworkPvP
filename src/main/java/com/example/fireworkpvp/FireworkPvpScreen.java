package com.example.fireworkpvp;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public class FireworkPvpScreen extends Screen {
    private DelaySlider delaySlider;

    public FireworkPvpScreen() {
        super(Text.literal("FireworkPvP"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 55;

        this.addDrawableChild(new ButtonWidget(
                center - 100, top, 200, 20,
                enabledText(),
                button -> {
                    FireworkPvpClient.setEnabled(!FireworkPvpClient.isEnabled());
                    button.setMessage(enabledText());
                }
        ));

        delaySlider = new DelaySlider(center - 100, top + 30, 200, 20,
                FireworkPvpClient.getDelayMs());
        this.addDrawableChild(delaySlider);

        this.addDrawableChild(new ButtonWidget(
                center - 100, top + 62, 200, 20,
                Text.literal("Done"),
                button -> this.close()
        ));
    }

    private Text enabledText() {
        return Text.literal("Firework helper: " +
                (FireworkPvpClient.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        drawCenteredText(matrices, this.textRenderer, this.title, this.width / 2,
                this.height / 2 - 85, 0xFFFFFF);
        drawCenteredText(matrices, this.textRenderer,
                Text.literal("Hold right-click with a rocket in your main hand"),
                this.width / 2, this.height / 2 - 25, 0xBBBBBB);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (delaySlider != null) {
            FireworkPvpClient.setDelayMs(delaySlider.getValue());
        }
        this.client.setScreen(null);
    }

    private static class DelaySlider extends SliderWidget {
        private int value;

        DelaySlider(int x, int y, int width, int height, int initialValue) {
            super(x, y, width, height,
                    Text.literal("Delay: " + initialValue + " ms"),
                    initialValue / 100.0);
            this.value = initialValue;
        }

        @Override
        protected void updateMessage() {
            this.setMessage(Text.literal("Delay: " + value + " ms"));
        }

        @Override
        protected void applyValue() {
            value = Math.max(0, Math.min(100, (int) Math.round(this.value * 100)));
            FireworkPvpClient.setDelayMs(value);
            updateMessage();
        }

        int getValue() {
            return value;
        }
    }
      }
