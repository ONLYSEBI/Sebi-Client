package com.example.sus.modules;

import com.example.sus.SusAddon;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.renderer.ShapeMode;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.DrownedEntity;
import net.minecraft.item.Items;

public class DrownedTridentESP extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<SettingColor> color = sgGeneral.add(new ColorSetting.Builder()
        .name("farbe")
        .description("Farbe der Box.")
        .defaultValue(new SettingColor(255, 40, 40, 70))
        .build()
    );

    public DrownedTridentESP() {
        super(SusAddon.CATEGORY, "drowned-trident-esp", "Markiert Ertrunkene, die einen Dreizack halten.");
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        if (mc.world == null) return;
        SettingColor c = color.get();
        for (Entity entity : mc.world.getEntities()) {
            if (entity instanceof DrownedEntity drowned && drowned.getMainHandStack().isOf(Items.TRIDENT)) {
                event.renderer.box(drowned.getBoundingBox(), c, c, ShapeMode.Both, 0);
            }
        }
    }
}
