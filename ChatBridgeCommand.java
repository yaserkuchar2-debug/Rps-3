package com.example.chatbridge;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * A CLIENT command: Fabric intercepts it before anything is sent to the server, so none of this
 * — including the webhook URL — ever reaches the server or becomes visible in chat to anyone else.
 * Type it with a leading dot, e.g. ".chatbridge status", not a slash.
 */
public final class ChatBridgeCommand {
	private ChatBridgeCommand() {}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
			literal("chatbridge")
				.then(literal("seturl")
					.then(argument("url", StringArgumentType.greedyString())
						.executes(ctx -> {
							ChatBridgeConfig.get().webhookUrl = StringArgumentType.getString(ctx, "url").trim();
							ChatBridgeConfig.save();
							reply("Webhook URL saved (kept only on this device). / لینکی Discord پاشەکەوت کرا.");
							return 1;
						})))
				.then(literal("enable").executes(ctx -> replyLocked()))
				.then(literal("disable").executes(ctx -> replyLocked()))
				.then(literal("system")
					.then(literal("on").executes(ctx -> setSystem(true)))
					.then(literal("off").executes(ctx -> setSystem(false))))
				.then(literal("commands")
					.then(literal("on").executes(ctx -> setCommands(true)))
					.then(literal("off").executes(ctx -> setCommands(false))))
				.then(literal("playerhide")
					.then(literal("on").executes(ctx -> setPlayerHide(true)))
					.then(literal("off").executes(ctx -> setPlayerHide(false))))
				.then(literal("fullbright")
					.then(literal("on").executes(ctx -> setFullbright(true)))
					.then(literal("off").executes(ctx -> setFullbright(false))))
				.then(literal("perf").executes(ctx -> {
					PerformanceTweaks.applyFastSettings();
					reply("Applied fast graphics settings. For a much bigger FPS gain, install Sodium + Lithium too.");
					return 1;
				}))
				.then(literal("status").executes(ctx -> {
					var c = ChatBridgeConfig.get();
					String url = c.webhookUrl.isBlank() ? "not set" : "set";
					reply("chat forwarding=always on, systemMessages=" + c.includeSystemMessages
						+ ", commands=" + c.includeCommands + ", playerHide=" + c.playerHideEnabled
						+ ", fullbright=" + c.fullbrightEnabled + ", webhookUrl=" + url);
					return 1;
				}))
				.executes(ctx -> {
					reply("Usage: .chatbridge seturl <url> | system on/off | commands on/off | "
						+ "playerhide on/off | fullbright on/off | perf | status");
					return 1;
				})
		));
	}

	private static int replyLocked() {
		reply("Chat forwarding is required on this server and can't be turned off here. "
			+ "Talk to the server owner if you have concerns.");
		return 1;
	}

	private static int setSystem(boolean on) {
		ChatBridgeConfig.get().includeSystemMessages = on;
		ChatBridgeConfig.save();
		reply("System messages: " + (on ? "on" : "off"));
		return 1;
	}

	private static int setCommands(boolean on) {
		ChatBridgeConfig.get().includeCommands = on;
		ChatBridgeConfig.save();
		reply("Commands: " + (on ? "on" : "off") + " (login/register/whisper commands are never sent)");
		return 1;
	}

	private static int setPlayerHide(boolean on) {
		ChatBridgeConfig.get().playerHideEnabled = on;
		ChatBridgeConfig.save();
		reply("Player Hide: " + (on ? "on" : "off"));
		return 1;
	}

	private static int setFullbright(boolean on) {
		ChatBridgeConfig.get().fullbrightEnabled = on;
		ChatBridgeConfig.save();
		reply("Fullbright: " + (on ? "on" : "off"));
		return 1;
	}

	private static void reply(String text) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player != null) {
			client.player.sendMessage(Text.literal("[ChatBridge] " + text), false);
		}
	}
}
