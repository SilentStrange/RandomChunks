package com.dreu.randomchunks.mixin.lostcities;

import com.dreu.randomchunks.util.LostCitySeeds;
import mcjty.lostcities.config.LostCityProfile;
import mcjty.lostcities.dimensions.world.LostCityChunkGenerator;
import mcjty.lostcities.dimensions.world.lost.Highway;
import mcjty.lostcities.dimensions.world.lost.Orientation;
import mcjty.lostcities.varia.ChunkCoord;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.function.Function;

@SuppressWarnings("unused")
@Mixin(value = Highway.class, remap = false)
public abstract class HighwayMixin {
  @Inject(
      method = "getHighwayLevel",
      at = @At("HEAD"),
      cancellable = true,
      remap = false
  )
  private static void ownWorldHighway(LostCityChunkGenerator provider, LostCityProfile profile, Map<ChunkCoord, Integer> cache, Function<ChunkCoord, Boolean> hasHighway, Orientation orientation, ChunkCoord cp, CallbackInfoReturnable<Integer> cir) {
    if (!LostCitySeeds.applies(provider)) return;
    Integer level = cache.get(cp);
    if (level == null) {
      level = LostCitySeeds.highwayLevel(provider, profile, orientation, cp);
      cache.put(cp, level);
    }
    cir.setReturnValue(level);
  }
}
