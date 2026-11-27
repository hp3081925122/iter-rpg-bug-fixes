package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.thirdlife.iterrpg.procedures.MagmanumOreVileProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 MagmanumOreVileProcedure：
 * 1. 移除 2 处 MCR-03 客户端 Minecraft.getInstance() 匿名类；
 * 2. 尊重精准采集（Silk Touch）与仅服务端守卫；
 * 3. 点燃范围限定为 LivingEntity.class，防止当场把刚挖出的矿石掉落物烧毁。
 */
@Mixin(value = MagmanumOreVileProcedure.class, remap = false)
public abstract class MagmanumOreVileProcedureMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void iterrpgbugfix$safeMagmanumOreVile(
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci) {
        if (!IterBugFixConfig.isDedicatedServerFixesEnabled() && !IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        ci.cancel();
        if (entity == null || !(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!IterBugFixHelper.isSurvivalOrAdventure(entity)) {
            return;
        }
        if (entity instanceof LivingEntity living
                && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, living.getMainHandItem()) > 0) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 0.5, z + 0.5, 8, 0.3, 0.3, 0.3, 0.15);
        serverLevel.explode(null, x + 0.5, y + 0.5, z + 0.5, 2.0F, Level.ExplosionInteraction.NONE);
        Vec3 center = new Vec3(x + 0.5, y + 0.5, z + 0.5);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(3.0))) {
            if (!target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                target.setSecondsOnFire(10);
            }
        }
    }
}
