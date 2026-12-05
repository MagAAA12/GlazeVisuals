package com.example.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("Visual"));
    }

    @Override
    protected void init() {
        Config c = Config.get();
        toggle(0, "Инфо (FPS, XYZ)", () -> c.info, () -> c.info = !c.info);
        toggle(1, "Броня", () -> c.armor, () -> c.armor = !c.armor);
        toggle(2, "Эффекты зелий", () -> c.potions, () -> c.potions = !c.potions);
        toggle(3, "Клавиши", () -> c.keys, () -> c.keys = !c.keys);
        toggle(4, "Кольцо прыжка", () -> c.jumpCircle, () -> c.jumpCircle = !c.jumpCircle);
        toggle(5, "След", () -> c.trail, () -> c.trail = !c.trail);
        toggle(6, "Частицы удара", () -> c.hitParticles, () -> c.hitParticles = !c.hitParticles);
        toggle(7, "Шляпа (F5)", () -> c.chinaHat, () -> c.chinaHat = !c.chinaHat);
        toggle(8, "Свой прицел", () -> c.crosshair, () -> c.crosshair = !c.crosshair);

        addDrawableChild(ButtonWidget.builder(colorLabel(), button -> {
            c.color = (c.color + 1) % Config.COLORS.length;
            button.setMessage(colorLabel());
        }).dimensions(column(9), row(9), 150, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> close())
                .dimensions(width / 2 - 75, row(10) + 6, 150, 20).build());
    }

    private int column(int index) {
        return width / 2 + (index % 2 == 0 ? -154 : 4);
    }

    private int row(int index) {
        return 40 + (index / 2) * 24;
    }

    private void toggle(int index, String name, BooleanSupplier value, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, value.getAsBoolean()), button -> {
            flip.run();
            button.setMessage(label(name, value.getAsBoolean()));
        }).dimensions(column(index), row(index), 150, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aВКЛ" : "§cВЫКЛ"));
    }

    private static Text colorLabel() {
        Config c = Config.get();
        return Text.literal("Цвет: " + Config.COLOR_NAMES[Math.floorMod(c.color, Config.COLORS.length)])
                .withColor(c.rgb());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, Config.get().argb());
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
