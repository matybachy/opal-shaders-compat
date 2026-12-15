package dev.opalcompat.terrain;

import dev.opalcompat.OpalCompat;
import dev.opalcompat.mixin.ChunkStatusMapAccessor;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.vulkanmod.render.chunk.ChunkStatusMap;
import net.vulkanmod.render.chunk.WorldRenderer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;


public final class ChunkReadiness {

	private static final long LIGHT_WAIT_NANOS = TimeUnit.SECONDS.toNanos(5);
	private static final int MOST_LOGGED = 10;

	private static final Long2LongOpenHashMap WAITING = new Long2LongOpenHashMap();
	private static int logged;
	private static long built;

	private ChunkReadiness() {
	}


	public static boolean ready(int chunkX, int chunkZ, boolean vulkanMod) {
		if (vulkanMod || !ChunkFlow.ENABLED) return vulkanMod;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return false;
		ClientChunkCache chunks = level.getChunkSource();

		if (!has(chunks, chunkX, chunkZ) || !has(chunks, chunkX - 1, chunkZ) || !has(chunks, chunkX + 1, chunkZ)
				|| !has(chunks, chunkX, chunkZ - 1) || !has(chunks, chunkX, chunkZ + 1)) {
			return false;
		}
		long column = ChunkPos.asLong(chunkX, chunkZ);
		long now = System.nanoTime();
		boolean lit = chunks.getLightEngine().lightOnInSection(SectionPos.of(chunkX, 0, chunkZ));
		if (!lit && !level.isLightUpdateQueueEmpty()) {
			if (!WAITING.containsKey(column)) WAITING.put(column, now);
			if (now - WAITING.get(column) < LIGHT_WAIT_NANOS) {

				WorldRenderer renderer = WorldRenderer.getInstance();
				if (renderer != null) renderer.scheduleGraphUpdate();
				return false;
			}
		}
		WAITING.remove(column);
		if (WAITING.size() > 4096) WAITING.clear();
		built++;
		if (logged < MOST_LOGGED) {
			logged++;
			OpalCompat.LOGGER.info("[chunks] chunk {} {} built as vanilla would build it, which VulkanMod Reforged held back: its flags {}, {}{}",
					chunkX, chunkZ, flags(chunkX, chunkZ), around(level, chunks, chunkX, chunkZ),
					logged == MOST_LOGGED ? "; no more of these lines are written" : "");
		}
		return true;
	}


	public static long built() {
		return built;
	}

	private static boolean has(ClientChunkCache chunks, int chunkX, int chunkZ) {
		return chunks.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false) != null;
	}

	private static String flags(int chunkX, int chunkZ) {
		ChunkStatusMap status = ChunkStatusMap.INSTANCE;
		if (status == null) return "-";
		int value = ((ChunkStatusMapAccessor) status).opalcompat$map().get(ChunkPos.asLong(chunkX, chunkZ)) & 0xFF;
		return Integer.toBinaryString(value) + " of " + Integer.toBinaryString(ChunkStatusMap.ALL_FLAGS);
	}


	private static String around(ClientLevel level, ClientChunkCache chunks, int chunkX, int chunkZ) {
		List<String> missing = new ArrayList<>();
		List<String> unlit = new ArrayList<>();
		for (int x = chunkX - 1; x <= chunkX + 1; x++) {
			for (int z = chunkZ - 1; z <= chunkZ + 1; z++) {
				if (!has(chunks, x, z)) {
					missing.add(x + " " + z);
				} else if (!chunks.getLightEngine().lightOnInSection(SectionPos.of(x, 0, z))) {
					unlit.add(x + " " + z);
				}
			}
		}
		return "of the nine around it not loaded " + missing + ", loaded without light " + unlit
				+ (level.isLightUpdateQueueEmpty() ? ", no light left to apply" : ", light still being applied");
	}
}
