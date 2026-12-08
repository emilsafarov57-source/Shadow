package dev.shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1 hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

public final class ShadowClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyMapping toggleHudKey;

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shadow.toggle_hud",
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.consumeClick()) {
                hudEnabled = !hudEnabled;
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("shadow", "hud"),
                (graphics, deltaTracker) -> {
                    if (!hudEnabled) return;

                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null || client.level == null) return;

                    int x = 8;
                    int y = 8;
                    int width = 116;
                    int height = 42;

                    // Subtle dark panel with a violet accent.
                    graphics.fill(x, y, x + width, y + height, 0xB9101220);
                    graphics.fill(x, y, x + 2, y + height, 0xFF9B7BFF);
                    graphics.fill(x + 8, y + 8, x + 28, y + 10, 0xFF9B7BFF);
                    graphics.fill(x + 32, y + 8, x + 52, y + 10, 0xFF5ED6C5);
                    graphics.fill(x + 56, y + 8, x + 76, y + 10, 0xFFFFC66D);

                    int fps = client.getFps();
                    int px = (int) Math.floor(client.player.getX());
                    int py = (int) Math.floor(client.player.getY());
                    int pz = (int) Math.floor(client.player.getZ());

                    graphics.drawString(client.font, "SHADOW", x + 8, y + 15, 0xFFFFFFFF, true);
                    graphics.drawString(client.font, "FPS " + fps, x + 8, y + 27, 0xFFBFC7D5, true);
                    graphics.drawString(client.font, "XYZ " + px + " " + py + " " + pz,
                            x + 48, y + 27, 0xFFBFC7D5, true);
                }
        );
    }
}
