package com.salvend.oldwustories.cat;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 野生猫相遇后的行为链条。
 *
 * <p>每 tick 由 {@code Cat#tick} 的注入点调用，只处理单只猫自身，不做世界级遍历。
 * 两只猫通过互存 UUID 结成一对，各自驱动自己那一半的状态机：
 *
 * <pre>
 * 常态 ──相遇──▶ 炸毛哈气（6 秒）──▶ 愤怒（逼近）──▶ 对峙（3 秒）──▶ 缠斗
 *                                                          │            │
 *                                                          │      力竭回血
 *                                                          │            │
 *                                                          └──── 回到八成血 ┘
 * </pre>
 *
 * <p>缠斗中会按概率穿插撼地掌。已驯服的猫完全退出这条链，不参与任何对峙与打斗，
 * 也不会被野生猫当作对手。
 */
public final class CatBehavior {

    private static final Logger LOGGER = LoggerFactory.getLogger("LaoWu Studies/Cat");

    /** 侦测半径：范围内出现另一只野生猫即开始炸毛。 */
    public static final double DETECT_RANGE = 5.0D;
    /** 贴身距离：进入该距离即视为已经对上。 */
    public static final double CONTACT_RANGE = 1.7D;
    /** 脱离距离：超出该距离即中止对峙，双方各自回到常态。 */
    public static final double LOSE_RANGE = 9.0D;

    /** 炸毛哈气持续时长。 */
    public static final int HISS_TICKS = 120;
    /** 贴身对峙持续时长。 */
    public static final int PAIRING_TICKS = 60;
    /** 撼地掌动作时长。 */
    public static final int PALM_TICKS = 10;
    /** 撼地掌冷却。 */
    public static final int PALM_COOLDOWN_TICKS = 80;
    /** 缠斗中每次出手时改用撼地掌的概率。 */
    public static final float PALM_CHANCE = 0.012F;
    private static final float PALM_DAMAGE = 1.0F;

    /** 缠斗单次伤害：刻意压低，保证互殴不会真的打死对方。 */
    public static final float BITE_DAMAGE = 0.5F;
    public static final int BITE_MIN_DELAY = 12;
    public static final int BITE_MAX_DELAY = 22;

    /** 进入力竭的生命值：降到这一点即回血，与生命上限无关。 */
    public static final float RECOVERY_HEALTH = 1.0F;
    /** 血量恢复到上限的该比例即结束回血。 */
    public static final float RECOVERY_EXIT_RATIO = 0.8F;
    /** 回血效果的持续时间。 */
    public static final int RECOVERY_EFFECT_TICKS = 200;

    /** 转身插值系数。 */
    private static final float FACE_LERP = 0.35F;
    /** 邻居查询节流：每 N tick 查一次。 */
    private static final int NEIGHBOR_INTERVAL = 4;
    /** 寻路速度。 */
    private static final double APPROACH_SPEED = 1.15D;

    private static final double CONTACT_SQR = CONTACT_RANGE * CONTACT_RANGE;
    private static final double LOSE_SQR = LOSE_RANGE * LOSE_RANGE;

    public static void tick(Cat cat) {
        if (cat.level().isClientSide()) {
            return;
        }
        if (!cat.isAlive()) {
            return;
        }
        CatExtra extra = CatAccess.of(cat);
        if (!extra.loggedFirstTick) {
            extra.loggedFirstTick = true;
            LOGGER.info("behavior tick active: {} @ ({}, {}, {}) state={}",
                    cat.getStringUUID().substring(0, 8),
                    (int) cat.getX(), (int) cat.getY(), (int) cat.getZ(),
                    CatData.getState(cat));
        }
        MaodieLogic.restoreIfRenamed(cat);
        if (MaodieLogic.isMaodie(cat)) {
            if (cat.level() instanceof ServerLevel serverLevel) {
                CatMinecartBehavior.clear(cat, extra);
                MaodieLogic.tick(serverLevel, cat);
            }
            return;
        }
        MaodieLogic.removeBossBar(cat);

        if (CatMinecartBehavior.tick(cat, extra)) {
            return;
        }
        if (cat.isTame()) {
            release(cat);
            return;
        }

        if (extra.actionTimer > 0) {
            extra.actionTimer--;
        }
        if (extra.attackCooldown > 0) {
            extra.attackCooldown--;
        }
        if (extra.palmCooldown > 0) {
            extra.palmCooldown--;
        }

        // 坐下的猫不参与对峙；若因外部原因留在非常态状态，先取消坐下让它走完。
        if (cat.isOrderedToSit()) {
            if (CatData.getState(cat) != CatState.COMMON) {
                cat.setOrderedToSit(false);
            } else {
                return;
            }
        }

        // 任何状态下一方血量降到阈值即回血；缠斗中由双方共同进入，另行处理。
        CatState state = CatData.getState(cat);
        if (state != CatState.BATTLE && state != CatState.RECOVERY
                && cat.getHealth() <= RECOVERY_HEALTH) {
            startRecovery(cat);
            return;
        }

        Cat partner = partner(cat);
        switch (state) {
            case COMMON -> tickCommon(cat, extra);
            case HISSING -> tickHissing(cat, extra, partner);
            case ANGRY -> tickAngry(cat, extra, partner);
            case PAIRING -> tickPairing(cat, extra, partner);
            case BATTLE -> tickBattle(cat, extra, partner);
            case RECOVERY -> tickRecovery(cat, extra, partner);
            case HITGROUND -> tickPalm(cat, extra, partner);
            case FLAT -> { }
        }
    }

    // ---------- 各状态 ----------

    private static void tickCommon(Cat cat, CatExtra extra) {
        if (extra.hasPartner()) {
            return;
        }
        if (cat.tickCount % NEIGHBOR_INTERVAL != 0) {
            return;
        }
        Cat other = findCandidate(cat);
        if (other == null) {
            logNeighborScan(cat);
            return;
        }
        bind(cat, other);
    }

    private static void tickHissing(Cat cat, CatExtra extra, Cat partner) {
        if (partner == null) {
            end(cat);
            return;
        }
        if (tooFar(cat, partner)) {
            unbind(cat, partner);
            return;
        }
        face(cat, partner);
        holdGround(cat, partner);
        CatAudio.play(cat, CatState.HISSING);
        if (extra.actionTimer <= 0) {
            enter(cat, CatState.ANGRY, 0);
        }
    }

    private static void tickAngry(Cat cat, CatExtra extra, Cat partner) {
        if (partner == null) {
            end(cat);
            return;
        }
        if (tooFar(cat, partner)) {
            unbind(cat, partner);
            return;
        }
        face(cat, partner);
        CatAudio.play(cat, CatState.ANGRY);
        if (cat.distanceToSqr(partner) > CONTACT_SQR) {
            cat.getNavigation().moveTo(partner, APPROACH_SPEED);
        } else {
            cat.getNavigation().stop();
            enter(cat, CatState.PAIRING, PAIRING_TICKS);
        }
    }

    private static void tickPairing(Cat cat, CatExtra extra, Cat partner) {
        if (partner == null) {
            end(cat);
            return;
        }
        if (tooFar(cat, partner)) {
            unbind(cat, partner);
            return;
        }
        cat.getNavigation().stop();
        face(cat, partner);
        CatAudio.play(cat, CatState.PAIRING);
        if (extra.actionTimer <= 0) {
            enter(cat, CatState.BATTLE, 0);
        }
    }

    private static void tickBattle(Cat cat, CatExtra extra, Cat partner) {
        if (partner == null) {
            end(cat);
            return;
        }
        if (tooFar(cat, partner)) {
            unbind(cat, partner);
            return;
        }
        // 任意一方降到阈值，双方同时回血，回满后继续缠斗。
        if (cat.getHealth() <= RECOVERY_HEALTH || partner.getHealth() <= RECOVERY_HEALTH) {
            startRecoveryPair(cat, partner);
            return;
        }

        CatAudio.play(cat, CatState.BATTLE);

        if (cat.distanceToSqr(partner) > CONTACT_SQR) {
            face(cat, partner);
            cat.getNavigation().moveTo(partner, APPROACH_SPEED);
            return;
        }

        cat.getNavigation().stop();
        face(cat, partner);
        if (cat.tickCount % 3 == 0) {
            spawnFur(cat);
        }
        if (extra.attackCooldown > 0) {
            return;
        }
        if (extra.palmCooldown <= 0 && cat.getRandom().nextFloat() < PALM_CHANCE) {
            strikePalm(cat, partner);
            return;
        }
        // 使用不带击退的伤害来源，避免缠斗时双方被弹开。
        partner.hurt(cat.damageSources().generic(), BITE_DAMAGE);
        extra.attackCooldown = BITE_MIN_DELAY + cat.getRandom().nextInt(BITE_MAX_DELAY - BITE_MIN_DELAY + 1);
    }

    /** 撼地掌动作期间：停住脚步，播完即回到缠斗。 */
    private static void tickPalm(Cat cat, CatExtra extra, Cat partner) {
        cat.getNavigation().stop();
        if (partner != null) {
            face(cat, partner);
        }
        if (extra.actionTimer <= 0) {
            enter(cat, partner != null ? CatState.BATTLE : CatState.COMMON, 0);
        }
    }

    private static void tickRecovery(Cat cat, CatExtra extra, Cat partner) {
        applyRecoveryEffects(cat);
        if (cat.tickCount % 4 == 0) {
            spawnRecovery(cat);
        }
        CatAudio.play(cat, CatState.RECOVERY);

        if (cat.getHealth() <= cat.getMaxHealth() * RECOVERY_EXIT_RATIO) {
            return;
        }
        if (partner == null) {
            end(cat);
            return;
        }
        // 双方都回到八成以上才一起回到缠斗，否则先恢复完的一方继续等。
        if (partner.getHealth() <= partner.getMaxHealth() * RECOVERY_EXIT_RATIO) {
            return;
        }
        cat.setGlowingTag(false);
        partner.setGlowingTag(false);
        enter(cat, CatState.BATTLE, 0);
        enter(partner, CatState.BATTLE, 0);
    }

    // ---------- 结对 ----------

    private static Cat findCandidate(Cat cat) {
        double limitSqr = DETECT_RANGE * DETECT_RANGE;
        AABB area = cat.getBoundingBox().inflate(DETECT_RANGE);
        List<Cat> candidates = cat.level().getEntitiesOfClass(Cat.class, area, other ->
                other != cat
                        && other.isAlive()
                        && !other.isTame()
                        && !other.isOrderedToSit()
                        // 特殊个体不参与普通猫的对峙
                        && !MaodieLogic.isMaodie(other)
                        // 绝世好猫之间不主动挑衅
                        && CatData.getState(other) == CatState.COMMON
                        && !CatAccess.of(other).hasPartner()
                        && cat.distanceToSqr(other) <= limitSqr);
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(cat.getRandom().nextInt(candidates.size()));
    }

    private static void bind(Cat a, Cat b) {
        CatAccess.of(a).partnerUuid = b.getUUID();
        CatAccess.of(b).partnerUuid = a.getUUID();
        LOGGER.info("bind: {} <-> {} @ ({}, {}, {})",
                a.getStringUUID().substring(0, 8), b.getStringUUID().substring(0, 8),
                (int) a.getX(), (int) a.getY(), (int) a.getZ());
        enter(a, CatState.HISSING, HISS_TICKS);
        enter(b, CatState.HISSING, HISS_TICKS);
    }

    /**
     * 侦测失败的诊断日志：列出侦测半径内每只猫被排除的原因，每 100 tick 最多一轮。
     */
    private static void logNeighborScan(Cat cat) {
        if (!(cat.level() instanceof ServerLevel) || cat.tickCount % 100 != 0) {
            return;
        }
        List<Cat> nearby = cat.level().getEntitiesOfClass(Cat.class,
                cat.getBoundingBox().inflate(DETECT_RANGE), other -> other != cat && other.isAlive());
        for (Cat other : nearby) {
            LOGGER.info("scan @ ({}, {}, {}): {} tame={} sit={} maodie={} state={} partner={} dist={}",
                    (int) cat.getX(), (int) cat.getY(), (int) cat.getZ(),
                    other.getStringUUID().substring(0, 8),
                    other.isTame(), other.isOrderedToSit(), MaodieLogic.isMaodie(other),
                    CatData.getState(other), CatAccess.of(other).hasPartner(),
                    String.format("%.1f", cat.distanceTo(other)));
        }
    }

    private static Cat partner(Cat cat) {
        UUID uuid = CatAccess.of(cat).partnerUuid;
        if (uuid == null) {
            return null;
        }
        if (!(cat.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        Entity entity = serverLevel.getEntity(uuid);
        if (entity instanceof Cat other && other.isAlive()) {
            return other;
        }
        CatAccess.of(cat).partnerUuid = null;
        return null;
    }

    private static void unbind(Cat cat, Cat partner) {
        CatAccess.of(cat).clearPartner();
        CatAccess.of(partner).clearPartner();
        end(cat);
        end(partner);
    }

    // ---------- 状态切换 ----------

    private static void enter(Cat cat, CatState state, int timer) {
        CatExtra extra = CatAccess.of(cat);
        CatState previous = CatData.getState(cat);
        if (previous == state) {
            extra.actionTimer = timer;
            return;
        }
        if (previous == CatState.RECOVERY) {
            // 描边是回血的可视标记，离开即收；缓慢效果不在此清除，随剩余时长自然结束。
            cat.setGlowingTag(false);
        }
        CatData.setState(cat, state);
        extra.actionTimer = timer;
        if (state != CatState.COMMON) {
            cat.setOrderedToSit(false);
        }
    }

    private static void end(Cat cat) {
        CatExtra extra = CatAccess.of(cat);
        extra.clearPartner();
        if (CatData.getState(cat) == CatState.RECOVERY) {
            cat.setGlowingTag(false);
        }
        CatData.setState(cat, CatState.COMMON);
    }

    /** 已驯服、死亡或消失时强制退出整条链，并顺带放掉对方，避免对手对着空对象穷追。 */
    static void release(Cat cat) {
        Cat other = partner(cat);
        if (other != null) {
            unbind(cat, other);
        } else if (CatData.getState(cat) != CatState.COMMON) {
            end(cat);
        }
    }

    // ---------- 动作 ----------

    /**
     * 撼地掌：出手瞬间即结算，随后进入动作播放。
     */
    private static void strikePalm(Cat cat, Cat target) {
        CatExtra extra = CatAccess.of(cat);
        extra.palmCooldown = PALM_COOLDOWN_TICKS;
        extra.attackCooldown = BITE_MIN_DELAY + cat.getRandom().nextInt(BITE_MAX_DELAY - BITE_MIN_DELAY + 1);
        CatData.setAnimTick(cat, cat.tickCount);
        enter(cat, CatState.HITGROUND, PALM_TICKS);

        CatAudio.playPalm(cat);
        if (target.getHealth() > PALM_DAMAGE) {
            target.hurt(cat.damageSources().mobAttack(cat), PALM_DAMAGE);
        }
    }

    /** 单人回血：解除结对，进入力竭并开启描边。 */
    private static void startRecovery(Cat cat) {
        CatExtra extra = CatAccess.of(cat);
        extra.clearPartner();
        enter(cat, CatState.RECOVERY, 0);
        applyRecoveryEffects(cat);
        cat.setGlowingTag(true);
    }

    private static void startRecoveryPair(Cat cat, Cat partner) {
        LOGGER.info("recovery: {} <-> {}",
                cat.getStringUUID().substring(0, 8), partner.getStringUUID().substring(0, 8));
        enter(cat, CatState.RECOVERY, 0);
        enter(partner, CatState.RECOVERY, 0);
        cat.setGlowingTag(true);
        partner.setGlowingTag(true);
        applyRecoveryEffects(cat);
        applyRecoveryEffects(partner);
    }

    /**
     * 回血效果：生命恢复与缓慢，均不显示粒子、图标与状态栏提示。
     *
     * <p>效果已存在时不重复施加，因此每 tick 调用也不会产生新的效果实例；
     * 被驯服的猫恢复等级更高。
     */
    private static void applyRecoveryEffects(Cat cat) {
        int regenAmplifier = cat.isTame() ? 4 : 0;
        MobEffectInstance existing = cat.getEffect(MobEffects.REGENERATION);
        if (existing == null) {
            cat.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                    RECOVERY_EFFECT_TICKS, regenAmplifier, false, false, false));
        } else if (existing.getAmplifier() < regenAmplifier) {
            cat.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
                    RECOVERY_EFFECT_TICKS, regenAmplifier, false, false, false));
        }
        if (!cat.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) {
            cat.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                    RECOVERY_EFFECT_TICKS, 2, false, false, false));
        }
    }

    // ---------- 姿态辅助 ----------

    /**
     * 朝向对手：只写身体与头部 yaw，不使用 {@code LookControl}。
     *
     * <p>两者同时写入会互相覆盖造成抖动，视线统一由行为链驱动。
     */
    private static void face(Cat cat, Cat partner) {
        double dx = partner.getX() - cat.getX();
        double dz = partner.getZ() - cat.getZ();
        if (dx * dx + dz * dz < 1.0E-4D) {
            return;
        }
        float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float yaw = Mth.rotLerp(FACE_LERP, cat.getYRot(), targetYaw);
        cat.setYRot(yaw);
        cat.yBodyRot = yaw;
        cat.setYHeadRot(yaw);
    }

    /** 已经对上时原地站住；只在贴地时清水平速度，避免水里或半空悬停。 */
    private static void holdGround(Cat cat, Cat partner) {
        if (!cat.onGround() || cat.distanceToSqr(partner) > CONTACT_SQR) {
            return;
        }
        cat.getNavigation().stop();
        Vec3 motion = cat.getDeltaMovement();
        cat.setDeltaMovement(motion.x * 0.1D, motion.y, motion.z * 0.1D);
    }

    private static boolean tooFar(Cat cat, Cat partner) {
        return cat.distanceToSqr(partner) > LOSE_SQR;
    }

    private static void spawnFur(Cat cat) {
        if (!(cat.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(ParticleTypes.CRIT,
                cat.getX(), cat.getY() + cat.getBbHeight() * 0.6D, cat.getZ(),
                1, cat.getBbWidth() * 0.4D, cat.getBbHeight() * 0.3D, cat.getBbWidth() * 0.4D, 0.02D);
    }

    private static void spawnRecovery(Cat cat) {
        if (!(cat.level() instanceof ServerLevel level)) {
            return;
        }
        level.sendParticles(ParticleTypes.COMPOSTER,
                cat.getX(), cat.getY() + cat.getBbHeight() * 0.6D, cat.getZ(),
                1, cat.getBbWidth() * 0.4D, cat.getBbHeight() * 0.3D, cat.getBbWidth() * 0.4D, 0.01D);
    }

    private CatBehavior() {}
}
