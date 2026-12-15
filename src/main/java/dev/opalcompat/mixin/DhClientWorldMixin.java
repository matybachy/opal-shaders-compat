package dev.opalcompat.mixin;

import com.seibel.distanthorizons.core.level.DhClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.core.world.DhClientWorld", remap = false)
public abstract class DhClientWorldMixin {

	@Redirect(method = "unloadLevel", at = @At(value = "INVOKE",
			target = "Lcom/seibel/distanthorizons/core/level/DhClientLevel;close()V"))
	private void opalcompat$closeOnce(DhClientLevel level) {
		if (level != null) level.close();
	}
}
