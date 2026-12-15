package dev.opalcompat.compat.mixin;

import com.google.common.collect.Multimap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.Collection;


@Pseudo
@Mixin(targets = "net.mehvahdjukaar.every_compat.EveryCompat", remap = false)
public abstract class EveryCompatModulesMixin {

	@Redirect(method = "forAllModules", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Multimap;values()Ljava/util/Collection;"))
	private static synchronized Collection<?> opalcompat$copy(Multimap<?, ?> modules) {
		return new ArrayList<>(modules.values());
	}
}
