package com.dreu.randomchunks.mixin.world;

import com.dreu.randomchunks.world.DimensionNoise;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.IChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@SuppressWarnings("unused")
@Mixin(value = ChunkProviderServer.class, remap = false)
public abstract class ChunkProviderServerMixin {
  @Redirect(
      method = "func_186025_d",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraft/world/gen/IChunkGenerator;func_185932_a(II)Lnet/minecraft/world/chunk/Chunk;"
      ),
      remap = false
  )
  private Chunk onGenerateChunk(IChunkGenerator generator, int x, int z) {
    return DimensionNoise.generateChunk(generator, x, z);
  }
}
