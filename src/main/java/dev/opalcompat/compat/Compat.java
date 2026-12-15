package dev.opalcompat.compat;

import dev.opalcompat.OpalCompat;
import net.neoforged.neoforge.common.NeoForge;


public final class Compat {

	private Compat() {
	}

	public static void start() {
		OpalCompat.LOGGER.info("VulkanMod Reforged {}, Opal {}, Vectors {}", Mods.VULKAN, Mods.OPAL, Mods.VECTORS);
		if (Mods.VULKAN) {
			if (Mods.OPAL) OpalLink.start();
			VulkanGui.register();
		}
		if (GlAutoTest.ENABLED) {
			NeoForge.EVENT_BUS.register(GlAutoTest.INSTANCE);
		}
	}
}
