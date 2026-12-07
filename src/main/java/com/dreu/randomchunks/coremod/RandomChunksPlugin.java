package com.dreu.randomchunks.coremod;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

import javax.annotation.Nullable;
import java.util.Map;

@IFMLLoadingPlugin.Name("RandomChunks")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(1001)
public class RandomChunksPlugin implements IFMLLoadingPlugin {
  public static final Logger LOGGER = LogManager.getLogger("Random Chunks");

  public RandomChunksPlugin() {
    MixinBootstrap.init();
    Mixins.addConfiguration("mixins.randomchunks.init.json");
    Mixins.addConfiguration("mixins.randomchunks.world.json");
  }

  @Override
  public String[] getASMTransformerClass() {
    return new String[0];
  }

  @Override
  public String getModContainerClass() {
    return null;
  }

  @Nullable
  @Override
  public String getSetupClass() {
    return null;
  }

  @Override
  public void injectData(Map<String, Object> data) {}

  @Override
  public String getAccessTransformerClass() {
    return null;
  }
}
