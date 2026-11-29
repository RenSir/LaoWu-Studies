package com.salvend.oldwustories.cat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.animal.Cat;

/**
 * 猫的行为状态的同步数据。
 *
 * <p>只同步客户端渲染真正需要的两项，其余计时器放在 {@link CatExtra} 里：
 * <ul>
 *   <li>{@link #STATE} —— 状态序号，决定使用哪套模型；</li>
 *   <li>{@link #ANIM_TICK} —— 一次性动作的触发 tickCount，撼地掌动画据此算播放进度。</li>
 * </ul>
 */
public final class CatData {

    public static final EntityDataAccessor<Integer> STATE =
            SynchedEntityData.defineId(Cat.class, EntityDataSerializers.INT);

    public static final EntityDataAccessor<Integer> ANIM_TICK =
            SynchedEntityData.defineId(Cat.class, EntityDataSerializers.INT);

    /**
     * 强制类初始化：两个槽位必须在任何猫实体登记同步数据之前完成 {@code defineId} 注册，
     * 否则同步数据的槽位编号会落在实体数据表之外。
     */
    public static void init() {
        if (STATE == null || ANIM_TICK == null) {
            throw new IllegalStateException("Cat synched data accessors not initialized");
        }
    }

    public static void define(Cat cat) {
        SynchedEntityData data = cat.getEntityData();
        data.define(STATE, CatState.COMMON.ordinal());
        data.define(ANIM_TICK, 0);
    }

    public static CatState getState(Cat cat) {
        return CatState.fromInt(cat.getEntityData().get(STATE));
    }

    public static void setState(Cat cat, CatState state) {
        cat.getEntityData().set(STATE, state.ordinal());
    }

    public static int getAnimTick(Cat cat) {
        return cat.getEntityData().get(ANIM_TICK);
    }

    public static void setAnimTick(Cat cat, int tick) {
        cat.getEntityData().set(ANIM_TICK, tick);
    }

    private CatData() {}
}
