package dev.opalcompat.mixin;

import dev.opalcompat.render.PackRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;


@Mixin(GameRenderer.class)
public abstract class GameRendererDepthFarMixin {

	@Shadow
	private float renderDistance;

	@Redirect(method = "getProjectionMatrix", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;getDepthFar()F"))
	private float opalcompat$finiteFar(GameRenderer self) {
		return PackRenderer.packDraws() ? this.renderDistance * 4.0F : self.getDepthFar();
	}
}
