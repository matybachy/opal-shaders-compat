package dev.opalcompat.perf;

import dev.opalcompat.OpalCompat;
import dev.opalcompat.pack.ShaderPacks;

import java.util.Locale;


public final class LeanFrame {

	public static final boolean ENABLED = ShaderPacks.flag("leanFrame", true);


	public static long guiLookups;

	public static long meshDraws;
	public static long meshPasses;

	public static long setsReused;
	public static long setsWritten;

	public static long uploadBytes;
	public static long uploadBytesLeftOut;
	public static long submitNanos;
	public static long presentNanos;

	private LeanFrame() {
	}


	public static void report(int frames) {
		if (frames > 0) {
			OpalCompat.LOGGER.info("[lean] {}a frame: {} GUI state lookups answered from a field, {} mesh draws in {} passes, {} of their descriptor sets reused and {} written, submit {} ms, present {} ms; texture uploads: {} KB copied, {} KB left out",
					ENABLED ? "" : "off; ", guiLookups / frames, meshDraws / frames, meshPasses / frames,
					setsReused / frames, setsWritten / frames,
					String.format(Locale.ROOT, "%.2f", submitNanos / 1.0e6 / frames),
					String.format(Locale.ROOT, "%.2f", presentNanos / 1.0e6 / frames),
					(uploadBytes - uploadBytesLeftOut) / 1024, uploadBytesLeftOut / 1024);
		}
		reset();
	}

	public static void reset() {
		guiLookups = 0;
		meshDraws = 0;
		meshPasses = 0;
		setsReused = 0;
		setsWritten = 0;
		uploadBytes = 0;
		uploadBytesLeftOut = 0;
		submitNanos = 0;
		presentNanos = 0;
	}
}
