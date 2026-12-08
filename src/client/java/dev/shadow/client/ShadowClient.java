package dev.shadow.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class ShadowClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static int theme = 0;
    private static KeyMapping toggleHudKey;
    private static KeyMapping nextThemeKey;

    private static final int[] ACCENTS = {
            0xFF9B7BFF, 0xFF55D6BE, 0xFFFFB86B, 0xFF78A9FF
    };

    @Override
    public void onInitializeClient() {
        toggleHudKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shadow.toggle_hud", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC
        ));
        nextThemeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.shadow.next_theme", GLFW.GLFW_KEY_RIGHT_CONTROL, KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleHudKey.consumeClick()) hudEnabled = !hudEnabled;
            while (nextThemeKey.consumeClick()) theme = (theme + 1) % ACCENTS.length;
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("shadow", "hud"),
                (graphics, deltaTracker) -> renderHud(graphics, Minecraft.getInstance())
        );
    }

    private static void renderHud(net.minecraft.client.gui.GuiGraphics graphics, Minecraft client) {
        if (!hudEnabled || client.player == null || client.level == null) return;

        var player = client.player;
        var level = client.level;
        int accent = ACCENTS[theme];
        int x = 8;
        int y = 8;
        int width = 174;
        int line = 12;

        int px = player.getBlockX();
        int py = player.getBlockY();
        int pz = player.getBlockZ();
        int light = level.getBrightness(LightLayer.BLOCK, player.blockPosition());
        int ping = -1;
        if (client.getConnection() != null) {
            var info = client.getConnection().getPlayerInfo(player.getUUID());
            if (info != null) ping = info.getLatency();
        }

        long time = Math.floorMod(level.getDayTime(), 24000L);
        int hour = (int) ((time / 1000L + 6L) % 24L);
        int minute = (int) ((time % 1000L) * 60L / 1000L);
        String clock = String.format(Locale.ROOT, "%02d:%02d", hour, minute);
        String biome = level.getBiome(player.blockPosition()).unwrapKey()
                .map(key -> key.location().getPath().replace('_', ' '))
                .orElse("unknown");
        double speed = player.getDeltaMovement().horizontalDistance() * 20.0;

        String[] rows = {
                "FPS       " + client.getFps(),
                "XYZ       " + px + " / " + py + " / " + pz,
                "FACING    " + player.getDirection().getName().toUpperCase(Locale.ROOT),
                "HEALTH    " + Math.round(player.getHealth()) + " / " + Math.round(player.getMaxHealth()),
                "ARMOR     " + player.getArmorValue(),
                "HUNGER    " + player.getFoodData().getFoodLevel() + " / 20",
                "SPEED     " + String.format(Locale.ROOT, "%.2f", speed) + " m/s",
                "LIGHT     " + light + " / 15",
                "PING      " + (ping < 0 ? "--" : ping + " ms"),
                "TIME      " + clock,
                "BIOME     " + biome
        };

        int height = 27 + rows.length * line;
        graphics.fill(x, y, x + width, y + height, 0xD9101220);
        graphics.fill(x, y, x + 3, y + height, accent);
        graphics.fill(x + 10, y + 8, x + 28, y + 10, accent);
        graphics.drawString(client.font, "SHADOW", x + 10, y + 14, 0xFFFFFFFF, true);
        graphics.drawString(client.font, "VISUAL CLIENT", x + 82, y + 14, 0xFF929AAF, true);
        graphics.fill(x + 10, y + 24, x + width - 8, y + 25, 0x553F465A);

        for (int i = 0; i < rows.length; i++) {
            graphics.drawString(client.font, rows[i], x + 10, y + 30 + i * line,
                    i == 1 ? accent : 0xFFE0E4EF, true);
        }
    }
}
