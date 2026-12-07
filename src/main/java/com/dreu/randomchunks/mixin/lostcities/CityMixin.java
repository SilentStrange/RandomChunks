package com.dreu.randomchunks.mixin.lostcities;

import com.dreu.randomchunks.util.LostCitySeeds;
import mcjty.lostcities.dimensions.world.LostCityChunkGenerator;
import mcjty.lostcities.dimensions.world.lost.City;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Map;

@SuppressWarnings("unused")
@Mixin(value = City.class, remap = false)
public abstract class CityMixin {
  @Redirect(
      method = {"isCityCenter", "getCityRadius", "getCityStyleForCityCenter", "getCityStyle"},
      at = @At(
          value = "FIELD",
          target = "Lmcjty/lostcities/dimensions/world/LostCityChunkGenerator;seed:J",
          opcode = 180
      ),
      remap = false
  )
  private static long ownWorldSeed(LostCityChunkGenerator provider) {
    return LostCitySeeds.seed(provider);
  }

  @Redirect(
      method = "getCityFactor",
      at = @At(
          value = "INVOKE",
          target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"
      ),
      remap = false
  )
  private static Object noCityBlockers(Map<String, Float> factors, Object biome) {
    Float factor = factors.get(biome);
    return factor != null && factor <= 0 && LostCitySeeds.lensed() ? null : factor;
  }
}
