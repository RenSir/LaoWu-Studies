package com.salvend.oldwustories.cat;

import java.util.Comparator;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.phys.Vec3;

final class CatMinecartBehavior {
    private static final double RANGE = 16.0;
    private static final double MIN_SPEED_SQUARED = 0.01 * 0.01;
    private static final int SEARCH_INTERVAL = 4;
    private static final int FLAT_TICKS = 15 * 20;
    private static final double APPROACH_SPEED = 1.15;
    private static final AttributeModifier FLAT_MOVEMENT = new AttributeModifier(
            java.util.UUID.fromString("d11649d6-0e89-4f22-b46b-2df85fec7070"),
            "Flattened cat movement", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL);

    static boolean tick(Cat cat, CatExtra extra) {
        if (extra.flatTicks > 0) {
            if (--extra.flatTicks == 0) {
                clear(cat, extra);
                return false;
            }
            holdStill(cat);
            return true;
        }

        if (extra.minecartTarget != null && !canFollow(cat, extra.minecartTarget)) {
            clear(cat, extra);
        }

        boolean search = Math.floorMod(cat.tickCount + cat.getId(), SEARCH_INTERVAL) == 0;
        if (search) {
            AbstractMinecart closest = cat.level()
                    .getEntitiesOfClass(AbstractMinecart.class, cat.getBoundingBox().inflate(RANGE),
                            cart -> canFollow(cat, cart))
                    .stream().min(Comparator.comparingDouble(cat::distanceToSqr)).orElse(null);
            if (closest != null) {
                extra.minecartTarget = closest;
                CatBehavior.release(cat);
                cat.setOrderedToSit(false);
            }
        }

        AbstractMinecart target = extra.minecartTarget;
        if (target == null) {
            return false;
        }
        if (target.getBoundingBox().inflate(0.1).intersects(cat.getBoundingBox())) {
            extra.minecartTarget = null;
            extra.flatTicks = FLAT_TICKS;
            CatData.setState(cat, CatState.FLAT);
            var movement = cat.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement != null && !movement.hasModifier(FLAT_MOVEMENT)) {
                movement.addTransientModifier(FLAT_MOVEMENT);
            }
            holdStill(cat);
        } else if (search) {
            cat.getNavigation().moveTo(target, APPROACH_SPEED);
        }
        return true;
    }

    static void clear(Cat cat, CatExtra extra) {
        if (extra.minecartTarget != null) {
            extra.minecartTarget = null;
            cat.getNavigation().stop();
        }
        if (CatData.getState(cat) == CatState.FLAT) {
            extra.flatTicks = 0;
            var movement = cat.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement != null) {
                movement.removeModifier(FLAT_MOVEMENT);
            }
            CatData.setState(cat, CatState.COMMON);
        }
    }

    private static boolean canFollow(Cat cat, AbstractMinecart cart) {
        return cart.isAlive() && cat.getVehicle() != cart
                && cart.getDeltaMovement().horizontalDistanceSqr() >= MIN_SPEED_SQUARED
                && cat.distanceToSqr(cart) <= RANGE * RANGE;
    }

    private static void holdStill(Cat cat) {
        cat.getNavigation().stop();
        cat.setJumping(false);
        cat.setDeltaMovement(new Vec3(0.0, Math.min(0.0, cat.getDeltaMovement().y), 0.0));
    }

    private CatMinecartBehavior() {}
}
