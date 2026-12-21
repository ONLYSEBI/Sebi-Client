package com.example.sus.modules;

import com.example.sus.SusAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.ChunkDataEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.Utils;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;

import java.util.HashSet;
import java.util.Set;

/** Gemeinsame Basis: Chunks scannen, Treffer merken und anzeigen. */
public abstract class ChunkModule extends Module {
    protected final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> chat = sgGeneral.add(new BoolSetting.Builder()
        .name("chat-nachricht")
        .description("Meldet Treffer im Chat.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Integer> renderY = sgGeneral.add(new IntSetting.Builder()
        .name("anzeige-hoehe")
        .description("Y-Hoehe der Chunk-Markierung.")
        .defaultValue(60)
        .sliderRange(-64, 320)
        .build()
    );

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("farbe")
        .description("Farbe der Markierung.")
        .defaultValue(new SettingColor(255, 60, 60, 60))
        .build()
    );

    private final Set<ChunkPos> hits = new HashSet<>();
    private World world;

    protected ChunkModule(String name, String description) {
        super(SusAddon.CATEGORY, name, description);
    }

    /** Gibt den Grund zurueck, wenn der Chunk verdaechtig ist, sonst null. */
    protected abstract String check(WorldChunk chunk);

    @Override
    public void onActivate() {
        hits.clear();
        world = mc.world;
        if (mc.world == null) return;
        for (Chunk chunk : Utils.chunks()) {
            if (chunk instanceof WorldChunk worldChunk) scan(worldChunk);
        }
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        // Neue Welt oder Dimension: alte Treffer weg
        if (mc.world != world) {
            world = mc.world;
            hits.clear();
        }
    }

    @EventHandler
    private void onChunkData(ChunkDataEvent event) {
        WorldChunk chunk = event.chunk();
        mc.execute(() -> {
            if (isActive() && chunk.getWorld() == mc.world) scan(chunk);
        });
    }

    private void scan(WorldChunk chunk) {
        if (world != chunk.getWorld()) {
            world = chunk.getWorld();
            hits.clear();
        }

        String reason = check(chunk);
        ChunkPos pos = chunk.getPos();

        if (reason != null && hits.add(pos) && chat.get()) {
            ChatUtils.info("%s bei X %d Z %d: %s", title, pos.getStartX() + 8, pos.getStartZ() + 8, reason);
        }
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        for (ChunkPos pos : hits) {
            event.renderer.sideHorizontal(
                pos.getStartX(), renderY.get(), pos.getStartZ(),
                pos.getStartX() + 16, pos.getStartZ() + 16,
                color.get(), color.get(), ShapeMode.Both
            );
        }
    }

    @Override
    public String getInfoString() {
        return Integer.toString(hits.size());
    }
}
