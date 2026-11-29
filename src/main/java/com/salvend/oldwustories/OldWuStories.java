package com.salvend.oldwustories;

import com.salvend.oldwustories.cat.CatSounds;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(OldWuStories.MOD_ID)
public final class OldWuStories {
    public static final String MOD_ID = "laowu_studies";

    public OldWuStories() {
        CatSounds.SOUNDS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}