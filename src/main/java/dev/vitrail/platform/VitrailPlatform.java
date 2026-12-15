


package dev.vitrail.platform;

import java.nio.file.Path;


public interface VitrailPlatform {

	String loaderName();

	String loaderVersion();

	String modVersion();

	String minecraftVersion();


	Path gameDirectory();

	boolean isModLoaded(String modId);
}
