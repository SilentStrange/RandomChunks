package com.dreu.randomchunks.config;

public class WorldSettings {
  public final boolean matchLandAndOcean;
  public final int landOceanAttempts;
  public final boolean allowChunkSmoothing;

  public WorldSettings(boolean matchLandAndOcean, int landOceanAttempts, boolean allowChunkSmoothing) {
    this.matchLandAndOcean = matchLandAndOcean;
    this.landOceanAttempts = landOceanAttempts;
    this.allowChunkSmoothing = allowChunkSmoothing;
  }

  public static WorldSettings fromConfig() {
    return new WorldSettings(RandomChunksConfig.matchLandAndOcean, RandomChunksConfig.landOceanAttempts, RandomChunksConfig.allowChunkSmoothing);
  }

  @Override
  public String toString() {
    return "matchLandAndOcean=" + matchLandAndOcean + ", landOceanAttempts=" + landOceanAttempts + ", allowChunkSmoothing=" + allowChunkSmoothing;
  }
}
