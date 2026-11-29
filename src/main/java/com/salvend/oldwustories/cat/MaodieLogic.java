package com.salvend.oldwustories.cat;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.salvend.oldwustories.OldWuStories;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 特殊个体：被命名牌改名为 {@code maodie} 的猫。
 *
 * <p>与普通猫完全不同的一套行为：
 * <ul>
 *   <li>生命上限 325，视觉放大 1.5 倍；</li>
 *   <li>优先攻击视野内最近的玩家，没有玩家时攻击视野内最近的生物；</li>
 *   <li>近战伤害 10~20，命中时两成概率中毒、一成概率中毒加凋零；</li>
 *   <li>生命降到 180 以下进入狂暴：背后浮现红色圆环，攻速翻倍，并周期性掀起冲击波；</li>
 *   <li>屏幕上方显示血条，离开维度的玩家会自动从观察者列表里摘除。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = OldWuStories.MOD_ID)
public final class MaodieLogic {

    public static final String NAME = "maodie";

    public static final double MAX_HEALTH = 325.0D;
    public static final double RAGE_THRESHOLD = 180.0D;
    public static final float VISUAL_SCALE = 1.5F;

    public static final double TARGET_RANGE = 32.0D;
    public static final double ATTACK_RANGE_SQR = 9.0D;
    public static final float MIN_DAMAGE = 10.0F;
    public static final float MAX_DAMAGE = 20.0F;
    public static final float POISON_CHANCE = 0.2F;
    public static final float COMBO_CHANCE = 0.1F;

    /** 攻击后换用怒容贴图的持续时长。 */
    public static final int HAQI_TICKS = 12;

    /** 狂暴冲击波：间隔、范围、伤害。 */
    public static final int WAVE_INTERVAL = 30;
    public static final double WAVE_RANGE = 4.0D;
    public static final float WAVE_DAMAGE = 6.0F;

    private static final int MELEE_MIN_DELAY = 20;
    private static final int MELEE_MAX_DELAY = 40;
    private static final int RAGE_MIN_DELAY = 10;
    private static final int RAGE_MAX_DELAY = 20;
    private static final int WANDER_INTERVAL = 40;
    private static final double WANDER_RADIUS = 8.0D;
    /** 目标重算间隔：范围内的实体查询开销大，不必每 tick 做。 */
    private static final int TARGET_REFRESH = 10;
    /** 身后圆环的粒子发射间隔。 */
    private static final int RING_INTERVAL = 3;
    /** 血条心跳的扫描间隔。 */
    private static final int BOSS_BAR_SWEEP_INTERVAL = 20;
    private static final double BOSS_BAR_RANGE_SQR = 128.0D * 128.0D;

    private static final Map<UUID, ServerBossEvent> BOSS_EVENTS = new HashMap<>();
    private static int bossBarSweepTick;

    public static boolean isMaodie(Cat cat) {
        return cat.hasCustomName() && NAME.equals(cat.getCustomName().getString());
    }

    public static boolean isRaging(Cat cat) {
        return cat.getHealth() <= RAGE_THRESHOLD;
    }

    /** 是否处于出手瞬间的怒容贴图期。 */
    public static boolean isHaqi(Cat cat) {
        int animTick = CatData.getAnimTick(cat);
        if (animTick <= 0) {
            return false;
        }
        int elapsed = cat.tickCount - animTick;
        return elapsed >= 0 && elapsed < HAQI_TICKS;
    }

    public static void tick(ServerLevel level, Cat cat) {
        if (!cat.isAlive()) {
            removeBossBar(cat);
            return;
        }
        applyBaseStats(cat);
        ensureBossBar(level, cat);

        CatExtra extra = CatAccess.of(cat);
        if (extra.attackCooldown > 0) {
            extra.attackCooldown--;
        }

        spawnRing(level, cat, isRaging(cat));

        LivingEntity target = currentTarget(cat, extra);
        if (target == null) {
            wander(cat);
            return;
        }

        if (cat.distanceToSqr(target) > ATTACK_RANGE_SQR) {
            cat.getNavigation().moveTo(target, 1.1D);
            cat.getLookControl().setLookAt(target, 30.0F, 30.0F);
            return;
        }

        cat.getNavigation().stop();
        cat.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (extra.attackCooldown > 0) {
            return;
        }
        meleeAttack(level, cat, target);
    }

