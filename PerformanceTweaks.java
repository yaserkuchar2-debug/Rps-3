package com.example.chatbridge;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/**
 * Applies a handful of vanilla video settings known to help FPS on weaker devices/phones.
 * This is a small, best-effort helper, not a substitute for a real optimization mod: for a much
 * bigger and better-tested improvement, install Sodium (and Lithium) alongside this mod.
 */
final class PerformanceTweaks {
	private PerformanceTweaks() {}

	static void applyFastSettings() {
		GameOptions options = MinecraftClient.getInstance().options;

		options.getGraphicsMode().setValue(GraphicsMode.FAST);
		options.getParticles().setValue(ParticlesMode.MINIMAL);
		options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
		options.getEntityShadows().setValue(false);
		options.getBiomeBlendRadius().setValue(0);

		options.write();
	}
}
