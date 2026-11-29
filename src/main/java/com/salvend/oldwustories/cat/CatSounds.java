package com.salvend.oldwustories.cat;

import com.salvend.oldwustories.OldWuStories;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 猫行为用到的音效注册。
 *
 * <p>三个音效系列，分别对应哈气、情态、力竭：
 * <ul>
 *   <li>{@link #HISS} —— 8 段哈气，用于炸毛与缠斗；</li>
 *   <li>{@link #VOICE} —— 19 段情态音，用于愤怒、对峙；</li>
 *   <li>{@link #RECOVER} —— 2 段喘息，用于力竭回血。</li>
 * </ul>
 * 所有音效都以可变距离注册，随实体位置衰减。
 */
public final class CatSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OldWuStories.MOD_ID);

    public static final RegistryObject<SoundEvent>[] HISS = series("cat_hiss", 8);
    public static final RegistryObject<SoundEvent>[] VOICE = series("cat_voice", 19);
    public static final RegistryObject<SoundEvent>[] RECOVER = series("cat_recover", 2);

    @SuppressWarnings("unchecked")
    private static RegistryObject<SoundEvent>[] series(String prefix, int count) {
        RegistryObject<SoundEvent>[] array = new RegistryObject[count];
        for (int i = 0; i < count; i++) {
            String name = prefix + "_" + (i + 1);
            array[i] = SOUNDS.register(name,
                    () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(OldWuStories.MOD_ID, name)));
        }
        return array;
    }

    private CatSounds() {}
}
