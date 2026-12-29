package dev.zenx.autogg;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public class ZenxAutoClient implements ClientModInitializer {
    public static final String MOD_ID = "zenx_autogg_autosound";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ZenxConfig CONFIG = new ZenxConfig();
    private static final AtomicBoolean GG_SENT = new AtomicBoolean(false);
    private static KeyBinding menuKey;
    private static Path configPath;

    @Override
    public void onInitializeClient() {
        configPath = MinecraftClient.getInstance().runDirectory.toPath().resolve("config/zenx-autogg-autosound.properties");
        CONFIG.load(configPath);
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zenx_autogg_autosound.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V,
                "category.zenx_autogg_autosound"));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!CONFIG.autoGg || GG_SENT.get()) return;
            String line = message.getString().toLowerCase();
            if (CONFIG.keywords().stream().anyMatch(line::contains)) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.player != null && client.getNetworkHandler() != null && !CONFIG.ggMessage.isBlank()) {
                    client.getNetworkHandler().sendChatMessage(CONFIG.ggMessage);
                    GG_SENT.set(true);
                }
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> GG_SENT.set(false));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new ZenxSettingsScreen(client.currentScreen));
            if (CONFIG.autoSound && client.player != null && client.world != null
                    && client.options.attackKey.wasPressed() && client.crosshairTarget instanceof EntityHitResult) {
                client.world.playSound(client.player, client.player.getX(), client.player.getY(), client.player.getZ(),
                        SoundEvents.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 0.65f, CONFIG.soundPitch);
            }
        });
        LOGGER.info("ZENX AutoGG + AutoSound initialized");
    }

    public static void saveConfig() { CONFIG.save(configPath); }
}
