package com.dreu.randomchunks.mixin.lostcities;

import com.dreu.randomchunks.util.LostCitySeeds;
import mcjty.lostcities.dimensions.world.LostCityChunkGenerator;
import mcjty.lostcities.dimensions.world.lost.DamageArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(value = DamageArea.class, remap = false)
public abstract class DamageAreaMixin {
  @Redirect(
      method = "<init>",
      at = @At(
          value = "FIELD",
          target = "Lmcjty/lostcities/dimensions/world/LostCityChunkGenerator;seed:J",
          opcode = 180
      ),
      remap = false
  )
  private long ownWorldExplosions(LostCityChunkGenerator provider) {
    return LostCitySeeds.damageSeed(provider);
  }
}
