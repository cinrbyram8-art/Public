package com.yayin.tiktokspawner;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.Executors;

public class TikTokSpawnerMod implements ModInitializer {
    public static final String MOD_ID = "tiktokspawner";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final int BRIDGE_PORT = 8765;

    public static volatile String lastAlertText = "";
    public static volatile long lastAlertExpiresAt = 0L;

    private static final Random RANDOM = new Random();
    private HttpServer httpServer;
    private volatile MinecraftServer currentServer;

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            this.currentServer = server;
            startHttpBridge();
            LOGGER.info("[TikTokSpawner] Tek oyunculu dunya hazir! Dinleniyor: http://127.0.0.1:{}/event", BRIDGE_PORT);
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            stopHttpBridge();
            this.currentServer = null;
        });
    }

    private void startHttpBridge() {
        if (httpServer != null) return;
        try {
            httpServer = HttpServer.create(new InetSocketAddress("127.0.0.1", BRIDGE_PORT), 0);
            httpServer.createContext("/event", this::handleEvent);
            httpServer.createContext("/ping", this::handlePing);
            httpServer.setExecutor(Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "TikTokSpawner-HTTP");
                t.setDaemon(true);
                return t;
            }));
            httpServer.start();
        } catch (IOException e) {
            LOGGER.error("[TikTokSpawner] HTTP koprusu baslatilamadi!", e);
        }
    }

    private void stopHttpBridge() {
        if (httpServer != null) {
            httpServer.stop(0);
            httpServer = null;
        }
    }

    private void handlePing(HttpExchange exchange) throws IOException {
        sendResponse(exchange, 200, "{\"ok\":true}");
    }

    private void handleEvent(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, 405, "{\"error\":\"POST gerekli\"}");
            return;
        }

        MinecraftServer server = this.currentServer;
        if (server == null) {
            sendResponse(exchange, 503, "{\"error\":\"Dunya acik degil\"}");
            return;
        }

        String body;
        try (InputStream in = exchange.getRequestBody()) {
            body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        try {
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            String sender = cleanText(json.has("sender") ? json.get("sender").getAsString() : "Izleyici", 24);
            String reason = cleanText(json.has("reason") ? json.get("reason").getAsString() : "Hediye", 24);
            String mobId = cleanMobId(json.has("mob") ? json.get("mob").getAsString() : "zombie");
            String mobLabel = cleanText(json.has("label") ? json.get("label").getAsString() : mobId, 24);
            int count = json.has("count") ? Math.max(1, Math.min(json.get("count").getAsInt(), 20)) : 1;

            lastAlertText = sender + " | " + reason + " -> " + mobLabel;
            lastAlertExpiresAt = System.currentTimeMillis() + 4500L;

            server.execute(() -> runSpawnCommands(server, sender, reason, mobId, count, mobLabel));

            sendResponse(exchange, 200, "{\"ok\":true}");
        } catch (Exception e) {
            LOGGER.warn("[TikTokSpawner] Gecersiz istek: {}", e.getMessage());
            sendResponse(exchange, 400, "{\"error\":\"Gecersiz JSON\"}");
        }
    }

    private void runSpawnCommands(MinecraftServer server, String sender, String reason,
                                  String mobId, int count, String mobLabel) {
        CommandSourceStack source = server.createCommandSourceStack().withSuppressedOutput();
        var dispatcher = server.getCommands();

        for (int i = 0; i < count; i++) {
            int dx = RANDOM.nextBoolean() ? 2 + RANDOM.nextInt(2) : -(2 + RANDOM.nextInt(2));
            int dz = RANDOM.nextBoolean() ? 2 + RANDOM.nextInt(2) : -(2 + RANDOM.nextInt(2));
            String cmd = "execute at @a[limit=1] run summon minecraft:" + mobId + " ~" + dx + " ~1 ~" + dz;
            dispatcher.performPrefixedCommand(source, cmd);
        }

        String chatMsg = "tellraw @a {\"text\":\"[TikTok] " + sender + " (" + reason + ") -> " + mobLabel + "!\",\"color\":\"aqua\"}";
        dispatcher.performPrefixedCommand(source, chatMsg);

        String soundCmd = "execute at @a[limit=1] run playsound minecraft:entity.experience_orb.pickup master @a ~ ~ ~ 1 1.2";
        dispatcher.performPrefixedCommand(source, soundCmd);
    }

    private static String cleanText(String input, int maxLen) {
        if (input == null) return "Izleyici";
        String cleaned = input.replaceAll("[^a-zA-Z0-9_ ÇĞİÖŞÜçğıöşü!-]", "").trim();
        if (cleaned.isEmpty()) return "Izleyici";
        return cleaned.length() > maxLen ? cleaned.substring(0, maxLen) : cleaned;
    }

    private static String cleanMobId(String input) {
        if (input == null) return "zombie";
        String cleaned = input.toLowerCase().replace("minecraft:", "").replaceAll("[^a-z0-9_]", "");
        return cleaned.isEmpty() ? "zombie" : cleaned;
    }

    private static void sendResponse(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
