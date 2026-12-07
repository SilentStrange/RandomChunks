package com.dreu.randomchunks;

import com.dreu.randomchunks.world.IsolatedCarver;
import com.dreu.randomchunks.world.RandomChunksWorldType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = RandomChunks.MODID, name = RandomChunks.NAME, version = RandomChunks.VERSION, acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*")
public class RandomChunks {
  public static final String MODID = "randomchunks";
  public static final String NAME = "Random Chunks";
  public static final String VERSION = "1.3.3";
  public static final Logger LOGGER = LogManager.getLogger(NAME);

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    new RandomChunksWorldType();
    MinecraftForge.TERRAIN_GEN_BUS.register(IsolatedCarver.class);
  }
}
