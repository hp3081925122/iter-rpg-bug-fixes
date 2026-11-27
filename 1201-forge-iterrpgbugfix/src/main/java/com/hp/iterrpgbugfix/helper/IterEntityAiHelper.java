package com.hp.iterrpgbugfix.helper;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import io.netty.buffer.Unpooled;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.animal.horse.TraderLlama;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.IterRpgMod;
import net.thirdlife.iterrpg.entity.AuraMobspawnEntity;
import net.thirdlife.iterrpg.entity.CaltropThrownEntity;
import net.thirdlife.iterrpg.entity.DemonspineEntity;
import net.thirdlife.iterrpg.entity.DropletProjectileProjectileEntity;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import net.thirdlife.iterrpg.entity.EarthBoulderEntity;
import net.thirdlife.iterrpg.entity.EchoAftermathEntity;
import net.thirdlife.iterrpg.entity.EmberProjEntity;
import net.thirdlife.iterrpg.entity.FireballProjectileProjectileEntity;
import net.thirdlife.iterrpg.entity.FlameboltEntity;
import net.thirdlife.iterrpg.entity.ForestVinesEntity;
import net.thirdlife.iterrpg.entity.GiantSpiderEntity;
import net.thirdlife.iterrpg.entity.GoblinWarriorEntity;
import net.thirdlife.iterrpg.entity.GrieverEntity;
import net.thirdlife.iterrpg.entity.GrimaceEntity;
import net.thirdlife.iterrpg.entity.GrimhookEntity;
import net.thirdlife.iterrpg.entity.HomingBubbleEntity;
import net.thirdlife.iterrpg.entity.HomingTearEntity;
import net.thirdlife.iterrpg.entity.HomingZapEntity;
import net.thirdlife.iterrpg.entity.InsatiableEntity;
import net.thirdlife.iterrpg.entity.MournstoneEntity;
import net.thirdlife.iterrpg.entity.PeeperEntity;
import net.thirdlife.iterrpg.entity.PrismaulerEntity;
import net.thirdlife.iterrpg.entity.PrismawEntity;
import net.thirdlife.iterrpg.entity.StarWormEntity;
import net.thirdlife.iterrpg.entity.StarWormSegmentEntity;
import net.thirdlife.iterrpg.entity.UnboundSoulEntity;
import net.thirdlife.iterrpg.entity.VoidElementalEntity;
import net.thirdlife.iterrpg.entity.WeeperEntity;
import net.thirdlife.iterrpg.init.IterRpgModAttributes;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import net.thirdlife.iterrpg.init.IterRpgModGameRules;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.init.IterRpgModMobEffects;
import net.thirdlife.iterrpg.init.IterRpgModParticleTypes;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.procedures.AirElementalPoofProcedure;
import net.thirdlife.iterrpg.procedures.AuraSummonFireProcedure;
import net.thirdlife.iterrpg.procedures.AuraSummonHookProcedure;
import net.thirdlife.iterrpg.procedures.AuraSummonMobProcedure;
import net.thirdlife.iterrpg.procedures.AuraSummonTearProcedure;
import net.thirdlife.iterrpg.procedures.DwarfTradeAssignProcedure;
import net.thirdlife.iterrpg.procedures.WaterDamageProcedure;
import net.thirdlife.iterrpg.procedures.WaterElementalDripProcedure;
import net.thirdlife.iterrpg.world.inventory.TradingScreenMenu;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Iter RPG 实体、投射物、自然刷怪与 AI 过程修复中心辅助类。
 * 位于 mixin 包之外，杜绝 Mixin 类内嵌套类、匿名内部类及客户端类硬引用。
 */
public final class IterEntityAiHelper {

    private static final ConcurrentHashMap<Class<?>, Field> OUTER_FIELD_CACHE = new ConcurrentHashMap<>();

