package com.dreu.randomchunks.util;

public class ChunkQuarter {
  public static final Scoped<ChunkQuarter> CURRENT = new Scoped<>();

  public final int chunkX;
  public final int chunkZ;
  public final boolean first;

  public ChunkQuarter(int chunkX, int chunkZ, boolean first) {
    this.chunkX = chunkX;
    this.chunkZ = chunkZ;
    this.first = first;
  }

  public static int start(int area, boolean x) {
    ChunkQuarter quarter = CURRENT.get();
    return quarter == null ? area : Math.max(area, (x ? quarter.chunkX : quarter.chunkZ) << 4);
  }

  public static int end(int area, boolean x) {
    ChunkQuarter quarter = CURRENT.get();
    return quarter == null ? area + 16 : Math.min(area + 16, ((x ? quarter.chunkX : quarter.chunkZ) << 4) + 16);
  }
}
