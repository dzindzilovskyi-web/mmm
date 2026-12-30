package com.example.armorglow;

import net.fabricmc.api.ClientModInitializer;

public class ArmorGlowMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("ArmorGlow loaded");
    }
}
