package com.example.sus.modules;

import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Set;

public class OneByOneHoles extends BlockScanModule {
    private final Setting<Integer> minDepth = sgGeneral.add(new IntSetting.Builder()
        .name("min-tiefe")
        .description("Wie tief ein 1x1-Schacht mindestens sein muss.")
        .defaultValue(4)
        .min(2)
        .sliderMax(20)
        .build()
    );

    private final Setting<Integer> minY = sgGeneral.add(new IntSetting.Builder()
        .name("min-y")
        .description("Unterste Hoehe, die gescannt wird.")
        .defaultValue(-60)
        .sliderRange(-64, 320)
        .build()
    );

    private final Setting<Integer> maxY = sgGeneral.add(new IntSetting.Builder()
        .name("max-y")
        .description("Oberste Hoehe, die gescannt wird (niedriger = weniger Lag).")
        .defaultValue(40)
        .sliderRange(-64, 320)
        .build()
    );

    public OneByOneHoles() {
        super("1x1-holes", "Markiert enge 1x1-Schaechte, wie sie Spieler graben.");
    }

    @Override
    protected String label() {
        return "1x1 Loch";
    }

    @Override
    protected void scan(WorldChunk chunk, Set<BlockPos> out) {
        int bottom = Math.max(minY.get(), chunk.getBottomY());
        int top = Math.min(maxY.get(), chunk.getBottomY() + chunk.getHeight() - 1);
        int startX = chunk.getPos().getStartX();
        int startZ = chunk.getPos().getStartZ();
        BlockPos.Mutable p = new BlockPos.Mutable();
        BlockPos.Mutable n = new BlockPos.Mutable();

        // Nur das Innere des Chunks, damit keine Nachbar-Chunks gebraucht werden
        for (int x = startX + 1; x <= startX + 14; x++) {
            for (int z = startZ + 1; z <= startZ + 14; z++) {
                int depth = 0;
                for (int y = top; y >= bottom - 1; y--) {
                    boolean hole = false;
                    if (y >= bottom) {
                        p.set(x, y, z);
                        hole = chunk.getBlockState(p).isAir()
                            && solid(chunk, n.set(x + 1, y, z))
                            && solid(chunk, n.set(x - 1, y, z))
                            && solid(chunk, n.set(x, y, z + 1))
                            && solid(chunk, n.set(x, y, z - 1));
                    }

                    if (hole) {
                        depth++;
                    } else {
                        if (depth >= minDepth.get()) {
                            for (int i = 1; i <= depth; i++) out.add(new BlockPos(x, y + i, z));
                        }
                        depth = 0;
                    }
                }
            }
        }
    }

    private static boolean solid(WorldChunk chunk, BlockPos pos) {
        BlockState state = chunk.getBlockState(pos);
        return !state.isAir() && state.isOpaque();
    }
}
