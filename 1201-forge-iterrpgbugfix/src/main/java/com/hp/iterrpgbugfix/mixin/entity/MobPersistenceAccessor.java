package com.hp.iterrpgbugfix.mixin.entity;

import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问器：允许清理非 Boss 实体构造函数中误设的持久化标记。
 */
@Mixin(Mob.class)
public interface MobPersistenceAccessor {
    @Accessor("persistenceRequired")
    void iter$setPersistenceRequired(boolean persistenceRequired);
}
