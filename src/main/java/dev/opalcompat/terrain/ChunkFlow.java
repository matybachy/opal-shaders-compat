package dev.opalcompat.terrain;

import dev.opalcompat.OpalCompat;
import dev.opalcompat.pack.ShaderPacks;

import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;


public final class ChunkFlow {

	public static final boolean ENABLED = ShaderPacks.flag("chunkFlow", true);

	private static final int MOST_UPLOADS = 64;
	private static final int QUEUE = 64;
	private static final long LOG_EVERY_NANOS = TimeUnit.SECONDS.toNanos(10);


	private static boolean nextUrgent;

	private static final LongAdder URGENT = new LongAdder();
	private static final LongAdder URGENT_NANOS = new LongAdder();
	private static final AtomicLong URGENT_MOST = new AtomicLong();
	private static final LongAdder WAITED_NANOS = new LongAdder();

	private static long uploaded;
	private static long bytes;
	private static long frames;
	private static long fullFrames;
	private static long loggedAt = System.nanoTime();
	private static long builtBefore;


	private static final int BACKLOG = 64;
	private static final int BACKLOG_REBUILDS = 16;
	private static final long BACKLOG_REBUILD_NANOS = TimeUnit.MILLISECONDS.toNanos(8);

	private ChunkFlow() {
	}


	public static int rebuilds(int budget, int waiting) {
		return ENABLED && waiting > BACKLOG ? Math.max(budget, BACKLOG_REBUILDS) : budget;
	}

	public static long rebuildNanos(long budget, int waiting) {
		return ENABLED && waiting > BACKLOG ? Math.max(budget, BACKLOG_REBUILD_NANOS) : budget;
	}


	public static int uploads(int budget, int waiting) {
		if (!ENABLED || waiting <= budget) return budget;
		return Math.max(budget, Math.min(waiting, MOST_UPLOADS));
	}

	public static void markNext(boolean urgent) {
		nextUrgent = urgent;
	}

	public static boolean takeNext() {
		return nextUrgent;
	}

	public static boolean urgent(Object task) {
		return ENABLED && task instanceof UrgentTask urgent && urgent.opalcompat$urgent();
	}


	public static void handedOver(UrgentTask task) {
		long nanos = System.nanoTime() - task.opalcompat$created();
		URGENT.increment();
		URGENT_NANOS.add(nanos);
		URGENT_MOST.accumulateAndGet(nanos, Math::max);
	}


	public static void waited(long nanos) {
		if (nanos > 0L) WAITED_NANOS.add(nanos);
	}


	public static void uploaded(int sections, long staged, int waitingAfter) {
		frames++;
		uploaded += sections;
		bytes += staged;
		if (waitingAfter >= QUEUE) fullFrames++;
		long now = System.nanoTime();
		if (now - loggedAt < LOG_EVERY_NANOS) return;
		long urgent = URGENT.sumThenReset();
		long urgentNanos = URGENT_NANOS.sumThenReset();
		long urgentMost = URGENT_MOST.getAndSet(0L);
		long waited = WAITED_NANOS.sumThenReset();
		long held = ChunkReadiness.built() - builtBefore;
		builtBefore += held;
		if (uploaded > 0 || urgent > 0 || waited > 0 || held > 0) {
			OpalCompat.LOGGER.info("[chunks] {} s: {} sections ({} MB) uploaded in {} frames, the queue of 64 full after {} of them; {} near the player or changed by them, ready {} ms on average and {} ms at most after they were scheduled; builders spent {} s in all handing meshes to the queue; {} sections built that VulkanMod Reforged held back",
					TimeUnit.NANOSECONDS.toSeconds(now - loggedAt), uploaded, bytes >> 20, frames, fullFrames, urgent,
					urgent == 0 ? "-" : String.format(Locale.ROOT, "%.0f", urgentNanos / 1.0e6 / urgent),
					TimeUnit.NANOSECONDS.toMillis(urgentMost), String.format(Locale.ROOT, "%.1f", waited / 1.0e9), held);
		}
		uploaded = bytes = frames = fullFrames = 0;
		loggedAt = now;
	}
}
