package dev.shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class ShadowClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("shadow", "hud"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.level == null) {
                        return;
                    }

                    final int x = 8;
                    final int y = 8;
                    final int width = 142;
                    final int height = 48;

                    graphics.fill(x, y, x + width, y + height, 0xB9101220);
                    graphics.fill(x, y, x + 2, y + height, 0xFF9B7BFF);

                    graphics.drawString(client.font, "SHADOW", x + 9, y + 7, 0xFFFFFFFF, true);
                    graphics.drawString(client.font, "FPS  " + client.getFps(),
                            x + 9, y + 20, 0xFFBFC7D5, true);

                    int px = (int) Math.floor(client.player.getX());
                    int py = (int) Math.floor(client.player.getY());
                    int pz = (int) Math.floor(client.player.getZ());
                    graphics.drawString(client.font, "XYZ  " + px + "  " + py + "  " + pz,
                            x + 9, y + 33, 0xFFBFC7D5, true);
                }
        );
    }
}
