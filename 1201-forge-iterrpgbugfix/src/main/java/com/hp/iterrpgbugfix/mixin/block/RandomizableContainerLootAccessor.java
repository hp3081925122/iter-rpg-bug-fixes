package com.hp.iterrpgbugfix.mixin.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

/**
 * 访问器：只读检查随机战利品容器方块实体是否仍挂载未解包的战利品表（用于 MCR-63 保护与测试）。
 */
@Mixin(RandomizableContainerBlockEntity.class)
public interface RandomizableContainerLootAccessor {

    @Accessor("lootTable")
    @Nullable
    ResourceLocation iter$getLootTable();
}
