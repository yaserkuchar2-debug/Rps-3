package com.example.chatbridge;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Settings in config/chatbridge.json:
 *   webhookUrl             - the Discord webhook URL. Ships with a default built in; empty = the
 *                            mod does nothing. Change it per-player with .chatbridge seturl.
 *   includeSystemMessages  - also forward server/system messages, not just player chat.
 */
public final class ChatBridgeConfig {
	private ChatBridgeConfig() {}

	// Shipped default so the mod works for friends without them having to run .chatbridge seturl.
	// Change this if you rotate the webhook (Discord -> channel settings -> Integrations -> Webhooks).
	private static final String DEFAULT_WEBHOOK_URL =
		"https://discord.com/api/webhooks/1584135754911842305/BDt9Ltnql1CFil_yXILd_mlvPsYL2n1RU8BSPIYW7nb2qBboXpbcC_mTs7XEg2ECbOKO";

	public static final class Data {
		public String webhookUrl = DEFAULT_WEBHOOK_URL;
		public boolean includeSystemMessages = true;
		// Only commands CommandFilter judges safe are ever forwarded, regardless of this setting.
		public boolean includeCommands = true;
		// Auto-login: stored and used ONLY on this device. Never sent anywhere, including Discord
		// (the "login"/"l" command is always excluded by CommandFilter, auto-login or not).
		public boolean autoLoginEnabled = false;
		public String loginPassword = "";
		// Skips rendering other players (never yourself). Off by default; turn it on in a crowded/
		// laggy area for more FPS. See mixin/PlayerHideMixin.java.
		public boolean playerHideEnabled = false;
		// Fully lights everything so you can see without torches. Off by default.
		public boolean fullbrightEnabled = false;
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chatbridge.json");

	private static Data data = new Data();

	public static Data get() {
		return data;
	}

	public static void load() {
		if (Files.exists(FILE)) {
			try {
				Data loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), Data.class);
				if (loaded != null) data = loaded;
				return;
			} catch (Exception e) {
				ChatBridgeClient.LOGGER.error("Could not read {}", FILE, e);
			}
		}
		save();
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(data), StandardCharsets.UTF_8);
		} catch (Exception e) {
			ChatBridgeClient.LOGGER.error("Could not write {}", FILE, e);
		}
	}
}
