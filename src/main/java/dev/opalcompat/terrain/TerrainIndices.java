package dev.opalcompat.terrain;

import dev.opalcompat.OpalCompat;
import dev.opalcompat.mixin.DrawerAccessor;
import net.vulkanmod.render.chunk.RenderSection;
import net.vulkanmod.render.vertex.TerrainRenderType;
import net.vulkanmod.vulkan.Drawer;
import net.vulkanmod.vulkan.Renderer;
import net.vulkanmod.vulkan.memory.AutoIndexBuffer;
import net.vulkanmod.vulkan.memory.IndexBuffer;


public final class TerrainIndices {

	private static final int SHORT_REACH = AutoIndexBuffer.QUAD_U16_MAX_VERTEX_COUNT;
	private static final int MOST_LOGGED = 10;


	private static int vertices;
	private static int logged;
	private static boolean translucentSaid;

	private TerrainIndices() {
	}


	public static void uploading(RenderSection section, TerrainRenderType layer, int indexCount, boolean sharedIndices) {
		if (!ChunkFlow.ENABLED) return;
		if (!sharedIndices) {
			if (indexCount > AutoIndexBuffer.U16_MAX_INDEX_COUNT && !translucentSaid) {
				translucentSaid = true;
				OpalCompat.LOGGER.warn("[chunks] the {} layer of the section at {} {} {} has {} quads, more than the {} that VulkanMod Reforged's 16-bit indices for sorted layers reach; what is past them is not drawn, and this mod does not change that",
						layer, section.xOffset(), section.yOffset(), section.zOffset(), indexCount / 6, AutoIndexBuffer.U16_MAX_INDEX_COUNT / 6);
			}
			return;
		}
		int needed = indexCount / 6 * 4;
		if (needed > SHORT_REACH && logged < MOST_LOGGED) {
			logged++;
			OpalCompat.LOGGER.info("[chunks] the {} layer of the section at {} {} {} has {} quads, more than the {} that VulkanMod Reforged's 16-bit quad indices reach; terrain is drawn with 32-bit indices{}",
					layer, section.xOffset(), section.yOffset(), section.zOffset(), indexCount / 6, SHORT_REACH / 4,
					logged == MOST_LOGGED ? "; no more of these lines are written" : "");
		}
		if (needed <= vertices) return;
		vertices = needed;

		if (needed > SHORT_REACH) wide().checkCapacity(needed);
	}


	public static IndexBuffer buffer() {
		Drawer drawer = Renderer.getDrawer();
		if (!ChunkFlow.ENABLED || vertices <= SHORT_REACH) return drawer.getQuadsIndexBuffer().getIndexBuffer();
		AutoIndexBuffer wide = wide();
		wide.checkCapacity(vertices);
		return wide.getIndexBuffer();
	}

	private static AutoIndexBuffer wide() {
		return ((DrawerAccessor) Renderer.getDrawer()).opalcompat$quadsIntIndexBuffer();
	}
}