    /** 被改名回来、死亡或卸载时都要清掉血条。 */
    public static void removeBossBar(Cat cat) {
        if (BOSS_EVENTS.isEmpty()) {
            return;
        }
        ServerBossEvent event = BOSS_EVENTS.remove(cat.getUUID());
        if (event != null) {
            event.removeAllPlayers();
        }
    }

    /**
     * 实体离开世界时清掉血条。
     *
     * <p>卸载或跨维度的猫不会再走 tick，只靠 tick 内的收尾清理不到它们，
     * 血条会一直挂在玩家屏幕上。
     */
    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof Cat cat) {
            removeBossBar(cat);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        removeBossBarViewer((ServerPlayer) event.getEntity());
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        removeBossBarViewer((ServerPlayer) event.getEntity());
    }

    private static void removeBossBarViewer(ServerPlayer player) {
        for (ServerBossEvent bossBar : BOSS_EVENTS.values()) {
            bossBar.removePlayer(player);
        }
    }

    /** 补查停止 tick 的耄耋和离开范围的观看者。 */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BOSS_EVENTS.isEmpty()) {
            return;
        }
        if (++bossBarSweepTick < BOSS_BAR_SWEEP_INTERVAL) {
            return;
        }
        bossBarSweepTick = 0;
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<UUID, ServerBossEvent>> iterator = BOSS_EVENTS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, ServerBossEvent> entry = iterator.next();
            Cat cat = findMaodie(server, entry.getKey());
            if (cat == null) {
                entry.getValue().removeAllPlayers();
                iterator.remove();
            } else {
                pruneBossBarViewers(cat, entry.getValue());
            }
        }
    }

    private static Cat findMaodie(MinecraftServer server, UUID uuid) {
        for (ServerLevel level : server.getAllLevels()) {
            if (level.getEntity(uuid) instanceof Cat cat && cat.isAlive() && isMaodie(cat)) {
                return cat;
            }
        }
        return null;
    }


    // ---------- 内部 ----------

    private static void applyBaseStats(Cat cat) {
        AttributeInstance maxHealth = cat.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth == null) {
            return;
        }
        CatExtra extra = CatAccess.of(cat);
        if (extra.maodieBaseHealth <= 0.0D) {
            // 首次转化：记下原本的上限，补满血
            extra.maodieBaseHealth = maxHealth.getBaseValue();
            maxHealth.setBaseValue(MAX_HEALTH);
            cat.setHealth(cat.getMaxHealth());
            return;
        }
        if (maxHealth.getBaseValue() != MAX_HEALTH) {
            // 上限被外部改动：只纠正上限，不补血，避免反复回满
            maxHealth.setBaseValue(MAX_HEALTH);
            if (cat.getHealth() > cat.getMaxHealth()) {
                cat.setHealth(cat.getMaxHealth());
            }
        }
    }

    /** 改名不再是特殊个体时，把生命上限还原成转化前的值。 */
    public static void restoreIfRenamed(Cat cat) {
        CatExtra extra = CatAccess.of(cat);
        if (extra.maodieBaseHealth <= 0.0D || isMaodie(cat)) {
            return;
        }
        AttributeInstance maxHealth = cat.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(extra.maodieBaseHealth);
            if (cat.getHealth() > cat.getMaxHealth()) {
                cat.setHealth(cat.getMaxHealth());
            }
        }
        extra.maodieBaseHealth = 0.0D;
    }

    private static void ensureBossBar(ServerLevel level, Cat cat) {
        ServerBossEvent event = BOSS_EVENTS.computeIfAbsent(cat.getUUID(), id ->
                new ServerBossEvent(Component.translatable("entity.laowu_studies.maodie"),
                        BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
        float ratio = Math.max(0.0F, Math.min(1.0F, cat.getHealth() / cat.getMaxHealth()));
        event.setProgress(ratio);

        pruneBossBarViewers(cat, event);
        for (ServerPlayer player : level.players()) {
            if (canSeeBossBar(cat, player)) {
                event.addPlayer(player);
            }
        }
    }

    private static void pruneBossBarViewers(Cat cat, ServerBossEvent bossBar) {
        for (ServerPlayer player : List.copyOf(bossBar.getPlayers())) {
            if (!canSeeBossBar(cat, player)) {
                bossBar.removePlayer(player);
            }
        }
    }

    private static boolean canSeeBossBar(Cat cat, ServerPlayer player) {
        return player.level() == cat.level() && player.distanceToSqr(cat) <= BOSS_BAR_RANGE_SQR;
    }


    /**
     * 当前目标：按间隔重算并缓存，避免每 tick 做两次范围实体查询。
     *
     * <p>缓存里存 UUID 而不是实体引用，防止已卸载的实体被这条链拖住无法回收。
     */
    private static LivingEntity currentTarget(Cat cat, CatExtra extra) {
        if (cat.tickCount - extra.targetTick >= TARGET_REFRESH) {
            extra.targetTick = cat.tickCount;
            LivingEntity picked = findTarget(cat);
            extra.targetUuid = picked == null ? null : picked.getUUID();
            return picked;
        }
        if (extra.targetUuid == null) {
            return null;
        }
        if (!(cat.level() instanceof ServerLevel level)) {
            return null;
        }
        return level.getEntity(extra.targetUuid) instanceof LivingEntity living && living.isAlive()
                ? living
                : null;
    }

    private static LivingEntity findTarget(Cat cat) {
        Player player = findNearestPlayer(cat);
        if (player != null) {
            return player;
        }
        return findNearestLiving(cat);
    }

    private static Player findNearestPlayer(Cat cat) {
        double limitSqr = TARGET_RANGE * TARGET_RANGE;
        List<Player> players = cat.level().getEntitiesOfClass(Player.class,
                new AABB(cat.blockPosition()).inflate(TARGET_RANGE),
                player -> player.isAlive()
                        && !player.isCreative()
                        && !player.isSpectator()
                        && cat.hasLineOfSight(player)
                        && cat.distanceToSqr(player) <= limitSqr);
        if (players.isEmpty()) {
            return null;
        }
        return players.stream().min(Comparator.comparingDouble(cat::distanceToSqr)).orElse(null);
    }

    private static LivingEntity findNearestLiving(Cat cat) {
        double limitSqr = TARGET_RANGE * TARGET_RANGE;
        List<LivingEntity> entities = cat.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(cat.blockPosition()).inflate(TARGET_RANGE),
                entity -> entity != cat
                        && entity.isAlive()
                        && !(entity instanceof ArmorStand)
                        && !(entity instanceof Player)
                        && !(entity instanceof Cat other && isMaodie(other))
                        && cat.hasLineOfSight(entity)
                        && cat.distanceToSqr(entity) <= limitSqr);
        if (entities.isEmpty()) {
            return null;
        }
        return entities.stream().min(Comparator.comparingDouble(cat::distanceToSqr)).orElse(null);
    }

    /**
     * 一次近战出手：伤害在 {@link #MIN_DAMAGE}～{@link #MAX_DAMAGE} 之间取随机值，
     * 命中后按概率附加状态效果，并把下次出手的冷却按是否狂暴分两档写回 {@link CatExtra}，
     * 由 {@link #tick} 逐 tick 递减。狂暴时每次出手都会附带一发冲击波。
     *
     * <p>不挂原版近战目标，是因为出手时机必须同时对齐缠斗状态机与同步给客户端的
     * 动画触发 tick，交给实体 AI 会把这三者拆成互不知情的三条线。
     */
    private static void meleeAttack(ServerLevel level, Cat cat, LivingEntity target) {
        float damage = MIN_DAMAGE + cat.getRandom().nextFloat() * (MAX_DAMAGE - MIN_DAMAGE);
        target.hurt(cat.damageSources().mobAttack(cat), damage);
        applyAttackEffects(cat, target);

        level.sendParticles(ParticleTypes.EXPLOSION,
                cat.getX(), cat.getY() + cat.getBbHeight() * 0.5D, cat.getZ(),
                2, 0.4D, 0.4D, 0.4D, 0.1D);

        CatExtra extra = CatAccess.of(cat);
        CatData.setAnimTick(cat, cat.tickCount);
        extra.attackCooldown = isRaging(cat)
                ? RAGE_MIN_DELAY + cat.getRandom().nextInt(RAGE_MAX_DELAY - RAGE_MIN_DELAY + 1)
                : MELEE_MIN_DELAY + cat.getRandom().nextInt(MELEE_MAX_DELAY - MELEE_MIN_DELAY + 1);

        if (isRaging(cat)) {
            shockWave(level, cat);
        }
    }

    /**
     * 命中后的附加效果：用一次随机数分三档——同时中毒与凋零、只中毒、无事。
     *
     * <p>刻意只取一次随机数而不做两次独立判定，这样实际触发率就等于标称的
     * {@link #COMBO_CHANCE} 与 {@link #POISON_CHANCE}，不会因为概率叠乘而高于预期。
     */
    private static void applyAttackEffects(Cat cat, LivingEntity target) {
        float roll = cat.getRandom().nextFloat();
        if (roll < COMBO_CHANCE) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1), cat);
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1), cat);
        } else if (roll < POISON_CHANCE + COMBO_CHANCE) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1), cat);
        }
    }

    /** 狂暴时的冲击波：以自身为圆心的范围伤害，不破坏方块。 */
    private static void shockWave(ServerLevel level, Cat cat) {
        if (cat.tickCount % WAVE_INTERVAL != 0) {
            return;
        }
        AABB area = cat.getBoundingBox().inflate(WAVE_RANGE);
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != cat && entity.isAlive()
                        && !(entity instanceof Cat other && isMaodie(other)))) {
            victim.hurt(cat.damageSources().mobAttack(cat), WAVE_DAMAGE);
        }
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                cat.getX(), cat.getY() + 0.2D, cat.getZ(),
                1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    /** 无目标时在自身周围小范围随机游走；按间隔触发，避免每 tick 重设导航目标。 */
    private static void wander(Cat cat) {
        if (cat.tickCount % WANDER_INTERVAL != 0) {
            return;
        }
        double angle = cat.getRandom().nextDouble() * Math.PI * 2.0D;
        double radius = WANDER_RADIUS * (0.25D + cat.getRandom().nextDouble() * 0.75D);
        cat.getNavigation().moveTo(
                cat.getX() + Math.cos(angle) * radius,
                cat.getY(),
                cat.getZ() + Math.sin(angle) * radius,
                1.0D);
    }

    /** 身后的竖直粒子圆环：常态是暖色，狂暴转为红色且更大。 */
    private static void spawnRing(ServerLevel level, Cat cat, boolean raging) {
        if (cat.tickCount % RING_INTERVAL != 0) {
            return;
        }
        int color = raging ? 0xFF0000 : 0xCCA675;
        int count = raging ? 8 : 6;
        double radius = raging ? 1.6D : 1.0D;
        double distance = raging ? 1.4D : 1.2D;
        double height = raging ? 1.1D : 1.0D;

        var look = cat.getLookAngle();
        double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
        double behindX = horizontal < 1.0E-4D ? 0.0D : -look.x / horizontal;
        double behindZ = horizontal < 1.0E-4D ? 1.0D : -look.z / horizontal;
        double rightX = -behindZ;
        double rightZ = behindX;

        double centerX = cat.getX() + behindX * distance;
        double centerY = cat.getY() + height;
        double centerZ = cat.getZ() + behindZ * distance;

        org.joml.Vector3f dustColor = new org.joml.Vector3f(
                ((color >> 16) & 0xFF) / 255.0F,
                ((color >> 8) & 0xFF) / 255.0F,
                (color & 0xFF) / 255.0F);
        var dust = new net.minecraft.core.particles.DustParticleOptions(dustColor, 1.0F);

        for (int i = 0; i < count; i++) {
            double theta = cat.getRandom().nextDouble() * Math.PI * 2.0D;
            double r = radius * (0.85D + cat.getRandom().nextDouble() * 0.3D);
            double cos = Math.cos(theta) * r;
            double sin = Math.sin(theta) * r;
            level.sendParticles(dust,
                    centerX + rightX * cos, centerY + sin, centerZ + rightZ * cos,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private MaodieLogic() {}
}
