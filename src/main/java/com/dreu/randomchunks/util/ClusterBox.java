package com.dreu.randomchunks.util;

import net.minecraft.util.math.BlockPos;

public class ClusterBox {
  public static final Scoped<ClusterBox> CURRENT = new Scoped<>();

  public final int minX;
  public final int maxX;
  public final int minY;
  public final int maxY;
  public final int minZ;
  public final int maxZ;

  public ClusterBox(BlockPos center, int radius) {
    minX = center.getX() - radius + 1;
    maxX = center.getX() + radius;
    minY = center.getY() - radius + 1;
    maxY = center.getY() + radius;
    minZ = center.getZ() - radius + 1;
    maxZ = center.getZ() + radius;
  }

  public boolean reaches(ChunkQuarter quarter) {
    return minX < (quarter.chunkX << 4) + 16 && maxX > quarter.chunkX << 4 && minZ < (quarter.chunkZ << 4) + 16 && maxZ > quarter.chunkZ << 4;
  }
}
