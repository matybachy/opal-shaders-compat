package dev.opalcompat.texture;

import dev.opalcompat.OpalCompat;
import dev.opalcompat.pack.ShaderPacks;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.io.IOException;
import java.util.concurrent.TimeUnit;


public final class AnimatedSprites {

	private static final String KEY = "animateUsedTexturesOnly";
	private static final long LOG_EVERY_NANOS = TimeUnit.SECONDS.toNanos(60);
	private static final ThreadLocal<int[]> BAKING = ThreadLocal.withInitial(() -> new int[1]);

	private static volatile boolean enabled = ShaderPacks.flag(KEY, true);

	private static boolean cycling;
	private static long uploaded;
	private static long leftAlone;
	private static long loggedAt = System.nanoTime();

	private AnimatedSprites() {
	}

	public static boolean enabled() {
		return enabled;
	}

	public static void enable(boolean value) {
		enabled = value;
		try {
			ShaderPacks.setFlag(KEY, value);
		} catch (IOException e) {
			OpalCompat.LOGGER.warn("Cannot save {}", KEY, e);
		}
	}


	public static void use(SpriteContents contents) {
		UsedSprite sprite = (UsedSprite) (Object) contents;
		if (sprite.opalcompat$used() || BAKING.get()[0] > 0) return;
		sprite.opalcompat$use();
	}

	public static void use(TextureAtlasSprite sprite) {
		if (sprite != null) use(sprite.contents());
	}


	public static void baking(int by) {
		BAKING.get()[0] += by;
	}

	public static void cycling(boolean now) {
		cycling = now;
		if (now) return;
		long time = System.nanoTime();
		if (time - loggedAt < LOG_EVERY_NANOS) return;
		if (uploaded + leftAlone > 0) {
			OpalCompat.LOGGER.info("[textures] in {} s: {} animation frames uploaded, {} left alone for textures nothing has drawn",
					TimeUnit.NANOSECONDS.toSeconds(time - loggedAt), uploaded, leftAlone);
		}
		uploaded = 0;
		leftAlone = 0;
		loggedAt = time;
	}


	public static boolean leftAlone(UsedSprite sprite) {
		if (!cycling) return false;
		if (enabled && !sprite.opalcompat$used()) {
			leftAlone++;
			return true;
		}
		uploaded++;
		return false;
	}
}
