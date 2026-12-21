package com.example.sus.hud;

import meteordevelopment.meteorclient.systems.hud.HudElement;
import meteordevelopment.meteorclient.systems.hud.HudElementInfo;
import meteordevelopment.meteorclient.systems.hud.HudGroup;
import meteordevelopment.meteorclient.systems.hud.HudRenderer;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.render.color.Color;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SebiHud extends HudElement {
    public static final HudGroup GROUP = new HudGroup("SEBI");
    public static final HudElementInfo<SebiHud> INFO = new HudElementInfo<>(GROUP, "sebi-hud", "SEBI Client Logo und aktive Module in Rot.", SebiHud::new);

    private static final Color RED = new Color(255, 40, 40);
    private static final Color BACKGROUND = new Color(20, 0, 0, 160);

    public SebiHud() {
        super(INFO);
    }

    @Override
    public void render(HudRenderer renderer) {
        String title = "SEBI CLIENT";
        List<String> names = new ArrayList<>();
        for (Module module : Modules.get().getActive()) names.add(module.title);
        // Laengste Namen zuerst, sieht sauberer aus
        names.sort(Comparator.comparingDouble((String s) -> renderer.textWidth(s, true)).reversed());

        double titleHeight = renderer.textHeight(true, 1.5);
        double lineHeight = renderer.textHeight(true) + 2;
        double width = renderer.textWidth(title, true, 1.5);
        for (String name : names) width = Math.max(width, renderer.textWidth(name, true));

        width += 10;
        double height = titleHeight + 8 + names.size() * lineHeight;
        setSize(width, height);

        renderer.quad(x, y, width, height, BACKGROUND);
        renderer.quad(x, y, 2, height, RED);
        renderer.text(title, x + 6, y + 3, RED, true, 1.5);

        double lineY = y + titleHeight + 6;
        for (String name : names) {
            renderer.text(name, x + 6, lineY, RED, true);
            lineY += lineHeight;
        }
    }
}
