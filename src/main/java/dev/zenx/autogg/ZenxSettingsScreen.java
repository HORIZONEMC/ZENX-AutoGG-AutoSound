package dev.zenx.autogg;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ZenxSettingsScreen extends Screen {
    private TextFieldWidget messageField;
    private int leftX;
    private int rightX;
    private int panelWidth;

    public ZenxSettingsScreen() {
        super(Text.literal("ZENX Control Center"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(190, (width - 36) / 2);
        leftX = width / 2 - panelWidth - 6;
        rightX = width / 2 + 6;
        int top = Math.max(48, height / 4);

        addDrawableChild(ButtonWidget.builder(toggle("AutoGG", ZenxAutoClient.CONFIG.autoGg), b -> {
            ZenxAutoClient.CONFIG.autoGg = !ZenxAutoClient.CONFIG.autoGg;
            b.setMessage(toggle("AutoGG", ZenxAutoClient.CONFIG.autoGg));
            ZenxAutoClient.saveConfig();
        }).dimensions(leftX, top, panelWidth, 22).build());

        messageField = new TextFieldWidget(textRenderer, leftX, top + 38, panelWidth, 20, Text.literal("GG message"));
        messageField.setMaxLength(80);
        messageField.setText(ZenxAutoClient.CONFIG.ggMessage);
        addDrawableChild(messageField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Save GG message"), b -> {
            ZenxAutoClient.CONFIG.ggMessage = messageField.getText().trim();
            ZenxAutoClient.saveConfig();
            b.setMessage(Text.literal("Saved!"));
        }).dimensions(leftX, top + 66, panelWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(toggle("AutoSound", ZenxAutoClient.CONFIG.autoSound), b -> {
            ZenxAutoClient.CONFIG.autoSound = !ZenxAutoClient.CONFIG.autoSound;
            b.setMessage(toggle("AutoSound", ZenxAutoClient.CONFIG.autoSound));
            ZenxAutoClient.saveConfig();
        }).dimensions(rightX, top, panelWidth, 22).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Sound pitch -"), b -> {
            ZenxAutoClient.CONFIG.soundPitch = Math.max(0.5f, ZenxAutoClient.CONFIG.soundPitch - 0.1f);
            ZenxAutoClient.saveConfig();
            b.setMessage(Text.literal("Pitch: " + String.format("%.1f", ZenxAutoClient.CONFIG.soundPitch)));
        }).dimensions(rightX, top + 38, panelWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Pitch: " + String.format("%.1f", ZenxAutoClient.CONFIG.soundPitch)), b -> {
            ZenxAutoClient.CONFIG.soundPitch = Math.min(2.0f, ZenxAutoClient.CONFIG.soundPitch + 0.1f);
            ZenxAutoClient.saveConfig();
            b.setMessage(Text.literal("Pitch: " + String.format("%.1f", ZenxAutoClient.CONFIG.soundPitch)));
        }).dimensions(rightX, top + 66, panelWidth, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(width / 2 - 60, top + 112, 120, 20).build());
    }

    private static Text toggle(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Screen.render handles the background once. Calling renderBackground here as well
        // can trigger the 1.21.11 "Can only blur once per frame" crash.
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 18, 0xFFFFFF);
        int currentPanelWidth = Math.min(190, (width - 36) / 2);
        int currentLeftX = width / 2 - currentPanelWidth - 6;
        int currentRightX = width / 2 + 6;
        int top = Math.max(48, height / 4);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("AUTO GG"), currentLeftX + currentPanelWidth / 2, top - 16, 0xC58BFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("AUTO SOUND"), currentRightX + currentPanelWidth / 2, top - 16, 0xC58BFF);
    }

    @Override
    public void close() {
        ZenxAutoClient.CONFIG.ggMessage = messageField == null ? ZenxAutoClient.CONFIG.ggMessage : messageField.getText().trim();
        ZenxAutoClient.saveConfig();
        MinecraftClient.getInstance().setScreen(null);
    }

    @Override
    public boolean shouldPause() { return false; }
}