    private static final ResourceKey<DamageType> BONUS_DAMAGE_KEY =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iter_rpg", "bonus_damage"));
    private static final ResourceKey<DamageType> ARCANE_DAMAGE_KEY =
            ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("iter_rpg", "arcane_damage"));

    private static final TagKey<EntityType<?>> TAG_MOURNERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "mourners"));
    private static final TagKey<EntityType<?>> TAG_GOBLINS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "goblins"));
    private static final TagKey<EntityType<?>> TAG_AIR_MONSTERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "air_monsters"));
    private static final TagKey<EntityType<?>> TAG_ENTITY_HOVERING =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "entity_hovering"));
    private static final TagKey<EntityType<?>> TAG_FORGE_BOSSES =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bosses"));
    private static final TagKey<EntityType<?>> TAG_SKELETONS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("minecraft", "skeletons"));

    private static final TagKey<Block> TAG_GRAVE_CHILL_BLOCKS =
            BlockTags.create(new ResourceLocation("iter_rpg", "grave_chill_blocks"));
    private static final TagKey<Block> TAG_DIRT =
            BlockTags.create(new ResourceLocation("minecraft", "dirt"));
    private static final TagKey<Block> TAG_ANIMALS_SPAWNABLE =
            BlockTags.create(new ResourceLocation("minecraft", "animals_spawnable_on"));
    private static final TagKey<Block> TAG_SAND =
            BlockTags.create(new ResourceLocation("minecraft", "sand"));

    private static final TagKey<Biome> TAG_IS_OCEAN =
            TagKey.create(Registries.BIOME, new ResourceLocation("minecraft", "is_ocean"));
    private static final TagKey<Biome> TAG_GIANT_SPIDER_BIOMES =
            TagKey.create(Registries.BIOME, new ResourceLocation("forge", "giant_spider_biomes"));
    private static final TagKey<Biome> TAG_INSATIABLE_LAIR =
            TagKey.create(Registries.BIOME, new ResourceLocation("iter_rpg", "insatiable_lair"));

    private static final ResourceLocation BIOME_PLAINS = new ResourceLocation("plains");
    private static final ResourceLocation BIOME_JAGGED_PEAKS = new ResourceLocation("jagged_peaks");
    private static final ResourceLocation BIOME_FROZEN_PEAKS = new ResourceLocation("frozen_peaks");
    private static final ResourceLocation BIOME_STONY_PEAKS = new ResourceLocation("stony_peaks");
    private static final ResourceLocation BIOME_MEADOW = new ResourceLocation("meadow");
    private static final ResourceLocation BIOME_LUSH_CAVES = new ResourceLocation("lush_caves");
    private static final ResourceLocation BIOME_JUNGLE = new ResourceLocation("jungle");
    private static final ResourceLocation BIOME_FOREST = new ResourceLocation("forest");
    private static final ResourceLocation BIOME_WINDSWEPT_GRAVELLY = new ResourceLocation("windswept_gravelly_hills");
    private static final ResourceLocation BIOME_WINDSWEPT_HILLS = new ResourceLocation("windswept_hills");

    private static final UUID DWARF_ARMOR_UUID = UUID.fromString("261349da-5191-33f0-be30-68bcaedf2eeb");
    private static final UUID DWARF_DAMAGE_UUID = UUID.fromString("695d6ae2-cb97-3728-a73a-0248725fd286");
    private static final UUID DWARF_HEALTH_UUID = UUID.fromString("100edde4-7057-3106-a8c9-9b156f3bfa61");

    private IterEntityAiHelper() {
    }

    // ==================== 1. 通用内部安全工具 ====================

    public static Mob getOuterMob(Object innerGoal) {
        if (innerGoal == null) {
            return null;
        }
        try {
            Class<?> cls = innerGoal.getClass();
            Field field = OUTER_FIELD_CACHE.get(cls);
            if (field == null) {
                field = cls.getDeclaredField("this$0");
                field.setAccessible(true);
                OUTER_FIELD_CACHE.put(cls, field);
            }
            Object outer = field.get(innerGoal);
            return outer instanceof Mob mob ? mob : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean hasAliveTarget(Object innerGoal) {
        Mob mob = getOuterMob(innerGoal);
        if (mob == null) {
            return true;
        }
        LivingEntity target = mob.getTarget();
        return target != null && target.isAlive() && !target.isRemoved();
    }

    public static ResourceKey<Level> getDimension(LevelAccessor world) {
        if (world instanceof Level lvl) {
            return lvl.dimension();
        }
        if (world instanceof WorldGenLevel wgl) {
            return wgl.getLevel().dimension();
        }
        return Level.OVERWORLD;
    }

    public static boolean isMobGriefingAllowed(LevelAccessor world) {
        if (!IterBugFixConfig.isMobGriefingProtectionEnabled()) {
            return true;
        }
        return world.getLevelData().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    public static DamageSource makeDamageSource(LevelAccessor world, ResourceKey<DamageType> key, Entity direct, Entity causing) {
        Holder<DamageType> holder = world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
        if (causing != null) {
            return new DamageSource(holder, direct != null ? direct : causing, causing);
        }
        if (direct != null) {
            return new DamageSource(holder, direct);
        }
        return new DamageSource(holder);
    }

    public static Entity resolveProjectileOwner(Entity projectile, Entity explicitShooter) {
        if (explicitShooter != null) {
            return explicitShooter;
        }
        if (projectile instanceof Projectile p && p.getOwner() != null) {
            return p.getOwner();
        }
        if (projectile != null && projectile.level() instanceof ServerLevel sl) {
            CompoundTag tag = projectile.getPersistentData();
            if (tag.hasUUID("iter_owner")) {
                return sl.getEntity(tag.getUUID("iter_owner"));
            }
            String ownerStr = tag.getString("owner");
            if (!ownerStr.isEmpty()) {
                try {
                    return sl.getEntity(UUID.fromString(ownerStr));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return null;
    }

    public static void playServerSound(ServerLevel level, double x, double y, double z, String soundId, SoundSource source, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundId));
        if (sound != null) {
            level.playSound(null, BlockPos.containing(x, y, z), sound, source, volume, pitch);
        }
    }

    public static double safeGetBulletBonus(Entity shooter) {
        if (!(shooter instanceof LivingEntity living)) {
            return 0.0;
        }
        double bulletDmg = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.BULLETDAMAGE.get(), 0.0);
        double rangedDmg = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.RANGEDDAMAGE.get(), 1.0);
        double flatRanged = IterBugFixHelper.safeGetAttributeValue(living, IterRpgModAttributes.FLATRANGEDDAMAGE.get(), 0.0);
        return bulletDmg * rangedDmg + flatRanged / 2.0;
    }

    public static double getWandPower(Entity shooter) {
        if (shooter instanceof Player) {
            double stored = IterBugFixHelper.getPlayerVarsOrDefault(shooter).wandpowerstore;
            return stored > 0.0 ? stored : 1.0;
        }
        return 1.0;
    }

    public static Entity findEntityByUuidString(ServerLevel level, String uuidStr) {
        if (uuidStr == null || uuidStr.isEmpty()) {
            return null;
        }
        try {
            return level.getEntity(UUID.fromString(uuidStr));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static boolean isPlayerOrAllyTarget(Entity candidate) {
        if (!(candidate instanceof LivingEntity) || !candidate.isAlive() || candidate.isRemoved()) {
            return false;
        }
        if (candidate instanceof Player) {
            return IterBugFixHelper.isSurvivalOrAdventure(candidate);
        }
        return candidate.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES);
    }

    private static boolean isValidHostileSpellTarget(Entity target, Entity projectile, Entity owner) {
        if (!(target instanceof LivingEntity living) || !living.isAlive() || living.isRemoved()) {
            return false;
        }
        if (target == projectile || target == owner) {
            return false;
        }
        if (target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
            return false;
        }
        if (target instanceof TamableAnimal tam && tam.isTame()) {
            return false;
        }
        return true;
    }

    // ==================== 2. 刷怪条件与事件代理 ====================

    public static boolean checkEventSpawnCondition(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        String eventName = IterRpgModVariables.MapVariables.get(world).OverworldEvent;
        if (eventName == null || eventName.isEmpty() || getDimension(world) != Level.OVERWORLD) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        // 统一限制怪物刷新光照，避免白天大太阳下异常刷怪
        if (world.getMaxLocalRawBrightness(pos) > 7) {
            return false;
        }
        if ("iterpg.event.end_rift".equals(eventName)) {
            return world.canSeeSkyFromBelowWater(pos) && (!(world instanceof Level lvl) || !lvl.isDay());
        }
        if ("iterpg.event.insect_season".equals(eventName)) {
            return world.getBiome(pos).value().getBaseTemperature() * 100.0F >= 0.0F;
        }
        if ("iterpg.event.grave_chill".equals(eventName)) {
            return world.canSeeSkyFromBelowWater(pos)
                    && world.getBlockState(pos.below()).is(TAG_GRAVE_CHILL_BLOCKS)
                    && world.getBiome(pos).value().getBaseTemperature() * 100.0F <= 0.0F;
        }
        return false;
    }

    public static void runEventSpawnTurn(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null || world == null || world.isClientSide() || entity.isRemoved()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel)) {
            entity.discard();
            return;
        }
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            entity.discard();
            return;
        }
        String eventName = IterRpgModVariables.MapVariables.get(serverLevel).OverworldEvent;
        BlockPos pos = BlockPos.containing(x, y, z);
        RandomSource rand = serverLevel.getRandom();
        try {
            if ("iterpg.event.end_rift".equals(eventName)) {
                if (serverLevel.canSeeSkyFromBelowWater(pos) && !serverLevel.isDay()) {
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.PORTAL_SPARK_PARTICLE.get(),
                            x, y + 1.0, z, 8, 0.25, 1.0, 0.25, 0.0);
                    if (Mth.nextInt(rand, 1, 2) == 2) {
                        EntityType.ENDERMITE.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else {
                        EntityType.ENDERMAN.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    }
                }
            } else if ("iterpg.event.insect_season".equals(eventName)) {
                Holder<Biome> biome = serverLevel.getBiome(pos);
                boolean coldPeak = biome.is(BIOME_FROZEN_PEAKS)
                        || biome.is(BIOME_WINDSWEPT_GRAVELLY)
                        || biome.is(BIOME_WINDSWEPT_HILLS)
                        || biome.is(BIOME_STONY_PEAKS)
                        || biome.is(BIOME_JAGGED_PEAKS);
                if (coldPeak) {
                    EntityType.SILVERFISH.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                } else if (y <= 48.0) {
                    int decide = Mth.nextInt(rand, 1, 7);
                    if (decide == 7) {
                        if (serverLevel.getEntitiesOfClass(GiantSpiderEntity.class, AABB.ofSize(new Vec3(x, y, z), 96.0, 96.0, 96.0)).isEmpty()) {
                            IterRpgModEntities.GIANT_SPIDER.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                        }
                    } else if (decide < 3) {
                        EntityType.CAVE_SPIDER.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else if (decide > 3 && decide < 5) {
                        EntityType.SPIDER.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else {
                        for (int i = 0; i < 2; i++) {
                            IterRpgModEntities.SPIDERLING.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                        }
                    }
                } else {
                    int decide = Mth.nextInt(rand, 1, 10);
                    if (decide == 10) {
                        if (serverLevel.getEntitiesOfClass(GiantSpiderEntity.class, AABB.ofSize(new Vec3(x, y, z), 96.0, 96.0, 96.0)).isEmpty()) {
                            IterRpgModEntities.GIANT_SPIDER.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                        } else {
                            EntityType.CAVE_SPIDER.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                        }
                    } else if (decide == 9) {
                        for (int i = 0; i < 2; i++) {
                            IterRpgModEntities.SPIDERLING.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                        }
                    } else if (decide == 7 || decide == 8) {
                        EntityType.BEE.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else {
                        EntityType.SPIDER.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    }
                }
                serverLevel.sendParticles(ParticleTypes.CRIT, x, y + 1.0, z, 8, 0.25, 0.5, 0.25, 0.0);
            } else if ("iterpg.event.grave_chill".equals(eventName)) {
                // 补齐缺失的 grave_chill 分支：在寒冷墓寒事件期间刷出亡灵/哀悼系敌怪
                if (!serverLevel.isDay()) {
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 1.0, z, 8, 0.25, 0.75, 0.25, 0.01);
                    int decide = Mth.nextInt(rand, 1, 6);
                    if (decide == 6) {
                        IterRpgModEntities.WEEPER.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else if (decide == 5) {
                        IterRpgModEntities.UNBOUND_SOUL.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else if (decide >= 3) {
                        EntityType.STRAY.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    } else {
                        EntityType.SKELETON.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    }
                }
            }
        } finally {
            // 强制兜底销毁代理实体，杜绝永久滞留占满全服刷怪上限
            if (!entity.isRemoved()) {
                entity.discard();
            }
        }
    }

    public static boolean checkElementalsSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (!IterRpgModVariables.MapVariables.get(world).config_elementals) {
            return false;
        }
        Vec3 center = new Vec3(x, y, z);
        // 先检查近距 16 格并立即短路，避免无谓的远距扫描
        List<Mob> nearMobs = world.getEntitiesOfClass(Mob.class, new AABB(center, center).inflate(16.0),
                m -> m.getType().is(IterBugFixHelper.ELEMENTALS));
        if (!nearMobs.isEmpty()) {
            return false;
        }
        // 将原 250^3 全实体排序收敛为 96 格定向 Mob.class 计数
        List<Mob> totalMobs = world.getEntitiesOfClass(Mob.class, new AABB(center, center).inflate(96.0),
                m -> m.getType().is(IterBugFixHelper.ELEMENTALS));
        return totalMobs.size() < 2;
    }

    public static boolean checkVoidElementalSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (getDimension(world) != Level.END) {
            return false;
        }
        if (!IterRpgModVariables.MapVariables.get(world).unlocked_void) {
            return false;
        }
        if (Math.abs(x) + Math.abs(z) <= 1250.0) {
            return false;
        }
        if (!checkElementalsSpawn(world, x, y, z)) {
            return false;
        }
        Vec3 center = new Vec3(x, y, z);
        List<VoidElementalEntity> existing = world.getEntitiesOfClass(
                VoidElementalEntity.class, new AABB(center, center).inflate(96.0));
        return existing.size() <= 1;
    }

    public static boolean checkAirElementalSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (y < 150.0 || !IterRpgModVariables.MapVariables.get(world).unlocked_air) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!world.canSeeSkyFromBelowWater(pos)) {
            return false;
        }
        Holder<Biome> biome = world.getBiome(pos);
        boolean validBiome = biome.is(BIOME_PLAINS)
                || biome.is(BIOME_JAGGED_PEAKS)
                || biome.is(BIOME_FROZEN_PEAKS)
                || biome.is(BIOME_STONY_PEAKS)
                || biome.is(BIOME_MEADOW);
        return validBiome && checkElementalsSpawn(world, x, y, z);
    }

    public static boolean checkEarthElementalSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (y > 60.0 || !IterRpgModVariables.MapVariables.get(world).unlocked_earth) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        Holder<Biome> biome = world.getBiome(pos);
        boolean validBiome = biome.is(BIOME_LUSH_CAVES) || biome.is(BIOME_JUNGLE) || biome.is(BIOME_FOREST);
        return validBiome && checkElementalsSpawn(world, x, y, z);
    }

    public static boolean checkFireElementalSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (!IterRpgModVariables.MapVariables.get(world).unlocked_fire) {
            return false;
        }
        return checkElementalsSpawn(world, x, y, z);
    }

    public static boolean checkWaterElementalSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (!IterRpgModVariables.MapVariables.get(world).unlocked_water || getDimension(world) != Level.OVERWORLD) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (!world.canSeeSkyFromBelowWater(pos)) {
            return false;
        }
        boolean oceanOk = world.getBiome(pos).is(TAG_IS_OCEAN);
        boolean rainOk = false;
        if (!oceanOk && world.getLevelData().isRaining() && world.getRandom().nextFloat() >= 0.75F) {
            rainOk = Blocks.GRASS.defaultBlockState().canSurvive(world, pos)
                    || Blocks.SEAGRASS.defaultBlockState().canSurvive(world, pos)
                    || Blocks.SUGAR_CANE.defaultBlockState().canSurvive(world, pos)
                    || Blocks.CACTUS.defaultBlockState().canSurvive(world, pos);
        }
        return (oceanOk || rainOk) && checkElementalsSpawn(world, x, y, z);
    }

    public static boolean checkGiantSpiderSpawn(LevelAccessor world, double x, double y, double z) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        if (!IterRpgModVariables.MapVariables.get(world).config_giant_spiders || getDimension(world) != Level.OVERWORLD) {
            return false;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (world.getMaxLocalRawBrightness(pos) > 2) {
            return false;
        }
        if (y > 32.0 && !world.getBiome(pos).is(TAG_GIANT_SPIDER_BIOMES)) {
            return false;
        }
        return world.getEntitiesOfClass(GiantSpiderEntity.class, AABB.ofSize(new Vec3(x, y, z), 50.0, 50.0, 50.0)).isEmpty();
    }

    public static boolean checkPrismaulerSpawn(LevelAccessor world, double x, double y, double z) {
        return checkClusteredMobSpawn(world, x, y, z, PrismaulerEntity.class);
    }

    public static boolean checkPrismawSpawn(LevelAccessor world, double x, double y, double z) {
        return checkClusteredMobSpawn(world, x, y, z, PrismawEntity.class);
    }

    private static <T extends Entity> boolean checkClusteredMobSpawn(LevelAccessor world, double x, double y, double z, Class<T> cls) {
        if (world == null || world.getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        Vec3 center = new Vec3(x, y, z);
        List<T> list = world.getEntitiesOfClass(cls, new AABB(center, center).inflate(17.5));
        if (list.size() >= 8) {
            return false;
        }
        int near = 0;
        for (T e : list) {
            if (e.distanceToSqr(center) <= 64.0) {
                near++;
                if (near >= 3) {
                    return false;
                }
            }
        }
        return true;
    }

    // ==================== 3. Prismaw 激光哨兵与追踪/特殊投射物 ====================

    public static void runOrbSentinelAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        boolean hasValidTarget = target != null && target.isAlive()
                && entity.distanceToSqr(target) <= 256.0
                && entity instanceof LivingEntity selfLiving
                && selfLiving.hasLineOfSight(target);

        double recharge = tag.getDouble("recharge");
        if (hasValidTarget) {
            recharge += 1.5;
        }
        if (recharge > 0.0) {
            recharge = Math.max(0.0, recharge - 0.5);
        }
        tag.putDouble("recharge", recharge);

        if (recharge >= 10.0) {
            double spread = 5.0 / recharge;
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    entity.getX(), entity.getY() + 1.1, entity.getZ(), 1, spread, spread, spread, 0.025);
        }

        // 用布尔锁替代 recharge == 20.0 严格相等，防止半整数跳点导致激光指向原点 (0,0,0)
        boolean locked = tag.getBoolean("iter_locked");
        if (recharge < 20.0) {
            if (locked) {
                tag.putBoolean("iter_locked", false);
            }
        } else if (!locked && target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0) {
            tag.putBoolean("iter_locked", true);
            tag.putDouble("xstart", entity.getX());
            tag.putDouble("ystart", entity.getY() + 1.1);
            tag.putDouble("zstart", entity.getZ());
            tag.putDouble("xfinish", target.getX());
            tag.putDouble("yfinish", target.getY() + target.getBbHeight() / 2.0);
            tag.putDouble("zfinish", target.getZ());
        } else if (locked && recharge <= 35.0 && target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0) {
            double xf = tag.getDouble("xfinish");
            double yf = tag.getDouble("yfinish");
            double zf = tag.getDouble("zfinish");
            tag.putDouble("xfinish", xf + (target.getX() - xf) / 10.0);
            tag.putDouble("yfinish", yf + (target.getY() + target.getBbHeight() / 2.0 - yf) / 10.0);
            tag.putDouble("zfinish", zf + (target.getZ() - zf) / 10.0);
        }

        if (recharge >= 20.0 && tag.getBoolean("iter_locked")) {
            double spread = 5.0 / recharge;
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    tag.getDouble("xfinish"), tag.getDouble("yfinish"), tag.getDouble("zfinish"),
                    1, spread, spread, spread, 0.025);
        }

        if (recharge >= Mth.nextInt(serverLevel.getRandom(), 40, 50)) {
            tag.putDouble("recharge", 0.0);
            boolean wasLocked = tag.getBoolean("iter_locked");
            tag.putBoolean("iter_locked", false);
            if (!wasLocked) {
                return;
            }
            double startX = entity.getX();
            double startY = entity.getY() + 1.1;
            double startZ = entity.getZ();
            double finishX = tag.getDouble("xfinish");
            double finishY = tag.getDouble("yfinish");
            double finishZ = tag.getDouble("zfinish");

            double dx = finishX - startX;
            double dy = finishY - startY;
            double dz = finishZ - startZ;
            double totalDist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (totalDist < 1.0E-4) {
                return;
            }
            double sx = dx / totalDist;
            double sy = dy / totalDist;
            double sz = dz / totalDist;
            // 封顶射程 <= 32 格（最多 160 步），撞墙或命中立即中断，根除主线程冻结
            double maxRange = Math.min(totalDist + 5.0, 32.0);
            int maxSteps = Math.min(160, (int) Math.ceil(maxRange / 0.2));

            double distance = 0.0;
            boolean hit = false;
            for (int i = 0; i < maxSteps; i++) {
                distance += 0.2;
                double px = startX + sx * distance;
                double py = startY + sy * distance;
                double pz = startZ + sz * distance;
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_PARTICLE.get(),
                        px, py, pz, 1, 0.0, 0.0, 0.0, 0.0);

                if (serverLevel.getBlockState(BlockPos.containing(px, py, pz)).canOcclude()) {
                    hit = true;
                    break;
                }
                Vec3 stepCenter = new Vec3(px, py, pz);
                List<LivingEntity> stepHits = serverLevel.getEntitiesOfClass(LivingEntity.class,
                        new AABB(stepCenter, stepCenter).inflate(0.15),
                        e -> e != entity && e.isAlive()
                                && !e.getType().is(IterBugFixHelper.ELEMENTALS)
                                && !e.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE));
                if (!stepHits.isEmpty()) {
                    hit = true;
                    break;
                }
            }

            if (hit) {
                double hx = startX + sx * distance;
                double hy = startY + sy * distance;
                double hz = startZ + sz * distance;
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_PARTICLE.get(),
                        hx, hy, hz, 12, 0.0, 0.0, 0.0, 0.05);
                Vec3 hitCenter = new Vec3(hx, hy, hz);
                DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, entity);
                for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class,
                        new AABB(hitCenter, hitCenter).inflate(0.5),
                        e -> e != entity && e.isAlive()
                                && !e.getType().is(IterBugFixHelper.ELEMENTALS)
                                && !e.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE))) {
                    victim.hurt(ds, 8.0F);
                }
            }
        }
    }

    public static void runZapHoming(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (proj == null) {
            return;
        }
        proj.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        CompoundTag tag = proj.getPersistentData();
        double maxLife = 80.0;
        double life = tag.getDouble("lifetime");
        if (life > maxLife) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                    x, y - 0.15, z, 8, 0.25, 0.25, 0.25, 0.05);
            proj.discard();
            return;
        }
        tag.putDouble("lifetime", life + 1.0);
        applyHomingVelocity(serverLevel, x, y, z, proj, 15.0, 0.1, 0.75);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(),
                x, y, z, 2, 0.05, 0.05, 0.05, 0.0);
    }

    public static void runHomingTearTick(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (proj == null) {
            return;
        }
        proj.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        CompoundTag tag = proj.getPersistentData();
        double maxLife = 80.0;
        double life = tag.getDouble("lifetime");
        if (life > maxLife) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WEEPER_TEAR_PARTICLE.get(),
                    x, y - 0.15, z, 8, 0.0, 0.0, 0.0, 0.05);
            proj.discard();
            return;
        }
        tag.putDouble("lifetime", life + 1.0);
        double turn = 0.1 * Math.max(0.0, (maxLife - life) / maxLife);
        applyHomingVelocity(serverLevel, x, y, z, proj, 15.0, turn, 0.6);
        serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
    }

    private static void applyHomingVelocity(ServerLevel level, double x, double y, double z, Entity proj,
                                            double halfRange, double turn, double speed) {
        Vec3 vel = proj.getDeltaMovement();
        double xvel = vel.x;
        double yvel = vel.y;
        double zvel = vel.z;
        Vec3 center = new Vec3(x, y, z);

        LivingEntity best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (LivingEntity cand : level.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(halfRange))) {
            if (!cand.isAlive() || cand.isRemoved()) {
                continue;
            }
            boolean match = (cand instanceof Player && IterBugFixHelper.isSurvivalOrAdventure(cand))
                    || cand instanceof Villager
                    || cand.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES);
            if (!match) {
                continue;
            }
            double dSq = cand.distanceToSqr(center);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                best = cand;
            }
        }

        if (best != null) {
            double xdir = best.getX() - proj.getX();
            double ydir = best.getY() + best.getBbHeight() / 2.0 - proj.getY();
            double zdir = best.getZ() - proj.getZ();
            double dirSum = Math.abs(xdir) + Math.abs(ydir) + Math.abs(zdir);
            if (dirSum > 1.0E-6) {
                xvel += (xdir / dirSum) * turn;
                yvel += (ydir / dirSum) * turn;
                zvel += (zdir / dirSum) * turn;
            }
        }

        double velSum = Math.abs(xvel) + Math.abs(yvel) + Math.abs(zvel);
        if (velSum > 1.0E-6) {
            proj.setDeltaMovement(new Vec3(xvel / velSum * speed, yvel / velSum * speed, zvel / velSum * speed));
        }
    }

    public static void runSeekingChargeTick(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (proj == null) {
            return;
        }
        proj.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SEEKING_CHARGE_TRAIL.get(),
                x, y + 0.025, z, 1, 0.0, 0.0, 0.0, 0.0);

        CompoundTag tag = proj.getPersistentData();
        int cap = Math.min(160, IterBugFixConfig.getProjectileMaxLifetimeTicks());
        double life = tag.getDouble("lifetime");
        if (life >= cap) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SEEKING_CHARGE_TRAIL.get(),
                    x, y, z, 8, 0.0, 0.0, 0.0, 0.025);
            proj.discard();
            return;
        }
        tag.putDouble("lifetime", life + 1.0);

        Entity owner = resolveProjectileOwner(proj, null);
        Vec3 center = new Vec3(x, y, z);
        double halfRange = 20.0;
        LivingEntity bestGlowing = null;
        double bestGlowingDist = halfRange * 2.0;
        LivingEntity bestHostile = null;
        double bestHostileDist = halfRange * 2.0;

        for (LivingEntity cand : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(halfRange))) {
            if (!cand.isAlive() || cand.isRemoved() || cand == owner
                    || cand.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                continue;
            }
            double dist = proj.distanceTo(cand);
            if (cand.hasEffect(MobEffects.GLOWING)) {
                if (dist < bestGlowingDist && cand.hasLineOfSight(proj)) {
                    bestGlowingDist = dist;
                    bestGlowing = cand;
                }
            } else if (bestGlowing == null
                    && (cand instanceof Monster || cand.getType().is(TAG_AIR_MONSTERS))
                    && !cand.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)
                    && dist < bestHostileDist
                    && cand.hasLineOfSight(proj)) {
                bestHostileDist = dist;
                bestHostile = cand;
            }
        }

        LivingEntity target = bestGlowing != null ? bestGlowing : bestHostile;
        double targetDist = bestGlowing != null ? bestGlowingDist : bestHostileDist;
        double turn = 0.5;
        if (target != null && targetDist <= 5.0) {
            turn *= 1.0 + (5.0 - targetDist) / 5.0;
        }

        Vec3 vel = proj.getDeltaMovement();
        double xvel = vel.x;
        double yvel = vel.y;
        double zvel = vel.z;
        if (target != null) {
            double xdir = target.getX() - proj.getX();
            double ydir = target.getY() + target.getBbHeight() / 2.0 - proj.getY();
            double zdir = target.getZ() - proj.getZ();
            double dirSum = Math.abs(xdir) + Math.abs(ydir) + Math.abs(zdir);
            if (dirSum > 1.0E-6) {
                xvel += (xdir / dirSum) * turn;
                yvel += (ydir / dirSum) * turn;
                zvel += (zdir / dirSum) * turn;
            }
        }

        double velSum = Math.abs(xvel) + Math.abs(yvel) + Math.abs(zvel);
        if (velSum > 1.0E-6) {
            double speed = 1.5;
            proj.setDeltaMovement(new Vec3(xvel / velSum * speed, yvel / velSum * speed, zvel / velSum * speed));
        }
    }

    public static void runHydrabubbleTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        entity.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel) || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double lifetime = tag.getDouble("lifetime");
        if (lifetime <= 1.0E-4) {
            lifetime = 40.0;
            tag.putDouble("lifetime", lifetime);
        }
        double time = tag.getDouble("time") + 1.0;
        tag.putDouble("time", time);

        double speed = tag.getDouble("speed");
        double factor = Math.max(0.0, 1.0 - time / lifetime);
        entity.setDeltaMovement(new Vec3(
                tag.getDouble("xvec") * speed * factor,
                tag.getDouble("yvec") * speed * factor,
                tag.getDouble("zvec") * speed * factor
        ));

        serverLevel.sendParticles(ParticleTypes.FALLING_WATER, x, y, z, 1, 0.25, 0.25, 0.25, 0.0);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WATER_SIGIL.get(), x, y, z, 1, 0.25, 0.25, 0.25, 0.0);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_DROPLET.get(), x, y, z, 1, 0.25, 0.25, 0.25, 0.0);
        serverLevel.sendParticles(ParticleTypes.BUBBLE, x, y, z, 1, 0.25, 0.25, 0.25, 0.0);

        double power = tag.getDouble("power");
        if (power <= 0.0) {
            power = 1.0;
        }
        Entity owner = findEntityByUuidString(serverLevel, tag.getString("owner"));
        RandomSource rand = serverLevel.getRandom();

        if (time >= lifetime / 2.0) {
            spawnHomingBubble(serverLevel, owner, x, y, z, (float) (2.5 * power), 0.5F, rand);
        }

        if (entity instanceof LivingEntity lv && lv.getHealth() < lv.getMaxHealth()) {
            entity.discard();
            return;
        }

        if (time >= lifetime) {
            serverLevel.explode(null, x, y, z, 0.1F, Level.ExplosionInteraction.NONE);
            int burstCount = (int) Math.min(40L, Math.max(1L, Math.round(25.0 * power)));
            for (int i = 0; i < burstCount; i++) {
                spawnHomingBubble(serverLevel, owner, x, y, z, (float) (5.0 * power), 1.0F, rand);
            }
            entity.discard();
        }
    }

    private static void spawnHomingBubble(ServerLevel level, Entity owner, double x, double y, double z,
                                          float damage, float speed, RandomSource rand) {
        HomingBubbleEntity bubble = new HomingBubbleEntity(IterRpgModEntities.HOMING_BUBBLE.get(), level);
        if (owner != null) {
            bubble.setOwner(owner);
        }
        bubble.setBaseDamage(damage);
        bubble.setKnockback(0);
        bubble.setSilent(true);
        bubble.setPos(x, y, z);
        bubble.shoot(Mth.nextDouble(rand, -1.0, 1.0), Mth.nextDouble(rand, -1.0, 1.0), Mth.nextDouble(rand, -1.0, 1.0), speed, 0.0F);
        level.addFreshEntity(bubble);
    }

    public static void runDropletHitBlock(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockPos above = pos.above();
        Block aboveBlock = serverLevel.getBlockState(above).getBlock();
        if (aboveBlock == Blocks.FIRE || aboveBlock == Blocks.SOUL_FIRE) {
            serverLevel.setBlock(above, Blocks.AIR.defaultBlockState(), 3);
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x + 0.5, y + 1.0, z + 0.5, 8, 0.25, 0.25, 0.25, 0.15);
        }

        serverLevel.sendParticles(ParticleTypes.SPLASH, x + 0.5, y + 1.0, z + 0.5, 8, 0.25, 0.25, 0.25, 0.15);
        serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, x + 0.5, y + 1.0, z + 0.5, 4, 0.25, 0.25, 0.25, 0.15);

        RandomSource rand = serverLevel.getRandom();
        playServerSound(serverLevel, x, y, z, "entity.generic.splash", SoundSource.NEUTRAL, 0.25F, (float) Mth.nextDouble(rand, 2.0, 5.0));

        // 限制同区域滴落分裂密度，杜绝 50% 链式递归爆炸分裂塞爆 workQueue
        if (serverLevel.getBlockState(pos).canOcclude()
                && serverLevel.isEmptyBlock(pos.below())
                && Mth.nextInt(rand, 1, 2) == 2
                && serverLevel.getEntitiesOfClass(DropletProjectileProjectileEntity.class, new AABB(pos).inflate(2.5)).size() < 4) {
            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, x + 0.5, y, z + 0.5, 4, 0.25, 0.25, 0.25, 0.15);
            serverLevel.sendParticles(ParticleTypes.RAIN, x + 0.5, y, z + 0.5, 4, 0.25, 0.25, 0.25, 0.15);
            int delay = Mth.nextInt(rand, 10, 100);
            IterRpgMod.queueServerWork(delay, () -> {
                if (!serverLevel.isLoaded(pos) || !serverLevel.getBlockState(pos).canOcclude() || !serverLevel.isEmptyBlock(pos.below())) {
                    return;
                }
                if (serverLevel.getEntitiesOfClass(DropletProjectileProjectileEntity.class, new AABB(pos).inflate(2.5)).size() >= 6) {
                    return;
                }
                serverLevel.sendParticles(ParticleTypes.RAIN, x + 0.5, y, z + 0.5, 4, 0.25, 0.25, 0.25, 0.15);
                DropletProjectileProjectileEntity drop = new DropletProjectileProjectileEntity(
                        IterRpgModEntities.DROPLET_PROJECTILE_PROJECTILE.get(), serverLevel);
                drop.setBaseDamage(5.0);
                drop.setKnockback(1);
                drop.setSilent(true);
                drop.setPierceLevel((byte) 1);
                RandomSource r = serverLevel.getRandom();
                drop.setPos(x + Mth.nextDouble(r, -1.0, 2.0), y - 0.25, z + Mth.nextDouble(r, -1.0, 2.0));
                drop.shoot(0.0, -1.0, 0.0, 0.0F, 5.0F);
                serverLevel.addFreshEntity(drop);
            });
        }
    }

    public static void runEchoArrowHit(LevelAccessor world, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        playServerSound(serverLevel, proj.getX(), proj.getY(), proj.getZ(), "block.sculk_catalyst.break", SoundSource.NEUTRAL, 1.0F, 1.15F);

        CompoundTag tag = proj.getPersistentData();
        if (tag.getDouble("spent") != 0.0) {
            return;
        }
        // 立刻置 spent = 1.0，杜绝反复触发延迟生成回声余波
        tag.putDouble("spent", 1.0);
        playServerSound(serverLevel, proj.getX(), proj.getY(), proj.getZ(), "entity.warden.sonic_charge", SoundSource.NEUTRAL, 0.5F, 1.15F);

        double xpos = tag.contains("xpos") ? tag.getDouble("xpos") : proj.getX();
        double ypos = tag.contains("ypos") ? tag.getDouble("ypos") : proj.getY();
        double zpos = tag.contains("zpos") ? tag.getDouble("zpos") : proj.getZ();
        double xvel = tag.getDouble("xvel");
        double yvel = tag.getDouble("yvel");
        double zvel = tag.getDouble("zvel");
        float speed = (float) tag.getDouble("speed");
        Entity owner = resolveProjectileOwner(proj, null);
        UUID ownerUuid = owner != null ? owner.getUUID() : null;

        IterRpgMod.queueServerWork(20, () -> spawnEchoAftermath(serverLevel, ownerUuid, xpos, ypos, zpos, xvel, yvel, zvel, speed));
    }

    public static void runEchoArrowTick(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.SCULK_CHARGE_POP, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
        CompoundTag tag = proj.getPersistentData();
        double life = tag.getDouble("lifetime");
        if (life == 0.0) {
            Vec3 vel = proj.getDeltaMovement();
            tag.putDouble("speed", vel.length());
            tag.putDouble("xvel", vel.x);
            tag.putDouble("yvel", vel.y);
            tag.putDouble("zvel", vel.z);
            tag.putDouble("xpos", x);
            tag.putDouble("ypos", y);
            tag.putDouble("zpos", z);
        }
        if (life >= 35.0 && tag.getDouble("spent") == 0.0) {
            tag.putDouble("spent", 1.0);
            playServerSound(serverLevel, proj.getX(), proj.getY(), proj.getZ(), "entity.warden.sonic_charge", SoundSource.NEUTRAL, 0.5F, 1.15F);
            Entity owner = resolveProjectileOwner(proj, null);
            UUID ownerUuid = owner != null ? owner.getUUID() : null;
            spawnEchoAftermath(serverLevel, ownerUuid,
                    tag.getDouble("xpos"), tag.getDouble("ypos"), tag.getDouble("zpos"),
                    tag.getDouble("xvel"), tag.getDouble("yvel"), tag.getDouble("zvel"),
                    (float) tag.getDouble("speed"));
        }
        tag.putDouble("lifetime", life + 1.0);
    }

    private static void spawnEchoAftermath(ServerLevel serverLevel, UUID ownerUuid,
                                           double xpos, double ypos, double zpos,
                                           double xvel, double yvel, double zvel, float speed) {
        if (!serverLevel.isLoaded(BlockPos.containing(xpos, ypos, zpos))) {
            return;
        }
        EchoAftermathEntity echo = new EchoAftermathEntity(IterRpgModEntities.ECHO_AFTERMATH.get(), serverLevel);
        if (ownerUuid != null) {
            Entity owner = serverLevel.getEntity(ownerUuid);
            if (owner != null) {
                echo.setOwner(owner);
            }
            echo.getPersistentData().putUUID("iter_owner", ownerUuid);
        }
        echo.setBaseDamage(4.0);
        echo.setKnockback(0);
        echo.setSilent(true);
        echo.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        echo.setPos(xpos, ypos, zpos);
        if (Math.abs(xvel) + Math.abs(yvel) + Math.abs(zvel) > 1.0E-6 && speed > 1.0E-4F) {
            echo.shoot(xvel, yvel, zvel, speed, 0.0F);
        }
        serverLevel.addFreshEntity(echo);
        serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, xpos, ypos, zpos, 6, 0.0, 0.0, 0.0, 0.025);
    }

    public static void runEchoAftermathHit(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        playServerSound(serverLevel, proj.getX(), proj.getY(), proj.getZ(), "entity.warden.sonic_boom", SoundSource.NEUTRAL, 0.75F, 1.0F);
        serverLevel.sendParticles(ParticleTypes.SCULK_CHARGE_POP, proj.getX(), proj.getY(), proj.getZ(), 32, 0.0, 0.0, 0.0, 0.25);
        serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, proj.getX(), proj.getY(), proj.getZ(), 16, 2.0, 2.0, 2.0, 0.0);

        Entity owner = resolveProjectileOwner(proj, null);
        Vec3 center = new Vec3(x, y, z);
        DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, proj, owner);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(5.0))) {
            if (!isValidHostileSpellTarget(target, proj, owner)) {
                continue;
            }
            float dmg = Math.max(1.0F, 8.0F - proj.distanceTo(target));
            target.hurt(ds, dmg);
        }
        proj.discard();
    }

    public static void runMagmanumBulletHit(LevelAccessor world, double x, double y, double z, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        if (target != null && target != owner) {
            double bonus = safeGetBulletBonus(owner);
            float directDamage = Math.max(1.0F, (float) (6.0 + bonus - 1.0));
            if (owner instanceof Player) {
                owner.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                    vars.experience_dex += directDamage;
                    vars.syncPlayerVariables(owner);
                });
            }
            DamageSource ds = makeDamageSource(serverLevel, BONUS_DAMAGE_KEY, proj, owner);
            target.hurt(ds, directDamage);
            target.setSecondsOnFire(4 + target.getRemainingFireTicks() / 20);

            // 修正原版 entityiterator == entity 写反导致的 AOE 失效
            Vec3 center = new Vec3(x, y, z);
            for (LivingEntity splash : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(1.25))) {
                if (splash == target || !isValidHostileSpellTarget(splash, proj, owner)) {
                    continue;
                }
                splash.hurt(ds, 2.0F);
                splash.setSecondsOnFire(2 + splash.getRemainingFireTicks() / 20);
            }
            // 使用 ExplosionInteraction.NONE 防止无视 mobGriefing 炸毁地形
            serverLevel.explode(owner, target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ(),
                    0.1F, Level.ExplosionInteraction.NONE);
        }
        proj.discard();
    }

    public static void runBubbleProjectileHome(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (proj == null) {
            return;
        }
        proj.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        CompoundTag tag = proj.getPersistentData();
        double life = tag.getDouble("lifetime");
        if (life > 100.0) {
            serverLevel.sendParticles(ParticleTypes.SPLASH, x, y + 0.15, z, 8, 0.05, 0.05, 0.05, 0.0);
            proj.discard();
            return;
        }
        tag.putDouble("lifetime", life + 1.0);

        Vec3 vel = proj.getDeltaMovement();
        double xvel = vel.x;
        double yvel = vel.y;
        double zvel = vel.z;
        if (life < 20.0) {
            proj.setDeltaMovement(new Vec3(xvel * 0.9, yvel * 0.9, zvel * 0.9));
            return;
        }
        if (life < 40.0) {
            Vec3 center = new Vec3(x, y, z);
            Monster best = null;
            double bestDistSq = Double.MAX_VALUE;
            for (Monster m : serverLevel.getEntitiesOfClass(Monster.class, new AABB(center, center).inflate(24.0))) {
                if (!m.isAlive() || m.isRemoved()
                        || m.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)
                        || m.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                double dSq = m.distanceToSqr(center);
                if (dSq < bestDistSq && m.hasLineOfSight(proj)) {
                    bestDistSq = dSq;
                    best = m;
                }
            }
            if (best != null) {
                double xdir = best.getX() - proj.getX();
                double ydir = best.getY() + best.getBbHeight() / 2.0 - proj.getY();
                double zdir = best.getZ() - proj.getZ();
                double sum = Math.abs(xdir) + Math.abs(ydir) + Math.abs(zdir);
                if (sum > 1.0E-6) {
                    double turn = 0.075;
                    xvel += xdir / sum * turn;
                    yvel += ydir / sum * turn;
                    zvel += zdir / sum * turn;
                    proj.setDeltaMovement(new Vec3(xvel, yvel, zvel));
                }
            }
        }
    }

    public static void runHellblazeBoltTick(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (proj == null) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.0, 0.0, 0.0, 0.025);
        serverLevel.sendParticles(ParticleTypes.FLAME, x, y, z, 1, 0.0, 0.0, 0.0, 0.025);
        CompoundTag tag = proj.getPersistentData();
        double life = tag.getDouble("lifetime");
        if (life >= IterBugFixConfig.getProjectileMaxLifetimeTicks()) {
            proj.discard();
            return;
        }
        proj.setNoGravity(life < 100.0);
        tag.putDouble("lifetime", life + 1.0);
    }

    public static void runHellblazeBoltHit(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.LAVA, proj.getX(), proj.getY(), proj.getZ(), 16, 0.0, 0.0, 0.0, 0.0);
        serverLevel.explode(null, proj.getX(), proj.getY(), proj.getZ(), 0.0F, Level.ExplosionInteraction.NONE);

        Entity owner = resolveProjectileOwner(proj, null);
        DamageSource ds = makeDamageSource(serverLevel, DamageTypes.ON_FIRE, proj, owner);
        Vec3 center = new Vec3(x, y, z);
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(2.0))) {
            if (!isValidHostileSpellTarget(victim, proj, owner)) {
                continue;
            }
            float dist = proj.distanceTo(victim);
            float dmg = Math.max(1.0F, (8.0F - dist) * 0.5F);
            victim.hurt(ds, dmg);
            victim.setSecondsOnFire(Math.max(1, (int) (8.0F - dist)));
        }
        proj.discard();
    }

    // ==================== 4. 子弹与法术命中过程 ====================

    public static void runStandardBulletHit(LevelAccessor world, Entity target, Entity proj, Entity shooter,
                                            double baseDamage, boolean isSeedBullet) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        if (target != null && target != owner) {
            double bonus = safeGetBulletBonus(owner);
            double raw = isSeedBullet ? (baseDamage + bonus / 8.0) : (baseDamage + bonus - 1.0);
            // 防止 SeedBullet 低加成时算出负伤害
            float damage = Math.max(isSeedBullet ? 0.5F : 1.0F, (float) raw);
            if (owner instanceof Player) {
                double expGain = isSeedBullet ? (baseDamage + bonus / 8.0) : raw;
                owner.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                    vars.experience_dex += Math.max(0.5, expGain);
                    vars.syncPlayerVariables(owner);
                });
            }
            target.hurt(makeDamageSource(serverLevel, BONUS_DAMAGE_KEY, proj, owner), damage);
        }
        proj.discard();
    }

    public static void runArcaneBlastHit(LevelAccessor world, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(), px, py, pz, 16, 0.0, 0.0, 0.0, 0.25);
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, px, py, pz, 1, 0.0, 0.0, 0.0, 0.0);

        // 单次扫描按实际距离衰减，替代原版 4 轮无敌帧吞伤并防止负伤害
        Vec3 center = new Vec3(px, py, pz);
        DamageSource ds = makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(3.5))) {
            if (!isValidHostileSpellTarget(target, proj, owner)) {
                continue;
            }
            double dist = Math.min(3.5, Math.sqrt(target.distanceToSqr(center)));
            float dmg = Math.max(0.5F, (float) ((5.0 * power - (1.0 + dist * 0.85)) / 5.0));
            target.hurt(ds, dmg);
        }
        proj.discard();
    }

    public static void runArcaneBlastHitBlock(LevelAccessor world, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(), px, py, pz, 16, 0.75, 0.75, 0.75, 0.1);
        runArcaneBlastHit(serverLevel, proj, null);
    }

    public static void runArcaneParticleHit(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ARCANE_PARTICLE.get(),
                proj.getX(), proj.getY() + 0.1, proj.getZ(), 8, 0.0, 0.0, 0.0, 0.1);
        if (target != null && target != owner) {
            target.hurt(makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner), Math.max(0.5F, (float) (2.0 * power)));
        }
        proj.discard();
    }

    public static void runFlameboltHit(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        if (target != null && target != owner) {
            DamageSource directDs = makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner);
            if (target.fireImmune()) {
                target.hurt(directDs, (float) (2.0 * power));
            } else {
                target.hurt(directDs, (float) (6.0 * power));
                target.setSecondsOnFire(Math.max(1, (int) (6.0 * power)));
            }
        }
        emitFlameboltParticles(serverLevel, px, py, pz);
        Vec3 center = new Vec3(px, py, pz);
        DamageSource splashDs = makeDamageSource(serverLevel, DamageTypes.ON_FIRE, proj, owner);
        double radius = (3.0 + power / 2.0) / 2.0;
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius))) {
            if (victim == target || victim.fireImmune() || !isValidHostileSpellTarget(victim, proj, owner)) {
                continue;
            }
            victim.hurt(splashDs, (float) (2.0 * power));
            victim.setSecondsOnFire(Math.max(1, (int) (3.0 * power)));
        }
        proj.discard();
    }

    public static void runFlameboltHitBlock(LevelAccessor world, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        emitFlameboltParticles(serverLevel, px, py, pz);
        Vec3 center = new Vec3(px, py, pz);
        DamageSource splashDs = makeDamageSource(serverLevel, DamageTypes.ON_FIRE, proj, owner);
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(1.0))) {
            if (victim.fireImmune() || !isValidHostileSpellTarget(victim, proj, owner)) {
                continue;
            }
            victim.hurt(splashDs, 2.0F);
            victim.setSecondsOnFire(3);
        }
        proj.discard();
    }

    private static void emitFlameboltParticles(ServerLevel level, double px, double py, double pz) {
        level.sendParticles(ParticleTypes.FLAME, px, py, pz, 8, 0.0, 0.0, 0.0, 0.05);
        level.sendParticles(ParticleTypes.SMOKE, px, py, pz, 8, 0.0, 0.0, 0.0, 0.05);
        level.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEM_FLAME.get(), px, py, pz, 8, 0.0, 0.0, 0.0, 0.1);
        level.sendParticles(ParticleTypes.LAVA, px, py, pz, 6, 0.0, 0.0, 0.0, 0.05);
    }

    public static void runFrostspikeHit(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        if (target != null && target != owner) {
            DamageSource directDs = makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner);
            target.hurt(directDs, (float) ((target.fireImmune() ? 10.0 : 6.0) * power));
            if (target.getTicksFrozen() < 100) {
                target.setTicksFrozen((int) (300.0 * power));
            } else {
                target.setTicksFrozen((int) (target.getTicksFrozen() + 75.0 * power));
            }
        }
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SNOW_SHARDS.get(), px, py, pz, 8, 0.0, 0.0, 0.0, 0.25);
        serverLevel.sendParticles(ParticleTypes.POOF, px, py, pz, 8, 0.0, 0.0, 0.0, 0.25);
        playServerSound(serverLevel, px, py, pz, "block.glass.break", SoundSource.NEUTRAL, 0.1F, 1.05F);

        Vec3 center = new Vec3(px, py, pz);
        DamageSource freezeDs = makeDamageSource(serverLevel, DamageTypes.FREEZE, proj, owner);
        double radius = (3.0 + power / 2.0) / 2.0;
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(radius))) {
            if (victim == target || !isValidHostileSpellTarget(victim, proj, owner)) {
                continue;
            }
            victim.hurt(freezeDs, (float) (2.0 * power));
            victim.clearFire();
        }
        proj.discard();
    }

    public static void runFrostspikeHitBlock(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SNOW_SHARDS.get(), px, py, pz, 8, 0.0, 0.0, 0.0, 0.25);
        serverLevel.sendParticles(ParticleTypes.POOF, px, py, pz, 8, 0.0, 0.0, 0.0, 0.25);
        playServerSound(serverLevel, x, y, z, "block.glass.break", SoundSource.NEUTRAL, 0.1F, 1.05F);

        Vec3 center = new Vec3(px, py, pz);
        DamageSource freezeDs = makeDamageSource(serverLevel, DamageTypes.FREEZE, proj, owner);
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(1.5))) {
            if (!isValidHostileSpellTarget(victim, proj, owner)) {
                continue;
            }
            victim.hurt(freezeDs, 2.0F);
            victim.clearFire();
        }
        proj.discard();
    }

    public static void runEmberHit(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        if (target != null && target != owner) {
            DamageSource ds = makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner);
            // 用原版方向性盾牌格挡判定替代 360 度 isBlocking()
            boolean blocked = target instanceof LivingEntity lv && lv.isDamageSourceBlocked(ds);
            if (!blocked) {
                target.setSecondsOnFire(Math.max(1, (int) (3.0 * power)));
                target.hurt(ds, (float) (0.5 + 0.5 * power));
            }
        }
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 6, 0.0, 0.0, 0.0, 0.05);
        serverLevel.sendParticles(ParticleTypes.SMOKE, px, py, pz, 6, 0.0, 0.0, 0.0, 0.05);
        proj.discard();
    }

    public static void runSeaArrowHit(LevelAccessor world, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles(ParticleTypes.SPLASH, px, py, pz, 8, 0.1, 0.1, 0.1, 0.0);
        serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, px, py, pz, 4, 0.1, 0.1, 0.1, 0.01);
        RandomSource rand = serverLevel.getRandom();
        for (int i = 0; i < 4; i++) {
            HomingBubbleEntity bubble = new HomingBubbleEntity(IterRpgModEntities.HOMING_BUBBLE.get(), serverLevel);
            if (owner != null) {
                bubble.setOwner(owner);
            }
            bubble.setBaseDamage(2.5);
            bubble.setKnockback(0);
            bubble.setSilent(true);
            bubble.setPos(px, py, pz);
            bubble.shoot(Mth.nextDouble(rand, -1.0, 1.0), Mth.nextDouble(rand, 0.0, 1.0), Mth.nextDouble(rand, -1.0, 1.0),
                    (float) Mth.nextDouble(rand, 0.5, 0.75), 0.0F);
            serverLevel.addFreshEntity(bubble);
        }
        proj.discard();
    }

    public static void runSeekingChargeHit(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        if (target != null && target != owner) {
            target.hurt(makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner), Math.max(0.5F, (float) (2.0 * power)));
        }
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SEEKING_CHARGE_TRAIL.get(), px, py, pz, 12, 0.0, 0.0, 0.0, 0.025);
        playServerSound(serverLevel, px, py, pz, "block.amethyst_block.break", SoundSource.NEUTRAL, 0.1F, 1.05F);
        proj.discard();
    }

    public static void runWindSpearHit(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        if (target != null && target != owner) {
            target.hurt(makeDamageSource(serverLevel, DamageTypes.GENERIC, proj, owner), Math.max(0.5F, (float) (4.0 * power)));
        }
        runWindSpearHitBlock(serverLevel, proj);
    }

    public static void runWindSpearHitBlock(LevelAccessor world, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        double xpos = proj.getX();
        double ypos = proj.getY();
        double zpos = proj.getZ();
        serverLevel.sendParticles(ParticleTypes.CLOUD, xpos, ypos + 0.1, zpos, 8, 0.0, 0.0, 0.0, 0.25);
        serverLevel.sendParticles(ParticleTypes.POOF, xpos, ypos + 0.1, zpos, 8, 0.0, 0.0, 0.0, 0.25);
        playServerSound(serverLevel, xpos, ypos, zpos, "block.wool.place", SoundSource.NEUTRAL, 0.1F, 1.05F);

        Vec3 center = new Vec3(xpos, ypos, zpos);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(5.0))) {
            if (!isValidHostileSpellTarget(target, proj, owner)) {
                continue;
            }
            double dPlus1 = proj.distanceTo(target) + 1.0;
            double invSq = 1.0 / (dPlus1 * dPlus1);
            Vec3 cur = target.getDeltaMovement();
            target.setDeltaMovement(new Vec3(
                    cur.x + (target.getX() - xpos) * invSq * 3.0,
                    cur.y + (target.getY() - ypos) * invSq + 2.0 / dPlus1,
                    cur.z + (target.getZ() - zpos) * invSq * 3.0
            ));
            target.hurtMarked = true;
        }
        proj.discard();
    }

    public static void runDropletHitMagic(LevelAccessor world, Entity target, Entity proj, Entity shooter) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, shooter);
        double power = getWandPower(owner);
        if (target != null && target != owner) {
            target.hurt(makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner), Math.max(0.25F, (float) (0.5 * power)));
            target.clearFire();
        }
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles(ParticleTypes.SPLASH, px, py, pz, 8, 0.1, 0.1, 0.1, 0.0);
        serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, px, py, pz, 4, 0.1, 0.1, 0.1, 0.01);
        playServerSound(serverLevel, px, py, pz, "entity.fishing_bobber.splash", SoundSource.NEUTRAL, 0.2F, 5.0F);
        proj.discard();
    }

    public static void runBonbExplode(LevelAccessor world, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.GOBSTEEL_SHARDS.get(), px, py, pz, 32, 0.0, 0.0, 0.0, 0.75);
        serverLevel.sendParticles(ParticleTypes.SMOKE, px, py, pz, 8, 0.0, 0.0, 0.0, 0.08);
        serverLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 8, 0.0, 0.0, 0.0, 0.08);
        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py, pz, 4, 0.0, 0.0, 0.0, 0.08);

        // 单次范围伤害按距离衰减，消除 5 轮循环无敌帧吞伤并限制 LivingEntity
        Vec3 center = new Vec3(px, py, pz);
        DamageSource ds = makeDamageSource(serverLevel, DamageTypes.EXPLOSION, proj, owner);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(2.5))) {
            if (!isValidHostileSpellTarget(target, proj, owner)) {
                continue;
            }
            double dist = Math.sqrt(target.distanceToSqr(center));
            float dmg = Math.max(0.5F, (float) (2.5 - dist * 0.75));
            target.hurt(ds, dmg);
        }
        serverLevel.explode(owner, px, py, pz, 0.1F, Level.ExplosionInteraction.NONE);
        proj.discard();
    }

    public static void runDemonbloodBurst(LevelAccessor world, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.DEMONBLOOD.get(), px, py, pz, 32, 0.0, 0.0, 0.0, 0.075);

        Vec3 center = new Vec3(px, py, pz);
        DamageSource ds = makeDamageSource(serverLevel, ARCANE_DAMAGE_KEY, proj, owner);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(4.0))) {
            if (!isValidHostileSpellTarget(target, proj, owner)) {
                continue;
            }
            target.hurt(ds, 3.0F);
        }
        proj.discard();
    }

    public static void runZapHit(LevelAccessor world, Entity target, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.AIR_SIGIL.get(), px, py, pz, 8, 0.15, 0.15, 0.15, 0.025);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.LIGHTNING_PARTICLE.get(), px, py, pz, 4, 0.15, 0.15, 0.15, 0.025);
        if (target instanceof LivingEntity && target != owner
                && !target.getType().is(IterBugFixHelper.ELEMENTALS)
                && !target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
            target.hurt(makeDamageSource(serverLevel, DamageTypes.LIGHTNING_BOLT, proj, owner), 3.0F);
        }
        proj.discard();
    }

    public static void runFireballHitBlock(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.LAVA, x + 0.5, y + 0.5, z + 0.5, 8, 0.05, 0.05, 0.05, 0.15);
        playServerSound(serverLevel, x, y, z, "item.firecharge.use", SoundSource.HOSTILE, 1.0F,
                (float) Mth.nextDouble(serverLevel.getRandom(), 2.0, 4.0));
        BlockPos above = BlockPos.containing(x, y + 1.0, z);
        if (serverLevel.isEmptyBlock(above) && isMobGriefingAllowed(serverLevel)) {
            serverLevel.setBlock(above, Blocks.FIRE.defaultBlockState(), 3);
        }
    }

    public static void runVolatileFireballHitBlocks(LevelAccessor world, double x, double y, double z, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        playServerSound(serverLevel, x, y, z, "item.firecharge.use", SoundSource.HOSTILE, 1.0F,
                (float) Mth.nextDouble(rand, 2.0, 4.0));
        BlockPos above = BlockPos.containing(x, y + 1.0, z);
        if (serverLevel.isEmptyBlock(above) && isMobGriefingAllowed(serverLevel)) {
            serverLevel.setBlock(above, Blocks.FIRE.defaultBlockState(), 3);
        }
        double px = proj.getX();
        double py = proj.getY() + 0.1;
        double pz = proj.getZ();
        serverLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 6, 0.0, 0.0, 0.0, 0.05);
        serverLevel.sendParticles(ParticleTypes.LAVA, px, py, pz, 6, 0.0, 0.0, 0.0, 0.05);

        Entity owner = resolveProjectileOwner(proj, null);
        for (int i = 0; i < 4; i++) {
            EmberProjEntity ember = new EmberProjEntity(IterRpgModEntities.EMBER_PROJ.get(), serverLevel);
            if (owner != null) {
                ember.setOwner(owner);
            }
            ember.setBaseDamage(2.0);
            ember.setKnockback(0);
            ember.setSilent(true);
            ember.setPos(px + Mth.nextDouble(rand, -0.25, 0.25),
                    proj.getY() + Mth.nextDouble(rand, 0.1, 0.5),
                    pz + Mth.nextDouble(rand, -0.25, 0.25));
            ember.shoot(Mth.nextDouble(rand, -1.0, 1.0), Mth.nextDouble(rand, 0.0, 1.0), Mth.nextDouble(rand, -1.0, 1.0), 0.25F, 20.0F);
            serverLevel.addFreshEntity(ember);
        }
        proj.discard();
    }

    // ==================== 5. 星虫、哀悼系与 Boss 过程 ====================

    public static void runStarWormSpawn(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof StarWormEntity head)) {
            return;
        }
        if (head.getEntityData().get(StarWormEntity.DATA_type) != 0) {
            return;
        }
        head.getEntityData().set(StarWormEntity.DATA_segment, 0);
        RandomSource rand = serverLevel.getRandom();
        StringBuilder sb = new StringBuilder(16);
        for (int i = 0; i < 16; i++) {
            sb.append(Mth.nextInt(rand, 0, 9));
        }
        String wormId = sb.toString();
        head.getEntityData().set(StarWormEntity.DATA_id, wormId);

        // 修复 MCR-54：提前采样体节数量，不再在循环条件内重复随机
        int bodyCount = Mth.nextInt(rand, 6, 10);
        UUID prevUuid = head.getUUID();
        BlockPos spawnPos = BlockPos.containing(head.getX(), head.getY(), head.getZ());

        for (int seg = 1; seg <= bodyCount; seg++) {
            StarWormSegmentEntity body = IterRpgModEntities.STAR_WORM_SEGMENT.get()
                    .spawn(serverLevel, spawnPos, MobSpawnType.MOB_SUMMONED);
            if (body != null) {
                body.setYRot(rand.nextFloat() * 360.0F);
                body.getEntityData().set(StarWormSegmentEntity.DATA_type, 1);
                body.getEntityData().set(StarWormSegmentEntity.DATA_segment, seg);
                body.getEntityData().set(StarWormSegmentEntity.DATA_id, wormId);
                body.getPersistentData().putUUID("iter_head_uuid", head.getUUID());
                body.getPersistentData().putUUID("iter_prev_uuid", prevUuid);
                prevUuid = body.getUUID();
            }
        }

        StarWormSegmentEntity tail = IterRpgModEntities.STAR_WORM_SEGMENT.get()
                .spawn(serverLevel, spawnPos, MobSpawnType.MOB_SUMMONED);
        if (tail != null) {
            tail.setYRot(rand.nextFloat() * 360.0F);
            tail.getEntityData().set(StarWormSegmentEntity.DATA_type, 2);
            tail.getEntityData().set(StarWormSegmentEntity.DATA_segment, bodyCount + 1);
            tail.getEntityData().set(StarWormSegmentEntity.DATA_id, wormId);
            tail.getPersistentData().putUUID("iter_head_uuid", head.getUUID());
            tail.getPersistentData().putUUID("iter_prev_uuid", prevUuid);
        }
    }

    public static void runStarWormAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double dashDuration = tag.getDouble("dashduration");
        if (dashDuration > 0.0) {
            entity.setDeltaMovement(new Vec3(
                    tag.getDouble("xdsah") * 1.25,
                    tag.getDouble("ydash") * 1.25,
                    tag.getDouble("zdash") * 1.25
            ));
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SEEKING_CHARGE_TRAIL.get(),
                    entity.getX(), entity.getY() + 0.25, entity.getZ(), 1, 0.25, 0.25, 0.25, 0.025);
            tag.putDouble("dashduration", dashDuration - 1.0);
        }

        RandomSource rand = serverLevel.getRandom();
        double charge = tag.getDouble("charge");
        if (charge <= 30.0) {
            tag.putDouble("charge", charge + Mth.nextDouble(rand, 0.5, 0.75));
        } else {
            LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
            boolean targeting = target != null && target.isAlive() && entity.distanceToSqr(target) <= 625.0;
            if (targeting) {
                if (charge <= 60.0) {
                    tag.putDouble("charge", charge + Mth.nextDouble(rand, 0.5, 0.75));
                } else {
                    Vec3 look = entity.getLookAngle();
                    tag.putDouble("charge", 0.0);
                    tag.putDouble("xdsah", look.x * 0.5);
                    tag.putDouble("ydash", look.y * 0.5);
                    tag.putDouble("zdash", look.z * 0.5);
                    tag.putDouble("dashduration", 25.0);
                }
            } else {
                tag.putDouble("charge", 50.0);
            }
        }
        // 已彻底移除原版每 tick 10+ 次 50^3 全实体扫描与无限补刷躯干的循环
    }

    public static void runStarWormSegmentBehaviour(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof StarWormSegmentEntity segment) || segment.isRemoved()) {
            return;
        }
        CompoundTag tag = segment.getPersistentData();
        String wormId = segment.getEntityData().get(StarWormSegmentEntity.DATA_id);
        int segIndex = segment.getEntityData().get(StarWormSegmentEntity.DATA_segment);

        // 1. O(1) 通过头部 UUID 查找主头（兼容旧存档做一次性回退绑定）
        StarWormEntity head = null;
        if (tag.hasUUID("iter_head_uuid")) {
            Entity e = serverLevel.getEntity(tag.getUUID("iter_head_uuid"));
            if (e instanceof StarWormEntity w && w.isAlive() && !w.isRemoved()) {
                head = w;
            }
        } else if (!wormId.isEmpty()) {
            Vec3 pos = segment.position();
            for (StarWormEntity cand : serverLevel.getEntitiesOfClass(StarWormEntity.class, new AABB(pos, pos).inflate(50.0))) {
                if (cand.isAlive()
                        && cand.getEntityData().get(StarWormEntity.DATA_segment) == 0
                        && cand.getEntityData().get(StarWormEntity.DATA_type) == 0
                        && wormId.equals(cand.getEntityData().get(StarWormEntity.DATA_id))) {
                    head = cand;
                    tag.putUUID("iter_head_uuid", cand.getUUID());
                    break;
                }
            }
        }

        // 主头不存在或已死亡时直接消散，绝不重复抽取 Boss 战利品表与经验球，且立刻 return
        if (head == null || !head.isAlive() || head.isRemoved()) {
            serverLevel.sendParticles(ParticleTypes.POOF, segment.getX(), segment.getY(), segment.getZ(), 3, 0.25, 0.25, 0.25, 0.0);
            segment.discard();
            return;
        }

        // 2. O(1) 查找前一节并平滑跟随
        Entity prev = null;
        if (tag.hasUUID("iter_prev_uuid")) {
            Entity e = serverLevel.getEntity(tag.getUUID("iter_prev_uuid"));
            if (e != null && e.isAlive() && !e.isRemoved()) {
                prev = e;
            }
        }
        if (prev == null) {
            if (segIndex <= 1) {
                prev = head;
                tag.putUUID("iter_prev_uuid", head.getUUID());
            } else if (!wormId.isEmpty()) {
                Vec3 pos = segment.position();
                for (StarWormSegmentEntity cand : serverLevel.getEntitiesOfClass(StarWormSegmentEntity.class, new AABB(pos, pos).inflate(32.0))) {
                    if (cand.isAlive()
                            && cand.getEntityData().get(StarWormSegmentEntity.DATA_segment) == segIndex - 1
                            && wormId.equals(cand.getEntityData().get(StarWormSegmentEntity.DATA_id))) {
                        prev = cand;
                        tag.putUUID("iter_prev_uuid", cand.getUUID());
                        break;
                    }
                }
                if (prev == null) {
                    prev = head;
                }
            }
        }

        if (prev != null) {
            double dist = segment.distanceTo(prev) - 0.85;
            if (dist > 0.0) {
                double modifier = Math.min(0.85, dist / 10.0);
                segment.teleportTo(
                        segment.getX() + (prev.getX() - segment.getX()) * modifier,
                        segment.getY() + (prev.getY() - segment.getY()) * modifier,
                        segment.getZ() + (prev.getZ() - segment.getZ()) * modifier
                );
            }
            Vec3 prevLook = prev.getLookAngle();
            double targetX = prev.getX() - prevLook.x;
            double targetY = prev.getY();
            double targetZ = prev.getZ() - prevLook.z;
            double alignDist = segment.position().distanceTo(new Vec3(targetX, targetY, targetZ));
            double alignMod = Math.min(0.5, alignDist / 25.0);
            segment.teleportTo(
                    segment.getX() + (targetX - segment.getX()) * alignMod,
                    segment.getY() + (targetY - segment.getY()) * alignMod,
                    segment.getZ() + (targetZ - segment.getZ()) * alignMod
            );
            segment.lookAt(EntityAnchorArgument.Anchor.EYES,
                    new Vec3(prev.getX(), prev.getY() + prev.getBbHeight() / 2.0, prev.getZ()));
        }

        // 3. 经由标准 head.hurt(...) 转发伤害以保留护甲减伤、玩家击杀归属与抢夺附魔
        if (segment.isAlive() && segment.getHealth() < segment.getMaxHealth()) {
            float lost = segment.getMaxHealth() - segment.getHealth();
            if (lost > 0.0F) {
                DamageSource last = segment.getLastDamageSource();
                DamageSource forward = last != null ? last : makeDamageSource(serverLevel, DamageTypes.GENERIC, segment, null);
                head.hurt(forward, Math.max(0.5F, lost * 0.25F));
            }
            segment.setHealth(segment.getMaxHealth());
        }
    }

    public static void runMournersAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        MobEffect cursed = IterRpgModMobEffects.CURSED.get();
        if (entity instanceof LivingEntity living) {
            IterBugFixHelper.safeRemoveEffect(living, cursed);
        }
        if (Mth.nextInt(serverLevel.getRandom(), 1, 32) != 16) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        if (entity instanceof Mob mob && mob.getTarget() != null && mob.getTarget().isAlive()) {
            tag.putDouble("aggr", 32.0);
        }
        double aggr = tag.getDouble("aggr");
        if (aggr > 0.0) {
            aggr -= 1.0;
            tag.putDouble("aggr", aggr);
        }
        if (aggr <= 0.0 && entity instanceof Mob mob) {
            Vec3 center = new Vec3(x, y, z);
            RandomSource rand = serverLevel.getRandom();
            LivingEntity nearestCursed = null;
            double nearestDistSq = Double.MAX_VALUE;

            // 修复原版 !entity.getType().is(mourners) 死代码，改判候选目标 entityiterator 并移除不存在标签
            for (LivingEntity cand : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(32.0))) {
                if (cand == entity || !cand.isAlive() || !cand.hasEffect(cursed)) {
                    continue;
                }
                if (cand.getType().is(TAG_SKELETONS) || cand.getType().is(TAG_MOURNERS)) {
                    continue;
                }
                if (IterBugFixHelper.isCreative(cand) || IterBugFixHelper.isSpectator(cand)) {
                    continue;
                }
                double dSq = cand.distanceToSqr(center);
                if (dSq < nearestDistSq) {
                    nearestDistSq = dSq;
                    nearestCursed = cand;
                }
            }
            if (nearestCursed != null) {
                mob.getNavigation().moveTo(
                        nearestCursed.getX() + Mth.nextDouble(rand, -4.0, 4.0),
                        nearestCursed.getY() + Mth.nextDouble(rand, -2.0, 2.0),
                        nearestCursed.getZ() + Mth.nextDouble(rand, -4.0, 4.0),
                        1.0
                );
                if (nearestDistSq <= 64.0) {
                    mob.setTarget(nearestCursed);
                }
            }
        }
    }

    public static void runGrieverAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        runMournersAi(serverLevel, x, y, z, entity);
        CompoundTag tag = entity.getPersistentData();
        double scream = tag.getDouble("screamTime");
        tag.putDouble("screamTime", scream >= 1250.0 ? 1200.0 : scream + 1.0);

        double buffTime = tag.getDouble("buffTime");
        RandomSource rand = serverLevel.getRandom();
        if (buffTime >= Mth.nextInt(rand, 500, 750)) {
            tag.putDouble("buffTime", 0.0);
            serverLevel.sendParticles(ParticleTypes.WITCH, x, y + entity.getBbHeight() / 2.0, z,
                    6, entity.getBbWidth() / 2.5, entity.getBbHeight() / 2.5, entity.getBbWidth() / 2.5, 0.01);
            Vec3 center = new Vec3(x, y, z);
            for (LivingEntity ally : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(8.0))) {
                if (ally.getType().is(TAG_MOURNERS)) {
                    IterBugFixHelper.addOrRefreshEffect(ally, MobEffects.DAMAGE_RESISTANCE, 120, 0, false, false, 20);
                    IterBugFixHelper.addOrRefreshEffect(ally, MobEffects.REGENERATION, 50, 0, false, false, 10);
                    serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT,
                            ally.getX(), ally.getY() + ally.getBbHeight() / 2.0, ally.getZ(),
                            6, ally.getBbWidth() / 2.5, ally.getBbHeight() / 2.5, ally.getBbWidth() / 2.5, 0.01);
                }
            }
            String hostUuid = entity.getStringUUID();
            int grimaceCount = 0;
            for (GrimaceEntity g : serverLevel.getEntitiesOfClass(GrimaceEntity.class, new AABB(center, center).inflate(32.0))) {
                if (hostUuid.equals(g.getPersistentData().getString("host"))) {
                    grimaceCount++;
                }
            }
            if (grimaceCount < 3) {
                Entity spawned = IterRpgModEntities.GRIMACE.get().spawn(serverLevel, BlockPos.containing(x, y + 1.0, z), MobSpawnType.MOB_SUMMONED);
                if (spawned != null) {
                    spawned.setYRot(rand.nextFloat() * 360.0F);
                    spawned.getPersistentData().putString("latchtype", "mob");
                    spawned.getPersistentData().putString("host", hostUuid);
                }
            }
        } else {
            tag.putDouble("buffTime", buffTime + 1.0);
        }
    }

    public static void runGrieverSpawn(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        entity.getPersistentData().putDouble("screamTime", 1200.0);
        String hostUuid = entity.getStringUUID();
        Vec3 center = new Vec3(x, y, z);
        for (GrimaceEntity g : serverLevel.getEntitiesOfClass(GrimaceEntity.class, new AABB(center, center).inflate(32.0))) {
            if (hostUuid.equals(g.getPersistentData().getString("host"))) {
                return;
            }
        }
        for (int i = 0; i < 2; i++) {
            Entity spawned = IterRpgModEntities.GRIMACE.get().spawn(serverLevel, BlockPos.containing(x, y + 1.0, z), MobSpawnType.MOB_SUMMONED);
            if (spawned != null) {
                spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
                spawned.getPersistentData().putString("latchtype", "mob");
                spawned.getPersistentData().putString("host", hostUuid);
            }
        }
    }

    public static void runMournstoneAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        runMournersAi(serverLevel, x, y, z, entity);
        CompoundTag tag = entity.getPersistentData();
        double hook = tag.getDouble("hook");
        if (hook <= 120.0) {
            hook += 1.0;
            tag.putDouble("hook", hook);
        }
        RandomSource rand = serverLevel.getRandom();
        if (hook < Mth.nextInt(rand, 90, 120)) {
            return;
        }
        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        if (target == null || !target.isAlive() || entity.distanceToSqr(target) > 144.0 || entity.distanceTo(target) < 6.0F) {
            tag.putDouble("hook", 70.0);
            return;
        }

        double xdir = target.getX() - entity.getX();
        double ydir = (target.getY() + target.getBbHeight() / 2.0) - (entity.getY() + entity.getBbHeight() / 2.0);
        double zdir = target.getZ() - entity.getZ();
        boolean sightline = true;
        for (int i = 0; i < 20; i++) {
            double t = i * 0.05;
            if (serverLevel.getBlockState(BlockPos.containing(
                    entity.getX() + xdir * t,
                    entity.getY() + entity.getBbHeight() / 2.0 + ydir * t,
                    entity.getZ() + zdir * t)).canOcclude()) {
                sightline = false;
                break;
            }
        }
        if (!sightline) {
            // 修复原版设置 150.0 导致每 tick 死循环扫描
            tag.putDouble("hook", 60.0);
            return;
        }

        tag.putDouble("hook", 0.0);
        if (entity instanceof LivingEntity lv) {
            lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 20, false, false));
        }
        Entity spawned = IterRpgModEntities.GRIMHOOK.get().spawn(serverLevel,
                BlockPos.containing(entity.getX(), entity.getY() + entity.getBbHeight() / 2.0, entity.getZ()),
                MobSpawnType.MOB_SUMMONED);
        if (spawned != null) {
            spawned.setYRot(rand.nextFloat() * 360.0F);
            CompoundTag st = spawned.getPersistentData();
            st.putDouble("xdest", xdir);
            st.putDouble("ydest", ydir);
            st.putDouble("zdest", zdir);
            st.putDouble("xinit", entity.getX());
            st.putDouble("yinit", entity.getY() + entity.getBbHeight() / 2.0);
            st.putDouble("zinit", entity.getZ());
        }
        Vec3 center = new Vec3(x, y, z);
        for (MournstoneEntity other : serverLevel.getEntitiesOfClass(MournstoneEntity.class, new AABB(center, center).inflate(16.0))) {
            if (other == entity) {
                continue;
            }
            double otherHook = other.getPersistentData().getDouble("hook");
            other.getPersistentData().putDouble("hook", Math.max(0.0, otherHook - Mth.nextInt(rand, 30, 50)));
        }
    }

    public static void runHookAura(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double attackTime = tag.getDouble("attackTime");
        if (attackTime >= 75.0) {
            Entity spawned = IterRpgModEntities.GRIMHOOK.get().spawn(serverLevel,
                    BlockPos.containing(x, entity.getY() + 9.0, z), MobSpawnType.MOB_SUMMONED);
            if (spawned != null) {
                spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
                CompoundTag st = spawned.getPersistentData();
                st.putDouble("xinit", entity.getX());
                st.putDouble("yinit", entity.getY() + 9.0);
                st.putDouble("zinit", entity.getZ());
                st.putDouble("xdest", 0.0);
                st.putDouble("ydest", -7.5);
                st.putDouble("zdest", 0.0);
            }
            entity.discard();
        } else {
            serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, x, y + 3.0, z, 5, 0.0, 2.0, 0.0, 0.0);
            tag.putDouble("attackTime", attackTime + 1.0);
        }
    }

    public static void runGrimhookAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        entity.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel) || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        if (!tag.contains("xinit")) {
            tag.putDouble("xinit", entity.getX());
            tag.putDouble("yinit", entity.getY());
            tag.putDouble("zinit", entity.getZ());
        }
        double xinit = tag.getDouble("xinit");
        double yinit = tag.getDouble("yinit");
        double zinit = tag.getDouble("zinit");
        double xdest = tag.getDouble("xdest");
        double ydest = tag.getDouble("ydest");
        double zdest = tag.getDouble("zdest");
        double reel = tag.getDouble("reel");

        if (reel <= 2.0) {
            entity.lookAt(EntityAnchorArgument.Anchor.EYES,
                    new Vec3(xinit + xdest * 2.0, yinit + ydest * 2.0, zinit + zdest * 2.0));
        }
        if (reel >= 30.0) {
            entity.discard();
            return;
        }

        reel += 1.0;
        tag.putDouble("reel", reel);
        if (reel <= 12.0) {
            double frac = reel / 10.0;
            entity.teleportTo(xinit + xdest * frac, yinit + ydest * frac, zinit + zdest * frac);
        } else if (reel >= 18.0) {
            double frac = (30.0 - reel) / 10.0;
            entity.teleportTo(xinit + xdest * frac, yinit + ydest * frac, zinit + zdest * frac);
        }

        if (entity.tickCount % 2 == 0) {
            for (int i = 0; i < 6; i++) {
                double dist = i * 0.2;
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.CHAIN_PARTICLE.get(),
                        xinit + (entity.getX() - xinit) * dist,
                        yinit + (entity.getY() - yinit) * dist,
                        zinit + (entity.getZ() - zinit) * dist,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
        }

        if (reel >= 5.0 && !tag.getBoolean("connected")) {
            Vec3 center = entity.position();
            for (LivingEntity cand : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(0.75))) {
                if (cand == entity || cand instanceof GrimhookEntity || !cand.isAlive()) {
                    continue;
                }
                if (cand.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE) || cand.getType().is(TAG_MOURNERS)) {
                    continue;
                }
                if (IterBugFixHelper.isCreative(cand) || IterBugFixHelper.isSpectator(cand)) {
                    continue;
                }
                tag.putBoolean("connected", true);
                tag.putString("hookedmob", cand.getStringUUID());
                cand.hurt(makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, null), 1.0F);
                break;
            }
        }

        if (tag.getBoolean("connected")) {
            Entity hooked = findEntityByUuidString(serverLevel, tag.getString("hookedmob"));
            if (hooked != null && hooked.isAlive() && hooked.distanceToSqr(entity) <= 36.0) {
                double tx = entity.getX();
                double ty = entity.getY() - hooked.getBbHeight() / 2.0;
                double tz = entity.getZ();
                BlockPos feetPos = BlockPos.containing(tx, ty, tz);
                // 避免将玩家或生物直接传送卡进实心方块窒息
                if (!serverLevel.getBlockState(feetPos).canOcclude()
                        && !serverLevel.getBlockState(feetPos.above()).canOcclude()) {
                    hooked.teleportTo(tx, ty, tz);
                }
            }
        }
    }

    public static void runGrimaceAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive() || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        String latchType = tag.getString("latchtype");
        boolean chainDisplay = false;
        double attachX = 0.0;
        double attachY = 0.0;
        double attachZ = 0.0;

        if ("block".equals(latchType)) {
            chainDisplay = true;
            attachX = tag.getDouble("xlatch");
            attachY = tag.getDouble("ylatch");
            attachZ = tag.getDouble("zlatch");
            if (serverLevel.isEmptyBlock(BlockPos.containing(attachX, attachY, attachZ))
                    && serverLevel.isEmptyBlock(BlockPos.containing(attachX, attachY - 0.5, attachZ))) {
                emitGrimaceDespawnParticles(serverLevel, x, y, z);
                entity.discard();
                return;
            }
            pullTowardsAnchor(entity, x, y, z, attachX, attachY, attachZ);
        } else if ("mob".equals(latchType)) {
            // O(1) 通过 UUID 查找宿主，彻底替代每 tick 64^3 全实体扫描
            Entity host = findEntityByUuidString(serverLevel, tag.getString("host"));
            if (host == null || !host.isAlive() || host.isRemoved() || host.distanceToSqr(entity) > 1024.0) {
                emitGrimaceDespawnParticles(serverLevel, x, y, z);
                entity.discard();
                return;
            }
            attachX = host.getX();
            attachY = host.getY() + host.getBbHeight() / 2.0;
            attachZ = host.getZ();
            tag.putDouble("xlatch", attachX);
            tag.putDouble("ylatch", attachY);
            tag.putDouble("zlatch", attachZ);
            chainDisplay = true;
            pullTowardsAnchor(entity, x, y, z, attachX, attachY, attachZ);
        } else {
            emitGrimaceDespawnParticles(serverLevel, x, y, z);
            entity.discard();
            return;
        }

        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        if (target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0
                && entity instanceof LivingEntity selfLiving && selfLiving.hasLineOfSight(target)) {
            tag.putDouble("recharge", tag.getDouble("recharge") + 1.0);
            entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), target.getY(), target.getZ()));
        }

        double recharge = tag.getDouble("recharge");
        if (recharge > 0.0) {
            recharge = Math.max(0.0, recharge - 0.25);
            tag.putDouble("recharge", recharge);
        }
        RandomSource rand = serverLevel.getRandom();
        if (recharge >= Mth.nextInt(rand, 60, 100)) {
            tag.putDouble("recharge", 0.0);
            tag.putDouble("attackprogress", 27.0);
        }

        double progress = tag.getDouble("attackprogress");
        if (progress > 0.0) {
            progress -= 1.0;
            tag.putDouble("attackprogress", progress);
            if (progress > 25.0 && target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0) {
                double d = entity.distanceTo(target);
                tag.putDouble("xstart", x);
                tag.putDouble("ystart", y);
                tag.putDouble("zstart", z);
                tag.putDouble("xfinish", target.getX() + Mth.nextDouble(rand, -0.01, 0.01) * d);
                tag.putDouble("yfinish", target.getY());
                tag.putDouble("zfinish", target.getZ() + Mth.nextDouble(rand, -0.01, 0.01) * d);
            }
            if (progress <= 25.0) {
                double t = 1.0 - progress / 25.0;
                double sx = tag.getDouble("xstart") + (tag.getDouble("xfinish") - tag.getDouble("xstart")) * t;
                double sy = tag.getDouble("ystart") + (tag.getDouble("yfinish") - tag.getDouble("ystart")) * t
                        + Math.pow(progress - 12.5, 2.0) * -0.01 + 1.6;
                double sz = tag.getDouble("zstart") + (tag.getDouble("zfinish") - tag.getDouble("zstart")) * t;
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sx, sy, sz, 1, 0.05, 0.05, 0.05, 0.025);

                DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, entity);
                double hitRadius = progress <= 1.0 ? 0.5 : 0.25;
                Vec3 hitCenter = new Vec3(sx, sy, sz);
                for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(hitCenter, hitCenter).inflate(hitRadius))) {
                    if (victim == entity || victim.getType().is(TAG_MOURNERS) || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                        continue;
                    }
                    victim.hurt(ds, 1.0F);
                    victim.setSecondsOnFire(3);
                }
                if (progress <= 1.0) {
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sx, sy, sz, 16, 0.25, 0.25, 0.25, 0.05);
                }
            }
        }

        if (chainDisplay && entity.tickCount % 3 == 0) {
            for (int i = 0; i <= 5; i++) {
                double d = i * 0.2;
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.CHAIN_PARTICLE.get(),
                        x + (attachX - x) * d,
                        y + (attachY - y) * d + (Math.pow(d - 0.5, 2.0) - 0.25),
                        z + (attachZ - z) * d,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    private static void emitGrimaceDespawnParticles(ServerLevel level, double x, double y, double z) {
        level.sendParticles(ParticleTypes.SOUL, x, y, z, 5, 0.05, 0.05, 0.05, 0.025);
        level.sendParticles(ParticleTypes.WITCH, x, y, z, 5, 0.05, 0.05, 0.05, 0.025);
    }

    private static void pullTowardsAnchor(Entity entity, double x, double y, double z, double ax, double ay, double az) {
        double dist = Math.sqrt((ax - x) * (ax - x) + (ay - y) * (ay - y) + (az - z) * (az - z));
        if (dist >= 2.0) {
            double scale = dist / 250.0;
            entity.setDeltaMovement(new Vec3((ax - x) * scale, (ay - y) * scale, (az - z) * scale));
        }
    }

    public static void runSorrowsealedAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        // 首次 tick 若未初始化 brainX/Y/Z（例如 /summon 生成），则补记当前坐标防止瞬移至 (0,0,0)
        if (!tag.contains("brainX")) {
            tag.putDouble("brainX", entity.getX());
            tag.putDouble("brainY", entity.getY());
            tag.putDouble("brainZ", entity.getZ());
        }
        RandomSource rand = serverLevel.getRandom();

        // 推开贴近 Boss 的友军召唤物
        Vec3 auraCenter = new Vec3(x, y + 2.0, z);
        boolean pushedAny = false;
        DamageSource magicDs = makeDamageSource(serverLevel, DamageTypes.MAGIC, entity, entity);
        for (LivingEntity ally : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(auraCenter, auraCenter).inflate(3.5))) {
            if (!(ally instanceof Player) && ally.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)) {
                ally.hurt(magicDs, 2.0F);
                ally.setDeltaMovement(new Vec3(Mth.nextDouble(rand, -2.0, 2.0), 0.025, Mth.nextDouble(rand, -2.0, 2.0)));
                pushedAny = true;
            }
        }
        if (pushedAny) {
            serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, x, y + 2.0, z, 16, 3.0, 3.0, 3.0, 0.0);
        }

        // 单次扫描寻找范围内最近的有效目标（零 MCR-03 客户端类引用）
        Vec3 bossCenter = new Vec3(x, y, z);
        LivingEntity nearestTarget = null;
        double nearestDistSq = Double.MAX_VALUE;
        for (LivingEntity cand : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(bossCenter, bossCenter).inflate(24.0))) {
            if (isPlayerOrAllyTarget(cand)) {
                double dSq = cand.distanceToSqr(bossCenter);
                if (dSq < nearestDistSq) {
                    nearestDistSq = dSq;
                    nearestTarget = cand;
                }
            }
        }

        if (tag.getDouble("attackCooldown") >= 115.0) {
            entity.teleportTo(tag.getDouble("brainX"), tag.getDouble("brainY"), tag.getDouble("brainZ"));
            double attackType = tag.getDouble("attacktype");
            attackType = attackType > 5.0 ? 0.0 : attackType + 1.0;
            tag.putDouble("attacktype", attackType);

            if (attackType == 1.0) {
                if (nearestTarget != null) {
                    for (int i = 0; i < 16; i++) {
                        AuraSummonFireProcedure.execute(serverLevel,
                                nearestTarget.getX() + Mth.nextDouble(rand, -5.0, 5.0),
                                nearestTarget.getY(),
                                nearestTarget.getZ() + Mth.nextDouble(rand, -5.0, 5.0));
                    }
                    AuraSummonFireProcedure.execute(serverLevel, nearestTarget.getX(), nearestTarget.getY(), nearestTarget.getZ());
                }
                tag.putDouble("attackCooldown", 20.0);
            } else if (attackType == 2.0) {
                if (nearestTarget != null) {
                    double tx = nearestTarget.getX();
                    double ty = nearestTarget.getY();
                    double tz = nearestTarget.getZ();
                    AuraSummonTearProcedure.execute(serverLevel, tx + 1.25, ty, tz + 1.25);
                    AuraSummonTearProcedure.execute(serverLevel, tx - 1.25, ty, tz + 1.25);
                    AuraSummonTearProcedure.execute(serverLevel, tx - 1.25, ty, tz - 1.25);
                    AuraSummonTearProcedure.execute(serverLevel, tx + 1.25, ty, tz - 1.25);
                }
                tag.putDouble("attackCooldown", 0.0);
            } else if (attackType == 3.0) {
                int mobCount = 0;
                for (Mob m : serverLevel.getEntitiesOfClass(Mob.class, new AABB(bossCenter, bossCenter).inflate(16.0))) {
                    if (m instanceof GrieverEntity || m instanceof WeeperEntity
                            || m instanceof MournstoneEntity || m instanceof AuraMobspawnEntity) {
                        mobCount++;
                    }
                }
                if (nearestTarget != null) {
                    double dist = 0.0;
                    if (mobCount >= 3) {
                        for (double r : new double[]{4.0, 6.0, 8.0}) {
                            for (int i = 0; i < 16; i++) {
                                AuraSummonFireProcedure.execute(serverLevel,
                                        nearestTarget.getX() + Math.sin(dist) * r,
                                        nearestTarget.getY(),
                                        nearestTarget.getZ() + Math.cos(dist) * r);
                                dist += Math.PI / 8.0;
                            }
                        }
                    } else {
                        for (int i = 0; i < 3; i++) {
                            AuraSummonMobProcedure.execute(serverLevel,
                                    nearestTarget.getX() + Math.sin(dist) * 2.0,
                                    nearestTarget.getY(),
                                    nearestTarget.getZ() + Math.cos(dist) * 2.0);
                            dist += Math.PI * 2.0 / 3.0;
                        }
                    }
                }
                tag.putDouble("attackCooldown", -40.0);
            } else if (attackType == 4.0) {
                if (nearestTarget != null) {
                    double dist = 0.0;
                    double ring = 5.0;
                    for (int r = 0; r < 4; r++) {
                        for (int i = 0; i < 8; i++) {
                            AuraSummonHookProcedure.execute(serverLevel, x + Math.sin(dist) * ring, y, z + Math.cos(dist) * ring);
                            dist += Math.PI / 4.0;
                        }
                        ring += 2.0;
                    }
                }
                tag.putDouble("attackCooldown", 0.0);
            } else if (attackType == 5.0) {
                spawnSorrowsealedTear(serverLevel, entity, 0.01F, 0.0F);
                tag.putDouble("attackCooldown", 50.0);
            }
        }

        if (nearestTarget != null) {
            tag.putDouble("attackCooldown", tag.getDouble("attackCooldown") + 1.0);
            tag.putDouble("bonusAttack", tag.getDouble("bonusAttack") + 1.0);
        }

        if (tag.getDouble("bonusAttack") >= Mth.nextInt(rand, 100, 500)) {
            tag.putDouble("bonusAttack", 0.0);
            for (int i = 0; i < 4; i++) {
                spawnSorrowsealedTear(serverLevel, entity, 0.5F, 20.0F);
            }
        }
    }

    private static void spawnSorrowsealedTear(ServerLevel level, Entity shooter, float speed, float inaccuracy) {
        HomingTearEntity tear = new HomingTearEntity(IterRpgModEntities.HOMING_TEAR.get(), level);
        tear.setOwner(shooter);
        tear.setBaseDamage(5.0);
        tear.setKnockback(2);
        tear.setSilent(true);
        tear.setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
        Vec3 look = shooter.getLookAngle();
        tear.shoot(look.x, look.y, look.z, speed, inaccuracy);
        level.addFreshEntity(tear);
    }

    public static void runSorrowsealedSpawn(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        // 和平模式下严禁删除 Boss 召唤块，避免永久丢失地牢 Boss
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL
                || serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        if (serverLevel.getEntitiesOfClass(Player.class, AABB.ofSize(new Vec3(x, y - 8.0, z), 48.0, 48.0, 48.0)).isEmpty()) {
            return;
        }
        Entity spawned = IterRpgModEntities.SORROWSEALED.get()
                .spawn(serverLevel, BlockPos.containing(x + 0.5, y, z + 0.5), MobSpawnType.MOB_SUMMONED);
        if (spawned != null) {
            spawned.setYRot(serverLevel.getRandom().nextFloat() * 360.0F);
            serverLevel.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
    }

    public static void runSoulfireAura(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double attackTime = tag.getDouble("attackTime");
        if (attackTime >= 75.0) {
            entity.discard();
            return;
        }
        if (attackTime > 32.0) {
            // 用单次竖直 AABB 查询 LivingEntity 替代原版 15 次全实体扫描排序
            AABB pillar = new AABB(x - 0.5, y, z - 0.5, x + 0.5, y + 7.5, z + 0.5);
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.IN_FIRE, entity, null);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, pillar)) {
                if (victim == entity || victim.getType().is(TAG_MOURNERS) || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                victim.hurt(ds, 4.0F);
                victim.setSecondsOnFire(10);
            }
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 3.0, z, 2, 0.16, 2.0, 0.16, 0.002);
        }
        tag.putDouble("attackTime", attackTime + 1.0);
    }

    public static void runSoulfireAttack(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double attackTime = tag.getDouble("attackTime");
        if (attackTime > 50.0) {
            entity.discard();
            return;
        }
        double delay = tag.getDouble("AuraDelay");
        if (delay > 0.0) {
            tag.putDouble("AuraDelay", delay - 1.0);
            return;
        }
        tag.putDouble("attackTime", attackTime + 1.0);
        double offset = tag.getDouble("offset");
        double sampleY = offset > 0.0 ? Mth.nextDouble(serverLevel.getRandom(), y, y + offset) : y;
        Vec3 center = new Vec3(x, sampleY, z);
        DamageSource ds = makeDamageSource(serverLevel, DamageTypes.IN_FIRE, entity, null);
        for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(0.75))) {
            if (victim == entity || victim.getType().is(TAG_MOURNERS) || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                continue;
            }
            victim.hurt(ds, 6.0F);
            victim.setSecondsOnFire(10);
        }
        offset += 0.16;
        tag.putDouble("offset", offset);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + offset / 2.0, z, 6, 0.16, offset / 4.0, 0.16, 0.032);
    }

    public static void runLiberatorGive(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(x, y, z) <= 1024.0) {
                IterBugFixHelper.safeGrantAdvancement(player, "iter_rpg:liberator");
            }
        }
    }

    public static void runInsatiableAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        RandomSource rand = serverLevel.getRandom();
        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        boolean hasNearTarget = target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0;
        if (hasNearTarget) {
            tag.putDouble("timer", tag.getDouble("timer") + 1.0);
        }

        // 仅当 Boss 脚下卡进实心块且头顶两格有空间时轻抬脱困，防止头顶有屋顶时穿墙升天
        BlockPos feetPos = BlockPos.containing(x, y, z);
        if (serverLevel.getBlockState(feetPos).canOcclude()
                && !serverLevel.getBlockState(feetPos.above()).canOcclude()
                && !serverLevel.getBlockState(feetPos.above(2)).canOcclude()) {
            entity.teleportTo(x, y + 0.25, z);
        }

        if (tag.getDouble("timer") >= tag.getDouble("cooldown")) {
            tag.putDouble("timer", 0.0);
            if (serverLevel.getNearestPlayer(x, y, z, 32.0, false) != null) {
                double decide = tag.getDouble("decide");
                if (decide == 0.0) {
                    tag.putDouble("decide", 1.0);
                    tag.putBoolean("vomitAttack", true);
                    if (entity instanceof LivingEntity lv) {
                        lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false));
                    }
                    if (entity instanceof InsatiableEntity ins) {
                        ins.setAnimation("animation.insatiable.vomit");
                    }
                    tag.putDouble("cooldown", 64.0);
                } else if (decide == 1.0) {
                    tag.putDouble("decide", 2.0);
                    BlockState below = serverLevel.getBlockState(BlockPos.containing(x, y - 1.0, z));
                    if (!below.is(TAG_DIRT) && !below.is(TAG_ANIMALS_SPAWNABLE) && !below.is(TAG_SAND)) {
                        Vec3 look = entity.getLookAngle();
                        entity.setDeltaMovement(new Vec3(look.x * 1.5, 0.16, look.z * 1.5));
                        tag.putDouble("cooldown", 16.0);
                    } else if (hasNearTarget) {
                        tag.putBoolean("diveState", true);
                        if (entity instanceof LivingEntity lv) {
                            lv.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 36, 4, false, false));
                        }
                        if (entity instanceof InsatiableEntity ins) {
                            ins.setAnimation("animation.insatiable.dive-in");
                        }
                        tag.putDouble("cooldown", 80.0);
                    }
                } else if (decide == 2.0) {
                    if (entity instanceof InsatiableEntity ins) {
                        ins.setAnimation("animation.insatiable.throw");
                    }
                    tag.putDouble("decide", 3.0);
                    tag.putBoolean("blobthrow", true);
                    tag.putDouble("cooldown", 32.0);
                    if (entity instanceof LivingEntity lv) {
                        lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false));
                    }
                } else if (decide == 3.0) {
                    if (entity instanceof InsatiableEntity ins) {
                        ins.setAnimation("animation.insatiable.blobs");
                    }
                    tag.putDouble("decide", 4.0);
                    tag.putBoolean("blobscatter", true);
                    tag.putDouble("cooldown", 64.0);
                    if (entity instanceof LivingEntity lv) {
                        lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 64, 4, false, false));
                    }
                } else if (decide == 4.0) {
                    tag.putDouble("decide", 5.0);
                    Vec3 center = new Vec3(x, y, z);
                    int drownedCount = serverLevel.getEntitiesOfClass(Drowned.class, new AABB(center, center).inflate(24.0)).size();
                    if (drownedCount < 3) {
                        int count = Mth.nextInt(rand, 3, 4);
                        for (int i = 0; i < count; i++) {
                            Entity spawned = EntityType.DROWNED.spawn(serverLevel, BlockPos.containing(x, y + 0.16, z), MobSpawnType.MOB_SUMMONED);
                            if (spawned != null) {
                                spawned.setYRot(rand.nextFloat() * 360.0F);
                                spawned.setDeltaMovement(new Vec3(
                                        Mth.nextDouble(rand, -0.16, 0.16),
                                        Mth.nextDouble(rand, 0.0, 0.25),
                                        Mth.nextDouble(rand, -0.16, 0.16)
                                ));
                            }
                        }
                    }
                } else {
                    tag.putDouble("decide", 0.0);
                    Vec3 look = entity.getLookAngle();
                    entity.setDeltaMovement(new Vec3(look.x * 1.5, 0.16, look.z * 1.5));
                    tag.putDouble("cooldown", 16.0);
                }
            }
        }

        if (tag.getBoolean("vomitAttack")) {
            tag.putBoolean("blobthrow", false);
            tag.putBoolean("blobscatter", false);
            tag.putBoolean("diveState", false);
            double frame = tag.getDouble("frame") + 1.0;
            tag.putDouble("frame", frame);
            if (frame >= 17.0) {
                tag.putDouble("frame", 0.0);
                tag.putBoolean("vomitAttack", false);
                int count = Mth.nextInt(rand, 5, 6);
                Vec3 look = entity.getLookAngle();
                for (int i = 0; i < count; i++) {
                    spawnDropletProjectile(serverLevel, entity, entity.getX(), entity.getEyeY() - 0.1, entity.getZ(),
                            look.x, look.y, look.z, (float) Mth.nextDouble(rand, 1.0, 2.0), 8.0F, 6.0);
                }
            }
        }

        if (tag.getBoolean("diveState")) {
            tag.putBoolean("vomitAttack", false);
            tag.putBoolean("blobthrow", false);
            tag.putBoolean("blobscatter", false);
            double frame = tag.getDouble("frame") + 1.0;
            tag.putDouble("frame", frame);
            if (frame == 30.0) {
                int count = Mth.nextInt(rand, 8, 12);
                for (int i = 0; i < count; i++) {
                    spawnDropletProjectile(serverLevel, entity, x, y, z, 0.0, 1.0, 0.0,
                            (float) Mth.nextDouble(rand, 0.3, 0.8), 50.0F, 6.0);
                }
            }
            if (frame == 32.0 && entity instanceof LivingEntity lv) {
                lv.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 32, 0, false, false));
                lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false));
            }
            if (frame == 36.0 && hasNearTarget) {
                entity.teleportTo(
                        entity.getX() + (target.getX() - entity.getX()) * 0.75,
                        (entity.getY() + target.getY()) / 2.0,
                        entity.getZ() + (target.getZ() - entity.getZ()) * 0.75
                );
            }
            if (frame >= 48.0) {
                if (entity instanceof LivingEntity lv) {
                    IterBugFixHelper.safeRemoveEffect(lv, MobEffects.INVISIBILITY);
                }
                if (entity instanceof InsatiableEntity ins) {
                    ins.setAnimation("animation.insatiable.dive-out");
                }
                int count = Mth.nextInt(rand, 8, 12);
                for (int i = 0; i < count; i++) {
                    spawnDropletProjectile(serverLevel, entity, x, y, z, 0.0, 1.0, 0.0,
                            (float) Mth.nextDouble(rand, 0.3, 0.8), 50.0F, 6.0);
                }
                tag.putBoolean("diveState", false);
                tag.putDouble("frame", 0.0);
            }
        }

        if (tag.getBoolean("blobthrow")) {
            tag.putBoolean("diveState", false);
            tag.putBoolean("vomitAttack", false);
            tag.putBoolean("blobscatter", false);
            double frame = tag.getDouble("frame") + 1.0;
            tag.putDouble("frame", frame);
            if (frame >= 12.0) {
                tag.putDouble("frame", 0.0);
                tag.putBoolean("blobthrow", false);
                Vec3 look = entity.getLookAngle();
                if (Mth.nextInt(rand, 1, 2) == 2) {
                    Entity salmon = EntityType.SALMON.spawn(serverLevel, BlockPos.containing(x, y + 0.9, z), MobSpawnType.MOB_SUMMONED);
                    if (salmon != null) {
                        salmon.setDeltaMovement(look.x * 1.5, look.y * 1.5, look.z * 1.5);
                    }
                } else {
                    for (int i = 1; i <= 5; i++) {
                        Entity blob = IterRpgModEntities.BLOB.get().spawn(serverLevel, BlockPos.containing(x, y + 0.9, z), MobSpawnType.MOB_SUMMONED);
                        if (blob != null) {
                            blob.setYRot(rand.nextFloat() * 360.0F);
                            blob.setDeltaMovement(new Vec3(
                                    look.x * i * Mth.nextInt(rand, 0, 1),
                                    look.y * i * Mth.nextInt(rand, 0, 1),
                                    look.z * i * Mth.nextInt(rand, 0, 1)
                            ));
                            blob.getPersistentData().putBoolean("IsFriendly", false);
                            blob.getPersistentData().putString("owner", entity.getStringUUID());
                            blob.getPersistentData().putDouble("deathtime", Mth.nextInt(rand, 48, 64));
                        }
                    }
                }
            }
        }

        if (tag.getBoolean("blobscatter")) {
            tag.putBoolean("diveState", false);
            tag.putBoolean("vomitAttack", false);
            tag.putBoolean("blobthrow", false);
            double frame = tag.getDouble("frame") + 1.0;
            tag.putDouble("frame", frame);
            if (frame >= 28.0) {
                tag.putDouble("frame", 0.0);
                tag.putBoolean("blobscatter", false);
                for (int i = 0; i < 16; i++) {
                    Entity blob = IterRpgModEntities.BLOB.get().spawn(serverLevel, BlockPos.containing(x, y + 0.9, z), MobSpawnType.MOB_SUMMONED);
                    if (blob != null) {
                        blob.setYRot(rand.nextFloat() * 360.0F);
                        blob.setDeltaMovement(new Vec3(
                                Mth.nextDouble(rand, -1.25, 1.25),
                                Mth.nextDouble(rand, 1.0, 2.0),
                                Mth.nextDouble(rand, -1.25, 1.25)
                        ));
                        blob.getPersistentData().putBoolean("IsFriendly", false);
                        blob.getPersistentData().putString("owner", entity.getStringUUID());
                        blob.getPersistentData().putDouble("deathtime", Mth.nextInt(rand, 64, 128));
                    }
                }
            }
        }
    }

    private static void spawnDropletProjectile(ServerLevel level, Entity owner, double x, double y, double z,
                                               double dx, double dy, double dz, float speed, float inaccuracy, double damage) {
        DropletProjectileProjectileEntity drop = new DropletProjectileProjectileEntity(
                IterRpgModEntities.DROPLET_PROJECTILE_PROJECTILE.get(), level);
        if (owner != null) {
            drop.setOwner(owner);
        }
        drop.setBaseDamage(damage);
        drop.setKnockback(0);
        drop.setSilent(true);
        drop.setPos(x, y, z);
        drop.shoot(dx, dy, dz, speed, inaccuracy);
        level.addFreshEntity(drop);
    }

    public static void runInsatiableSpawned(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel) || entity == null) {
            return;
        }
        if (entity instanceof LivingEntity lv) {
            lv.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 5, 5, false, false));
            lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 5, false, false));
        }
        if (entity instanceof InsatiableEntity ins) {
            ins.setAnimation("animation.insatiable.spawn");
        }
        entity.getPersistentData().putDouble("cooldown", 80.0);
        entity.getPersistentData().putDouble("decide", 0.0);
        IterRpgMod.queueServerWork(1, () -> {
            if (!entity.isAlive() || entity.isRemoved()) {
                return;
            }
            if (entity instanceof LivingEntity lv) {
                lv.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 5, false, false));
            }
            if (entity instanceof InsatiableEntity ins) {
                ins.setAnimation("animation.insatiable.spawn");
            }
            entity.getPersistentData().putDouble("cooldown", 80.0);
            entity.getPersistentData().putDouble("decide", 0.0);
        });
    }

    public static void runInsatiableSummon(LevelAccessor world, double x, double y, double z, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (getDimension(serverLevel) != Level.OVERWORLD
                || !serverLevel.canSeeSkyFromBelowWater(BlockPos.containing(x, y, z))
                || !serverLevel.getEntitiesOfClass(InsatiableEntity.class, AABB.ofSize(new Vec3(x, y, z), 128.0, 128.0, 128.0)).isEmpty()) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        playServerSound(serverLevel, x + Mth.nextDouble(rand, -4.0, 4.0), y, z + Mth.nextDouble(rand, -4.0, 4.0),
                "entity.drowned.ambient", SoundSource.HOSTILE, 1.0F, 0.5F);
        playServerSound(serverLevel, x + Mth.nextDouble(rand, -4.0, 4.0), y, z + Mth.nextDouble(rand, -4.0, 4.0),
                "entity.drowned.ambient_water", SoundSource.HOSTILE, 1.0F, 0.8F);

        boolean validBiome = false;
        for (int i = 0; i < 32; i++) {
            BlockPos check = BlockPos.containing(
                    x + Mth.nextDouble(rand, -16.0, 16.0),
                    y + Mth.nextDouble(rand, -2.0, 2.0),
                    z + Mth.nextDouble(rand, -16.0, 16.0));
            if (serverLevel.getBiome(check).is(TAG_INSATIABLE_LAIR)) {
                validBiome = true;
                break;
            }
        }
        if (!validBiome) {
            return;
        }

        // 先尝试找到地面成功生成 Boss，成功后再消耗非创造模式玩家的召唤物品
        for (int i = 0; i < 32; i++) {
            double xrand = x + Mth.nextDouble(rand, -10.0, 10.0);
            double zrand = z + Mth.nextDouble(rand, -10.0, 10.0);
            int topY = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) xrand, (int) zrand);
            if (!serverLevel.getBlockState(BlockPos.containing(xrand, topY - 1, zrand)).canOcclude()) {
                continue;
            }
            Entity spawned = IterRpgModEntities.INSATIABLE.get()
                    .spawn(serverLevel, BlockPos.containing(xrand, topY, zrand), MobSpawnType.MOB_SUMMONED);
            if (spawned == null) {
                continue;
            }
            spawned.setYRot((float) Mth.nextDouble(rand, -100.0, 100.0));
            spawned.setYBodyRot((float) Mth.nextDouble(rand, -100.0, 100.0));
            spawned.setYHeadRot((float) Mth.nextDouble(rand, -100.0, 100.0));
            spawned.setXRot((float) Mth.nextDouble(rand, -100.0, 100.0));
            spawned.setDeltaMovement(0.0, 0.0, 0.0);

            for (int b = 0; b < 2; b++) {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
                if (bolt != null) {
                    bolt.moveTo(Vec3.atBottomCenterOf(BlockPos.containing(
                            xrand + Mth.nextDouble(rand, -4.0, 4.0), topY, zrand + Mth.nextDouble(rand, -4.0, 4.0))));
                    bolt.setVisualOnly(true);
                    serverLevel.addFreshEntity(bolt);
                }
            }
            if (!serverLevel.getLevelData().isRaining() && !serverLevel.getLevelData().isThundering()) {
                serverLevel.getLevelData().setRaining(true);
            }
            Player caller = serverLevel.getNearestPlayer(x, y, z, 4.0, false);
            if (itemstack != null && !itemstack.isEmpty() && (caller == null || !caller.getAbilities().instabuild)) {
                itemstack.shrink(1);
            }
            break;
        }
    }

    // ==================== 6. 元素怪与飞行行为 ====================

    public static void runElementalFlightBehaviour(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        boolean farAbove = true;
        for (int i = 0; i < 4; i++) {
            BlockPos check = BlockPos.containing(
                    entity.getX() + Mth.nextDouble(rand, -1.0, 1.0),
                    entity.getY() - i,
                    entity.getZ() + Mth.nextDouble(rand, -1.0, 1.0));
            BlockState state = serverLevel.getBlockState(check);
            if (state.getBlock() instanceof LiquidBlock || state.isFaceSturdy(serverLevel, check, Direction.UP)) {
                farAbove = false;
                break;
            }
        }

        // O(1) 目标检查替代 32^3 全实体排序
        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        boolean above = target != null && target.isAlive()
                && entity.distanceToSqr(target) <= 256.0
                && target.getY() >= entity.getY() - 1.0;

        if (farAbove && !above) {
            entity.getPersistentData().putBoolean("flying", false);
            entity.setNoGravity(false);
            entity.setDeltaMovement(new Vec3(0.0, -0.025, 0.0));
        } else {
            entity.getPersistentData().putBoolean("flying", true);
            entity.setNoGravity(true);
        }
    }

    public static void runAirElementalAttack(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        AirElementalPoofProcedure.execute(serverLevel, x, y, z, entity);
        runElementalFlightBehaviour(serverLevel, x, y, z, entity);

        CompoundTag tag = entity.getPersistentData();
        RandomSource rand = serverLevel.getRandom();
        if (tag.getDouble("attack") >= 75.0) {
            tag.putDouble("attack", 0.0);
            serverLevel.sendParticles(ParticleTypes.POOF, x, y + 0.4, z, 32, 0.25, 0.25, 0.25, 0.05);
            if (Mth.nextInt(rand, 1, 2) == 1) {
                Entity swirl = IterRpgModEntities.WINDSWIRL.get().spawn(serverLevel,
                        BlockPos.containing(entity.getX(), entity.getY() + 0.6, entity.getZ()), MobSpawnType.MOB_SUMMONED);
                if (swirl != null) {
                    swirl.setYRot(rand.nextFloat() * 360.0F);
                    swirl.getPersistentData().putString("type", "at_player");
                    swirl.getPersistentData().putDouble("deathtime", 320.0);
                    swirl.getPersistentData().putDouble("timer", 0.0);
                }
            } else {
                Vec3 look = entity.getLookAngle();
                for (int i = 0; i < 3; i++) {
                    HomingZapEntity zap = new HomingZapEntity(IterRpgModEntities.HOMING_ZAP.get(), serverLevel);
                    zap.setOwner(entity);
                    zap.setBaseDamage(1.0);
                    zap.setKnockback(0);
                    zap.setSilent(true);
                    zap.setPos(entity.getX(), entity.getEyeY() - 0.1, entity.getZ());
                    zap.shoot(look.x, look.y, look.z, 0.75F, 200.0F);
                    serverLevel.addFreshEntity(zap);
                }
            }
        } else {
            if (hasNearbySurvivalPlayer(serverLevel, x, y, z, 12.0)) {
                tag.putDouble("attack", tag.getDouble("attack") + 1.0);
            }
        }
    }

    private static boolean hasNearbySurvivalPlayer(ServerLevel level, double x, double y, double z, double radius) {
        Vec3 center = new Vec3(x, y, z);
        for (Player player : level.getEntitiesOfClass(Player.class, new AABB(center, center).inflate(radius))) {
            if (player.isAlive() && IterBugFixHelper.isSurvivalOrAdventure(player)) {
                return true;
            }
        }
        return false;
    }

    public static void runEarthElementalAttack(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        runElementalFlightBehaviour(serverLevel, x, y, z, entity);
        CompoundTag tag = entity.getPersistentData();
        RandomSource rand = serverLevel.getRandom();

        if (tag.getDouble("attack") >= 80.0) {
            tag.putDouble("attack", 0.0);
            double chosen = tag.getDouble("attackchosen");
            int attackType;
            if (chosen == 0.0) {
                tag.putDouble("attackchosen", 1.0);
                attackType = 1;
            } else if (chosen == 1.0) {
                tag.putDouble("attackchosen", 2.0);
                attackType = 2;
            } else {
                tag.putDouble("attackchosen", 0.0);
                attackType = 3;
            }

            if (attackType == 1) {
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_LEAF.get(), x, y + 0.4, z, 32, 0.25, 0.25, 0.25, 0.05);
                Vec3 center = new Vec3(x, y, z);
                int existingVines = serverLevel.getEntitiesOfClass(ForestVinesEntity.class, new AABB(center, center).inflate(18.0)).size();
                if (existingVines < 16) {
                    int remainingBudget = 16 - existingVines;
                    for (Player player : serverLevel.getEntitiesOfClass(Player.class, new AABB(center, center).inflate(12.0))) {
                        if (!player.isAlive() || !IterBugFixHelper.isSurvivalOrAdventure(player)) {
                            continue;
                        }
                        for (int i = 0; i < 8 && remainingBudget > 0; i++) {
                            double xpos = Mth.nextDouble(rand, -6.0, 6.0);
                            double zpos = Mth.nextDouble(rand, -6.0, 6.0);
                            Double yspawn = findGroundOffset(serverLevel, player.getX() + xpos, player.getY(), player.getZ() + zpos);
                            if (yspawn != null) {
                                Entity vine = IterRpgModEntities.FOREST_VINES.get().spawn(serverLevel,
                                        BlockPos.containing(player.getX() + xpos, Math.floor(player.getY() + yspawn), player.getZ() + zpos),
                                        MobSpawnType.MOB_SUMMONED);
                                if (vine != null) {
                                    vine.setYRot(rand.nextFloat() * 360.0F);
                                    remainingBudget--;
                                }
                                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_LEAF.get(),
                                        player.getX() + xpos, player.getY() + yspawn + 0.2, player.getZ() + zpos, 6, 0.25, 0.5, 0.25, 0.25);
                            }
                        }
                    }
                }
            } else if (attackType == 2) {
                for (int i = 0; i < 3; i++) {
                    double xpos = Mth.nextDouble(rand, -3.0, 3.0);
                    double zpos = Mth.nextDouble(rand, -3.0, 3.0);
                    Double yspawn = findGroundOffset(serverLevel, entity.getX() + xpos, entity.getY(), entity.getZ() + zpos);
                    if (yspawn != null) {
                        Entity boulder = IterRpgModEntities.EARTH_BOULDER.get().spawn(serverLevel,
                                BlockPos.containing(entity.getX() + xpos, Math.floor(entity.getY() + yspawn) + 0.1, entity.getZ() + zpos),
                                MobSpawnType.MOB_SUMMONED);
                        if (boulder != null) {
                            boulder.setYRot(rand.nextFloat() * 360.0F);
                            boulder.getPersistentData().putBoolean("friendly", false);
                            boulder.getPersistentData().putDouble("ascend", Mth.nextDouble(rand, 2.5, 4.0));
                            boulder.getPersistentData().putDouble("lifetime", 0.0);
                        }
                        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                                entity.getX() + xpos, entity.getY() + yspawn + 0.2, entity.getZ() + zpos, 2, 0.25, 0.5, 0.25, 0.0025);
                    }
                }
            } else {
                boolean hasFloor = false;
                for (int i = 0; i < 10; i++) {
                    BlockPos p = BlockPos.containing(x, y - i, z);
                    if (serverLevel.getBlockState(p).isFaceSturdy(serverLevel, p, Direction.UP)) {
                        hasFloor = true;
                        break;
                    }
                }
                if (hasFloor) {
                    tag.putDouble("slam", 1.0);
                    entity.setDeltaMovement(new Vec3(0.0, 0.2, 0.0));
                    IterRpgMod.queueServerWork(10, () -> {
                        if (!entity.isAlive() || entity.isRemoved()) {
                            return;
                        }
                        entity.setDeltaMovement(new Vec3(0.0, -1.0, 0.0));
                        IterRpgMod.queueServerWork(20, () -> {
                            if (entity.isAlive() && !entity.isRemoved() && entity.getPersistentData().getDouble("slam") >= 1.0) {
                                entity.getPersistentData().putDouble("slam", 2.0);
                            }
                        });
                    });
                }
            }
        } else if (hasNearbySurvivalPlayer(serverLevel, x, y, z, 12.0)) {
            tag.putDouble("attack", tag.getDouble("attack") + 1.0);
        }

        double slam = tag.getDouble("slam");
        if (slam >= 1.0) {
            serverLevel.sendParticles(ParticleTypes.CRIT, x, y, z, 2, 0.2, 0.2, 0.2, 0.0);
        }
        if (slam >= 2.0) {
            entity.setDeltaMovement(new Vec3(0.0, -0.3, 0.0));
        }
        BlockPos under = BlockPos.containing(x, y - 0.1, z);
        if (slam >= 1.0 && serverLevel.getBlockState(under).isFaceSturdy(serverLevel, under, Direction.UP)) {
            tag.putDouble("slam", 0.0);
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            serverLevel.sendParticles(ParticleTypes.CRIT, x, y, z, 16, 1.0, 0.0, 1.0, 0.0);
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 6, 1.0, 0.2, 1.0, 0.05);
            serverLevel.sendParticles(ParticleTypes.ASH, x, y, z, 16, 1.0, 0.0, 1.0, 0.0);
            playServerSound(serverLevel, x, y, z, "block.calcite.break", SoundSource.HOSTILE, 1.0F, 1.0F);
            playServerSound(serverLevel, x, y, z, "block.stone.break", SoundSource.HOSTILE, 1.0F, 1.0F);
            playServerSound(serverLevel, x, y, z, "block.rooted_dirt.break", SoundSource.HOSTILE, 1.0F, 1.0F);

            // 移除矛盾的 onGround() 判定，改为对 LivingEntity 造成带攻击者归属的冲击伤害，不再对每个掉落物单独引爆
            Vec3 center = new Vec3(x, y, z);
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.MOB_ATTACK, entity, entity);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(4.0))) {
                if (victim == entity || victim.getType().is(IterBugFixHelper.ELEMENTALS) || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                victim.hurt(ds, 6.0F);
            }
        }
    }

    private static Double findGroundOffset(ServerLevel level, double gx, double baseY, double gz) {
        Double found = null;
        for (int dy = -4; dy < 4; dy++) {
            BlockPos airPos = BlockPos.containing(gx, baseY + dy, gz);
            BlockPos groundPos = BlockPos.containing(gx, Math.round(baseY + dy - 1.0), gz);
            if (level.isEmptyBlock(airPos) && level.getBlockState(groundPos).canOcclude()) {
                found = (double) dy;
            }
        }
        return found;
    }

    public static void runFireElementalSmoke(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        if (Mth.nextInt(rand, 1, 2) == 1) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + entity.getBbHeight() / 2.0, z, 1, 0.2, 0.5, 0.2, 0.0);
        } else {
            serverLevel.sendParticles(ParticleTypes.FLAME, x, y + entity.getBbHeight() / 2.0, z, 1, 0.2, 0.5, 0.2, 0.01);
        }
        WaterDamageProcedure.execute(serverLevel, entity);
        runElementalFlightBehaviour(serverLevel, x, y, z, entity);

        CompoundTag tag = entity.getPersistentData();
        if (tag.getDouble("attack") >= 80.0) {
            tag.putDouble("attack", 0.0);
            double attackType = tag.getDouble("attacktype");
            if (attackType >= 2.0) {
                tag.putDouble("burningground", 60.0);
                tag.putDouble("attacktype", 0.0);
            } else {
                if (attackType == 0.0) {
                    Vec3 look = entity.getLookAngle();
                    for (int i = 0; i < 5; i++) {
                        spawnElementalFireball(serverLevel, entity, entity.getX(), entity.getEyeY() - 0.1, entity.getZ(),
                                look.x, look.y, look.z, 1.0F, 25.0F, 5.0, 0, true);
                    }
                } else if (attackType == 1.0) {
                    for (int i = 0; i < 8; i++) {
                        spawnElementalFireball(serverLevel, entity, entity.getX(), entity.getY(), entity.getZ(),
                                Mth.nextDouble(rand, -0.25, 0.25), Mth.nextDouble(rand, 0.5, 1.0), Mth.nextDouble(rand, -0.25, 0.25),
                                0.4F, 15.0F, 5.0, 0, true);
                    }
                }
                tag.putDouble("attacktype", attackType + 1.0);
            }
        } else {
            LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
            if (target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0) {
                tag.putDouble("attack", tag.getDouble("attack") + 1.0);
            }
        }

        double burningGround = tag.getDouble("burningground");
        if (burningGround >= 1.0) {
            Vec3 look = entity.getLookAngle();
            entity.setDeltaMovement(new Vec3(look.x / 4.0, -0.25, look.z / 4.0));
            BlockPos pos = BlockPos.containing(entity.getX(), entity.getY(), entity.getZ());
            BlockPos below = pos.below();
            if (isMobGriefingAllowed(serverLevel)
                    && serverLevel.isEmptyBlock(pos)
                    && serverLevel.getBlockState(below).isFaceSturdy(serverLevel, below, Direction.UP)) {
                serverLevel.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
            }
            tag.putDouble("burningground", burningGround - 1.0);
        }
    }

    public static void runFireElementalBurst(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        // 修复 MCR-54：提前采样火球数量
        int count = Mth.nextInt(rand, 8, 12);
        for (int i = 0; i < count; i++) {
            spawnElementalFireball(serverLevel, null, x, y + 0.5, z,
                    Mth.nextDouble(rand, -0.25, 0.25), 1.0, Mth.nextDouble(rand, -0.25, 0.25),
                    (float) Mth.nextDouble(rand, 0.4, 0.6), 15.0F, 7.0, 1, false);
        }
    }

    private static void spawnElementalFireball(ServerLevel level, Entity owner, double x, double y, double z,
                                               double dx, double dy, double dz, float speed, float inaccuracy,
                                               double damage, int knockback, boolean onFire) {
        FireballProjectileProjectileEntity fb = new FireballProjectileProjectileEntity(
                IterRpgModEntities.FIREBALL_PROJECTILE_PROJECTILE.get(), level);
        if (owner != null) {
            fb.setOwner(owner);
        }
        fb.setBaseDamage(damage);
        fb.setKnockback(knockback);
        fb.setSilent(true);
        if (onFire) {
            fb.setSecondsOnFire(100);
        }
        fb.setPos(x, y, z);
        fb.shoot(dx, dy, dz, speed, inaccuracy);
        level.addFreshEntity(fb);
    }

    public static void runWaterElementalAttack(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        WaterElementalDripProcedure.execute(serverLevel, x, y, z, entity);
        runElementalFlightBehaviour(serverLevel, x, y, z, entity);
        RandomSource rand = serverLevel.getRandom();
        boolean canGrief = isMobGriefingAllowed(serverLevel);

        if (serverLevel.getBlockState(BlockPos.containing(entity.getX(), entity.getY(), entity.getZ())).getBlock() == Blocks.LAVA) {
            entity.hurt(makeDamageSource(serverLevel, DamageTypes.GENERIC, null, null), 10.0F);
            if (entity instanceof LivingEntity lv && lv.getHealth() <= 6.0F) {
                for (int i = 0; i < 16; i++) {
                    serverLevel.sendParticles(ParticleTypes.POOF, x, y + 0.8, z, 6, 1.0, 1.0, 1.0, 0.025);
                    if (canGrief) {
                        BlockPos lp = BlockPos.containing(
                                entity.getX() + Mth.nextDouble(rand, -2.0, 2.0),
                                entity.getY() + Mth.nextDouble(rand, -0.75, 0.75),
                                entity.getZ() + Mth.nextDouble(rand, -2.0, 2.0));
                        if (serverLevel.getBlockState(lp).getBlock() == Blocks.LAVA) {
                            int decide = Mth.nextInt(rand, 1, 3);
                            BlockState replacement = decide == 1 ? Blocks.OBSIDIAN.defaultBlockState()
                                    : (decide == 2 ? Blocks.MAGMA_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState());
                            serverLevel.setBlock(lp, replacement, 3);
                        }
                    }
                }
            }
        }

        if (entity.getRemainingFireTicks() >= 1) {
            entity.clearFire();
            playServerSound(serverLevel, x, y, z, "block.lava.extinguish", SoundSource.HOSTILE, 0.5F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.POOF, x, y + 0.8, z, 16, 0.5, 0.5, 0.5, 0.025);
            entity.hurt(makeDamageSource(serverLevel, DamageTypes.GENERIC, null, null), 4.0F);
            if (canGrief) {
                // 将随机坐标移入循环内，真正检测 6 个周边灭火坐标
                for (int i = 0; i < 6; i++) {
                    BlockPos fp = BlockPos.containing(
                            entity.getX() + Mth.nextDouble(rand, -1.0, 1.0),
                            entity.getY() + Mth.nextDouble(rand, -1.0, 1.0),
                            entity.getZ() + Mth.nextDouble(rand, -1.0, 1.0));
                    if (serverLevel.getBlockState(fp).getBlock() == Blocks.FIRE) {
                        serverLevel.setBlock(fp, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        CompoundTag tag = entity.getPersistentData();
        LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
        boolean hasNearTarget = target != null && target.isAlive() && entity.distanceToSqr(target) <= 256.0;

        if (tag.getDouble("attack") >= 100.0) {
            if (entity.isUnderWater()) {
                tag.putDouble("attack", 40.0);
                if (hasNearTarget) {
                    double d = entity.distanceTo(target);
                    tag.putDouble("waterblast", 30.0);
                    tag.putDouble("xstart", x);
                    tag.putDouble("ystart", y + 1.2);
                    tag.putDouble("zstart", z);
                    tag.putDouble("xfinish", target.getX() + Mth.nextDouble(rand, -0.01, 0.01) * d);
                    tag.putDouble("yfinish", target.getY() + 1.0);
                    tag.putDouble("zfinish", target.getZ() + Mth.nextDouble(rand, -0.01, 0.01) * d);
                }
            } else {
                tag.putDouble("attack", 0.0);
                double attackType = tag.getDouble("attacktype");
                if (attackType >= 1.0) {
                    tag.putDouble("attacktype", 0.0);
                    tag.putDouble("barrage", 20.0);
                } else {
                    Entity blob = IterRpgModEntities.BLOB.get().spawn(serverLevel,
                            BlockPos.containing(entity.getX(), entity.getY() + 0.8, entity.getZ()), MobSpawnType.MOB_SUMMONED);
                    if (blob != null) {
                        blob.setYRot((float) Mth.nextDouble(rand, -360.0, 360.0));
                        Vec3 look = entity.getLookAngle();
                        blob.setDeltaMovement(look.x, look.y, look.z);
                    }
                    tag.putDouble("attacktype", attackType + 1.0);
                }
            }
        } else if (hasNearTarget) {
            tag.putDouble("attack", tag.getDouble("attack") + 1.0);
        }

        double barrage = tag.getDouble("barrage");
        if (barrage >= 1.0) {
            tag.putDouble("barrage", barrage - 1.0);
            Vec3 look = entity.getLookAngle();
            spawnDropletProjectile(serverLevel, entity, entity.getX(), entity.getEyeY() - 0.1, entity.getZ(),
                    look.x, look.y, look.z, (float) Mth.nextDouble(rand, 0.5, 1.0), 15.0F, 1.0);
        }

        double waterblast = tag.getDouble("waterblast");
        if (waterblast >= 1.0) {
            waterblast -= 1.0;
            tag.putDouble("waterblast", waterblast);
            double t = 1.0 - (waterblast - 5.0) / 25.0;
            double sx = tag.getDouble("xstart") + (tag.getDouble("xfinish") - tag.getDouble("xstart")) * t;
            double sy = tag.getDouble("ystart") + (tag.getDouble("yfinish") - tag.getDouble("ystart")) * t;
            double sz = tag.getDouble("zstart") + (tag.getDouble("zfinish") - tag.getDouble("zstart")) * t;
            serverLevel.sendParticles(ParticleTypes.BUBBLE, sx, sy, sz, 4, 0.05, 0.05, 0.05, 0.025);

            Vec3 blastCenter = new Vec3(sx, sy, sz);
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, entity);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(blastCenter, blastCenter).inflate(0.25))) {
                if (victim == entity || victim.getType().is(IterBugFixHelper.ELEMENTALS) || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                victim.hurt(ds, 5.0F);
            }
        }
    }

    public static void runVoidElementalAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        runElementalFlightBehaviour(serverLevel, x, y, z, entity);
        RandomSource rand = serverLevel.getRandom();
        if (Mth.nextInt(rand, 1, 2) == 1) {
            serverLevel.sendParticles(ParticleTypes.PORTAL, x, y + entity.getBbHeight() / 2.0, z, 1, 0.5, 0.5, 0.5, 0.0);
        } else {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_VOID.get(),
                    x, y + entity.getBbHeight() / 2.0, z, 1, 0.5, 0.5, 0.5, 0.0);
        }

        CompoundTag tag = entity.getPersistentData();
        if (tag.getDouble("attack") >= 80.0) {
            tag.putDouble("attack", 0.0);
            for (int i = 0; i < 8; i++) {
                double xpos = Mth.nextDouble(rand, -2.0, 2.0);
                double ypos = Mth.nextDouble(rand, 1.25, 2.5);
                double zpos = Mth.nextDouble(rand, -2.0, 2.0);
                BlockPos pos = BlockPos.containing(entity.getX() + xpos, entity.getY() + ypos, entity.getZ() + zpos);
                if (serverLevel.isEmptyBlock(pos)) {
                    Entity portal = IterRpgModEntities.VOID_PORTAL.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
                    if (portal != null) {
                        portal.setDeltaMovement(0.0, 0.0, 0.0);
                    }
                    serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH,
                            entity.getX() + xpos, entity.getY() + ypos + 0.2, entity.getZ() + zpos, 8, 0.25, 0.5, 0.25, 0.0025);
                    break;
                }
            }
        } else if (hasNearbySurvivalPlayer(serverLevel, x, y, z, 12.0)) {
            tag.putDouble("attack", tag.getDouble("attack") + 1.0);
        }
    }

    public static void runVoidPortalShoot(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        entity.setNoGravity(true);
        if (!(world instanceof ServerLevel serverLevel) || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double charge = tag.getDouble("charge") + 1.0;
        tag.putDouble("charge", charge);

        if (charge >= 90.0) {
            entity.discard();
            return;
        }

        if (charge >= 16.0 && charge <= 35.0) {
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, x, y + entity.getBbHeight() / 2.0, z,
                    2, entity.getBbWidth() / 3.0, entity.getBbHeight() / 3.0, entity.getBbWidth() / 3.0, 0.0);
        }

        if (charge == 25.0 || (charge >= 35.0 && charge <= 75.0)) {
            Vec3 center = new Vec3(x, y, z);
            LivingEntity best = null;
            double bestDistSq = Double.MAX_VALUE;
            for (LivingEntity cand : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(37.5))) {
                if (isPlayerOrAllyTarget(cand)) {
                    double dSq = cand.distanceToSqr(center);
                    if (dSq < bestDistSq) {
                        bestDistSq = dSq;
                        best = cand;
                    }
                }
            }
            if (best == null) {
                return;
            }
            double bx = best.getX();
            double by = best.getY() + best.getBbHeight() / 2.0;
            double bz = best.getZ();

            // 使用 iter_has_target 布尔锁确保首次锁定时直接初始化目标坐标，杜绝原点 (0,0,0) 扫射激光
            if (!tag.getBoolean("iter_has_target") || charge == 25.0) {
                tag.putBoolean("iter_has_target", true);
                tag.putDouble("xtarget", bx);
                tag.putDouble("ytarget", by);
                tag.putDouble("ztarget", bz);
            } else {
                tag.putDouble("xtarget", tag.getDouble("xtarget") + (bx - tag.getDouble("xtarget")) / 30.0);
                tag.putDouble("ytarget", tag.getDouble("ytarget") + (by - tag.getDouble("ytarget")) / 30.0);
                tag.putDouble("ztarget", tag.getDouble("ztarget") + (bz - tag.getDouble("ztarget")) / 30.0);
            }

            double tx = tag.getDouble("xtarget");
            double ty = tag.getDouble("ytarget");
            double tz = tag.getDouble("ztarget");
            entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(tx, ty, tz));

            if (charge >= 35.0) {
                Vec3 start = new Vec3(x, y + entity.getBbHeight() / 2.0, z);
                Vec3 rawEnd = new Vec3(tx, ty, tz);
                Vec3 delta = rawEnd.subtract(start);
                double rawLen = delta.length();
                if (rawLen < 1.0E-4) {
                    return;
                }
                // 按原版约 3.2 倍线段延长，但封顶 36 格并用方块 ClipContext 截断（不再穿墙伤人）
                double beamLen = Math.min(rawLen * 3.2, 36.0);
                Vec3 dir = delta.scale(1.0 / rawLen);
                Vec3 intendedEnd = start.add(dir.scale(beamLen));
                BlockHitResult blockHit = serverLevel.clip(new ClipContext(
                        start, intendedEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
                Vec3 actualEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : intendedEnd;
                double actualLen = start.distanceTo(actualEnd);

                int particles = Math.min(24, Math.max(4, (int) (actualLen * 1.2)));
                for (int i = 1; i <= particles; i++) {
                    double frac = (double) i / particles;
                    Vec3 p = start.lerp(actualEnd, frac);
                    serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.PORTAL_SPARK_PARTICLE.get(),
                            p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
                }

                // 单次沿线段 AABB 查询替代原版每 tick 32 次全实体排序
                AABB beamBox = new AABB(start, actualEnd).inflate(0.75);
                DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, entity);
                for (LivingEntity cand : serverLevel.getEntitiesOfClass(LivingEntity.class, beamBox)) {
                    if (!isPlayerOrAllyTarget(cand)) {
                        continue;
                    }
                    if (cand.getBoundingBox().inflate(0.45).clip(start, actualEnd).isPresent()) {
                        cand.hurt(ds, 5.0F);
                    }
                }
            }
        }
    }

    // ==================== 7. 杂项实体 AI、交互与过程 ====================

    public static void runMudkinAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof TamableAnimal tamable) || !tamable.isAlive()) {
            return;
        }
        CompoundTag tag = tamable.getPersistentData();
        double timer = tag.getDouble("timer");
        if (timer < 45.0) {
            tag.putDouble("timer", timer + 1.0);
            return;
        }
        tag.putDouble("timer", 0.0);
        // 修复未驯服/主人离线时 getOwner() == null 与周边无仇恨生物达成 null == null 的群嘲 Bug
        LivingEntity owner = tamable.getOwner();
        if (owner == null) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.ENTITY_EFFECT, x, y + 1.0, z, 6, 0.8, 0.8, 0.8, 0.0);
        Vec3 center = new Vec3(x, y, z);
        for (Mob mob : serverLevel.getEntitiesOfClass(Mob.class, new AABB(center, center).inflate(10.0))) {
            if (mob != tamable && mob.getTarget() == owner) {
                mob.setTarget(tamable);
            }
        }
    }

    public static void runMudkinDeath(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.FALLING_WATER, x, y + 1.0, z, 16, 0.8, 0.8, 0.8, 0.0);
        serverLevel.sendParticles(ParticleTypes.ENTITY_EFFECT, x, y + 1.0, z, 32, 1.0, 0.8, 1.0, 0.0);
        Vec3 center = new Vec3(x, y, z);
        DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, null, null);
        // 严格限定 LivingEntity 并过滤免伤标签，杜绝炸毁掉落物/画框/展示框
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(4.0))) {
            if (target instanceof Player
                    || target.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)
                    || target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                continue;
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 1, true, true));
            target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 35, 0, true, false));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0, true, false));
            target.hurt(ds, 2.0F);
        }
    }

    public static void runGoblinAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        // 每 20 tick 降频检查一次附近哥布林战士，单次搜索不排序，根除每 tick 5 次扫描与寻路抖动
        if (entity.tickCount % 20 == 0 && entity instanceof Mob mob) {
            Vec3 center = new Vec3(x, y, z);
            List<GoblinWarriorEntity> warriors = serverLevel.getEntitiesOfClass(
                    GoblinWarriorEntity.class, AABB.ofSize(center, 32.0, 32.0, 32.0));
            if (!warriors.isEmpty()) {
                GoblinWarriorEntity nearest = null;
                double minDistSq = Double.MAX_VALUE;
                for (GoblinWarriorEntity w : warriors) {
                    double dSq = w.distanceToSqr(center);
                    if (dSq < minDistSq) {
                        minDistSq = dSq;
                        nearest = w;
                    }
                }
                // 仅当最近的战士距离超出 8 格（16x16x16 半边长）时向其靠拢
                if (nearest != null && minDistSq > 64.0) {
                    RandomSource rand = serverLevel.getRandom();
                    mob.getNavigation().moveTo(
                            nearest.getX() + Mth.nextInt(rand, -4, 4),
                            nearest.getY(),
                            nearest.getZ() + Mth.nextInt(rand, -4, 4),
                            1.0);
                }
            }
        }
        runCoinTimerTick(serverLevel, x, y, z, entity);
    }

    public static void runGoblinHurtAggro(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        tag.putDouble("otcup", 0.0);
        tag.putDouble("war", tag.getDouble("war") + 3000.0);
        Vec3 center = new Vec3(x, y, z);
        for (Mob other : serverLevel.getEntitiesOfClass(Mob.class, new AABB(center, center).inflate(16.0))) {
            if (other != entity && other.getType().is(TAG_GOBLINS)) {
                other.getPersistentData().putDouble("war", other.getPersistentData().getDouble("war") + 3000.0);
            }
        }
    }

    public static void runCoinTimerTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double otcup = tag.getDouble("otcup");
        if (otcup >= 1.0) {
            otcup -= 1.0;
            tag.putDouble("otcup", otcup);
        }
        double war = tag.getDouble("war");
        if (war >= 1.0) {
            war -= 1.0;
            tag.putDouble("war", war);
        }
        if (entity.tickCount % 5 != 0 || otcup > 9600.0 || war > 1.0) {
            return;
        }

        Vec3 pickCenter = new Vec3(x, y + entity.getBbHeight() / 2.0, z);
        boolean picked = false;
        RandomSource rand = serverLevel.getRandom();
        for (ItemEntity itemEnt : serverLevel.getEntitiesOfClass(ItemEntity.class,
                new AABB(pickCenter, pickCenter).inflate(entity.getBbHeight() / 2.0 + 0.5))) {
            ItemStack stack = itemEnt.getItem();
            if (!stack.isEmpty() && stack.is(IterRpgModItems.COIN.get())) {
                serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.COIN_PARTICLE.get(),
                        itemEnt.getX(), itemEnt.getY(), itemEnt.getZ(), 8, 0.0, 0.0, 0.0, 0.25);
                stack.shrink(1);
                if (stack.isEmpty()) {
                    itemEnt.discard();
                }
                tag.putDouble("otcup", tag.getDouble("otcup") + Mth.nextInt(rand, 1200, 3000));
                picked = true;
                break;
            }
        }
        if (picked) {
            for (ServerPlayer player : serverLevel.players()) {
                if (player.distanceToSqr(x, y, z) <= 144.0) {
                    IterBugFixHelper.safeGrantAdvancement(player, "iter_rpg:life_tax");
                }
            }
            Vec3 shareCenter = new Vec3(x, y, z);
            for (Mob goblin : serverLevel.getEntitiesOfClass(Mob.class, new AABB(shareCenter, shareCenter).inflate(16.0))) {
                if (goblin != entity && goblin.getType().is(TAG_GOBLINS)) {
                    double cur = goblin.getPersistentData().getDouble("otcup");
                    goblin.getPersistentData().putDouble("otcup", Math.min(18000.0, cur + Mth.nextInt(rand, 1200, 3000)));
                }
            }
        }
    }

    public static void runDwarfSpawn(Entity entity) {
        if (!(entity instanceof DwarfEntity dwarf) || dwarf.level().isClientSide()) {
            return;
        }
        RandomSource rand = dwarf.getRandom();
        if (dwarf.getEntityData().get(DwarfEntity.DATA_profession) == 0) {
            int prof = Mth.nextInt(rand, 1, 5);
            dwarf.getEntityData().set(DwarfEntity.DATA_profession, prof);
            if (prof == 2) {
                addPermanentModifierSafe(dwarf, Attributes.ARMOR, DWARF_ARMOR_UUID, "dwarf armor", 12.0);
                addPermanentModifierSafe(dwarf, Attributes.ATTACK_DAMAGE, DWARF_DAMAGE_UUID, "dwarf damage", 5.0);
                addPermanentModifierSafe(dwarf, Attributes.MAX_HEALTH, DWARF_HEALTH_UUID, "dwarf health", 5.0);
                // 提高生命上限后补满当前生命，避免矮人战士出生残血
                dwarf.setHealth(dwarf.getMaxHealth());
                dwarf.getEntityData().set(DwarfEntity.DATA_item, Mth.nextInt(rand, 1, 3) == 2 ? "axe" : "sword");
            } else if (prof == 1) {
                dwarf.getEntityData().set(DwarfEntity.DATA_item, "pickaxe");
            }
        }
        if (dwarf.getEntityData().get(DwarfEntity.DATA_color) == 0) {
            dwarf.getEntityData().set(DwarfEntity.DATA_color, Mth.nextInt(rand, 1, 4));
        }
        if (dwarf.getEntityData().get(DwarfEntity.DATA_hair) == 0) {
            dwarf.getEntityData().set(DwarfEntity.DATA_hair, Mth.nextInt(rand, 1, 4));
        }
        if (dwarf.getEntityData().get(DwarfEntity.DATA_beard) == 0) {
            dwarf.getEntityData().set(DwarfEntity.DATA_beard, Mth.nextInt(rand, 1, 4));
        }
        dwarf.getPersistentData().putDouble("tradetimer", 12000.0);
    }

    private static void addPermanentModifierSafe(LivingEntity entity, net.minecraft.world.entity.ai.attributes.Attribute attr,
                                                 UUID uuid, String name, double value) {
        AttributeInstance inst = entity.getAttribute(attr);
        if (inst != null && inst.getModifier(uuid) == null) {
            inst.addPermanentModifier(new AttributeModifier(uuid, name, value, AttributeModifier.Operation.ADDITION));
        }
    }

    public static void runDwarfClick(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
        if (world == null || world.isClientSide() || !(entity instanceof DwarfEntity dwarf) || !(sourceentity instanceof ServerPlayer sp)) {
            return;
        }
        int prof = dwarf.getEntityData().get(DwarfEntity.DATA_profession);
        if (prof == 0 || prof == 2) {
            return;
        }
        String dwarfUuid = dwarf.getStringUUID();
        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            vars.CurrentlyTrading = dwarfUuid;
            vars.syncPlayerVariables(sp);
        });
        BlockPos bpos = BlockPos.containing(x, y, z);
        Component title = IterBugFixConfig.isHardcodedLocalizationEnabled()
                ? Component.translatableWithFallback("gui.iter_rpg.trading_screen.title", "Trading")
                : Component.literal("TradingScreen");
        NetworkHooks.openScreen(sp, new SimpleMenuProvider(
                (id, inv, player) -> new TradingScreenMenu(id, inv, new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(bpos)),
                title
        ), bpos);
    }

    public static void runDwarfAi(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double timer = tag.getDouble("tradetimer");
        if (timer < 12000.0) {
            tag.putDouble("tradetimer", timer + 1.0);
        } else {
            tag.putDouble("tradetimer", 0.0);
            DwarfTradeAssignProcedure.execute(entity);
        }
    }

    public static void runCaltropDamage(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        RandomSource rand = serverLevel.getRandom();
        float hp = entity instanceof LivingEntity lv ? lv.getHealth() : -1.0F;
        double timer = tag.getDouble("timer");
        if (timer >= hp * 640.0F) {
            entity.discard();
            if (Mth.nextInt(rand, 1, 4) != 2) {
                ItemEntity drop = new ItemEntity(serverLevel, x, y, z, new ItemStack(IterRpgModItems.CALTROP.get()));
                drop.setPickUpDelay(10);
                serverLevel.addFreshEntity(drop);
            } else if (Mth.nextInt(rand, 1, 3) != 2) {
                ItemEntity drop = new ItemEntity(serverLevel, x, y, z, new ItemStack(Items.IRON_NUGGET));
                drop.setPickUpDelay(10);
                serverLevel.addFreshEntity(drop);
            }
            // discard 后立即返回，防止同 tick 再次造成伤害
            return;
        }
        tag.putDouble("timer", timer + 1.0);

        double cooldown = tag.getDouble("cooldown");
        if (cooldown > 0.0) {
            cooldown -= 1.0;
            tag.putDouble("cooldown", cooldown);
        }

        if (timer + 1.0 >= 32.0 && cooldown <= 0.0) {
            Vec3 center = new Vec3(x, y, z);
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, null);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(0.15))) {
                if (victim == entity || victim instanceof CaltropThrownEntity || !victim.isAlive()) {
                    continue;
                }
                // 修复原版传入铁蒺藜自身而非踩踏者 entityiterator 的 Bug，且零客户端类引用
                if (victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)
                        || victim.isShiftKeyDown()
                        || IterBugFixHelper.isCreative(victim)
                        || IterBugFixHelper.isSpectator(victim)
                        || victim.getType().is(TAG_ENTITY_HOVERING)
                        || !victim.onGround()) {
                    continue;
                }
                victim.setDeltaMovement(Vec3.ZERO);
                victim.hurtMarked = true;
                tag.putDouble("timer", tag.getDouble("timer") + 1000.0);
                tag.putDouble("cooldown", 10.0);
                float dmg = victim.getType().is(TAG_FORGE_BOSSES)
                        ? 3.0F
                        : (float) (2.0 + Math.log10(victim.getBbWidth() * victim.getBbHeight() + 12.0));
                victim.hurt(ds, dmg);
                break;
            }

            for (CaltropThrownEntity other : serverLevel.getEntitiesOfClass(CaltropThrownEntity.class, new AABB(center, center).inflate(0.12))) {
                if (other != entity) {
                    entity.setDeltaMovement(new Vec3((entity.getX() - other.getX()) / 8.0, 0.0, (entity.getZ() - other.getZ()) / 8.0));
                    break;
                }
            }
        }
    }

    public static void runForestvinesTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double ascend = tag.getDouble("ascend");
        if (ascend > 0.0) {
            ascend -= 0.05;
            tag.putDouble("ascend", ascend);
            entity.teleportTo(x, y + ascend * 0.01, z);
        }

        double lifetime = tag.getDouble("lifetime");
        if (lifetime > -6.0) {
            tag.putDouble("lifetime", lifetime - 1.0);
        } else {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_LEAF.get(), x, y + 0.3, z, 24, 0.25, 0.5, 0.25, 0.025);
            entity.discard();
            return;
        }

        if (entity instanceof LivingEntity lv && lv.getHealth() < lv.getMaxHealth() / 10.0F) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_LEAF.get(), x, y + 0.3, z, 32, 0.25, 0.5, 0.25, 0.025);
            entity.discard();
            return;
        }

        if (ascend <= 3.0) {
            boolean friendly = tag.getBoolean("friendly");
            Vec3 center = new Vec3(x, y + 0.5, z);
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.SWEET_BERRY_BUSH, entity, null);
            for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(0.45))) {
                if (target == entity || target instanceof ForestVinesEntity || target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                if (friendly) {
                    // 修复原版 entityiterator != entityiterator 恒假导致的友好藤蔓 0 伤失效
                    if (target instanceof Player || (target instanceof TamableAnimal tam && tam.isTame())) {
                        continue;
                    }
                    target.hurt(ds, 1.0F);
                } else {
                    if (target.getType().is(IterBugFixHelper.ELEMENTALS)) {
                        continue;
                    }
                    target.hurt(ds, 2.0F);
                }
                IterBugFixHelper.addOrRefreshEffect(target, MobEffects.MOVEMENT_SLOWDOWN, 40, 4, true, false, 15);
            }
        }
    }

    public static void runWindswirlFly(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null || entity.isRemoved()) {
            return;
        }
        if (world.isClientSide()) {
            // 客户端仅负责轻量视觉粒子，并修复 MCR-54 动态随机循环
            RandomSource rand = entity.level().getRandom();
            int count = Mth.nextInt(rand, 2, 3);
            Vec3 vel = entity.getDeltaMovement();
            for (int i = 0; i < count; i++) {
                world.addParticle(ParticleTypes.POOF,
                        entity.getX() + Mth.nextDouble(rand, -0.5, 0.5),
                        entity.getY() + Mth.nextDouble(rand, -0.16, 0.64),
                        entity.getZ() + Mth.nextDouble(rand, -0.5, 0.5),
                        vel.x * -0.5, vel.y * -0.5, vel.z * -0.5);
            }
            return;
        }
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        RandomSource rand = serverLevel.getRandom();
        if (tag.getDouble("setTarget") < 2.0) {
            String type = tag.getString("type");
            if ("at_player".equals(type)) {
                Player nearest = serverLevel.getNearestPlayer(x, y, z, 32.0, false);
                if (nearest == null) {
                    entity.discard();
                    return;
                }
                double xpos = nearest.getX() - entity.getX();
                double ypos = nearest.getY() + 1.0 - entity.getY();
                double zpos = nearest.getZ() - entity.getZ();
                double k = Math.abs(xpos) + Math.abs(ypos) + Math.abs(zpos);
                if (k > 1.0E-6) {
                    xpos /= k;
                    ypos /= k;
                    zpos /= k;
                } else {
                    xpos = 0.0;
                    ypos = 0.1;
                    zpos = 0.0;
                }
                tag.putDouble("speed", 2.0);
                tag.putDouble("deathtime", 200.0);
                tag.putDouble("timer", 0.0);
                tag.putDouble("xVector", xpos);
                tag.putDouble("yVector", ypos);
                tag.putDouble("zVector", zpos);
            } else if ("scatter".equals(type)) {
                double xpos = Mth.nextInt(rand, -4, 4);
                double ypos = Mth.nextInt(rand, -4, 4);
                double zpos = Mth.nextInt(rand, -4, 4);
                double k = Math.abs(xpos) + Math.abs(ypos) + Math.abs(zpos);
                if (k > 1.0E-6) {
                    xpos /= k;
                    ypos /= k;
                    zpos /= k;
                } else {
                    xpos = 1.0;
                    ypos = 0.0;
                    zpos = 0.0;
                }
                tag.putDouble("speed", 1.0);
                tag.putDouble("deathtime", 40.0);
                tag.putDouble("timer", 0.0);
                tag.putDouble("xVector", xpos);
                tag.putDouble("yVector", ypos);
                tag.putDouble("zVector", zpos);
            }
            tag.putDouble("setTarget", 4.0);
            return;
        }

        double timer = tag.getDouble("timer");
        double deathTime = tag.getDouble("deathtime");
        boolean damaged = entity instanceof LivingEntity lv && lv.getHealth() < lv.getMaxHealth();
        if (timer >= deathTime + Mth.nextInt(rand, 4, 10) || damaged) {
            serverLevel.sendParticles(ParticleTypes.POOF, x, y, z, 32, 0.16, 0.16, 0.16, 0.16);
            entity.discard();
            return;
        }

        double speed = tag.getDouble("speed");
        double xvec = tag.getDouble("xVector") * speed;
        double yvec = tag.getDouble("yVector") * speed;
        double zvec = tag.getDouble("zVector") * speed;
        entity.setDeltaMovement(new Vec3(xvec / 4.0, yvec / 4.0, zvec / 4.0));
        tag.putDouble("timer", timer + 1.0);
        if ("at_player".equals(tag.getString("type"))) {
            tag.putDouble("speed", speed * 0.995);
        }

        // 修复标签命名空间 iter_rpg:player_allies -> forge:player_allies，消除 MCR-03 并按击退抗性收敛击飞
        Vec3 center = new Vec3(x, y, z);
        DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, null);
        for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(1.0))) {
            if (!isPlayerOrAllyTarget(target)) {
                continue;
            }
            if (target.hurt(ds, 4.0F)) {
                double resist = Math.max(0.0, Math.min(1.0,
                        IterBugFixHelper.safeGetAttributeValue(target, Attributes.KNOCKBACK_RESISTANCE, 0.0)));
                double scale = 1.0 - resist;
                if (scale > 0.05) {
                    target.setDeltaMovement(new Vec3(
                            Mth.nextDouble(rand, -0.64, 0.64) * scale,
                            0.64 * scale,
                            Mth.nextDouble(rand, -0.64, 0.64) * scale));
                    target.hurtMarked = true;
                }
            }
        }
    }

    public static void runEarthBoulderTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null || entity.isRemoved()) {
            return;
        }
        if (world.isClientSide()) {
            RandomSource rand = entity.level().getRandom();
            Vec3 vel = entity.getDeltaMovement();
            for (int i = 0; i < 2; i++) {
                world.addParticle(ParticleTypes.CRIT,
                        x + Mth.nextDouble(rand, -0.5, 0.5),
                        y + Mth.nextDouble(rand, -0.16, 0.64),
                        z + Mth.nextDouble(rand, -0.5, 0.5),
                        vel.x * -0.2, vel.y * -0.2, vel.z * -0.2);
            }
            return;
        }
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        RandomSource rand = serverLevel.getRandom();
        double ascend = tag.getDouble("ascend");
        if (ascend > 0.0) {
            ascend -= 0.05;
            tag.putDouble("ascend", ascend);
            entity.setDeltaMovement(new Vec3(0.0, ascend * 0.025, 0.0));
        }

        double lifetime = tag.getDouble("lifetime");
        if (lifetime == 32.0) {
            if (!tag.getBoolean("friendly")) {
                Player nearest = serverLevel.getNearestPlayer(x, y, z, 32.0, false);
                if (nearest == null) {
                    playServerSound(serverLevel, x, y, z, "block.basalt.break", SoundSource.HOSTILE, 1.0F, 1.0F);
                    entity.discard();
                    return;
                }
                double xpos = nearest.getX() - entity.getX();
                double ypos = nearest.getY() + 1.0 - entity.getY();
                double zpos = nearest.getZ() - entity.getZ();
                double k = Math.abs(xpos) + Math.abs(ypos) + Math.abs(zpos);
                if (k > 1.0E-6) {
                    tag.putDouble("xVector", xpos / k);
                    tag.putDouble("yVector", ypos / k);
                    tag.putDouble("zVector", zpos / k);
                } else {
                    tag.putDouble("xVector", 0.0);
                    tag.putDouble("yVector", 0.0);
                    tag.putDouble("zVector", 1.0);
                }
            } else {
                Entity owner = findEntityByUuidString(serverLevel, tag.getString("owner"));
                if (owner != null) {
                    Vec3 look = owner.getLookAngle();
                    tag.putDouble("xVector", look.x);
                    tag.putDouble("yVector", look.y);
                    tag.putDouble("zVector", look.z);
                }
            }
        }

        if (lifetime > 150.0) {
            playServerSound(serverLevel, x, y, z, "block.basalt.break", SoundSource.HOSTILE, 1.0F, 1.0F);
            entity.discard();
            return;
        }
        lifetime += 1.0;
        tag.putDouble("lifetime", lifetime);

        if (lifetime > 20.0 && serverLevel.getBlockState(BlockPos.containing(
                x + Mth.nextDouble(rand, -0.5, 0.5),
                y + Mth.nextDouble(rand, -0.25, 1.25),
                z + Mth.nextDouble(rand, -0.5, 0.5))).canOcclude()) {
            playServerSound(serverLevel, x, y, z, "block.basalt.break", SoundSource.HOSTILE, 1.0F, 1.0F);
            entity.discard();
            return;
        }

        if (lifetime >= 33.0) {
            double xv = tag.getDouble("xVector");
            double yv = tag.getDouble("yVector");
            double zv = tag.getDouble("zVector");
            entity.setDeltaMovement(new Vec3(xv / 1.5, yv / 1.5, zv / 1.5));
            if (entity instanceof EarthBoulderEntity boulder) {
                boulder.getEntityData().set(EarthBoulderEntity.DATA_death, false);
            }

            boolean friendly = tag.getBoolean("friendly");
            String ownerUuid = tag.getString("owner");
            Entity owner = friendly ? findEntityByUuidString(serverLevel, ownerUuid) : null;
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, owner);
            Vec3 center = new Vec3(x, y, z);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(0.5))) {
                if (victim == entity || victim instanceof EarthBoulderEntity || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                if (friendly) {
                    if (victim.getStringUUID().equals(ownerUuid)) {
                        continue;
                    }
                    victim.hurt(ds, 4.0F);
                } else {
                    if (victim.getType().is(IterBugFixHelper.ELEMENTALS)) {
                        continue;
                    }
                    victim.hurt(ds, 6.0F);
                }
                victim.setDeltaMovement(new Vec3(xv / 2.0, yv / 2.0, zv / 2.0));
                victim.hurtMarked = true;
                entity.discard();
                return;
            }
        }
    }

    public static void runDemonsoulTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        if (Mth.nextInt(rand, 1, 2) == 1) {
            serverLevel.sendParticles(ParticleTypes.FLAME, x, y + 0.25, z, 1, 0.2, 0.2, 0.2, 0.025);
        } else {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEM_FLAME.get(), x, y + 0.25, z, 1, 0.2, 0.2, 0.2, 0.025);
        }
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.25, z, 1, 0.2, 0.2, 0.2, 0.025);

        CompoundTag tag = entity.getPersistentData();
        double reload = tag.getDouble("reload");
        if (reload < Mth.nextInt(rand, 80, 120)) {
            tag.putDouble("reload", reload + 1.0);
        } else {
            LivingEntity target = entity instanceof Mob mob ? mob.getTarget() : null;
            if (target != null && target.isAlive()
                    && entity.distanceToSqr(target) <= 256.0
                    && entity instanceof LivingEntity selfLiving
                    && selfLiving.hasLineOfSight(target)) {
                tag.putDouble("reload", 0.0);
                tag.putDouble("xtarget", target.getX());
                tag.putDouble("ytarget", target.getY() + target.getBbHeight() * 0.75);
                tag.putDouble("ztarget", target.getZ());
                if (entity.distanceTo(target) <= 8.0F) {
                    tag.putDouble("charges", 10.0);
                    tag.putDouble("projectile", 1.0);
                } else {
                    tag.putDouble("charges", 1.0);
                    tag.putDouble("projectile", 2.0);
                }
            }
        }

        double charges = tag.getDouble("charges");
        if (charges > 0.0) {
            tag.putDouble("charges", charges - 1.0);
            double xdir = tag.getDouble("xtarget") - entity.getX();
            double ydir = tag.getDouble("ytarget") - (entity.getY() + entity.getBbHeight() * 0.1);
            double zdir = tag.getDouble("ztarget") - entity.getZ();
            double abs = Math.abs(xdir) + Math.abs(ydir) + Math.abs(zdir);
            if (abs < 1.0E-6) {
                Vec3 look = entity.getLookAngle();
                xdir = look.x;
                ydir = look.y;
                zdir = look.z;
                abs = Math.max(1.0E-6, Math.abs(xdir) + Math.abs(ydir) + Math.abs(zdir));
            }
            double xort = xdir / abs;
            double yort = ydir / abs;
            double zort = zdir / abs;
            if (tag.getDouble("projectile") == 1.0) {
                EmberProjEntity ember = new EmberProjEntity(IterRpgModEntities.EMBER_PROJ.get(), serverLevel);
                ember.setOwner(entity);
                ember.setBaseDamage(0.5);
                ember.setKnockback(0);
                ember.setSilent(true);
                ember.setPos(entity.getX(), entity.getY() + entity.getBbHeight() * 0.1, entity.getZ());
                ember.shoot(xort, yort, zort, 0.5F, 20.0F);
                serverLevel.addFreshEntity(ember);
            } else {
                FlameboltEntity bolt = new FlameboltEntity(IterRpgModEntities.FLAMEBOLT.get(), serverLevel);
                bolt.setOwner(entity);
                bolt.setBaseDamage(1.0);
                bolt.setKnockback(0);
                bolt.setSilent(true);
                bolt.setPos(entity.getX(), entity.getY() + entity.getBbHeight() * 0.1, entity.getZ());
                bolt.shoot(xort, yort, zort, 0.75F, 2.5F);
                serverLevel.addFreshEntity(bolt);
            }
        }
    }

    public static void runSpiderPlaceWeb(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        // 封顶 cocooncharge <= 64 防止 timer 降为 0 导致每 tick 狂铺蛛网/蜘蛛卵
        double charge = Math.min(64.0, Math.max(0.0, tag.getDouble("cocooncharge")));
        tag.putDouble("cocooncharge", charge);

        double tileplace = tag.getDouble("tileplace") + 1.0;
        double timer = Math.max(200.0, 800.0 - charge * 8.0);
        tag.putDouble("tileplace", tileplace);
        tag.putDouble("timer", timer);

        if (tileplace < timer) {
            return;
        }
        tag.putDouble("tileplace", 0.0);
        tag.putDouble("cocooncharge", Math.min(64.0, charge + 0.05));

        if (!isMobGriefingAllowed(serverLevel) || charge < 8.0) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        double xp = x + Mth.nextInt(rand, -2, 2);
        double yp = y + Mth.nextInt(rand, -1, 0);
        double zp = z + Mth.nextInt(rand, -2, 2);
        BlockPos placePos = BlockPos.containing(xp, yp, zp);
        if (!serverLevel.isEmptyBlock(placePos) || serverLevel.isEmptyBlock(placePos.below())) {
            return;
        }
        double decide = Mth.nextDouble(rand, 0.0, 12.0);
        if (decide <= 3.0) {
            serverLevel.setBlock(placePos, Blocks.TRIPWIRE.defaultBlockState(), 3);
            serverLevel.sendParticles(ParticleTypes.POOF, xp, yp, zp, 8, 0.3, 0.3, 0.3, 0.025);
            tag.putDouble("cocooncharge", Math.max(0.0, charge - 1.0));
        } else if (decide <= 8.0) {
            serverLevel.setBlock(placePos, Blocks.COBWEB.defaultBlockState(), 3);
            serverLevel.sendParticles(ParticleTypes.POOF, xp, yp, zp, 12, 0.3, 0.3, 0.3, 0.025);
            tag.putDouble("cocooncharge", Math.max(0.0, charge - 4.0));
        } else {
            serverLevel.setBlock(placePos, ((Block) IterRpgModBlocks.SPIDER_EGG.get()).defaultBlockState(), 3);
            serverLevel.sendParticles(ParticleTypes.POOF, xp, yp, zp, 16, 0.3, 0.3, 0.3, 0.025);
            tag.putDouble("cocooncharge", Math.max(0.0, charge - 8.0));
        }
    }

    public static void runSpiderSaturation(Entity victim, Entity spider) {
        if (victim == null || spider == null || spider.level().isClientSide()) {
            return;
        }
        RandomSource rand = spider.level().getRandom();
        double nutrition;
        if (victim instanceof Villager || victim instanceof Player) {
            nutrition = 6.0;
        } else if (victim instanceof Horse || victim instanceof Mule || victim instanceof TraderLlama
                || victim instanceof Donkey || victim instanceof Llama) {
            nutrition = 8.0;
        } else if (victim instanceof Sheep || victim instanceof Cow) {
            nutrition = 4.0;
        } else if (victim instanceof Pig) {
            nutrition = 3.0;
        } else if (victim instanceof Chicken || victim instanceof Rabbit) {
            nutrition = 2.0;
        } else {
            nutrition = Mth.nextInt(rand, 2, 4);
        }
        CompoundTag tag = spider.getPersistentData();
        double nextCharge = Math.min(64.0, tag.getDouble("cocooncharge") + nutrition * Mth.nextInt(rand, 2, 3));
        tag.putDouble("cocooncharge", nextCharge);
        if (spider instanceof LivingEntity lv) {
            lv.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        }
    }

    public static void runPeeperCrumble(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        int silverCount = Mth.nextInt(rand, 1, 2);
        for (int i = 0; i < silverCount; i++) {
            serverLevel.sendParticles(ParticleTypes.POOF, x, y + 1.0, z, 4, 0.2, 0.2, 0.2, 0.025);
            Entity s = EntityType.SILVERFISH.spawn(serverLevel, BlockPos.containing(
                    x + Mth.nextDouble(rand, -0.2, 0.2), y + Mth.nextDouble(rand, 0.3, 0.6), z + Mth.nextDouble(rand, -0.2, 0.2)),
                    MobSpawnType.MOB_SUMMONED);
            if (s != null) {
                s.setYRot(rand.nextFloat() * 360.0F);
            }
        }
        int spiderCount = Mth.nextInt(rand, 1, 2);
        for (int i = 0; i < spiderCount; i++) {
            serverLevel.sendParticles(ParticleTypes.ASH, x, y + 1.0, z, 16, 0.3, 0.3, 0.3, 0.025);
            Entity s = IterRpgModEntities.SPIDERLING.get().spawn(serverLevel, BlockPos.containing(
                    x + Mth.nextDouble(rand, -0.2, 0.2), y + Mth.nextDouble(rand, 0.3, 0.6), z + Mth.nextDouble(rand, -0.2, 0.2)),
                    MobSpawnType.MOB_SUMMONED);
            if (s != null) {
                s.setYRot(rand.nextFloat() * 360.0F);
            }
        }
    }

    public static void runPeeperSuicide(Event event, LevelAccessor world, double x, double y, double z, Entity sourceentity) {
        if (event != null && event.isCanceled()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || !(sourceentity instanceof PeeperEntity) || sourceentity.isRemoved()) {
            return;
        }
        // 幂等锁：先置标记并移除，防止同一 tick 多次触发重复自爆刷虫
        CompoundTag tag = sourceentity.getPersistentData();
        if (tag.getBoolean("iter_suicided")) {
            return;
        }
        tag.putBoolean("iter_suicided", true);
        double sx = sourceentity.getX();
        double sy = sourceentity.getY();
        double sz = sourceentity.getZ();
        sourceentity.discard();

        serverLevel.sendParticles(ParticleTypes.POOF, sx, sy + 1.0, sz, 8, 0.2, 0.2, 0.2, 0.025);
        serverLevel.sendParticles(ParticleTypes.ASH, sx, sy + 1.0, sz, 8, 0.2, 0.2, 0.2, 0.025);
        RandomSource rand = serverLevel.getRandom();
        int count = Mth.nextInt(rand, 2, 4);
        for (int i = 0; i < count; i++) {
            BlockPos pos = BlockPos.containing(
                    sx + Mth.nextDouble(rand, -0.2, 0.2),
                    sy + Mth.nextDouble(rand, 0.3, 0.6),
                    sz + Mth.nextDouble(rand, -0.2, 0.2));
            Entity spawned = rand.nextBoolean()
                    ? IterRpgModEntities.SPIDERLING.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED)
                    : EntityType.SILVERFISH.spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
            if (spawned != null) {
                spawned.setYRot(rand.nextFloat() * 360.0F);
            }
        }
        playServerSound(serverLevel, x, y, z, "block.basalt.break", SoundSource.HOSTILE, 1.0F,
                (float) Mth.nextDouble(rand, 1.0, 1.5));
    }

    public static void runPeeperTurnBack(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof Mob mob) || !mob.isAlive()) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        Player nearest = serverLevel.getNearestPlayer(x, y, z, 16.0, false);
        if (nearest != null && !IterBugFixHelper.isSurvivalOrAdventure(nearest)) {
            nearest = null;
        }
        CompoundTag tag = mob.getPersistentData();
        double aggro = tag.getDouble("aggro") + (nearest != null ? Mth.nextInt(rand, 1, 2) : Mth.nextInt(rand, 1, 4));
        if (aggro >= 128.0 && nearest != null) {
            mob.setTarget(nearest);
            mob.getNavigation().moveTo(nearest.getX(), nearest.getY(), nearest.getZ(), 1.2);
            tag.putDouble("aggro", 0.0);
        } else {
            tag.putDouble("aggro", Math.min(128.0, aggro));
        }
    }

    public static void runPeeperPopout(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL
                || serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        Player nearest = serverLevel.getNearestPlayer(x, y, z, 6.0, false);
        if (nearest == null || !IterBugFixHelper.isSurvivalOrAdventure(nearest)) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        if (Mth.nextInt(rand, 1, 16) != 8) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        serverLevel.destroyBlock(pos, false);
        serverLevel.sendParticles(ParticleTypes.POOF, x + 0.5, y + 0.5, z + 0.5, 8, 0.15, 0.15, 0.15, 0.025);
        Entity peeper = IterRpgModEntities.PEEPER.get().spawn(serverLevel, pos, MobSpawnType.MOB_SUMMONED);
        if (peeper != null) {
            peeper.setYRot((float) Mth.nextDouble(rand, -360.0, 360.0));
            peeper.setDeltaMovement(0.0, 0.32, 0.0);
        }
    }

    public static void runReleaseSpiderlings(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        int count = Mth.nextInt(rand, 2, 4);
        for (int i = 0; i < count; i++) {
            serverLevel.sendParticles(ParticleTypes.POOF, x, y + 1.0, z, 6, 0.2, 0.2, 0.2, 0.025);
            Entity s = IterRpgModEntities.SPIDERLING.get().spawn(serverLevel, BlockPos.containing(
                    x + Mth.nextDouble(rand, -0.32, 0.32),
                    y + Mth.nextDouble(rand, 0.16, 0.32),
                    z + Mth.nextDouble(rand, -0.32, 0.32)), MobSpawnType.MOB_SUMMONED);
            if (s != null) {
                s.setYRot(rand.nextFloat() * 360.0F);
            }
        }
    }

    public static void runChainParticleDisplay(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        // 仅当存在锚点坐标时传送，杜绝客户端与未初始化实体瞬移至 (0,0,0)
        if (!tag.contains("brainX")) {
            tag.putDouble("brainX", entity.getX());
            tag.putDouble("brainY", entity.getY());
            tag.putDouble("brainZ", entity.getZ());
        }
        double timer = tag.getDouble("timer");
        if (entity.tickCount % 3 == 0) {
            Vec3 center = new Vec3(x, y, z);
            for (LivingEntity chained : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(2.5))) {
                if (chained.getPersistentData().getDouble("chainedTime") > 1.0) {
                    double difx = chained.getX() - x;
                    double dify = chained.getY() + chained.getBbHeight() / 1.25 - y;
                    double difz = chained.getZ() - z;
                    for (int i = 0; i < 5; i++) {
                        double dist = i * 0.2;
                        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.CHAIN_PARTICLE.get(),
                                x + difx * dist, y + 0.16 + dify * dist, z + difz * dist, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                    if (timer >= 100.0 || timer <= 8.0) {
                        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                                x + difx, y + 0.16 + dify, z + difz, 1, 0.0, 0.0, 0.0, 0.0);
                    }
                }
            }
        }

        entity.teleportTo(tag.getDouble("brainX"), tag.getDouble("brainY"), tag.getDouble("brainZ"));
        entity.setDeltaMovement(Vec3.ZERO);
        entity.fallDistance = 0.0F;

        if (timer > 128.0) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.CHAIN_PARTICLE.get(), x, y + 0.08, z, 8, 0.16, 0.16, 0.16, 0.0);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.08, z, 8, 0.32, 0.32, 0.32, 0.008);
            playServerSound(serverLevel, x, y, z, "block.chain.break", SoundSource.PLAYERS, 1.0F, 1.0F);
            playServerSound(serverLevel, x, y, z, "block.anvil.destroy", SoundSource.PLAYERS, 0.6F, 3.0F);
            entity.discard();
        } else {
            tag.putDouble("timer", timer + 1.0);
        }
    }

    public static void runChainedMobTick(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        if (!tag.contains("chainedTime")) {
            return;
        }
        double chainedTime = tag.getDouble("chainedTime");
        if (chainedTime > 1.0) {
            chainedTime -= 1.0;
            if (chainedTime <= 1.0) {
                tag.remove("chainedTime");
            } else {
                tag.putDouble("chainedTime", chainedTime);
            }
            if (tag.contains("brainX")) {
                entity.teleportTo(tag.getDouble("brainX"), tag.getDouble("brainY"), tag.getDouble("brainZ"));
            }
            entity.fallDistance = 0.0F;
        } else {
            tag.remove("chainedTime");
        }
    }

    public static void runGhostHit(Event event, Entity entity, double amount) {
        if (!(entity instanceof UnboundSoulEntity) || entity.level().isClientSide()) {
            return;
        }
        // 放行 /kill、虚空等 BYPASSES_INVULNERABILITY 伤害，根除幽灵永久无敌
        if (event instanceof LivingAttackEvent lae && lae.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double evade = tag.getDouble("evade");
        if (evade > Mth.nextInt(entity.level().getRandom(), 20, 150)) {
            if (entity instanceof LivingEntity lv) {
                lv.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 5, 0, true, false));
            }
            // 闪避触发后适当扣减 evade，防止永久超过 150 无法再被命中
            tag.putDouble("evade", Math.max(0.0, evade - 40.0));
            if (event != null && event.isCancelable()) {
                event.setCanceled(true);
            }
        } else {
            tag.putDouble("evade", Math.min(140.0, evade + 35.0 + amount * 5.0));
        }
    }

    public static void runGhostAi(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !entity.isAlive()) {
            return;
        }
        RandomSource rand = serverLevel.getRandom();
        if (rand.nextFloat() >= 0.6F) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.SPIRIT_PARTICLE.get(),
                    x, y + 1.0, z, 1, 0.5, 0.75, 0.5, 0.0025);
        }
        CompoundTag tag = entity.getPersistentData();
        double evade = tag.getDouble("evade");
        if (evade > 0.0) {
            tag.putDouble("evade", Math.max(0.0, evade - 1.0));
        }
        double mischief = tag.getDouble("mischief");
        if (mischief >= Mth.nextInt(rand, 120, 400)) {
            tag.putDouble("mischief", 0.0);
            Vec3 center = new Vec3(x, y, z);
            List<ItemEntity> items = serverLevel.getEntitiesOfClass(ItemEntity.class, new AABB(center, center).inflate(4.0));
            if (!items.isEmpty()) {
                ItemEntity item = items.get(0);
                item.setDeltaMovement(new Vec3(
                        Mth.nextDouble(rand, -0.2, 0.2),
                        Mth.nextDouble(rand, 0.05, 0.25),
                        Mth.nextDouble(rand, -0.2, 0.2)));
            }
        } else {
            tag.putDouble("mischief", mischief + 1.0);
        }

        double caveCooldown = tag.getDouble("cavecooldown");
        if (caveCooldown >= Mth.nextInt(rand, 5000, 25000)) {
            Vec3 center = new Vec3(x, y, z);
            for (UnboundSoulEntity other : serverLevel.getEntitiesOfClass(UnboundSoulEntity.class, new AABB(center, center).inflate(16.0))) {
                other.getPersistentData().putDouble("cavecooldown", 0.0);
            }
            tag.putDouble("cavecooldown", 0.0);
            playServerSound(serverLevel, x, y, z, "ambient.cave", SoundSource.HOSTILE, 1.0F, 1.0F);
        } else {
            tag.putDouble("cavecooldown", caveCooldown + 1.0);
        }
    }

    public static void runBlobExplode(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        // 仅当 deathtime 未设置时赋默认值 25.0，不再每 tick 覆盖 InsatiableAi 设定的 48~128 寿命
        double deathTime = tag.getDouble("deathtime");
        if (deathTime <= 0.0) {
            deathTime = 25.0;
            tag.putDouble("deathtime", deathTime);
        }
        double timer = tag.getDouble("timer");
        // 允许在地面按原时长自爆，同时非地面（悬空/水中）超时 60 tick 后也强制自爆销毁防止永久滞留
        boolean shouldExplode = (timer >= deathTime && entity.onGround()) || timer >= deathTime + 60.0;
        if (shouldExplode) {
            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 16, 0.5, 0.5, 0.5, 0.025);
            serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 16, 1.0, 1.0, 1.0, 0.025);
            serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 16, 1.0, 1.0, 1.0, 0.025);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_DROPLET.get(), x, y, z, 16, 1.0, 1.0, 1.0, 0.025);
            serverLevel.sendParticles(ParticleTypes.FALLING_WATER, x, y, z, 16, 1.0, 1.0, 1.0, 0.25);

            RandomSource rand = serverLevel.getRandom();
            Entity owner = findEntityByUuidString(serverLevel, tag.getString("owner"));
            for (int i = 0; i < 8; i++) {
                spawnDropletProjectile(serverLevel, owner, x, y, z,
                        Mth.nextDouble(rand, -1.0, 1.0), Mth.nextDouble(rand, 0.0, 1.0), Mth.nextDouble(rand, -1.0, 1.0),
                        (float) Mth.nextDouble(rand, 0.4, 0.5), 0.0F, 1.0);
            }
            Vec3 center = new Vec3(x, y, z);
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, owner);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(1.5))) {
                if (victim instanceof Player || victim.getType().is(IterBugFixHelper.FORGE_PLAYER_ALLIES)) {
                    victim.hurt(ds, 4.0F);
                }
            }
            entity.discard();
        } else {
            timer += 1.0;
            tag.putDouble("timer", timer);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_DROPLET.get(), x, y, z, 2, 0.25, 0.25, 0.25, 0.025);
            if (timer >= deathTime * 0.5) {
                serverLevel.sendParticles(ParticleTypes.SPLASH, x, y, z, 2, 0.25, 0.25, 0.25, 0.025);
            }
            if (timer >= deathTime * 0.75) {
                serverLevel.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 2, 0.25, 0.25, 0.25, 0.025);
            }
        }
    }

    public static void runEnemySayDamage(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        double damage = Math.max(0.0, living.getMaxHealth() - living.getHealth());
        String formatted = String.format(Locale.ROOT, "%.2f", damage);
        Component msg = IterBugFixConfig.isHardcodedLocalizationEnabled()
                ? Component.translatableWithFallback("message.iter_rpg.damage_test", "Damage: %s", formatted)
                : Component.literal("Damage: " + formatted);
        // 仅向周围 16 格内玩家推送提示，绝不再执行 /say 全服公屏刷屏
        for (ServerPlayer player : serverLevel.players()) {
            if (player.distanceToSqr(x, y, z) <= 256.0) {
                player.displayClientMessage(msg, false);
            }
        }
        living.setHealth(living.getMaxHealth());
    }

    public static void runChaosApparitionExplode(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.FLAME, x, y + 0.25, z, 8, 0.2, 0.2, 0.2, 0.05);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEM_FLAME.get(), x, y + 0.25, z, 8, 0.2, 0.2, 0.2, 0.05);
        serverLevel.sendParticles(ParticleTypes.LAVA, x, y + 0.25, z, 8, 0.2, 0.2, 0.2, 0.05);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.25, z, 12, 0.2, 0.2, 0.2, 0.05);
        serverLevel.explode(null, x, y + 0.25, z, 0.1F, Level.ExplosionInteraction.NONE);
        // 移除此处的 entity.discard()，确保原版 tickDeath() 正常结算并掉落 xpReward = 4 经验
    }

    public static void runDemonspineTick(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double ascend = tag.getDouble("ascend");
        if (ascend > 0.0) {
            ascend -= 0.1;
            tag.putDouble("ascend", ascend);
            entity.teleportTo(x, y + ascend * 0.02, z);
        }

        if (ascend <= 3.0) {
            boolean friendly = tag.getBoolean("friendly");
            String ownerUuid = tag.getString("owner");
            Entity owner = friendly ? findEntityByUuidString(serverLevel, ownerUuid) : null;
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, owner);
            Vec3 center = new Vec3(x, y + Mth.nextDouble(serverLevel.getRandom(), -1.0, 1.0), z);
            for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(0.375))) {
                if (target == entity || target instanceof DemonspineEntity || target.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE)) {
                    continue;
                }
                if (friendly) {
                    if (target instanceof TamableAnimal tam && tam.isTame()) {
                        continue;
                    }
                    if (target.getStringUUID().equals(ownerUuid)) {
                        continue;
                    }
                    target.hurt(ds, (float) Math.max(1.0, tag.getDouble("damage")));
                } else {
                    if (target instanceof WitherSkeleton || target instanceof Skeleton) {
                        continue;
                    }
                    target.hurt(ds, 3.0F);
                }
            }
        }

        float maxLife = (entity instanceof LivingEntity lv ? lv.getHealth() : 1.0F) * 24.0F;
        double lifetime = tag.getDouble("lifetime");
        if (lifetime > maxLife) {
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.DEMONBLOOD.get(), x, y + 0.6, z, 32, 0.16, 0.5, 0.16, 0.025);
            entity.discard();
            return;
        }
        tag.putDouble("lifetime", lifetime + 1.0);

        BlockPos below = BlockPos.containing(x, y - 0.01, z);
        BlockPos above = BlockPos.containing(x, y + 0.6, z);
        if (!serverLevel.getBlockState(below).isFaceSturdy(serverLevel, below, Direction.UP)
                && !serverLevel.getBlockState(above).isFaceSturdy(serverLevel, above, Direction.UP)) {
            entity.teleportTo(x, y - 0.02, z);
        }
    }

    public static void runBoulderExplode(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || entity.isRemoved()) {
            return;
        }
        CompoundTag tag = entity.getPersistentData();
        double timer = tag.getDouble("BoulderExplode");
        if (!serverLevel.isEmptyBlock(BlockPos.containing(x, y - 0.001, z)) || timer >= 60.0) {
            Vec3 center = new Vec3(x, y, z);
            RandomSource rand = serverLevel.getRandom();
            DamageSource ds = makeDamageSource(serverLevel, DamageTypes.GENERIC, entity, null);
            for (LivingEntity victim : serverLevel.getEntitiesOfClass(LivingEntity.class, new AABB(center, center).inflate(1.6))) {
                if (victim == entity || victim.getType().is(IterBugFixHelper.ENTITY_NOT_DAMAGE) || victim.getType().is(TAG_MOURNERS)) {
                    continue;
                }
                victim.hurt(ds, (float) Mth.nextDouble(rand, 8.0, 10.0));
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 0, false, true));
            }
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 8, 0.5, 0.5, 0.5, 0.0);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WEEPER_TEAR_PARTICLE.get(), x, y, z, 16, 1.0, 1.0, 1.0, 0.025);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 16, 1.0, 1.0, 1.0, 0.025);
            serverLevel.sendParticles(ParticleTypes.SOUL, x, y, z, 16, 1.0, 1.0, 1.0, 0.025);
            entity.discard();
            return;
        }
        tag.putDouble("BoulderExplode", timer + 1.0);
    }

    /** 易爆火球命中实体：服务端守卫、排除自伤、分裂火星继承发射者归属 */
    public static void runVolatileFireballHit(LevelAccessor world, double x, double y, double z, Entity target, Entity proj) {
        if (!(world instanceof ServerLevel serverLevel) || proj == null || proj.isRemoved()) {
            return;
        }
        Entity owner = resolveProjectileOwner(proj, null);
        serverLevel.sendParticles(ParticleTypes.FLAME, proj.getX(), proj.getY() + 0.1, proj.getZ(), 6, 0.0, 0.0, 0.0, 0.05);
        serverLevel.sendParticles(ParticleTypes.LAVA, proj.getX(), proj.getY() + 0.1, proj.getZ(), 6, 0.0, 0.0, 0.0, 0.05);
        RandomSource rand = serverLevel.getRandom();
        for (int i = 0; i < 4; i++) {
            EmberProjEntity ember = new EmberProjEntity(IterRpgModEntities.EMBER_PROJ.get(), serverLevel);
            if (owner != null) {
                ember.setOwner(owner);
            }
            ember.setBaseDamage(2.0);
            ember.setKnockback(0);
            ember.setSilent(true);
            ember.pickup = AbstractArrow.Pickup.DISALLOWED;
            ember.setPos(x, y, z);
            ember.shoot(
                    Mth.nextDouble(rand, -1.0, 1.0),
                    Mth.nextDouble(rand, -0.25, 1.0),
                    Mth.nextDouble(rand, -1.0, 1.0),
                    0.25F,
                    20.0F
            );
            serverLevel.addFreshEntity(ember);
        }
        if (target != null && target != owner && target.isAlive() && !target.isRemoved()) {
            target.setSecondsOnFire(8);
        }
        proj.discard();
    }
}
