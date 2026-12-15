package dev.opalcompat.mixin;

import dev.opalcompat.terrain.ExtendedVertexBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.vulkanmod.render.chunk.build.LiquidRenderer;
import net.vulkanmod.render.vertex.TerrainBufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@Mixin(value = LiquidRenderer.class, remap = false)
public abstract class LiquidRendererMixin {

	@Inject(method = "renderLiquid", at = @At("HEAD"))
	private void opalcompat$fluidBlock(BlockState blockState, FluidState fluidState, BlockPos pos,
			TerrainBufferBuilder builder, CallbackInfo ci) {
		if (((TerrainBufferBuilderAccessor) builder).opalcompat$vertexBuilder() instanceof ExtendedVertexBuilder extended) {
			extended.block(fluidState.createLegacyBlock());
		}
	}
}
