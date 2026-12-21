package com.example.sus.modules;

import com.example.sus.SusAddon;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.friends.Friends;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.ChatUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.text.Text;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class PlayerAlarm extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Boolean> disconnect = sgGeneral.add(new BoolSetting.Builder()
        .name("auto-disconnect")
        .description("Verlaesst den Server, wenn ein Fremder auftaucht.")
        .defaultValue(false)
        .build()
    );

    private final Set<UUID> seen = new HashSet<>();

    public PlayerAlarm() {
        super(SusAddon.CATEGORY, "player-alarm", "Warnt, wenn ein Spieler in Sichtweite kommt (Freunde ausgenommen).");
    }

    @Override
    public void onActivate() {
        seen.clear();
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        if (mc.world == null || mc.player == null) return;

        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player == mc.player || Friends.get().isFriend(player) || !seen.add(player.getUuid())) continue;

            String name = player.getName().getString();
            ChatUtils.warning("Spieler gesichtet: %s (%d Bloecke)", name, (int) mc.player.distanceTo(player));

            if (disconnect.get()) {
                mc.player.networkHandler.onDisconnect(new DisconnectS2CPacket(Text.literal("[Player Alarm] " + name + " war in der Naehe.")));
                return;
            }
        }
    }
}
