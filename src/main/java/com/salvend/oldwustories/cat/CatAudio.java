package com.salvend.oldwustories.cat;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.animal.Cat;
import net.minecraftforge.registries.RegistryObject;

/**
 * 按状态播放猫的情态音效，并做播放间隔节流。
 *
 * <p>节流按「状态通道」独立计算：切换状态会重置该通道的计时，因此刚进入愤怒时
 * 能立刻吼一声，而不会因为上一次哈气刚播过而沉默。间隔取值保证上一段基本播完
 * 再播下一段，避免同一只猫叠出多层音轨。
 */
public final class CatAudio {

    private static final int HISS_INTERVAL = 14;
    private static final int ANGRY_INTERVAL = 22;
    private static final int PAIRING_INTERVAL = 55;
    private static final int BATTLE_INTERVAL = 20;
    private static final int RECOVERY_INTERVAL = 45;

    private static final float VOLUME = 0.9F;

    public static void play(Cat cat, CatState state) {
        if (cat.level().isClientSide()) {
            return;
        }
        RegistryObject<SoundEvent>[] series = seriesFor(cat, state);
        if (series == null || series.length == 0) {
            return;
        }

        CatExtra extra = CatAccess.of(cat);
        if (extra.soundState != state) {
            extra.soundState = state;
            extra.soundTick = -10_000;
        }
        int interval = intervalFor(state);
        if (cat.tickCount - extra.soundTick < interval) {
            return;
        }
        extra.soundTick = cat.tickCount;

        SoundEvent sound = series[cat.getRandom().nextInt(series.length)].get();
        float pitch = 0.92F + cat.getRandom().nextFloat() * 0.16F;
        cat.level().playSound(null, cat, sound, SoundSource.NEUTRAL, VOLUME, pitch);
    }

    private static RegistryObject<SoundEvent>[] seriesFor(Cat cat, CatState state) {
        return switch (state) {
            case HISSING -> CatSounds.HISS;
            case ANGRY, PAIRING -> CatSounds.VOICE;
            case BATTLE -> cat.getRandom().nextBoolean() ? CatSounds.HISS : CatSounds.VOICE;
            case RECOVERY -> CatSounds.RECOVER;
            default -> null;
        };
    }

    private static int intervalFor(CatState state) {
        return switch (state) {
            case HISSING -> HISS_INTERVAL;
            case ANGRY -> ANGRY_INTERVAL;
            case PAIRING -> PAIRING_INTERVAL;
            case BATTLE -> BATTLE_INTERVAL;
            case RECOVERY -> RECOVERY_INTERVAL;
            default -> 40;
        };
    }

    /** 撼地掌的专用出掌声，走哈气系列，不受状态通道节流。 */
    public static void playPalm(Cat cat) {
        if (cat.level().isClientSide()) {
            return;
        }
        SoundEvent sound = CatSounds.HISS[cat.getRandom().nextInt(CatSounds.HISS.length)].get();
        cat.level().playSound(null, cat, sound, SoundSource.NEUTRAL, 1.0F, 1.15F);
    }

    private CatAudio() {}
}
