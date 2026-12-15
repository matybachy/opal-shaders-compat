package dev.opalcompat.vk;

import java.util.concurrent.locks.ReentrantLock;

import static org.lwjgl.vulkan.VK10.vkDeviceWaitIdle;


public final class QueueLock {

	public static final ReentrantLock LOCK = new ReentrantLock();

	private static volatile boolean stopped;

	private QueueLock() {
	}

	public static void deviceWaitIdle() {
		LOCK.lock();
		try {
			vkDeviceWaitIdle(Vk.device());
		} finally {
			LOCK.unlock();
		}
	}


	public static void stop() {
		LOCK.lock();
		try {
			stopped = true;
		} finally {
			LOCK.unlock();
		}
	}

	public static boolean stopped() {
		return stopped;
	}
}
