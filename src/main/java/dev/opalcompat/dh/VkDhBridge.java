package dev.opalcompat.dh;

import com.seibel.distanthorizons.common.wrappers.McObjectConverter_neoforge;
import com.seibel.distanthorizons.common.wrappers.minecraft.MinecraftRenderWrapper_neoforge;
import com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper_neoforge;
import com.seibel.distanthorizons.core.api.internal.ClientApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.ModAccessorInjector;
import com.seibel.distanthorizons.core.render.DhApiRenderProxy;
import com.seibel.distanthorizons.core.render.RenderParams;
import com.seibel.distanthorizons.core.wrapperInterfaces.modAccessor.IIrisAccessor;
import dev.opalcompat.OpalCompat;
import dev.opalcompat.mixin.RendererAccessor;
import dev.opalcompat.render.DistantPlain;
import dev.opalcompat.render.PackRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.vulkanmod.vulkan.Renderer;
import net.vulkanmod.vulkan.texture.VulkanImage;
import org.joml.Matrix4f;


public final class VkDhBridge {


	private static boolean shadowPass;
	private static boolean packRunning;
	private static boolean drewFrame;
	private static boolean waterDrawn;

	private static boolean plainTaken;
	private static boolean atlasFailed;
	private static float[] planes;

	private VkDhBridge() {
	}


	public static void bindAccessor() {
		ModAccessorInjector.INSTANCE.bind(IIrisAccessor.class, new Accessor());
	}

	public static void bindRenderApi() {
		new VkDhDefinition().bindRenderers();
		OpalCompat.LOGGER.info("Distant Horizons renders through OpalCompat on VulkanMod Reforged");
	}


	public static boolean ownAccessor(Object accessor) {
		return accessor instanceof Accessor;
	}

	static void frame(boolean running) {
		packRunning = running;
		waterDrawn = false;
		plainTaken = false;
		LodWatch.frame();
		try {
			DhApiRenderProxy.INSTANCE.setDeferTransparentRendering(running);
		} catch (RuntimeException | LinkageError e) {
			OpalCompat.LOGGER.error("Distant Horizons refused the deferred water switch", e);
		}
	}

	static void shadow(boolean water) {


		var level = ClientApi.RENDER_STATE.clientLevelWrapper;
		if (!drewFrame || level == null || level.getWrappedMcObject() != Minecraft.getInstance().level) return;
		shadowPass = true;
		try {
			if (water) {
				ClientApi.INSTANCE.renderDeferredLodsForShaders();
			} else {
				ClientApi.INSTANCE.renderLods();
			}
		} finally {
			shadowPass = false;
		}
	}


	static void waterBeforeWorld() {
		if (!waterDrawn && drewFrame) ClientApi.INSTANCE.renderDeferredLodsForShaders();
	}


	public static void beforeWorldLayer(RenderType type, Matrix4f modelView, Matrix4f projection) {
		if (packRunning || plainTaken || !type.equals(RenderType.solid())) return;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		var state = ClientApi.RENDER_STATE;
		state.mcModelViewMatrix = McObjectConverter_neoforge.convert(modelView);
		state.mcProjectionMatrix = McObjectConverter_neoforge.convert(projection);
		state.partialTickTime = MinecraftRenderWrapper_neoforge.INSTANCE.getPartialTickTime();
		state.clientLevelWrapper = ClientLevelWrapper_neoforge.getWrapperIfDifferent(state.clientLevelWrapper, level);
		ClientApi.INSTANCE.renderLods();
	}


	public static boolean farTerrainTaken() {
		if (packRunning) return false;
		if (plainTaken) return true;
		plainTaken = true;
		return false;
	}


	static boolean takeWater() {
		if (waterDrawn) return false;
		waterDrawn = true;
		return true;
	}

	static boolean shadowPass() {
		return shadowPass;
	}

	static void drew(float near, float far, int blocks) {
		drewFrame = true;
		planes = new float[] {near, far, blocks};
	}

	static float[] planes() {
		return planes;
	}

	static boolean draw(RenderParams params, boolean opaque, boolean light, float near, float far, float[] corners,
			LodBuffer[][] sections, int count) {
		boolean drawn;
		if (packRunning) {
			drawn = PackRenderer.drawDistant(opaque, light, near, far, corners, sections, count);
		} else {
			drawn = !light && DistantPlain.draw(PlainLodValues.read(params), atlas(opaque), opaque, near, far, corners, sections, count);
		}

		((RendererAccessor) (Object) Renderer.getInstance()).opalcompat$boundPipelineHandle(0L);
		return drawn;
	}


	private static VulkanImage atlas(boolean opaque) {
		if (atlasFailed || !Config.Client.Advanced.Graphics.Texture.enableTexturedLods.get()) return null;
		if (opaque) {
			try {
				LodAtlas.INSTANCE.upload();
			} catch (RuntimeException e) {
				atlasFailed = true;
				OpalCompat.LOGGER.error("[dh] the block textures of the far terrain could not be uploaded; it stays without them", e);
				return null;
			}
		}
		return LodAtlas.INSTANCE.image();
	}

	private static final class Accessor implements IIrisAccessor {
		@Override
		public String getModName() {
			return "OpalCompat";
		}

		@Override
		public boolean isShaderPackInUse() {
			return packRunning;
		}

		@Override
		public boolean isRenderingShadowPass() {
			return shadowPass;
		}

		@Override
		public boolean isReverseZDuringShaders() {
			return false;
		}

		@Override
		public int getFramebufferDepthTextureId(Object framebuffer) {
			return -1;
		}
	}
}
