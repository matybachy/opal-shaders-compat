package dev.opalcompat.world;

import dev.opalcompat.OpalCompat;
import dev.opalcompat.pack.ShaderPacks;

import java.io.IOException;


public final class CloudHeight {

	public static final String KEY = "cloudHeight";

	public static final int MAX = 512;

	private static volatile int height = Math.max(0, Math.min(MAX, ShaderPacks.number(KEY, 0)));

	private CloudHeight() {
	}


	public static int height() {
		return height;
	}


	public static float apply(float dimension) {
		int set = height;
		return set > 0 && !Float.isNaN(dimension) ? set : dimension;
	}

	public static void set(int value) {
		int clamped = Math.max(0, Math.min(MAX, value));
		height = clamped;
		try {
			ShaderPacks.setNumber(KEY, clamped);
		} catch (IOException e) {
			OpalCompat.LOGGER.warn("Cannot save the cloud height", e);
		}
	}
}
