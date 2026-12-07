package com.dreu.randomchunks.config;

import net.minecraftforge.common.config.Config;

import static com.dreu.randomchunks.RandomChunks.MODID;

@Config(modid = MODID, name = MODID)
public class RandomChunksConfig {
  @Config.Comment("Apply random chunks to these dimensions")
  @Config.RequiresWorldRestart
  public static int[] dimensions = {0, -1, 1};

  @Config.Comment("Attempt to make random chunks stay ocean or land where the world seed already has ocean or land")
  @Config.RequiresWorldRestart
  public static boolean matchLandAndOcean = true;

  @Config.Comment("Max number of random seeds tried per chunk to match ocean and land")
  @Config.RangeInt(min = 1, max = 256)
  @Config.RequiresWorldRestart
  public static int landOceanAttempts = 32;

  @Config.Comment("Blend terrain across chunk borders in Random Chunks world types")
  @Config.RequiresWorldRestart
  public static boolean allowChunkSmoothing = true;

  public static boolean appliesTo(int dimension) {
    for (int listed : dimensions)
      if (listed == dimension) return true;
    return false;
  }
}
