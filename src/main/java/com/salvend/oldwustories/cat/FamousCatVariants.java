package com.salvend.oldwustories.cat;

import com.salvend.oldwustories.OldWuStories;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class FamousCatVariants {
    public static final DeferredRegister<CatVariant> REGISTRY =
            DeferredRegister.create(Registries.CAT_VARIANT, OldWuStories.MOD_ID);
    public static final RegistryObject<CatVariant> CHOUJU = register("chouju");
    public static final RegistryObject<CatVariant> XIAOBIGA = register("xiaobiga");
    public static final RegistryObject<CatVariant> DAKAIMEN = register("dakaimen");

    public static CatVariant roll(RandomSource random) {
        return switch (random.nextInt(100)) {
            case 0, 1, 2 -> CHOUJU.get();
            case 3, 4, 5 -> XIAOBIGA.get();
            case 6, 7, 8 -> DAKAIMEN.get();
            default -> null;
        };
    }

    public static CatVariant byName(String name) {
        return switch (name) {
            case "丑橘" -> CHOUJU.get();
            case "小鼻噶" -> XIAOBIGA.get();
            case "大开门" -> DAKAIMEN.get();
            default -> null;
        };
    }

    private static RegistryObject<CatVariant> register(String id) {
        return REGISTRY.register(id, () -> new CatVariant(new ResourceLocation(
                OldWuStories.MOD_ID, "textures/entity/cat/" + id + ".png")));
    }

    private FamousCatVariants() {}
}
