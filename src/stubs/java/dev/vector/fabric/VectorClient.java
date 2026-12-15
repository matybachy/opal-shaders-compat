package dev.vector.fabric;

import dev.vector.core.VectorConfig;


public final class VectorClient {
	public static VectorClient INSTANCE;

	public VectorConfig config() {
		throw new AssertionError();
	}

	public void commit(VectorConfig config) {
		throw new AssertionError();
	}
}
