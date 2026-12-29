package dev.zenx.autogg;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import com.mojang.brigadier.arguments.StringArgumentType;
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
    private static LivingEntity pendingHitTarget;
    private static int pendingHitTicks;
    private static int initialHurtTime;
    private static float initialHealth;

    @Override
    public void onInitializeClient() {
        configPath = MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("config/zenx-autogg-autosound.properties");
        CONFIG.load(configPath);

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zenx_autogg_autosound.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V,
                KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))));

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
                        .then(ClientCommandManager.argument("text", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                CONFIG.ggMessage = StringArgumentType.getString(ctx, "text").trim();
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
            String line = message.getString().toLowerCase();
            if (CONFIG.startKeywords().stream().anyMatch(line::contains)) {
                GG_SENT.set(false);
                return;
            }
            if (!CONFIG.autoGg || GG_SENT.get()) return;
            if (CONFIG.keywords().stream().anyMatch(line::contains)) {
                MinecraftClient client = MinecraftClient.getInstance();
                if (client.player != null && client.getNetworkHandler() != null && !CONFIG.ggMessage.isBlank()) {
                    client.getNetworkHandler().sendChatMessage(CONFIG.ggMessage);
                    GG_SENT.set(true);
                }
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            GG_SENT.set(false);
            pendingHitTarget = null;
            pendingHitTicks = 0;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (world.isClient() && CONFIG.autoSound && player == client.player
                    && !player.isSpectator() && entity instanceof LivingEntity livingTarget) {
                pendingHitTarget = livingTarget;
                initialHurtTime = livingTarget.hurtTime;
                initialHealth = livingTarget.getHealth();
                pendingHitTicks = 20;
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ZenxSettingsScreen());
            }

            if (pendingHitTarget != null) {
                boolean confirmedDamage = pendingHitTarget.isRemoved()
                        || pendingHitTarget.getHealth() < initialHealth
                        || pendingHitTarget.hurtTime > initialHurtTime;
                if (CONFIG.autoSound && confirmedDamage && client.player != null && client.world != null) {
                    client.world.playSound(client.player, client.player.getX(), client.player.getY(), client.player.getZ(),
                            SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.75f, CONFIG.soundPitch);
                    pendingHitTarget = null;
                    pendingHitTicks = 0;
                } else if (--pendingHitTicks <= 0) {
                    pendingHitTarget = null;
                }
            }
        });
        LOGGER.info("ZENX AutoGG + AutoSound initialized. Press V to open settings.");
    }

    public static void saveConfig() { CONFIG.save(configPath); }
}
