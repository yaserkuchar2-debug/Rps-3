package com.example.chatbridge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.chatbridge.ChatBridgeConfig;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * EXPERIMENTAL / best-effort: skips rendering other players when "Player Hide" is on (never
 * yourself). If this mixin's target method doesn't match this Minecraft version, the GAME BUILD
 * ITSELF will fail with a Mixin error naming this class — it will not corrupt saves or crash a
 * working install silently. If that happens, delete this file and chatbridge.mixins.json and
 * rebuild; everything else in the mod works independently of this file.
 */
@Mixin(EntityRenderer.class)
public abstract class PlayerHideMixin {

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void chatbridge$hidePlayers(
		Entity entity, float yaw, float tickDelta,
		MatrixStack matrices, VertexConsumerProvider vertexConsumerProvider, int light,
		CallbackInfo ci
	) {
		if (!ChatBridgeConfig.get().playerHideEnabled) return;
		if (!(entity instanceof PlayerEntity)) return;
		if (entity == MinecraftClient.getInstance().player) return;
		ci.cancel();
	}
}
