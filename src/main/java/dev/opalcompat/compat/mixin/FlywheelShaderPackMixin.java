package dev.opalcompat.compat.mixin;

import dev.opal.client.Opal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Pseudo
@Mixin(targets = "dev.engine_room.flywheel.lib.util.ShadersModHelper", remap = false)
public abstract class FlywheelShaderPackMixin {

	@Inject(method = "isShaderPackInUse", at = @At("RETURN"), cancellable = true)
	private static void opalcompat$opal(CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && Opal.active()) cir.setReturnValue(true);
	}
}
