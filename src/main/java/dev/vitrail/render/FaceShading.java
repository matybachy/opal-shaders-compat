

package dev.vitrail.render;


public final class FaceShading {

	private static volatile boolean oldLighting = true;

	private FaceShading() {
	}

	public static void install(boolean packOldLighting) {
		oldLighting = packOldLighting;
	}

	public static boolean oldLighting() {
		return oldLighting;
	}
}
