package dev.opalcompat.texture;

import dev.opalcompat.perf.LeanFrame;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;


public final class TextureRows {

	private TextureRows() {
	}


	public static ByteBuffer read(ByteBuffer image, int width, int height, int skipRows, int skipPixels, int rowLength, int texel) {
		if (image == null) return null;
		long whole = image.limit();
		LeanFrame.uploadBytes += whole;
		if (!LeanFrame.ENABLED || image.position() != 0 || texel <= 0 || width <= 0 || height <= 0
				|| skipRows < 0 || skipPixels < 0 || rowLength < 0) return null;
		long stride = rowLength == 0 ? width : rowLength;
		if (stride < width) return null;

		long first = ((long) rowLength * skipRows + skipPixels) * texel;
		long length = ((height - 1) * stride + width) * texel;
		if (first + length > whole || length >= whole) return null;
		LeanFrame.uploadBytesLeftOut += whole - length;
		return MemoryUtil.memByteBuffer(MemoryUtil.memAddress0(image) + first, (int) length);
	}
}
