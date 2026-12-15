package dev.opalcompat.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.opalcompat.perf.LeanFrame;
import net.vulkanmod.compat.render.GuiEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;


@Mixin(value = GuiEntityRenderState.class, remap = false)
public abstract class GuiEntityDeferredStateMixin {

	@Unique
	private static boolean opalcompat$pending;

	@WrapMethod(method = "prepareDeferredDraw")
	private static void opalcompat$markPending(Operation<Void> original) {
		if (RenderSystem.isOnRenderThread()) opalcompat$pending = true;
		original.call();
	}

	@WrapMethod(method = "hasDeferredDrawState")
	private static boolean opalcompat$nonePending(Operation<Boolean> original) {
		if (LeanFrame.ENABLED && !opalcompat$pending && RenderSystem.isOnRenderThread()) {
			LeanFrame.guiLookups++;
			return false;
		}
		return original.call();
	}

	@WrapMethod(method = "restoreDeferredDrawState")
	private static void opalcompat$nothingToRestore(Operation<Void> original) {
		if (LeanFrame.ENABLED && RenderSystem.isOnRenderThread()) {
			if (!opalcompat$pending) {
				LeanFrame.guiLookups++;
				return;
			}
			opalcompat$pending = false;
		}
		original.call();
	}
}
