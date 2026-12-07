package com.dreu.randomchunks.world;

import com.dreu.randomchunks.config.RandomChunksConfig;
import com.dreu.randomchunks.config.WorldSettings;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeProvider;

public class RandomChunksWorldType extends WorldType {
  public RandomChunksWorldType() {
    super("randomchunks");
  }

  public static boolean isRandomChunks(World world) {
    return world.getWorldInfo().getTerrainType() instanceof RandomChunksWorldType;
  }

  public static boolean appliesTo(World world) {
    return isRandomChunks(world) && RandomChunksConfig.appliesTo(world.provider.getDimension());
  }

  @Override
  public BiomeProvider getBiomeProvider(World world) {
    if (!RandomChunksConfig.appliesTo(world.provider.getDimension())) return super.getBiomeProvider(world);
    return new RandomChunksBiomeProvider(world.getWorldInfo(), WorldSettings.fromConfig());
  }
}
