package com.hp.iterrpgbugfix.mixin.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 访问器：在实体注册阶段修改 EntityType.Builder 的分类、追踪区块数、更新间隔与远距存在标记。
 */
@Mixin(EntityType.Builder.class)
public interface EntityTypeBuilderAccessor {
    @Accessor("category")
    MobCategory iter$getCategory();

    @Mutable
    @Accessor("category")
    void iter$setCategory(MobCategory category);

    @Accessor("clientTrackingRange")
    void iter$setClientTrackingRange(int range);

    @Accessor("updateInterval")
    void iter$setUpdateInterval(int interval);

    @Accessor("canSpawnFarFromPlayer")
    void iter$setCanSpawnFarFromPlayer(boolean canSpawnFarFromPlayer);
}
