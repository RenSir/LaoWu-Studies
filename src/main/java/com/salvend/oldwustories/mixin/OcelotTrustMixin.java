package com.salvend.oldwustories.mixin;

import com.salvend.oldwustories.cat.FamousCatVariants;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Ocelot.class)
public abstract class OcelotTrustMixin {
    @Inject(method = "mobInteract", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/Ocelot;setTrusting(Z)V", shift = At.Shift.AFTER),
            cancellable = true)
    private void laowu$convertNewlyTrustingOcelot(Player player, InteractionHand hand,
                                                  CallbackInfoReturnable<InteractionResult> cir) {
        Ocelot ocelot = (Ocelot) (Object) this;
        CatVariant variant = FamousCatVariants.roll(ocelot.getRandom());
        if (variant == null) {
            return;
        }
        Cat cat = ocelot.convertTo(EntityType.CAT, false);
        if (cat != null) {
            cat.setVariant(variant);
            cat.tame(player);
            cat.setPersistenceRequired();
            cat.level().broadcastEntityEvent(cat, (byte) 7);
            cir.setReturnValue(InteractionResult.CONSUME);
        }
    }
}
