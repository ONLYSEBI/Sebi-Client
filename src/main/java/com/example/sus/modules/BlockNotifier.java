package com.example.sus.modules;

import meteordevelopment.meteorclient.settings.BlockListSetting;
import meteordevelopment.meteorclient.settings.Setting;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BlockNotifier extends BlockScanModule {
    private final Setting<List<Block>> blocks = sgGeneral.add(new BlockListSetting.Builder()
        .name("bloecke")
        .description("Diese Bloecke werden gesucht und markiert.")
        .defaultValue(Blocks.SPAWNER, Blocks.TRIAL_SPAWNER, Blocks.VAULT)
        .build()
    );

    public BlockNotifier() {
        super("block-notifier", "Meldet und markiert Bloecke deiner Wahl.");
    }

    @Override
    protected String label() {
        return "Block gefunden";
    }

    @Override
    protected void scan(WorldChunk chunk, Set<BlockPos> out) {
        Set<Block> wanted = new HashSet<>(blocks.get());
        if (wanted.isEmpty()) return;

        ChunkSection[] sections = chunk.getSectionArray();
        for (int i = 0; i < sections.length; i++) {
            ChunkSection section = sections[i];
            if (section.isEmpty() || !section.hasAny(s -> wanted.contains(s.getBlock()))) continue;

            int baseY = chunk.getBottomY() + i * 16;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        if (wanted.contains(section.getBlockState(x, y, z).getBlock())) {
                            out.add(new BlockPos(chunk.getPos().getStartX() + x, baseY + y, chunk.getPos().getStartZ() + z));
                        }
                    }
                }
            }
        }
    }
}
