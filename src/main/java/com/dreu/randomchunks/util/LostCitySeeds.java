package com.dreu.randomchunks.util;

import com.dreu.randomchunks.world.RandomChunksWorldType;
import mcjty.lostcities.config.LostCityProfile;
import mcjty.lostcities.dimensions.world.LostCityChunkGenerator;
import mcjty.lostcities.dimensions.world.lost.BuildingInfo;
import mcjty.lostcities.dimensions.world.lost.City;
import mcjty.lostcities.dimensions.world.lost.CitySphere;
import mcjty.lostcities.dimensions.world.lost.Orientation;
import mcjty.lostcities.dimensions.world.lost.Railway;
import mcjty.lostcities.dimensions.world.lost.cityassets.CityStyle;
import mcjty.lostcities.varia.ChunkCoord;
import net.minecraft.world.gen.NoiseGeneratorPerlin;

import java.util.Random;
import java.util.function.Supplier;

public class LostCitySeeds {
  private static final int RAIL_PATTERN = 20;
  private static final int HIGHWAY_SCAN = 64;

  private static final Scoped<ProviderSeed> LENS = new Scoped<>();
  private static final Scoped<ProviderSeed> PENDING_DAMAGE = new Scoped<>();

  public static boolean applies(LostCityChunkGenerator provider) {
    return provider != null && RandomChunksWorldType.appliesTo(provider.worldObj);
  }

  private static long chunkSeed(LostCityChunkGenerator provider, int chunkX, int chunkZ) {
    return ChunkSeeds.of(provider.worldObj, chunkX, chunkZ);
  }

  public static boolean lensed() {
    return LENS.get() != null;
  }

  public static long seed(LostCityChunkGenerator provider) {
    return ProviderSeed.seed(LENS.get(), provider);
  }

  public static Random buildingRandom(LostCityChunkGenerator provider, int chunkX, int chunkZ, long seed) {
    if (provider != null && provider.seed == seed && applies(provider)) seed = chunkSeed(provider, chunkX, chunkZ);
    return BuildingInfo.getBuildingRandom(chunkX, chunkZ, seed);
  }

  public static float cityFactor(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    if (!applies(provider)) return City.getCityFactor(chunkX, chunkZ, provider, profile);
    return withLens(provider, chunkX, chunkZ, () -> City.getCityFactor(chunkX, chunkZ, provider, profile));
  }

  public static CityStyle cityStyle(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    if (!applies(provider)) return City.getCityStyle(chunkX, chunkZ, provider, profile);
    CityStyle own = withLens(provider, chunkX, chunkZ, () -> City.getCityStyle(chunkX, chunkZ, provider, profile));
    return own != null ? own : City.getCityStyle(chunkX, chunkZ, provider, profile);
  }

  private static <T> T withLens(LostCityChunkGenerator provider, int chunkX, int chunkZ, Supplier<T> call) {
    return LENS.with(new ProviderSeed(provider, chunkSeed(provider, chunkX, chunkZ)), call);
  }

  public static void prepareDamage(LostCityChunkGenerator provider, int chunkX, int chunkZ) {
    if (applies(provider)) PENDING_DAMAGE.swap(new ProviderSeed(provider, chunkSeed(provider, chunkX, chunkZ)));
  }

  public static long damageSeed(LostCityChunkGenerator provider) {
    ProviderSeed pending = PENDING_DAMAGE.get();
    if (pending != null && pending.provider == provider) PENDING_DAMAGE.take();
    return ProviderSeed.seed(pending, provider);
  }

  public static Railway.RailChunkInfo rail(int chunkX, int chunkZ, LostCityChunkGenerator provider, LostCityProfile profile) {
    if (!applies(provider)) return Railway.getRailChunkType(chunkX, chunkZ, provider, profile);
    long seed = ChunkSeeds.mix(chunkSeed(provider, chunkX, chunkZ));
    int offsetX = (int) Math.floorMod(seed, (long) RAIL_PATTERN);
    int offsetZ = (int) Math.floorMod(seed >>> 32, (long) RAIL_PATTERN);
    return Railway.getRailChunkType(chunkX + offsetX, chunkZ + offsetZ, provider, profile);
  }

