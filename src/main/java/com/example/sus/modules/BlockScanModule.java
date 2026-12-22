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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Basis fuer ESP-Module, die einzelne Bloecke in Chunks suchen (Scan laeuft im Hintergrund-Thread). */
public abstract class BlockScanModule extends Module {
    protected final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> chat = sgGeneral.add(new BoolSetting.Builder()
        .name("chat-nachricht")
        .description("Meldet neue Treffer im Chat.")
        .defaultValue(true)
        .build()
    );

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("farbe")
        .description("Farbe der Boxen.")
        .defaultValue(new SettingColor(255, 40, 40, 70))
        .build()
    );

    private final Map<ChunkPos, Set<BlockPos>> found = new ConcurrentHashMap<>();
    private ExecutorService worker;
    private World world;

    protected BlockScanModule(String name, String description) {
        super(SusAddon.CATEGORY, name, description);
    }

    /** Schreibt alle Treffer des Chunks in out. Laeuft NICHT im Hauptthread. */
    protected abstract void scan(WorldChunk chunk, Set<BlockPos> out);

    protected abstract String label();

    @Override
    public void onActivate() {
        found.clear();
        world = mc.world;
        worker = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "SEBI-Scan");
            t.setDaemon(true);
            return t;
        });
        if (mc.world == null) return;
        for (Chunk chunk : Utils.chunks()) {
            if (chunk instanceof WorldChunk wc) submit(wc);
        }
    }

    @Override
    public void onDeactivate() {
        if (worker != null) worker.shutdownNow();
        worker = null;
        found.clear();
    }

    private void submit(WorldChunk chunk) {
        ExecutorService ex = worker;
        World w = chunk.getWorld();
        if (ex == null || ex.isShutdown()) return;

        ex.submit(() -> {
            try {
                Set<BlockPos> out = ConcurrentHashMap.newKeySet();
                scan(chunk, out);
                if (w != mc.world) return;

                ChunkPos pos = chunk.getPos();
                if (out.isEmpty()) {
                    found.remove(pos);
                    return;
                }
                boolean isNew = found.put(pos, out) == null;
                if (isNew && chat.get()) {
                    ChatUtils.info("%s: %d bei X %d Z %d", label(), out.size(), pos.getStartX() + 8, pos.getStartZ() + 8);
                }
            } catch (Throwable ignored) {
                // Chunk wurde waehrend des Scans entladen, einfach ueberspringen
            }
        });
    }

    @EventHandler
    private void onChunkData(ChunkDataEvent event) {
        submit(event.chunk());
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.world != world) {
            world = mc.world;
            found.clear();
            return;
        }
        // Treffer in entladenen Chunks aufraeumen
        if (mc.world != null && mc.player != null && mc.player.age % 100 == 0) {
            found.keySet().removeIf(p -> !mc.world.getChunkManager().isChunkLoaded(p.x, p.z));
        }
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        SettingColor c = color.get();
        for (Set<BlockPos> set : found.values()) {
            for (BlockPos pos : set) event.renderer.box(pos, c, c, ShapeMode.Both, 0);
        }
    }

    @Override
    public String getInfoString() {
        int n = 0;
        for (Set<BlockPos> set : found.values()) n += set.size();
        return Integer.toString(n);
    }
}
