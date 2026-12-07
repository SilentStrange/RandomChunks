package com.dreu.randomchunks.util;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class Reflect {
  public static Field field(Class<?> owner, String mcpName, String srgName) {
    for (String name : new String[]{srgName, mcpName}) {
      try {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        return field;
      } catch (NoSuchFieldException ignored) {}
    }
    throw new IllegalStateException("Random Chunks: missing field " + owner.getName() + "." + mcpName + " / " + srgName + ". Another mod may have changed this class.");
  }

  public static List<Field> instanceFields(Class<?> type) {
    List<Field> result = new ArrayList<>();
    for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
      Field[] declared = c.getDeclaredFields();
      Arrays.sort(declared, Comparator.comparing(Field::getName));
      for (Field field : declared) {
        if (Modifier.isStatic(field.getModifiers())) continue;
        field.setAccessible(true);
        result.add(field);
      }
    }
    return result;
  }

  public static String packagePrefix(Class<?> type) {
    String name = type.getName();
    if (name.startsWith("net.minecraft.")) return "\0";
    int first = name.indexOf('.');
    int second = first < 0 ? -1 : name.indexOf('.', first + 1);
    return second < 0 ? name.substring(0, name.lastIndexOf('.') + 1) : name.substring(0, second + 1);
  }

  public static Object get(Field field, Object target) {
    try {
      return field.get(target);
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
  }

  public static void set(Field field, Object target, Object value) {
    try {
      field.set(target, value);
    } catch (IllegalAccessException e) {
      throw new IllegalStateException(e);
    }
  }
}
