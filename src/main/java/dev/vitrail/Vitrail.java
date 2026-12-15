


package dev.vitrail;

import dev.vitrail.platform.VitrailPlatform;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;


public final class Vitrail {

	public static final String MOD_ID = "vitrail";
	public static final String MOD_NAME = "Vitrail";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);


	private static final String BUILD_STAMP = "/vitrail-build-identity";


	private static final String BUILD_IDENTITY = readBuildIdentity();

	private static VitrailPlatform platform;

	private Vitrail() {
	}

	public static Logger logger() {
		return LOGGER;
	}


	public static String cacheVersion() {
		String version = platform().modVersion();
		int dash = version.indexOf('-');
		if (dash < 0) {
			return version;
		}

		int dot = version.indexOf('.', dash);
		return dot < 0 ? version : version.substring(0, dot);
	}


	public static String buildIdentity() {
		return BUILD_IDENTITY;
	}


	public static String cacheEditionFamily() {
		return plain(cacheVersion()) + "+mc" + plain(platform().minecraftVersion());
	}


	public static String cacheEdition() {
		String build = buildIdentity();

		return build.isEmpty() ? cacheEditionFamily() : cacheEditionFamily() + "+" + plain(build);
	}


	private static String plain(String text) {
		return text.replaceAll("[^A-Za-z0-9._-]", "_");
	}

	private static String readBuildIdentity() {
		try (InputStream stamp = Vitrail.class.getResourceAsStream(BUILD_STAMP)) {
			if (stamp == null) {
				return "";
			}

			return new String(stamp.readAllBytes(), StandardCharsets.UTF_8).trim();
		} catch (IOException | RuntimeException ignored) {


			return "";
		}
	}

	public static VitrailPlatform platform() {
		if (platform == null) {
			throw new IllegalStateException("Vitrail has not been initialised by a loader module");
		}

		return platform;
	}

	public static void initClient(VitrailPlatform loaderPlatform) {
		if (platform != null) {
			throw new IllegalStateException("Vitrail has already been initialised on " + platform.loaderName());
		}

		platform = loaderPlatform;

		LOGGER.info("Vitrail {} starting on {} {}, Minecraft {}",
				loaderPlatform.modVersion(),
				loaderPlatform.loaderName(),
				loaderPlatform.loaderVersion(),
				loaderPlatform.minecraftVersion());
	}
}
