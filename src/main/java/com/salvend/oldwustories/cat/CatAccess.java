package com.salvend.oldwustories.cat;

import net.minecraft.world.entity.animal.Cat;

/**
 * 把 {@link CatExtra} 挂到原版猫实体上的访问口。
 *
 * <p>由 mixin 实现并注入一个私有字段，避免为服务端私有数据占用同步数据槽位。
 */
public interface CatAccess {

    CatExtra oldwustories$extra();

    static CatExtra of(Cat cat) {
        return ((CatAccess) cat).oldwustories$extra();
    }
}
