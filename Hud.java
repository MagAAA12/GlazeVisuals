package com.example.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class Hud {
    private static final int BG = 0x90101018;

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        Config cfg = Config.get();
        TextRenderer font = mc.textRenderer;
        int y = 4;

        if (cfg.info) {
            y = line(ctx, font, "Visual | FPS: " + mc.getCurrentFps(), 4, y);
            y = line(ctx, font, String.format("XYZ: %.1f / %.1f / %.1f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ()), 4, y);
        }

        if (cfg.potions) {
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                String time = "∞";
                if (!effect.isInfinite()) {
                    int seconds = effect.getDuration() / 20;
                    time = String.format("%d:%02d", seconds / 60, seconds % 60);
                }
                String name = effect.getEffectType().value().getName().getString();
                y = line(ctx, font, name + " " + (effect.getAmplifier() + 1) + "  " + time, 4, y);
            }
        }

        if (cfg.armor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
                    EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
            int x = ctx.getScaledWindowWidth() - 24;
            int itemY = ctx.getScaledWindowHeight() / 2 - 50;
            for (EquipmentSlot slot : slots) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    ctx.fill(x - 2, itemY - 2, x + 18, itemY + 18, BG);
                    ctx.drawItem(stack, x, itemY);
                    ctx.drawStackOverlay(font, stack, x, itemY);
                }
                itemY += 21;
            }
        }

        if (cfg.keys) {
            int x = 4;
            int base = ctx.getScaledWindowHeight() - 90;
            key(ctx, font, mc.options.forwardKey, "W", x + 22, base, 20);
            key(ctx, font, mc.options.leftKey, "A", x, base + 22, 20);
            key(ctx, font, mc.options.backKey, "S", x + 22, base + 22, 20);
            key(ctx, font, mc.options.rightKey, "D", x + 44, base + 22, 20);
            key(ctx, font, mc.options.jumpKey, "―", x, base + 44, 64);
        }
    }

    private static int line(DrawContext ctx, TextRenderer font, String text, int x, int y) {
        int width = font.getWidth(text);
        ctx.fill(x, y, x + width + 10, y + 13, BG);
        ctx.fill(x, y, x + 2, y + 13, Config.get().argb());
        ctx.drawTextWithShadow(font, Text.literal(text), x + 6, y + 3, 0xFFFFFFFF);
        return y + 15;
    }

    private static void key(DrawContext ctx, TextRenderer font, KeyBinding binding, String label,
                            int x, int y, int width) {
        boolean down = binding.isPressed();
        ctx.fill(x, y, x + width, y + 20, down ? Config.get().argb() : BG);
        ctx.drawTextWithShadow(font, Text.literal(label),
                x + (width - font.getWidth(label)) / 2, y + 6, 0xFFFFFFFF);
    }

    public static void crosshair(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        int color = Config.get().argb();
        ctx.fill(cx - 6, cy, cx - 2, cy + 1, color);
        ctx.fill(cx + 3, cy, cx + 7, cy + 1, color);
        ctx.fill(cx, cy - 6, cx + 1, cy - 2, color);
        ctx.fill(cx, cy + 3, cx + 1, cy + 7, color);
        ctx.fill(cx, cy, cx + 1, cy + 1, color);
    }
}
