package dev.opalcompat.dh;

import dev.opalcompat.OpalCompat;
import net.vulkanmod.render.chunk.buffer.UploadManager;
import net.vulkanmod.vulkan.Vulkan;
import net.vulkanmod.vulkan.device.DeviceManager;
import net.vulkanmod.vulkan.memory.Buffer;
import net.vulkanmod.vulkan.memory.StagingBuffer;

import java.nio.ByteBuffer;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;


public final class LodUploads {


	private static final long BUDGET_NANOS = TimeUnit.MILLISECONDS.toNanos(5);
	private static final long LOG_EVERY_NANOS = TimeUnit.SECONDS.toNanos(10);

	private static final LongAdder BUFFERS = new LongAdder();
	private static final LongAdder BYTES = new LongAdder();
	private static final LongAdder FROM_THREADS = new LongAdder();

	private static boolean batching;
	private static boolean recorded;
	private static long loggedAt = System.nanoTime();

	private LodUploads() {
	}


	public static boolean tasksRunHere() {
		return !VkDhBridge.shadowPass();
	}

	public static long budgetNanos() {
		return BUDGET_NANOS;
	}

	public static void begin() {
		batching = true;
	}


	public static void end() {
		batching = false;
		if (recorded) {
			recorded = false;
			UploadManager.INSTANCE.submitUploads();
		}
		long now = System.nanoTime();
		if (now - loggedAt < LOG_EVERY_NANOS) return;
		long buffers = BUFFERS.sumThenReset();
		long bytes = BYTES.sumThenReset();
		long fromThreads = FROM_THREADS.sumThenReset();
		if (buffers > 0) {
			OpalCompat.LOGGER.info("[dh] {} LOD buffers, {} MB uploaded in {} s, {} of them from Distant Horizons' threads",
					buffers, bytes >> 20, TimeUnit.NANOSECONDS.toSeconds(now - loggedAt), fromThreads);
		}
		loggedAt = now;
	}

	static void counted(int size, boolean fromThreads) {
		BUFFERS.increment();
		BYTES.add(size);
		if (fromThreads) FROM_THREADS.increment();
	}


	static void copy(Buffer to, int size, ByteBuffer data) {
		counted(size, false);
		if (batching) {
			UploadManager.INSTANCE.recordUpload(to, 0, size, data);
			recorded = true;
		} else {


			StagingBuffer staging = Vulkan.getStagingBuffer();
			staging.copyBuffer(size, data);
			DeviceManager.getTransferQueue().uploadBufferImmediate(staging.getId(), staging.getOffset(), to.getId(), 0, size);
		}
	}
}
