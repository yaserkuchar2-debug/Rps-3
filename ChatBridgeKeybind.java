package com.example.chatbridge;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

/** Opens the settings screen. Unbound by default — set a key for it in Controls > Key Binds. */
final class ChatBridgeKeybind {
	private ChatBridgeKeybind() {}

	private static KeyBinding openSettingsKey;

	static void register() {
		openSettingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.chatbridge.settings",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_UNKNOWN,
			"category.chatbridge"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openSettingsKey.wasPressed()) {
				client.setScreen(new ChatBridgeSettingsScreen());
			}
		});
	}
}
