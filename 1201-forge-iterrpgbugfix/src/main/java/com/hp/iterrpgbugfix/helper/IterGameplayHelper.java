package com.hp.iterrpgbugfix.helper;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.network.IterBugFixNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.IterRpgMod;
import net.thirdlife.iterrpg.entity.*;
import net.thirdlife.iterrpg.init.IterRpgModAttributes;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.init.IterRpgModEnchantments;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import net.thirdlife.iterrpg.init.IterRpgModGameRules;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.init.IterRpgModMobEffects;
import net.thirdlife.iterrpg.init.IterRpgModParticleTypes;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.procedures.*;
import net.thirdlife.iterrpg.world.features.configurations.StructureFeatureConfiguration;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 玩法核心逻辑修复辅助类（战斗、属性与戒指、法术与魔力、装备道具、掉落事件与世界生成）。
 * 严禁在任何方法或导入中引用客户端类。
 */
public final class IterGameplayHelper {

    // ==================== 战斗重入防护锁 ====================
    private static final ThreadLocal<Boolean> IN_AMETRINE_TRIGGER = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_MAGMANUM_VILE = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_HUMIE_BUTCHER = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_RANGED_INCREASE = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_BONUS_DAMAGE = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_ELEMENTAL_ARMOR_PASSIVE = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final ThreadLocal<Boolean> IN_CURSED_VILE = ThreadLocal.withInitial(() -> Boolean.FALSE);

    // ==================== 常用伤害类型与标签缓存 ====================
    private static final ResourceKey<DamageType> ARCANE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iter_rpg", "arcane_damage"));
    private static final ResourceKey<DamageType> BONUS_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iter_rpg", "bonus_damage"));
    private static final ResourceKey<DamageType> MONSTER_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iter_rpg", "monster_damage"));

