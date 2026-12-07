package com.dreu.randomchunks.mixin.lostcities;

import com.dreu.randomchunks.world.RandomChunksBiomeProvider;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.storage.WorldInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(targets = "mcjty.lostcities.dimensions.world.LostWorldProvider", remap = false)
public abstract class LostWorldProviderMixin extends WorldProvider {
  @Redirect(
      method = "func_76572_b",
      at = @At(
          value = "NEW",
          target = "(Lnet/minecraft/world/storage/WorldInfo;)Lnet/minecraft/world/biome/BiomeProvider;"
      ),
      remap = false
  )
  private BiomeProvider randomChunksBiomes(WorldInfo info) {
    return biomeProvider instanceof RandomChunksBiomeProvider ? biomeProvider : new BiomeProvider(info);
  }
}
