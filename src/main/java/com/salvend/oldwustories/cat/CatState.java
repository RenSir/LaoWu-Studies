package com.salvend.oldwustories.cat;

/**
 * 猫的行为状态。
 *
 * <p>野生猫相遇后的完整链条：
 * {@link #HISSING} 炸毛哈气 → {@link #ANGRY} 弓背逼近 → {@link #PAIRING} 贴身对峙
 * → {@link #BATTLE} 缠斗 → {@link #RECOVERY} 力竭回血 → 回到 {@link #BATTLE}；
 * {@link #HITGROUND} 是缠斗中穿插的撼地掌动作，结束后回到缠斗。
 *
 * <p>状态由服务端写入并同步给客户端，客户端据此切换模型。
 */
public enum CatState {

    /** 常态：沿用原版模型与原版 AI。 */
    COMMON,
    /** 炸毛哈气：弓背压低、转头对视、间歇播哈气声。 */
    HISSING,
    /** 愤怒：弓背逼近对方，低吼。 */
    ANGRY,
    /** 对峙：贴身站定，蓄势。 */
    PAIRING,
    /** 缠斗：互相咬尾、间歇互咬，可能穿插撼地掌。 */
    BATTLE,
    /** 力竭回血：绿色发光、生命恢复、缓慢，回到八成血后继续缠斗。 */
    RECOVERY,
    /** 撼地掌：短促的蓄力出掌动作。 */
    HITGROUND,
    /** 与矿车接触后压扁，计时结束后恢复。 */
    FLAT;

    private static final CatState[] VALUES = values();

    public static CatState fromInt(int value) {
        return value >= 0 && value < VALUES.length ? VALUES[value] : COMMON;
    }
}
