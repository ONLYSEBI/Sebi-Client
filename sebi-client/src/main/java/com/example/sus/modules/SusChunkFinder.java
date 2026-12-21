package com.example.sus.modules;

import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.PillarBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class SusChunkFinder extends ChunkModule {
    private final Setting<Integer> minDeepslate = sgGeneral.add(new IntSetting.Builder()
        .name("gedrehter-deepslate")
        .description("Ab wie vielen gedrehten Deepslate-Bloecken ein Chunk sus ist.")
        .defaultValue(3)
        .min(1)
        .sliderMax(30)
        .build()
    );

    private final Setting<Integer> minAmethyst = sgGeneral.add(new IntSetting.Builder()
        .name("amethyst-cluster")
        .description("Ab wie vielen ausgewachsenen Clustern ein Chunk sus ist.")
        .defaultValue(12)
        .min(1)
        .sliderMax(100)
        .build()
    );

    public SusChunkFinder() {
        super("sus-chunk-finder", "Markiert Chunks, die nach Spielern aussehen. Nur ein Hinweis, kein Beweis.");
    }

    @Override
    protected String check(WorldChunk chunk) {
        int deepslate = 0;
        int amethyst = 0;

        for (ChunkSection section : chunk.getSectionArray()) {
            // Sections ohne passende Bloecke direkt ueberspringen (spart FPS)
            if (section.isEmpty() || !section.hasAny(s -> s.isOf(Blocks.DEEPSLATE) || s.isOf(Blocks.AMETHYST_CLUSTER))) continue;

            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (state.isOf(Blocks.DEEPSLATE) && state.get(PillarBlock.AXIS) != Direction.Axis.Y) deepslate++;
                        else if (state.isOf(Blocks.AMETHYST_CLUSTER)) amethyst++;
                    }
                }
            }
        }

        if (deepslate >= minDeepslate.get()) return deepslate + "x gedrehter Deepslate";
        if (amethyst >= minAmethyst.get()) return amethyst + "x Amethyst-Cluster";
        return null;
    }
}
