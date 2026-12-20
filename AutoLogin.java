package com.example.chatbridge;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/**
 * 3 seconds (60 ticks) after joining a world, if auto-login is on and a password is saved,
 * sends "/login <password>" straight to the network handler — this bypasses our own chat/command
 * capture entirely, so the password is never seen by DiscordSender or queued anywhere.
 */
final class AutoLogin {
	private AutoLogin() {}

	private static final int DELAY_TICKS = 60;
	private static int ticksRemaining = -1;

	static void register() {
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			ChatBridgeConfig.Data config = ChatBridgeConfig.get();
			ticksRemaining = (config.autoLoginEnabled && !config.loginPassword.isBlank()) ? DELAY_TICKS : -1;
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (ticksRemaining < 0) return;
			ticksRemaining--;
			if (ticksRemaining == 0) {
				ChatBridgeConfig.Data config = ChatBridgeConfig.get();
				if (client.player != null && client.getNetworkHandler() != null && !config.loginPassword.isBlank()) {
					client.getNetworkHandler().sendChatCommand("login " + config.loginPassword);
				}
			}
		});
	}
}
