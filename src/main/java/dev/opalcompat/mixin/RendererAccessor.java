package dev.opalcompat.mixin;

import net.vulkanmod.vulkan.Renderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;


@Mixin(value = Renderer.class, remap = false)
public interface RendererAccessor {

	@Accessor("appliedDepthBiasUnits")
	float opalcompat$depthBiasUnits();

	@Accessor("appliedDepthBiasFactor")
	float opalcompat$depthBiasFactor();


	@Accessor("boundPipelineHandle")
	void opalcompat$boundPipelineHandle(long handle);
}
