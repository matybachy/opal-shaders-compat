package dev.opalcompat.mixin;

import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;
import dev.opalcompat.render.PackRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(BufferUploader.class)
public abstract class BufferUploaderMixin {

	@Inject(method = "_drawWithShader", at = @At("HEAD"), cancellable = true)
	private static void opalcompat$drawWithShader(MeshData mesh, CallbackInfo ci) {
		if (PackRenderer.drawImmediate(mesh, false)) {
			mesh.close();
			ci.cancel();
		}
	}

	@Inject(method = "draw", at = @At("HEAD"), cancellable = true)
	private static void opalcompat$draw(MeshData mesh, CallbackInfo ci) {
		if (PackRenderer.drawImmediate(mesh, true)) {
			mesh.close();
			ci.cancel();
		}
	}
}
