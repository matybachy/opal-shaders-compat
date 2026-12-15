package dev.vector.fabric.gui;


public interface VectorPageBuilder {
	VectorPageBuilder addAction(String title, String hint, String button, boolean primary, Runnable action);
}
