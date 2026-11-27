package com.hp.iterrpgbugfix.mixin.entity;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterEntityRegistrationHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.RegistryObject;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 MCR-14 与 MCR-44：统一收敛全部 77 个实体的追踪区块数、29 个投射物更新间隔，
 * 并修正全部错配的 MobCategory（3 哥布林改 MONSTER、矮人/Mudkin 改 CREATURE、光环/技能/调试实体改 MISC）。
 */
@Mixin(value = IterRpgModEntities.class, remap = false)
public abstract class IterRpgModEntitiesMixin {

    @Inject(method = "register", at = @At("HEAD"))
    private static <T extends Entity> void iter$fixEntityRegistration(
            String registryName,
            EntityType.Builder<T> entityTypeBuilder,
            CallbackInfoReturnable<RegistryObject<EntityType<T>>> cir
    ) {
        if (!IterBugFixConfig.isEntitiesAndProjectilesEnabled() || registryName == null || entityTypeBuilder == null) {
            return;
        }
        EntityTypeBuilderAccessor accessor = (EntityTypeBuilderAccessor) entityTypeBuilder;

        MobCategory targetCategory = IterEntityRegistrationHelper.getCategoryOverride(registryName);
        if (targetCategory != null && accessor.iter$getCategory() != targetCategory) {
            accessor.iter$setCategory(targetCategory);
            accessor.iter$setCanSpawnFarFromPlayer(targetCategory == MobCategory.CREATURE || targetCategory == MobCategory.MISC);
        }

        Integer targetTrackingChunks = IterEntityRegistrationHelper.getTrackingRangeOverride(registryName);
        if (targetTrackingChunks != null) {
            // 同步覆写 Forge trackingRangeSupplier 与原版 clientTrackingRange 字段
            entityTypeBuilder.setTrackingRange(targetTrackingChunks);
            entityTypeBuilder.clientTrackingRange(targetTrackingChunks);
            accessor.iter$setClientTrackingRange(targetTrackingChunks);
        }

        Integer targetUpdateInterval = IterEntityRegistrationHelper.getUpdateIntervalOverride(registryName);
        if (targetUpdateInterval != null) {
            // 同步覆写 Forge updateIntervalSupplier 与原版 updateInterval 字段
            entityTypeBuilder.setUpdateInterval(targetUpdateInterval);
            entityTypeBuilder.updateInterval(targetUpdateInterval);
            accessor.iter$setUpdateInterval(targetUpdateInterval);
        }
    }
}
