package dev.opalcompat.dh;

import dev.opalcompat.OpalCompat;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforgespi.language.IModInfo;


public final class DhSupport {

	private static final String MOD_ID = "distanthorizons";
	private static final String BUILT_AGAINST = "3.3.3";

	public static final boolean ACTIVE = decide();

	private DhSupport() {
	}

	private static boolean decide() {
		if ("false".equals(System.getProperty("opalcompat.dh"))) return false;
		try {
			var file = FMLLoader.getLoadingModList().getModFileById(MOD_ID);
			if (file == null) return false;
			String version = file.getMods().stream().filter(mod -> mod.getModId().equals(MOD_ID)).findFirst()
					.map(IModInfo::getVersion).map(Object::toString).orElse("");
			if (version.startsWith(BUILT_AGAINST)) return true;
			OpalCompat.LOGGER.warn("Distant Horizons {} is not the {} the Vulkan bridge is built against; the bridge stays off",
					version, BUILT_AGAINST);
		} catch (RuntimeException | LinkageError e) {
			OpalCompat.LOGGER.warn("Cannot tell whether Distant Horizons is here; the Vulkan bridge stays off", e);
		}
		return false;
	}


	public static void frame(boolean packRunning) {
		if (ACTIVE) VkDhBridge.frame(packRunning);
	}


	public static void shadow(boolean water) {
		if (ACTIVE) VkDhBridge.shadow(water);
	}


	public static void waterBeforeWorld() {
		if (ACTIVE) VkDhBridge.waterBeforeWorld();
	}


	public static float[] planes() {
		return ACTIVE ? VkDhBridge.planes() : null;
	}
}
