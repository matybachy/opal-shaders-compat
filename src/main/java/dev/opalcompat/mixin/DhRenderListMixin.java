package dev.opalcompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.core.render.RenderBufferHandler", remap = false)
public abstract class DhRenderListMixin {

	@Redirect(method = "buildRenderList", at = @At(value = "INVOKE",
			target = "Lcom/seibel/distanthorizons/core/render/QuadTree/LodRenderSection;getRenderingEnabled()Z"))
	private boolean opalcompat$listed(com.seibel.distanthorizons.core.render.QuadTree.LodRenderSection section) {
		return true;
	}
}
