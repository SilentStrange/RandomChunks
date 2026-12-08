package com.dreu.randomchunks.world;

import com.dreu.randomchunks.config.WorldSettings;
import com.dreu.randomchunks.util.ChunkSeeds;
import com.dreu.randomchunks.util.Reflect;
import com.dreu.randomchunks.util.Scoped;
import net.minecraft.init.Biomes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.common.BiomeDictionary;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RandomChunksBiomeProvider extends BiomeProvider {
  private static final Field GEN_BIOMES = Reflect.field(BiomeProvider.class, "genBiomes", "field_76944_d");
  private static final Field BIOME_INDEX = Reflect.field(BiomeProvider.class, "biomeIndexLayer", "field_76945_e");

  public final Scoped<Long> generating = new Scoped<>();

  private final long worldSeed;
  private final WorldSettings settings;
  private final SeedInfo template;
  private final GenLayer quarterLayer;
  private final GenLayer blockLayer;
  private final Map<Long, byte[]> quarterCache = cache(2048);
  private final Map<Long, byte[]> blockCache = cache(1024);
  private final Map<Long, Selected> seedCache = cache(2048);
  private final Map<Long, byte[]> originalCache = cache(128);
  private final Map<ViableKey, Boolean> viableCache = cache(1024);
  private final byte[] oceanById = new byte[256];

  public RandomChunksBiomeProvider(WorldInfo info, WorldSettings settings) {
    super(info);
    this.settings = settings;
    worldSeed = info.getSeed();
    template = new SeedInfo(info);
    BiomeProvider worker = new BiomeProvider(template);
    quarterLayer = (GenLayer) Reflect.get(GEN_BIOMES, worker);
    blockLayer = (GenLayer) Reflect.get(BIOME_INDEX, worker);
  }

  private static <K, V> Map<K, V> cache(int maxSize) {
    return new LinkedHashMap<K, V>(16, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return size() > maxSize;
      }
    };
  }

  public WorldSettings settings() {
    return settings;
  }

  public long chunkSeed(int chunkX, int chunkZ) {
    if (!settings.matchLandAndOcean) return ChunkSeeds.derive(worldSeed, chunkX, chunkZ);
    return selected(chunkX, chunkZ).seed;
  }

  private Selected selected(int chunkX, int chunkZ) {
    long key = ChunkPos.asLong(chunkX, chunkZ);
    Selected selected = seedCache.get(key);
    if (selected == null) {
      selected = selectSeed(chunkX, chunkZ);
      seedCache.put(key, selected);
    }
    return selected;
  }

  private Selected selectSeed(int chunkX, int chunkZ) {
    long base = ChunkSeeds.derive(worldSeed, chunkX, chunkZ);
    int original = originalOceanCells(chunkX, chunkZ);
    boolean wantOcean = original >= 8;
    Selected best = null;
    int bestDiff = Integer.MAX_VALUE;
    for (int i = 0; i < settings.landOceanAttempts; i++) {
      long candidate = ChunkSeeds.attempt(base, i);
      int[] ids = layer(quarterLayer, candidate, chunkX << 2, chunkZ << 2, 4, 4);
      int cells = oceanCells(ids, 0, 4);
      boolean match = cells >= 8 == wantOcean;
      int diff = Math.abs(cells - original);
      if (match || diff < bestDiff) {
        best = new Selected(candidate, toIds(ids, 16));
        bestDiff = diff;
        if (match) break;
      }
    }
    return best;
  }

  private int[] layer(GenLayer layer, long seed, int x, int z, int width, int height) {
    applySeed(seed);
    IntCache.resetIntCache();
    return Arrays.copyOf(layer.getInts(x, z, width, height), width * height);
  }

  private int oceanCells(int[] ids, int offset, int width) {
    int count = 0;
    for (int row = 0; row < 4; row++)
      for (int col = 0; col < 4; col++)
        if (isOcean(ids[offset + row * width + col])) count++;
    return count;
  }

  private byte[] computeOriginalRegion(int regionX, int regionZ) {
    int[] ids = layer(quarterLayer, worldSeed, regionX << 5, regionZ << 5, 32, 32);
    byte[] counts = new byte[64];
    for (int i = 0; i < 64; i++)
      counts[i] = (byte) oceanCells(ids, (i >> 3) * 4 * 32 + (i & 7) * 4, 32);
    return counts;
  }

  public boolean isOcean(int biomeId) {
    int id = biomeId & 255;
    byte known = oceanById[id];
    if (known == 0) {
      Biome biome = Biome.getBiome(id);
      boolean ocean = biome != null && (BiomeDictionary.hasType(biome, BiomeDictionary.Type.OCEAN) || biome.getBaseHeight() <= -0.8F);
      known = ocean ? (byte) 1 : (byte) 2;
      oceanById[id] = known;
    }
    return known == 1;
  }

  public int originalOceanCells(int chunkX, int chunkZ) {
    if (!settings.matchLandAndOcean) return originalOceanCellsDirect(chunkX, chunkZ);
    long key = ChunkPos.asLong(chunkX >> 3, chunkZ >> 3);
    byte[] counts = originalCache.get(key);
    if (counts == null) {
      counts = computeOriginalRegion(chunkX >> 3, chunkZ >> 3);
      originalCache.put(key, counts);
    }
    return counts[(chunkZ & 7) << 3 | (chunkX & 7)];
  }

  public int originalOceanCellsDirect(int chunkX, int chunkZ) {
    return oceanCells(layer(quarterLayer, worldSeed, chunkX << 2, chunkZ << 2, 4, 4), 0, 4);
  }

  public BiomeProvider createReferenceProvider(int chunkX, int chunkZ) {
    template.seed = chunkSeed(chunkX, chunkZ);
    return new BiomeProvider(template);
  }

  private void applySeed(long seed) {
    quarterLayer.initWorldGenSeed(seed);
    blockLayer.initWorldGenSeed(seed);
  }

  private byte[] computeChunk(int chunkX, int chunkZ, boolean quarter) {
    int shift = quarter ? 2 : 4;
    return toIds(layer(quarter ? quarterLayer : blockLayer, chunkSeed(chunkX, chunkZ), chunkX << shift, chunkZ << shift, 1 << shift, 1 << shift), 1 << shift * 2);
  }

  private byte[] quarterBiomeIds(int chunkX, int chunkZ) {
    if (settings.matchLandAndOcean) return selected(chunkX, chunkZ).quarter;
    long key = ChunkPos.asLong(chunkX, chunkZ);
    byte[] ids = quarterCache.get(key);
    if (ids == null) {
      ids = computeChunk(chunkX, chunkZ, true);
      quarterCache.put(key, ids);
    }
    return ids;
  }

  private byte[] blockBiomeIds(int chunkX, int chunkZ) {
    long key = ChunkPos.asLong(chunkX, chunkZ);
    byte[] ids = blockCache.get(key);
    if (ids == null) {
      ids = computeChunk(chunkX, chunkZ, false);
      blockCache.put(key, ids);
    }
    return ids;
  }

  public Biome[] quarterBiomes(int chunkX, int chunkZ) {
    return toBiomes(quarterBiomeIds(chunkX, chunkZ));
  }

  public Biome[] chunkBiomes(int chunkX, int chunkZ) {
    return toBiomes(blockBiomeIds(chunkX, chunkZ));
  }

  @Override
  public Biome getBiome(BlockPos pos, Biome defaultBiome) {
    return biome(blockBiomeIds(pos.getX() >> 4, pos.getZ() >> 4)[(pos.getZ() & 15) << 4 | (pos.getX() & 15)]);
  }

  @Override
  public Biome[] getBiomesForGeneration(Biome[] biomes, int x, int z, int width, int height) {
    Long chunk = settings.allowChunkSmoothing ? null : generating.get();
    return chunk == null ? tiled(biomes, x, z, width, height, true) : chunkArea(biomes, x, z, width, height, (int) (long) chunk, (int) (chunk >> 32));
  }

  private Biome[] chunkArea(Biome[] biomes, int x, int z, int width, int height, int chunkX, int chunkZ) {
    if (settings.allowChunkSmoothing) return tiled(biomes, x, z, width, height, true);
    if (biomes == null || biomes.length < width * height) biomes = new Biome[width * height];
    byte[] ids = toIds(layer(quarterLayer, chunkSeed(chunkX, chunkZ), x, z, width, height), width * height);
    for (int i = 0; i < ids.length; i++)
      biomes[i] = biome(ids[i]);
    return biomes;
  }

  @Override
  public Biome[] getBiomes(@Nullable Biome[] list, int x, int z, int width, int length, boolean cacheFlag) {
    return tiled(list, x, z, width, length, false);
  }

  private Biome[] tiled(Biome[] biomes, int x, int z, int width, int height, boolean quarter) {
    if (biomes == null || biomes.length < width * height) biomes = new Biome[width * height];
    int shift = quarter ? 2 : 4, size = 1 << shift;
    for (int cz = z >> shift; cz <= (z + height - 1) >> shift; cz++) {
      int z0 = Math.max(z, cz << shift), z1 = Math.min(z + height, (cz + 1) << shift);
      for (int cx = x >> shift; cx <= (x + width - 1) >> shift; cx++) {
        int x0 = Math.max(x, cx << shift), x1 = Math.min(x + width, (cx + 1) << shift);
        byte[] part = quarter ? quarterBiomeIds(cx, cz) : blockBiomeIds(cx, cz);
        for (int row = z0; row < z1; row++)
          for (int column = x0; column < x1; column++)
            biomes[(row - z) * width + column - x] = biome(part[(row - (cz << shift)) * size + column - (cx << shift)]);
      }
    }
    return biomes;
  }

  @Override
  public boolean areBiomesViable(int x, int z, int radius, List<Biome> allowed) {
    if (radius == 0)
      return allowed.contains(biome(quarterBiomeIds(x >> 4, z >> 4)[((z >> 2) & 3) << 2 | ((x >> 2) & 3)]));
    ViableKey key = new ViableKey(x, z, radius, allowed);
    Boolean viable = viableCache.get(key);
    if (viable == null) {
      viable = computeViable(x, z, radius, allowed);
      viableCache.put(key, viable);
    }
    return viable;
  }

  private boolean computeViable(int x, int z, int radius, List<Biome> allowed) {
    int minX = x - radius >> 2, minZ = z - radius >> 2;
    int width = (x + radius >> 2) - minX + 1, height = (z + radius >> 2) - minZ + 1;
    for (int id : layer(quarterLayer, chunkSeed(x >> 4, z >> 4), minX, minZ, width, height))
      if (!allowed.contains(Biome.getBiome(id))) return false;
    return true;
  }

  @Nullable
  @Override
  public BlockPos findBiomePosition(int x, int z, int range, List<Biome> biomes, Random random) {
    int minX = x - range >> 2, minZ = z - range >> 2;
    int width = (x + range >> 2) - minX + 1, height = (z + range >> 2) - minZ + 1;
    int[] ids = layer(quarterLayer, chunkSeed(x >> 4, z >> 4), minX, minZ, width, height);
    BlockPos found = null;
    int matches = 0;
    for (int i = 0; i < width * height; i++) {
      if (biomes.contains(Biome.getBiome(ids[i])) && (found == null || random.nextInt(matches + 1) == 0)) {
        found = new BlockPos(minX + i % width << 2, 0, minZ + i / width << 2);
        ++matches;
      }
    }
    return found;
  }

  private static byte[] toIds(int[] layerIds, int count) {
    byte[] ids = new byte[count];
    for (int i = 0; i < count; i++)
      ids[i] = (byte) Biome.getIdForBiome(Biome.getBiome(layerIds[i], Biomes.DEFAULT));
    return ids;
  }

  private static Biome biome(byte id) {
    return Biome.getBiome(id & 255);
  }

  private static Biome[] toBiomes(byte[] ids) {
    Biome[] biomes = new Biome[ids.length];
    for (int i = 0; i < ids.length; i++)
      biomes[i] = biome(ids[i]);
    return biomes;
  }

  private static class Selected {
    final long seed;
    final byte[] quarter;

    Selected(long seed, byte[] quarter) {
      this.seed = seed;
      this.quarter = quarter;
    }
  }

  private static class ViableKey {
    final int x, z, radius;
    final List<Biome> allowed;

    ViableKey(int x, int z, int radius, List<Biome> allowed) {
      this.x = x;
      this.z = z;
      this.radius = radius;
      this.allowed = allowed;
    }

    @Override
    public boolean equals(Object o) {
      if (!(o instanceof ViableKey)) return false;
      ViableKey other = (ViableKey) o;
      return other.x == x && other.z == z && other.radius == radius && other.allowed == allowed;
    }

    @Override
    public int hashCode() {
      return ((x * 31 + z) * 31 + radius) * 31 + System.identityHashCode(allowed);
    }
  }

  private static class SeedInfo extends WorldInfo {
    long seed;

    SeedInfo(WorldInfo base) {
      super(base);
      seed = base.getSeed();
    }

    @Override
    public long getSeed() {
      return seed;
    }
  }

  @Nullable
  public static RandomChunksBiomeProvider of(World world) {
    BiomeProvider provider = world.getBiomeProvider();
    if (provider instanceof RandomChunksBiomeProvider) return (RandomChunksBiomeProvider) provider;
    for (Field field : Reflect.instanceFields(provider.getClass())) {
      Object value = BiomeProvider.class.isAssignableFrom(field.getType()) ? Reflect.get(field, provider) : null;
      if (value instanceof RandomChunksBiomeProvider) return (RandomChunksBiomeProvider) value;
    }
    return null;
  }
}