    private static final TagKey<DamageType> TAG_IGNORE_BONUS =
            TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("forge", "ignore_bonus"));
    private static final TagKey<EntityType<?>> TAG_HUMANOID =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "humanoid"));
    private static final TagKey<EntityType<?>> TAG_MAGIC_PROJECTILES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "magic_projectiles"));
    private static final TagKey<EntityType<?>> TAG_BULLETS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bullets"));
    private static final TagKey<EntityType<?>> TAG_ELEMENTAL_DROPPERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "elemental_droppers"));
    private static final TagKey<EntityType<?>> TAG_UNDEAD =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "undead"));
    private static final TagKey<EntityType<?>> TAG_BOSS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bosses"));
    private static final TagKey<EntityType<?>> TAG_ARTHROPODS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "arthropods"));
    private static final TagKey<EntityType<?>> TAG_DEMONS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "demons"));
    private static final TagKey<EntityType<?>> TAG_GOBLINS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "goblins"));
    private static final TagKey<EntityType<?>> TAG_NETHER_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "nether_mobs"));
    private static final TagKey<EntityType<?>> TAG_END_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "end_mobs"));
    private static final TagKey<EntityType<?>> TAG_WATER_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "water_mobs"));
    private static final TagKey<EntityType<?>> TAG_EARTH_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "earth_mobs"));
    private static final TagKey<EntityType<?>> TAG_AIR_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "air_mobs"));
    private static final TagKey<EntityType<?>> TAG_FIRE_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "fire_mobs"));
    private static final TagKey<EntityType<?>> TAG_VOID_MOBS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "void_mobs"));
    private static final TagKey<EntityType<?>> TAG_NO_COIN_DROP =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "no_coin_drop"));
    private static final TagKey<EntityType<?>> TAG_MOURNERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "mourners"));

    private static final TagKey<Block> TAG_CATACOMBS_MARKER =
            BlockTags.create(new ResourceLocation("iter_rpg", "arthropod_catacombs_marker"));
    private static final TagKey<Block> TAG_FORGE_ORES =
            BlockTags.create(new ResourceLocation("forge", "ores"));
    private static final TagKey<Block> TAG_MINEABLE_HOE =
            BlockTags.create(new ResourceLocation("minecraft", "mineable/hoe"));

    private static final TagKey<Item> TAG_FORGE_BOWS =
            ItemTags.create(new ResourceLocation("forge", "bows"));
    private static final TagKey<Item> TAG_SPELL_ITEMS =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_items"));
    private static final TagKey<Item> TAG_MAGIC_FOCUS =
            ItemTags.create(new ResourceLocation("iter_rpg", "magic_focus"));
    private static final TagKey<Item> TAG_SPELL_SCROLLS =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_scrolls"));
    private static final TagKey<Item> TAG_TIER1_SPELLS =
            ItemTags.create(new ResourceLocation("iter_rpg", "tier1_spells"));
    private static final TagKey<Item> TAG_TIER2_SPELLS =
            ItemTags.create(new ResourceLocation("iter_rpg", "tier2_spells"));
    private static final TagKey<Item> TAG_TIER3_SPELLS =
            ItemTags.create(new ResourceLocation("iter_rpg", "tier3_spells"));
    private static final TagKey<Item> TAG_ELEMENTAL_WEAPONS =
            ItemTags.create(new ResourceLocation("iter_rpg", "elemental_weapons"));
    private static final TagKey<Item> TAG_EARTH_WEAPONS =
            ItemTags.create(new ResourceLocation("iter_rpg", "earth_weapons"));
    private static final TagKey<Item> TAG_WATER_WEAPONS =
            ItemTags.create(new ResourceLocation("iter_rpg", "water_weapons"));
    private static final TagKey<Item> TAG_AIR_WEAPONS =
            ItemTags.create(new ResourceLocation("iter_rpg", "air_weapons"));
    private static final TagKey<Item> TAG_FIRE_WEAPONS =
            ItemTags.create(new ResourceLocation("iter_rpg", "fire_weapons"));
    private static final TagKey<Item> TAG_VOID_WEAPONS =
            ItemTags.create(new ResourceLocation("iter_rpg", "void_weapons"));
    private static final TagKey<Item> TAG_HANDCANNON_AMMO =
            ItemTags.create(new ResourceLocation("iter_rpg", "handcannon_ammo"));
    private static final TagKey<Item> TAG_RAPIERS =
            ItemTags.create(new ResourceLocation("iter_rpg", "rapiers"));

    private static final ResourceKey<ConfiguredFeature<?, ?>> SACRED_TREE_FEATURE =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, new ResourceLocation("iter_rpg", "sacred_tree_feature"));

    private static final ResourceLocation LOOT_GEODE_STONE = new ResourceLocation("iter_rpg", "gameplay/geode_stone");
    private static final ResourceLocation LOOT_GEODE_DEEPSLATE = new ResourceLocation("iter_rpg", "geode_deepslate");
    private static final ResourceLocation LOOT_GEODE_NETHERRACK = new ResourceLocation("iter_rpg", "geode_netherrack");
    private static final ResourceLocation LOOT_GEODE_BLACKSTONE = new ResourceLocation("iter_rpg", "geode_blackstone");
    private static final ResourceLocation LOOT_GEODE_ENDSTONE = new ResourceLocation("iter_rpg", "geode_endstone");

    // ==================== 紫水晶护甲独立冷却 NBT 键 ====================
    private static final String AMETRINE_COOLDOWN_KEY = "iterrpgbugfix_ametrine_trigger_ready_tick";

    // ==================== 节肢墓穴 12 条走廊矩形定义 ====================
    private static final int[][] CATACOMBS_CORRIDOR_SHELLS = new int[][]{
            {-1, 1, -8, 2, 6, -10},
            {9, 1, -1, 11, 6, 2},
            {2, 1, 9, -1, 6, 11},
            {-8, 1, 2, -10, 6, -1},
            {7, 1, 16, 11, 6, 19},
            {-10, 1, 16, -6, 6, 19},
            {-18, 1, 11, -15, 6, 7},
            {-18, 1, -6, -15, 6, -10},
            {16, 1, 11, 19, 6, 7},
            {19, 1, -6, 16, 6, -10},
            {11, 1, -15, 7, 6, -18},
            {-6, 1, -15, -10, 6, -18}
    };

    private static final int[][] CATACOMBS_CORRIDOR_AIRS = new int[][]{
            {0, 3, -8, 1, 5, -10},
            {9, 3, 0, 11, 5, 1},
            {1, 3, 9, 0, 5, 11},
            {-8, 3, 1, -10, 5, 0},
            {7, 3, 17, 11, 5, 18},
            {-10, 3, 17, -6, 5, 18},
            {-17, 3, 11, -16, 5, 7},
            {-17, 3, -6, -16, 5, -10},
            {17, 3, 11, 18, 5, 7},
            {18, 3, -6, 17, 5, -10},
            {11, 3, -16, 7, 5, -17},
            {-6, 3, -16, -10, 5, -17}
    };

    private static final int[][] CATACOMBS_ROOM_OFFSETS = new int[][]{
            {11, -6}, {11, 11}, {-6, 11}, {-23, 11},
            {-23, -6}, {-23, -23}, {-6, -23}, {11, -23}
    };

    // ==================== 全球唯一巨石碑延迟落位控制 ====================
    private static final AtomicBoolean MONOLITH_CHUNK_LISTENER_REGISTERED = new AtomicBoolean(false);
    private static final String MONOLITH_DATA_NAME = "iterrpgbugfix_pending_monoliths";

    private IterGameplayHelper() {
    }

    // ==================== 内部通用工具方法 ====================

    private static DamageSource createDamageSource(LevelAccessor world, ResourceKey<DamageType> type, Entity attacker) {
        Holder<DamageType> holder = world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type);
        return attacker != null ? new DamageSource(holder, attacker) : new DamageSource(holder);
    }

    private static DamageSource createDamageSource(LevelAccessor world, ResourceKey<DamageType> type, Entity direct, Entity attacker) {
        Holder<DamageType> holder = world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type);
        return new DamageSource(holder, direct, attacker);
    }

    private static void playSoundServer(LevelAccessor world, double x, double y, double z, String soundId, SoundSource source, float volume, float pitch) {
        if (world instanceof Level level && !level.isClientSide()) {
            SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundId));
            if (sound != null) {
                level.playSound(null, BlockPos.containing(x, y, z), sound, source, volume, pitch);
            }
        }
    }

    private static void playSoundServer(LevelAccessor world, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch) {
        if (world instanceof Level level && !level.isClientSide() && sound != null) {
            level.playSound(null, BlockPos.containing(x, y, z), sound, source, volume, pitch);
        }
    }

    private static void sendParticlesServer(LevelAccessor world, ParticleOptions particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
        if (world instanceof ServerLevel serverLevel && particle != null) {
            serverLevel.sendParticles(particle, x, y, z, count, dx, dy, dz, speed);
        }
    }

    private static void spawnItemServer(LevelAccessor world, double x, double y, double z, ItemStack stack) {
        if (world instanceof ServerLevel serverLevel && stack != null && !stack.isEmpty()) {
            ItemEntity itemEntity = new ItemEntity(serverLevel, x, y, z, stack);
            itemEntity.setPickUpDelay(10);
            serverLevel.addFreshEntity(itemEntity);
        }
    }

    private static void placeTemplateSafe(ServerLevel level, String templateName, BlockPos pos, int flags) {
        Optional<StructureTemplate> optional = level.getStructureManager().get(new ResourceLocation("iter_rpg", templateName));
        if (optional.isPresent()) {
            StructurePlaceSettings settings = new StructurePlaceSettings()
                    .setRotation(Rotation.NONE)
                    .setMirror(Mirror.NONE)
                    .setIgnoreEntities(false);
            optional.get().placeInWorld(level, pos, pos, settings, level.random, flags);
        }
    }

    private static boolean hasArmorPiece(LivingEntity living, EquipmentSlot slot, Item expected) {
        return living.getItemBySlot(slot).is(expected);
    }

    private static boolean isValidDamageableTarget(Entity target, Entity attacker) {
        return IterBugFixHelper.canDamageLiving(target, attacker);
    }

    private static void fillBox(ServerLevel level, BlockPos origin, int[] coords, BlockState state) {
        int minX = origin.getX() + Math.min(coords[0], coords[3]);
        int minY = origin.getY() + Math.min(coords[1], coords[4]);
        int minZ = origin.getZ() + Math.min(coords[2], coords[5]);
        int maxX = origin.getX() + Math.max(coords[0], coords[3]);
        int maxY = origin.getY() + Math.max(coords[1], coords[4]);
        int maxZ = origin.getZ() + Math.max(coords[2], coords[5]);
        for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            if (pos.getY() > level.getMinBuildHeight() + 1 && pos.getY() < level.getMaxBuildHeight()) {
                level.setBlock(pos, state, 2);
            }
        }
    }

    // ==================== 第一组：P0 战斗递归、全局误拦与空指针修复 ====================

    /**
     * 修复紫水晶套受击减伤：仅服务端、仅玩家、放行穿无敌伤害、防重入递归，并使用独立冷却避免与自动修补冲突。
     */
    public static void handleAmetrineArmorTrigger(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_AMETRINE_TRIGGER.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        Entity sourceEntity = source.getEntity();
        if (sourceEntity == null) {
            return;
        }
        double amount = event.getAmount();
        if (amount <= 0.0D || amount > 10.0D) {
            return;
        }
        if (!hasArmorPiece(player, EquipmentSlot.HEAD, IterRpgModItems.AMETRINE_HELMET.get())
                || !hasArmorPiece(player, EquipmentSlot.CHEST, IterRpgModItems.AMETRINE_CHESTPLATE.get())
                || !hasArmorPiece(player, EquipmentSlot.LEGS, IterRpgModItems.AMETRINE_LEGGINGS.get())
                || !hasArmorPiece(player, EquipmentSlot.FEET, IterRpgModItems.AMETRINE_BOOTS.get())) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(player);
        if (vars.EtherBurnout > vars.EtherBurnoutThreshold / 4.0D) {
            return;
        }
        long gameTime = player.level().getGameTime();
        long readyTick = player.getPersistentData().getLong(AMETRINE_COOLDOWN_KEY);
        if (gameTime < readyTick) {
            return;
        }
        player.getPersistentData().putLong(AMETRINE_COOLDOWN_KEY, gameTime + 100L);

        double newBurnout = vars.EtherBurnout + amount * 2.0D;
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.EtherBurnout = newBurnout;
            cap.syncPlayerVariables(player);
        });

        Level level = player.level();
        playSoundServer(level, player.getX(), player.getY(), player.getZ(),
                "block.amethyst_block.break", SoundSource.PLAYERS, 0.5F,
                (float) Mth.nextDouble(level.getRandom(), 1.5D, 1.75D));
        sendParticlesServer(level, (SimpleParticleType) IterRpgModParticleTypes.PORTAL_SPARK_PARTICLE.get(),
                player.getX(), player.getY() + 1.0D, player.getZ(), 8, 1.0D, 1.0D, 1.0D, 0.025D);

        event.setCanceled(true);
        IN_AMETRINE_TRIGGER.set(Boolean.TRUE);
        try {
            player.hurt(createDamageSource(level, DamageTypes.GENERIC, sourceEntity), (float) (amount / 4.0D));
        } finally {
            IN_AMETRINE_TRIGGER.set(Boolean.FALSE);
        }
    }

    /**
     * 修复熔岩套反伤：仅服务端、跳过已取消事件、禁止自伤互伤，并用重入锁根除双熔岩套栈溢出。
     */
    public static void handleMagmanumArmorVile(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_MAGMANUM_VILE.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        Entity sourceEntity = source != null ? source.getEntity() : null;
        if (sourceEntity == null || sourceEntity == player || !sourceEntity.isAlive()) {
            return;
        }
        int pieces = 0;
        if (hasArmorPiece(player, EquipmentSlot.FEET, IterRpgModItems.MAGMANUM_ARMOR_BOOTS.get())) {
            pieces++;
        }
        if (hasArmorPiece(player, EquipmentSlot.LEGS, IterRpgModItems.MAGMANUM_ARMOR_LEGGINGS.get())) {
            pieces++;
        }
        if (hasArmorPiece(player, EquipmentSlot.CHEST, IterRpgModItems.MAGMANUM_ARMOR_CHESTPLATE.get())) {
            pieces++;
        }
        if (hasArmorPiece(player, EquipmentSlot.HEAD, IterRpgModItems.MAGMANUM_ARMOR_HELMET.get())) {
            pieces++;
        }
        if (pieces <= 0) {
            return;
        }
        Level level = player.level();
        if (pieces >= Mth.nextInt(level.getRandom(), 1, 4)) {
            IN_MAGMANUM_VILE.set(Boolean.TRUE);
            try {
                sourceEntity.setSecondsOnFire((int) (5.0D + pieces * 2.5D));
                sourceEntity.hurt(createDamageSource(level, DamageTypes.ON_FIRE, player), (float) (pieces * 1.25D));
                level.explode(player, sourceEntity.getX(), sourceEntity.getY() + 1.0D, sourceEntity.getZ(), 0.25F, Level.ExplosionInteraction.NONE);
            } finally {
                IN_MAGMANUM_VILE.set(Boolean.FALSE);
            }
        }
    }

    /**
     * 修复至日剑蓄力期间防普攻逻辑：严格限定主手为至日剑且为近战直接攻击，不污染空堆也不误拦其他模组武器。
     */
    public static void handleSolsticeFail(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || event.getEntity() == null) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null) {
            return;
        }
        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity living)) {
            return;
        }
        // 仅拦截由至日剑自身发出的近战直接攻击，不拦截投射物或间接法术伤害
        if (source.getDirectEntity() != attacker) {
            return;
        }
        ItemStack mainHand = living.getMainHandItem();
        if (mainHand.is(IterRpgModItems.SOLSTICE.get())
                && IterBugFixHelper.getTagDouble(mainHand, "CustomModelData", 0.0D) == 1.0D) {
            event.setCanceled(true);
        }
    }

    /**
     * 修复人类屠夫对人形生物增伤：仅服务端、遵守事件取消与无敌帧，改用标准伤害结算保留不死图腾与击杀归属。
     */
    public static void handleHumieButcherBonusDamage(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_HUMIE_BUTCHER.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || event.getAmount() <= 0.0F) {
            return;
        }
        Entity sourceEntity = source.getEntity();
        if (!(sourceEntity instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) {
            return;
        }
        if (entity.isInvulnerableTo(source) || (entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        if (!attacker.getMainHandItem().is(IterRpgModItems.HUMIE_BUTCHER.get())) {
            return;
        }
        boolean isHumanoid = entity.getType().is(TAG_HUMANOID)
                || entity.getMobType() == MobType.ILLAGER
                || entity instanceof Zombie
                || entity instanceof ZombieVillager
                || entity instanceof Player
                || entity instanceof Villager;
        if (!isHumanoid) {
            return;
        }
        Level level = entity.level();
        playSoundServer(level, entity.getX(), entity.getY(), entity.getZ(), "entity.wither.break_block", SoundSource.NEUTRAL, 0.1F, 2.0F);
        playSoundServer(level, entity.getX(), entity.getY(), entity.getZ(), "block.slime_block.break", SoundSource.NEUTRAL, 1.25F, 1.6F);
        sendParticlesServer(level, ParticleTypes.CRIT,
                entity.getX(), entity.getY() + entity.getBbHeight() / 2.0D, entity.getZ(),
                16, entity.getBbWidth() / 2.0D, entity.getBbHeight() / 2.0D, entity.getBbWidth() / 2.0D, 0.0D);

        float bonus = (float) (event.getAmount() * 0.25D);
        if (bonus > 0.0F) {
            int prevInvul = entity.invulnerableTime;
            IN_HUMIE_BUTCHER.set(Boolean.TRUE);
            try {
                entity.invulnerableTime = 0;
                entity.hurt(createDamageSource(level, BONUS_DAMAGE, attacker), bonus);
            } finally {
                entity.invulnerableTime = prevInvul;
                IN_HUMIE_BUTCHER.set(Boolean.FALSE);
            }
        }
        if (entity.isAlive()) {
            IterBugFixHelper.addOrRefreshEffect(entity, MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, true, 10);
        }
    }

    /**
     * 修复神圣树枝远程增伤：仅服务端、要求原始伤害大于 0、非严格 NBT 检索背包，并防重入递归与无敌帧吞主伤。
     */
    public static void handleRangedDamageIncrease(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_RANGED_INCREASE.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || event.getAmount() <= 0.0F) {
            return;
        }
        if (entity.isInvulnerableTo(source) || (entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        Entity direct = source.getDirectEntity();
        Entity attacker = source.getEntity();
        if (!(direct instanceof Projectile) || !(attacker instanceof Player player)) {
            return;
        }
        boolean hasTwig = false;
        Item twigItem = IterRpgModItems.SACRED_TWIG.get();
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(twigItem)) {
                hasTwig = true;
                break;
            }
        }
        if (!hasTwig) {
            return;
        }
        int prevInvul = entity.invulnerableTime;
        IN_RANGED_INCREASE.set(Boolean.TRUE);
        try {
            entity.invulnerableTime = 0;
            entity.hurt(createDamageSource(entity.level(), ARCANE_DAMAGE, attacker), 25.0F);
        } finally {
            entity.invulnerableTime = prevInvul;
            IN_RANGED_INCREASE.set(Boolean.FALSE);
        }
    }

    /**
     * 修复额外远程与三叉戟属性增伤：安全判空属性、补齐攻击者归属、防重入，并修复先清无敌帧导致原版箭主伤被吞。
     */
    public static void handleBonusDamageApply(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_BONUS_DAMAGE.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || source.is(TAG_IGNORE_BONUS)) {
            return;
        }
        double amount = event.getAmount();
        if (amount < 0.05D) {
            return;
        }
        if (entity.isInvulnerableTo(source) || (entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        Entity direct = source.getDirectEntity();
        Entity attacker = source.getEntity();
        if (direct == null || !(attacker instanceof Player player)) {
            return;
        }
        double str = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.STATSTRENGTH.get(), 0.0D);
        double dex = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.STATDEXTERITY.get(), 0.0D);
        double rangedMult = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.RANGEDDAMAGE.get(), 1.0D);
        double flatRanged = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.FLATRANGEDDAMAGE.get(), 0.0D);

        double bonusAmount = 0.0D;
        if ((rangedMult != 1.0D || flatRanged != 0.0D || dex > 0.0D)
                && (source.is(DamageTypes.ARROW) || source.is(DamageTypes.THROWN))
                && !direct.getType().is(TAG_MAGIC_PROJECTILES)
                && !direct.getType().is(TAG_BULLETS)) {
            bonusAmount += dex * 0.05D + (amount / 50.0D) * dex;
            bonusAmount += amount * (rangedMult - 1.0D);
            bonusAmount += flatRanged;
        }

        if (source.is(DamageTypes.TRIDENT) && (str + dex) > 0.0D) {
            bonusAmount += (str + dex) * 0.01D + (amount / 250.0D) * (str + dex);
        }

        if (bonusAmount <= 0.0D) {
            return;
        }

        int prevInvul = entity.invulnerableTime;
        IN_BONUS_DAMAGE.set(Boolean.TRUE);
        try {
            entity.invulnerableTime = 0;
            entity.hurt(createDamageSource(entity.level(), BONUS_DAMAGE, player), (float) bonusAmount);
        } finally {
            // 恢复无敌帧状态，确保紧随其后的原版主攻击伤害不被本次额外伤害触发的 20t 无敌帧吞没
            entity.invulnerableTime = prevInvul;
            IN_BONUS_DAMAGE.set(Boolean.FALSE);
        }
    }

    /**
     * 修复无星之剑连斩：彻底根除 nextInt(0, mobamount) 越界导致 target 为空崩服，仅服务端执行并补齐归属。
     */
    public static void handleStarlessnessStrike(LevelAccessor world, Entity entity, Entity sourceEntity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(sourceEntity);
        if (vars.MeleeAttackCooldown > 0.0D) {
            return;
        }
        sourceEntity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.MeleeAttackCooldown = 8.0D;
            cap.syncPlayerVariables(sourceEntity);
        });

        Vec3 center = new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() / 2.0D, entity.getZ());
        List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(center, center).inflate(8.0D),
                candidate -> isValidDamageableTarget(candidate, sourceEntity)
        );
        LivingEntity target = candidates.isEmpty() ? null : candidates.get(serverLevel.getRandom().nextInt(candidates.size()));

        IterRpgMod.queueServerWork(4, () -> {
            if (!entity.isAlive() || entity.isRemoved() || !(entity instanceof LivingEntity primary)) {
                return;
            }
            primary.invulnerableTime = 0;
            double cy = primary.getY() + primary.getBbHeight() / 2.0D;
            double wx = primary.getBbWidth() / 3.0D;
            double hy = primary.getBbHeight() / 3.0D;
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, primary.getX(), cy, primary.getZ(), 2, wx, hy, wx, 0.025D);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.VOID_SIGIL.get(), primary.getX(), cy, primary.getZ(), 2, wx, hy, wx, 0.025D);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_VOID.get(), primary.getX(), cy, primary.getZ(), 2, wx, hy, wx, 0.025D);
            primary.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, sourceEntity), computeStarlessnessDamage(primary));
            primary.invulnerableTime = 0;
        });

        if (target != null && target.isAlive() && !target.isRemoved()) {
            target.invulnerableTime = 0;
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_VOID.get(),
                    target.getX(), target.getY() + 2.0D, target.getZ(), 16, 0.0D, 3.0D, 0.0D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    target.getX(), target.getY() + target.getBbHeight() / 3.0D, target.getZ(),
                    12, target.getBbWidth() / 3.0D, target.getBbHeight() / 3.0D, target.getBbWidth() / 3.0D, 0.05D);
            target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, sourceEntity), computeStarlessnessDamage(target));
            target.invulnerableTime = 0;
        }
    }

    private static float computeStarlessnessDamage(LivingEntity target) {
        double scaled = target.getMaxHealth() * 0.075D;
        if (scaled >= 5.0D) {
            return 2.5F;
        }
        if (scaled < 2.0D) {
            return 1.0F;
        }
        return (float) (target.getMaxHealth() * 0.0375D);
    }

    // ==================== 第二组：世界生成、地牢与跨维传送修复 ====================

    /**
     * 修复 StructureFeature：支持 WorldGenRegion 3x3 区块边界裁剪、Mirror 全 3 项随机、getServer 判空及只读 get() 加载模板。
     */
    public static boolean handleStructureFeaturePlace(FeaturePlaceContext<StructureFeatureConfiguration> context) {
        RandomSource random = context.random();
        WorldGenLevel worldGenLevel = context.level();
        ServerLevel serverLevel = worldGenLevel.getLevel();
        if (serverLevel == null || serverLevel.getServer() == null) {
            return false;
        }
        StructureFeatureConfiguration config = context.config();
        StructureTemplateManager structureManager = serverLevel.getServer().getStructureManager();
        Optional<StructureTemplate> optional = structureManager.get(config.structure());
        if (optional.isEmpty()) {
            return false;
        }
        StructureTemplate template = optional.get();
        Rotation rotation = config.randomRotation() ? Rotation.getRandom(random) : Rotation.NONE;
        Mirror[] mirrors = Mirror.values();
        Mirror mirror = config.randomMirror() ? mirrors[random.nextInt(mirrors.length)] : Mirror.NONE;
        BlockPos placePos = context.origin().offset(config.offset());

        StructurePlaceSettings placeSettings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(mirror)
                .setRandom(random)
                .setIgnoreEntities(false)
                .addProcessor(new BlockIgnoreProcessor(config.ignoredBlocks().stream().map(Holder::get).toList()));

        if (worldGenLevel instanceof WorldGenRegion region) {
            int cx = region.getCenter().x;
            int cz = region.getCenter().z;
            int minX = (cx - 1) << 4;
            int minZ = (cz - 1) << 4;
            int maxX = ((cx + 2) << 4) - 1;
            int maxZ = ((cz + 2) << 4) - 1;
            placeSettings.setBoundingBox(new BoundingBox(minX, worldGenLevel.getMinBuildHeight(), minZ, maxX, worldGenLevel.getMaxBuildHeight() - 1, maxZ));
        }

        return template.placeInWorld(worldGenLevel, placePos, placePos, placeSettings, random, 2);
    }

    /**
     * 修复节肢动物墓穴生成：立即清除自身触发块、修复 11 号房缺失与 L914 坐标写反，并用原生方块填充替代 48 条 fill 命令。
     */
    public static void handleArthropodCatacombsGen(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = BlockPos.containing(x, y, z);
        if (serverLevel.getBlockState(origin).is(IterRpgModBlocks.ARTHROPOD_CATACOMBS_GEN_BLOCK.get())) {
            serverLevel.setBlock(origin, Blocks.AIR.defaultBlockState(), 2);
        }

        RandomSource random = serverLevel.getRandom();
        for (int i = 0; i < 64; i++) {
            BlockPos pos = origin.offset(Mth.nextInt(random, -16, 16), Mth.nextInt(random, -6, 6), Mth.nextInt(random, -16, 16));
            if (pos.getY() <= serverLevel.getMinBuildHeight() + 1 || pos.getY() >= serverLevel.getMaxBuildHeight()) {
                continue;
            }
            BlockState current = serverLevel.getBlockState(pos);
            if (current.is(Blocks.STONE)) {
                serverLevel.setBlock(pos, Blocks.INFESTED_STONE.defaultBlockState(), 2);
            } else if (current.is(Blocks.DEEPSLATE)) {
                serverLevel.setBlock(pos, Blocks.INFESTED_DEEPSLATE.defaultBlockState(), 2);
            }
        }

        var markerTag = ForgeRegistries.BLOCKS.tags() != null ? ForgeRegistries.BLOCKS.tags().getTag(TAG_CATACOMBS_MARKER) : null;
        for (int i = 0; i < 12; i++) {
            int ox = origin.getX() + Mth.nextInt(random, -6, 6) - 8;
            int oz = origin.getZ() + Mth.nextInt(random, -6, 6) - 8;
            int oy = serverLevel.getHeight(Heightmap.Types.OCEAN_FLOOR, ox, oz) - 1;
            if (oy > serverLevel.getMinBuildHeight() + 1 && oy < serverLevel.getMaxBuildHeight()) {
                Block markerBlock = markerTag != null ? markerTag.getRandomElement(random).orElse(Blocks.AIR) : Blocks.AIR;
                if (markerBlock != Blocks.AIR) {
                    serverLevel.setBlock(new BlockPos(ox, oy, oz), markerBlock.defaultBlockState(), 2);
                }
            }
        }

        placeTemplateSafe(serverLevel, "arthropod_catacombs_main_room_tall", origin.offset(-8, 0, -8), 2);

        // 下层 8 间小房（修正 11 号房错写为 12 号房的问题）
        for (int[] roomOffset : CATACOMBS_ROOM_OFFSETS) {
            int variation = Mth.nextInt(random, 1, 15);
            placeTemplateSafe(serverLevel, "arthropod_catacombs_small_room_" + variation, origin.offset(roomOffset[0], 2, roomOffset[1]), 2);
        }

        BlockState hivestone = IterRpgModBlocks.HIVESTONE.get().defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        // 下层 12 条走廊（原生 setBlock 替代命令执行）
        for (int i = 0; i < CATACOMBS_CORRIDOR_SHELLS.length; i++) {
            fillBox(serverLevel, origin, CATACOMBS_CORRIDOR_SHELLS[i], hivestone);
            fillBox(serverLevel, origin, CATACOMBS_CORRIDOR_AIRS[i], air);
        }

        // 上层 8 间小房
        for (int[] roomOffset : CATACOMBS_ROOM_OFFSETS) {
            int variation = Mth.nextInt(random, 1, 15);
            placeTemplateSafe(serverLevel, "arthropod_catacombs_small_room_" + variation, origin.offset(roomOffset[0], 10, roomOffset[1]), 2);
        }

        // 上层 12 条走廊（修正原 L914 错将 X 写成 y+8 的坐标 Bug）
        BlockPos upperOrigin = origin.above(8);
        for (int i = 0; i < CATACOMBS_CORRIDOR_SHELLS.length; i++) {
            fillBox(serverLevel, upperOrigin, CATACOMBS_CORRIDOR_SHELLS[i], hivestone);
            fillBox(serverLevel, upperOrigin, CATACOMBS_CORRIDOR_AIRS[i], air);
        }
    }

    /**
     * 修复哥布林营地生成：放置前立即移除触发块根除小型营地无限叠刷，并改用安全只读模板与 flag=2。
     */
    public static void handleGoblinDungeonSpawn(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = BlockPos.containing(x, y, z);
        if (serverLevel.getBlockState(origin).is(IterRpgModBlocks.GOBLIN_DUNGEON_GEN.get())) {
            serverLevel.setBlock(origin, Blocks.AIR.defaultBlockState(), 2);
        }
        int decide = Mth.nextInt(serverLevel.getRandom(), 1, 4);
        switch (decide) {
            case 1 -> placeTemplateSafe(serverLevel, "goblin_camp_small", origin.offset(-4, 1, -4), 2);
            case 2 -> placeTemplateSafe(serverLevel, "goblin_camp_medium", origin.offset(-6, -1, -6), 2);
            case 3 -> placeTemplateSafe(serverLevel, "goblin_camp_big", origin.offset(-8, -2, -8), 2);
            default -> placeTemplateSafe(serverLevel, "goblin_fortress", origin.offset(-10, -3, -10), 2);
        }
    }

    /**
     * 修复通用地牢生成：先安全替换自身避免基岩/触发块复制、修复平原误刷丛林地牢、修正 1..4 随机区间并加基岩高度保护。
     */
    public static void handleGenericDungeonSpawn(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = BlockPos.containing(x, y, z);
        BlockState safeReplacement = origin.getY() < 0 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState();
        if (serverLevel.getBlockState(origin).is(IterRpgModBlocks.GENERIC_DUNGEON_GEN_BLOCK.get())) {
            serverLevel.setBlock(origin, safeReplacement, 2);
        }
        if (origin.getY() <= serverLevel.getMinBuildHeight() + 4) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        int type = Mth.nextInt(random, 1, 3);
        if (type != 2) {
            int decide = Mth.nextInt(random, 1, 8);
            switch (decide) {
                case 1 -> placeTemplateSafe(serverLevel, "cave_lake", origin.offset(-6, 1, -7), 2);
                case 2 -> placeTemplateSafe(serverLevel, "small_library_ruins", origin.offset(-4, 1, -5), 2);
                case 3 -> placeTemplateSafe(serverLevel, "deepslate_cavity", origin.offset(-5, 1, -5), 2);
                case 4 -> placeTemplateSafe(serverLevel, "simple_dungeon1", origin.offset(-5, 1, -1), 2);
                case 5 -> placeTemplateSafe(serverLevel, "simple_dungeon2", origin.offset(-5, 1, -1), 2);
                case 6 -> placeTemplateSafe(serverLevel, "simple_dungeon3", origin.offset(-5, 1, -1), 2);
                case 7 -> placeTemplateSafe(serverLevel, "simple_dungeon4", origin.offset(-5, 1, -1), 2);
                default -> placeTemplateSafe(serverLevel, "simple_dungeon5", origin.offset(-5, 1, -1), 2);
            }
            return;
        }

        Holder<Biome> biome = serverLevel.getBiome(origin);
        if (biome.is(new ResourceLocation("ice_spikes"))
                || biome.is(new ResourceLocation("snowy_plains"))
                || biome.is(new ResourceLocation("snowy_taiga"))
                || biome.is(new ResourceLocation("cold_ocean"))
                || biome.is(new ResourceLocation("deep_cold_ocean"))
                || biome.is(new ResourceLocation("snowy_slopes"))) {
            int decide = Mth.nextInt(random, 1, 4);
            placeTemplateSafe(serverLevel, "ice_dungeon" + decide, origin.offset(-8, 1, -8), 2);
        } else if (biome.is(new ResourceLocation("desert"))
                || biome.is(new ResourceLocation("wooded_badlands"))
                || biome.is(new ResourceLocation("badlands"))
                || biome.is(new ResourceLocation("eroded_badlands"))) {
            int decide = Mth.nextInt(random, 1, 3);
            placeTemplateSafe(serverLevel, "desert_dungeon" + decide, origin.offset(-8, 1, -8), 2);
        } else if (biome.is(new ResourceLocation("bamboo_jungle"))
                || biome.is(new ResourceLocation("jungle"))
                || biome.is(new ResourceLocation("sparse_jungle"))) {
            placeTemplateSafe(serverLevel, "jungle_dungeon", origin.offset(-8, 1, -8), 2);
        } else {
            // 修复原版误排除 plains 且 nextInt(1, 5) 漏掉分支 5 的问题
            int decide = Mth.nextInt(random, 1, 4);
            switch (decide) {
                case 1 -> placeTemplateSafe(serverLevel, "generic_dungeon1", origin.offset(-23, 1, -20), 2);
                case 2 -> placeTemplateSafe(serverLevel, "generic_dungeon2", origin.offset(-12, 1, -13), 2);
                case 3 -> placeTemplateSafe(serverLevel, "generic_dungeon3", origin.offset(-15, 1, -17), 2);
                default -> placeTemplateSafe(serverLevel, "generic_dungeon4", origin.offset(-12, 1, -12), 2);
            }
        }
    }

    /**
     * 全球唯一巨石碑持久化待落位队列，避免首次进服同步强加载 12 个 7500 格远端区块导致冻服。
     */
    private static final class PendingMonolithsData extends SavedData {
        private final List<BlockPos> pendingPositions = new ArrayList<>();

        static PendingMonolithsData get(ServerLevel overworld) {
            return overworld.getDataStorage().computeIfAbsent(PendingMonolithsData::load, PendingMonolithsData::new, MONOLITH_DATA_NAME);
        }

        static PendingMonolithsData load(CompoundTag tag) {
            PendingMonolithsData data = new PendingMonolithsData();
            ListTag list = tag.getList("positions", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag entry = list.getCompound(i);
                data.pendingPositions.add(new BlockPos(entry.getInt("x"), 0, entry.getInt("z")));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            for (BlockPos pos : pendingPositions) {
                CompoundTag entry = new CompoundTag();
                entry.putInt("x", pos.getX());
                entry.putInt("z", pos.getZ());
                list.add(entry);
            }
            tag.put("positions", list);
            return tag;
        }
    }

    private static void ensureMonolithChunkListenerRegistered() {
        if (MONOLITH_CHUNK_LISTENER_REGISTERED.compareAndSet(false, true)) {
            MinecraftForge.EVENT_BUS.addListener(IterGameplayHelper::onOverworldChunkLoad);
        }
    }

    private static void onOverworldChunkLoad(ChunkEvent.Load event) {
        if (!IterBugFixConfig.isWorldgenAndStructureFixesEnabled()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        ChunkAccess chunk = event.getChunk();
        if (chunk == null || !chunk.getStatus().isOrAfter(ChunkStatus.FULL)) {
            return;
        }
        PendingMonolithsData data = PendingMonolithsData.get(level);
        if (data.pendingPositions.isEmpty()) {
            return;
        }
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;
        List<BlockPos> toPlace = null;
        for (BlockPos pos : data.pendingPositions) {
            if ((pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ) {
                if (toPlace == null) {
                    toPlace = new ArrayList<>();
                }
                toPlace.add(pos);
            }
        }
        if (toPlace == null) {
            return;
        }
        data.pendingPositions.removeAll(toPlace);
        data.setDirty();
        for (BlockPos pos : toPlace) {
            int ix = pos.getX();
            int iz = pos.getZ();
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz) + 64;
            int clampedY = Mth.clamp(y, level.getMinBuildHeight() + 16, level.getMaxBuildHeight() - 32);
            placeTemplateSafe(level, "monolith_fix", new BlockPos(ix, clampedY, iz), 2);
        }
    }

    /**
     * 修复首次进服放置 12 座巨石碑：强制使用主世界、修正 X/Z 反传、改用区块按需延迟落位避免进服冻服。
     */
    public static void handleOneperworldDungeonsPlace(LevelAccessor world) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        MinecraftServer server = serverLevel.getServer();
        ServerLevel overworld = server != null ? server.overworld() : null;
        if (overworld == null) {
            return;
        }
        ensureMonolithChunkListenerRegistered();

        IterRpgModVariables.MapVariables mapVars = IterRpgModVariables.MapVariables.get(overworld);
        if (mapVars.dungeonsplaced || overworld.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        if (mapVars.config_elementals) {
            PendingMonolithsData pending = PendingMonolithsData.get(overworld);
            double angle = 0.0D;
            for (int i = 0; i < 12; i++) {
                int ix = Mth.floor(7500.0D * Math.sin(angle));
                int iz = Mth.floor(7500.0D * Math.cos(angle));
                if (overworld.hasChunk(ix >> 4, iz >> 4)) {
                    int y = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ix, iz) + 64;
                    int clampedY = Mth.clamp(y, overworld.getMinBuildHeight() + 16, overworld.getMaxBuildHeight() - 32);
                    placeTemplateSafe(overworld, "monolith_fix", new BlockPos(ix, clampedY, iz), 2);
                } else {
                    pending.pendingPositions.add(new BlockPos(ix, 0, iz));
                    pending.setDirty();
                }
                angle += Math.PI / 6.0D;
            }
        }
        mapVars.dungeonsplaced = true;
        mapVars.syncData(overworld);
    }

    /**
     * 修复哀伤尖塔生成：清除触发块并使用只读结构模板与 flag=2。
     */
    public static void handleSorrowSpireSpawn(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos origin = BlockPos.containing(x, y, z);
        if (serverLevel.getBlockState(origin).is(IterRpgModBlocks.SORROW_SPIRE_GEN_BLOCK.get())) {
            serverLevel.setBlock(origin, Blocks.AIR.defaultBlockState(), 2);
        }
        placeTemplateSafe(serverLevel, "sorrow_spire_basement1", origin.offset(-24, -25, -24), 2);
        placeTemplateSafe(serverLevel, "sorrow_spire_middle1", origin.offset(-17, 12, -17), 2);
        placeTemplateSafe(serverLevel, "sorrow_spire_tip1", origin.offset(-6, 48, -6), 2);
    }

    /**
     * 修复哀伤尖塔预置触发块：增加服务端守卫。
     */
    public static void handleSorrowSpirePrepare(LevelAccessor world, double x, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, 32.0D, z);
        Block block = IterRpgModBlocks.SORROW_SPIRE_GEN_BLOCK.get();
        serverLevel.setBlock(pos, block.defaultBlockState(), 2);
        serverLevel.scheduleTick(pos, block, 20);
    }

    /**
     * 修复结构占位实体转换：增加服务端与幂等防重入校验、移除普通小怪永久存留、修复棱镜首领判空并改用安全模板放置。
     */
    public static void handleMobmorphTurn(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        if (entity.getPersistentData().getBoolean("iterrpgbugfix_morphed")) {
            entity.discard();
            return;
        }
        entity.getPersistentData().putBoolean("iterrpgbugfix_morphed", true);

        String turnInto = entity.getPersistentData().getString("TurnInto");
        BlockPos pos = BlockPos.containing(x, y, z);
        IterRpgModVariables.MapVariables mapVars = IterRpgModVariables.MapVariables.get(serverLevel);
        RandomSource random = serverLevel.getRandom();

        try {
            switch (turnInto) {
                case "goblin" -> spawnMorphedNormalMob(serverLevel, IterRpgModEntities.GOBLIN.get(), pos);
                case "goblin_warrior" -> spawnMorphedNormalMob(serverLevel, IterRpgModEntities.GOBLIN_WARRIOR.get(), pos);
                case "hobgoblin" -> spawnMorphedNormalMob(serverLevel, IterRpgModEntities.HOBGOBLIN.get(), pos);
                case "griever" -> spawnMorphedNormalMob(serverLevel, IterRpgModEntities.GRIEVER.get(), pos);
                case "mournstone" -> spawnMorphedNormalMob(serverLevel, IterRpgModEntities.MOURNSTONE.get(), pos);
                case "weeper" -> spawnMorphedNormalMob(serverLevel, IterRpgModEntities.WEEPER.get(), pos);
                case "dungeon_sorrow_spire" -> {
                    if (mapVars.config_sorrow_spire) {
                        handleSorrowSpireSpawn(serverLevel, x, 35.0D, z);
                    }
                }
                case "dungeon_goblin" -> {
                    if (mapVars.config_goblin_camps) {
                        handleGoblinDungeonSpawn(serverLevel, x, y, z);
                    }
                }
                case "dungeon_spider" -> {
                    if (mapVars.config_spider_catacombs) {
                        for (int i = 0; i < 16; i++) {
                            int yDecide = Mth.nextInt(random, -40, 40);
                            if (serverLevel.getBlockState(BlockPos.containing(x, yDecide, z)).canOcclude()) {
                                handleArthropodCatacombsGen(serverLevel, x, yDecide, z);
                                break;
                            }
                        }
                    }
                }
                case "dungeon_generic" -> {
                    if (mapVars.config_generic_dungeons) {
                        for (int i = 0; i < 16; i++) {
                            int yDecide = Mth.nextInt(random, -40, 40);
                            if (serverLevel.getBlockState(BlockPos.containing(x, yDecide, z)).canOcclude()) {
                                handleGenericDungeonSpawn(serverLevel, x, yDecide, z);
                                break;
                            }
                        }
                    }
                }
                case "shrine_earth" -> {
                    if (mapVars.config_elementals) {
                        int surfaceY = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
                        placeTemplateSafe(serverLevel, "shrine_earth", new BlockPos(pos.getX() - 10, surfaceY - 12, pos.getZ() - 10), 2);
                    }
                }
                case "shrine_water" -> {
                    if (mapVars.config_elementals) {
                        int oceanY = serverLevel.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());
                        placeTemplateSafe(serverLevel, "shrine_water", new BlockPos(pos.getX() - 10, oceanY - 1, pos.getZ() - 15), 2);
                    }
                }
                case "shrine_air" -> {
                    if (mapVars.config_elementals) {
                        int skyY = Mth.nextInt(random, 220, 250);
                        placeTemplateSafe(serverLevel, "shrine_air", new BlockPos(pos.getX() - 10, skyY, pos.getZ() - 10), 2);
                    }
                }
                case "shrine_fire" -> {
                    if (mapVars.config_elementals) {
                        placeTemplateSafe(serverLevel, "shrine_fire", new BlockPos(pos.getX() - 24, 31, pos.getZ() - 24), 2);
                    }
                }
                case "shrine_void" -> {
                    if (mapVars.config_elementals) {
                        int voidY = Mth.nextInt(random, 50, 170);
                        placeTemplateSafe(serverLevel, "shrine_void", new BlockPos(pos.getX() - 12, voidY, pos.getZ() - 12), 2);
                    }
                }
                case "monolith" -> {
                    if (mapVars.config_elementals) {
                        int baseY = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX() - 24, pos.getZ() - 24);
                        placeTemplateSafe(serverLevel, "monolith_bottom", new BlockPos(pos.getX() - 24, baseY - 48, pos.getZ() - 24), 2);
                        placeTemplateSafe(serverLevel, "monolith_middle", new BlockPos(pos.getX() - 24, baseY, pos.getZ() - 24), 2);
                        placeTemplateSafe(serverLevel, "monolith_top", new BlockPos(pos.getX() - 24, baseY + 48, pos.getZ() - 24), 2);
                        Entity boss = IterRpgModEntities.PRISMAULER.get().spawn(serverLevel, new BlockPos(pos.getX(), baseY + 70, pos.getZ()), MobSpawnType.MOB_SUMMONED);
                        if (boss != null) {
                            boss.setYRot(random.nextFloat() * 360.0F);
                            boss.getPersistentData().putBoolean("orb", true);
                            if (boss instanceof Mob mob) {
                                mob.setPersistenceRequired();
                            }
                        }
                    }
                }
                default -> {
                }
            }
        } finally {
            entity.discard();
        }
    }

    private static void spawnMorphedNormalMob(ServerLevel serverLevel, EntityType<?> type, BlockPos pos) {
        Entity spawned = type.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
        if (spawned != null) {
            spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
        }
    }

    /**
     * 修复回城法术：彻底移除通关字幕数据包、正确读取重生维度与床/重生锚安全位置、单步传送并防法强除零。
     */
    public static void handleRecallCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel currentLevel) || !(entity instanceof ServerPlayer player) || player instanceof FakePlayer) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(player));
        int effectDuration = Mth.clamp((int) (500.0D / power), 20, 1200);

        currentLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(),
                x, y + 1.0D, z, 32, 2.0D, 2.0D, 2.0D, 0.025D);
        playSoundServer(currentLevel, x, y, z, "block.portal.travel", SoundSource.PLAYERS, 0.15F, 1.25F);

        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, effectDuration, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, effectDuration, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, effectDuration, 0, false, false));

        MinecraftServer server = player.server;
        ServerLevel targetLevel = server.getLevel(player.getRespawnDimension());
        if (targetLevel == null) {
            targetLevel = server.overworld();
        }

        Vec3 dest = null;
        BlockPos respawnPos = player.getRespawnPosition();
        if (respawnPos != null) {
            Optional<Vec3> safePos = Player.findRespawnPositionAndUseSpawnBlock(
                    targetLevel,
                    respawnPos,
                    player.getRespawnAngle(),
                    player.isRespawnForced(),
                    true
            );
            if (safePos.isPresent()) {
                dest = safePos.get();
            }
        }
        if (dest == null) {
            targetLevel = server.overworld();
            BlockPos spawn = targetLevel.getSharedSpawnPos();
            int safeY = Math.max(spawn.getY(), targetLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn.getX(), spawn.getZ()));
            dest = new Vec3(spawn.getX() + 0.5D, safeY + 0.1D, spawn.getZ() + 0.5D);
        }

        player.teleportTo(targetLevel, dest.x, dest.y, dest.z, player.getYRot(), player.getXRot());
        targetLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(),
                dest.x, dest.y + 1.0D, dest.z, 32, 2.0D, 2.0D, 2.0D, 0.025D);
    }

    /**
     * 修复扭曲黏液随机传送：修复高度减一判定、限制仅在合理范围安全采样避免强加载冻服，并修复下界六连传。
     */
    public static void handleWarpedGooEffect(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 140, 0, false, false));
        living.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 16, 0.25D, 0.25D, 0.25D, 0.25D);

        RandomSource random = serverLevel.getRandom();
        int baseX = Mth.floor(x);
        int baseZ = Mth.floor(z);
        ResourceKey<Level> dim = serverLevel.dimension();

        if (dim == Level.NETHER) {
            if (y >= 127.0D) {
                for (int attempt = 0; attempt < 12; attempt++) {
                    int tx = baseX + Mth.nextInt(random, -128, 128);
                    int tz = baseZ + Mth.nextInt(random, -128, 128);
                    if (!serverLevel.hasChunk(tx >> 4, tz >> 4) && attempt < 8) {
                        continue;
                    }
                    int ty = Math.max(128, serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz));
                    teleportLivingSafe(serverLevel, living, tx + 0.5D, ty + 0.1D, tz + 0.5D);
                    return;
                }
            } else {
                for (int attempt = 0; attempt < 16; attempt++) {
                    int tx = baseX + Mth.nextInt(random, -128, 128);
                    int tz = baseZ + Mth.nextInt(random, -128, 128);
                    if (!serverLevel.hasChunk(tx >> 4, tz >> 4) && attempt < 10) {
                        continue;
                    }
                    for (int ty = 32; ty < 102; ty++) {
                        BlockPos floor = new BlockPos(tx, ty, tz);
                        if (serverLevel.getBlockState(floor).canOcclude()
                                && serverLevel.isEmptyBlock(floor.above())
                                && serverLevel.isEmptyBlock(floor.above(2))) {
                            teleportLivingSafe(serverLevel, living, tx + 0.5D, ty + 1.0D, tz + 0.5D);
                            return;
                        }
                    }
                }
            }
            return;
        }

        // 主世界、末地及其他自定义维度统一走安全地表高度（getHeight - 1 为脚下实心块）
        for (int attempt = 0; attempt < 24; attempt++) {
            int radius = attempt < 16 ? 128 : 256;
            int tx = baseX + Mth.nextInt(random, -radius, radius);
            int tz = baseZ + Mth.nextInt(random, -radius, radius);
            if (!serverLevel.hasChunk(tx >> 4, tz >> 4) && attempt < 16) {
                continue;
            }
            int surfaceY = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
            if (surfaceY <= serverLevel.getMinBuildHeight() + 1) {
                continue;
            }
            BlockPos floor = new BlockPos(tx, surfaceY - 1, tz);
            if (serverLevel.getBlockState(floor).canOcclude()
                    && serverLevel.isEmptyBlock(floor.above())
                    && serverLevel.isEmptyBlock(floor.above(2))) {
                teleportLivingSafe(serverLevel, living, tx + 0.5D, surfaceY + 0.1D, tz + 0.5D);
                return;
            }
        }
    }

    private static void teleportLivingSafe(ServerLevel level, LivingEntity living, double tx, double ty, double tz) {
        if (living instanceof ServerPlayer player) {
            player.teleportTo(level, tx, ty, tz, player.getYRot(), player.getXRot());
        } else {
            living.teleportTo(tx, ty, tz);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, tx, ty + 1.0D, tz, 16, 0.25D, 0.25D, 0.25D, 0.25D);
    }

    // ==================== 第三组：27 枚 Curios 戒指、四维属性与 Tick 同步风暴修复 ====================

    private static final UUID UUID_RING_MANA_REGEN = UUID.fromString("14dace5a-ce4a-3776-a261-2ff4c126785a");
    private static final UUID UUID_RING_MANA_CAP = UUID.fromString("7a94f308-3d8d-305e-a9a8-dbec25c6a7ab");
    private static final UUID UUID_RING_DEFENSE = UUID.fromString("30fb5b77-f35c-36d2-b930-521a7ae5d4c0");
    private static final UUID UUID_RING_ARMOR_TOUGHNESS = UUID.fromString("14b4da7f-2f87-3434-9d79-2b5c78802c18");
    private static final UUID UUID_RING_MELEE_DAMAGE = UUID.fromString("64bcfe82-28e2-3986-9721-32fa819e3e63");
    private static final UUID UUID_RING_ATTACK_SPEED = UUID.fromString("4272c4f7-4182-3b10-825b-d75b24c787fd");
    private static final UUID UUID_RING_MAX_HEALTH = UUID.fromString("53b2fd9a-6a89-3ce3-bb08-0175a3780440");
    private static final UUID UUID_RING_HEALTH_REGEN = UUID.fromString("4a5e1dcf-b48e-3c21-be1d-71fbe284f36e");
    private static final UUID UUID_RING_SPELL_POWER = UUID.fromString("de4fcf3a-ec6d-38a8-8545-7b37b9d8f188");
    private static final UUID UUID_RING_RANGED_DAMAGE = UUID.fromString("8d166617-42b1-36cc-b0c9-4589c99d2600");

    private static final UUID UUID_STAT_STR_FLAT = UUID.fromString("ecf032c2-0d72-384b-b8ec-e5fcd02cca6b");
    private static final UUID UUID_STAT_STR_MULT = UUID.fromString("2a598732-db67-3b73-bc34-0af2f9df2f6f");
    private static final UUID UUID_STAT_DEX_MOVE = UUID.fromString("f73a9587-2d69-3386-886b-3c175c7b1735");
    private static final UUID UUID_STAT_DEX_ATKSPD = UUID.fromString("49dcd5aa-2536-3712-ac17-9c0a124660fa");
    private static final UUID UUID_STAT_VIT_HEALTH = UUID.fromString("7b59255f-dddf-37b4-b448-1ffdef131686");
    private static final UUID UUID_STAT_VIT_TOUGHNESS = UUID.fromString("81500bc8-dd81-386b-84fa-ecb016132aea");
    private static final UUID UUID_STAT_VIT_REGEN = UUID.fromString("c96c8304-e59c-32eb-8d84-8bbe72e1dc75");
    private static final UUID UUID_STAT_WIS_POWER = UUID.fromString("8db784e5-d79c-3ade-8a8b-c28098bf2209");
    private static final UUID UUID_STAT_WIS_COOLDOWN = UUID.fromString("1855b36d-033b-3229-82df-3e39889d4965");
    private static final UUID UUID_STAT_WIS_DISSIPATION = UUID.fromString("613dd74e-9036-37c4-93ac-2fe4aed914e8");
    private static final UUID UUID_STAT_WIS_THRESHOLD = UUID.fromString("1b6de535-5942-383e-a239-239bea66777a");

    private static final TagKey<Item> TAG_SPELLCASTING_FOCUSES =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcasting_focuses"));
    private static final TagKey<Item> TAG_MAGIC_ITEM =
            ItemTags.create(new ResourceLocation("iter_rpg", "magic_item"));
    private static final TagKey<Item> TAG_PRIMITIVE_SPELLS =
            ItemTags.create(new ResourceLocation("iter_rpg", "primitive_spells"));
    private static final TagKey<Item> TAG_SPELL_TIER_PRIMITIVE =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_tier_primitive"));
    private static final TagKey<Item> TAG_SPELL_TIER_NOVICE =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_tier_novice"));
    private static final TagKey<Item> TAG_SPELL_TIER_ADVANCED =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_tier_advanced"));
    private static final TagKey<Item> TAG_SPELL_TIER_EXPERT =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_tier_expert"));
    private static final TagKey<Item> TAG_SPELL_TIER_FABLED =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_tier_fabled"));
    private static final TagKey<Item> TAG_SPELL_TIER_PRIMEVAL =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_tier_primeval"));
    private static final TagKey<Item> TAG_SPELLCAST_TIER_PRIMITIVE =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcast_tier_primitive"));
    private static final TagKey<Item> TAG_SPELLCAST_TIER_NOVICE =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcast_tier_novice"));
    private static final TagKey<Item> TAG_SPELLCAST_TIER_ADVANCED =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcast_tier_advanced"));
    private static final TagKey<Item> TAG_SPELLCAST_TIER_EXPERT =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcast_tier_expert"));
    private static final TagKey<Item> TAG_SPELLCAST_TIER_FABLED =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcast_tier_fabled"));
    private static final TagKey<Item> TAG_SPELLCAST_TIER_PRIMEVAL =
            ItemTags.create(new ResourceLocation("iter_rpg", "spellcast_tier_primeval"));

    private static final TagKey<Block> TAG_EARTH_ELEMENT = BlockTags.create(new ResourceLocation("forge", "earth_element"));
    private static final TagKey<Block> TAG_WATER_ELEMENT = BlockTags.create(new ResourceLocation("forge", "water_element"));
    private static final TagKey<Block> TAG_AIR_ELEMENT = BlockTags.create(new ResourceLocation("forge", "air_element"));
    private static final TagKey<Block> TAG_FIRE_ELEMENT = BlockTags.create(new ResourceLocation("forge", "fire_element"));
    private static final TagKey<Block> TAG_VOID_ELEMENT = BlockTags.create(new ResourceLocation("forge", "void_element"));

    private static final TagKey<Biome> TAG_BIOME_IS_FOREST = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "is_forest"));
    private static final TagKey<Biome> TAG_BIOME_LUSH = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "lush"));
    private static final TagKey<Biome> TAG_BIOME_VILLAGE_PLAINS = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "has_structure/village_plains"));
    private static final TagKey<Biome> TAG_BIOME_IS_JUNGLE = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "is_jungle"));
    private static final TagKey<Biome> TAG_BIOME_IS_OCEAN = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "is_ocean"));
    private static final TagKey<Biome> TAG_BIOME_IS_RIVER = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "is_river"));
    private static final TagKey<Biome> TAG_BIOME_WATER = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "water"));
    private static final TagKey<Biome> TAG_BIOME_SWAMP_HUT = TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "has_structure/swamp_hut"));

    /**
     * 修复 27 枚宝石戒指属性重算：单次遍历 Curios 槽位、静态缓存 10 组 UUID、全属性判空防非玩家女仆/傀儡空指针坏档，零值时清理修饰符。
     */
    public static void handleRingCalculate(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        Set<Item> equipped = new HashSet<>();
        CuriosApi.getCuriosInventory(living).ifPresent(handler -> {
            IItemHandlerModifiable curios = handler.getEquippedCurios();
            for (int i = 0; i < curios.getSlots(); i++) {
                ItemStack stack = curios.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    equipped.add(stack.getItem());
                }
            }
        });

        double manaRegen = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_AMETHYST.get(), 0.05D,
                IterRpgModItems.GOLD_RING_AMETHYST.get(), 0.0375D,
                IterRpgModItems.IRON_RING_AMETHYST.get(), 0.025D);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.BASEETHERBURNOUTDISSIPATION.get(),
                UUID_RING_MANA_REGEN, "Spell Burnout dissipation", manaRegen, AttributeModifier.Operation.ADDITION);

        double manaCap = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_ABYSSQUARTZ.get(), 50.0D,
                IterRpgModItems.GOLD_RING_ABYSSQUARTZ.get(), 35.0D,
                IterRpgModItems.IRON_RING_ABYSSQUARTZ.get(), 20.0D);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.BASEETHERBURNOUTTHRESHOLD.get(),
                UUID_RING_MANA_CAP, "Spell Burnout threshold", manaCap, AttributeModifier.Operation.ADDITION);

        double defense = 0.0D;
        double toughness = 0.0D;
        if (equipped.contains(IterRpgModItems.NETHERITE_RING_DIAMOND.get())) {
            defense = 4.0D;
            toughness = 2.0D;
        } else if (equipped.contains(IterRpgModItems.GOLD_RING_DIAMOND.get())) {
            defense = 4.0D;
        } else if (equipped.contains(IterRpgModItems.IRON_RING_DIAMOND.get())) {
            defense = 2.0D;
        }
        IterBugFixHelper.applyTransientModifier(living, Attributes.ARMOR,
                UUID_RING_DEFENSE, "Armor", defense, AttributeModifier.Operation.ADDITION);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ARMOR_TOUGHNESS,
                UUID_RING_ARMOR_TOUGHNESS, "Armor toughness", toughness, AttributeModifier.Operation.ADDITION);

        double meleeDamage = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_MAGMANUM.get(), 0.1D,
                IterRpgModItems.GOLD_RING_MAGMANUM.get(), 0.075D,
                IterRpgModItems.IRON_RING_MAGMANUM.get(), 0.05D);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ATTACK_DAMAGE,
                UUID_RING_MELEE_DAMAGE, "Attack damage", meleeDamage, AttributeModifier.Operation.MULTIPLY_TOTAL);

        double attackSpeed = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_EMERALD.get(), 0.1D,
                IterRpgModItems.GOLD_RING_EMERALD.get(), 0.075D,
                IterRpgModItems.IRON_RING_EMERALD.get(), 0.05D);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ATTACK_SPEED,
                UUID_RING_ATTACK_SPEED, "Attack speed", attackSpeed, AttributeModifier.Operation.MULTIPLY_TOTAL);

        double maxHealth = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_SANGUARNET.get(), 4.0D,
                IterRpgModItems.GOLD_RING_SANGUARNET.get(), 3.0D,
                IterRpgModItems.IRON_RING_SANGUARNET.get(), 2.0D);
        IterBugFixHelper.applyTransientModifier(living, Attributes.MAX_HEALTH,
                UUID_RING_MAX_HEALTH, "Max health", maxHealth, AttributeModifier.Operation.ADDITION);

        double healthRegen = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_AWAKENED_SANGUARNET.get(), 0.25D,
                IterRpgModItems.GOLD_RING_AWAKENED_SANGUARNET.get(), 0.15D,
                IterRpgModItems.IRON_RING_AWAKENED_SANGUARNET.get(), 0.1D);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.ITEMREGENERATION.get(),
                UUID_RING_HEALTH_REGEN, "Regeneration", healthRegen, AttributeModifier.Operation.ADDITION);

        double spellPower = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_STARDUST_ICE.get(), 0.15D,
                IterRpgModItems.GOLD_RING_STARDUST_ICE.get(), 0.1D,
                IterRpgModItems.IRON_RING_STARDUST_ICE.get(), 0.05D);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.SPELLCASTINGPOWER.get(),
                UUID_RING_SPELL_POWER, "Spell power", spellPower, AttributeModifier.Operation.ADDITION);

        double rangedDamage = pickRingTier(equipped,
                IterRpgModItems.NETHERITE_RING_FLINT.get(), 0.1D,
                IterRpgModItems.GOLD_RING_FLINT.get(), 0.075D,
                IterRpgModItems.IRON_RING_FLINT.get(), 0.05D);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.RANGEDDAMAGE.get(),
                UUID_RING_RANGED_DAMAGE, "Ranged Damage", rangedDamage, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static double pickRingTier(Set<Item> equipped, Item netherite, double nv, Item gold, double gv, Item iron, double iv) {
        if (equipped.contains(netherite)) {
            return nv;
        }
        if (equipped.contains(gold)) {
            return gv;
        }
        if (equipped.contains(iron)) {
            return iv;
        }
        return 0.0D;
    }

    /**
     * 修复四维属性重算：修复敏捷倍率错读力量倍率的问题、对比 getBaseValue 避免覆盖外部修饰符、全属性判空并在 0 值时清理修饰符。
     */
    public static void handleStatCalculate(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        syncStatBaseIfLower(living, IterRpgModAttributes.STATSTRENGTH.get(), vars.levelsave_str);
        syncStatBaseIfLower(living, IterRpgModAttributes.STATDEXTERITY.get(), vars.levelsave_dex);
        syncStatBaseIfLower(living, IterRpgModAttributes.STATWISDOM.get(), vars.levelsave_wis);
        syncStatBaseIfLower(living, IterRpgModAttributes.STATVITALITY.get(), vars.levelsave_vit);

        double strEff = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATSTRENGTH.get(), 0.0D)
                * (1.0D + vars.multiplier_str / 25.0D);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ATTACK_DAMAGE,
                UUID_STAT_STR_FLAT, "Damage", strEff * 0.025D, AttributeModifier.Operation.ADDITION);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ATTACK_DAMAGE,
                UUID_STAT_STR_MULT, "Damage", strEff * 0.01D, AttributeModifier.Operation.MULTIPLY_TOTAL);

        // 修复原版错用 multiplier_str 计算敏捷加成的错误
        double dexEff = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATDEXTERITY.get(), 0.0D)
                * (1.0D + vars.multiplier_dex / 25.0D);
        IterBugFixHelper.applyTransientModifier(living, Attributes.MOVEMENT_SPEED,
                UUID_STAT_DEX_MOVE, "Speed", dexEff * 0.01D, AttributeModifier.Operation.MULTIPLY_BASE);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ATTACK_SPEED,
                UUID_STAT_DEX_ATKSPD, "Attack speed", dexEff * 0.01D, AttributeModifier.Operation.MULTIPLY_TOTAL);

        double vitEff = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATVITALITY.get(), 0.0D)
                * (1.0D + vars.multiplier_vit / 25.0D);
        IterBugFixHelper.applyTransientModifier(living, Attributes.MAX_HEALTH,
                UUID_STAT_VIT_HEALTH, "Max Health", vitEff * 0.4D, AttributeModifier.Operation.ADDITION);
        IterBugFixHelper.applyTransientModifier(living, Attributes.ARMOR_TOUGHNESS,
                UUID_STAT_VIT_TOUGHNESS, "Armor", vitEff * 0.1D, AttributeModifier.Operation.ADDITION);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.ITEMREGENERATION.get(),
                UUID_STAT_VIT_REGEN, "Regen", vitEff * 0.004D, AttributeModifier.Operation.ADDITION);

        double wisEff = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATWISDOM.get(), 0.0D)
                * (1.0D + vars.multiplier_wis / 25.0D);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.BASEETHERBURNOUTDISSIPATION.get(),
                UUID_STAT_WIS_DISSIPATION, "Ether Dissipation", wisEff * 0.02D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.BASEETHERBURNOUTTHRESHOLD.get(),
                UUID_STAT_WIS_THRESHOLD, "Ether Threshold", wisEff * 2.0D, AttributeModifier.Operation.ADDITION);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.SPELLCASTINGPOWER.get(),
                UUID_STAT_WIS_POWER, "Spellpower", wisEff * 0.025D, AttributeModifier.Operation.ADDITION);
        IterBugFixHelper.applyTransientModifier(living, IterRpgModAttributes.SPELLCOOLDOWN.get(),
                UUID_STAT_WIS_COOLDOWN, "Spell cooldown", wisEff * -0.0025D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static void syncStatBaseIfLower(LivingEntity living, Attribute attribute, double savedLevel) {
        AttributeInstance inst = living.getAttribute(attribute);
        if (inst != null && inst.getBaseValue() < savedLevel) {
            inst.setBaseValue(savedLevel);
        }
    }

    /**
     * 修复四维重置指令：将 12 次同步合并为 1 次，安全清零四维基值，并立刻重算清理全部 11 项旧瞬态修饰符。
     */
    public static void handleStatResetCommand(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.multiplier_str = 0.0D;
            cap.multiplier_dex = 0.0D;
            cap.multiplier_wis = 0.0D;
            cap.multiplier_vit = 0.0D;
            cap.levelsave_str = 0.0D;
            cap.levelsave_dex = 0.0D;
            cap.levelsave_wis = 0.0D;
            cap.levelsave_vit = 0.0D;
            cap.experience_str = 0.0D;
            cap.experience_dex = 0.0D;
            cap.experience_wis = 0.0D;
            cap.experience_vit = 0.0D;
            cap.syncPlayerVariables(living);
        });
        setBaseSafe(living, IterRpgModAttributes.STATSTRENGTH.get(), 0.0D);
        setBaseSafe(living, IterRpgModAttributes.STATDEXTERITY.get(), 0.0D);
        setBaseSafe(living, IterRpgModAttributes.STATWISDOM.get(), 0.0D);
        setBaseSafe(living, IterRpgModAttributes.STATVITALITY.get(), 0.0D);
        handleStatCalculate(living);
    }

    private static void setBaseSafe(LivingEntity living, Attribute attr, double value) {
        AttributeInstance inst = living.getAttribute(attr);
        if (inst != null) {
            inst.setBaseValue(value);
        }
    }

    /**
     * 修复四维经验累计：仅服务端、尊重事件取消、跳过创造/无敌帧白刷，并允许玩家受环境伤害增长体质经验。
     */
    public static void handleStatsLevel(LivingAttackEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        double amount = event.getAmount();
        if (source == null || amount < 0.025D) {
            return;
        }
        if (entity.isInvulnerableTo(source) || (entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        if (!IterRpgModVariables.MapVariables.get(entity.level()).stat_system) {
            return;
        }

        Entity direct = source.getDirectEntity();
        Entity attacker = source.getEntity();
        if (attacker instanceof Player attackerPlayer && !attackerPlayer.isCreative() && !attackerPlayer.isSpectator()
                && !source.is(TAG_IGNORE_BONUS) && direct != null && entity != attackerPlayer) {
            boolean isMagic = direct.getType().is(TAG_MAGIC_PROJECTILES) || source.is(ARCANE_DAMAGE);
            boolean isTrident = source.is(DamageTypes.TRIDENT);
            boolean isRanged = (source.is(DamageTypes.ARROW) || source.is(DamageTypes.THROWN)) && !direct.getType().is(TAG_MAGIC_PROJECTILES);
            boolean isMelee = source.is(DamageTypes.PLAYER_ATTACK);

            if (isMagic || isTrident || isRanged || isMelee) {
                attackerPlayer.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    if (isMagic) {
                        cap.experience_wis += amount;
                    } else if (isTrident) {
                        cap.experience_dex += amount / 2.0D;
                        cap.experience_str += amount / 2.0D;
                    } else if (isRanged) {
                        cap.experience_dex += amount;
                    } else {
                        cap.experience_str += amount;
                    }
                    cap.syncPlayerVariables(attackerPlayer);
                });
                handleStatsExpLevelup(attackerPlayer);
            }
        }

        if (entity instanceof Player victimPlayer && !victimPlayer.isCreative() && !victimPlayer.isSpectator()) {
            victimPlayer.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.experience_vit += amount;
                cap.syncPlayerVariables(victimPlayer);
            });
            handleStatsExpLevelupVit(victimPlayer);
        }
    }

    /**
     * 修复力量/敏捷/智慧升级：补齐 25 级上限防止无限叠力量、扣除阈值保留溢出经验，并使用标准可翻译 Component。
     */
    public static void handleStatsExpLevelup(Entity sourceEntity) {
        if (!(sourceEntity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            boolean dirty = false;
            boolean leveledUp = false;

            double strVal = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATSTRENGTH.get(), 0.0D);
            double strNeed = 100.0D * Math.pow(1.75D, cap.levelsave_str) + 200.0D;
            if (strVal < 25.0D && cap.levelsave_str < 25.0D && cap.experience_str >= strNeed) {
                cap.levelsave_str += 1.0D;
                cap.experience_str = Math.max(0.0D, cap.experience_str - strNeed);
                dirty = true;
                leveledUp = true;
                sendStatLevelUpMessage(living, "attribute.iter_rpg.stat_strength", Math.round(cap.levelsave_str));
            }

            double dexVal = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATDEXTERITY.get(), 0.0D);
            double dexNeed = 100.0D * Math.pow(1.75D, cap.levelsave_dex) + 200.0D;
            if (dexVal < 25.0D && cap.levelsave_dex < 25.0D && cap.experience_dex >= dexNeed) {
                cap.levelsave_dex += 1.0D;
                cap.experience_dex = Math.max(0.0D, cap.experience_dex - dexNeed);
                dirty = true;
                leveledUp = true;
                sendStatLevelUpMessage(living, "attribute.iter_rpg.stat_dexterity", Math.round(cap.levelsave_dex));
            }

            double wisVal = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATWISDOM.get(), 0.0D);
            double wisNeed = 100.0D * Math.pow(1.75D, cap.levelsave_wis) + 200.0D;
            if (wisVal < 25.0D && cap.levelsave_wis < 25.0D && cap.experience_wis >= wisNeed) {
                cap.levelsave_wis += 1.0D;
                cap.experience_wis = Math.max(0.0D, cap.experience_wis - wisNeed);
                dirty = true;
                leveledUp = true;
                sendStatLevelUpMessage(living, "attribute.iter_rpg.stat_wisdom", Math.round(cap.levelsave_wis));
            }

            if (dirty) {
                cap.syncPlayerVariables(living);
            }
            if (leveledUp) {
                living.getPersistentData().putBoolean("iterstatcalc", true);
                handleStatCalculate(living);
            }
        });
    }

    /**
     * 修复体质升级：安全判空、保留溢出经验并使用标准可翻译 Component。
     */
    public static void handleStatsExpLevelupVit(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            double vitVal = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.STATVITALITY.get(), 0.0D);
            double vitNeed = 75.0D * Math.pow(1.75D, cap.levelsave_vit) + 200.0D;
            if (vitVal < 25.0D && cap.levelsave_vit < 25.0D && cap.experience_vit >= vitNeed) {
                cap.levelsave_vit += 1.0D;
                cap.experience_vit = Math.max(0.0D, cap.experience_vit - vitNeed);
                cap.syncPlayerVariables(living);
                sendStatLevelUpMessage(living, "attribute.iter_rpg.stat_vitality", Math.round(cap.levelsave_vit));
                handleStatCalculate(living);
            }
        });
    }

    private static void sendStatLevelUpMessage(LivingEntity entity, String attrKey, long level) {
        if (entity instanceof Player player && !player.level().isClientSide()) {
            player.displayClientMessage(
                    Component.translatable("iterpg.stat.levelup1")
                            .append(Component.translatable(attrKey))
                            .append(Component.translatable("iterpg.stat.levelup2"))
                            .append(Component.literal(String.valueOf(level))),
                    true
            );
        }
    }

    /**
     * 修复玩家魔力与过载 tick：仅服务端执行、差异脏检查根除每 tick 同步风暴、完整扫描 0..35 背包、防阈值除零并夹逼法术槽位。
     */
    public static void handlePlayerManaTick(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || player instanceof FakePlayer) {
            return;
        }
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            boolean oldMageStatus = cap.MageStatus;
            boolean oldSpellbook = cap.spellbook;
            double oldSpellbookSlot = cap.spellbookslot;
            ItemStack oldSpellItem = cap.SpellItem != null ? cap.SpellItem : ItemStack.EMPTY;
            double oldThreshold = cap.EtherBurnoutThreshold;
            double oldBurnout = cap.EtherBurnout;

            ItemStack mainHand = player.getMainHandItem();
            ItemStack offHand = player.getOffhandItem();
            boolean isMage = mainHand.is(TAG_SPELLCASTING_FOCUSES)
                    || offHand.is(TAG_SPELLCASTING_FOCUSES)
                    || mainHand.is(TAG_MAGIC_ITEM)
                    || offHand.is(TAG_MAGIC_ITEM)
                    || cap.ManaOverlay;

            cap.MageStatus = isMage;
            if (isMage) {
                ItemStack bookStack = ItemStack.EMPTY;
                int cachedSlot = (int) cap.spellbookslot;
                if (cachedSlot >= 0 && cachedSlot < 36) {
                    ItemStack candidate = player.getInventory().getItem(cachedSlot);
                    if (candidate.is(IterRpgModItems.SPELL_BOOK.get())) {
                        bookStack = candidate;
                    }
                }
                if (bookStack.isEmpty()) {
                    cap.spellbook = false;
                    for (int slot = 0; slot < 36; slot++) {
                        ItemStack candidate = player.getInventory().getItem(slot);
                        if (candidate.is(IterRpgModItems.SPELL_BOOK.get())) {
                            bookStack = candidate;
                            cap.spellbook = true;
                            cap.spellbookslot = slot;
                            break;
                        }
                    }
                } else {
                    cap.spellbook = true;
                }

                if (cap.spellbook && !bookStack.isEmpty()) {
                    ItemStack selected = ItemStack.EMPTY;
                    Optional<IItemHandler> bookHandlerOpt = bookStack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).resolve();
                    if (bookHandlerOpt.isPresent()) {
                        IItemHandler handler = bookHandlerOpt.get();
                        int slots = handler.getSlots();
                        if (slots > 0) {
                            int idx = Mth.clamp((int) cap.SelectedSpell, 0, slots - 1);
                            selected = handler.getStackInSlot(idx).copy();
                        }
                    }
                    cap.SpellItem = selected;
                } else if (offHand.is(TAG_SPELL_SCROLLS) || offHand.is(TAG_PRIMITIVE_SPELLS)) {
                    cap.SpellItem = offHand.copy();
                } else {
                    cap.SpellItem = ItemStack.EMPTY;
                }
            }

            double dissipation = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.BASEETHERBURNOUTDISSIPATION.get(), 0.025D);
            double threshold = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.BASEETHERBURNOUTTHRESHOLD.get(), 50.0D);
            Enchantment condEnch = IterRpgModEnchantments.ARCANE_CONDUCTIVITY.get();
            Enchantment capEnch = IterRpgModEnchantments.ARCANE_CAPACITY.get();
            for (int i = 0; i < 4; i++) {
                ItemStack armor = player.getItemBySlot(EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, i));
                if (!armor.isEmpty()) {
                    dissipation += armor.getEnchantmentLevel(condEnch) * 0.0025D;
                    threshold += armor.getEnchantmentLevel(capEnch) * 2.5D;
                }
            }
            dissipation += threshold / 7500.0D;
            cap.EtherBurnoutThreshold = threshold;
            dissipation /= 5.0D;

            if (threshold > 0.0D && cap.EtherBurnout > threshold) {
                dissipation *= 1.0D + (cap.EtherBurnout / threshold - 1.0D) / 5.0D;
                handleEtherOverload(player);
            }

            if (cap.EtherBurnout > 0.0D) {
                if (cap.EtherBurnout <= dissipation) {
                    cap.EtherBurnout = 0.0D;
                } else {
                    cap.EtherBurnout -= dissipation;
                }
            } else if (cap.EtherBurnout < 0.0D) {
                cap.EtherBurnout = 0.0D;
            }

            boolean changed = oldMageStatus != cap.MageStatus
                    || oldSpellbook != cap.spellbook
                    || Double.compare(oldSpellbookSlot, cap.spellbookslot) != 0
                    || !ItemStack.matches(oldSpellItem, cap.SpellItem != null ? cap.SpellItem : ItemStack.EMPTY)
                    || Math.abs(oldThreshold - cap.EtherBurnoutThreshold) > 1.0E-6D
                    || Math.abs(oldBurnout - cap.EtherBurnout) > 1.0E-6D;

            if (changed) {
                cap.syncPlayerVariables(player);
            }
        });
    }

    /**
     * 修复饰品/装备回血 tick：仅服务端执行、缓存单 tick 治疗次数、饱和度下限保护 0、改用 heal(1.0F) 并消除无意义高频同步。
     */
    public static void handlePlayerItemRegenTick(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || player instanceof FakePlayer) {
            return;
        }
        double regen = IterBugFixHelper.safeGetAttributeValue(player, IterRpgModAttributes.ITEMREGENERATION.get(), 0.0D);
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            if (regen > 0.0D && player.isAlive() && player.getHealth() < player.getMaxHealth()) {
                cap.RegenTick += regen;
                if (cap.RegenTick >= 20.0D) {
                    int heals = (int) Math.floor(cap.RegenTick / 20.0D);
                    cap.RegenTick -= heals * 20.0D;
                    for (int i = 0; i < heals && player.isAlive() && player.getHealth() < player.getMaxHealth(); i++) {
                        float sat = player.getFoodData().getSaturationLevel();
                        player.getFoodData().setSaturation(Math.max(0.0F, sat - 0.1F));
                        player.heal(1.0F);
                    }
                }
            } else if (cap.RegenTick != 0.0D) {
                cap.RegenTick = 0.0D;
            }
        });
    }

    /**
     * 修复元素护甲冷却递减：仅服务端执行，且合并三项冷却为单次差异同步。
     */
    public static void handleArmorCooldownTick(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || player instanceof FakePlayer) {
            return;
        }
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            boolean dirty = false;
            if (cap.ElementalArmorCooldown > 0.0D) {
                cap.ElementalArmorCooldown = Math.max(0.0D, cap.ElementalArmorCooldown - 1.0D);
                dirty = true;
            }
            if (cap.ElementalArmorPassiveCooldown > 0.0D) {
                cap.ElementalArmorPassiveCooldown = Math.max(0.0D, cap.ElementalArmorPassiveCooldown - 1.0D);
                dirty = true;
            }
            if (cap.ElementalArmorAttackPassiveCooldown > 0.0D) {
                cap.ElementalArmorAttackPassiveCooldown = Math.max(0.0D, cap.ElementalArmorAttackPassiveCooldown - 1.0D);
                dirty = true;
            }
            if (dirty) {
                cap.syncPlayerVariables(player);
            }
        });
    }

    /**
     * 修复近战特殊攻击冷却递减：仅服务端执行，条件改为 > 0 避免减到 -1 并杜绝闲置同步。
     */
    public static void handleMeleeCooldownTick(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || player instanceof FakePlayer) {
            return;
        }
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            if (cap.MeleeAttackCooldown > 0.0D) {
                cap.MeleeAttackCooldown = Math.max(0.0D, cap.MeleeAttackCooldown - 1.0D);
                cap.syncPlayerVariables(player);
            } else if (cap.MeleeAttackCooldown < 0.0D) {
                cap.MeleeAttackCooldown = 0.0D;
                cap.syncPlayerVariables(player);
            }
        });
    }

    /**
     * 修复五元素符文诱怪：仅服务端执行、每 20 tick 采样一次消除每 tick 同步风暴、改发 S2C 特效包并修正对应符文诱饵清零逻辑。
     */
    public static void handleRuneLure(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (serverLevel.getGameTime() % 20L != 0L) {
            return;
        }
        Item item = itemstack.getItem();
        boolean isEarth = item == IterRpgModItems.EARTH_RUNE.get();
        boolean isWater = item == IterRpgModItems.WATER_RUNE.get();
        boolean isAir = item == IterRpgModItems.AIR_RUNE.get();
        boolean isFire = item == IterRpgModItems.FIRE_RUNE.get();
        boolean isVoid = item == IterRpgModItems.VOID_RUNE.get();
        if (!isEarth && !isWater && !isAir && !isFire && !isVoid) {
            return;
        }

        RandomSource random = serverLevel.getRandom();
        BlockPos pos = BlockPos.containing(x, y, z);
        Holder<Biome> biome = serverLevel.getBiome(pos);
        double max = 0.025D;
        TagKey<Block> elementBlockTag;

        if (isEarth) {
            if (biome.is(TAG_BIOME_IS_FOREST) || biome.is(TAG_BIOME_LUSH) || biome.is(TAG_BIOME_VILLAGE_PLAINS) || biome.is(TAG_BIOME_IS_JUNGLE)) {
                max += 0.025D;
            }
            elementBlockTag = TAG_EARTH_ELEMENT;
        } else if (isWater) {
            if ((serverLevel.canSeeSkyFromBelowWater(pos) && serverLevel.isRaining())
                    || biome.is(TAG_BIOME_IS_OCEAN) || biome.is(TAG_BIOME_IS_RIVER) || biome.is(TAG_BIOME_WATER) || biome.is(TAG_BIOME_SWAMP_HUT)) {
                max += 0.025D;
            }
            elementBlockTag = TAG_WATER_ELEMENT;
        } else if (isAir) {
            if (y >= 110.0D || (y >= 60.0D && (biome.is(new ResourceLocation("plains"))
                    || biome.is(new ResourceLocation("jagged_peaks"))
                    || biome.is(new ResourceLocation("frozen_peaks"))
                    || biome.is(new ResourceLocation("stony_peaks"))
                    || biome.is(new ResourceLocation("meadow"))))) {
                max += 0.025D;
            }
            elementBlockTag = TAG_AIR_ELEMENT;
        } else if (isFire) {
            if (serverLevel.dimension() == Level.NETHER) {
                max += 0.025D;
            }
            elementBlockTag = TAG_FIRE_ELEMENT;
        } else {
            if (serverLevel.dimension() == Level.END || (serverLevel.dimension() == Level.OVERWORLD && y <= -48.0D)) {
                max += 0.025D;
            }
            elementBlockTag = TAG_VOID_ELEMENT;
        }

        for (int i = 0; i < 6; i++) {
            BlockPos sample = pos.offset(Mth.nextInt(random, -8, 8), Mth.nextInt(random, -3, 5), Mth.nextInt(random, -8, 8));
            if (serverLevel.getBlockState(sample).is(elementBlockTag)) {
                max += 0.05D;
            }
        }

        // 每 20 tick 采样一次，累加 20 倍期望值保持相同平均诱怪节奏且彻底消除高频同步包
        double delta = Mth.nextDouble(random, 0.0D, max) * 20.0D;
        entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            if (isEarth) {
                cap.earth_lure += delta;
            } else if (isWater) {
                cap.water_lure += delta;
            } else if (isAir) {
                cap.air_lure += delta;
            } else if (isFire) {
                cap.fire_lure += delta;
            } else {
                cap.void_lure += delta;
            }

            if (cap.earth_lure < 50.0D && cap.water_lure < 50.0D && cap.air_lure < 50.0D && cap.fire_lure < 50.0D && cap.void_lure < 50.0D) {
                return;
            }
            cap.earth_lure = Math.min(cap.earth_lure, 45.0D);
            cap.water_lure = Math.min(cap.water_lure, 45.0D);
            cap.air_lure = Math.min(cap.air_lure, 45.0D);
            cap.fire_lure = Math.min(cap.fire_lure, 45.0D);
            cap.void_lure = Math.min(cap.void_lure, 45.0D);

            if (!ElementalsSpawnConditionProcedure.execute(serverLevel, x, y, z)) {
                return;
            }

            for (int attempt = 0; attempt < 6; attempt++) {
                int ox = Mth.nextInt(random, -8, 8);
                int oz = Mth.nextInt(random, -8, 8);
                for (int oy = -1; oy < 7; oy++) {
                    BlockPos spawnPos = pos.offset(ox, oy + 1, oz);
                    if (!serverLevel.getBlockState(spawnPos).canOcclude() && !serverLevel.getBlockState(spawnPos.above()).canOcclude()) {
                        cap.earth_lure = isEarth ? 0.0D : cap.earth_lure / 2.0D;
                        cap.water_lure = isWater ? 0.0D : cap.water_lure / 2.0D;
                        cap.air_lure = isAir ? 0.0D : cap.air_lure / 2.0D;
                        cap.fire_lure = isFire ? 0.0D : cap.fire_lure / 2.0D;
                        cap.void_lure = isVoid ? 0.0D : cap.void_lure / 2.0D;
                        cap.syncPlayerVariables(entity);

                        if (entity instanceof ServerPlayer sp && !(sp instanceof FakePlayer)) {
                            IterBugFixNetwork.sendRuneActivationEffect(sp, itemstack);
                        }

                        SimpleParticleType particle;
                        EntityType<?> elementalType;
                        if (isEarth) {
                            particle = (SimpleParticleType) IterRpgModParticleTypes.EARTH_SIGIL.get();
                            elementalType = IterRpgModEntities.EARTH_ELEMENTAL.get();
                        } else if (isWater) {
                            particle = (SimpleParticleType) IterRpgModParticleTypes.WATER_SIGIL.get();
                            elementalType = IterRpgModEntities.WATER_ELEMENTAL.get();
                        } else if (isAir) {
                            particle = (SimpleParticleType) IterRpgModParticleTypes.AIR_SIGIL.get();
                            elementalType = IterRpgModEntities.AIR_ELEMENTAL.get();
                        } else if (isFire) {
                            particle = (SimpleParticleType) IterRpgModParticleTypes.FIRE_SIGIL.get();
                            elementalType = IterRpgModEntities.FIRE_ELEMENTAL.get();
                        } else {
                            particle = (SimpleParticleType) IterRpgModParticleTypes.VOID_SIGIL.get();
                            elementalType = IterRpgModEntities.VOID_ELEMENTAL.get();
                        }
                        serverLevel.sendParticles(particle, spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 20, 0.8D, 0.8D, 0.8D, 0.01D);
                        Entity spawned = elementalType.spawn(serverLevel, spawnPos, MobSpawnType.MOB_SUMMONED);
                        if (spawned != null) {
                            spawned.setYRot(random.nextFloat() * 360.0F);
                        }
                        return;
                    }
                }
            }
        });
    }

    /**
     * 修复以太过载减益：防阈值除零，并使用防风暴效果刷新避免每 tick 重复下发药水数据包。
     */
    public static void handleEtherOverload(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        if (vars.EtherBurnoutThreshold <= 0.0D) {
            return;
        }
        double ratio = vars.EtherBurnout / vars.EtherBurnoutThreshold;
        if (ratio > 1.35D) {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.WEAKNESS, 100, 3, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.MOVEMENT_SLOWDOWN, 100, 2, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.DARKNESS, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.BLINDNESS, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.CONFUSION, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.HUNGER, 100, 1, false, true, 40);
            if (!living.hasEffect(MobEffects.WITHER)) {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 15, 2, false, true));
            }
        } else if (ratio > 1.25D) {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.WEAKNESS, 100, 3, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.DARKNESS, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.CONFUSION, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.HUNGER, 100, 1, false, true, 40);
            if (!living.hasEffect(MobEffects.WITHER)) {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 25, 1, false, true));
            }
        } else if (ratio > 1.1D) {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.WEAKNESS, 100, 2, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.MOVEMENT_SLOWDOWN, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.DARKNESS, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.HUNGER, 100, 0, false, true, 40);
            if (!living.hasEffect(MobEffects.WITHER)) {
                living.addEffect(new MobEffectInstance(MobEffects.WITHER, 45, 0, false, true));
            }
        } else if (ratio > 1.05D) {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.WEAKNESS, 100, 1, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.MOVEMENT_SLOWDOWN, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.HUNGER, 100, 0, false, true, 40);
        } else {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.WEAKNESS, 100, 0, false, true, 40);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.HUNGER, 100, 0, false, true, 40);
        }
    }

    private static ItemStack getHeldFocus(LivingEntity living) {
        ItemStack useItem = living.getUseItem();
        if (!useItem.isEmpty() && useItem.is(TAG_SPELLCASTING_FOCUSES)) {
            return useItem;
        }
        ItemStack main = living.getMainHandItem();
        if (!main.isEmpty() && main.is(TAG_SPELLCASTING_FOCUSES)) {
            return main;
        }
        ItemStack off = living.getOffhandItem();
        if (!off.isEmpty() && off.is(TAG_SPELLCASTING_FOCUSES)) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    /**
     * 修复法杖耗蓝计算：修复 RIGOUR 附魔整数除法恒为 0 导致减耗失效的 Bug，并安全判空属性。
     */
    public static double handleWandReturnMana(Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return 0.0D;
        }
        ItemStack wand = getHeldFocus(living);
        double manaCost = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.SPELLBURNOUTMULTIPLIER.get(), 0.0D);
        if (CuriosApi.getCuriosHelper().findEquippedCurio(IterRpgModItems.ARCANE_BOUQUETE.get(), living).isPresent()) {
            manaCost *= 0.92D;
        }
        int rigour = EnchantmentHelper.getItemEnchantmentLevel(IterRpgModEnchantments.RIGOUR.get(), wand);
        if (rigour > 0) {
            manaCost *= Math.max(0.1D, 1.0D - (double) rigour / 15.0D);
        }
        return Math.max(0.0D, manaCost);
    }

    /**
     * 修复法杖冷却计算：安全判空属性并防止过载阈值为 0 引发除零 NaN。
     */
    public static double handleWandReturnCooldown(Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return 0.0D;
        }
        ItemStack wand = getHeldFocus(living);
        double cooldown = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.SPELLCOOLDOWN.get(), 0.0D);
        int dex = EnchantmentHelper.getItemEnchantmentLevel(IterRpgModEnchantments.DEXTERITY.get(), wand);
        if (dex > 0) {
            cooldown *= Math.max(0.1D, 1.0D - (double) dex / 12.5D);
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        if (vars.EtherBurnoutThreshold > 0.0D && vars.EtherBurnout >= vars.EtherBurnoutThreshold * 0.75D) {
            cooldown *= 1.0D + (vars.EtherBurnout - vars.EtherBurnoutThreshold * 0.75D) / vars.EtherBurnoutThreshold;
        }
        return Math.max(0.0D, cooldown);
    }

    /**
     * 修复法杖强度计算：只读读取法术等级不污染空堆、防止过载阈值除零，并仅在服务端数值变化时同步。
     */
    public static double handleWandReturnPower(Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return 0.0D;
        }
        ItemStack wand = living.getMainHandItem();
        double power = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.SPELLCASTINGPOWER.get(), 0.0D);
        power += DomainPowerAddProcedure.execute(living);
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        power += IterBugFixHelper.getTagDouble(vars.SpellItem, "level", 0.0D) / 10.0D;

        if (CuriosApi.getCuriosHelper().findEquippedCurio(IterRpgModItems.ANCIENT_KNOWLEDGE.get(), living).isPresent()) {
            power += 0.15D;
        }
        int attunement = EnchantmentHelper.getItemEnchantmentLevel(IterRpgModEnchantments.ATTUNEMENT.get(), wand);
        if (attunement > 0) {
            power *= 1.0D + attunement * 0.025D;
            power += attunement * 0.025D;
        }
        if (vars.EtherBurnoutThreshold > 0.0D && vars.EtherBurnout >= vars.EtherBurnoutThreshold * 0.75D) {
            power /= 1.0D + (vars.EtherBurnout - vars.EtherBurnoutThreshold * 0.75D) / vars.EtherBurnoutThreshold;
        }
        if (!living.level().isClientSide() && Math.abs(vars.wandpowerstore - power) > 1.0E-6D) {
            double finalPower = power;
            living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.wandpowerstore = finalPower;
                cap.syncPlayerVariables(living);
            });
        }
        return power;
    }

    private static int getSpellTier(ItemStack stack, String[] outKey) {
        if (stack.is(TAG_SPELL_TIER_PRIMITIVE)) {
            outKey[0] = "iterpg.spell.level.primitive";
            return 1;
        }
        if (stack.is(TAG_SPELL_TIER_NOVICE)) {
            outKey[0] = "iterpg.spell.level.novice";
            return 2;
        }
        if (stack.is(TAG_SPELL_TIER_ADVANCED)) {
            outKey[0] = "iterpg.spell.level.advanced";
            return 3;
        }
        if (stack.is(TAG_SPELL_TIER_EXPERT)) {
            outKey[0] = "iterpg.spell.level.expert";
            return 4;
        }
        if (stack.is(TAG_SPELL_TIER_FABLED)) {
            outKey[0] = "iterpg.spell.level.fabled";
            return 5;
        }
        if (stack.is(TAG_SPELL_TIER_PRIMEVAL)) {
            outKey[0] = "iterpg.spell.level.primeval";
            return 6;
        }
        outKey[0] = "iterpg.spell.level.basic";
        return 0;
    }

    private static int getCastTier(ItemStack focus, String[] outKey) {
        if (focus.is(TAG_SPELLCAST_TIER_PRIMITIVE)) {
            outKey[0] = "iterpg.spell.level.primitive";
            return 1;
        }
        if (focus.is(TAG_SPELLCAST_TIER_NOVICE)) {
            outKey[0] = "iterpg.spell.level.novice";
            return 2;
        }
        if (focus.is(TAG_SPELLCAST_TIER_ADVANCED)) {
            outKey[0] = "iterpg.spell.level.advanced";
            return 3;
        }
        if (focus.is(TAG_SPELLCAST_TIER_EXPERT)) {
            outKey[0] = "iterpg.spell.level.expert";
            return 4;
        }
        if (focus.is(TAG_SPELLCAST_TIER_FABLED)) {
            outKey[0] = "iterpg.spell.level.fabled";
            return 5;
        }
        if (focus.is(TAG_SPELLCAST_TIER_PRIMEVAL)) {
            outKey[0] = "iterpg.spell.level.primeval";
            return 6;
        }
        outKey[0] = "iterpg.spell.level.basic";
        return 0;
    }

    /**
     * 修复基础法术施放：仅服务端结算、缓存标签查询、使用可翻译 Component 提示，并合并变量同步。
     */
    public static void handleSpellCastBase(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack focus = living.getMainHandItem();
        if (focus.isEmpty() || !focus.is(TAG_SPELLCASTING_FOCUSES)) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        ItemStack spellStack = vars.SpellItem != null ? vars.SpellItem : ItemStack.EMPTY;
        if (spellStack.isEmpty()) {
            return;
        }
        if (living instanceof Player player) {
            if (player.getCooldowns().isOnCooldown(spellStack.getItem()) || player.getCooldowns().isOnCooldown(focus.getItem())) {
                return;
            }
        }

        String[] spellKey = new String[1];
        String[] castKey = new String[1];
        int spellTier = getSpellTier(spellStack, spellKey);
        int castTier = getCastTier(focus, castKey);
        if (castTier < spellTier) {
            if (living instanceof Player player) {
                player.displayClientMessage(
                        Component.translatable("iterpg.spell.levelfail")
                                .append(Component.translatable("iterpg.spell.castlevel"))
                                .append(Component.translatable(castKey[0]))
                                .append(Component.translatable("iterpg.spell.spelllevel"))
                                .append(Component.translatable(spellKey[0])),
                        true
                );
            }
            return;
        }

        double cdMult = handleWandReturnCooldown(living);
        double manaMult = handleWandReturnMana(living);
        Item spellItem = spellStack.getItem();
        boolean cast = false;
        double cooldown = 0.0D;
        double mana = 0.0D;

        if (spellItem == IterRpgModItems.SPELL_ETHERBOLT.get()) {
            cooldown = 20.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            ArcaneBoltCastProcedure.execute(living);
        } else if (spellItem == IterRpgModItems.SPELL_LESSER_HEAL.get()) {
            cooldown = 100.0D * cdMult;
            mana = 5.0D * manaMult;
            cast = true;
            LesserHealCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_ETHERBLAST.get()) {
            cooldown = 45.0D * cdMult;
            mana = 5.0D * manaMult;
            cast = true;
            ArcaneBlastCastProcedure.execute(living);
        } else if (spellItem == IterRpgModItems.SPELL_IGNITE.get()) {
            cooldown = 35.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            IgniteCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_GUST.get()) {
            cooldown = 35.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            GustCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_SPLASHES.get()) {
            cooldown = 35.0D * cdMult;
            mana = 1.0D * manaMult;
            cast = true;
            SplashesCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_CULTIVATE.get()) {
            cooldown = 115.0D * cdMult;
            mana = 8.0D * manaMult;
            cast = true;
            CultivateCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_EMBERS.get()) {
            cooldown = 25.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            EmbersCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_DROPLETS.get()) {
            cooldown = 10.0D * cdMult;
            mana = 1.0D * manaMult;
            cast = true;
            DropletsCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_ZAP.get()) {
            cooldown = 20.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            ZapCastProcedure.execute(serverLevel, living);
        } else if (spellItem == IterRpgModItems.SPELL_POISON_GAS.get()) {
            cooldown = 40.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            PoisonGasCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_FLAMEBOLT.get()) {
            cooldown = 25.0D * cdMult;
            mana = 4.0D * manaMult;
            cast = true;
            FlameboltCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_FROST_SPIKE.get()) {
            cooldown = 25.0D * cdMult;
            mana = 4.0D * manaMult;
            cast = true;
            FrostSpikeCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_SCRIBBLES.get()) {
            cooldown = 14.0D * cdMult;
            mana = 1.0D * manaMult;
            cast = true;
            ScribblesCastProcedure.execute(serverLevel, living);
        } else if (spellItem == IterRpgModItems.SPELL_RECALL.get()) {
            cooldown = 5000.0D * cdMult;
            mana = 50.0D * manaMult;
            cast = true;
            RecallCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_MEND.get()) {
            cooldown = 50.0D * cdMult;
            mana = 20.0D * manaMult;
            cast = true;
            MendCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_SEEKING_CHARGE.get()) {
            cooldown = 25.0D * cdMult;
            mana = 4.0D * manaMult;
            cast = true;
            SeekingChargeCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_WINDSTRIKE.get()) {
            cooldown = 25.0D * cdMult;
            mana = 4.0D * manaMult;
            cast = true;
            WindStrikeCastProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_LEAP.get() && living.onGround()) {
            cooldown = 65.0D * cdMult;
            mana = 10.0D * manaMult;
            cast = true;
            SpellCastLeapProcedure.execute(serverLevel, x, y, z, living);
        } else if (spellItem == IterRpgModItems.SPELL_STRIKE.get()) {
            cooldown = 15.0D * cdMult;
            mana = 2.0D * manaMult;
            cast = true;
            StrikeCastProcedure.execute(serverLevel, living);
        }

        if (!cast) {
            return;
        }
        int cdTicks = Math.max(0, (int) cooldown);
        double finalMana = mana;
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(spellItem, cdTicks);
            player.getCooldowns().addCooldown(focus.getItem(), cooldown >= 100.0D ? 50 : (int) (cooldown * 0.5D));
        }
        living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.EtherBurnout += finalMana;
            cap.etherstore = finalMana;
            cap.syncPlayerVariables(living);
        });
        playSoundServer(serverLevel, x, y, z, "entity.experience_orb.pickup", SoundSource.PLAYERS, 0.5F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 1.5D, 1.75D));
        living.swing(InteractionHand.MAIN_HAND, true);
        handleAftercastEffect(living);
    }

    /**
     * 修复特殊法杖专属技能施放：仅服务端执行、未匹配特殊法杖时不误扣耐久与进入冷却，合并同步。
     */
    public static void handleSpellCastSpecial(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack focus = living.getMainHandItem();
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        ItemStack spellStack = vars.SpellItem != null ? vars.SpellItem : ItemStack.EMPTY;

        if (!spellStack.isEmpty() || focus.isEmpty() || !focus.is(TAG_SPELLCASTING_FOCUSES)) {
            handleSpellCastBase(serverLevel, x, y, z, living);
            return;
        }
        if (living instanceof Player player && player.getCooldowns().isOnCooldown(focus.getItem())) {
            return;
        }

        double cdMult = handleWandReturnCooldown(living);
        double manaMult = handleWandReturnMana(living);
        boolean cast = false;
        double cooldown = 0.0D;
        double mana = 0.0D;

        if (focus.is(IterRpgModItems.HYDRA_STAFF.get())) {
            cooldown = 115.0D * cdMult;
            mana = 25.0D * manaMult;
            cast = true;
            HydraSpecialSpellProcedure.execute(serverLevel, x, y, z, living);
        } else if (focus.is(IterRpgModItems.SMOLDERING_TOME.get())) {
            cooldown = 15.0D * cdMult;
            mana = 4.0D * manaMult;
            cast = true;
            SmolderingTomeCastSpecialProcedure.execute(serverLevel, x, y, z, living);
        } else if (focus.is(IterRpgModItems.THUNDERCLAP.get())) {
            cooldown = 35.0D * cdMult;
            mana = 10.0D * manaMult;
            cast = true;
            ThunderclapCastProcedure.execute(serverLevel, living);
        }

        if (!cast) {
            return;
        }
        double finalMana = mana;
        living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.EtherBurnout += finalMana;
            cap.etherstore = finalMana;
            cap.syncPlayerVariables(living);
        });
        playSoundServer(serverLevel, x, y, z, "entity.experience_orb.pickup", SoundSource.PLAYERS, 0.5F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 1.5D, 1.75D));
        living.swing(InteractionHand.MAIN_HAND, true);
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(focus.getItem(), cooldown >= 100.0D ? 75 : (int) (cooldown * 0.75D));
        }
        handleAftercastEffect(living);
    }

    /**
     * 修复施法后置效果：仅服务端通过安全耐久扣减（尊重创造与耐久附魔），并安全切换熔岩法杖法术槽位。
     */
    public static void handleAftercastEffect(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        ItemStack focus = living.getMainHandItem();
        if (focus.isEmpty()) {
            return;
        }
        boolean isMagmanumStaff = focus.is(IterRpgModItems.MAGMANUM_STAFF.get());
        IterBugFixHelper.safeDamageItem(focus, 1, living, InteractionHand.MAIN_HAND);
        if (isMagmanumStaff) {
            int nextSlot = Mth.nextInt(living.level().getRandom(), 1, 6);
            living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.SelectedSpell = nextSlot;
                cap.syncPlayerVariables(living);
            });
        }
    }

    // ==================== 第四组A：封印进度、元素武器与元素/紫水晶护甲修复 ====================

    private static final TagKey<Item> TAG_FORGE_SWORD = ItemTags.create(new ResourceLocation("forge", "sword"));
    private static final TagKey<Item> TAG_FORGE_SCYTHE = ItemTags.create(new ResourceLocation("forge", "scythe"));
    private static final TagKey<Item> TAG_FORGE_FLAIL = ItemTags.create(new ResourceLocation("forge", "flail"));
    private static final TagKey<Item> TAG_FORGE_SPEAR = ItemTags.create(new ResourceLocation("forge", "spear"));
    private static final TagKey<Item> TAG_FORGE_DAGGER = ItemTags.create(new ResourceLocation("forge", "dagger"));
    private static final TagKey<Item> TAG_FORGE_AXE = ItemTags.create(new ResourceLocation("forge", "axe"));
    private static final TagKey<Item> TAG_EARTH_SET = ItemTags.create(new ResourceLocation("iter_rpg", "earth_set"));
    private static final TagKey<Item> TAG_WATER_SET = ItemTags.create(new ResourceLocation("iter_rpg", "water_set"));
    private static final TagKey<Item> TAG_AIR_SET = ItemTags.create(new ResourceLocation("iter_rpg", "air_set"));
    private static final TagKey<Item> TAG_FIRE_SET = ItemTags.create(new ResourceLocation("iter_rpg", "fire_set"));
    private static final TagKey<Item> TAG_VOID_SET = ItemTags.create(new ResourceLocation("iter_rpg", "void_set"));
    private static final TagKey<Item> TAG_ARMOR_ELEMENTAL = ItemTags.create(new ResourceLocation("iter_rpg", "armor_elemental"));

    /**
     * 修复元素封印进度广播：直接遍历当前维度玩家替代 512 格全实体扫描，并使用安全进度授予避免空指针。
     */
    public static void handleSealsAdvancements(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        IterRpgModVariables.MapVariables mapVars = IterRpgModVariables.MapVariables.get(serverLevel);
        boolean allUnlocked = mapVars.unlocked_earth && mapVars.unlocked_water && mapVars.unlocked_air && mapVars.unlocked_fire && mapVars.unlocked_void;
        double maxDistSqr = 256.0D * 256.0D;
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(x, y, z) <= maxDistSqr) {
                IterBugFixHelper.safeGrantAdvancement(player, "iter_rpg:adv_elementals");
                if (allUnlocked) {
                    IterBugFixHelper.safeGrantAdvancement(player, "iter_rpg:adv_all_elements");
                }
            }
        }
    }

    /**
     * 修复元素武器攻击触发：仅服务端执行、缓存武器标签、空气击退受击退抗性约束并标记速度同步。
     */
    public static void handleElementalAttack(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceEntity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        double attackPower = 0.0D;
        if (itemstack.is(TAG_FORGE_SWORD)) {
            attackPower = 1.0D;
        } else if (itemstack.is(TAG_FORGE_SCYTHE)) {
            attackPower = 1.0D;
            ScytheSplashDamageProcedure.execute(serverLevel, x, y, z, sourceEntity, itemstack);
        } else if (itemstack.is(TAG_FORGE_FLAIL)) {
            attackPower = 2.0D;
            FlailPlaysoundProcedure.execute(serverLevel, x, y, z);
        } else if (itemstack.is(TAG_FORGE_SPEAR)) {
            attackPower = 1.0D;
        } else if (itemstack.is(TAG_FORGE_DAGGER)) {
            attackPower = 0.6D;
        } else if (itemstack.is(TAG_FORGE_AXE)) {
            attackPower = 1.5D;
        }

        double cy = entity.getY() + entity.getBbHeight() / 2.0D;
        if (itemstack.is(TAG_EARTH_SET)) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.EARTH_SIGIL.get(),
                    entity.getX(), cy, entity.getZ(), 5, 0.32D, 0.32D, 0.32D, 0.05D);
            if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.POISON, (int) (200.0D * attackPower), 0, false, true));
            }
        } else if (itemstack.is(TAG_WATER_SET)) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WATER_SIGIL.get(),
                    entity.getX(), cy, entity.getZ(), 5, 0.32D, 0.32D, 0.32D, 0.05D);
            entity.setTicksFrozen((int) (entity.getTicksFrozen() + 125.0D * attackPower));
        } else if (itemstack.is(TAG_AIR_SET)) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.AIR_SIGIL.get(),
                    entity.getX(), cy, entity.getZ(), 5, 0.32D, 0.32D, 0.32D, 0.05D);
            if (sourceEntity.isShiftKeyDown()) {
                double kbResist = IterBugFixHelper.safeGetAttributeValue(entity, Attributes.KNOCKBACK_RESISTANCE, 0.0D);
                double scale = Math.max(0.0D, 1.0D - kbResist);
                if (scale > 0.0D) {
                    Vec3 look = sourceEntity.getLookAngle();
                    entity.setDeltaMovement(new Vec3(look.x * attackPower * 1.16D * scale, 0.25D * scale, look.z * attackPower * 1.16D * scale));
                    entity.hurtMarked = true;
                }
                if (entity instanceof LivingEntity living) {
                    living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, (int) (12.0D * attackPower), 0, false, true));
                }
            } else if (entity instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, (int) (16.0D * attackPower), 0, false, true));
            }
        } else if (itemstack.is(TAG_FIRE_SET)) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.FIRE_SIGIL.get(),
                    entity.getX(), cy, entity.getZ(), 5, 0.32D, 0.32D, 0.32D, 0.05D);
            entity.setSecondsOnFire((int) (7.5D * attackPower));
        } else if (itemstack.is(TAG_VOID_SET)) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.VOID_SIGIL.get(),
                    entity.getX(), cy, entity.getZ(), 5, 0.32D, 0.32D, 0.32D, 0.05D);
            IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(sourceEntity);
            if (vars.MeleeAttackCooldown <= 0.0D && entity instanceof LivingEntity living) {
                sourceEntity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    cap.MeleeAttackCooldown = 13.0D;
                    cap.syncPlayerVariables(sourceEntity);
                });
                double damage = Math.max(1.5D * attackPower, living.getHealth() * 0.075D);
                damage = Math.min(damage, 5.0D * attackPower);
                living.hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, sourceEntity), (float) damage);
            }
        }
    }

    /**
     * 修复元素护甲攻击被动：仅服务端、尊重事件取消与无敌帧、防重入、修补森林藤蔓生成判空并合并变量同步。
     */
    public static void handleElementalArmorPassiveOnHit(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_ELEMENTAL_ARMOR_PASSIVE.get()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel) || !entity.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        double amount = event.getAmount();
        if (source == null || amount < 0.05D || source.is(TAG_IGNORE_BONUS)) {
            return;
        }
        if (entity.isInvulnerableTo(source) || (entity.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        Entity direct = source.getDirectEntity();
        Entity attacker = source.getEntity();
        if (direct == null || !(attacker instanceof Player player)) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(player);
        if (vars.ElementalArmorAttackPassiveCooldown >= 1.0D) {
            return;
        }
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!feet.is(TAG_ARMOR_ELEMENTAL) || !legs.is(TAG_ARMOR_ELEMENTAL) || !chest.is(TAG_ARMOR_ELEMENTAL) || !head.is(TAG_ARMOR_ELEMENTAL)) {
            return;
        }

        if (vars.ElementalArmorAttackPassive < serverLevel.getRandom().nextDouble()) {
            player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.ElementalArmorAttackPassiveCooldown = 2.0D;
                cap.ElementalArmorAttackPassive += 0.1D + amount * 0.0025D;
                cap.syncPlayerVariables(player);
            });
            return;
        }

        IN_ELEMENTAL_ARMOR_PASSIVE.set(Boolean.TRUE);
        try {
            boolean isMagic = direct.getType().is(TAG_MAGIC_PROJECTILES) || source.is(ARCANE_DAMAGE);
            boolean isRanged = source.is(DamageTypes.ARROW) || source.is(DamageTypes.THROWN);
            boolean isMelee = source.is(DamageTypes.PLAYER_ATTACK);
            double cy = entity.getY() + entity.getBbHeight() / 2.0D;

            double[] nextPassive = new double[]{0.0D};
            double[] nextCooldown = new double[]{vars.ElementalArmorAttackPassiveCooldown};

            if (feet.is(IterRpgModItems.EARTH_ARMOR_BOOTS.get())
                    && legs.is(IterRpgModItems.EARTH_ARMOR_LEGGINGS.get())
                    && chest.is(IterRpgModItems.EARTH_ARMOR_CHESTPLATE.get())
                    && head.is(IterRpgModItems.EARTH_ARMOR_HELMET.get())) {
                if (isMelee) {
                    nextCooldown[0] = 20.0D;
                    spawnItemServer(serverLevel, entity.getX(), cy, entity.getZ(), new ItemStack(IterRpgModItems.BLOODFRUIT.get()));
                } else if (isMagic) {
                    nextCooldown[0] = 20.0D;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.EARTH_SIGIL.get(),
                            entity.getX(), cy, entity.getZ(), 6, 0.0D, 0.0D, 0.0D, 0.025D);
                    Entity vines = IterRpgModEntities.FOREST_VINES.get().spawn(
                            serverLevel, BlockPos.containing(entity.getX(), Math.floor(entity.getY()), entity.getZ()), MobSpawnType.MOB_SUMMONED);
                    if (vines != null) {
                        vines.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
                        vines.getPersistentData().putBoolean("friendly", true);
                    }
                } else if (isRanged) {
                    nextPassive[0] = 0.1D;
                    nextCooldown[0] = 5.0D;
                    entity.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0, false, true));
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_LEAF.get(),
                            entity.getX(), cy, entity.getZ(), 8, 0.0D, 0.0D, 0.0D, 0.05D);
                }
            } else if (feet.is(IterRpgModItems.WATER_ARMOR_BOOTS.get())
                    && legs.is(IterRpgModItems.WATER_ARMOR_LEGGINGS.get())
                    && chest.is(IterRpgModItems.WATER_ARMOR_CHESTPLATE.get())
                    && head.is(IterRpgModItems.WATER_ARMOR_HELMET.get())) {
                if (isMelee) {
                    nextCooldown[0] = 20.0D;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WATER_SIGIL.get(),
                            entity.getX(), cy, entity.getZ(), 8, 0.0D, 0.0D, 0.0D, 0.05D);
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, true));
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, true));
                } else if (isMagic) {
                    nextPassive[0] = -0.25D;
                    nextCooldown[0] = 40.0D;
                } else if (isRanged) {
                    nextCooldown[0] = 40.0D;
                }
            } else if (feet.is(IterRpgModItems.AIR_ARMOR_BOOTS.get())
                    && legs.is(IterRpgModItems.AIR_ARMOR_LEGGINGS.get())
                    && chest.is(IterRpgModItems.AIR_ARMOR_CHESTPLATE.get())
                    && head.is(IterRpgModItems.AIR_ARMOR_HELMET.get())) {
                if (isMelee) {
                    nextCooldown[0] = 20.0D;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WATER_SIGIL.get(),
                            entity.getX(), cy, entity.getZ(), 8, 0.0D, 0.0D, 0.0D, 0.05D);
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, true));
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0, false, true));
                } else if (isMagic) {
                    nextCooldown[0] = 40.0D;
                } else if (isRanged) {
                    nextCooldown[0] = 50.0D;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.AIR_SIGIL.get(),
                            entity.getX(), cy, entity.getZ(), 8, 0.0D, 0.0D, 0.0D, 0.05D);
                    entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 75, 0, false, true));
                }
            }

            player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.ElementalArmorAttackPassive = nextPassive[0];
                cap.ElementalArmorAttackPassiveCooldown = nextCooldown[0];
                cap.syncPlayerVariables(player);
            });
        } finally {
            IN_ELEMENTAL_ARMOR_PASSIVE.set(Boolean.FALSE);
        }
    }

    /**
     * 修复多元素护甲 tick：仅服务端执行、只读检查 element 标签避免污染干净护甲。
     */
    public static void handleElementalArmorTick(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack feet = living.getItemBySlot(EquipmentSlot.FEET);
        ItemStack legs = living.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chest = living.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = living.getItemBySlot(EquipmentSlot.HEAD);
        if (!feet.is(IterRpgModItems.ELEMENTAL_ARMOR_BOOTS.get())
                || !legs.is(IterRpgModItems.ELEMENTAL_ARMOR_LEGGINGS.get())
                || !chest.is(IterRpgModItems.ELEMENTAL_ARMOR_CHESTPLATE.get())
                || !head.is(IterRpgModItems.ELEMENTAL_ARMOR_HELMET.get())) {
            return;
        }
        double elem = IterBugFixHelper.getTagDouble(feet, "element", 0.0D);
        if (IterBugFixHelper.getTagDouble(legs, "element", 0.0D) == elem
                && IterBugFixHelper.getTagDouble(chest, "element", 0.0D) == elem
                && IterBugFixHelper.getTagDouble(head, "element", 0.0D) == elem) {
            if (elem == 0.0D) {
                handleEarthArmorSetBonus(serverLevel, x, y, z, living, itemstack);
            } else if (elem == 1.0D) {
                handleWaterOrOceanArmorSetBonus(serverLevel, x, y, z, living);
            } else if (elem == 2.0D) {
                SkyArmorSetBonusProcedure.execute(living);
            } else if (elem == 3.0D) {
                handleHellArmorSetBonus(serverLevel, x, y, z, living);
            } else if (elem == 4.0D) {
                handleEndArmorSetBonus(serverLevel, x, y, z, living, itemstack);
            }
        }
        double switchCd = IterBugFixHelper.getTagDouble(itemstack, "switchcooldown", 0.0D);
        if (switchCd > 0.0D) {
            itemstack.getOrCreateTag().putDouble("switchcooldown", Math.max(0.0D, switchCd - 1.0D));
        }
    }

    /**
     * 修复水/海洋元素套装效果：仅服务端执行、限制氧气上限并用防风暴刷新施加海豚恩惠。
     */
    public static void handleWaterOrOceanArmorSetBonus(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof Player player)) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(player);
        if (player.isUnderWater() && !player.isSwimming() && vars.ElementalArmorCooldown <= 1.0D && player.getAirSupply() < 290) {
            player.setAirSupply(Math.min(player.getMaxAirSupply(), player.getAirSupply() + 10));
            player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.ElementalArmorCooldown = 8.0D;
                cap.syncPlayerVariables(player);
            });
            serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y + 1.0D, z, 8, 0.5D, 1.0D, 0.5D, 0.025D);
        }
        if (player.isUnderWater() && player.isSwimming()) {
            IterBugFixHelper.addOrRefreshEffect(player, MobEffects.DOLPHINS_GRACE, 20, 0, false, true, 5);
        }
    }

    /**
     * 修复地狱火套效果：仅服务端执行、防药水包风暴、补齐伤害归属、过滤合法目标并改用服务端粒子发包。
     */
    public static void handleHellArmorSetBonus(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        ItemStack chest = living.getItemBySlot(EquipmentSlot.CHEST);

        if (vars.ElementalArmorCooldown <= 1.0D && living.onGround() && living.isShiftKeyDown() && living.isSprinting()) {
            playSoundServer(serverLevel, x, y, z, "item.firecharge.use", SoundSource.PLAYERS, 1.0F, 1.0F);
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 12, 2, true, true));
            if (!chest.isEmpty()) {
                chest.getOrCreateTag().putDouble("dash", 12.0D);
            }
            living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.ElementalArmorCooldown = 64.0D;
                cap.syncPlayerVariables(living);
            });
        }

        if (!living.isInLava() && !living.isOnFire()) {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.FIRE_RESISTANCE, 64, 0, true, false, 20);
        }
        if (living.getHealth() <= 5.0F) {
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.DAMAGE_BOOST, 20, 0, true, true, 5);
            IterBugFixHelper.addOrRefreshEffect(living, MobEffects.MOVEMENT_SPEED, 20, 0, true, true, 5);
        }

        double dash = IterBugFixHelper.getTagDouble(chest, "dash", 0.0D);
        if (dash > 0.0D) {
            RandomSource random = serverLevel.getRandom();
            Vec3 center = new Vec3(x, y, z);
            if (dash == 1.0D) {
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(center, center).inflate(2.0D),
                        t -> isValidDamageableTarget(t, living) && !t.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)
                );
                for (LivingEntity target : targets) {
                    playSoundServer(serverLevel, x, y, z, "entity.generic.explode", SoundSource.PLAYERS, 0.25F, 1.0F);
                    target.setSecondsOnFire(8);
                    target.hurt(createDamageSource(serverLevel, DamageTypes.ON_FIRE, living), 6.0F);
                    serverLevel.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 1.0D, target.getZ(), 2, 0.16D, 0.16D, 0.16D, 0.0D);
                    serverLevel.sendParticles(ParticleTypes.LAVA, target.getX(), target.getY() + 1.0D, target.getZ(), 8, 0.16D, 0.16D, 0.16D, 0.0D);
                    double scale = Math.max(0.0D, 1.0D - IterBugFixHelper.safeGetAttributeValue(target, Attributes.KNOCKBACK_RESISTANCE, 0.0D));
                    if (scale > 0.0D) {
                        target.setDeltaMovement(new Vec3(Mth.nextDouble(random, -0.64D, 0.64D) * scale, 0.64D * scale, Mth.nextDouble(random, -0.64D, 0.64D) * scale));
                        target.hurtMarked = true;
                    }
                }
            }
            if (!chest.isEmpty()) {
                chest.getOrCreateTag().putDouble("dash", Math.max(0.0D, dash - 1.0D));
            }
            Vec3 look = living.getLookAngle();
            living.setDeltaMovement(new Vec3(look.x, -0.32D, look.z));
            living.hurtMarked = true;
            serverLevel.sendParticles(ParticleTypes.FLAME, x, y + living.getBbHeight() * 0.5D, z, 8, living.getBbWidth() * 0.5D, living.getBbHeight() * 0.4D, living.getBbWidth() * 0.5D, 0.02D);

            List<LivingEntity> hitTargets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(1.5D),
                    t -> isValidDamageableTarget(t, living) && !t.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)
            );
            for (LivingEntity target : hitTargets) {
                target.setSecondsOnFire(6);
                target.hurt(createDamageSource(serverLevel, DamageTypes.ON_FIRE, living), 4.0F);
                double scale = Math.max(0.0D, 1.0D - IterBugFixHelper.safeGetAttributeValue(target, Attributes.KNOCKBACK_RESISTANCE, 0.0D));
                if (scale > 0.0D) {
                    target.setDeltaMovement(new Vec3(Mth.nextDouble(random, -0.5D, 0.5D) * scale, 0.32D * scale, Mth.nextDouble(random, -0.5D, 0.5D) * scale));
                    target.hurtMarked = true;
                }
            }
        }

        if (vars.ElementalArmorPassiveCooldown <= 1.0D) {
            Vec3 center = new Vec3(x, y, z);
            List<Mob> aggroMobs = serverLevel.getEntitiesOfClass(
                    Mob.class,
                    new AABB(center, center).inflate(6.0D),
                    mob -> mob.getTarget() == living && mob.isAlive()
            );
            if (!aggroMobs.isEmpty()) {
                for (Mob mob : aggroMobs) {
                    mob.setSecondsOnFire(1);
                }
                living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    cap.ElementalArmorPassiveCooldown = 20.0D;
                    cap.syncPlayerVariables(living);
                });
            }
        } else if (serverLevel.getGameTime() % 2L == 0L) {
            serverLevel.sendParticles(ParticleTypes.FLAME, x, y + living.getBbHeight() * 0.5D, z, 1,
                    living.getBbWidth() * 0.5D, living.getBbHeight() * 0.3D, living.getBbWidth() * 0.5D, 0.02D);
        }
    }

    /**
     * 修复大地套效果：仅服务端执行、缓存树叶标签、优化群体回复检索范围并消除冗余传送包。
     */
    public static void handleEarthArmorSetBonus(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        handleElementalToolMend(living, itemstack);
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        if (living.isShiftKeyDown() && vars.ElementalArmorCooldown == 0.0D) {
            Vec3 look = living.getLookAngle();
            BlockPos frontFeet = BlockPos.containing(living.getX() + look.x * 0.8D, living.getY(), living.getZ() + look.z * 0.8D);
            BlockPos frontHead = BlockPos.containing(living.getX() + look.x * 0.8D, living.getY() + 1.0D, living.getZ() + look.z * 0.8D);
            if (serverLevel.getBlockState(frontFeet).is(BlockTags.LEAVES) && serverLevel.getBlockState(frontHead).is(BlockTags.LEAVES)) {
                teleportLivingSafe(serverLevel, living, living.getX() + look.x * 0.001D, living.getY(), living.getZ() + look.z * 0.001D);
                living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    cap.ElementalArmorCooldown = 16.0D;
                    cap.syncPlayerVariables(living);
                });
            } else if (serverLevel.getBlockState(BlockPos.containing(living.getX(), living.getY() - 0.001D, living.getZ())).is(BlockTags.LEAVES)
                    && look.y < -0.92D) {
                living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    cap.ElementalArmorCooldown = 20.0D;
                    cap.syncPlayerVariables(living);
                });
                teleportLivingSafe(serverLevel, living, living.getX(), living.getY() - 0.001D, living.getZ());
            }
        }

        if (vars.ElementalArmorPassiveCooldown <= 0.0D) {
            living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.ElementalArmorPassiveCooldown = 320.0D;
                cap.syncPlayerVariables(living);
            });
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 0, true, false));
            Vec3 center = new Vec3(x, y, z);
            List<LivingEntity> allies = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(5.0D),
                    e -> e != living && !(e instanceof Monster) && (!(e instanceof Mob mob) || mob.getTarget() != living)
            );
            for (LivingEntity ally : allies) {
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 50, 0, true, false));
            }
        }
    }

    /**
     * 修复虚空/末地套效果：仅服务端、筛选 Monster 替代全实体扫描、视线受阻时不空烧冷却、补齐伤害归属并避免只读污染 NBT。
     */
    public static void handleEndArmorSetBonus(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        double offset = living.isShiftKeyDown() ? 1.85D : 2.15D;
        if (serverLevel.getGameTime() % 2L == 0L) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.VOID_EYE_PARTICLE.get(),
                    x, y + offset, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        if (vars.ElementalArmorCooldown <= 1.0D) {
            Vec3 center = new Vec3(x, y, z);
            List<Monster> monsters = serverLevel.getEntitiesOfClass(
                    Monster.class,
                    new AABB(center, center).inflate(15.0D),
                    m -> isValidDamageableTarget(m, living)
            );
            monsters.sort(Comparator.comparingDouble(m -> m.distanceToSqr(center)));
            for (Monster target : monsters) {
                double dx = target.getX() - living.getX();
                double dy = target.getY() + target.getBbHeight() / 2.0D - (living.getY() + offset);
                double dz = target.getZ() - living.getZ();
                boolean clear = true;
                for (int step = 0; step < 20; step++) {
                    double frac = step * 0.05D;
                    if (serverLevel.getBlockState(BlockPos.containing(living.getX() + frac * dx, living.getY() + offset + frac * dy, living.getZ() + frac * dz)).canOcclude()) {
                        clear = false;
                        break;
                    }
                }
                if (!clear) {
                    continue;
                }
                living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    cap.ElementalArmorCooldown = 65.0D;
                    cap.syncPlayerVariables(living);
                });
                for (int step = 0; step < 20; step++) {
                    double frac = step * 0.05D;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.PORTAL_SPARK_PARTICLE.get(),
                            living.getX() + frac * dx, living.getY() + offset + frac * dy, living.getZ() + frac * dz,
                            1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.PORTAL_SPARK_PARTICLE.get(),
                        target.getX(), target.getY(), target.getZ(), 16, 0.0D, 0.0D, 0.0D, 0.0D);
                target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, living), 4.0F);
                serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                        16, 0.1D, 0.1D, 0.1D, Mth.nextDouble(serverLevel.getRandom(), 0.025D, 0.1D));
                break;
            }
        }

        double voidCd = IterBugFixHelper.getTagDouble(itemstack, "voidcooldown", 0.0D);
        if (voidCd >= 1.0D) {
            voidCd = Math.max(0.0D, voidCd - 1.0D);
            itemstack.getOrCreateTag().putDouble("voidcooldown", voidCd);
        }
        ResourceKey<Level> dim = serverLevel.dimension();
        if (voidCd <= 1.0D && ((y <= -65.0D && dim == Level.OVERWORLD) || (y <= 0.0D && dim != Level.OVERWORLD))) {
            double cy = living.getY() + living.getBbHeight() / 2.0D;
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_VOID.get(),
                    living.getX(), cy, living.getZ(), 16, 0.5D, 1.0D, 0.5D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.PORTAL,
                    living.getX(), cy, living.getZ(), 16, 0.5D, 1.0D, 0.5D, 0.0D);
            living.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 400, 4, true, true));
            living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0, true, true));
            living.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 700, 0, true, true));
            itemstack.getOrCreateTag().putDouble("voidcooldown", 6000.0D);
        }
    }

    /**
     * 修复天空套与腐翼二段跳：仅服务端执行、只读检测标签、同步速度变更并安全清空摔落距离。
     */
    public static void handleSkyArmorJump(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof Player player) || player.onGround()) {
            return;
        }
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);

        if (feet.is(IterRpgModItems.ELEMENTAL_ARMOR_BOOTS.get())
                && legs.is(IterRpgModItems.ELEMENTAL_ARMOR_LEGGINGS.get())
                && chest.is(IterRpgModItems.ELEMENTAL_ARMOR_CHESTPLATE.get())
                && head.is(IterRpgModItems.ELEMENTAL_ARMOR_HELMET.get())
                && IterBugFixHelper.getTagDouble(feet, "element", 0.0D) == 2.0D
                && IterBugFixHelper.getTagDouble(legs, "element", 0.0D) == 2.0D
                && IterBugFixHelper.getTagDouble(chest, "element", 0.0D) == 2.0D
                && IterBugFixHelper.getTagDouble(head, "element", 0.0D) == 2.0D) {
            double jumps = IterBugFixHelper.getTagDouble(chest, "cooldown", 0.0D);
            if (jumps < 2.0D) {
                chest.getOrCreateTag().putDouble("cooldown", jumps + 1.0D);
                Vec3 look = player.getLookAngle();
                player.setDeltaMovement(new Vec3(look.x / 4.0D, 0.5D, look.z / 4.0D));
                player.hurtMarked = true;
                player.fallDistance = 0.0F;
                serverLevel.sendParticles(ParticleTypes.POOF, x, y, z, 16, 0.25D, 0.025D, 0.25D, 0.025D);
                playSoundServer(serverLevel, x, y, z, "item.armor.equip_elytra", SoundSource.PLAYERS, 1.0F, 1.0F);
                for (int delay = 10; delay <= 50; delay += 10) {
                    IterRpgMod.queueServerWork(delay, () -> {
                        if (player.isAlive() && !player.isRemoved()) {
                            player.fallDistance = 0.0F;
                        }
                    });
                }
            }
        }

        if (CuriosApi.getCuriosHelper().findEquippedCurio(IterRpgModItems.FESTERING_WINGS.get(), player).isPresent()) {
            IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(player);
            if (vars.flaps_left > 0.0D) {
                player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                    cap.flaps_left = Math.max(0.0D, cap.flaps_left - 1.0D);
                    cap.syncPlayerVariables(player);
                });
                Vec3 vel = player.getDeltaMovement();
                player.setDeltaMovement(new Vec3(vel.x, 0.5D, vel.z));
                player.hurtMarked = true;
                player.fallDistance = 0.0F;
                serverLevel.sendParticles(ParticleTypes.ASH, x, y, z, 12, 0.25D, 0.025D, 0.25D, 0.025D);
                playSoundServer(serverLevel, x, y, z, "entity.phantom.flap", SoundSource.PLAYERS, 1.0F, 1.2F);
                for (int delay = 5; delay <= 20; delay += 5) {
                    IterRpgMod.queueServerWork(delay, () -> {
                        if (player.isAlive() && !player.isRemoved()) {
                            player.fallDistance = 0.0F;
                        }
                    });
                }
            }
        }
    }

    /**
     * 修复元素工具与护甲自动修复：仅服务端执行并防止最大耐久为 0 时触发 nextInt 参数异常。
     */
    public static void handleElementalToolMend(Entity entity, ItemStack itemstack) {
        if (entity == null || entity.level().isClientSide() || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        int damage = itemstack.getDamageValue();
        int maxDamage = itemstack.getMaxDamage();
        if (damage < 1 || maxDamage <= 0) {
            return;
        }
        if (entity instanceof Player player && player.getCooldowns().isOnCooldown(itemstack.getItem())) {
            return;
        }
        if (Mth.nextInt(entity.level().getRandom(), 1, 16 * maxDamage) <= damage) {
            if (entity instanceof Player player) {
                player.getCooldowns().addCooldown(itemstack.getItem(), 100);
            }
            itemstack.setDamageValue(damage - 1);
        }
    }

    /**
     * 修复元素套装缓慢自修复：判空并仅在确实受损时修复。
     */
    public static void handleElementalSetRepair(ItemStack itemstack) {
        if (itemstack == null || itemstack.isEmpty() || !itemstack.isDamageableItem()) {
            return;
        }
        int damage = itemstack.getDamageValue();
        if (damage >= 1 && Mth.nextInt(RandomSource.create(), 1, 600) == 64) {
            itemstack.setDamageValue(damage - 1);
        }
    }

    /**
     * 修复紫水晶护甲自动修补：仅服务端执行，与紫水晶减伤独立冷却彻底解耦。
     */
    public static void handleAmetrineArmorMend(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        int damage = itemstack.getDamageValue();
        if (damage < 1) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(entity);
        if (vars.EtherBurnout > vars.EtherBurnoutThreshold / 2.0D) {
            return;
        }
        if (entity instanceof Player player && player.getCooldowns().isOnCooldown(itemstack.getItem())) {
            return;
        }
        if (Mth.nextInt(serverLevel.getRandom(), 1, 200) <= damage) {
            if (entity instanceof Player player) {
                player.getCooldowns().addCooldown(itemstack.getItem(), 20);
            }
            entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.EtherBurnout += 1.0D;
                cap.syncPlayerVariables(entity);
            });
            itemstack.setDamageValue(damage - 1);
            playSoundServer(serverLevel, x, y, z, "entity.experience_orb.pickup", SoundSource.PLAYERS, 0.05F,
                    (float) Mth.nextDouble(serverLevel.getRandom(), 1.5D, 1.75D));
        }
    }

    /**
     * 修复紫水晶工具自动修补：仅服务端执行。
     */
    public static void handleAmetrineToolMend(Entity entity, ItemStack itemstack) {
        if (entity == null || entity.level().isClientSide() || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        int damage = itemstack.getDamageValue();
        if (damage < 1) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(entity);
        if (vars.EtherBurnout > vars.EtherBurnoutThreshold / 2.0D) {
            return;
        }
        if (entity instanceof Player player && player.getCooldowns().isOnCooldown(itemstack.getItem())) {
            return;
        }
        if (Mth.nextInt(entity.level().getRandom(), 1, 800) <= damage) {
            if (entity instanceof Player player) {
                player.getCooldowns().addCooldown(itemstack.getItem(), 20);
            }
            entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.EtherBurnout += 1.0D;
                cap.syncPlayerVariables(entity);
            });
            itemstack.setDamageValue(damage - 1);
        }
    }

    /**
     * 修复紫水晶法力主动修补：仅服务端执行，并用 setDamageValue 替换非法负值 hurt(-3)。
     */
    public static void handleAmetrineMend(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        int damage = itemstack.getDamageValue();
        if (damage < 1) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(entity);
        if (vars.Mana < 5.0D) {
            return;
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 16);
        }
        entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.Mana = Math.max(0.0D, cap.Mana - 5.0D);
            cap.syncPlayerVariables(entity);
        });
        itemstack.setDamageValue(Math.max(0, damage - 3));
        playSoundServer(serverLevel, x, y, z, "entity.experience_orb.pickup", SoundSource.PLAYERS, 0.3F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 1.5D, 1.75D));
    }

    // ==================== 第四组B（上）：特色武器与近战技能修复 ====================

    /**
     * 修复熔岩镐右键爆破：仅服务端执行、补齐爆炸归属并使用安全耐久扣减。
     */
    public static void handleMagmanumPickaxeStrike(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        serverLevel.explode(entity, x + 0.5D, y + 0.5D, z + 0.5D, 1.5F, Level.ExplosionInteraction.TNT);
        serverLevel.sendParticles(ParticleTypes.FLAME, x + 0.5D, y + 0.5D, z + 0.5D, 20, 0.15D, 0.15D, 0.15D, 0.12D);
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 120);
        }
        IterBugFixHelper.safeDamageItem(itemstack, 2, entity, InteractionHand.MAIN_HAND);
    }

    /**
     * 修复熔岩剑挥砍火焰弧：合并普通与 BetterCombat 版本，仅服务端执行、去重命中并补齐攻击者归属。
     */
    public static void handleMagmanumSlash(LevelAccessor world, double x, double y, double z, Entity attacker, ItemStack itemstack, boolean betterCombat) {
        if (!(world instanceof ServerLevel serverLevel) || attacker == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        boolean bcLoaded = net.minecraftforge.fml.ModList.get().isLoaded("better_combat")
                || net.minecraftforge.fml.ModList.get().isLoaded("bettercombat");
        if (betterCombat != bcLoaded) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(attacker);
        if (vars.MeleeAttackCooldown > 0.0D) {
            return;
        }
        attacker.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.MeleeAttackCooldown = 13.0D;
            cap.syncPlayerVariables(attacker);
        });
        if (attacker instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 13);
        }
        playSoundServer(serverLevel, x, y, z, "item.firecharge.use", SoundSource.PLAYERS, 0.25F, 2.0F);

        RandomSource random = serverLevel.getRandom();
        double truePitch = attacker.getXRot();
        double pitchOff = Mth.nextDouble(random, -30.0D, 30.0D);
        double yawOff = Mth.nextDouble(random, 75.0D, 100.0D);
        double pitch = truePitch - pitchOff;
        double yaw = attacker.getYRot() - yawOff;
        int repeat = 36;
        Vec3 look = attacker.getLookAngle();
        double distAbs = (Math.abs(look.x) + Math.abs(look.z) + 0.25D) / 1.5D;

        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                attacker.getBoundingBox().inflate(4.5D),
                t -> isValidDamageableTarget(t, attacker)
        );
        Set<LivingEntity> alreadyHit = new HashSet<>();

        for (int i = 0; i < repeat; i++) {
            double dist = distAbs * Mth.nextDouble(random, 1.5D, 2.0D);
            double ratio = (double) i / (double) repeat - 0.5D;
            double px = attacker.getX() - Math.sin(Math.toRadians(yaw)) * dist;
            double py = attacker.getY() + 1.5D - (Math.sin(Math.toRadians(truePitch)) * dist * (0.25D - ratio * ratio) * 5.0D + Math.sin(Math.toRadians(pitch)) / 2.0D);
            double pz = attacker.getZ() + Math.cos(Math.toRadians(yaw)) * dist;
            serverLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 1, 0.01D, 0.01D, 0.01D, 0.0032D);

            AABB hitBox = new AABB(px - 0.75D, py - 0.75D, pz - 0.75D, px + 0.75D, py + 0.75D, pz + 0.75D);
            for (LivingEntity target : nearby) {
                if (!alreadyHit.contains(target) && target.isAlive() && target.getBoundingBox().intersects(hitBox)) {
                    alreadyHit.add(target);
                    target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, attacker), 2.0F);
                    target.setSecondsOnFire(4);
                }
            }
            pitch += 2.0D * (pitchOff / repeat);
            yaw += 2.0D * (yawOff / repeat);
        }
    }

    /**
     * 修复熔岩剑特殊攻击特效：仅服务端执行并补齐爆炸归属。
     */
    public static void handleMagmanumSwordTrick(LevelAccessor world, Entity entity, Entity sourceEntity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null) {
            return;
        }
        entity.setSecondsOnFire(5);
        int trick = Mth.nextInt(serverLevel.getRandom(), 1, 3);
        if (trick == 2) {
            sourceEntity.setSecondsOnFire(5);
        } else if (trick == 3) {
            serverLevel.explode(sourceEntity, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0D, entity.getZ(), 1.0F, Level.ExplosionInteraction.NONE);
        }
    }

    /**
     * 修复欢快细剑突刺：仅服务端执行、遇实心墙体提前停止、过滤合法生物并补齐攻击者归属。
     */
    public static void handleCheerfulRapierStrike(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (living instanceof Player player && player.getCooldowns().isOnCooldown(itemstack.getItem())) {
            return;
        }
        ItemStack offhand = living.getOffhandItem();
        BlockState offState = offhand.getItem() instanceof net.minecraft.world.item.BlockItem bi ? bi.getBlock().defaultBlockState() : Blocks.AIR.defaultBlockState();
        if (!offState.is(BlockTags.SMALL_FLOWERS)) {
            return;
        }
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 16);
        }
        Vec3 look = living.getLookAngle();
        double distance = 0.05D;
        for (int i = 0; i < 25; i++) {
            double px = living.getX() + look.x * distance;
            double py = living.getY() + living.getEyeHeight() + look.y * distance;
            double pz = living.getZ() + look.z * distance;
            if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                break;
            }
            serverLevel.sendParticles(ParticleTypes.CRIT, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.25D),
                    t -> isValidDamageableTarget(t, living)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                hits.get(0).hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, living), 3.0F);
                break;
            }
            distance += 0.25D;
        }
    }

    /**
     * 修复细剑突刺射线：仅服务端执行、缓存花朵标签、遇实心方块或命中目标提前退出。
     */
    public static void handleRapierStrike(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        ItemStack offhand = living.getOffhandItem();
        BlockState offState = offhand.getItem() instanceof net.minecraft.world.item.BlockItem bi ? bi.getBlock().defaultBlockState() : Blocks.AIR.defaultBlockState();
        if (!offState.is(BlockTags.SMALL_FLOWERS)) {
            return;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(living);
        if (vars.MeleeAttackCooldown > 0.0D) {
            return;
        }
        living.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.MeleeAttackCooldown = 12.0D;
            cap.syncPlayerVariables(living);
        });
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 12);
        }
        playSoundServer(serverLevel, x, y, z, "entity.player.attack.sweep", SoundSource.PLAYERS, 0.25F, 2.0F);
        Vec3 look = living.getLookAngle();
        double distance = 0.0D;
        for (int i = 0; i < 32; i++) {
            double px = x + look.x * distance;
            double py = y + look.y * distance + 1.6D;
            double pz = z + look.z * distance;
            if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                break;
            }
            serverLevel.sendParticles(ParticleTypes.CRIT, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.125D),
                    t -> isValidDamageableTarget(t, living)
            );
            if (!hits.isEmpty()) {
                break;
            }
            distance += 0.25D;
        }
    }

    /**
     * 修复丰收镰刀召唤巨石：仅服务端执行、移除客户端类引用、安全扣耐久并对生成巨石判空。
     */
    public static void handleHarvestSendBoulders(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 32);
        }
        IterBugFixHelper.safeDamageItem(itemstack, 1, entity, InteractionHand.MAIN_HAND);
        RandomSource random = serverLevel.getRandom();
        for (int i = 0; i < 3; i++) {
            double xpos = x + Mth.nextDouble(random, -1.0D, 1.0D);
            double zpos = z + Mth.nextDouble(random, -1.0D, 1.0D);
            for (int dy = -5; dy < 7; dy++) {
                BlockPos pos = BlockPos.containing(xpos, y + dy, zpos);
                BlockPos below = pos.below();
                if (serverLevel.isEmptyBlock(pos) && serverLevel.getBlockState(below).isFaceSturdy(serverLevel, below, net.minecraft.core.Direction.UP)) {
                    Entity boulder = IterRpgModEntities.EARTH_BOULDER.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    if (boulder != null) {
                        boulder.setYRot(random.nextFloat() * 360.0F);
                        boulder.getPersistentData().putBoolean("friendly", true);
                        boulder.getPersistentData().putDouble("ascend", Mth.nextDouble(random, 2.5D, 4.0D));
                        boulder.getPersistentData().putString("owner", entity.getStringUUID());
                    }
                    break;
                }
            }
        }
    }

    /**
     * 修复丰收镰刀斩击：仅服务端执行、过滤合法生物、补齐伤害归属并对生成的旋风实体判空。
     */
    public static void handleHarvestStrike(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceEntity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null) {
            return;
        }
        ScytheSplashDamageProcedure.execute(serverLevel, x, y, z, sourceEntity, itemstack);
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(sourceEntity);
        if (vars.MeleeAttackCooldown > 0.0D) {
            return;
        }
        sourceEntity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.MeleeAttackCooldown = 16.0D;
            cap.syncPlayerVariables(sourceEntity);
        });
        if (entity instanceof LivingEntity targetLiving) {
            targetLiving.addEffect(new MobEffectInstance(MobEffects.POISON, 500, 0, false, true));
        }
        Vec3 center = new Vec3(x, y, z);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(center, center).inflate(2.5D),
                t -> isValidDamageableTarget(t, sourceEntity) && !(t instanceof HarvestSpiralEntity)
        );
        for (LivingEntity target : targets) {
            target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, sourceEntity), 4.0F);
            double ty = target.getY() + target.getBbHeight() / 2.0D;
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.EARTH_SIGIL.get(),
                    target.getX(), ty, target.getZ(), 3, target.getBbWidth() / 3.0D, target.getBbHeight() / 3.0D, target.getBbWidth() / 3.0D, 0.05D);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), ty, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        Entity spiral = IterRpgModEntities.HARVEST_SPIRAL.get().spawn(
                serverLevel, BlockPos.containing(entity.getX(), entity.getY() + 1.0D, entity.getZ()), MobSpawnType.MOB_SUMMONED);
        if (spiral != null) {
            spiral.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
            spiral.getPersistentData().putDouble("lifetime", 20.0D);
            spiral.getPersistentData().putDouble("damage", 1.0D);
        }
    }

    /**
     * 修复丰收镰刀右键大旋风：仅服务端执行、移除客户端类引用、安全扣耐久并对生成旋风判空。
     */
    public static void handleHarvestSweep(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 200);
        }
        IterBugFixHelper.safeDamageItem(itemstack, 1, entity, InteractionHand.MAIN_HAND);
        Entity spiral = IterRpgModEntities.HARVEST_SPIRAL.get().spawn(
                serverLevel, BlockPos.containing(entity.getX(), entity.getY() + 1.0D, entity.getZ()), MobSpawnType.MOB_SUMMONED);
        if (spiral != null) {
            spiral.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
            spiral.getPersistentData().putDouble("lifetime", 500.0D);
            spiral.getPersistentData().putDouble("damage", 2.0D);
        }
    }

    /**
     * 修复丰收旋风展开 tick：仅服务端执行伤害与清除，过滤非玩家且可受伤目标。
     */
    public static void handleHarvestSpiralUnravel(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        double time = entity.getPersistentData().getDouble("time");
        Vec3 center = entity.position();
        if (time >= 32.0D) {
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(1.0D),
                    t -> !(t instanceof Player) && !(t instanceof HarvestSpiralEntity) && isValidDamageableTarget(t, entity)
            );
            for (LivingEntity target : targets) {
                target.invulnerableTime = 0;
                target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, entity), 4.0F);
                double cy = target.getY() + target.getBbHeight() / 2.0D;
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.EARTH_SIGIL.get(),
                        target.getX(), cy, target.getZ(), 8, 0.05D, 0.25D, 0.05D, 0.05D);
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_LEAF.get(),
                        target.getX(), cy, target.getZ(), 12, 0.05D, 0.25D, 0.05D, 0.25D);
                if (!target.hasEffect(MobEffects.POISON)) {
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, 250, 0, false, true));
                }
            }
            entity.discard();
            return;
        }

        entity.setDeltaMovement(Vec3.ZERO);
        time += 1.0D;
        entity.getPersistentData().putDouble("time", time);
        double scale = time >= 24.0D ? 24.0D - (time - 24.0D) * 3.0D : time;
        entity.getPersistentData().putDouble("scale", scale);

        double radius = Math.max(0.5D, (2.0D + scale / 4.5D) / 2.0D);
        double maxYDiff = 1.0D + time / 10.0D;
        double selfMidY = entity.getY() + entity.getBbHeight() / 2.0D;
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(center, center).inflate(radius),
                t -> !(t instanceof Player) && !(t instanceof HarvestSpiralEntity)
                        && isValidDamageableTarget(t, entity)
                        && t.invulnerableTime < 10
                        && Math.abs((t.getY() + t.getBbHeight() / 2.0D) - selfMidY) <= maxYDiff
        );
        for (LivingEntity target : targets) {
            target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, entity), 1.0F);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                    target.getX(), target.getY() + target.getBbHeight() / 4.0D, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (!target.hasEffect(MobEffects.POISON)) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 0, false, true));
            }
        }
    }

    /**
     * 修复至日剑蓄力释放火球：仅服务端执行、移除客户端类引用、安全扣耐久并对生成实体判空。
     */
    public static void handleSolsticeRelease(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 100);
        }
        itemstack.getOrCreateTag().putDouble("CustomModelData", 1.0D);
        IterBugFixHelper.safeDamageItem(itemstack, 1, entity, InteractionHand.MAIN_HAND);

        Entity sphere = IterRpgModEntities.SOLSPHERE.get().spawn(serverLevel, BlockPos.containing(x, y + 1.5D, z), MobSpawnType.MOB_SUMMONED);
        if (sphere != null) {
            Vec3 look = entity.getLookAngle();
            sphere.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
            sphere.getPersistentData().putDouble("lifetime", 120.0D);
            sphere.setDeltaMovement(new Vec3(look.x / 4.0D, look.y / 4.0D, look.z / 4.0D));
            sphere.setNoGravity(true);
            sphere.getPersistentData().putDouble("speed", 0.15D);
            sphere.getPersistentData().putDouble("xvec", look.x);
            sphere.getPersistentData().putDouble("yvec", look.y);
            sphere.getPersistentData().putDouble("zvec", look.z);
        }
    }

    /**
     * 修复至日剑击中溅射：仅服务端执行、过滤合法生物并补齐伤害与爆炸归属。
     */
    public static void handleSolsticeStrike(LevelAccessor world, Entity entity, Entity sourceEntity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null) {
            return;
        }
        serverLevel.explode(sourceEntity, entity.getX(), entity.getY() + entity.getBbHeight() / 1.5D, entity.getZ(), 0.1F, Level.ExplosionInteraction.NONE);
        entity.setSecondsOnFire(6);
        Vec3 center = new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() / 2.0D, entity.getZ());
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(center, center).inflate(1.75D),
                t -> isValidDamageableTarget(t, sourceEntity)
        );
        for (LivingEntity target : targets) {
            target.hurt(createDamageSource(serverLevel, DamageTypes.IN_FIRE, sourceEntity), 1.0F);
            target.setSecondsOnFire(6);
        }
        double wx = entity.getBbWidth() / 3.0D;
        double hy = entity.getBbHeight() / 3.0D;
        serverLevel.sendParticles(ParticleTypes.LAVA, center.x, center.y, center.z, 6, wx, hy, wx, 0.05D);
        serverLevel.sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 6, wx, hy, wx, 0.05D);
    }

    /**
     * 修复折磨者链枷锁链束缚：仅服务端执行。
     */
    public static void handleTormentorChain(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceEntity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (sourceEntity instanceof Player player) {
            if (player.getCooldowns().isOnCooldown(itemstack.getItem())) {
                return;
            }
            player.getCooldowns().addCooldown(itemstack.getItem(), 256);
        }
        playSoundServer(serverLevel, x, y, z, "block.chain.break", SoundSource.PLAYERS, 1.0F, 1.0F);
        playSoundServer(serverLevel, x, y, z, "iter_rpg:flail_strike", SoundSource.PLAYERS, 1.0F, 1.0F);
        playSoundServer(serverLevel, x, y, z, "block.anvil.use", SoundSource.PLAYERS, 0.6F, 3.0F);

        entity.getPersistentData().putDouble("chainedTime", 128.0D);
        RandomSource random = serverLevel.getRandom();
        double[][] offsets = {{1.6D, 0.0D}, {-1.6D, 0.0D}, {0.0D, 1.6D}, {0.0D, -1.6D}};
        for (double[] off : offsets) {
            Entity handle = IterRpgModEntities.CHAIN_HANDLE.get().spawn(serverLevel, BlockPos.containing(x + off[0], y, z + off[1]), MobSpawnType.MOB_SUMMONED);
            if (handle != null) {
                handle.setYRot(random.nextFloat() * 360.0F);
            }
        }
        if (entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 0, true, false));
        }
        entity.getPersistentData().putDouble("brainX", entity.getX());
        entity.getPersistentData().putDouble("brainY", entity.getY());
        entity.getPersistentData().putDouble("brainZ", entity.getZ());
    }

    /**
     * 修复永恒激流爆发水箭：仅服务端执行，只读判断 waterburst 标签避免污染干净物品。
     */
    public static void handleEternalTorrentWaterburst(Entity entity, ItemStack itemstack) {
        if (!(entity instanceof LivingEntity living) || !(living.level() instanceof ServerLevel serverLevel) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        double burst = IterBugFixHelper.getTagDouble(itemstack, "waterburst", 0.0D);
        if (burst <= 0.0D) {
            return;
        }
        itemstack.getOrCreateTag().putDouble("waterburst", Math.max(0.0D, burst - 1.0D));
        if (!living.isHolding(itemstack.getItem())) {
            return;
        }
        living.swing(InteractionHand.MAIN_HAND, true);
        Vec3 look = living.getLookAngle();
        RandomSource random = serverLevel.getRandom();
        for (int i = 0; i < 2; i++) {
            DropletProjectileProjectileEntity droplet = new DropletProjectileProjectileEntity(
                    IterRpgModEntities.DROPLET_PROJECTILE_PROJECTILE.get(), serverLevel);
            droplet.setOwner(living);
            droplet.setBaseDamage(1.0D);
            droplet.setKnockback(0);
            droplet.setSilent(true);
            droplet.setPierceLevel((byte) 3);
            droplet.setPos(living.getX(), living.getEyeY() - 0.1D, living.getZ());
            droplet.shoot(look.x, look.y, look.z, (float) Mth.nextDouble(random, 1.0D, 1.5D), 15.0F);
            serverLevel.addFreshEntity(droplet);
        }
    }

    /**
     * 修复唤雷者击飞重摔：仅服务端执行，延时任务判活并标记速度同步。
     */
    public static void handleStormcallerStrike(LevelAccessor world, Entity entity, Entity sourceEntity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || sourceEntity == null) {
            return;
        }
        Vec3 center = new Vec3(entity.getX(), entity.getY() + entity.getBbHeight() * 0.48D, entity.getZ());
        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(center, center).inflate(1.5D),
                t -> isValidDamageableTarget(t, sourceEntity)
        );
        for (LivingEntity target : nearby) {
            target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 16, 2, false, true));
            target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 8, 0, false, true));
        }
        if (entity instanceof LivingEntity primary) {
            if (primary.onGround()) {
                primary.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 2, false, true));
                primary.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 10, 2, false, true));
            } else {
                IterBugFixHelper.safeRemoveEffect(primary, MobEffects.SLOW_FALLING);
                IterRpgMod.queueServerWork(5, () -> {
                    if (!primary.isAlive() || primary.isRemoved()) {
                        return;
                    }
                    primary.setDeltaMovement(new Vec3(0.0D, 0.25D, 0.0D));
                    primary.hurtMarked = true;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.AIR_SIGIL.get(),
                            primary.getX(), primary.getY() + primary.getBbHeight() * 0.48D, primary.getZ(),
                            8, primary.getBbWidth() / 3.0D, primary.getBbHeight() / 4.0D, primary.getBbWidth() / 3.0D, 0.05D);
                });
                IterRpgMod.queueServerWork(15, () -> {
                    if (!primary.isAlive() || primary.isRemoved()) {
                        return;
                    }
                    primary.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                    primary.hurtMarked = true;
                    primary.fallDistance = 8.0F;
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                            primary.getX(), primary.getY() + primary.getBbHeight() * 0.48D, primary.getZ(),
                            8, primary.getBbWidth() / 3.0D, primary.getBbHeight() / 4.0D, primary.getBbWidth() / 3.0D, 0.05D);
                });
            }
        }
        serverLevel.sendParticles(ParticleTypes.POOF, center.x, center.y, center.z,
                4, entity.getBbWidth() / 3.0D, entity.getBbHeight() / 4.0D, entity.getBbWidth() / 3.0D, 0.05D);
    }

    /**
     * 修复无星之剑瞬移斩：仅服务端广播音效、检测双格安全站位防卡墙窒息，并去重路径伤害。
     */
    public static void handleStarlessnessBlink(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        playSoundServer(serverLevel, x, y, z, "entity.enderman.teleport", SoundSource.PLAYERS, 1.0F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 1.15D, 1.25D));

        Vec3 look = living.getLookAngle();
        double halfH = living.getBbHeight() / 2.0D;
        double safeDist = 0.0D;
        Set<LivingEntity> hitSet = new HashSet<>();

        for (int step = 0; step < 75; step++) {
            double dist = step * 0.1D;
            double px = x + look.x * dist;
            double py = y + look.y * dist;
            double pz = z + look.z * dist;
            BlockPos feetPos = BlockPos.containing(px, py + 0.1D, pz);
            BlockPos headPos = BlockPos.containing(px, py + Math.max(1.0D, living.getBbHeight() - 0.1D), pz);
            if (serverLevel.getBlockState(feetPos).canOcclude() || serverLevel.getBlockState(headPos).canOcclude()) {
                break;
            }
            safeDist = dist;
            if (step % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, px, py + halfH, pz, 1, 0.25D, 0.5D, 0.25D, 0.025D);
            }
            Vec3 center = new Vec3(px, py + halfH, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.5D),
                    t -> !hitSet.contains(t) && t.invulnerableTime == 0 && isValidDamageableTarget(t, living)
            );
            for (LivingEntity target : hits) {
                hitSet.add(target);
                target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, living), 5.0F);
                double ty = target.getY() + target.getBbHeight() / 2.0D;
                serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, target.getX(), ty, target.getZ(), 8, 0.25D, 0.5D, 0.25D, 0.025D);
                serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), ty, target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }

        double destX = x + look.x * safeDist;
        double destY = y + look.y * safeDist + 0.2D;
        double destZ = z + look.z * safeDist;
        teleportLivingSafe(serverLevel, living, destX, destY, destZ);
        living.fallDistance = 0.0F;
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 40);
        }
    }

    /**
     * 修复放血刀击中采血：仅服务端执行并补齐伤害归属。
     */
    public static void handleBloodletterHit(LevelAccessor world, Entity entity, Entity sourceEntity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity victim) || !(sourceEntity instanceof LivingEntity attacker)) {
            return;
        }
        if (!(victim instanceof Villager || victim instanceof net.minecraft.world.entity.animal.Animal)) {
            return;
        }
        if (victim.getHealth() > victim.getMaxHealth() / 2.0F) {
            return;
        }
        ItemStack offhand = attacker.getOffhandItem();
        if (offhand.isEmpty() || !offhand.is(Items.GLASS_BOTTLE)) {
            return;
        }
        offhand.shrink(1);
        if (attacker instanceof Player player) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(IterRpgModItems.BLOOD_BOTTLE.get()));
        }
        victim.hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, attacker), 5.0F);
    }

    /**
     * 修复放血刀右键自采血：仅服务端执行、检查冷却并使用安全耐久扣减。
     */
    public static void handleBloodletterUse(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (living instanceof Player player && player.getCooldowns().isOnCooldown(itemstack.getItem())) {
            return;
        }
        if (living.getHealth() <= 16.0F) {
            return;
        }
        ItemStack offhand = living.getOffhandItem();
        if (offhand.isEmpty() || !offhand.is(Items.GLASS_BOTTLE)) {
            return;
        }
        offhand.shrink(1);
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 100);
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(IterRpgModItems.BLOOD_BOTTLE.get()));
        }
        IterBugFixHelper.safeDamageItem(itemstack, 2, living, InteractionHand.MAIN_HAND);
        living.hurt(createDamageSource(serverLevel, BONUS_DAMAGE, living), 16.0F);
    }

    // ==================== 第四组B（下）：消耗品与工具修复 ====================

    private static final TagKey<Block> TAG_ARCANE_FLOWER_SOIL =
            BlockTags.create(new ResourceLocation("iter_rpg", "arcane_flower_soil"));
    private static final TagKey<Item> TAG_ITER_BULLETS =
            ItemTags.create(new ResourceLocation("iter_rpg", "bullets"));
    private static final TagKey<Item> TAG_CASING_EJECTING =
            ItemTags.create(new ResourceLocation("iter_rpg", "casing_ejecting"));

    /**
     * 修复血果自动回血：仅服务端消耗与治疗，改用 heal(1.0F)。
     */
    public static void handleBloodfruitTick(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        itemstack.shrink(1);
        if (living.isAlive()) {
            living.heal(1.0F);
            serverLevel.sendParticles(ParticleTypes.HEART, living.getX(), living.getY() + 0.75D, living.getZ(), 1, 0.25D, 0.5D, 0.25D, 0.1D);
        }
    }

    /**
     * 修复祝福苹果护盾累积：仅服务端执行，计时器改存实体持久化数据避免每 tick 写物品 NBT 引起抖动。
     */
    public static void handleBlessedAppleTick(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || !player.isAlive()) {
            return;
        }
        if (player.getHealth() >= player.getMaxHealth() / 2.0F && player.getAbsorptionAmount() < player.getMaxHealth() / 4.0F) {
            CompoundTag data = player.getPersistentData();
            int timer = data.getInt("iterrpgbugfix_blessed_apple_timer") + 1;
            if (timer >= 500) {
                float maxAbs = player.getMaxHealth() / 4.0F;
                player.setAbsorptionAmount(Math.min(maxAbs, player.getAbsorptionAmount() + 0.25F));
                data.putInt("iterrpgbugfix_blessed_apple_timer", 0);
            } else {
                data.putInt("iterrpgbugfix_blessed_apple_timer", timer);
            }
        }
    }

    /**
     * 修复以太药剂减过载：仅服务端执行、下限夹逼至 0 并添加物品冷却。
     */
    public static void handleEtherPotionEffect(Entity entity, Item cooldownItem, double flatReduce, double ratioReduce, int cooldownTicks) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        entity.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            double reduce = flatReduce + cap.EtherBurnoutThreshold * ratioReduce;
            cap.EtherBurnout = Math.max(0.0D, cap.EtherBurnout - reduce);
            cap.syncPlayerVariables(entity);
        });
        if (entity instanceof Player player && cooldownItem != null) {
            player.getCooldowns().addCooldown(cooldownItem, cooldownTicks);
        }
    }

    /**
     * 修复铁蒺藜投掷：仅服务端扣减物品与生成实体，彻底移除客户端类引用。
     */
    public static void handleCaltropUsed(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (!IterBugFixHelper.isCreative(entity)) {
            itemstack.shrink(1);
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 12);
        }
        if (entity instanceof LivingEntity living) {
            living.swing(InteractionHand.MAIN_HAND, true);
        }
        Entity caltrop = IterRpgModEntities.CALTROP_THROWN.get().spawn(
                serverLevel, BlockPos.containing(entity.getX(), entity.getY() + 1.0D, entity.getZ()), MobSpawnType.MOB_SUMMONED);
        if (caltrop != null) {
            RandomSource random = serverLevel.getRandom();
            caltrop.setYRot((float) Mth.nextDouble(random, -360.0D, 360.0D));
            caltrop.setYBodyRot((float) Mth.nextDouble(random, -360.0D, 360.0D));
            caltrop.setYHeadRot((float) Mth.nextDouble(random, -360.0D, 360.0D));
            caltrop.setXRot((float) Mth.nextDouble(random, -360.0D, 360.0D));
            Vec3 look = entity.getLookAngle();
            caltrop.setDeltaMovement(look.x * 0.75D, look.y * 0.75D, look.z * 0.75D);
        }
    }

    /**
     * 修复哥布林钢标枪投掷：仅服务端执行、安全扣耐久并生成投射物。
     */
    public static void handleGobsteelJavThrown(Entity entity, ItemStack itemstack) {
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        IterBugFixHelper.safeDamageItem(itemstack, 1, entity, InteractionHand.MAIN_HAND);
        if (entity instanceof LivingEntity living) {
            living.swing(InteractionHand.MAIN_HAND, true);
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 18);
        }
        JavelinProjectileEntity javelin = new JavelinProjectileEntity(IterRpgModEntities.JAVELIN_PROJECTILE.get(), serverLevel);
        javelin.setOwner(entity);
        javelin.setBaseDamage(5.0D);
        javelin.setKnockback(0);
        javelin.setSilent(true);
        javelin.setPierceLevel((byte) 2);
        javelin.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        javelin.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
        Vec3 look = entity.getLookAngle();
        javelin.shoot(look.x, look.y, look.z, 1.25F, 1.0F);
        serverLevel.addFreshEntity(javelin);
    }

    /**
     * 修复炸弹投掷：仅服务端扣减物品与生成投射物，移除客户端类引用。
     */
    public static void handleBonbCooldown(Entity entity, ItemStack itemstack) {
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (entity instanceof LivingEntity living) {
            living.swing(InteractionHand.MAIN_HAND, true);
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 12);
        }
        BonbProjectileEntity bomb = new BonbProjectileEntity(IterRpgModEntities.BONB_PROJECTILE.get(), serverLevel);
        bomb.setOwner(entity);
        bomb.setBaseDamage(5.0D);
        bomb.setKnockback(0);
        bomb.setSilent(true);
        bomb.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
        Vec3 look = entity.getLookAngle();
        bomb.shoot(look.x, look.y, look.z, 1.2F, 1.0F);
        serverLevel.addFreshEntity(bomb);
        if (!IterBugFixHelper.isCreative(entity)) {
            itemstack.shrink(1);
        }
    }

    /**
     * 修复切石机破开晶洞：改用原生 LootTable 生成战利品替代命令执行，仅服务端扣减并移除客户端类引用。
     */
    public static void handleGeodeCrack(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || blockstate == null || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (!blockstate.is(Blocks.STONECUTTER)) {
            return;
        }
        Item item = itemstack.getItem();
        ResourceLocation lootId;
        if (item == IterRpgModItems.STONE_GEODE.get()) {
            lootId = LOOT_GEODE_STONE;
        } else if (item == IterRpgModItems.DEEPSLATE_GEODE.get()) {
            lootId = LOOT_GEODE_DEEPSLATE;
        } else if (item == IterRpgModItems.NETHERRACK_GEODE.get()) {
            lootId = LOOT_GEODE_NETHERRACK;
        } else if (item == IterRpgModItems.BLACKSTONE_GEODE.get()) {
            lootId = LOOT_GEODE_BLACKSTONE;
        } else if (item == IterRpgModItems.ENDSTONE_GEODE.get()) {
            lootId = LOOT_GEODE_ENDSTONE;
        } else {
            return;
        }

        if (entity instanceof Player player) {
            player.closeContainer();
            player.getCooldowns().addCooldown(item, 2);
        }

        Vec3 spawnOrigin = new Vec3(x + 0.5D, y + 0.5D, z + 0.5D);
        MinecraftServer server = serverLevel.getServer();
        if (server != null) {
            LootTable table = server.getLootData().getLootTable(lootId);
            LootParams params = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.ORIGIN, spawnOrigin)
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, entity)
                    .create(LootContextParamSets.GIFT);
            for (ItemStack drop : table.getRandomItems(params)) {
                spawnItemServer(serverLevel, spawnOrigin.x, spawnOrigin.y, spawnOrigin.z, drop);
            }
        }

        RandomSource random = serverLevel.getRandom();
        playSoundServer(serverLevel, spawnOrigin.x, spawnOrigin.y, spawnOrigin.z, "block.basalt.break",
                SoundSource.PLAYERS, 1.0F, (float) Mth.nextDouble(random, 0.8D, 1.2D));
        playSoundServer(serverLevel, spawnOrigin.x, spawnOrigin.y, spawnOrigin.z, "entity.iron_golem.damage",
                SoundSource.PLAYERS, 0.5F, (float) Mth.nextDouble(random, 0.8D, 1.2D));

        serverLevel.addFreshEntity(new ExperienceOrb(serverLevel, spawnOrigin.x, spawnOrigin.y, spawnOrigin.z, 1));
        serverLevel.addFreshEntity(new ExperienceOrb(serverLevel, spawnOrigin.x, spawnOrigin.y, spawnOrigin.z, 1));

        if (!IterBugFixHelper.isCreative(entity)) {
            itemstack.shrink(1);
        }
    }

    /**
     * 修复镰刀右键范围收割并补种：仅服务端执行、移除客户端类引用、安全扣耐久、非严格 NBT 匹配种子并修正每格灵花土壤校验。
     */
    public static void handleScytheReap(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || blockstate == null || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        BlockPos clickedPos = BlockPos.containing(x, y, z);
        if (!isMatureScytheCrop(serverLevel, clickedPos, blockstate)) {
            return;
        }

        InteractionHand hand = entity instanceof LivingEntity living && living.getMainHandItem() == itemstack
                ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        IterBugFixHelper.safeDamageItem(itemstack, 1, entity, hand);
        if (entity instanceof LivingEntity living) {
            living.swing(hand, true);
        }

        int radius = 0;
        Item item = itemstack.getItem();
        if (item == IterRpgModItems.HARVEST.get()) {
            radius = 2;
        } else if (item == IterRpgModItems.IRON_SCYTHE.get()
                || item == IterRpgModItems.AMETRINE_SCYTHE.get()
                || item == IterRpgModItems.GOLDEN_SCYTHE.get()
                || item == IterRpgModItems.DIAMOND_SCYTHE.get()
                || item == IterRpgModItems.NETHERITE_SCYTHE.get()) {
            radius = 1;
        }

        for (int dz = -radius; dz <= radius; dz++) {
            for (int dx = -radius; dx <= radius; dx++) {
                BlockPos targetPos = clickedPos.offset(dx, 0, dz);
                BlockState state = serverLevel.getBlockState(targetPos);
                if (!isMatureScytheCrop(serverLevel, targetPos, state)) {
                    continue;
                }
                Block block = state.getBlock();
                Item seedItem = getScytheReplantSeed(block);
                Block replantBlock = block == IterRpgModBlocks.ETHERBLOOM.get() ? IterRpgModBlocks.ARCANE_FLOWER_SEEDS.get() : block;

                Block.dropResources(state, serverLevel, targetPos, null, entity, itemstack);
                serverLevel.destroyBlock(targetPos, false);

                if (seedItem != null && entity instanceof Player player && consumeOneItemNonNbt(player, seedItem)) {
                    BlockState planted = replantBlock.defaultBlockState();
                    if (planted.getBlock().getStateDefinition().getProperty("age") instanceof IntegerProperty ageProp
                            && ageProp.getPossibleValues().contains(0)) {
                        planted = planted.setValue(ageProp, 0);
                    }
                    serverLevel.setBlock(targetPos, planted, 3);
                }
            }
        }
    }

    private static boolean isMatureScytheCrop(ServerLevel level, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        if (block == Blocks.WHEAT || block == Blocks.CARROTS || block == Blocks.POTATOES) {
            return getAgePropValue(state) == 7;
        }
        if (block == Blocks.BEETROOTS || block == Blocks.NETHER_WART) {
            return getAgePropValue(state) == 3;
        }
        if (block == IterRpgModBlocks.ETHERBLOOM.get()) {
            return level.getBlockState(pos.below()).is(TAG_ARCANE_FLOWER_SOIL);
        }
        return false;
    }

    private static int getAgePropValue(BlockState state) {
        Property<?> prop = state.getBlock().getStateDefinition().getProperty("age");
        if (prop instanceof IntegerProperty intProp) {
            return state.getValue(intProp);
        }
        return -1;
    }

    private static Item getScytheReplantSeed(Block block) {
        if (block == Blocks.WHEAT) {
            return Items.WHEAT_SEEDS;
        }
        if (block == Blocks.POTATOES) {
            return Items.POTATO;
        }
        if (block == Blocks.CARROTS) {
            return Items.CARROT;
        }
        if (block == Blocks.BEETROOTS) {
            return Items.BEETROOT_SEEDS;
        }
        if (block == Blocks.NETHER_WART) {
            return Items.NETHER_WART;
        }
        if (block == IterRpgModBlocks.ETHERBLOOM.get()) {
            return IterRpgModBlocks.ARCANE_FLOWER_SEEDS.get().asItem();
        }
        return null;
    }

    private static boolean hasItemNonNbt(Player player, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                return true;
            }
        }
        return false;
    }

    private static boolean consumeOneItemNonNbt(Player player, Item item) {
        if (player.isCreative()) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                s.shrink(1);
                return true;
            }
        }
        return false;
    }

    // ==================== 第四组C：弓箭、手炮与投射发射器修复 ====================

    /**
     * 修复巨型哭泣之泪发射逻辑：避免自耗弹药导致双倍扣耐久，使用 isEmpty 判空。
     */
    public static void handleGiantWeeperTearUseTick(Level world, LivingEntity entity, ItemStack itemstack) {
        if (world.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return;
        }
        Item ammoItem = HomingTearEntity.PROJECTILE_ITEM.getItem();
        ItemStack ammo = findProjectileAmmo(player, ammoItem);
        if (player.getAbilities().instabuild || !ammo.isEmpty()) {
            HomingTearEntity projectile = HomingTearEntity.shoot(world, entity, world.getRandom());
            itemstack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(entity.getUsedItemHand()));
            if (player.getAbilities().instabuild) {
                projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            } else if (ammo != itemstack) {
                if (ammo.isDamageableItem()) {
                    ammo.hurtAndBreak(1, entity, e -> {});
                } else {
                    ammo.shrink(1);
                }
            }
        }
        entity.releaseUsingItem();
    }

    /**
     * 修复易爆火球发射器发射逻辑：消除双倍扣耐久与空堆误判。
     */
    public static void handleVolatileFireballUseTick(Level world, LivingEntity entity, ItemStack itemstack) {
        if (world.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return;
        }
        Item ammoItem = VolatileFireballEntity.PROJECTILE_ITEM.getItem();
        ItemStack ammo = findProjectileAmmo(player, ammoItem);
        if (player.getAbilities().instabuild || !ammo.isEmpty()) {
            VolatileFireballEntity projectile = VolatileFireballEntity.shoot(world, entity, world.getRandom());
            itemstack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(entity.getUsedItemHand()));
            if (player.getAbilities().instabuild) {
                projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            } else if (ammo != itemstack) {
                if (ammo.isDamageableItem()) {
                    ammo.hurtAndBreak(1, entity, e -> {});
                } else {
                    ammo.shrink(1);
                }
            }
        }
        entity.releaseUsingItem();
    }

    private static ItemStack findProjectileAmmo(Player player, Item ammoItem) {
        ItemStack held = ProjectileWeaponItem.getHeldProjectile(player, s -> s.is(ammoItem));
        if (!held.isEmpty()) {
            return held;
        }
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack s = player.getInventory().items.get(i);
            if (!s.isEmpty() && s.is(ammoItem)) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 修复漂流弓发射：仅服务端执行、修复整数除法 /16 -> /16.0、非严格 NBT 检查水桶并安全扣耐久。
     */
    public static void handleDriftbowFired(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        int useTicks = living.getTicksUsingItem();
        if (useTicks < 8) {
            return;
        }
        boolean canShoot = IterBugFixHelper.isCreative(living)
                || (living instanceof Player player && hasItemNonNbt(player, Items.WATER_BUCKET));
        if (!canShoot) {
            return;
        }
        double strength = useTicks >= 20 ? 2.5D : (double) useTicks / 16.0D;
        int shots = Math.max(1, (int) Math.round(strength));
        Vec3 look = living.getLookAngle();
        for (int i = 0; i < shots; i++) {
            SeaArrowEntity arrow = new SeaArrowEntity(IterRpgModEntities.SEA_ARROW.get(), serverLevel);
            arrow.setOwner(living);
            arrow.setBaseDamage(2.0D);
            arrow.setKnockback(0);
            arrow.setSilent(true);
            arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            arrow.setPos(living.getX(), living.getEyeY() - 0.1D, living.getZ());
            arrow.shoot(look.x, look.y, look.z, (float) (strength + 0.25D), 1.0F);
            serverLevel.addFreshEntity(arrow);
        }
        playSoundServer(serverLevel, x, y, z, "entity.generic.splash", SoundSource.PLAYERS, 0.75F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 0.9D, 1.1D));
        IterBugFixHelper.safeDamageItem(itemstack, 1, living, living.getUsedItemHand());
    }

    /**
     * 修复起火弓发射：仅服务端执行、修复整数除法 /16 -> /16.0、支持箭矢标签并安全扣耐久。
     */
    public static void handleFirestarterFired(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        int useTicks = living.getTicksUsingItem();
        if (useTicks < 8) {
            return;
        }
        boolean creative = IterBugFixHelper.isCreative(living);
        ItemStack arrowStack = !creative && living instanceof Player player ? findArrowInInventory(player) : ItemStack.EMPTY;
        if (!creative && arrowStack.isEmpty()) {
            return;
        }
        double strength = useTicks >= 20 ? 2.5D : (double) useTicks / 16.0D;
        int shots = Math.max(1, (int) Math.round(1.0D + strength));
        Vec3 look = living.getLookAngle();
        for (int i = 0; i < shots; i++) {
            HellblazeBoltProjectileEntity bolt = new HellblazeBoltProjectileEntity(IterRpgModEntities.HELLBLAZE_BOLT_PROJECTILE.get(), serverLevel);
            bolt.setOwner(living);
            bolt.setBaseDamage(strength * 0.6D);
            bolt.setKnockback(0);
            bolt.setSilent(true);
            bolt.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            bolt.setPos(living.getX(), living.getEyeY() - 0.1D, living.getZ());
            bolt.shoot(look.x, look.y, look.z, (float) (strength * 1.25D + 0.5D), 5.0F);
            serverLevel.addFreshEntity(bolt);
        }
        playSoundServer(serverLevel, x, y, z, "entity.blaze.shoot", SoundSource.PLAYERS, 0.75F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 0.9D, 1.1D));
        if (!creative) {
            arrowStack.shrink(1);
            IterBugFixHelper.safeDamageItem(itemstack, 1, living, living.getUsedItemHand());
        }
    }

    /**
     * 修复毒刺弓发射：完整检索 0..35 背包与副手，命中第一支箭即跳出并安全消耗与扣耐久。
     */
    public static void handleStingerFired(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (living.getTicksUsingItem() < 12) {
            return;
        }
        boolean creative = IterBugFixHelper.isCreative(living);
        ItemStack arrowStack = !creative && living instanceof Player player ? findArrowInInventory(player) : ItemStack.EMPTY;
        if (!creative && arrowStack.isEmpty()) {
            return;
        }
        net.minecraft.world.entity.projectile.Arrow arrow = new net.minecraft.world.entity.projectile.Arrow(EntityType.ARROW, serverLevel);
        arrow.setOwner(living);
        arrow.setBaseDamage(1.0D);
        arrow.setKnockback(0);
        arrow.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        arrow.setPos(living.getX(), living.getEyeY() - 0.1D, living.getZ());
        Vec3 look = living.getLookAngle();
        arrow.shoot(look.x, look.y, look.z, 2.5F, 1.0F);
        serverLevel.addFreshEntity(arrow);

        playSoundServer(serverLevel, x, y, z, "entity.arrow.shoot", SoundSource.PLAYERS, 0.75F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 0.9D, 1.1D));
        if (!creative) {
            arrowStack.shrink(1);
            IterBugFixHelper.safeDamageItem(itemstack, 1, living, living.getUsedItemHand());
        }
    }

    /**
     * 修复血枝弓松手释放：仅服务端自伤发射血刺，并正常消耗武器耐久。
     */
    public static void handleBloodbranchRelease(ItemStack itemstack, Level world, LivingEntity entity) {
        if (world.isClientSide() || entity == null) {
            return;
        }
        if (entity.getTicksUsingItem() < 22) {
            return;
        }
        handleBloodbranchUsed(world, entity);
        IterBugFixHelper.safeDamageItem(itemstack, 1, entity, entity.getUsedItemHand());
    }

    /**
     * 修复血枝弓过程逻辑：仅服务端自伤并生成血刺投射物。
     */
    public static void handleBloodbranchUsed(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        int useTicks = living.getTicksUsingItem();
        if (useTicks < 22) {
            return;
        }
        double strength = useTicks >= 35 ? 4.0D : (double) useTicks / 8.75D;
        living.hurt(createDamageSource(serverLevel, DamageTypes.MAGIC, living), 1.5F);
        DemonbloodProjectileEntity projectile = new DemonbloodProjectileEntity(IterRpgModEntities.DEMONBLOOD_PROJECTILE.get(), serverLevel);
        projectile.setOwner(living);
        projectile.setBaseDamage(strength * 0.75D);
        projectile.setKnockback(0);
        projectile.setSilent(true);
        projectile.setPos(living.getX(), living.getEyeY() - 0.1D, living.getZ());
        Vec3 look = living.getLookAngle();
        projectile.shoot(look.x, look.y, look.z, (float) strength, 0.0F);
        serverLevel.addFreshEntity(projectile);
    }

    private static ItemStack findArrowInInventory(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.is(ItemTags.ARROWS)) {
            return offhand;
        }
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack s = player.getInventory().items.get(i);
            if (!s.isEmpty() && s.is(ItemTags.ARROWS)) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 修复箭矢存在检测：支持原版与模组全部箭矢标签、副手槽位与创造模式判定，消除客户端类依赖。
     */
    public static boolean handleHasArrow(Entity entity) {
        if (entity == null) {
            return false;
        }
        if (IterBugFixHelper.isCreative(entity)) {
            return true;
        }
        return entity instanceof Player player && !findArrowInInventory(player).isEmpty();
    }

    /**
     * 修复自动释放附魔逻辑：快速装填阈值保底 >= 1 防止等级过高失控，并缓存 forge:bows 标签。
     */
    public static void handleBowRelease(Entity entity) {
        if (!(entity instanceof LivingEntity living) || living.isShiftKeyDown()) {
            return;
        }
        ItemStack useItem = living.getUseItem();
        if (useItem.isEmpty() || EnchantmentHelper.getItemEnchantmentLevel(IterRpgModEnchantments.AUTOMATIC.get(), useItem) <= 0) {
            return;
        }
        int useTicks = living.getTicksUsingItem();
        Item item = useItem.getItem();
        int threshold = -1;
        if (item == Items.BOW || item == IterRpgModItems.RECURVE_BOW.get()
                || item == IterRpgModItems.DRIFTBOW.get() || item == IterRpgModItems.FIRESTARTER.get()) {
            threshold = 22;
        } else if (item == IterRpgModItems.SACRED_BOW.get()) {
            threshold = 42;
        } else if (item == IterRpgModItems.BLOODBRANCH.get()) {
            threshold = 37;
        } else if (item == Items.CROSSBOW) {
            int quickCharge = useItem.getEnchantmentLevel(Enchantments.QUICK_CHARGE);
            threshold = Math.max(1, 30 - quickCharge * 5);
        } else if (useItem.is(TAG_FORGE_BOWS)) {
            threshold = 22;
        }
        if (threshold > 0 && useTicks >= threshold) {
            living.releaseUsingItem();
            living.stopUsingItem();
        }
    }

    /**
     * 修复矮人手炮装填与开火：仅服务端执行、未知弹药不空扣耐久、安全扣耐久并使用服务端粒子发包。
     */
    public static void handleDwarvenHandcannonShoot(LevelAccessor world, double x, double y, double z, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (living.getMainHandItem() != itemstack || !living.getOffhandItem().isEmpty()) {
            return;
        }
        String loadedAmmo = IterBugFixHelper.getTagString(itemstack, "ammo1");
        if (loadedAmmo.isEmpty()) {
            ItemStack provided = handleBulletProvide(living);
            if (!provided.isEmpty() && !provided.is(Blocks.AIR.asItem())) {
                ResourceLocation key = ForgeRegistries.ITEMS.getKey(provided.getItem());
                if (key != null) {
                    if (living instanceof Player player) {
                        player.getCooldowns().addCooldown(itemstack.getItem(), 50);
                    }
                    if (itemstack.getItem() instanceof net.thirdlife.iterrpg.item.DwarvenHandcannonItem) {
                        itemstack.getOrCreateTag().putString("geckoAnim", "animation.dwarven_handcannon.reload");
                    }
                    itemstack.getOrCreateTag().putString("ammo1", key.toString());
                }
            }
            return;
        }

        Vec3 look = living.getLookAngle();
        boolean fired = fireHandcannonBullet(serverLevel, living, loadedAmmo, look);
        if (!fired) {
            // 未知弹药直接清空弹膛且不误扣耐久
            itemstack.getOrCreateTag().putString("ammo1", "");
            return;
        }

        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 12);
        }
        IterBugFixHelper.safeDamageItem(itemstack, 1, living, InteractionHand.MAIN_HAND);
        playSoundServer(serverLevel, x, y, z, "entity.generic.explode", SoundSource.PLAYERS, 0.5F, 1.25F);
        if (itemstack.getItem() instanceof net.thirdlife.iterrpg.item.DwarvenHandcannonItem) {
            itemstack.getOrCreateTag().putString("geckoAnim", "animation.dwarven_handcannon.fire");
        }

        double mx = x - look.z / 4.0D;
        double my = y + living.getEyeHeight() - 0.05D;
        double mz = z + look.x / 4.0D;
        serverLevel.sendParticles(ParticleTypes.SMOKE, mx, my, mz, 6, 0.1D, 0.1D, 0.1D, 0.05D);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, mx, my + 0.05D, mz, 6, 0.1D, 0.1D, 0.1D, 0.05D);

        ResourceLocation ammoRl = ResourceLocation.tryParse(loadedAmmo.toLowerCase(java.util.Locale.ENGLISH));
        Item ammoItem = ammoRl != null ? ForgeRegistries.ITEMS.getValue(ammoRl) : null;
        if (ammoItem != null && new ItemStack(ammoItem).is(TAG_CASING_EJECTING) && !IterBugFixHelper.isCreative(living)) {
            CasingEjectProcedure.execute(serverLevel, x, y, z);
        }
        itemstack.getOrCreateTag().putString("ammo1", "");
    }

    private static boolean fireHandcannonBullet(ServerLevel level, LivingEntity shooter, String ammoId, Vec3 look) {
        if (ammoId.equals(itemKeyString(IterRpgModItems.FLINT_ROUND.get()))) {
            spawnBullet(level, new FlintBulletEntity(IterRpgModEntities.FLINT_BULLET.get(), level), shooter, 0.025D, 0, look, 10.0F, 2.5F);
            return true;
        }
        if (ammoId.equals(itemKeyString(IterRpgModItems.DWARVEN_ROUND.get()))) {
            spawnBullet(level, new DwarvenBulletEntity(IterRpgModEntities.DWARVEN_BULLET.get(), level), shooter, 0.025D, 0, look, 10.0F, 2.5F);
            return true;
        }
        if (ammoId.equals(itemKeyString(IterRpgModItems.IRON_ROUND.get()))) {
            spawnBullet(level, new IronBulletEntity(IterRpgModEntities.IRON_BULLET.get(), level), shooter, 0.025D, 0, look, 10.0F, 2.5F);
            return true;
        }
        if (ammoId.equals(itemKeyString(IterRpgModItems.DIAMOND_ROUND.get()))) {
            spawnBullet(level, new DiamondBulletEntity(IterRpgModEntities.DIAMOND_BULLET.get(), level), shooter, 0.025D, 1, look, 10.0F, 2.5F);
            return true;
        }
        if (ammoId.equals(itemKeyString(IterRpgModItems.MAGMANUM_ROUND.get()))) {
            spawnBullet(level, new MagmanumBulletEntity(IterRpgModEntities.MAGMANUM_BULLET.get(), level), shooter, 0.025D, 0, look, 10.0F, 2.5F);
            return true;
        }
        if (ammoId.equals(itemKeyString(IterRpgModItems.SEEDS_ROUND.get()))) {
            for (int i = 0; i < 8; i++) {
                spawnBullet(level, new SeedBulletEntity(IterRpgModEntities.SEED_BULLET.get(), level), shooter, 0.025D, 0, look, 10.0F, 10.0F);
            }
            return true;
        }
        return false;
    }

    private static void spawnBullet(ServerLevel level, AbstractArrow bullet, LivingEntity shooter, double damage, int knockback, Vec3 look, float speed, float inaccuracy) {
        bullet.setOwner(shooter);
        bullet.setBaseDamage(damage);
        bullet.setKnockback(knockback);
        bullet.setSilent(true);
        bullet.setPos(shooter.getX(), shooter.getEyeY() - 0.1D, shooter.getZ());
        bullet.shoot(look.x, look.y, look.z, speed, inaccuracy);
        level.addFreshEntity(bullet);
    }

    private static String itemKeyString(Item item) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        return key != null ? key.toString() : "";
    }

    /**
     * 修复供弹过程：扫描完整 0..35 背包与副手，仅服务端非创造模式扣除 1 发，彻底移除客户端类引用。
     */
    public static ItemStack handleBulletProvide(Entity entity) {
        if (!(entity instanceof Player player)) {
            return ItemStack.EMPTY;
        }
        boolean creative = IterBugFixHelper.isCreative(player);
        boolean serverSide = !player.level().isClientSide();
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.is(TAG_ITER_BULLETS)) {
            ItemStack copy = offhand.copy();
            if (serverSide && !creative) {
                offhand.shrink(1);
            }
            return copy;
        }
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.isEmpty() && stack.is(TAG_ITER_BULLETS)) {
                ItemStack copy = stack.copy();
                if (serverSide && !creative) {
                    stack.shrink(1);
                }
                return copy;
            }
        }
        if (creative) {
            return new ItemStack(IterRpgModItems.DWARVEN_ROUND.get());
        }
        return ItemStack.EMPTY;
    }

    /**
     * 修复子弹伤害加成读取：全部属性安全判空防止非玩家空指针崩溃。
     */
    public static double handleGetBulletDamageBonus(Entity entity) {
        if (!(entity instanceof LivingEntity living)) {
            return 0.0D;
        }
        double bulletDmg = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.BULLETDAMAGE.get(), 0.0D);
        double rangedMult = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.RANGEDDAMAGE.get(), 1.0D);
        double flatRanged = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.FLATRANGEDDAMAGE.get(), 0.0D);
        return bulletDmg * rangedMult + flatRanged / 2.0D;
    }

    // ==================== 第四组D：掉落事件与战斗附带效果修复 ====================

    private static final TagKey<EntityType<?>> TAG_FORGE_EARTH_ENTITIES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "earth_entities"));
    private static final TagKey<EntityType<?>> TAG_FORGE_WATER_ENTITIES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "water_entities"));
    private static final TagKey<EntityType<?>> TAG_FORGE_AIR_ENTITIES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "air_entities"));
    private static final TagKey<EntityType<?>> TAG_FORGE_FIRE_ENTITIES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "fire_entities"));
    private static final TagKey<EntityType<?>> TAG_FORGE_VOID_ENTITIES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "void_entities"));

    /**
     * 修复无瑕宝石挖掘掉落：先过滤矿石、移除必须有时运的错误包裹、修复时运整数除法 /200 -> /200.0，并校验工具与掉落规则。
     */
    public static void handleFlawlessGemDrop(BlockEvent.BreakEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState state = event.getState();
        Block block = state.getBlock();
        Item dropItem = null;
        if (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE) {
            dropItem = IterRpgModItems.FLAWLESS_DIAMOND.get();
        } else if (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) {
            dropItem = IterRpgModItems.FLAWLESS_EMERALD.get();
        } else if (block == IterRpgModBlocks.MAGMANUM_ORE.get()) {
            dropItem = IterRpgModItems.FLAWLESS_MAGMANUM.get();
        }
        if (dropItem == null) {
            return;
        }
        Player player = event.getPlayer();
        if (player == null || player.isCreative() || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0) {
            return;
        }
        if (!player.hasCorrectToolForDrops(state)) {
            return;
        }
        int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, tool);
        double chance = serverLevel.getRandom().nextDouble() + (double) fortune / 200.0D;
        double configMult = IterRpgModVariables.MapVariables.get(serverLevel).config_flawless_gems;
        if (chance * configMult >= 0.975D) {
            BlockPos pos = event.getPos();
            ItemEntity itemEntity = new ItemEntity(serverLevel, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, new ItemStack(dropItem));
            itemEntity.setPickUpDelay(50);
            serverLevel.addFreshEntity(itemEntity);
        }
    }

    /**
     * 修复元素碎片击杀掉落：仅服务端、跳过已取消事件、遵守 doMobLoot 并缓存全部元素实体标签。
     */
    public static void handleFragmentDrop(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (!(attacker instanceof Player) || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        EntityType<?> type = entity.getType();
        boolean isEarth = type.is(TAG_FORGE_EARTH_ENTITIES);
        boolean isWater = !isEarth && type.is(TAG_FORGE_WATER_ENTITIES);
        boolean isAir = !isEarth && !isWater && type.is(TAG_FORGE_AIR_ENTITIES);
        boolean isFire = !isEarth && !isWater && !isAir && type.is(TAG_FORGE_FIRE_ENTITIES);
        boolean isVoid = !isEarth && !isWater && !isAir && !isFire && type.is(TAG_FORGE_VOID_ENTITIES);
        if (!isEarth && !isWater && !isAir && !isFire && !isVoid) {
            return;
        }
        double roll = Mth.nextInt(serverLevel.getRandom(), 1, 7500);
        double base = 5.0D + entity.getMaxHealth() * 2.5D;
        if (base < roll) {
            return;
        }
        IterRpgModVariables.MapVariables mapVars = IterRpgModVariables.MapVariables.get(serverLevel);
        Item fragment = null;
        if (isEarth && mapVars.unlocked_earth) {
            fragment = IterRpgModItems.EARTH_FRAGMENT.get();
        } else if (isWater && mapVars.unlocked_water) {
            fragment = IterRpgModItems.WATER_FRAGMENT.get();
        } else if (isAir && mapVars.unlocked_air) {
            fragment = IterRpgModItems.AIR_FRAGMENT.get();
        } else if (isFire && mapVars.unlocked_fire) {
            fragment = IterRpgModItems.FIRE_FRAGMENT.get();
        } else if (isVoid && mapVars.unlocked_void) {
            fragment = IterRpgModItems.VOID_FRAGMENT.get();
        }
        if (fragment != null) {
            spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(fragment));
        }
    }

    /**
     * 修复怪物死亡掉落晶洞：尊重事件取消与 doMobLoot 规则。
     */
    public static void handleGeodeDrop(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Monster) || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (!(attacker instanceof Player) || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        double luck = Mth.nextInt(random, 1, 1000) * IterRpgModVariables.MapVariables.get(serverLevel).config_geodedrop;
        if (luck < 998.0D) {
            return;
        }
        ResourceKey<Level> dim = serverLevel.dimension();
        Item geode = null;
        if (dim == Level.OVERWORLD) {
            geode = Mth.nextInt(random, 1, 3) == 2 ? IterRpgModItems.DEEPSLATE_GEODE.get() : IterRpgModItems.STONE_GEODE.get();
        } else if (dim == Level.NETHER) {
            geode = Mth.nextInt(random, 1, 3) == 2 ? IterRpgModItems.BLACKSTONE_GEODE.get() : IterRpgModItems.NETHERRACK_GEODE.get();
        } else if (dim == Level.END) {
            geode = IterRpgModItems.ENDSTONE_GEODE.get();
        }
        if (geode != null) {
            spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(geode));
        }
    }

    /**
     * 修复刷怪笼碎片掉落：仅服务端、跳过已取消事件、仅非创造且正确工具无精准采集且开启 doTileDrops 时掉落。
     */
    public static void handleSpawnerFragmentDrop(BlockEvent.BreakEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockState state = event.getState();
        if (!state.is(Blocks.SPAWNER)) {
            return;
        }
        Player player = event.getPlayer();
        if (player == null || player.isCreative() || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) > 0 || !player.hasCorrectToolForDrops(state)) {
            return;
        }
        if (serverLevel.getRandom().nextDouble() >= 0.5D) {
            BlockPos pos = event.getPos();
            spawnItemServer(serverLevel, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, new ItemStack(IterRpgModItems.SPAWNER_FRAGMENT.get()));
        }
    }

    /**
     * 修复击杀怪物金币掉落：仅服务端、跳过已取消事件、遵守 doMobLoot 并合并单次能力更新。
     */
    public static void handleCoinDrop(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Monster) || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (!(attacker instanceof Player player) || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        double configMult = IterRpgModVariables.MapVariables.get(serverLevel).config_coindrop;
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            cap.DropLuck += 5.0D + entity.getMaxHealth() * 0.1D;
            if (cap.DropLuck * configMult - 10.0D >= Mth.nextInt(random, 1, 500000)) {
                int roll = Mth.nextInt(random, 1, 20);
                int count = roll >= 18 ? 3 : (roll >= 14 ? 2 : 1);
                for (int i = 0; i < count; i++) {
                    spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(IterRpgModItems.COIN.get()));
                }
                cap.DropLuck = 0.0D;
            }
            cap.syncPlayerVariables(player);
        });
    }

    /**
     * 修复击杀怪物法术卷轴掉落：仅服务端、跳过已取消事件、遵守 doMobLoot 并单次能力更新。
     */
    public static void handleSpellDrop(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Monster) || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (!(attacker instanceof Player player) || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        double configMult = IterRpgModVariables.MapVariables.get(serverLevel).config_spelldrop;
        player.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
            double roll = Mth.nextInt(random, 0, 500000);
            if (cap.SpellDrop * configMult - 25.0D >= roll) {
                spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(IterRpgModItems.UNIDENTIFIED_SPELL.get()));
                cap.SpellDrop = 0.0D;
            } else {
                cap.SpellDrop += entity.getMaxHealth() + 5.0D;
            }
            cap.syncPlayerVariables(player);
        });
    }

    /**
     * 修复猪灵系额外戒指掉落：尊重事件取消与 doMobLoot 规则。
     */
    public static void handleMobDeathDrop(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (!(attacker instanceof Player) || !serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        if (entity instanceof net.minecraft.world.entity.monster.piglin.PiglinBrute) {
            if (random.nextDouble() <= 0.025D) {
                spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(IterRpgModItems.PIGBOSS_RING.get()));
            } else if (random.nextDouble() <= 0.015D) {
                spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(IterRpgModItems.GOLD_RING.get()));
            }
        } else if (entity instanceof net.minecraft.world.entity.monster.piglin.Piglin && random.nextDouble() <= 0.0075D) {
            spawnItemServer(serverLevel, entity.getX(), entity.getY(), entity.getZ(), new ItemStack(IterRpgModItems.GOLD_RING.get()));
        }
    }

    /**
     * 修复棱彩法球死亡掉落：尊重事件取消与 doMobLoot 规则。
     */
    public static void handlePrismaticOrbDrop(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(entity instanceof PrismawEntity || entity instanceof PrismaulerEntity)) {
            return;
        }
        if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        if (entity.getPersistentData().getBoolean("orb") || serverLevel.getRandom().nextDouble() >= 0.99D) {
            ItemEntity drop = new ItemEntity(serverLevel, entity.getX(), entity.getY() + entity.getBbHeight() / 2.0D, entity.getZ(),
                    new ItemStack(IterRpgModItems.PRISMATIC_ORB.get()));
            drop.setPickUpDelay(75);
            serverLevel.addFreshEntity(drop);
        }
    }

    /**
     * 修复矿石破坏经验球掉落：仅服务端生存无精准采集、移除客户端类引用并修正整数截断随机范围。
     */
    public static void handleOreExpDrop(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (!IterBugFixHelper.isSurvival(living)) {
            return;
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, living.getMainHandItem()) > 0) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        int orbs = Mth.nextInt(random, 1, 2);
        for (int i = 0; i < orbs; i++) {
            int xp = Mth.nextInt(random, 1, 3);
            serverLevel.addFreshEntity(new ExperienceOrb(serverLevel, x + 0.5D, y + 0.5D, z + 0.5D, xp));
        }
    }

    /**
     * 修复矿石爆炸经验球掉落：仅服务端执行并修正整数截断随机范围。
     */
    public static void handleExplosionExpDrop(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        RandomSource random = serverLevel.getRandom();
        int orbs = Mth.nextInt(random, 1, 2);
        for (int i = 0; i < orbs; i++) {
            int xp = Mth.nextInt(random, 1, 3);
            serverLevel.addFreshEntity(new ExperienceOrb(serverLevel, x + 0.5D, y + 0.5D, z + 0.5D, xp));
        }
    }

    /**
     * 修复嗜血斧击杀溅射：跳过已取消事件、排除已死亡实体自身与攻击者、补齐伤害归属并正确延长急迫/力量增益。
     */
    public static void handleBloodthirstKill(LivingDeathEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim == null || !(victim.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (!(attacker instanceof Player player) || !player.getMainHandItem().is(IterRpgModItems.BLOODTHIRST.get())) {
            return;
        }
        double cy = victim.getY() + victim.getBbHeight() / 2.0D;
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.DEMONBLOOD.get(),
                victim.getX(), cy, victim.getZ(), 20, victim.getBbWidth() / 2.0D, victim.getBbHeight() / 2.0D, victim.getBbWidth() / 2.0D, 0.0D);

        Vec3 center = new Vec3(victim.getX(), cy, victim.getZ());
        double radius = Math.max(1.0D, victim.getBbWidth() + victim.getBbHeight());
        List<LivingEntity> splashTargets = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                new AABB(center, center).inflate(radius),
                t -> t != victim && isValidDamageableTarget(t, player)
        );
        for (LivingEntity target : splashTargets) {
            target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, player), 4.0F);
        }

        MobEffectInstance boost = player.getEffect(MobEffects.DAMAGE_BOOST);
        MobEffectInstance haste = player.getEffect(MobEffects.DIG_SPEED);
        if (boost != null && haste != null) {
            if (haste.getDuration() <= 1080) {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, haste.getDuration() + 120, 0, false, true));
            }
            if (boost.getDuration() <= 1080) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, boost.getDuration() + 120, 0, false, true));
            }
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 100, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0, true, false));
        }
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.DEMONBLOOD.get(),
                player.getX(), player.getY() + 0.9D, player.getZ(), 8, 0.16D, 0.3D, 0.16D, 0.0D);
    }

    /**
     * 修复凋零之刃附魔施毒：仅服务端、跳过已取消或无敌拦截的攻击事件。
     */
    public static void handleBlightedBladeAttack(LivingAttackEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || !victim.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || (!source.is(DamageTypes.MOB_ATTACK) && !source.is(DamageTypes.PLAYER_ATTACK))) {
            return;
        }
        if (victim.isInvulnerableTo(source) || (victim.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        Entity attacker = source.getEntity();
        if (!(attacker instanceof LivingEntity livingAttacker)) {
            return;
        }
        int level = EnchantmentHelper.getItemEnchantmentLevel(IterRpgModEnchantments.BLIGHTED_BLADE.get(), livingAttacker.getMainHandItem());
        if (level > 0) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 50 + level * 20, 0, false, true));
        }
    }

    /**
     * 修复诅咒受击额外减益：仅服务端、跳过已取消或无敌拦截的攻击事件，并缓存哀悼者标签。
     */
    public static void handleCursedVile(LivingAttackEvent event) {
        if (event == null || event.isCanceled() || IN_CURSED_VILE.get()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide() || !victim.isAlive()) {
            return;
        }
        DamageSource source = event.getSource();
        if (source == null || !(source.getEntity() instanceof LivingEntity)) {
            return;
        }
        if (victim.isInvulnerableTo(source) || (victim.invulnerableTime > 10 && !source.is(DamageTypeTags.BYPASSES_COOLDOWN))) {
            return;
        }
        if (!victim.hasEffect(IterRpgModMobEffects.CURSED.get()) || victim.getType().is(TAG_MOURNERS)) {
            return;
        }
        IN_CURSED_VILE.set(Boolean.TRUE);
        try {
            int decide = Mth.nextInt(victim.level().getRandom(), 1, 3);
            if (decide == 1) {
                victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, true));
            } else if (decide == 2) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0, false, true));
            } else {
                victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0, false, true));
            }
        } finally {
            IN_CURSED_VILE.set(Boolean.FALSE);
        }
    }

    /**
     * 修复校准透镜伤害统计：仅服务端执行、跳过已取消事件，并删除过早 return 令攻防双方均能记录伤害。
     */
    public static void handleCalibratedLensRegisterDealt(LivingAttackEvent event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        if (victim == null || victim.level().isClientSide()) {
            return;
        }
        double amount = event.getAmount();
        Item lens = IterRpgModItems.CALIBRATED_LENS.get();
        if (CuriosApi.getCuriosHelper().findEquippedCurio(lens, victim).isPresent()) {
            victim.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.LastDamageRecieved = amount;
                cap.syncPlayerVariables(victim);
            });
        }
        Entity attacker = event.getSource() != null ? event.getSource().getEntity() : null;
        if (attacker instanceof LivingEntity livingAttacker
                && CuriosApi.getCuriosHelper().findEquippedCurio(lens, livingAttacker).isPresent()) {
            livingAttacker.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(cap -> {
                cap.LastDamageDealt = amount;
                cap.syncPlayerVariables(livingAttacker);
            });
        }
    }

    // ==================== 第四组E：法术施放、神圣树苗与九头蛇法术修复 ====================

    /**
     * 修复水花法术：仅服务端执行、严格过滤可受伤生物避免误毁掉落物与火免施法者自伤，使用服务端粒子发包。
     */
    public static void handleSplashesCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        if (serverLevel.dimension() == Level.NETHER) {
            power *= 0.6D;
        }
        entity.clearFire();
        playSoundServer(serverLevel, x, y, z, "entity.generic.splash", SoundSource.PLAYERS, 0.5F, 1.0F);

        double yHeight = y + entity.getBbHeight() * 0.85D;
        Vec3 look = entity.getLookAngle();
        int maxSteps = Mth.clamp((int) (4.0D * power * 6.0D), 1, 120);
        double dist = 0.0D;
        Set<LivingEntity> damaged = new HashSet<>();

        for (int i = 0; i < maxSteps; i++) {
            double px = x + look.x * dist;
            double py = yHeight + look.y * dist;
            double pz = z + look.z * dist;
            BlockPos pos = BlockPos.containing(px, py, pz);
            BlockState state = serverLevel.getBlockState(pos);
            if (state.canOcclude()) {
                break;
            }
            if (state.is(Blocks.FIRE)) {
                serverLevel.destroyBlock(pos, false);
            } else if (state.is(BlockTags.CAMPFIRES) || state.is(BlockTags.CANDLES)) {
                Property<?> litProp = state.getBlock().getStateDefinition().getProperty("lit");
                if (litProp instanceof net.minecraft.world.level.block.state.properties.BooleanProperty boolProp && state.getValue(boolProp)) {
                    serverLevel.setBlock(pos, state.setValue(boolProp, false), 3);
                }
            }

            serverLevel.sendParticles(ParticleTypes.SPLASH, px, py + 0.25D, pz, 4, 0.15D, 0.15D, 0.15D, 0.05D);

            Vec3 center = new Vec3(px, py, pz);
            double radius = 1.5D * (1.0D + dist / 10.0D) / 2.0D;
            List<LivingEntity> livings = serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius));
            for (LivingEntity target : livings) {
                target.clearFire();
                if (!damaged.contains(target) && isValidDamageableTarget(target, entity)) {
                    if (target instanceof net.minecraft.world.entity.monster.EnderMan
                            || target instanceof net.minecraft.world.entity.monster.Endermite
                            || target instanceof FireElementalEntity
                            || target instanceof net.minecraft.world.entity.monster.Blaze
                            || target instanceof net.minecraft.world.entity.monster.Strider
                            || target instanceof net.minecraft.world.entity.monster.MagmaCube) {
                        damaged.add(target);
                        target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, entity), (float) (3.0D * power));
                    } else if (target.fireImmune()) {
                        damaged.add(target);
                        target.hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, entity), (float) power);
                    }
                }
            }
            dist += 0.2D;
        }
    }

    /**
     * 修复雷鸣法术：改用固定步进并重置四条分叉的步进距离，根除 150 格外穿墙与无限加速问题。
     */
    public static void handleThunderclapCast(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        RandomSource random = serverLevel.getRandom();
        Vec3 look = entity.getLookAngle();
        double startX = entity.getX();
        double startY = entity.getY() + entity.getBbHeight() * 0.85D;
        double startZ = entity.getZ();

        int mainSteps = Mth.clamp((int) (50L + Math.round(20.0D * power)), 10, 120);
        int burstCount = Math.max(1, (int) (8.0D + Math.log(power + 1.0D)));
        double xnew = startX;
        double ynew = startY;
        double znew = startZ;

        for (int i = 0; i < mainSteps; i++) {
            double jitterScale = Math.min(0.4D, 0.05D + i * 0.005D);
            xnew += look.x * 0.25D + Mth.nextDouble(random, -jitterScale, jitterScale);
            ynew += look.y * 0.25D + Mth.nextDouble(random, -jitterScale, jitterScale);
            znew += look.z * 0.25D + Mth.nextDouble(random, -jitterScale, jitterScale);

            serverLevel.sendParticles(ParticleTypes.END_ROD, xnew, ynew, znew, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(), xnew, ynew, znew, 1, 0.0D, 0.0D, 0.0D, 0.0D);

            Vec3 center = new Vec3(xnew, ynew, znew);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.25D),
                    t -> isValidDamageableTarget(t, entity)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                hits.get(0).hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, entity), (float) (8.0D * power));
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                        xnew, ynew, znew, burstCount, 0.05D, 0.05D, 0.05D, 0.05D);
                break;
            }
            if (serverLevel.getBlockState(BlockPos.containing(xnew, ynew, znew)).canOcclude()) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, xnew, ynew, znew, burstCount, 0.15D, 0.15D, 0.15D, 0.05D);
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                        xnew, ynew, znew, burstCount, 0.05D, 0.05D, 0.05D, 0.05D);
                break;
            }
        }

        double maxDist = mainSteps * 0.25D;
        int branchSteps = Mth.clamp((int) (25L + Math.round(10.0D * power)), 8, 60);
        for (int b = 0; b < 4; b++) {
            double startOffset = (b + 1) * (maxDist / 5.0D);
            double bx = startX + look.x * startOffset;
            double by = startY + look.y * startOffset;
            double bz = startZ + look.z * startOffset;
            if (serverLevel.getBlockState(BlockPos.containing(bx, by, bz)).canOcclude()) {
                continue;
            }
            for (int step = 0; step < branchSteps; step++) {
                double jitterScale = Math.min(0.35D, 0.08D + step * 0.008D);
                bx += look.x * 0.25D + Mth.nextDouble(random, -jitterScale, jitterScale);
                by += look.y * 0.25D + Mth.nextDouble(random, -jitterScale, jitterScale);
                bz += look.z * 0.25D + Mth.nextDouble(random, -jitterScale, jitterScale);

                serverLevel.sendParticles(ParticleTypes.END_ROD, bx, by, bz, 1, 0.0D, 0.0D, 0.0D, 0.0D);

                Vec3 center = new Vec3(bx, by, bz);
                List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                        LivingEntity.class,
                        new AABB(center, center).inflate(0.2D),
                        t -> isValidDamageableTarget(t, entity)
                );
                if (!hits.isEmpty()) {
                    hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                    hits.get(0).hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, entity), (float) (3.0D * power));
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                            bx, by, bz, burstCount, 0.05D, 0.05D, 0.05D, 0.05D);
                    break;
                }
                if (serverLevel.getBlockState(BlockPos.containing(bx, by, bz)).canOcclude()) {
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                            bx, by, bz, burstCount, 0.05D, 0.05D, 0.05D, 0.05D);
                    break;
                }
            }
        }
    }

    /**
     * 修复奥术冲击施放：对法术强度设下限防止除零 NaN。
     */
    public static void handleArcaneBlastCast(Entity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        ArcaneBlastEntity blast = new ArcaneBlastEntity(IterRpgModEntities.ARCANE_BLAST.get(), serverLevel);
        blast.setOwner(entity);
        blast.setBaseDamage(2.0D * power);
        blast.setKnockback((int) (0.5D * power));
        blast.setSilent(true);
        blast.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
        Vec3 look = entity.getLookAngle();
        blast.shoot(look.x, look.y, look.z, (float) (1.25D + power), (float) (0.25D / power));
        serverLevel.addFreshEntity(blast);
    }

    /**
     * 修复奥术箭施放：对法术强度设下限防止除零 NaN。
     */
    public static void handleArcaneBoltCast(Entity entity) {
        if (entity == null || !(entity.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        ArcaneBoltEntity bolt = new ArcaneBoltEntity(IterRpgModEntities.ARCANE_BOLT.get(), serverLevel);
        bolt.setOwner(entity);
        bolt.setBaseDamage(power);
        bolt.setKnockback(0);
        bolt.setSilent(true);
        bolt.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
        Vec3 look = entity.getLookAngle();
        bolt.shoot(look.x, look.y, look.z, (float) (1.0D + Math.log(power + 1.0D)), (float) (0.5D / power));
        serverLevel.addFreshEntity(bolt);
    }

    /**
     * 修复火焰箭施放：对法术强度设下限防止除零 NaN 并仅在服务端播音。
     */
    public static void handleFlameboltCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        FlameboltEntity bolt = new FlameboltEntity(IterRpgModEntities.FLAMEBOLT.get(), serverLevel);
        bolt.setOwner(entity);
        bolt.setBaseDamage(3.0D * power);
        bolt.setKnockback(0);
        bolt.setSilent(true);
        bolt.setPos(entity.getX(), entity.getEyeY() - 0.1D, entity.getZ());
        Vec3 look = entity.getLookAngle();
        bolt.shoot(look.x, look.y, look.z, (float) (1.4D + Math.log(power + 1.0D)), (float) (0.25D / power));
        serverLevel.addFreshEntity(bolt);
        playSoundServer(serverLevel, x, y, z, "entity.blaze.shoot", SoundSource.PLAYERS, 0.5F, 1.0F);
    }

    /**
     * 修复阵风法术：夹逼距离衰减防止远距反向拉怪、不清除目标摔落距离、尊重击退抗性并改用服务端粒子发包。
     */
    public static void handleGustCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        double yHeight = y + entity.getBbHeight() * 0.85D;
        Vec3 look = entity.getLookAngle();
        double push = 1.2D * (0.75D + Math.log(power + 1.0D) / 2.5D);

        playSoundServer(serverLevel, x, y, z, "item.armor.equip_elytra", SoundSource.PLAYERS, 0.5F, 1.5F);

        int maxSteps = Mth.clamp((int) (25.0D * (Math.log(power + 1.0D) / 2.0D)), 1, 80);
        double dist = 0.0D;
        Set<Entity> pushed = new HashSet<>();

        for (int i = 0; i < maxSteps; i++) {
            double px = x + look.x * dist;
            double py = yHeight + look.y * dist;
            double pz = z + look.z * dist;
            if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                break;
            }
            serverLevel.sendParticles(ParticleTypes.POOF, px, py, pz, 1, dist * 0.15D, dist * 0.15D, dist * 0.15D, 0.05D);

            Vec3 center = new Vec3(px, py, pz);
            double radius = 1.5D * (1.0D + dist / 10.0D) / 2.0D;
            double atten = Math.max(0.1D, 1.0D - dist / 10.0D);
            List<Entity> candidates = serverLevel.getEntitiesOfClass(Entity.class, new AABB(center, center).inflate(radius));
            for (Entity target : candidates) {
                if (target == entity || pushed.contains(target)) {
                    continue;
                }
                boolean validLiving = target instanceof LivingEntity
                        && !target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE);
                boolean validMisc = target instanceof ItemEntity || target instanceof ExperienceOrb || target instanceof Projectile;
                if (!validLiving && !validMisc) {
                    continue;
                }
                pushed.add(target);
                double scale = validLiving
                        ? Math.max(0.0D, 1.0D - IterBugFixHelper.safeGetAttributeValue(target, Attributes.KNOCKBACK_RESISTANCE, 0.0D))
                        : 1.0D;
                if (scale > 0.0D) {
                    target.setDeltaMovement(new Vec3(look.x * atten * push * scale, look.y * atten * push * scale, look.z * atten * push * scale));
                    target.hurtMarked = true;
                }
            }
            dist += 0.2D;
        }
    }

    /**
     * 修复治疗术：仅服务端通过 heal 安全治疗。
     */
    public static void handleHealCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(living));
        living.heal((float) (4.0D * power));
        living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (80.0D * power), 0, false, true));
        double cy = y + living.getBbHeight() / 2.0D;
        serverLevel.sendParticles(ParticleTypes.HEART, x, cy, z, 12, 0.3D, 0.5D, 0.3D, 0.0D);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(), x, cy, z, 6, 0.3D, 0.5D, 0.3D, 0.0D);
    }

    /**
     * 修复次级治疗术：仅服务端使用 heal 治疗；潜行远程治疗严格限定玩家、驯服宠物、村民与友军标签，杜绝误奶敌对怪物与首领。
     */
    public static void handleLesserHealCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(living));
        if (!living.isShiftKeyDown()) {
            living.heal((float) (2.0D * power));
            living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (100.0D * power), 0, false, true));
            double cy = y + living.getBbHeight() / 2.0D;
            serverLevel.sendParticles(ParticleTypes.HEART, x, cy, z, 12, 0.3D, 0.5D, 0.3D, 0.0D);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(), x, cy, z, 6, 0.3D, 0.5D, 0.3D, 0.0D);
            return;
        }

        Vec3 look = living.getLookAngle();
        int maxSteps = Mth.clamp((int) (power * 15.0D), 1, 120);
        double dist = 0.0D;
        for (int i = 0; i < maxSteps; i++) {
            double px = x + look.x * dist;
            double py = y + living.getEyeHeight() + look.y * dist;
            double pz = z + look.z * dist;
            if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                break;
            }
            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> allies = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.5D),
                    t -> t != living && t.isAlive() && isFriendlyHealTarget(t)
            );
            if (!allies.isEmpty()) {
                allies.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                LivingEntity target = allies.get(0);
                target.heal((float) (2.0D * power));
                target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, (int) (100.0D * power), 0, false, true));
                double ty = target.getY() + target.getBbHeight() / 2.0D;
                serverLevel.sendParticles(ParticleTypes.HEART, target.getX(), ty, target.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.0D);
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(), target.getX(), ty, target.getZ(), 6, 0.3D, 0.5D, 0.3D, 0.0D);
                break;
            }
            dist += 0.2D;
        }
    }

    private static boolean isFriendlyHealTarget(LivingEntity target) {
        if (target instanceof Monster) {
            return false;
        }
        if (target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
            return false;
        }
        return target instanceof Player
                || target instanceof Villager
                || (target instanceof TamableAnimal tamable && tamable.isTame())
                || target.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES);
    }

    /**
     * 修复引燃法术：仅服务端执行、遇实心方块或命中目标立即终止射线，防止隔墙点火。
     */
    public static void handleIgniteCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        double yHeight = y + entity.getBbHeight() * 0.85D;
        Vec3 look = entity.getLookAngle();
        playSoundServer(serverLevel, x, y, z, "item.firecharge.use", SoundSource.PLAYERS, 0.5F, 1.25F);

        int maxSteps = Mth.clamp((int) (20.0D * power), 1, 120);
        double dist = 0.0D;
        for (int i = 0; i < maxSteps; i++) {
            double px = x + look.x * dist;
            double py = yHeight + look.y * dist;
            double pz = z + look.z * dist;
            BlockPos pos = BlockPos.containing(px, py, pz);
            BlockState state = serverLevel.getBlockState(pos);

            if (state.is(BlockTags.CAMPFIRES) || state.is(BlockTags.CANDLES)) {
                Property<?> litProp = state.getBlock().getStateDefinition().getProperty("lit");
                if (litProp instanceof net.minecraft.world.level.block.state.properties.BooleanProperty boolProp && !state.getValue(boolProp)) {
                    serverLevel.setBlock(pos, state.setValue(boolProp, true), 3);
                    serverLevel.sendParticles(ParticleTypes.LAVA, px, py + 0.25D, pz, 4, 0.1D, 0.1D, 0.1D, 0.05D);
                    serverLevel.sendParticles(ParticleTypes.FLAME, px, py + 0.25D, pz, 4, 0.1D, 0.1D, 0.1D, 0.05D);
                    break;
                }
            }

            if (state.isFaceSturdy(serverLevel, pos, net.minecraft.core.Direction.UP)) {
                BlockPos above = pos.above();
                if (serverLevel.isEmptyBlock(above) && Blocks.FIRE.defaultBlockState().canSurvive(serverLevel, above)) {
                    serverLevel.setBlock(above, Blocks.FIRE.defaultBlockState(), 3);
                    serverLevel.sendParticles(ParticleTypes.LAVA, px, py + 1.0D, pz, 4, 0.1D, 0.1D, 0.1D, 0.05D);
                    serverLevel.sendParticles(ParticleTypes.FLAME, px, py + 1.0D, pz, 4, 0.1D, 0.1D, 0.1D, 0.05D);
                    break;
                }
            }

            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.5D),
                    t -> isValidDamageableTarget(t, entity)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                LivingEntity target = hits.get(0);
                target.setSecondsOnFire((int) (5.0D * power));
                double ty = target.getY() + target.getBbHeight() / 2.0D;
                serverLevel.sendParticles(ParticleTypes.FLAME, target.getX(), ty, target.getZ(), 5, 0.3D, target.getBbHeight() / 3.0D, 0.3D, 0.05D);
                serverLevel.sendParticles(ParticleTypes.LAVA, target.getX(), ty, target.getZ(), 4, 0.3D, target.getBbHeight() / 3.0D, 0.3D, 0.05D);
                break;
            }

            if (state.canOcclude()) {
                break;
            }
            dist += 0.2D;
        }
    }

    /**
     * 修复修补法术：仅服务端修复护甲与副手物品耐久。
     */
    public static void handleMendCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(living));
        serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, x, y + 1.0D, z, 6, 1.0D, 1.0D, 1.0D, 0.025D);
        playSoundServer(serverLevel, x, y, z, "entity.experience_orb.pickup", SoundSource.PLAYERS, 0.15F, 1.25F);

        RandomSource random = serverLevel.getRandom();
        int armorPoints = (int) Math.round(Mth.nextDouble(random, 4.0D, 5.0D) * power);
        int armorRounds = (int) Math.round(5.0D * power);
        for (int r = 0; r < armorRounds && armorPoints > 0; r++) {
            for (int slot = 0; slot < 4 && armorPoints > 0; slot++) {
                ItemStack armor = living.getItemBySlot(EquipmentSlot.byTypeAndIndex(EquipmentSlot.Type.ARMOR, slot));
                if (!armor.isEmpty() && armor.isDamaged()) {
                    armor.setDamageValue(Math.max(0, armor.getDamageValue() - 1));
                    armorPoints--;
                }
            }
        }

        int offhandPoints = (int) Math.round(Mth.nextDouble(random, 3.0D, 4.0D) * power);
        ItemStack offhand = living.getOffhandItem();
        if (!offhand.isEmpty() && offhand.isDamaged() && offhandPoints > 0) {
            offhand.setDamageValue(Math.max(0, offhand.getDamageValue() - offhandPoints));
        }
    }

    /**
     * 修复毒气法术：仅服务端执行、修正偏移坐标漏乘 dist 的错误、改用服务端粒子发包并遇实心方块停止。
     */
    public static void handlePoisonGasCast(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        double yHeight = y + entity.getBbHeight() * 0.85D;
        Vec3 look = entity.getLookAngle();

        playSoundServer(serverLevel, x, y, z, "item.armor.equip_elytra", SoundSource.PLAYERS, 0.5F, 0.7F);
        playSoundServer(serverLevel, x, y, z, "block.brewing_stand.brew", SoundSource.PLAYERS, 0.2F, 0.5F);
        playSoundServer(serverLevel, x, y, z, "block.brewing_stand.brew", SoundSource.PLAYERS, 0.2F, 1.25F);

        int maxSteps = Mth.clamp((int) (25.0D * power), 1, 100);
        double dist = 0.0D;
        for (int i = 0; i < maxSteps; i++) {
            double px = x + look.x * dist;
            double py = yHeight + look.y * dist;
            double pz = z + look.z * dist;
            if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                break;
            }
            double spread = Math.max(0.05D, dist * 0.15D);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.POISON_CLOUD.get(),
                    px, py, pz, 1, spread, spread, spread, 0.02D);

            Vec3 center = new Vec3(px, py, pz);
            double radius = 1.5D * (1.0D + dist / 10.0D) / 2.0D;
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(radius),
                    t -> isValidDamageableTarget(t, entity)
            );
            for (LivingEntity target : hits) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, (int) (150.0D * power), 0));
            }
            dist += 0.25D;
        }
    }

    /**
     * 修复磁轨炮射线：改用固定步进防止 124 格穿墙，补齐爆炸归属并遵守破坏防护与游戏规则。
     */
    public static void handleRailgun(LevelAccessor world, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 100);
        }
        Vec3 look = entity.getLookAngle();
        double startX = entity.getX();
        double startY = entity.getY() + entity.getBbHeight() * 0.85D;
        double startZ = entity.getZ();

        for (int step = 1; step <= 128; step++) {
            double dist = step * 0.25D;
            double px = startX + look.x * dist;
            double py = startY + look.y * dist;
            double pz = startZ + look.z * dist;

            if (step % 2 == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }

            boolean impacted = false;
            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.2D),
                    t -> isValidDamageableTarget(t, entity)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                hits.get(0).hurt(createDamageSource(serverLevel, DamageTypes.GENERIC, entity), 5.0F);
                impacted = true;
            }
            if (!impacted && serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                impacted = true;
            }
            if (impacted) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, px, py, pz, 16, 0.05D, 0.05D, 0.05D, 0.05D);
                Level.ExplosionInteraction interaction = IterBugFixConfig.isMobGriefingProtectionEnabled()
                        && !serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                        ? Level.ExplosionInteraction.NONE
                        : Level.ExplosionInteraction.TNT;
                serverLevel.explode(entity, px, py, pz, 1.5F, interaction);
                break;
            }
        }
    }

    /**
     * 修复涂鸦射线法术：改用固定步进消除二次加速穿墙，遇墙或命中目标立即终止。
     */
    public static void handleScribblesCast(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        Vec3 look = entity.getLookAngle();
        double startX = entity.getX();
        double startY = entity.getY() + entity.getBbHeight() * 0.85D;
        double startZ = entity.getZ();
        RandomSource random = serverLevel.getRandom();
        int maxSteps = Mth.clamp((int) Math.round(25.0D + power * 2.0D), 10, 120);

        for (int step = 1; step <= maxSteps; step++) {
            double dist = step * 0.25D;
            double px = startX + look.x * dist;
            double py = startY + look.y * dist;
            double pz = startZ + look.z * dist;

            if (random.nextDouble() < 0.5D) {
                serverLevel.sendParticles(ParticleTypes.WITCH, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.2D),
                    t -> isValidDamageableTarget(t, entity)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                hits.get(0).hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, entity), (float) (3.0D * power));
                break;
            }
            if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                break;
            }
        }
    }

    /**
     * 修复电击法术：改用固定步进消除加速穿墙，遇墙或命中目标立即终止。
     */
    public static void handleZapCast(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        Vec3 look = entity.getLookAngle();
        double xnew = entity.getX();
        double ynew = entity.getY() + entity.getBbHeight() * 0.85D;
        double znew = entity.getZ();
        RandomSource random = serverLevel.getRandom();
        int maxSteps = Mth.clamp((int) (25L + Math.round(15.0D * Math.log(1.0D + power))), 10, 120);

        for (int step = 1; step <= maxSteps; step++) {
            double jitter = Math.min(0.25D, 0.03D + step * 0.005D);
            xnew += look.x * 0.25D + Mth.nextDouble(random, -jitter, jitter);
            ynew += look.y * 0.25D + Mth.nextDouble(random, -jitter, jitter);
            znew += look.z * 0.25D + Mth.nextDouble(random, -jitter, jitter);

            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                    xnew, ynew, znew, 1, 0.05D, 0.05D, 0.05D, 2.5E-4D);

            Vec3 center = new Vec3(xnew, ynew, znew);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.25D),
                    t -> isValidDamageableTarget(t, entity)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                LivingEntity target = hits.get(0);
                target.hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, entity), (float) (4.0D * power));
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                        target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(),
                        Math.max(1, (int) (5.0D + Math.log(power + 1.0D))),
                        0.05D, target.getBbHeight() * 0.2D, 0.05D, 0.025D);
                break;
            }
            if (serverLevel.getBlockState(BlockPos.containing(xnew, ynew, znew)).canOcclude()) {
                break;
            }
        }
    }

    /**
     * 修复震击法术：改用固定步进消除加速穿墙，遇墙或命中目标立即触发爆发并终止。
     */
    public static void handleStrikeCast(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        double power = Math.max(0.1D, handleWandReturnPower(entity));
        Vec3 look = entity.getLookAngle();
        double startX = entity.getX();
        double startY = entity.getY() + entity.getBbHeight() * 0.85D;
        double startZ = entity.getZ();
        int maxSteps = Mth.clamp((int) (10.0D + 5.0D * power), 8, 100);

        for (int step = 1; step <= maxSteps; step++) {
            double dist = step * 0.25D;
            double px = startX + look.x * dist;
            double py = startY + look.y * dist;
            double pz = startZ + look.z * dist;

            boolean impacted = false;
            Vec3 center = new Vec3(px, py, pz);
            List<LivingEntity> hits = serverLevel.getEntitiesOfClass(
                    LivingEntity.class,
                    new AABB(center, center).inflate(0.2D),
                    t -> isValidDamageableTarget(t, entity)
            );
            if (!hits.isEmpty()) {
                hits.sort(Comparator.comparingDouble(t -> t.distanceToSqr(center)));
                hits.get(0).hurt(createDamageSource(serverLevel, ARCANE_DAMAGE, entity), (float) (5.0D * power));
                impacted = true;
            }
            if (!impacted && serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                impacted = true;
            }
            if (impacted) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION, px, py, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                break;
            }
        }
    }

    /**
     * 修复神圣树苗生长：改用原生 ConfiguredFeature 放置替代 performPrefixedCommand("place feature ...")。
     */
    public static void handleSacredSaplingGrow(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        for (int dy = 1; dy <= 6; dy++) {
            if (!serverLevel.isEmptyBlock(pos.above(dy))) {
                return;
            }
        }
        if (serverLevel.getRandom().nextDouble() < 0.475D) {
            return;
        }
        serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        Optional<ConfiguredFeature<?, ?>> featureOpt = serverLevel.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getOptional(SACRED_TREE_FEATURE);
        boolean placed = featureOpt.isPresent()
                && featureOpt.get().place(serverLevel, serverLevel.getChunkSource().getGenerator(), serverLevel.getRandom(), pos);
        if (!placed && serverLevel.isEmptyBlock(pos)) {
            serverLevel.setBlock(pos, IterRpgModBlocks.SACRED_SAPLING.get().defaultBlockState(), 3);
        }
    }

    /**
     * 修复九头蛇特殊法术：对生成的九头蛇水泡实体判空，杜绝刷怪受限时触发空指针崩溃。
     */
    public static void handleHydraSpecialSpell(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        Entity bubble = IterRpgModEntities.HYDRA_BUBBLE.get().spawn(
                serverLevel, BlockPos.containing(x, y + 1.5D, z), MobSpawnType.MOB_SUMMONED);
        if (bubble == null) {
            return;
        }
        Vec3 look = entity.getLookAngle();
        double power = Math.max(0.0D, handleWandReturnPower(entity));
        bubble.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
        bubble.getPersistentData().putDouble("lifetime", 100.0D);
        bubble.getPersistentData().putDouble("power", Math.log(power + 1.0D));
        bubble.setDeltaMovement(new Vec3(look.x / 4.0D, look.y / 4.0D, look.z / 4.0D));
        bubble.setNoGravity(true);
        bubble.getPersistentData().putDouble("speed", 0.25D);
        bubble.getPersistentData().putDouble("xvec", look.x);
        bubble.getPersistentData().putDouble("yvec", look.y);
        bubble.getPersistentData().putDouble("zvec", look.z);
    }
}
