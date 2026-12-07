package com.dreu.randomchunks.mixin.lostcities;

import com.dreu.randomchunks.util.LostCitySeeds;
import mcjty.lostcities.config.LostCityProfile;
import mcjty.lostcities.dimensions.world.LostCityChunkGenerator;
import mcjty.lostcities.dimensions.world.lost.BuildingInfo;
import mcjty.lostcities.dimensions.world.lost.DamageArea;
import mcjty.lostcities.dimensions.world.lost.Railway;
import mcjty.lostcities.dimensions.world.lost.cityassets.CityStyle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

@SuppressWarnings("unused")
@Mixin(value = BuildingInfo.class, remap = false)
public abstract class BuildingInfoMixin {
  private static LostCityChunkGenerator seedProvider;

  @Shadow
  @Final
  public LostCityChunkGenerator provider;
  @Shadow
  @Final
  public int chunkX;
  @Shadow
  @Final
  public int chunkZ;
  @Shadow
  private DamageArea damageArea;

  @Redirect(
      method = "getChunkCharacteristics",
      at = @At(
          value = "FIELD",
          target = "Lmcjty/lostcities/dimensions/world/LostCityChunkGenerator;seed:J",
          opcode = 180
      ),
      remap = false
  )
  private static long rememberProvider(LostCityChunkGenerator provider) {
    seedProvider = provider;
    return provider.seed;
  }

  @Redirect(
      method = "getChunkCharacteristics",
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/BuildingInfo;getBuildingRandom(IIJ)Ljava/util/Random;"
      ),
      remap = false
  )
  private static Random characteristicsRandom(int chunkX, int chunkZ, long seed) {
    LostCityChunkGenerator provider = seedProvider;
    seedProvider = null;
    return LostCitySeeds.buildingRandom(provider, chunkX, chunkZ, seed);
  }

  @Redirect(
      method = "<init>",
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/BuildingInfo;getBuildingRandom(IIJ)Ljava/util/Random;"
      ),
      remap = false
  )
  private Random buildingRandom(int chunkX, int chunkZ, long seed) {
    return LostCitySeeds.buildingRandom(provider, chunkX, chunkZ, seed);
  }

  @Redirect(
      method = "isCityRaw",
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/City;getCityFactor(IILmcjty/lostcities/dimensions/world/LostCityChunkGenerator;Lmcjty/lostcities/config/LostCityProfile;)F"
      ),
      remap = false
  )
  private static float ownCityArea(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    return LostCitySeeds.cityFactor(chunkX, chunkZ, provider, profile);
  }

  @Redirect(
      method = "<init>",
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/City;getCityFactor(IILmcjty/lostcities/dimensions/world/LostCityChunkGenerator;Lmcjty/lostcities/config/LostCityProfile;)F"
      ),
      remap = false
  )
  private float ownBuildingHeight(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    return LostCitySeeds.cityFactor(chunkX, chunkZ, provider, profile);
  }

  @Redirect(
      method = "getChunkCharacteristics",
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/City;getCityStyle(IILmcjty/lostcities/dimensions/world/LostCityChunkGenerator;Lmcjty/lostcities/config/LostCityProfile;)Lmcjty/lostcities/dimensions/world/lost/cityassets/CityStyle;"
      ),
      remap = false
  )
  private static CityStyle ownCityStyle(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    return LostCitySeeds.cityStyle(chunkX, chunkZ, provider, profile);
  }

  @Inject(
      method = "getDamageArea",
      at = @At("HEAD"),
      remap = false
  )
  private void ownDamage(CallbackInfoReturnable<DamageArea> cir) {
    if (damageArea == null) LostCitySeeds.prepareDamage(provider, chunkX, chunkZ);
  }

  @Redirect(
      method = {"checkBuildingPossibility", "hasRailway"},
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/Railway;getRailChunkType(IILmcjty/lostcities/dimensions/world/LostCityChunkGenerator;Lmcjty/lostcities/config/LostCityProfile;)Lmcjty/lostcities/dimensions/world/lost/Railway$RailChunkInfo;"
      ),
      remap = false
  )
  private static Railway.RailChunkInfo ownRail(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    return LostCitySeeds.rail(chunkX, chunkZ, provider, profile);
  }

  @Redirect(
      method = "getRailInfo",
      at = @At(
          value = "INVOKE",
          target = "Lmcjty/lostcities/dimensions/world/lost/Railway;getRailChunkType(IILmcjty/lostcities/dimensions/world/LostCityChunkGenerator;Lmcjty/lostcities/config/LostCityProfile;)Lmcjty/lostcities/dimensions/world/lost/Railway$RailChunkInfo;"
      ),
      remap = false
  )
  private Railway.RailChunkInfo ownRailInfo(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    return LostCitySeeds.rail(chunkX, chunkZ, provider, profile);
  }
}
