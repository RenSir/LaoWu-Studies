package com.salvend.oldwustories.mixin;

import com.salvend.oldwustories.cat.FamousCatVariants;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.NameTagItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NameTagItem.class)
public abstract class CatNameTagMixin {
    @Inject(method = "interactLivingEntity", at = @At("RETURN"))
    private void laowu$applyNamedVariant(ItemStack stack, Player player, LivingEntity target,
                                         InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (target instanceof Cat cat && !cat.level().isClientSide && cat.isAlive()
                && cir.getReturnValue().consumesAction() && cat.hasCustomName()) {
            CatVariant variant = FamousCatVariants.byName(cat.getName().getString());
            if (variant != null) {
                cat.setVariant(variant);
            }
        }
    }
}
