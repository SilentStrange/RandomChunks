package com.dreu.randomchunks.mixin.quarkworld;

import com.dreu.randomchunks.util.ChunkQuarter;
import com.dreu.randomchunks.util.ChunkSeeds;
import com.dreu.randomchunks.util.ClusterBox;
import com.dreu.randomchunks.world.RandomChunksWorldType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.quark.world.world.MultiChunkFeatureGenerator;
import vazkii.quark.world.world.StoneInfoBasedGenerator;

import java.util.Random;
import java.util.function.Consumer;

@SuppressWarnings("unused")
@Mixin(value = MultiChunkFeatureGenerator.class, remap = false)
public abstract class MultiChunkFeatureGeneratorMixin {
  @Shadow
  public abstract void generate(int chunkX, int chunkZ, World world);

  @Shadow
  public abstract boolean shouldOffset();

  @Shadow
  public abstract int getFeatureRadius();

  @Inject(
      method = "generate",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
  )
  private void generateByChunk(int chunkX, int chunkZ, World world, CallbackInfo ci) {
    if (ChunkQuarter.CURRENT.get() != null || !RandomChunksWorldType.appliesTo(world)) return;
    ci.cancel();
    try {
      for (int quarter = 0; quarter < 4; quarter++) {
        ChunkQuarter.CURRENT.swap(new ChunkQuarter(chunkX + (quarter & 1), chunkZ + (quarter >> 1), quarter == 0));
        generate(chunkX, chunkZ, world);
      }
    } finally {
      ChunkQuarter.CURRENT.take();
    }
  }

  @Redirect(
      method = "generate",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/World;func_72905_C()J"
      ),
      remap = false
  )
  private long quarterSeed(World world) {
    ChunkQuarter quarter = ChunkQuarter.CURRENT.get();
    return quarter != null ? ChunkSeeds.of(world, quarter.chunkX, quarter.chunkZ) : world.getSeed();
  }

  @Redirect(
      method = "generate",
      at = @At(
          value = "INVOKE",
          target = "Lvazkii/quark/world/world/MultiChunkFeatureGenerator;generateChunkPart(Lnet/minecraft/util/math/BlockPos;Ljava/util/Random;IILnet/minecraft/world/World;)V"
      ),
      remap = false
  )
  private void clusterInQuarter(MultiChunkFeatureGenerator generator, BlockPos src, Random random, int chunkX, int chunkZ, World world) {
    ChunkQuarter quarter = ChunkQuarter.CURRENT.get();
    if (quarter == null || !(generator instanceof StoneInfoBasedGenerator)) {
      generator.generateChunkPart(src, random, chunkX, chunkZ, world);
      return;
    }
    ClusterBox box = new ClusterBox(src, getFeatureRadius());
    if (!box.reaches(quarter)) return;
    ClusterBox previous = ClusterBox.CURRENT.swap(box);
    try {
      generator.generateChunkPart(src, random, chunkX, chunkZ, world);
    } finally {
      ClusterBox.CURRENT.swap(previous);
    }
  }

  @Inject(
      method = "forEachChunkBlock",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
  )
  private void forEachQuarterBlock(int chunkX, int chunkZ, int minY, int maxY, Consumer<BlockPos> func, CallbackInfo ci) {
    if (ChunkQuarter.CURRENT.get() == null) return;
    ci.cancel();
    int areaX = chunkX * 16 + (shouldOffset() ? 8 : 0), areaZ = chunkZ * 16 + (shouldOffset() ? 8 : 0);
    int startX = ChunkQuarter.start(areaX, true), endX = ChunkQuarter.end(areaX, true);
    int startY = Math.max(1, minY), endY = Math.min(255, maxY);
    int startZ = ChunkQuarter.start(areaZ, false), endZ = ChunkQuarter.end(areaZ, false);
    ClusterBox box = ClusterBox.CURRENT.get();
    if (box != null) {
      startX = Math.max(startX, box.minX);
      endX = Math.min(endX, box.maxX);
      startY = Math.max(startY, box.minY);
      endY = Math.min(endY, box.maxY);
      startZ = Math.max(startZ, box.minZ);
      endZ = Math.min(endZ, box.maxZ);
    }
    for (int x = startX; x < endX; x++)
      for (int y = startY; y < endY; y++)
        for (int z = startZ; z < endZ; z++)
          func.accept(new BlockPos(x, y, z));
  }
}
