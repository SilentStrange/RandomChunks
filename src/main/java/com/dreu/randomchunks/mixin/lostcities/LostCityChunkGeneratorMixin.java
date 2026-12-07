package com.dreu.randomchunks.mixin.lostcities;

import com.dreu.randomchunks.world.DimensionNoise;
import net.minecraft.world.chunk.ChunkPrimer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("unused")
@Mixin(targets = "mcjty.lostcities.dimensions.world.LostCityChunkGenerator", remap = false)
public abstract class LostCityChunkGeneratorMixin {
  @Inject(
      method = "generatePrimer",
      at = @At("HEAD"),
      remap = false
  )
  private void onGeneratePrimer(int x, int z, CallbackInfoReturnable<ChunkPrimer> cir) {
    DimensionNoise.push(this, x, z);
  }

  @Inject(
      method = "generatePrimer",
      at = @At("RETURN"),
      remap = false
  )
  private void onGeneratePrimerReturn(int x, int z, CallbackInfoReturnable<ChunkPrimer> cir) {
    DimensionNoise.pop(this);
  }
}
