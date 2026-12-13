package com.ximpo.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class XimpoClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath("ximpo", "main_hud"),
            (graphics, tickCounter) -> {
                Minecraft minecraft = Minecraft.getInstance();
                if (minecraft.player == null || minecraft.options.hideGui) {
                    return;
                }

                graphics.drawString(minecraft.font, "XIMPO CLIENT", 8, 8, 0xFF55FFFF, true);
                graphics.drawString(
                    minecraft.font,
                    "FPS: " + minecraft.getFps(),
                    8,
                    20,
                    0xFFFFFFFF,
                    true
                );
                graphics.drawString(
                    minecraft.font,
                    "XYZ: " + (int) minecraft.player.getX() + " "
                        + (int) minecraft.player.getY() + " "
                        + (int) minecraft.player.getZ(),
                    8,
                    32,
                    0xFFFFFFFF,
                    true
                );
            }
        );
    }
}
