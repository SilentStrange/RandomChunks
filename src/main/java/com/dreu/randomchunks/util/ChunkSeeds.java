package com.dreu.randomchunks.util;

import com.dreu.randomchunks.world.RandomChunksBiomeProvider;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public class ChunkSeeds {
  public static long of(World world, int chunkX, int chunkZ) {
    return world.getBiomeProvider() instanceof RandomChunksBiomeProvider ? ((RandomChunksBiomeProvider) world.getBiomeProvider()).chunkSeed(chunkX, chunkZ) : derive(world.getSeed(), chunkX, chunkZ);
  }

  public static long derive(long worldSeed, int chunkX, int chunkZ) {
    return mix(worldSeed ^ mix(ChunkPos.asLong(chunkX, chunkZ) + 0x9E3779B97F4A7C15L));
  }

  public static long attempt(long chunkSeed, int attempt) {
    return attempt == 0 ? chunkSeed : mix(chunkSeed + attempt * 0x9E3779B97F4A7C15L);
  }

  public static long mix(long value) {
    value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
    value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
    return value ^ (value >>> 31);
  }
}
