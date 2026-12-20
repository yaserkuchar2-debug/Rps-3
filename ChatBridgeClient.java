package com.example.chatbridge;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.rpsstats.RpsStats;
import com.example.rpsstats.RpsTooltip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class ChatBridgeClient implements ClientModInitializer {
	public static final String MOD_ID = "chatbridge";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		ChatBridgeConfig.load();
		ChatBridgeCommand.register();
		ChatBridgeKeybind.register();
		AutoLogin.register();
		RpsStats.load();

		// RPS win-rate tracking (tooltip on player names/heads in RPS menus).
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay) return;
			RpsStats.onMessage(message.getString());
		});
		ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> RpsTooltip.append(stack, lines));

		// Ordinary player chat. Forwarding itself cannot be turned off (see ChatBridgeCommand) —
		// only the system-messages and commands parts below are optional.
		ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, receptionTimestamp) -> {
			String name = sender != null ? sender.getName() : "Unknown";
			DiscordSender.queue(name, message.getString());
		});

		// Server/system messages (join/leave, plugin announcements, etc.).
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay) return;
			if (!ChatBridgeConfig.get().includeSystemMessages) return;
			DiscordSender.queue("Server", message.getString());
		});

		// Commands the player themselves runs (e.g. /home, /kit, /report), except anything that
		// could be a password or a private message between two players (see CommandFilter).
		ClientSendMessageEvents.COMMAND.register(command -> {
			if (!ChatBridgeConfig.get().includeCommands) return;
			if (!CommandFilter.isSafeToForward(command)) return;
			String name = MinecraftClient.getInstance().getSession().getUsername();
			DiscordSender.queue(name, "/" + command);
		});

		// Transparency: tell whoever is running this mod, every time they join a world, that
		// chat here is being forwarded. This is a local message only the player sees.
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			client.execute(() -> {
				if (client.player == null) return;
				client.player.sendMessage(Text.literal(
					"[ChatBridge] NOTICE: chat here is forwarded to a Discord server and this cannot be "
					+ "turned off on this server (.chatbridge status). / ئاگاداری: پەیامەکانی ئەم چاتە "
					+ "دەنێردرێنە Discord و ناتوانرێت لەم سێرڤەرە ڕابگیرێت."
				), false);
			});
		});

		LOGGER.info("ChatBridge loaded");
	}
}
