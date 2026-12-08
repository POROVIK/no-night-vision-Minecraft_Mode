package ru.example.nonightvision;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NoNightVisionClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("no_night_vision");
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("no-night-vision.txt");
    // Preserve the original mod's behavior on first launch.
    private static boolean suppressed = true;

    public static boolean isSuppressed() {
        return suppressed;
    }

    @Override
    public void onInitializeClient() {
        loadConfig();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("no_night_vision", "controls"));
        KeyBinding toggle = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.no_night_vision.toggle", GLFW.GLFW_KEY_N, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.wasPressed()) {
                if (client.player == null || client.currentScreen != null) continue;
                suppressed = !suppressed;
                saveConfig();
                client.player.sendMessage(Text.translatable(suppressed
                        ? "message.no_night_vision.hidden"
                        : "message.no_night_vision.visible"), true);
            }
        });
    }

    private static void loadConfig() {
        if (!Files.exists(CONFIG)) return;
        try {
            String value = Files.readString(CONFIG, StandardCharsets.UTF_8).trim();
            if (value.equals("true") || value.equals("false")) {
                suppressed = Boolean.parseBoolean(value);
            } else {
                LOGGER.warn("Invalid value in {}; using default", CONFIG);
            }
        } catch (IOException e) {
            LOGGER.warn("Could not read {}", CONFIG, e);
        }
    }

    private static void saveConfig() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Files.writeString(CONFIG, Boolean.toString(suppressed), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not save {}", CONFIG, e);
        }
    }
}
