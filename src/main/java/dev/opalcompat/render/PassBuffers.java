package dev.opalcompat.render;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;


final class PassBuffers {

	private static RenderBuffers buffers;

	private PassBuffers() {
	}

	static MultiBufferSource.BufferSource source() {
		if (buffers == null) buffers = new RenderBuffers(1);
		return buffers.bufferSource();
	}
}
