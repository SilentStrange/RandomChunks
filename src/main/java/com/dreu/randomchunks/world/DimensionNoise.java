package com.dreu.randomchunks.world;

import com.dreu.randomchunks.util.ChunkSeeds;
import com.dreu.randomchunks.util.Reflect;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.IChunkGenerator;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class DimensionNoise {
  private static final int MAX_DEPTH = 3;
  private static final Map<Object, DimensionNoise> active = new IdentityHashMap<>();

  private final List<Object> owners = new ArrayList<>();
  private final List<Field> fields = new ArrayList<>();
  private final List<Integer> slotIndex = new ArrayList<>();
  private final List<Object> originals = new ArrayList<>();
  private final World world;
  private final RandomChunksBiomeProvider biomes;
  private final ArrayDeque<Frame> frames = new ArrayDeque<>();

  private DimensionNoise(World world, Object generator) {
    scan(generator, Reflect.packagePrefix(generator.getClass()), 0, new IdentityHashMap<>(), new IdentityHashMap<>());
    this.world = world;
    biomes = RandomChunksBiomeProvider.of(world);
  }

  public static int register(World world, IChunkGenerator generator) {
    DimensionNoise noise = new DimensionNoise(world, generator);
    if (noise.originals.isEmpty()) return 0;
    active.put(generator, noise);
    return noise.originals.size();
  }

  public static void unregister(IChunkGenerator generator) {
    active.remove(generator);
  }

  public static boolean isRegistered(Object generator) {
    return active.containsKey(generator);
  }

  public static Chunk generateChunk(IChunkGenerator generator, int x, int z) {
    DimensionNoise noise = active.get(generator);
    if (noise == null) return generator.generateChunk(x, z);
    int depth = noise.enter(x, z);
    try {
      return generator.generateChunk(x, z);
    } finally {
      noise.exitTo(depth);
    }
  }

  public static void push(Object generator, int x, int z) {
    DimensionNoise noise = active.get(generator);
    if (noise != null) noise.enter(x, z);
  }

  public static void pop(Object generator) {
    DimensionNoise noise = active.get(generator);
    if (noise != null && !noise.frames.isEmpty()) noise.exitTo(noise.frames.size() - 1);
  }

  private int enter(int x, int z) {
    int depth = frames.size();
    Object[] current = new Object[fields.size()];
    for (int i = 0; i < current.length; i++)
      current[i] = Reflect.get(fields.get(i), owners.get(i));
    frames.push(new Frame(current, biomes == null ? null : biomes.generating.swap(ChunkPos.asLong(x, z))));
    write(values(create(new Random(ChunkSeeds.of(world, x, z)))));
    return depth;
  }

  private void exitTo(int depth) {
    Frame restore = null;
    while (frames.size() > depth) {
      restore = frames.pop();
      if (biomes != null) biomes.generating.swap(restore.context);
    }
    if (restore != null) write(restore.values);
  }

  private void write(Object[] values) {
    for (int i = 0; i < values.length; i++)
      Reflect.set(fields.get(i), owners.get(i), values[i]);
  }

  private Object[] create(Random random) {
    Object[] created = new Object[originals.size()];
    for (int i = 0; i < created.length; i++)
      created[i] = NoiseSet.copy(originals.get(i), random);
    return created;
  }

  private Object[] values(Object[] created) {
    Object[] values = new Object[fields.size()];
    for (int i = 0; i < values.length; i++)
      values[i] = created[slotIndex.get(i)];
    return values;
  }

  private void scan(Object owner, String prefix, int depth, Map<Object, Integer> found, Map<Object, Boolean> visited) {
    if (visited.put(owner, true) != null) return;
    for (Field field : Reflect.instanceFields(owner.getClass())) {
      if (field.getType().isPrimitive()) continue;
      Object value = Reflect.get(field, owner);
      if (value == null) continue;
      if (NoiseSet.isNoise(value)) {
        Integer slot = found.get(value);
        if (slot == null) {
          slot = originals.size();
          found.put(value, slot);
          originals.add(value);
        }
        owners.add(owner);
        fields.add(field);
        slotIndex.add(slot);
      } else if (value instanceof IChunkGenerator) {
        scan(value, Reflect.packagePrefix(value.getClass()), 0, found, visited);
      } else if (depth < MAX_DEPTH && !value.getClass().isArray() && value.getClass().getName().startsWith(prefix)) {
        scan(value, prefix, depth + 1, found, visited);
      }
    }
  }

  private static class Frame {
    final Object[] values;
    final Long context;

    Frame(Object[] values, Long context) {
      this.values = values;
      this.context = context;
    }
  }
}
