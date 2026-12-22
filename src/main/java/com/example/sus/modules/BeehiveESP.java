package com.example.sus.modules;

import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Set;

public class BeehiveESP extends BlockScanModule {
    private final Setting<Boolean> includeNests = sgGeneral.add(new BoolSetting.Builder()
        .name("auch-bienennester")
        .description("Zeigt auch natuerliche Bienennester (die gibt es in Baeumen von selbst).")
        .defaultValue(false)
        .build()
    );

    public BeehiveESP() {
        super("beehive-esp", "Zeigt Bienenstoecke. Die kann man nur craften, also stammen sie von Spielern.");
    }

    @Override
    protected String label() {
        return "Bienenstock";
    }

    @Override
    protected void scan(WorldChunk chunk, Set<BlockPos> out) {
        ChunkSection[] sections = chunk.getSectionArray();
        for (int i = 0; i < sections.length; i++) {
            ChunkSection section = sections[i];
            if (section.isEmpty() || !section.hasAny(s -> s.isOf(Blocks.BEEHIVE) || s.isOf(Blocks.BEE_NEST))) continue;

            int baseY = chunk.getBottomY() + i * 16;
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        if (state.isOf(Blocks.BEEHIVE) || (includeNests.get() && state.isOf(Blocks.BEE_NEST))) {
                            out.add(new BlockPos(chunk.getPos().getStartX() + x, baseY + y, chunk.getPos().getStartZ() + z));
                        }
                    }
                }
            }
        }
    }
}
