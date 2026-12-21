package com.example.sus.modules;

import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import net.minecraft.block.entity.*;
import net.minecraft.world.chunk.WorldChunk;

public class SpawnerStashFinder extends ChunkModule {
    private final Setting<Integer> minStorage = sgGeneral.add(new IntSetting.Builder()
        .name("min-lager")
        .description("Ab wie vielen Kisten, Barrels, Shulkern oder Hoppern gemeldet wird.")
        .defaultValue(12)
        .min(1)
        .sliderMax(100)
        .build()
    );

    public SpawnerStashFinder() {
        super("spawner-stash-finder", "Findet Chunks mit Spawnern oder viel Lager.");
    }

    @Override
    protected String check(WorldChunk chunk) {
        int spawners = 0;
        int storage = 0;

        for (BlockEntity be : chunk.getBlockEntities().values()) {
            if (be instanceof MobSpawnerBlockEntity) spawners++;
            else if (be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity
                || be instanceof ShulkerBoxBlockEntity || be instanceof HopperBlockEntity) storage++;
        }

        if (spawners == 0 && storage < minStorage.get()) return null;
        return spawners + " Spawner, " + storage + " Lager";
    }
}
