package dev.opalcompat.mixin;

import dev.opalcompat.OpalCompat;
import net.vulkanmod.vulkan.texture.VTextureSelector;
import net.vulkanmod.vulkan.texture.VulkanImage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value = VTextureSelector.class, remap = false)
public abstract class VTextureSelectorMixin {

	@Shadow
	@Final
	private static VulkanImage[] boundTextures;

	@Shadow
	private static int activeTexture;

	@Unique
	private static boolean opalcompat$reported;

	@Inject(method = "uploadSubTexture", at = @At("HEAD"), cancellable = true)
	private static void opalcompat$noImage(CallbackInfo ci) {
		if (boundTextures[activeTexture] != null) return;
		ci.cancel();
		if (!opalcompat$reported) {
			opalcompat$reported = true;
			OpalCompat.LOGGER.info("Skipped an upload to a texture with no image yet, as OpenGL does", new Throwable("Uploaded from"));
		}
	}
}
