package com.example.chatbridge.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.chatbridge.ChatBridgeConfig;

import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;

/**
 * EXPERIMENTAL / best-effort, same caveats as PlayerHideMixin: if this doesn't match this
 * Minecraft version, the build fails with a clear Mixin error naming this class — nothing
 * silently breaks. When on, replaces the lightmap with solid white (full brightness everywhere)
 * instead of letting vanilla compute it from gamma and light level.
 */
@Mixin(LightmapTextureManager.class)
public abstract class FullbrightMixin {

	@Shadow
	private NativeImageBackedTexture texture;

	@Inject(method = "update", at = @At("HEAD"), cancellable = true)
	private void chatbridge$fullbright(float tickDelta, CallbackInfo ci) {
		if (!ChatBridgeConfig.get().fullbrightEnabled) return;

		NativeImage image = this.texture.getImage();
		for (int x = 0; x < image.getWidth(); x++) {
			for (int y = 0; y < image.getHeight(); y++) {
				image.setColor(x, y, -1); // opaque white (ARGB 0xFFFFFFFF) = fully lit
			}
		}
		this.texture.upload();
		ci.cancel();
	}
}
