package com.ximpo.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class XimpoClient implements ClientModInitializer {
    private static final Properties CONFIG = new Properties();
    private static Path configPath;
    private static boolean showFps = true;
    private static boolean showCoords = true;
    private static boolean showDirection = true;
    private static boolean showBranding = true;
    private static int accent = 0xFFB36BFF;
    private static KeyMapping openGui;

    @Override
    public void onInitializeClient() {
        loadConfig();

        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("ximpo", "main")
        );
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.ximpo.open_gui",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new XimpoScreen());
                }
            }
        });

        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("ximpo", "main_hud"),
            (graphics, tickCounter) -> renderHud(graphics)
        );
    }

    private static void renderHud(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        int y = 8;
        if (showBranding) {
            graphics.drawString(mc.font, "XIMPO", 8, y, accent, true);
            y += 13;
        }
        if (showFps) {
            graphics.drawString(mc.font, "FPS  " + mc.getFps(), 8, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (showCoords) {
            graphics.drawString(mc.font,
                "XYZ  " + (int) mc.player.getX() + "  " + (int) mc.player.getY() + "  " + (int) mc.player.getZ(),
                8, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (showDirection) {
            String[] directions = {"South", "West", "North", "East"};
            int index = Math.floorMod((int) Math.floor(mc.player.getYRot() / 90.0F + 0.5F), 4);
            graphics.drawString(mc.font, "FACING  " + directions[index], 8, y, 0xFFFFFFFF, true);
        }
    }

    private static void loadConfig() {
        configPath = Minecraft.getInstance().gameDirectory.toPath().resolve("config/ximpo.properties");
        try {
            Files.createDirectories(configPath.getParent());
            if (Files.exists(configPath)) {
                try (InputStream in = Files.newInputStream(configPath)) {
                    CONFIG.load(in);
                }
            }
            showFps = Boolean.parseBoolean(CONFIG.getProperty("hud.fps", "true"));
            showCoords = Boolean.parseBoolean(CONFIG.getProperty("hud.coords", "true"));
            showDirection = Boolean.parseBoolean(CONFIG.getProperty("hud.direction", "true"));
            showBranding = Boolean.parseBoolean(CONFIG.getProperty("hud.branding", "true"));
            accent = Integer.parseUnsignedInt(CONFIG.getProperty("theme.accent", "FFB36BFF"), 16);
        } catch (IOException | NumberFormatException ignored) {
            // Defaults are used if the config is missing or invalid.
        }
    }

    private static void saveConfig() {
        CONFIG.setProperty("hud.fps", Boolean.toString(showFps));
        CONFIG.setProperty("hud.coords", Boolean.toString(showCoords));
        CONFIG.setProperty("hud.direction", Boolean.toString(showDirection));
        CONFIG.setProperty("hud.branding", Boolean.toString(showBranding));
        CONFIG.setProperty("theme.accent", String.format("%08X", accent));
        try {
            Files.createDirectories(configPath.getParent());
            try (OutputStream out = Files.newOutputStream(configPath)) {
                CONFIG.store(out, "XIMPO CLIENT settings");
            }
        } catch (IOException ignored) {
            // The client remains usable even if settings cannot be saved.
        }
    }

    private static final class XimpoScreen extends Screen {
        private XimpoScreen() {
            super(Component.literal("XIMPO CLIENT"));
        }

        @Override
        protected void init() {
            clearWidgets();
            int panelWidth = 430;
            int left = (width - panelWidth) / 2;
            int top = Math.max(24, (height - 280) / 2);

            addRenderableWidget(Button.builder(label("Branding", showBranding), b -> {
                showBranding = !showBranding; saveConfig(); rebuild();
            }).bounds(left + 150, top + 74, 245, 22).build());

            addRenderableWidget(Button.builder(label("FPS Counter", showFps), b -> {
                showFps = !showFps; saveConfig(); rebuild();
            }).bounds(left + 150, top + 102, 245, 22).build());

            addRenderableWidget(Button.builder(label("Coordinates", showCoords), b -> {
                showCoords = !showCoords; saveConfig(); rebuild();
            }).bounds(left + 150, top + 130, 245, 22).build());

            addRenderableWidget(Button.builder(label("Direction", showDirection), b -> {
                showDirection = !showDirection; saveConfig(); rebuild();
            }).bounds(left + 150, top + 158, 245, 22).build());

            addRenderableWidget(Button.builder(Component.literal("Change accent colour"), b -> {
                accent = accent == 0xFFB36BFF ? 0xFF55D6BE :
                    accent == 0xFF55D6BE ? 0xFFFFC857 : 0xFFB36BFF;
                saveConfig();
            }).bounds(left + 150, top + 190, 245, 22).build());

            addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 150, top + 230, 245, 22).build());
        }

        private static Component label(String name, boolean enabled) {
            return Component.literal(name + "  [" + (enabled ? "ON" : "OFF") + "]");
        }

        private void rebuild() {
            clearWidgets();
            init();
        }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            renderBackground(graphics, mouseX, mouseY, delta);
            int panelWidth = 430;
            int panelHeight = 280;
            int left = (width - panelWidth) / 2;
            int top = (height - panelHeight) / 2;

            graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF014151D);
            graphics.fill(left, top, left + panelWidth, top + 3, accent);
            graphics.fill(left + 16, top + 48, left + 132, top + 258, 0xFF1D1F2A);
            graphics.drawString(font, "XIMPO CLIENT", left + 18, top + 16, accent, true);
            graphics.drawString(font, "VISUALS", left + 26, top + 66, 0xFFFFFFFF, true);
            graphics.drawString(font, "HUD MODULES", left + 150, top + 54, 0xFFFFFFFF, true);
            graphics.drawString(font, "Right Shift  •  Toggle menu", left + 18, top + 260, 0xFF9A9BA8, false);
            super.render(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
