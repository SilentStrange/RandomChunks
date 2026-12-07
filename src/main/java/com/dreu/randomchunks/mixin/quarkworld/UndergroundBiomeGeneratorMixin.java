package com.dreu.randomchunks.mixin.quarkworld;

import com.dreu.randomchunks.util.ChunkQuarter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.quark.world.world.UndergroundBiomeGenerator;
import vazkii.quark.world.world.underground.UndergroundBiome;

@SuppressWarnings("unused")
@Mixin(value = UndergroundBiomeGenerator.class, remap = false)
public abstract class UndergroundBiomeGeneratorMixin {
  @Redirect(
      method = "apply",
      at = @At(
          value = "INVOKE",
          target = "Lvazkii/quark/world/world/underground/UndergroundBiome;hasDungeon()Z"
      ),
      remap = false
  )
  private boolean oneDungeonPerArea(UndergroundBiome biome) {
    ChunkQuarter quarter = ChunkQuarter.CURRENT.get();
    return biome.hasDungeon() && (quarter == null || quarter.first);
  }
}