  public static int highwayLevel(LostCityChunkGenerator provider, LostCityProfile profile, Orientation orientation, ChunkCoord cp) {
    int mask = profile.HIGHWAY_DISTANCE_MASK;
    if (mask <= 0 || (cp.getCoord(orientation.getOpposite()) & mask) != 0) return -1;
    if (provider.getProfile().isSpace() && CitySphere.intersectsWithCitySphere(cp.getChunkX(), cp.getChunkZ(), provider)) return -1;
    long seed = chunkSeed(provider, cp.getChunkX(), cp.getChunkZ());
    NoiseGeneratorPerlin perlin = new NoiseGeneratorPerlin(new Random(orientation == Orientation.X ? seed : seed ^ 879190747L), 4);
    if (!hasHighway(perlin, profile, orientation, cp)) return -1;
    ChunkCoord lower = cp;
    for (int i = 0; i < HIGHWAY_SCAN && hasHighway(perlin, profile, orientation, lower.lower(orientation)); i++)
      lower = lower.lower(orientation);
    ChunkCoord higher = cp;
    for (int i = 0; i < HIGHWAY_SCAN && hasHighway(perlin, profile, orientation, higher.higher(orientation)); i++)
      higher = higher.higher(orientation);
    if (higher.getCoord(orientation) - lower.getCoord(orientation) < 5) return -1;
    boolean lowerCity = BuildingInfo.isCityRaw(lower.getChunkX(), lower.getChunkZ(), provider, profile);
    boolean higherCity = BuildingInfo.isCityRaw(higher.getChunkX(), higher.getChunkZ(), provider, profile);
    if (profile.HIGHWAY_REQUIRES_TWO_CITIES ? !(lowerCity && higherCity) : !(lowerCity || higherCity)) return -1;
    int lowerLevel = BuildingInfo.getCityLevel(lower.getChunkX(), lower.getChunkZ(), provider);
    if (profile.HIGHWAY_LEVEL_FROM_CITIES_MODE == 0) return lowerLevel;
    int higherLevel = BuildingInfo.getCityLevel(higher.getChunkX(), higher.getChunkZ(), provider);
    switch (profile.HIGHWAY_LEVEL_FROM_CITIES_MODE) {
      case 1:
        return Math.min(lowerLevel, higherLevel);
      case 2:
        return Math.max(lowerLevel, higherLevel);
      case 3:
        return (lowerLevel + higherLevel) / 2;
      default:
        return -1;
    }
  }

  private static boolean hasHighway(NoiseGeneratorPerlin perlin, LostCityProfile profile, Orientation orientation, ChunkCoord cp) {
    double x = orientation == Orientation.X ? cp.getChunkX() / profile.HIGHWAY_MAINPERLIN_SCALE : cp.getChunkX() / profile.HIGHWAY_SECONDARYPERLIN_SCALE;
    double z = orientation == Orientation.X ? cp.getChunkZ() / profile.HIGHWAY_SECONDARYPERLIN_SCALE : cp.getChunkZ() / profile.HIGHWAY_MAINPERLIN_SCALE;
    return perlin.getValue(x, z) > profile.HIGHWAY_PERLIN_FACTOR;
  }

  private static class ProviderSeed {
    final LostCityChunkGenerator provider;
    final long seed;

    ProviderSeed(LostCityChunkGenerator provider, long seed) {
      this.provider = provider;
      this.seed = seed;
    }

    static long seed(ProviderSeed scoped, LostCityChunkGenerator provider) {
      return scoped != null && scoped.provider == provider ? scoped.seed : provider.seed;
    }
  }
}
