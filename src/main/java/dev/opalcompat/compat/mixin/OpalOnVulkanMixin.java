package dev.opalcompat.compat.mixin;

import dev.opalcompat.compat.OpalLink;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Pseudo
@Mixin(targets = "dev.opal.client.Opal", remap = false)
public abstract class OpalOnVulkanMixin {

	@Shadow
	private static boolean dirty;

	@Shadow
	private static String dimensionDir;

	@Shadow
	static String dimensionDir() {
		throw new AssertionError();
	}

	@Inject(method = "rebuild", at = @At("HEAD"), cancellable = true)
	private static void opalcompat$noPipeline(CallbackInfo ci) {
		dirty = false;
		dimensionDir = dimensionDir();
		ci.cancel();
	}

	@Inject(method = "requestReload", at = @At("TAIL"))
	private static void opalcompat$follow(CallbackInfo ci) {
		OpalLink.opalChanged();
	}
}
