package com.dreu.randomchunks.world;

import com.dreu.randomchunks.util.ChunkSeeds;
import com.dreu.randomchunks.util.Reflect;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.storage.DerivedWorldInfo;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public class IsolatedCarver extends MapGenBase {
  private static final Field SEED = Reflect.field(WorldInfo.class, "randomSeed", "field_76100_a");
  private static final Field DELEGATE = Reflect.field(DerivedWorldInfo.class, "delegate", "field_76115_a");

  public final MapGenBase carver;
  private final List<Field> fields = new ArrayList<>();
  private final List<Object> owners = new ArrayList<>();
  private final List<Integer> offsets = new ArrayList<>();
  private boolean scanned;

  public IsolatedCarver(MapGenBase carver) {
    this.carver = carver;
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void onInitMapGen(InitMapGenEvent event) {
    InitMapGenEvent.EventType type = event.getType();
    if (type == InitMapGenEvent.EventType.CAVE || type == InitMapGenEvent.EventType.RAVINE || type == InitMapGenEvent.EventType.NETHER_CAVE)
      event.setNewGen(new IsolatedCarver(event.getNewGen()));
  }

  @Override
  public void generate(World world, int x, int z, ChunkPrimer primer) {
    if (!RandomChunksWorldType.appliesTo(world)) {
      carver.generate(world, x, z, primer);
      return;
    }
    WorldInfo info = world.getWorldInfo();
    if (info instanceof DerivedWorldInfo) info = (WorldInfo) Reflect.get(DELEGATE, info);
    long worldSeed = (Long) Reflect.get(SEED, info), seed = ChunkSeeds.of(world, x, z);
    if (!scanned) {
      carver.generate(world, x, z, new ChunkPrimer());
      scan(carver, worldSeed, Reflect.packagePrefix(carver.getClass()), new IdentityHashMap<>());
      scanned = true;
    }
    for (int i = 0; i < fields.size(); i++)
      Reflect.set(fields.get(i), owners.get(i), fields.get(i).getType() == int.class ? (Object) ((int) seed + offsets.get(i)) : (Object) (seed + offsets.get(i)));
    Reflect.set(SEED, info, seed);
    try {
      carver.generate(world, x, z, primer);
    } finally {
      Reflect.set(SEED, info, worldSeed);
    }
  }

  private void scan(Object owner, long seed, String prefix, Map<Object, Boolean> visited) {
    if (owner == null || visited.put(owner, true) != null) return;
    if (owner instanceof Iterable) {
      for (Object value : (Iterable<?>) owner)
        scan(value, seed, prefix, visited);
      return;
    }
    if (owner instanceof Object[]) {
      for (Object value : (Object[]) owner)
        scan(value, seed, prefix, visited);
      return;
    }
    if (owner != carver && !owner.getClass().getName().startsWith(prefix)) return;
    for (Field field : Reflect.instanceFields(owner.getClass())) {
      Object value = Reflect.get(field, owner);
      if (!field.getName().toLowerCase().contains("seed") || (field.getType() != int.class && field.getType() != long.class)) {
        if (!field.getType().isPrimitive()) scan(value, seed, prefix, visited);
        continue;
      }
      long offset = field.getType() == int.class ? (Integer) value - (int) seed : (Long) value - seed;
      if (field.getType() == long.class ? offset != 0 : Math.abs(offset) > 65536) continue;
      fields.add(field);
      owners.add(owner);
      offsets.add((int) offset);
    }
  }
}
