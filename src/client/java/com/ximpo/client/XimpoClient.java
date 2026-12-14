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

    private static final String[] CATEGORIES = {
        "Combat", "Crystal PvP", "Mace PvP", "Player",
        "Render", "Misc", "Crystal", "Sword", "Mace",
        "Cart", "Spear", "UHC", "Nethpot", "Visual"
    };
    private static String selectedCategory = "Render";

    @Override
    public void onInitializeClient() {
        loadConfig();
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("ximpo", "main")
        );
        openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.ximpo.open_gui", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT, category
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.consumeClick()) {
                if (client.screen == null) client.setScreen(new XimpoScreen());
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
            graphics.drawString(mc.font, "XIMPO CLIENT", 8, y, accent, true);
            y += 13;
        }
        if (showFps) {
            graphics.drawString(mc.font, "FPS  " + mc.getFps(), 8, y, 0xFFFFFFFF, true);
            y += 12;
        }
        if (showCoords) {
            graphics.drawString(mc.font, "XYZ  " + (int) mc.player.getX() + "  "
                + (int) mc.player.getY() + "  " + (int) mc.player.getZ(),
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
                try (InputStream in = Files.newInputStream(configPath)) { CONFIG.load(in); }
            }
            showFps = Boolean.parseBoolean(CONFIG.getProperty("hud.fps", "true"));
            showCoords = Boolean.parseBoolean(CONFIG.getProperty("hud.coords", "true"));
            showDirection = Boolean.parseBoolean(CONFIG.getProperty("hud.direction", "true"));
            showBranding = Boolean.parseBoolean(CONFIG.getProperty("hud.branding", "true"));
            accent = (int) Long.parseLong(CONFIG.getProperty("theme.accent", "FFB36BFF"), 16);
        } catch (IOException | NumberFormatException ignored) { }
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
        } catch (IOException ignored) { }
    }

    private static Component stateLabel(String name, boolean enabled) {
        return Component.literal(name + "  [" + (enabled ? "ON" : "OFF") + "]");
    }

    private static final class XimpoScreen extends Screen {
        private XimpoScreen() { super(Component.literal("XIMPO CLIENT")); }

        @Override
        protected void init() {
            clearWidgets();
            int left = Math.max(12, (width - 620) / 2);
            int top = Math.max(12, (height - 350) / 2);

            int columns = 4;
            for (int i = 0; i < CATEGORIES.length; i++) {
                final String name = CATEGORIES[i];
                int col = i % columns;
                int row = i / columns;
                addRenderableWidget(Button.builder(Component.literal(
                    (selectedCategory.equals(name) ? "> " : "") + name),
                    b -> { selectedCategory = name; rebuild(); })
                    .bounds(left + col * 154, top + row * 25, 148, 21).build());
            }

            int panelTop = top + 100;
            if (selectedCategory.equals("Render") || selectedCategory.equals("Visual")) {
                addToggle(left + 190, panelTop, "Branding HUD", 0);
                addToggle(left + 190, panelTop + 28, "FPS Counter", 1);
                addToggle(left + 190, panelTop + 56, "Coordinates", 2);
                addToggle(left + 190, panelTop + 84, "Direction", 3);
                addRenderableWidget(Button.builder(Component.literal("Change theme colour"), b -> {
                    accent = accent == 0xFFB36BFF ? 0xFF55D6BE :
                        accent == 0xFF55D6BE ? 0xFFFFC857 : 0xFFB36BFF;
                    saveConfig();
                }).bounds(left + 190, panelTop + 120, 250, 22).build());
            } else if (selectedCategory.equals("Misc")) {
                addRenderableWidget(Button.builder(Component.literal("Save current config"), b -> saveConfig())
                    .bounds(left + 190, panelTop, 250, 22).build());
                addRenderableWidget(Button.builder(Component.literal("Reload config"), b -> {
                    loadConfig(); rebuild();
                }).bounds(left + 190, panelTop + 30, 250, 22).build());
            }

            addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 470, top + 310, 120, 24).build());
        }

        private void addToggle(int x, int y, String name, int type) {
            boolean enabled = switch (type) {
                case 0 -> showBranding;
                case 1 -> showFps;
                case 2 -> showCoords;
                default -> showDirection;
            };
            addRenderableWidget(Button.builder(stateLabel(name, enabled), b -> {
                switch (type) {
                    case 0 -> showBranding = !showBranding;
                    case 1 -> showFps = !showFps;
                    case 2 -> showCoords = !showCoords;
                    default -> showDirection = !showDirection;
                }
                saveConfig();
                rebuild();
            }).bounds(x, y, 250, 22).build());
        }

        private void rebuild() { clearWidgets(); init(); }

        @Override
        public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            renderBackground(graphics, mouseX, mouseY, delta);
            int left = Math.max(12, (width - 620) / 2);
            int top = Math.max(12, (height - 350) / 2);
            graphics.fill(left - 8, top - 8, left + 628, top + 350, 0xF014151D);
            graphics.fill(left - 8, top - 8, left + 628, top - 3, accent);
            graphics.drawString(font, "XIMPO CLIENT  /  " + selectedCategory,
                left, top - 1, accent, true);
            graphics.drawString(font, "SAFE CLIENT BUILD  •  Right Shift: open menu",
                left, top + 300, 0xFF9A9BA8, false);

            if (!selectedCategory.equals("Render") && !selectedCategory.equals("Visual")
                && !selectedCategory.equals("Misc")) {
                graphics.drawString(font, "This category is reserved for fair-play utilities.",
                    left + 190, top + 108, 0xFFFFFFFF, false);
                graphics.drawString(font, "Automated aiming, targeting and combat actions are not included.",
                    left + 190, top + 126, 0xFFB9BAC6, false);
            } else if (selectedCategory.equals("Render") || selectedCategory.equals("Visual")) {
                graphics.drawString(font, "WORKING VISUAL MODULES", left + 190, top + 88,
                    0xFFFFFFFF, true);
            } else {
                graphics.drawString(font, "CONFIGURATION", left + 190, top + 88,
                    0xFFFFFFFF, true);
                graphics.drawString(font, "Settings are stored in config/ximpo.properties",
                    left + 190, top + 70, 0xFFB9BAC6, false);
            }
            super.render(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() { return false; }
    }
}
