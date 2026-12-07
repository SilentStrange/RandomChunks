package com.dreu.randomchunks.coremod;

import net.minecraftforge.fml.common.ModClassLoader;
import net.minecraftforge.fml.common.ModContainer;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.dreu.randomchunks.coremod.RandomChunksPlugin.LOGGER;

public class LateModuleLoader {
  private static boolean registered;

  public static void register(List<ModContainer> mods, ModClassLoader classLoader) {
    if (registered) return;
    registered = true;
    Set<String> installed = new HashSet<>();
    for (ModContainer mod : mods)
      installed.add(mod.getModId());

    List<String> configs = new ArrayList<>();
    for (FixModule module : FixModule.values()) {
      if (!installed.contains(module.modId)) continue;
      LOGGER.info("Random Chunks Late Loading: {}", module.id);
      configs.add(module.mixinConfig);
    }
    if (configs.isEmpty()) return;

    for (ModContainer mod : mods) {
      try {
        classLoader.addFile(mod.getSource());
      } catch (Exception e) {
        throw new RuntimeException("Could not add " + mod.getSource() + " to the class path", e);
      }
    }
    for (String config : configs)
      Mixins.addConfiguration(config);
    prepareConfigs();
  }

  private static void prepareConfigs() {
    try {
      Field transformerField = Class.forName("org.spongepowered.asm.mixin.transformer.Proxy").getDeclaredField("transformer");
      transformerField.setAccessible(true);
      Object transformer = transformerField.get(null);
      Field processorField = Class.forName("org.spongepowered.asm.mixin.transformer.MixinTransformer").getDeclaredField("processor");
      processorField.setAccessible(true);
      Object processor = processorField.get(transformer);
      Class<?> processorClass = Class.forName("org.spongepowered.asm.mixin.transformer.MixinProcessor");
      MixinEnvironment environment = MixinEnvironment.getCurrentEnvironment();

      Method select = processorClass.getDeclaredMethod("selectConfigs", MixinEnvironment.class);
      select.setAccessible(true);
      select.invoke(processor, environment);
      try {
        Class<?> extensionsClass = Class.forName("org.spongepowered.asm.mixin.transformer.ext.Extensions");
        Field extensionsField = processorClass.getDeclaredField("extensions");
        extensionsField.setAccessible(true);
        Method prepare = processorClass.getDeclaredMethod("prepareConfigs", MixinEnvironment.class, extensionsClass);
        prepare.setAccessible(true);
        prepare.invoke(processor, environment, extensionsField.get(processor));
      } catch (NoSuchMethodException e) {
        Method prepare = processorClass.getDeclaredMethod("prepareConfigs", MixinEnvironment.class);
        prepare.setAccessible(true);
        prepare.invoke(processor, environment);
      }
    } catch (Exception e) {
      throw new RuntimeException("Random Chunks could not register its mixins", e);
    }
  }
}
