package com.dreu.randomchunks.events;

import com.dreu.randomchunks.world.DimensionNoise;
import com.dreu.randomchunks.world.RandomChunksWorldType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import static com.dreu.randomchunks.RandomChunks.LOGGER;
import static com.dreu.randomchunks.RandomChunks.MODID;

@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = MODID)
public class ForgeEvents {
  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void onWorldLoad(WorldEvent.Load event) {
    World world = event.getWorld();
    if (world.isRemote || !(world instanceof WorldServer) || !RandomChunksWorldType.isRandomChunks(world)) return;
    int dimension = world.provider.getDimension();
    if (!RandomChunksWorldType.appliesTo(world)) return;
    IChunkGenerator current = ((WorldServer) world).getChunkProvider().chunkGenerator;
    if (current == null || DimensionNoise.isRegistered(current)) return;
    int found = DimensionNoise.register(world, current);
    if (found > 0) LOGGER.info("Random Chunks applied to dimension {} ({}, {} noise generators)", dimension, current.getClass().getName(), found);
    else LOGGER.warn("Random Chunks can not be applied to dimension {}: no terrain noise found in {}", dimension, current.getClass().getName());
  }

  @SubscribeEvent
  public static void onWorldUnload(WorldEvent.Unload event) {
    World world = event.getWorld();
    if (!world.isRemote && world instanceof WorldServer) DimensionNoise.unregister(((WorldServer) world).getChunkProvider().chunkGenerator);
  }

  @SubscribeEvent
  public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
    if (MODID.equals(event.getModID())) ConfigManager.sync(MODID, Config.Type.INSTANCE);
  }
}
