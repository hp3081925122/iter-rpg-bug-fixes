package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.thirdlife.iterrpg.entity.BlobEntity;
import net.thirdlife.iterrpg.entity.DamageTestEntity;
import net.thirdlife.iterrpg.entity.DemonspineEntity;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import net.thirdlife.iterrpg.entity.EarthBoulderEntity;
import net.thirdlife.iterrpg.entity.ForestVinesEntity;
import net.thirdlife.iterrpg.entity.GrimBoulderEntity;
import net.thirdlife.iterrpg.entity.VoidPortalEntity;
import net.thirdlife.iterrpg.entity.WindswirlEntity;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 修复 MCR-14：防止友好交易矮人 NPC 与 8 个继承 Monster 的技能体/调试木桩在和平模式下生成即秒删。
 */
@Mixin({
        DwarfEntity.class,
        BlobEntity.class,
        DamageTestEntity.class,
        DemonspineEntity.class,
        EarthBoulderEntity.class,
        ForestVinesEntity.class,
        GrimBoulderEntity.class,
        VoidPortalEntity.class,
        WindswirlEntity.class
})
public abstract class PeacefulNonDespawnMixin extends Monster {
    protected PeacefulNonDespawnMixin(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        if (IterBugFixConfig.isEntitiesAndProjectilesEnabled()) {
            return false;
        }
        return super.shouldDespawnInPeaceful();
    }
}
