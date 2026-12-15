package dev.opalcompat.mixin;

import net.minecraft.client.renderer.texture.TextureAtlas;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;


@Mixin(TextureAtlas.class)
public interface TextureAtlasAccessor {

	@Accessor("width")
	int opalcompat$width();

	@Accessor("height")
	int opalcompat$height();
}
