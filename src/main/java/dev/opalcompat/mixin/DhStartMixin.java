package dev.opalcompat.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.seibel.distanthorizons.coreapi.interfaces.dependencyInjection.IBindable;
import dev.opalcompat.dh.VkDhBridge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;


@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.common.AbstractModInitializer_neoforge", remap = false)
public abstract class DhStartMixin {

	@ModifyExpressionValue(method = "logIncompatibilityWarnings", at = @At(value = "INVOKE",
			target = "Lcom/seibel/distanthorizons/core/dependencyInjection/ModAccessorInjector;get(Ljava/lang/Class;)Lcom/seibel/distanthorizons/coreapi/interfaces/dependencyInjection/IBindable;"))
	private static IBindable opalcompat$notIris(IBindable accessor) {
		return VkDhBridge.ownAccessor(accessor) ? null : accessor;
	}
}
