package com.salvend.oldwustories;

import com.salvend.oldwustories.cat.CatSounds;
import com.salvend.oldwustories.cat.FamousCatVariants;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OldWuStories.MOD_ID)
public final class OldWuStories {
    public static final String MOD_ID = "laowu_studies";

    public OldWuStories() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        CatSounds.SOUNDS.register(bus);
        FamousCatVariants.REGISTRY.register(bus);
    }
}
