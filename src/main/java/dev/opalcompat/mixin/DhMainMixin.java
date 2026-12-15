package dev.opalcompat.mixin;

import dev.opalcompat.dh.VkDhBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.neoforge.NeoforgeMain", remap = false)
public abstract class DhMainMixin {

	@Inject(method = "initializeModCompat", at = @At("TAIL"))
	private void opalcompat$accessor(CallbackInfo ci) {
		VkDhBridge.bindAccessor();
	}
}
