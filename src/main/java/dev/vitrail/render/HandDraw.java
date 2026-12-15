

package dev.vitrail.render;


public final class HandDraw {

	private static volatile boolean drawing;

	private HandDraw() {
	}

	public static boolean drawing() {
		return drawing;
	}

	public static void drawing(boolean value) {
		drawing = value;
	}
}
