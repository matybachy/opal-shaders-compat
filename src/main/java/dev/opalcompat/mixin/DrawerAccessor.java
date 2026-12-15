package dev.opalcompat.mixin;

import net.vulkanmod.vulkan.Drawer;
import net.vulkanmod.vulkan.memory.AutoIndexBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;


@Mixin(value = Drawer.class, remap = false)
public interface DrawerAccessor {

	@Accessor("quadsIntIndexBuffer")
	AutoIndexBuffer opalcompat$quadsIntIndexBuffer();
}
