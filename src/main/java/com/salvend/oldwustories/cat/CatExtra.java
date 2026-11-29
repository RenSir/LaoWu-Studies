package com.salvend.oldwustories.cat;

import java.util.UUID;

import net.minecraft.world.entity.vehicle.AbstractMinecart;

/**
 * 单只猫的服务端私有数据。
 *
 * <p>这些字段只在服务端读写，客户端渲染完全用不到，因此不占用实体同步数据
 * （每 tick 变化的计时器若走同步通道，会持续产生无意义的同步包）。
 * 实体卸载重建时随对象一起丢弃，行为状态回到常态，这是预期行为。
 */
public final class CatExtra {

    /** 结对对象的 UUID，{@code null} 表示无。存对象而非字符串，避免每 tick 解析。 */
    public UUID partnerUuid;
    /** 当前状态的计时器：含义随状态而定（哈气剩余时长、对峙剩余时长、撼地掌剩余帧）。 */
    public int actionTimer;
    /** 缠斗时的出手间隔。 */
    public int attackCooldown;
    /** 撼地掌的全局冷却，避免缠斗中连续出掌。 */
    public int palmCooldown;
    /** 特殊个体的当前目标 UUID，{@code null} 表示无。 */
    public UUID targetUuid;
    /** 上次重算目标的 tickCount，用于节流。 */
    public int targetTick = -100;
    /** 最近一次播放音效的 tickCount，用于节流。 */
    public int soundTick = -10_000;
    /** 当前音效通道的标记，切换状态时重置节流。 */
    public CatState soundState = CatState.COMMON;
    public AbstractMinecart minecartTarget;
    public int flatTicks;
    /** 被改名为特殊个体前的生命上限基准值，{@code 0} 表示从未变过。 */
    public double maodieBaseHealth;
    /** 首次行为 tick 诊断日志是否已输出。 */
    public boolean loggedFirstTick;

    /** 是否存在结对对象。 */
    public boolean hasPartner() {
        return this.partnerUuid != null;
    }

    /** 清空结对，同时复位与结对相关的计时器。 */
    public void clearPartner() {
        this.partnerUuid = null;
        this.actionTimer = 0;
        this.attackCooldown = 0;
    }
}
