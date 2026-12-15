package dev.opalcompat.compat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Pseudo
@Mixin(targets = "dev.vector.fabric.Compatibility", remap = false)
public abstract class VectorsOnVulkanMixin {

	@Inject(method = "shaders", at = @At("HEAD"), cancellable = true)
	private static void opalcompat$noOpalRenderer(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}
}
