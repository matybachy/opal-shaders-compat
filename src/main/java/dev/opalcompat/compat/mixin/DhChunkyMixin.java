package dev.opalcompat.compat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.AbstractChunkyAccessor", remap = false)
public abstract class DhChunkyMixin {

	@Shadow
	private boolean listenerBound;

	@Shadow
	protected abstract void bindOnGenerationProgressEvent();

	@Inject(method = "tryRunFirstTimeSetup", at = @At("HEAD"), cancellable = true)
	private void opalcompat$whenChunkyIsThere(CallbackInfo ci) {
		ci.cancel();
		if (this.listenerBound) return;
		try {
			this.bindOnGenerationProgressEvent();
			this.listenerBound = true;
		} catch (IllegalStateException e) {

		}
	}
}
