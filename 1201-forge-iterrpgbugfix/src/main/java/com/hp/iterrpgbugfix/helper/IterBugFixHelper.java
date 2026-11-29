package com.hp.iterrpgbugfix.helper;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.item.CoinPouchItem;
import net.thirdlife.iterrpg.item.MobPlacerItem;
import net.thirdlife.iterrpg.item.NetherBundleItem;
import net.thirdlife.iterrpg.item.SpellBookItem;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.procedures.RingCalculateProcedure;
import net.thirdlife.iterrpg.procedures.StatCalculateProcedure;

import java.util.UUID;

/**
 * Iter RPG Bug Fixes 全局通用安全辅助类（位于 mixin 包外，避免非 mixin 代码触发 IllegalClassLoadError）。
 */
public final class IterBugFixHelper {

    /** 全局共享不可变默认玩家变量实例，消除热路径 .orElse(new PlayerVariables()) 堆分配 */
    public static final IterRpgModVariables.PlayerVariables DEFAULT_PLAYER_VARS = new IterRpgModVariables.PlayerVariables();

    /** 常用实体免伤标签静态缓存 */
    public static final TagKey<EntityType<?>> ENTITY_NOT_DAMAGE =
            TagKey.create(ForgeRegistries.ENTITY_TYPES.getRegistryKey(), new ResourceLocation("iter_rpg", "entity_not_damage"));

    public static final TagKey<EntityType<?>> FORGE_PLAYER_ALLIES =
            TagKey.create(ForgeRegistries.ENTITY_TYPES.getRegistryKey(), new ResourceLocation("forge", "player_allies"));

    public static final TagKey<EntityType<?>> ELEMENTALS =
            TagKey.create(ForgeRegistries.ENTITY_TYPES.getRegistryKey(), new ResourceLocation("iter_rpg", "elementals"));

    /** 停服时清理 IterRpgMod.workQueue 的回调钩子 */
    public static volatile Runnable clearWorkQueueCallback;

    /** 停服时清理静态缓存（如矮人交易池缓存）的回调钩子 */
    public static volatile Runnable clearCachesCallback;

    private IterBugFixHelper() {
    }

    // ==================== MCR-03 安全游戏模式判断（零客户端类引用） ====================

    public static boolean isCreative(Entity entity) {
        return entity instanceof Player player && player.isCreative();
    }

    public static boolean isSpectator(Entity entity) {
        return entity instanceof Player player && player.isSpectator();
    }

    public static boolean isSurvival(Entity entity) {
        if (entity instanceof ServerPlayer sp) {
            return sp.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
        }
        return entity instanceof Player p && !p.isCreative() && !p.isSpectator();
    }

    public static boolean isAdventure(Entity entity) {
        if (entity instanceof ServerPlayer sp) {
            return sp.gameMode.getGameModeForPlayer() == GameType.ADVENTURE;
        }
        return false;
    }

    public static boolean isSurvivalOrAdventure(Entity entity) {
        if (entity instanceof ServerPlayer sp) {
            GameType gt = sp.gameMode.getGameModeForPlayer();
            return gt == GameType.SURVIVAL || gt == GameType.ADVENTURE;
        }
        return entity instanceof Player p && !p.isCreative() && !p.isSpectator();
    }

    public static boolean isRealServerPlayer(Entity entity) {
        return entity instanceof ServerPlayer sp && !(sp instanceof FakePlayer) && sp.connection != null;
    }

    // ==================== MCR-04 零堆分配玩家变量查询 ====================

