package com.yayin.tiktokspawner;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public class TikTokHudClient implements ClientModInitializer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(TikTokSpawnerMod.MOD_ID, "reward_hud");

    private static final String[] REWARD_LINES = new String[] {
        "§d§lYAYIN ODULLERI",
        "§eGul        §7-> §aZombi",
        "§eGG         §7-> §fIskelet",
        "§eKalp       §7-> §2Creeper",
        "§eDonat      §7-> §5Cadi",
        "§eElle Kalp  §7-> §4Warden",
        "§bTakip      §7-> §aZombi",
        "§c50 Begeni  §7-> §aZombi"
    };

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(HUD_ID, this::renderHud);
    }

    private void renderHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        Font font = mc.font;
        int x = 8;
        int y = 8;
        int padding = 5;
        int lineHeight = 11;

        int maxWidth = 0;
        for (String line : REWARD_LINES) {
            maxWidth = Math.max(maxWidth, font.width(line));
        }

        int boxWidth = maxWidth + padding * 2;
        int boxHeight = REWARD_LINES.length * lineHeight + padding * 2 - 2;

        graphics.fill(x, y, x + boxWidth, y + boxHeight, 0x88000000);

        for (int i = 0; i < REWARD_LINES.length; i++) {
            graphics.text(font, REWARD_LINES[i], x + padding, y + padding + i * lineHeight, 0xFFFFFF, true);
        }

        long now = System.currentTimeMillis();
        String alert = TikTokSpawnerMod.lastAlertText;
        if (alert != null && !alert.isEmpty() && now < TikTokSpawnerMod.lastAlertExpiresAt) {
            int screenW = mc.getWindow().getGuiScaledWidth();
            int aw = font.width(alert);
            int ax = (screenW - aw) / 2;
            int ay = 14;
            graphics.fill(ax - 6, ay - 4, ax + aw + 6, ay + 12, 0xAA1F1028);
            graphics.text(font, alert, ax, ay, 0xFFD966, true);
        }
    }
}
