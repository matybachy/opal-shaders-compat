package dev.opal.config;

import java.io.IOException;
import java.nio.file.Path;


public final class OpalConfig {
	public boolean enabled;
	public String pack;

	public void save(Path file) throws IOException {
		throw new AssertionError();
	}
}
