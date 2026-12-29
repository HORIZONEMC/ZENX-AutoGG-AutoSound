package dev.zenx.autogg;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class ZenxSettingsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget messageField;

    public ZenxSettingsScreen(Screen parent) {
        super(Text.literal("ZENX AutoGG + AutoSound"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = this.height / 4;
        addDrawableChild(ButtonWidget.builder(toggleText("AutoGG", ZenxAutoClient.CONFIG.autoGg), button -> {
            ZenxAutoClient.CONFIG.autoGg = !ZenxAutoClient.CONFIG.autoGg;
            button.setMessage(toggleText("AutoGG", ZenxAutoClient.CONFIG.autoGg));
            ZenxAutoClient.saveConfig();
        }).dimensions(center - 100, y, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(toggleText("AutoSound", ZenxAutoClient.CONFIG.autoSound), button -> {
            ZenxAutoClient.CONFIG.autoSound = !ZenxAutoClient.CONFIG.autoSound;
            button.setMessage(toggleText("AutoSound", ZenxAutoClient.CONFIG.autoSound));
            ZenxAutoClient.saveConfig();
        }).dimensions(center - 100, y + 26, 200, 20).build());
        messageField = new TextFieldWidget(textRenderer, center - 100, y + 58, 200, 20, Text.literal("GG message"));
        messageField.setMaxLength(80);
        messageField.setText(ZenxAutoClient.CONFIG.ggMessage);
        addDrawableChild(messageField);
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), button -> {
            ZenxAutoClient.CONFIG.ggMessage = messageField.getText().trim();
            ZenxAutoClient.saveConfig();
            close();
        }).dimensions(center - 100, y + 86, 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(center - 100, y + 112, 200, 20).build());
    }

    private static Text toggleText(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    @Override
    public void close() { MinecraftClient.getInstance().setScreen(parent); }

    @Override
    public boolean shouldPause() { return false; }
}
