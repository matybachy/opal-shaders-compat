package dev.opalcompat.compat.mixin;

import dev.opalcompat.compat.Mods;
import net.neoforged.fml.loading.FMLPaths;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;


public final class CompatMixinPlugin implements IMixinConfigPlugin {

	@Override
	public void onLoad(String mixinPackage) {
		if (!Mods.VULKAN) return;

		System.setProperty("vectors.disable1211Terrain", "true");
		if (Mods.OPAL) {

			try {
				Files.deleteIfExists(FMLPaths.CONFIGDIR.get().resolve("opal-startup-failed.properties"));
			} catch (IOException e) {

			}
		}
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		String mixin = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
		if (mixin.startsWith("OpalOnVulkan")) return Mods.OPAL && Mods.VULKAN;
		if (mixin.startsWith("VectorsOnVulkan")) return Mods.VECTORS && Mods.VULKAN;
		if (mixin.startsWith("EveryCompat") || mixin.startsWith("DhChunky") || mixin.startsWith("Create")) return true;
		return Mods.OPAL && !Mods.VULKAN;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
	}
}