    public static IterRpgModVariables.PlayerVariables getPlayerVarsOrDefault(Entity entity) {
        if (entity == null) {
            return DEFAULT_PLAYER_VARS;
        }
        return entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null)
                .orElse(DEFAULT_PLAYER_VARS);
    }

    // ==================== MCR-06 便携容器防套娃判断 ====================

    public static boolean isPortableContainerItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (item instanceof CoinPouchItem
                || item instanceof NetherBundleItem
                || item instanceof SpellBookItem
                || item instanceof MobPlacerItem) {
            return true;
        }
        if (!item.canFitInsideContainerItems()) {
            return true;
        }
        if (item instanceof BlockItem blockItem && blockItem.getBlock() instanceof ShulkerBoxBlock) {
            return true;
        }
        return stack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).isPresent();
    }

    // ==================== MCR-22 只读 NBT 访问（永不污染 ItemStack.EMPTY 或干净物品） ====================

    public static double getTagDouble(ItemStack stack, String key, double fallback) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return fallback;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(key) ? tag.getDouble(key) : fallback;
    }

    public static String getTagString(ItemStack stack, String key) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) {
            return "";
        }
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getString(key) : "";
    }

    // ==================== MCR-23 服务端安全扣耐久 ====================

    public static void safeDamageItem(ItemStack stack, int amount, Entity holder, InteractionHand hand) {
        if (stack == null || stack.isEmpty() || amount <= 0 || holder == null || holder.level().isClientSide()) {
            return;
        }
        if (holder instanceof Player player && player.getAbilities().instabuild) {
            return;
        }
        if (holder instanceof LivingEntity living) {
            stack.hurtAndBreak(amount, living, e -> {
                if (hand != null) {
                    e.broadcastBreakEvent(hand);
                }
            });
        }
    }

    // ==================== MCR-26 属性安全读取与瞬态修饰符去噪更新 ====================

    public static double safeGetAttributeValue(Entity entity, Attribute attr, double fallback) {
        if (!(entity instanceof LivingEntity living) || attr == null) {
            return fallback;
        }
        AttributeInstance inst = living.getAttribute(attr);
        return inst != null ? inst.getValue() : fallback;
    }

    public static void applyTransientModifier(
            LivingEntity living,
            Attribute attr,
            UUID uuid,
            String name,
            double value,
            AttributeModifier.Operation op) {
        if (living == null || attr == null || uuid == null) {
            return;
        }
        AttributeInstance inst = living.getAttribute(attr);
        if (inst == null) {
            return;
        }
        AttributeModifier existing = inst.getModifier(uuid);
        if (Math.abs(value) < 1.0E-9) {
            if (existing != null) {
                inst.removeModifier(uuid);
            }
            return;
        }
        if (existing != null && existing.getOperation() == op && Math.abs(existing.getAmount() - value) < 1.0E-9) {
            return;
        }
        if (existing != null) {
            inst.removeModifier(uuid);
        }
        inst.addTransientModifier(new AttributeModifier(uuid, name, value, op));
    }

    /**
     * 在玩家登录、重生或切换维度后于服务端统一重算四维属性与全部 27 枚宝石戒指加成，
     * 修复 addTransientModifier 重登/重生后 100% 蒸发失效问题。
     */
    public static void recalculatePlayerStatsAndRings(Player player) {
        if (player == null || player.level().isClientSide() || player instanceof FakePlayer) {
            return;
        }
        try {
            StatCalculateProcedure.execute(player);
        } catch (Throwable ignored) {
        }
        try {
            RingCalculateProcedure.execute(player);
        } catch (Throwable ignored) {
        }
    }

    // ==================== MCR-27 药水防风暴施加/安全移除 ====================

    public static void addOrRefreshEffect(
            LivingEntity entity,
            MobEffect effect,
            int duration,
            int amplifier,
            boolean ambient,
            boolean visible,
            int refreshThreshold) {
        if (entity == null || effect == null || entity.level().isClientSide()) {
            return;
        }
        MobEffectInstance current = entity.getEffect(effect);
        if (current == null || current.getAmplifier() < amplifier || current.getDuration() <= refreshThreshold) {
            entity.addEffect(new MobEffectInstance(effect, duration, amplifier, ambient, visible));
        }
    }

    public static void safeRemoveEffect(LivingEntity entity, MobEffect effect) {
        if (entity == null || effect == null || entity.level().isClientSide()) {
            return;
        }
        if (entity.hasEffect(effect)) {
            entity.removeEffect(effect);
        }
    }

    // ==================== MCR-31 进度安全授予 ====================

    public static void safeGrantAdvancement(Entity entity, String advancementId) {
        if (!(entity instanceof ServerPlayer player) || player instanceof FakePlayer) {
            return;
        }
        ResourceLocation rl = ResourceLocation.tryParse(advancementId);
        if (rl == null || player.server == null) {
            return;
        }
        Advancement adv = player.server.getAdvancements().getAdvancement(rl);
        if (adv == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(adv);
        if (!progress.isDone()) {
            for (String criteria : progress.getRemainingCriteria()) {
                player.getAdvancements().award(adv, criteria);
            }
        }
    }

    // ==================== MCR-32 统一 AOE 合法伤害目标过滤 ====================

    public static boolean canDamageLiving(Entity target, Entity attacker) {
        if (!(target instanceof LivingEntity living) || !living.isAlive() || living.isRemoved()) {
            return false;
        }
        if (target == attacker) {
            return false;
        }
        if (target.getType().is(ENTITY_NOT_DAMAGE)) {
            return false;
        }
        if (target instanceof Player p && (p.isCreative() || p.isSpectator())) {
            return false;
        }
        if (attacker instanceof Player && target instanceof TamableAnimal tamable && tamable.isTame()) {
            return false;
        }
        return true;
    }

    // ==================== MCR-66 合成保留物品保留附魔/命名/NBT ====================

    /**
     * 修复合成保留物品构造白板 new ItemStack(this) 导致附魔、自定义命名与 NBT 全部清空的缺陷（MCR-66）。
     * 返回保留全部附魔、自定义命名与 NBT 的单件副本；当 consumeDurability 为 true 且非 Unbreakable 时增加 1 点损耗，
     * 损耗达到或超过最大耐久时返回空栈。
     */
    public static ItemStack preserveCraftingRemainingItem(ItemStack itemstack, boolean consumeDurability) {
        if (itemstack == null || itemstack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = itemstack.copy();
        copy.setCount(1);
        if (consumeDurability) {
            boolean unbreakable = copy.hasTag() && copy.getTag() != null && copy.getTag().getBoolean("Unbreakable");
            if (!unbreakable) {
                int maxDamage = copy.getMaxDamage();
                if (maxDamage > 0) {
                    int nextDamage = copy.getDamageValue() + 1;
                    if (nextDamage >= maxDamage) {
                        return ItemStack.EMPTY;
                    }
                    copy.setDamageValue(nextDamage);
                }
            }
        }
        return copy;
    }
}
