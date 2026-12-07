package com.dreu.randomchunks.coremod;

public enum FixModule {
  QUARK_CHUNK_BORDERS("quark_chunk_borders", "quark", "quarkworld"),
  LOSTCITIES_TERRAIN("lostcities_terrain", "lostcities", "lostcities");

  public final String id;
  public final String modId;
  public final String mixinConfig;

  FixModule(String id, String modId, String mixinPackage) {
    this.id = id;
    this.modId = modId;
    this.mixinConfig = "mixins.randomchunks." + mixinPackage + ".json";
  }
}
