package com.salvend.oldwustories.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.salvend.oldwustories.cat.CatAccess;
import com.salvend.oldwustories.cat.CatBehavior;
import com.salvend.oldwustories.cat.CatData;
import com.salvend.oldwustories.cat.CatExtra;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.Cat;

/**
 * 给原版猫挂上行为链所需的钩子：同步数据槽位、每 tick 驱动、存档。
 *
 * <p>同步槽位在 {@code defineSynchedData} 里登记 —— 该方法由 {@code Entity} 的构造器
 * 调用，时机早于任何对同步数据的读取，因此不需要额外的构造器注入。
 */
@Mixin(Cat.class)
public abstract class CatBehaviorMixin implements CatAccess {

    @Unique
    private CatExtra oldwustories$extra;

    @Override
    public CatExtra oldwustories$extra() {
        if (this.oldwustories$extra == null) {
            this.oldwustories$extra = new CatExtra();
        }
        return this.oldwustories$extra;
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void oldwustories$defineData(CallbackInfo ci) {
        CatData.init();
        CatData.define((Cat) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void oldwustories$tickBehavior(CallbackInfo ci) {
        CatBehavior.tick((Cat) (Object) this);
    }

    /** 耄耋转换前的生命上限基准随实体存档，避免区块卸载或重进世界后被重置。 */
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void oldwustories$saveExtra(CompoundTag tag, CallbackInfo ci) {
        CatExtra extra = this.oldwustories$extra();
        tag.putDouble("SalvendMaodieBaseHealth", extra.maodieBaseHealth);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void oldwustories$loadExtra(CompoundTag tag, CallbackInfo ci) {
        CatExtra extra = this.oldwustories$extra();
        if (tag.contains("SalvendMaodieBaseHealth")) {
            extra.maodieBaseHealth = tag.getDouble("SalvendMaodieBaseHealth");
        }
    }
}
