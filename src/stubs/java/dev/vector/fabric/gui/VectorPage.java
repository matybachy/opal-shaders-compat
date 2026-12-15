package dev.vector.fabric.gui;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;


public record VectorPage(String id, Component title, String icon, int order, Consumer<VectorPageBuilder> builder) {
}
