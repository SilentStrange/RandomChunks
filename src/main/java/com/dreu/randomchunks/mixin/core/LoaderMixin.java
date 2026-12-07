package com.dreu.randomchunks.mixin.core;

import com.dreu.randomchunks.coremod.LateModuleLoader;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModClassLoader;
import net.minecraftforge.fml.common.ModContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@SuppressWarnings("unused")
@Mixin(value = Loader.class, remap = false)
public abstract class LoaderMixin {
  @Shadow
  private List<ModContainer> mods;

  @Shadow
  private ModClassLoader modClassLoader;

  @Inject(
      method = "loadMods",
      at = @At(
          value = "INVOKE",
          target = "Lnet/minecraftforge/fml/common/LoadController;transition(Lnet/minecraftforge/fml/common/LoaderState;Z)V",
          ordinal = 1
      ),
      remap = false
  )
  private void onLoadMods(List<String> injectedModContainers, CallbackInfo ci) {
    LateModuleLoader.register(mods, modClassLoader);
  }
}
