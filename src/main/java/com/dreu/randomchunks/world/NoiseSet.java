package com.dreu.randomchunks.world;

import com.dreu.randomchunks.util.Reflect;
import net.minecraft.world.gen.NoiseGeneratorImproved;
import net.minecraft.world.gen.NoiseGeneratorOctaves;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.NoiseGeneratorSimplex;

import java.lang.reflect.Field;
import java.util.Random;

public class NoiseSet {
  private static final Field OCTAVES = Reflect.field(NoiseGeneratorOctaves.class, "generatorCollection", "field_76307_a");
  private static final Field LEVELS = Reflect.field(NoiseGeneratorPerlin.class, "noiseLevels", "field_151603_a");

  public static boolean isNoise(Object value) {
    Class<?> type = value.getClass();
    return type == NoiseGeneratorOctaves.class || type == NoiseGeneratorPerlin.class || type == NoiseGeneratorSimplex.class || type == NoiseGeneratorImproved.class;
  }

  public static Object copy(Object original, Random random) {
    Class<?> type = original.getClass();
    if (type == NoiseGeneratorOctaves.class) return new NoiseGeneratorOctaves(random, ((Object[]) Reflect.get(OCTAVES, original)).length);
    if (type == NoiseGeneratorPerlin.class) return new NoiseGeneratorPerlin(random, ((Object[]) Reflect.get(LEVELS, original)).length);
    if (type == NoiseGeneratorSimplex.class) return new NoiseGeneratorSimplex(random);
    return new NoiseGeneratorImproved(random);
  }
}
