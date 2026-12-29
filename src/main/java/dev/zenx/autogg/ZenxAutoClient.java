package dev.zenx.autogg;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public class ZenxAutoClient implements ClientModInitializer {
    public static final String MOD_ID = "zenx_autogg_autosound";
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(MOD_ID);
    public static final ZenxConfig CONFIG = new ZenxConfig();
    private static final AtomicBoolean GG_SENT = new AtomicBoolean(false);
    private static Path configPath;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        configPath = MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config/zenx-autogg-autosound.properties");
        CONFIG.load(configPath);

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zenx_autogg_autosound.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V,
                "category.zenx_autogg_autosound"));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("zenx")
                .then(ClientCommandManager.literal("autogg")
                    .then(ClientCommandManager.literal("on").executes(ctx -> {
                        CONFIG.autoGg = true; saveConfig();
                        ctx.getSource().sendFeedback(Text.literal("§aZENX AutoGG: ON")); return 1;
                    }))
                    .then(ClientCommandManager.literal("off").executes(ctx -> {
                        CONFIG.autoGg = false; saveConfig();
                        ctx.getSource().sendFeedback(Text.literal("§cZENX AutoGG: OFF")); return 1;
                    }))
                    .then(ClientCommandManager.literal("message")
                        .then(ClientCommandManager.argument("text", net.minecraft.command.argument.StringArgumentType.greedyString())
                            .executes(ctx -> {
                                CONFIG.ggMessage = net.minecraft.command.argument.StringArgumentType.getString(ctx, "text").trim();
                                saveConfig();
                                ctx.getSource().sendFeedback(Text.literal("§dZENX GG message set: §f" + CONFIG.ggMessage)); return 1;
                            }))))
                .then(ClientCommandManager.literal("autosound")
                    .then(ClientCommandManager.literal("on").executes(ctx -> {
                        CONFIG.autoSound = true; saveConfig();
                        ctx.getSource().sendFeedback(Text.literal("§aZENX AutoSound: ON")); return 1;
                    }))
                    .then(ClientCommandManager.literal("off").executes(ctx -> {
                        CONFIG.autoSound = false; saveConfig();
                        ctx.getSource().sendFeedback(Text.literal("§cZENX AutoSound: OFF")); return 1;
                    })))
                .then(ClientCommandManager.literal("status").executes(ctx -> {
                    ctx.getSource().sendFeedback(Text.literal("§dZENX §7AutoGG: " +
                            (CONFIG.autoGg ? "§aON" : "§cOFF") + " §7| AutoSound: " +
                            (CONFIG.autoSound ? "§aON" : "§cOFF") + " §7| GG: §f" + CONFIG.ggMessage));
                    return 1;
                }))
            )
        );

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
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ZenxSettingsScreen());
            }
            if (CONFIG.autoSound && client.player != null && client.world != null
                    && client.options.attackKey.wasPressed() && client.crosshairTarget instanceof EntityHitResult) {
                client.world.playSound(client.player, client.player.getX(), client.player.getY(), client.player.getZ(),
                        SoundEvents.UI_BUTTON_CLICK, SoundCategory.PLAYERS, 0.65f, CONFIG.soundPitch);
            }
        });
        LOGGER.info("ZENX AutoGG + AutoSound initialized. Press V to open settings.");
    }

    public static void saveConfig() { CONFIG.save(configPath); }
}
