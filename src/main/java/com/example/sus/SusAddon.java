package com.example.sus;

import com.example.sus.modules.*;
import com.example.sus.hud.SebiHud;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.hud.Hud;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class SusAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("SEBI");

    @Override
    public void onInitialize() {
        Modules.get().add(new SusChunkFinder());
        Modules.get().add(new SpawnerStashFinder());
        Modules.get().add(new PlayerAlarm());
        Modules.get().add(new OneByOneHoles());
        Modules.get().add(new BeehiveESP());
        Modules.get().add(new BlockNotifier());
        Modules.get().add(new DrownedTridentESP());
        Hud.get().register(SebiHud.INFO);
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.example.sus";
    }
}
