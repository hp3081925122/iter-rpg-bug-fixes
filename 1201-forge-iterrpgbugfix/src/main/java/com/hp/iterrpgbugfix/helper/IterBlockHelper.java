package com.hp.iterrpgbugfix.helper;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.mixin.block.RandomizableContainerLootAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.IterRpgMod;
import net.thirdlife.iterrpg.block.AbyssQuartzBlock;
import net.thirdlife.iterrpg.block.AirRunestoneBlock;
import net.thirdlife.iterrpg.block.ArcaneFlowerSeedsBlock;
import net.thirdlife.iterrpg.block.CoinPileBlock;
import net.thirdlife.iterrpg.block.CruncherBlock;
import net.thirdlife.iterrpg.block.EarthRunestoneBlock;
import net.thirdlife.iterrpg.block.FireRunestoneBlock;
import net.thirdlife.iterrpg.block.GrimLockerBlock;
import net.thirdlife.iterrpg.block.MonolithDoorBlock;
import net.thirdlife.iterrpg.block.MonolithDoorStarterBlock;
import net.thirdlife.iterrpg.block.TearCatcherBlock;
import net.thirdlife.iterrpg.block.TwiffleBlockBlock;
import net.thirdlife.iterrpg.block.TwiffleBulbBlock;
import net.thirdlife.iterrpg.block.VoidRunestoneBlock;
import net.thirdlife.iterrpg.block.WaterRunestoneBlock;
import net.thirdlife.iterrpg.entity.GoblinEntity;
import net.thirdlife.iterrpg.entity.GoblinWarriorEntity;
import net.thirdlife.iterrpg.entity.GrimaceEntity;
import net.thirdlife.iterrpg.entity.HobgoblinEntity;
import net.thirdlife.iterrpg.entity.PebbleheadEntity;
import net.thirdlife.iterrpg.entity.SpiderlingEntity;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import net.thirdlife.iterrpg.init.IterRpgModGameRules;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.init.IterRpgModParticleTypes;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.procedures.CocoonExplodeProcedure;
import net.thirdlife.iterrpg.procedures.ExplosionExpDropProcedure;
import net.thirdlife.iterrpg.procedures.GeodrillTimeConfigProcedure;
import net.thirdlife.iterrpg.procedures.GoblinSpawnerCycleConfigProcedure;
import net.thirdlife.iterrpg.procedures.OreExpDropProcedure;
import net.thirdlife.iterrpg.procedures.SealsAdvancementsProcedure;
import net.thirdlife.iterrpg.procedures.TntBarrelExplosionProcedure;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 方块、方块实体与方块过程专用辅助类（位于 mixin 包外，避免非 mixin 代码与匿名类引发类加载问题）。
 */
public final class IterBlockHelper {

    /** 常用标签静态缓存，避免高频 tick 中重复创建 TagKey 与 ResourceLocation */
    public static final TagKey<Item> TAG_OBSIDIAN_TEARS =
            ItemTags.create(new ResourceLocation("forge", "obsidian_tears"));
    public static final TagKey<Block> TAG_GEODITES =
            BlockTags.create(new ResourceLocation("forge", "geodites"));
    public static final TagKey<Block> TAG_HAS_INVENTORY_DRILL =
            BlockTags.create(new ResourceLocation("forge", "has_inventory_drill"));
    public static final TagKey<Block> TAG_MONOLITH_BLOCKS =
            BlockTags.create(new ResourceLocation("iter_rpg", "monolith_blocks"));
    public static final TagKey<Block> TAG_TWIFFLE_WATER =
            BlockTags.create(new ResourceLocation("iter_rpg", "twiffle_water"));
    public static final TagKey<Block> TAG_TWIFFLE_FOOD =
            BlockTags.create(new ResourceLocation("iter_rpg", "twiffle_food"));
    public static final TagKey<EntityType<?>> TAG_MOURNERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "mourners"));
    public static final TagKey<EntityType<?>> TAG_SKELETONS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("minecraft", "skeletons"));
    public static final TagKey<EntityType<?>> TAG_DEMONS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("iter_rpg", "demons"));

    /** 常用音效 ResourceLocation 缓存 */
    private static final ResourceLocation SOUND_AXE_STRIP = new ResourceLocation("item.axe.strip");
    private static final ResourceLocation SOUND_SHEEP_SHEAR = new ResourceLocation("entity.sheep.shear");
    private static final ResourceLocation SOUND_FUNGUS_BREAK = new ResourceLocation("block.fungus.break");
    private static final ResourceLocation SOUND_CRUNCHER_BREAK = new ResourceLocation("iter_rpg", "cruncherbreak");
    private static final ResourceLocation SOUND_CRUNCHER_BITE = new ResourceLocation("iter_rpg", "cruncherbite");
    private static final ResourceLocation SOUND_FIRECHARGE_USE = new ResourceLocation("item.firecharge.use");
    private static final ResourceLocation SOUND_ITEM_PICKUP = new ResourceLocation("entity.item.pickup");
    private static final ResourceLocation SOUND_BOTTLE_FILL = new ResourceLocation("item.bottle.fill");
    private static final ResourceLocation SOUND_SOUL_ESCAPE = new ResourceLocation("particle.soul_escape");
    private static final ResourceLocation SOUND_ENDER_EYE_DEATH = new ResourceLocation("entity.ender_eye.death");

    /** 晶洞战利品表静态缓存 */
    private static final ResourceLocation LOOT_GEODE_STONE = new ResourceLocation("iter_rpg", "gameplay/geode_stone");
    private static final ResourceLocation LOOT_GEODE_DEEPSLATE = new ResourceLocation("iter_rpg", "geode_deepslate");
    private static final ResourceLocation LOOT_GEODE_NETHERRACK = new ResourceLocation("iter_rpg", "geode_netherrack");
    private static final ResourceLocation LOOT_GEODE_BLACKSTONE = new ResourceLocation("iter_rpg", "geode_blackstone");
    private static final ResourceLocation LOOT_GEODE_ENDSTONE = new ResourceLocation("iter_rpg", "geode_endstone");

    /** 悲叹尖塔刷怪笼充能的 5 个相邻符文石偏移 */
    private static final int[][] SPIRE_RUNIC_OFFSETS = {
            {0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}
    };

    /** 独石碑保护区 12 个中心点预计算坐标（半径 7500，间隔 30 度） */
    private static final double[] MONOLITH_CENTER_X = new double[12];
    private static final double[] MONOLITH_CENTER_Z = new double[12];

    static {
        for (int i = 0; i < 12; i++) {
            double angle = i * (Math.PI / 6.0);
            MONOLITH_CENTER_X[i] = 7500.0 * Math.sin(angle);
            MONOLITH_CENTER_Z[i] = 7500.0 * Math.cos(angle);
        }
    }

    private IterBlockHelper() {
    }

    // ==================== 通用工具方法 ====================

    public static void playSoundSafe(ServerLevel level, BlockPos pos, ResourceLocation soundId, SoundSource source, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(soundId);
        if (sound != null) {
            level.playSound(null, pos, sound, source, volume, pitch);
        }
    }

    public static Direction getBlockFacing(BlockState state) {
        if (state.getBlock().getStateDefinition().getProperty("facing") instanceof DirectionProperty dp && state.hasProperty(dp)) {
            return state.getValue(dp);
        }
        if (state.getBlock().getStateDefinition().getProperty("axis") instanceof EnumProperty<?> ep && state.hasProperty(ep)) {
            Object val = state.getValue(ep);
            if (val instanceof Direction.Axis axis) {
                return Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
            }
        }
        return Direction.NORTH;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static BlockState copyMatchingProperties(BlockState source, BlockState target) {
        BlockState result = target;
        for (Map.Entry<Property<?>, Comparable<?>> entry : source.getValues().entrySet()) {
            Property prop = result.getBlock().getStateDefinition().getProperty(entry.getKey().getName());
            if (prop != null && result.hasProperty(prop)) {
                try {
                    result = result.setValue(prop, (Comparable) entry.getValue());
                } catch (Exception ignored) {
                }
            }
        }
        return result;
    }

    public static int getHarvestLevel(BlockState state) {
        for (Tier tier : TierSortingRegistry.getSortedTiers()) {
            if (tier.getTag() != null && state.is(tier.getTag())) {
                return tier.getLevel();
            }
        }
        return 0;
    }

    /** 根据匿名 MenuProvider 类名返回标准可本地化方块标题组件 */
    @Nullable
    public static Component getBlockContainerTitle(String providerClassName) {
        return switch (providerClassName) {
            case "net.thirdlife.iterrpg.block.ArcanistTableBlock$1" ->
                    Component.translatable("block.iter_rpg.arcanist_table");
            case "net.thirdlife.iterrpg.block.ElementalControllerBlock$1" ->
                    Component.translatable("block.iter_rpg.elemental_controller");
            case "net.thirdlife.iterrpg.block.GnawerBlock$1" ->
                    Component.translatable("block.iter_rpg.gnawer");
            case "net.thirdlife.iterrpg.block.GrimLockerBlock$2" ->
                    Component.translatable("block.iter_rpg.grim_locker");
            case "net.thirdlife.iterrpg.block.NetherChestBlock$1" ->
                    Component.translatable("block.iter_rpg.nether_chest");
            case "net.thirdlife.iterrpg.block.OfferingAltarBlock$1" ->
                    Component.translatable("block.iter_rpg.offering_altar");
            case "net.thirdlife.iterrpg.block.VoidMawBlock$1" ->
                    Component.translatable("block.iter_rpg.void_maw");
            default -> null;
        };
    }

    // ==================== MCR-08 交互工具过程（神圣原木去皮 & Twiffle 剪刀/骨粉） ====================

    public static void handleSacredLogStripEvent(PlayerInteractEvent.RightClickBlock event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (player == null || level == null || pos == null) {
            return;
        }
        BlockState oldState = level.getBlockState(pos);
        if (oldState.getBlock() != IterRpgModBlocks.SACRED_LOG.get()) {
            return;
        }
        InteractionHand hand = event.getHand();
        ItemStack held = player.getItemInHand(hand);
        if (!held.canPerformAction(ToolActions.AXE_STRIP)) {
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            BlockState newState = copyMatchingProperties(oldState, IterRpgModBlocks.STRIPPED_SACRED_LOG.get().defaultBlockState());
            serverLevel.setBlock(pos, newState, 3);
            playSoundSafe(serverLevel, pos, SOUND_AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            IterBugFixHelper.safeDamageItem(held, 1, player, hand);
        }
        player.swing(hand);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    public static void handleSacredLogStripDirect(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
        if (event instanceof PlayerInteractEvent.RightClickBlock clickEvent) {
            handleSacredLogStripEvent(clickEvent);
            return;
        }
        if (event != null && event.isCanceled()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState oldState = serverLevel.getBlockState(pos);
        if (oldState.getBlock() != IterRpgModBlocks.SACRED_LOG.get()) {
            return;
        }
        InteractionHand usedHand = null;
        ItemStack held = living.getMainHandItem();
        if (held.canPerformAction(ToolActions.AXE_STRIP)) {
            usedHand = InteractionHand.MAIN_HAND;
        } else {
            held = living.getOffhandItem();
            if (held.canPerformAction(ToolActions.AXE_STRIP)) {
                usedHand = InteractionHand.OFF_HAND;
            }
        }
        if (usedHand == null) {
            return;
        }
        BlockState newState = copyMatchingProperties(oldState, IterRpgModBlocks.STRIPPED_SACRED_LOG.get().defaultBlockState());
        serverLevel.setBlock(pos, newState, 3);
        playSoundSafe(serverLevel, pos, SOUND_AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
        IterBugFixHelper.safeDamageItem(held, 1, living, usedHand);
    }

    private static boolean isShearsStack(ItemStack stack) {
        return !stack.isEmpty() && (stack.canPerformAction(ToolActions.SHEARS_CARVE) || stack.is(Tags.Items.SHEARS));
    }

    public static void handleTwiffleSpecializeEvent(PlayerInteractEvent.RightClickBlock event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (player == null || level == null || pos == null) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() != IterRpgModBlocks.TWIFFLE_BLOCK.get()
                || !state.hasProperty(TwiffleBlockBlock.BLOCKSTATE)
                || state.getValue(TwiffleBlockBlock.BLOCKSTATE) != 0) {
            return;
        }
        InteractionHand hand = event.getHand();
        ItemStack held = player.getItemInHand(hand);
        if (isShearsStack(held)) {
            if (level instanceof ServerLevel serverLevel) {
                playSoundSafe(serverLevel, pos, SOUND_SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
                serverLevel.setBlock(pos, state.setValue(TwiffleBlockBlock.BLOCKSTATE, 1), 3);
                IterBugFixHelper.safeDamageItem(held, 1, player, hand);
            }
            player.swing(hand);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        } else if (held.is(Items.BONE_MEAL)) {
            if (level instanceof ServerLevel serverLevel) {
                playSoundSafe(serverLevel, pos, SOUND_FUNGUS_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
                serverLevel.setBlock(pos, state.setValue(TwiffleBlockBlock.BLOCKSTATE, 2), 3);
                if (!IterBugFixHelper.isCreative(player)) {
                    held.shrink(1);
                }
            }
            player.swing(hand);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    public static void handleTwiffleSpecializeDirect(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
        if (event instanceof PlayerInteractEvent.RightClickBlock clickEvent) {
            handleTwiffleSpecializeEvent(clickEvent);
            return;
        }
        if (event != null && event.isCanceled()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = serverLevel.getBlockState(pos);
        if (state.getBlock() != IterRpgModBlocks.TWIFFLE_BLOCK.get()
                || !state.hasProperty(TwiffleBlockBlock.BLOCKSTATE)
                || state.getValue(TwiffleBlockBlock.BLOCKSTATE) != 0) {
            return;
        }
        ItemStack held = living.getMainHandItem();
        InteractionHand hand = InteractionHand.MAIN_HAND;
        if (!isShearsStack(held) && !held.is(Items.BONE_MEAL)) {
            held = living.getOffhandItem();
            hand = InteractionHand.OFF_HAND;
        }
        if (isShearsStack(held)) {
            playSoundSafe(serverLevel, pos, SOUND_SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
            serverLevel.setBlock(pos, state.setValue(TwiffleBlockBlock.BLOCKSTATE, 1), 3);
            IterBugFixHelper.safeDamageItem(held, 1, living, hand);
        } else if (held.is(Items.BONE_MEAL)) {
            playSoundSafe(serverLevel, pos, SOUND_FUNGUS_BREAK, SoundSource.PLAYERS, 1.0F, 1.0F);
            serverLevel.setBlock(pos, state.setValue(TwiffleBlockBlock.BLOCKSTATE, 2), 3);
            if (!IterBugFixHelper.isCreative(living)) {
                held.shrink(1);
            }
        }
    }

    // ==================== 高频方块 Tick 风暴修复 ====================

    /** 屏障投射器：仅服务端、单次整柱 ThrownEnderpearl 查询、消除每 tick sendBlockUpdated(3) */
    public static void handleBarrierEngage(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        int bx = Mth.floor(x);
        int by = Mth.floor(y);
        int bz = Mth.floor(z);
        Block runicActive = IterRpgModBlocks.RUNIC_GRIMSTONE_ACTIVE.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean powered = false;
        for (Direction dir : Direction.values()) {
            cursor.set(bx + dir.getStepX(), by + dir.getStepY(), bz + dir.getStepZ());
            if (serverLevel.getBlockState(cursor).getBlock() == runicActive) {
                powered = true;
                break;
            }
        }
        if (!powered) {
            return;
        }
        Block projector = IterRpgModBlocks.BARRIER_PROJECTOR.get();
        int topOffset = -1;
        for (int dy = 1; dy <= 16; dy++) {
            cursor.set(bx, by + dy, bz);
            if (serverLevel.getBlockState(cursor).getBlock() == projector) {
                topOffset = dy;
                break;
            }
        }
        if (topOffset <= 0) {
            return;
        }
        // 单次整柱 AABB 精准查末影珍珠，消除 18 次全实体流排序
        AABB columnBox = new AABB(bx, by + 1, bz, bx + 1, by + topOffset + 1, bz + 1);
        List<ThrownEnderpearl> pearls = serverLevel.getEntitiesOfClass(ThrownEnderpearl.class, columnBox);
        for (ThrownEnderpearl pearl : pearls) {
            serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, pearl.getX(), pearl.getY(), pearl.getZ(), 6, 0.2, 0.2, 0.2, 0.02);
            pearl.discard();
        }
        Block phantomChain = IterRpgModBlocks.GIANT_PHANTOM_CHAIN.get();
        for (int dy = 1; dy <= topOffset; dy++) {
            if (serverLevel.random.nextBoolean()) {
                serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, bx + 0.5, by + 0.5 + dy, bz + 0.5, 1, 0.2, 0.2, 0.2, 0.002);
            }
            if (dy == topOffset) {
                break;
            }
            cursor.set(bx, by + dy, bz);
            BlockState cellState = serverLevel.getBlockState(cursor);
            if (cellState.isAir()) {
                BlockPos targetPos = cursor.immutable();
                serverLevel.setBlock(targetPos, phantomChain.defaultBlockState(), 3);
                BlockEntity chainBe = serverLevel.getBlockEntity(targetPos);
                if (chainBe != null) {
                    chainBe.getPersistentData().putDouble("demoncharge", 2.0);
                    chainBe.setChanged();
                }
            } else if (cellState.getBlock() == phantomChain) {
                BlockEntity chainBe = serverLevel.getBlockEntity(cursor);
                if (chainBe != null && chainBe.getPersistentData().getDouble("demoncharge") != 2.0) {
                    chainBe.getPersistentData().putDouble("demoncharge", 2.0);
                    chainBe.setChanged();
                }
            }
        }
    }

    /** 碎岩机：消除闲置重编译、修正写反的 bitetimer、原生 destroyBlock(true) 保护容器掉落、允许 0 硬度方块 */
    public static void handleCruncherTick(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (!serverLevel.hasNeighborSignal(pos)) {
            BlockState curState = serverLevel.getBlockState(pos);
            if (curState.hasProperty(CruncherBlock.BLOCKSTATE) && curState.getValue(CruncherBlock.BLOCKSTATE) != 0) {
                if (be != null && be.getPersistentData().getDouble("bitetimer") != 0.0) {
                    be.getPersistentData().putDouble("bitetimer", 0.0);
                    be.setChanged();
                }
                serverLevel.setBlock(pos, curState.setValue(CruncherBlock.BLOCKSTATE, 0), 3);
            }
            if (be != null && be.getPersistentData().getDouble("biteforce") != 0.0) {
                be.getPersistentData().putDouble("biteforce", 0.0);
                be.setChanged();
            }
            return;
        }
        Direction facing = getBlockFacing(blockstate);
        BlockPos targetPos = pos.relative(facing);
        BlockState targetState = serverLevel.getBlockState(targetPos);
        if (!targetState.isAir()) {
            float destroySpeed = targetState.getDestroySpeed(serverLevel, targetPos);
            if (destroySpeed >= 0.0F && getHarvestLevel(targetState) <= 3 && be != null) {
                CompoundTag data = be.getPersistentData();
                double biteforce = data.getDouble("biteforce");
                if (biteforce >= destroySpeed * 3.0F + 4.0F) {
                    data.putDouble("biteforce", 0.0);
                    be.setChanged();
                    serverLevel.destroyBlock(targetPos, true);
                    playSoundSafe(serverLevel, pos, SOUND_CRUNCHER_BREAK, SoundSource.BLOCKS, 0.25F,
                            (float) Mth.nextDouble(serverLevel.random, 0.85, 1.15));
                } else {
                    data.putDouble("biteforce", biteforce + 1.0);
                    be.setChanged();
                }
            }
        }
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double bitetimer = data.getDouble("bitetimer");
        if (bitetimer < 3.0) {
            data.putDouble("bitetimer", bitetimer + 1.0);
            be.setChanged();
        } else {
            data.putDouble("bitetimer", 0.0);
            be.setChanged();
            BlockState curState = serverLevel.getBlockState(pos);
            if (curState.hasProperty(CruncherBlock.BLOCKSTATE)) {
                int curVal = curState.getValue(CruncherBlock.BLOCKSTATE);
                if (curVal == 1) {
                    serverLevel.setBlock(pos, curState.setValue(CruncherBlock.BLOCKSTATE, 2), 3);
                    playSoundSafe(serverLevel, pos, SOUND_CRUNCHER_BITE, SoundSource.BLOCKS, 0.05F,
                            (float) Mth.nextDouble(serverLevel.random, 0.85, 1.15));
                } else {
                    serverLevel.setBlock(pos, curState.setValue(CruncherBlock.BLOCKSTATE, 1), 3);
                }
            }
        }
    }

    /** 悲叹修复箱：消除每 1t 重编译、防止覆写槽 2 吞物、setDamageValue 替代 hurt(-1) */
    public static void handleGrimLockerTick(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        // MCR-63 保护：尚挂载未解包战利品表时不读取槽位，防止 1t 定时 tick 以 null 玩家提前解包
        if (IterBugFixConfig.isContainerAndPacketFixesEnabled()
                && be instanceof RandomizableContainerLootAccessor lootAccessor
                && lootAccessor.iter$getLootTable() != null) {
            return;
        }
        IItemHandler rawHandler = be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        if (!(rawHandler instanceof IItemHandlerModifiable handler)) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double tears = data.getDouble("tears");
        double timer = data.getDouble("timer");
        ItemStack item = handler.getStackInSlot(1);
        ItemStack fuel = handler.getStackInSlot(0);
        boolean dataChanged = false;

        if (tears > 0.0 && !item.isEmpty() && item.isDamageableItem() && item.isDamaged()) {
            if (timer >= 35.0) {
                tears = Math.max(0.0, tears - 1.0);
                data.putDouble("tears", tears);
                data.putDouble("timer", 0.0);
                ItemStack repaired = item.copy();
                repaired.setDamageValue(Math.max(0, repaired.getDamageValue() - 1));
                handler.setStackInSlot(1, repaired);
                item = repaired;
                dataChanged = true;
            } else {
                data.putDouble("timer", timer + 1.0);
                dataChanged = true;
            }
        } else {
            if (timer != 0.0) {
                data.putDouble("timer", 0.0);
                dataChanged = true;
            }
            if (tears <= 0.0 && !fuel.isEmpty()
                    && (fuel.is(TAG_OBSIDIAN_TEARS) || fuel.is(IterRpgModItems.BOTTLE_OF_OBSIDIAN_TEARS.get()))) {
                ItemStack bottleSlot = handler.getStackInSlot(2);
                boolean canOutputBottle = bottleSlot.isEmpty()
                        || (bottleSlot.is(Items.GLASS_BOTTLE) && bottleSlot.getCount() < bottleSlot.getMaxStackSize());
                if (canOutputBottle) {
                    tears = 96.0;
                    data.putDouble("tears", tears);
                    ItemStack newFuel = fuel.copy();
                    newFuel.shrink(1);
                    handler.setStackInSlot(0, newFuel);
                    ItemStack newBottle = bottleSlot.isEmpty()
                            ? new ItemStack(Items.GLASS_BOTTLE, 1)
                            : bottleSlot.copyWithCount(bottleSlot.getCount() + 1);
                    handler.setStackInSlot(2, newBottle);
                    dataChanged = true;
                }
            }
        }
        if (dataChanged) {
            be.setChanged();
        }
        boolean active = tears > 0.0 && !item.isEmpty() && item.isDamageableItem() && item.isDamaged();
        int desired = active ? 1 : 0;
        BlockState state = serverLevel.getBlockState(pos);
        if (state.hasProperty(GrimLockerBlock.BLOCKSTATE) && state.getValue(GrimLockerBlock.BLOCKSTATE) != desired) {
            serverLevel.setBlock(pos, state.setValue(GrimLockerBlock.BLOCKSTATE, desired), 3);
        }
        if (active && serverLevel.random.nextBoolean()) {
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, x + 0.5, y + 0.5, z + 0.5, 1, 0.5, 0.5, 0.5, 0.0);
        }
    }

    /** 激活并维持悲叹尖塔刷怪笼周围 5 格符文暗岩充能（无 sendBlockUpdated(3) 风暴） */
    private static void chargeAdjacentRunicGrimstones(ServerLevel serverLevel, int bx, int by, int bz) {
        Block runicInactive = IterRpgModBlocks.RUNIC_GRIMSTONE.get();
        Block runicActive = IterRpgModBlocks.RUNIC_GRIMSTONE_ACTIVE.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int[] off : SPIRE_RUNIC_OFFSETS) {
            cursor.set(bx + off[0], by + off[1], bz + off[2]);
            BlockState adjState = serverLevel.getBlockState(cursor);
            Block adjBlock = adjState.getBlock();
            if (adjBlock == runicInactive) {
                BlockPos targetPos = cursor.immutable();
                BlockState next = copyMatchingProperties(adjState, runicActive.defaultBlockState());
                serverLevel.setBlock(targetPos, next, 3);
                BlockEntity adjBe = serverLevel.getBlockEntity(targetPos);
                if (adjBe != null) {
                    adjBe.getPersistentData().putDouble("demoncharge", 64.0);
                    adjBe.setChanged();
                }
            } else if (adjBlock == runicActive) {
                BlockEntity adjBe = serverLevel.getBlockEntity(cursor);
                if (adjBe != null && adjBe.getPersistentData().getDouble("demoncharge") < 60.0) {
                    adjBe.getPersistentData().putDouble("demoncharge", 64.0);
                    adjBe.setChanged();
                }
            }
        }
    }

    /** 悲叹尖塔刷怪笼 / 大型尖塔刷怪笼统一逻辑 */
    public static void handleSpireSpawner(LevelAccessor world, double x, double y, double z, double waveCount) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (((serverLevel.getGameTime() + pos.asLong()) & 3L) == 0L) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y + 0.5, z + 0.5, 1, 0.32, 0.32, 0.32, 0.0);
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double respawnTime = data.getDouble("respawnTime");
        double wave = data.getDouble("wave");
        boolean changed = false;

        if (respawnTime < 40.0) {
            if (wave <= 0.0) {
                data.putDouble("respawnTime", respawnTime + 1.0);
                changed = true;
            }
        } else if (serverLevel.getDifficulty() != Difficulty.PEACEFUL) {
            AABB playerBox = new AABB(x - 3.75, y + 3.0 - 3.75, z - 3.75, x + 3.75, y + 3.0 + 3.75, z + 3.75);
            List<Player> players = serverLevel.getEntitiesOfClass(Player.class, playerBox, IterBugFixHelper::isSurvivalOrAdventure);
            if (!players.isEmpty()) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y + 0.5, z + 0.5, 16, 0.5, 0.5, 0.5, 0.0);
                serverLevel.sendParticles(ParticleTypes.SOUL, x + 0.5, y + 0.5, z + 0.5, 16, 0.5, 0.5, 0.5, 0.0);
                data.putDouble("respawnTime", -36000.0);
                wave = waveCount;
                data.putDouble("wave", wave);
                changed = true;
            }
        }

        if (wave > 0.0) {
            if (((serverLevel.getGameTime() + pos.asLong()) & 3L) == 0L) {
                serverLevel.sendParticles(ParticleTypes.SOUL, x + 0.5, y + 0.5, z + 0.5, 1, 0.32, 0.32, 0.32, 0.0);
            }
            chargeAdjacentRunicGrimstones(serverLevel, pos.getX(), pos.getY(), pos.getZ());
            if (serverLevel.getDifficulty() != Difficulty.PEACEFUL) {
                AABB mobBox = new AABB(x - 4.0, y - 4.0, z - 4.0, x + 4.0, y + 4.0, z + 4.0);
                List<Entity> nearby = serverLevel.getEntitiesOfClass(Entity.class, mobBox,
                        e -> e.getType().is(TAG_MOURNERS) && !(e instanceof GrimaceEntity));
                if (nearby.isEmpty()) {
                    double cooldown = data.getDouble("cooldown");
                    if (cooldown <= 0.0) {
                        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y + 0.5, z + 0.5, 16, 0.5, 0.5, 0.5, 0.0);
                        RandomSource random = serverLevel.random;
                        data.putDouble("cooldown", Mth.nextInt(random, 25, 30));
                        data.putDouble("wave", Math.max(0.0, wave - 1.0));
                        changed = true;
                        int pick = Mth.nextInt(random, 1, 3);
                        EntityType<?> type = switch (pick) {
                            case 1 -> IterRpgModEntities.GRIEVER.get();
                            case 2 -> IterRpgModEntities.MOURNSTONE.get();
                            default -> IterRpgModEntities.WEEPER.get();
                        };
                        BlockPos spawnPos = BlockPos.containing(
                                x + Mth.nextDouble(random, -1.5, 2.5),
                                y,
                                z + Mth.nextDouble(random, -1.5, 2.5));
                        Entity spawned = type.spawn(serverLevel, spawnPos, MobSpawnType.MOB_SUMMONED);
                        if (spawned != null) {
                            spawned.setDeltaMovement(
                                    Mth.nextDouble(random, -0.1, 0.1),
                                    0.2,
                                    Mth.nextDouble(random, -0.1, 0.1));
                        }
                    } else {
                        data.putDouble("cooldown", Math.max(0.0, cooldown - 1.0));
                        changed = true;
                    }
                }
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    /** 鬼面陷阱：消除 MCR-03、修复 L439 spawn 判空外 NPE、消除冷却/激活期 sendBlockUpdated(3) 风暴 */
    public static void handleGrimaceTrap(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (((serverLevel.getGameTime() + pos.asLong()) & 3L) == 0L) {
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y + 0.5, z + 0.5, 1, 0.32, 0.32, 0.32, 0.0);
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double engageTime = data.getDouble("engageTime");
        double mobs = data.getDouble("mobs");
        boolean changed = false;

        if (engageTime < 40.0) {
            data.putDouble("engageTime", engageTime + 1.0);
            changed = true;
        } else if (serverLevel.getDifficulty() != Difficulty.PEACEFUL) {
            AABB playerBox = new AABB(x - 4.0, y - 4.0, z - 4.0, x + 4.0, y + 4.0, z + 4.0);
            List<Player> players = serverLevel.getEntitiesOfClass(Player.class, playerBox, IterBugFixHelper::isSurvivalOrAdventure);
            if (!players.isEmpty()) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x + 0.5, y + 0.5, z + 0.5, 16, 0.5, 0.5, 0.5, 0.0);
                serverLevel.sendParticles(ParticleTypes.SOUL, x + 0.5, y + 0.5, z + 0.5, 16, 0.5, 0.5, 0.5, 0.0);
                data.putDouble("engageTime", -36000.0);
                mobs = 3.0;
                data.putDouble("mobs", mobs);
                changed = true;
            }
        }

        if (mobs > 0.0) {
            if (((serverLevel.getGameTime() + pos.asLong()) & 3L) == 0L) {
                serverLevel.sendParticles(ParticleTypes.SOUL, x + 0.5, y + 0.5, z + 0.5, 1, 0.32, 0.32, 0.32, 0.0);
            }
            chargeAdjacentRunicGrimstones(serverLevel, pos.getX(), pos.getY(), pos.getZ());
            if (serverLevel.getDifficulty() != Difficulty.PEACEFUL) {
                AABB grimaceBox = new AABB(x - 7.5, y - 7.5, z - 7.5, x + 7.5, y + 7.5, z + 7.5);
                List<GrimaceEntity> grimaces = serverLevel.getEntitiesOfClass(GrimaceEntity.class, grimaceBox,
                        g -> g.getPersistentData().getDouble("xlatch") == x + 0.5
                                && g.getPersistentData().getDouble("ylatch") == y + 0.95
                                && g.getPersistentData().getDouble("zlatch") == z + 0.5);
                if (grimaces.size() < 3) {
                    data.putDouble("mobs", Math.max(0.0, mobs - 1.0));
                    changed = true;
                    Entity spawned = IterRpgModEntities.GRIMACE.get().spawn(
                            serverLevel, BlockPos.containing(x + 0.5, y + 1.0, z + 0.5), MobSpawnType.MOB_SUMMONED);
                    if (spawned != null) {
                        spawned.setYRot(serverLevel.random.nextFloat() * 360.0F);
                        CompoundTag entData = spawned.getPersistentData();
                        entData.putString("latchtype", "block");
                        entData.putDouble("xlatch", x + 0.5);
                        entData.putDouble("ylatch", y + 0.95);
                        entData.putDouble("zlatch", z + 0.5);
                    }
                }
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    /** 哥布林刷怪笼：移除冷却期 1t 重编译、替代 96³ 全实体排序、尊重和平模式 */
    public static void handleGoblinSpawner(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double respawnTime = data.getDouble("respawnTime");
        double timeOffset = data.getDouble("TimeOffset");
        double cycle = GoblinSpawnerCycleConfigProcedure.execute(serverLevel) + timeOffset;
        if (respawnTime < cycle) {
            data.putDouble("respawnTime", respawnTime + 1.0);
            be.setChanged();
            if (((serverLevel.getGameTime() + pos.asLong()) % 5L) == 0L) {
                serverLevel.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 0.5, z + 0.5, 1, 0.32, 0.32, 0.32, 0.0);
            }
            return;
        }
        RandomSource random = serverLevel.random;
        data.putDouble("respawnTime", 0.0);
        data.putDouble("TimeOffset", Mth.nextInt(random, -320, 320));
        be.setChanged();
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        AABB checkBox = new AABB(x + 0.5 - 32.0, y + 0.5 - 32.0, z + 0.5 - 32.0,
                x + 0.5 + 32.0, y + 0.5 + 32.0, z + 0.5 + 32.0);
        if (serverLevel.getEntitiesOfClass(Player.class, checkBox).isEmpty()) {
            return;
        }
        int gobAmount = serverLevel.getEntitiesOfClass(GoblinEntity.class, checkBox).size()
                + serverLevel.getEntitiesOfClass(GoblinWarriorEntity.class, checkBox).size()
                + serverLevel.getEntitiesOfClass(HobgoblinEntity.class, checkBox).size();
        if (gobAmount >= 4) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 0.5, z + 0.5, 16, 0.5, 0.5, 0.5, 0.0);
        boolean hobLimit = true;
        double gobPoints = Mth.nextInt(random, 5, 7);
        int hobgob = 0;
        int gobwar = 0;
        int gob = 0;
        for (int i = 0; i < 16 && gobPoints > 0.0; i++) {
            int decide = Mth.nextInt(random, 1, 3);
            if (decide == 1 && gobPoints >= 2.0 && hobLimit) {
                hobgob++;
                gobPoints -= 2.0;
                hobLimit = false;
            } else if (decide == 2 && gobPoints >= 1.0) {
                gobwar++;
                gobPoints -= 1.0;
            } else if (decide == 3 && gobPoints >= 0.5) {
                gob++;
                gobPoints -= 0.75;
            }
        }
        spawnGoblinBatch(serverLevel, x, z, IterRpgModEntities.HOBGOBLIN.get(), Math.min(hobgob, 2));
        spawnGoblinBatch(serverLevel, x, z, IterRpgModEntities.GOBLIN_WARRIOR.get(), Math.min(gobwar, 4));
        spawnGoblinBatch(serverLevel, x, z, IterRpgModEntities.GOBLIN.get(), Math.min(gob, 6));
    }

    private static void spawnGoblinBatch(ServerLevel serverLevel, double x, double z, EntityType<?> type, int count) {
        RandomSource random = serverLevel.random;
        for (int i = 0; i < count; i++) {
            double sx = x + Mth.nextInt(random, -2, 2) + 0.5;
            double sz = z + Mth.nextInt(random, -2, 2) + 0.5;
            int sy = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(sx), Mth.floor(sz));
            Entity spawned = type.spawn(serverLevel, BlockPos.containing(sx, sy, sz), MobSpawnType.MOB_SUMMONED);
            if (spawned != null) {
                spawned.setYRot((float) Mth.nextDouble(random, -360.0, 360.0));
                spawned.setYBodyRot((float) Mth.nextDouble(random, -360.0, 360.0));
                spawned.setYHeadRot((float) Mth.nextDouble(random, -360.0, 360.0));
            }
            serverLevel.sendParticles(ParticleTypes.POOF, sx, sy, sz, 8, 0.08, 0.16, 0.08, 0.08);
        }
    }

    /** 符文暗岩激活：互斥分支、单次 setBlock、仅 setChanged */
    public static void handleRunicGrimstoneActivate(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        Block magmanum = IterRpgModBlocks.MAGMANUM_BLOCK.get();
        Block runicActive = IterRpgModBlocks.RUNIC_GRIMSTONE_ACTIVE.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        double targetCharge = 0.0;
        for (Direction dir : Direction.values()) {
            cursor.setWithOffset(pos, dir);
            Block nb = serverLevel.getBlockState(cursor).getBlock();
            if (nb == magmanum) {
                targetCharge = 64.0;
                break;
            }
            if (nb == runicActive) {
                BlockEntity nbe = serverLevel.getBlockEntity(cursor);
                if (nbe != null) {
                    double nc = nbe.getPersistentData().getDouble("demoncharge");
                    if (nc > 1.0) {
                        targetCharge = Math.max(targetCharge, nc - 1.0);
                    }
                }
            }
        }
        if (targetCharge > 0.0) {
            BlockState oldState = serverLevel.getBlockState(pos);
            BlockState nextState = copyMatchingProperties(oldState, runicActive.defaultBlockState());
            serverLevel.setBlock(pos, nextState, 3);
            BlockEntity newBe = serverLevel.getBlockEntity(pos);
            if (newBe != null) {
                newBe.getPersistentData().putDouble("demoncharge", targetCharge);
                newBe.setChanged();
            }
        }
    }

    /** 符文暗岩充能传播与衰减：消除贴岩浆块 64<->63 震荡与每 4t 7 次 sendBlockUpdated(3) 风暴 */
    public static void handleRunicGrimstoneDeactivate(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        Block magmanum = IterRpgModBlocks.MAGMANUM_BLOCK.get();
        Block runicActive = IterRpgModBlocks.RUNIC_GRIMSTONE_ACTIVE.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean nearMagmanum = false;
        double maxNeighborCharge = 0.0;

        for (Direction dir : Direction.values()) {
            cursor.setWithOffset(pos, dir);
            Block nb = serverLevel.getBlockState(cursor).getBlock();
            if (nb == magmanum) {
                nearMagmanum = true;
                break;
            }
            if (nb == runicActive) {
                BlockEntity nbe = serverLevel.getBlockEntity(cursor);
                if (nbe != null) {
                    double nc = nbe.getPersistentData().getDouble("demoncharge");
                    if (nc > maxNeighborCharge) {
                        maxNeighborCharge = nc;
                    }
                }
            }
        }

        CompoundTag data = be.getPersistentData();
        double current = data.getDouble("demoncharge");
        if (nearMagmanum) {
            // 贴近岩浆块时直接稳态保持 64.0，不再每刻 64<->63 震荡
            if (current != 64.0) {
                data.putDouble("demoncharge", 64.0);
                be.setChanged();
            }
            return;
        }
        double propagated = maxNeighborCharge - 1.0;
        if (propagated >= 1.0 && propagated >= current) {
            // 有更高充能源支撑，同步到稳态值即可，数值未变时零写入
            if (current != propagated) {
                data.putDouble("demoncharge", propagated);
                be.setChanged();
            }
            return;
        }
        // 无外部更强供能时逐步衰减，归零前切回未激活态
        if (current > 1.0) {
            data.putDouble("demoncharge", current - 1.0);
            be.setChanged();
        } else {
            BlockState oldState = serverLevel.getBlockState(pos);
            BlockState inactiveState = copyMatchingProperties(oldState, IterRpgModBlocks.RUNIC_GRIMSTONE.get().defaultBlockState());
            serverLevel.setBlock(pos, inactiveState, 3);
        }
    }

    /** 卵石发射器：消除 480t sendBlockUpdated(3)、修复 L119 NPE、删除满血倒扣 5.0 Bug、定向查 PebbleheadEntity */
    public static void handlePebbleLauncherTick(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        Direction facing = getBlockFacing(blockstate);
        String coordKey = "" + x + y + z;
        double frontX = x + 0.5 + facing.getStepX();
        double frontY = y + 0.25 + facing.getStepY();
        double frontZ = z + 0.5 + facing.getStepZ();
        boolean changed = false;

        boolean sentryOut = data.getBoolean("sentryout");
        double sentryHealth = data.getDouble("sentryhealth");
        boolean sentryReady = data.getBoolean("sentryready");

        if (serverLevel.hasNeighborSignal(pos)) {
            if (!sentryOut && sentryHealth >= 0.0 && sentryReady) {
                Entity spawned = IterRpgModEntities.PEBBLEHEAD.get().spawn(
                        serverLevel, BlockPos.containing(frontX, frontY, frontZ), MobSpawnType.MOB_SUMMONED);
                if (spawned != null) {
                    spawned.setYRot(serverLevel.random.nextFloat() * 360.0F);
                    spawned.getPersistentData().putString("coord", coordKey);
                    if (spawned instanceof LivingEntity living && sentryHealth > 0.0) {
                        living.setHealth((float) sentryHealth);
                    }
                    sentryReady = false;
                    sentryOut = true;
                    sentryHealth = 0.0;
                    data.putBoolean("sentryready", false);
                    data.putBoolean("sentryout", true);
                    data.putDouble("sentryhealth", 0.0);
                    changed = true;
                }
            }
        } else if (sentryOut) {
            AABB recallBox = new AABB(x - 4.0, y - 4.0, z - 4.0, x + 4.0, y + 4.0, z + 4.0);
            for (PebbleheadEntity pebble : serverLevel.getEntitiesOfClass(PebbleheadEntity.class, recallBox)) {
                if (coordKey.equals(pebble.getPersistentData().getString("coord"))) {
                    sentryHealth = pebble.getHealth();
                    sentryReady = true;
                    sentryOut = false;
                    data.putDouble("sentryhealth", sentryHealth);
                    data.putBoolean("sentryready", true);
                    data.putBoolean("sentryout", false);
                    changed = true;
                    pebble.discard();
                    break;
                }
            }
        }

        if (sentryOut) {
            boolean found = false;
            AABB frontBox = new AABB(frontX - 4.0, (y + 0.5 + facing.getStepY()) - 4.0, frontZ - 4.0,
                    frontX + 4.0, (y + 0.5 + facing.getStepY()) + 4.0, frontZ + 4.0);
            for (PebbleheadEntity pebble : serverLevel.getEntitiesOfClass(PebbleheadEntity.class, frontBox)) {
                if (coordKey.equals(pebble.getPersistentData().getString("coord"))) {
                    pebble.getPersistentData().putDouble("timer", 5.0);
                    pebble.teleportTo(frontX, frontY, frontZ);
                    pebble.setDeltaMovement(Vec3.ZERO);
                    found = true;
                }
            }
            if (!found) {
                sentryOut = false;
                sentryReady = false;
                sentryHealth = -2.0;
                data.putBoolean("sentryout", false);
                data.putBoolean("sentryready", false);
                data.putDouble("sentryhealth", -2.0);
                changed = true;
            }
        } else if (sentryHealth < 10.0) {
            sentryHealth = Math.min(10.0, sentryHealth + 0.025);
            data.putDouble("sentryhealth", sentryHealth);
            changed = true;
        }

        if (!sentryReady && !sentryOut) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, x + 0.5, y + 0.5, z + 0.5, 1, 0.25, 0.25, 0.25, 0.0);
            if (sentryHealth >= 10.0) {
                data.putBoolean("sentryready", true);
                changed = true;
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    /** 灵魂喷火陷阱：冷却期短路跳过扫描且无 sendBlockUpdated(3)、合并 5 次玩家扫描为 1 个 AABB、过滤 LivingEntity */
    public static void handleSoultrapSpewfire(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double soulcharge = data.getDouble("soulcharge");
        double fire = data.getDouble("fire");
        boolean changed = false;

        if (soulcharge < 100.0) {
            soulcharge += Mth.nextInt(serverLevel.random, 3, 4);
            data.putDouble("soulcharge", soulcharge);
            changed = true;
        }

        Direction facing = getBlockFacing(serverLevel.getBlockState(pos));
        // 仅在充能达到阈值时才扫描玩家，冷却期直接短路跳过
        if (soulcharge >= 80.0) {
            double x1 = x + 0.5 + facing.getStepX();
            double y1 = y + 0.5 + facing.getStepY();
            double z1 = z + 0.5 + facing.getStepZ();
            double x5 = x + 0.5 + facing.getStepX() * 5.0;
            double y5 = y + 0.5 + facing.getStepY() * 5.0;
            double z5 = z + 0.5 + facing.getStepZ() * 5.0;
            AABB detectBox = new AABB(
                    Math.min(x1, x5) - 1.0, Math.min(y1, y5) - 1.0, Math.min(z1, z5) - 1.0,
                    Math.max(x1, x5) + 1.0, Math.max(y1, y5) + 1.0, Math.max(z1, z5) + 1.0);
            if (!serverLevel.getEntitiesOfClass(Player.class, detectBox).isEmpty()) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x1, y1, z1, 4, 0.25, 0.25, 0.25, 0.0);
                soulcharge += 2.5;
                data.putDouble("soulcharge", soulcharge);
                changed = true;
                if (soulcharge >= 105.0) {
                    data.putDouble("soulcharge", -6000.0);
                    fire = Mth.nextInt(serverLevel.random, 4, 6);
                    data.putDouble("fire", fire);
                    playSoundSafe(serverLevel, pos, SOUND_FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, 1.25F);
                }
            }
        }

        if (fire > 0.0) {
            data.putDouble("fire", Math.max(0.0, fire - 1.0));
            changed = true;
            DamageSource fireSource = new DamageSource(
                    serverLevel.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.IN_FIRE));
            BlockPos.MutableBlockPos checkPos = new BlockPos.MutableBlockPos();
            double distance = 1.0;
            for (int step = 0; step < 12; step++) {
                double px = x + 0.5 + facing.getStepX() * distance;
                double py = y + 0.5 + facing.getStepY() * distance;
                double pz = z + 0.5 + facing.getStepZ() * distance;
                checkPos.set(Mth.floor(px), Mth.floor(py), Mth.floor(pz));
                if (serverLevel.getBlockState(checkPos).canOcclude()) {
                    break;
                }
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, px, py, pz, 4, 0.15, 0.15, 0.15, 0.002);
                AABB hitBox = new AABB(px - 0.5, py - 0.5, pz - 0.5, px + 0.5, py + 0.5, pz + 0.5);
                for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, hitBox)) {
                    EntityType<?> type = target.getType();
                    if (!type.is(TAG_SKELETONS) && !type.is(TAG_MOURNERS) && !type.is(TAG_DEMONS)) {
                        target.hurt(fireSource, 1.0F);
                        target.setSecondsOnFire(5);
                    }
                }
                distance += 0.5;
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    /** 火药桶着火检查：邻水时仅在 ignite > 0 才清零、合并重复 WATER 判断、移除 sendBlockUpdated(3) */
    public static void handleTntFireCheck(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        RandomSource random = serverLevel.random;
        CompoundTag data = be.getPersistentData();
        double ignite = data.getDouble("ignite");
        boolean changed = false;
        BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();

        sample.set(pos.getX() + Mth.nextInt(random, -1, 1), pos.getY() + Mth.nextInt(random, -1, 1), pos.getZ() + Mth.nextInt(random, -1, 1));
        Block b1 = serverLevel.getBlockState(sample).getBlock();
        boolean nearFire = (b1 == Blocks.SOUL_FIRE || b1 == Blocks.FIRE);
        if (!nearFire) {
            sample.set(pos.getX() + Mth.nextInt(random, -1, 1), pos.getY() + Mth.nextInt(random, -1, 1), pos.getZ() + Mth.nextInt(random, -1, 1));
            Block b2 = serverLevel.getBlockState(sample).getBlock();
            nearFire = (b2 == Blocks.FIRE || b2 == Blocks.SOUL_FIRE);
        }
        if (nearFire) {
            ignite += 1.0;
            changed = true;
        }

        if (ignite > 0.0) {
            sample.set(pos.getX() + Mth.nextInt(random, -1, 1), pos.getY() + Mth.nextInt(random, -1, 1), pos.getZ() + Mth.nextInt(random, -1, 1));
            Block wb = serverLevel.getBlockState(sample).getBlock();
            if (wb == Blocks.WATER || wb == Blocks.WET_SPONGE || wb == Blocks.ICE) {
                ignite = 0.0;
                changed = true;
            }
        }

        if (ignite > 0.0 && Mth.nextDouble(random, 2.0, 32.0) < ignite) {
            ignite += 0.25;
            changed = true;
        }

        if (changed) {
            data.putDouble("ignite", ignite);
            be.setChanged();
        }
        if (ignite >= 2.0) {
            serverLevel.sendParticles(ParticleTypes.SMOKE, x + 0.5, y + 1.05, z + 0.5, Mth.nextInt(random, 1, 2), 0.15, 0.15, 0.15, 0.015);
        }
        if (ignite >= 4.0) {
            serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, x + 0.5, y + 1.05, z + 0.5, Mth.nextInt(random, 1, 2), 0.15, 0.15, 0.15, 0.015);
        }
        if (ignite >= 8.0) {
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + 0.5, y + 1.05, z + 0.5, Mth.nextInt(random, 1, 2), 0.15, 0.15, 0.15, 0.015);
        }
        if (ignite >= 12.0) {
            serverLevel.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 1.05, z + 0.5, Mth.nextInt(random, 1, 2), 0.25, 0.15, 0.25, 0.015);
        }
        if (ignite >= 16.0) {
            TntBarrelExplosionProcedure.execute(serverLevel, x, y, z);
        }
    }

    /** 晶洞钻机：消除每 2t sendBlockUpdated(3)、用原生 LootTable + IItemHandler 替代 10 处命令调用且溢出掉落防吞物 */
    public static void handleDrillMineGeodite(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState aboveState = serverLevel.getBlockState(pos.above());
        if (!aboveState.is(TAG_GEODITES)) {
            return;
        }
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double drillTime = data.getDouble("drillTime");
        double timeOffset = data.getDouble("TimeOffset");
        double baseTime = GeodrillTimeConfigProcedure.execute(serverLevel);
        if (drillTime < baseTime + timeOffset) {
            data.putDouble("drillTime", drillTime + 1.0);
            be.setChanged();
            if (((serverLevel.getGameTime() + pos.asLong()) & 3L) == 0L) {
                serverLevel.sendParticles(ParticleTypes.CRIT, x + 0.5, y + 0.32, z + 0.5, 1, 0.16, 0.24, 0.16, 0.025);
                serverLevel.sendParticles(ParticleTypes.ASH, x + 0.5, y + 0.32, z + 0.5, 1, 0.16, 0.16, 0.16, 0.025);
            }
            return;
        }

        playSoundSafe(serverLevel, pos, SOUND_ITEM_PICKUP, SoundSource.BLOCKS, 0.25F, 1.0F);
        serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, x + 0.5, y + 0.32, z + 0.5, 8, 0.16, 0.24, 0.16, 0.16);
        data.putDouble("drillTime", 0.0);
        data.putDouble("TimeOffset", baseTime * Mth.nextDouble(serverLevel.random, -0.025, 0.025));
        be.setChanged();

        Block aboveBlock = aboveState.getBlock();
        ResourceLocation tableId = null;
        if (aboveBlock == IterRpgModBlocks.GEODITE.get()) {
            tableId = LOOT_GEODE_STONE;
        } else if (aboveBlock == IterRpgModBlocks.DEEPSLATE_GEODITE.get()) {
            tableId = LOOT_GEODE_DEEPSLATE;
        } else if (aboveBlock == IterRpgModBlocks.NETHERRACK_GEODITE.get()) {
            tableId = LOOT_GEODE_NETHERRACK;
        } else if (aboveBlock == IterRpgModBlocks.BLACKSTONE_GEODITE.get()) {
            tableId = LOOT_GEODE_BLACKSTONE;
        } else if (aboveBlock == IterRpgModBlocks.ENDSTONE_GEODITE.get()) {
            tableId = LOOT_GEODE_ENDSTONE;
        }
        if (tableId == null) {
            return;
        }
        LootTable table = serverLevel.getServer().getLootData().getLootTable(tableId);
        List<ItemStack> drops = table.getRandomItems(new LootParams.Builder(serverLevel).create(LootContextParamSets.EMPTY));
        if (drops.isEmpty()) {
            return;
        }
        BlockPos belowPos = pos.below();
        IItemHandler targetHandler = null;
        if (serverLevel.getBlockState(belowPos).is(TAG_HAS_INVENTORY_DRILL)) {
            BlockEntity belowBe = serverLevel.getBlockEntity(belowPos);
            if (belowBe != null) {
                targetHandler = belowBe.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP)
                        .orElse(belowBe.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null));
            }
        }
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) {
                continue;
            }
            ItemStack remainder = targetHandler != null
                    ? ItemHandlerHelper.insertItemStacked(targetHandler, drop, false)
                    : drop;
            if (!remainder.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(serverLevel, x + 0.5, y - 0.25, z + 0.5, remainder);
                itemEntity.setDefaultPickUpDelay();
                serverLevel.addFreshEntity(itemEntity);
            }
        }
    }

    /** 幻影巨链存活检查：仅服务端、移除 sendBlockUpdated(3) 与 y=-128 刷掉落物漏洞 */
    public static void handlePhantomChainExist(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be != null) {
            double charge = be.getPersistentData().getDouble("demoncharge");
            if (charge > 1.0) {
                be.getPersistentData().putDouble("demoncharge", charge - 1.0);
                be.setChanged();
                return;
            }
        }
        serverLevel.destroyBlock(pos, false);
    }

    // ==================== 独石碑门与保护 ====================

    private static void propagateMonolithDoorNeighbors(ServerLevel serverLevel, BlockPos center) {
        Block doorBlock = IterRpgModBlocks.MONOLITH_DOOR.get();
        Block starterBlock = IterRpgModBlocks.MONOLITH_DOOR_STARTER.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState nb = serverLevel.getBlockState(cursor);
                    Block b = nb.getBlock();
                    if (b == doorBlock && nb.hasProperty(MonolithDoorBlock.BLOCKSTATE) && nb.getValue(MonolithDoorBlock.BLOCKSTATE) == 0) {
                        serverLevel.setBlock(cursor.immutable(), nb.setValue(MonolithDoorBlock.BLOCKSTATE, 1), 3);
                    } else if (b == starterBlock && nb.hasProperty(MonolithDoorStarterBlock.BLOCKSTATE) && nb.getValue(MonolithDoorStarterBlock.BLOCKSTATE) == 0) {
                        serverLevel.setBlock(cursor.immutable(), nb.setValue(MonolithDoorStarterBlock.BLOCKSTATE, 1), 3);
                    }
                }
            }
        }
    }

    /** 独石碑门启动器：11³ 合并为单次 getBlockState + MutableBlockPos + 提前短路，全 setBlock 仅服务端 */
    public static void handleMonolithDoorActivate(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        int stateVal = blockstate.hasProperty(MonolithDoorStarterBlock.BLOCKSTATE)
                ? blockstate.getValue(MonolithDoorStarterBlock.BLOCKSTATE)
                : -1;
        if (stateVal == 0) {
            Block earthBlock = IterRpgModBlocks.EARTH_RUNESTONE.get();
            Block waterBlock = IterRpgModBlocks.WATER_RUNESTONE.get();
            Block airBlock = IterRpgModBlocks.AIR_RUNESTONE.get();
            Block fireBlock = IterRpgModBlocks.FIRE_RUNESTONE.get();
            Block voidBlock = IterRpgModBlocks.VOID_RUNESTONE.get();
            boolean earth = false, water = false, air = false, fire = false, elemVoid = false;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            int bx = pos.getX(), by = pos.getY(), bz = pos.getZ();

            outer:
            for (int dx = -5; dx <= 5; dx++) {
                for (int dy = -5; dy <= 5; dy++) {
                    for (int dz = -5; dz <= 5; dz++) {
                        cursor.set(bx + dx, by + dy, bz + dz);
                        BlockState st = serverLevel.getBlockState(cursor);
                        Block b = st.getBlock();
                        if (!earth && b == earthBlock && st.hasProperty(EarthRunestoneBlock.BLOCKSTATE) && st.getValue(EarthRunestoneBlock.BLOCKSTATE) == 1) {
                            earth = true;
                        } else if (!water && b == waterBlock && st.hasProperty(WaterRunestoneBlock.BLOCKSTATE) && st.getValue(WaterRunestoneBlock.BLOCKSTATE) == 1) {
                            water = true;
                        } else if (!air && b == airBlock && st.hasProperty(AirRunestoneBlock.BLOCKSTATE) && st.getValue(AirRunestoneBlock.BLOCKSTATE) == 1) {
                            air = true;
                        } else if (!fire && b == fireBlock && st.hasProperty(FireRunestoneBlock.BLOCKSTATE) && st.getValue(FireRunestoneBlock.BLOCKSTATE) == 1) {
                            fire = true;
                        } else if (!elemVoid && b == voidBlock && st.hasProperty(VoidRunestoneBlock.BLOCKSTATE) && st.getValue(VoidRunestoneBlock.BLOCKSTATE) == 1) {
                            elemVoid = true;
                        }
                        if (earth && water && air && fire && elemVoid) {
                            break outer;
                        }
                    }
                }
            }
            if (earth && water && air && fire && elemVoid) {
                BlockState cur = serverLevel.getBlockState(pos);
                if (cur.hasProperty(MonolithDoorStarterBlock.BLOCKSTATE)) {
                    serverLevel.setBlock(pos, cur.setValue(MonolithDoorStarterBlock.BLOCKSTATE, 1), 3);
                }
                propagateMonolithDoorNeighbors(serverLevel, pos);
            }
        } else if (stateVal == 1) {
            BlockState cur = serverLevel.getBlockState(pos);
            if (cur.hasProperty(MonolithDoorStarterBlock.BLOCKSTATE)) {
                serverLevel.setBlock(pos, cur.setValue(MonolithDoorStarterBlock.BLOCKSTATE, 2), 3);
            }
        } else if (stateVal == 2) {
            serverLevel.destroyBlock(pos, false);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_PARTICLE.get(),
                    x + 0.5, y + 0.5, z + 0.5, 8, 0.5, 0.5, 0.5, 0.0);
        }
    }

    public static void handleMonolithDoorTick(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        int stateVal = blockstate.hasProperty(MonolithDoorBlock.BLOCKSTATE)
                ? blockstate.getValue(MonolithDoorBlock.BLOCKSTATE)
                : -1;
        if (stateVal <= 0) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        propagateMonolithDoorNeighbors(serverLevel, pos);
        if (stateVal == 1) {
            BlockState cur = serverLevel.getBlockState(pos);
            if (cur.hasProperty(MonolithDoorBlock.BLOCKSTATE)) {
                serverLevel.setBlock(pos, cur.setValue(MonolithDoorBlock.BLOCKSTATE, 2), 3);
            }
        } else if (stateVal == 2) {
            serverLevel.destroyBlock(pos, false);
            serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_PARTICLE.get(),
                    x + 0.5, y + 0.5, z + 0.5, 8, 0.5, 0.5, 0.5, 0.0);
        }
    }

    public static void handleMonolithRuneActivate(LevelAccessor world, double x, double y, double z, BlockState blockstate, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || itemstack == null || itemstack.isEmpty()) {
            return;
        }
        Item item = itemstack.getItem();
        Block block = blockstate.getBlock();
        IntegerProperty prop = null;
        if (item == IterRpgModItems.EARTH_RUNE.get() && block == IterRpgModBlocks.EARTH_RUNESTONE.get()) {
            prop = EarthRunestoneBlock.BLOCKSTATE;
        } else if (item == IterRpgModItems.WATER_RUNE.get() && block == IterRpgModBlocks.WATER_RUNESTONE.get()) {
            prop = WaterRunestoneBlock.BLOCKSTATE;
        } else if (item == IterRpgModItems.AIR_RUNE.get() && block == IterRpgModBlocks.AIR_RUNESTONE.get()) {
            prop = AirRunestoneBlock.BLOCKSTATE;
        } else if (item == IterRpgModItems.FIRE_RUNE.get() && block == IterRpgModBlocks.FIRE_RUNESTONE.get()) {
            prop = FireRunestoneBlock.BLOCKSTATE;
        } else if (item == IterRpgModItems.VOID_RUNE.get() && block == IterRpgModBlocks.VOID_RUNESTONE.get()) {
            prop = VoidRunestoneBlock.BLOCKSTATE;
        }
        if (prop == null || !blockstate.hasProperty(prop) || blockstate.getValue(prop) != 0) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState cur = serverLevel.getBlockState(pos);
        if (cur.hasProperty(prop)) {
            serverLevel.setBlock(pos, cur.setValue(prop, 1), 3);
        }
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.ELEMENTAL_PARTICLE.get(),
                x + 0.5, y + 0.5, z + 0.5, 32, 0.5, 0.5, 0.5, 0.005);
    }

    public static void handleMonolithDoorOrbClick(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity, ItemStack itemstack) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null) {
            return;
        }
        Block block = blockstate.getBlock();
        IntegerProperty prop = null;
        if (block == IterRpgModBlocks.MONOLITH_DOOR.get()) {
            prop = MonolithDoorBlock.BLOCKSTATE;
        } else if (block == IterRpgModBlocks.MONOLITH_DOOR_STARTER.get()) {
            prop = MonolithDoorStarterBlock.BLOCKSTATE;
        }
        if (prop == null || !blockstate.hasProperty(prop) || blockstate.getValue(prop) != 0) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState cur = serverLevel.getBlockState(pos);
        if (cur.hasProperty(prop)) {
            serverLevel.setBlock(pos, cur.setValue(prop, 1), 3);
        }
        if (entity instanceof Player player && itemstack != null && !itemstack.isEmpty()) {
            player.getCooldowns().addCooldown(itemstack.getItem(), 100);
        }
    }

    public static void handleMonolithProtection(@Nullable Event event, LevelAccessor world, BlockState blockstate, Entity entity) {
        if (entity == null || blockstate == null) {
            return;
        }
        if (!(world instanceof Level level) || level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (!blockstate.is(TAG_MONOLITH_BLOCKS)) {
            return;
        }
        IterRpgModVariables.MapVariables vars = IterRpgModVariables.MapVariables.get(world);
        if (vars.unlocked_earth && vars.unlocked_water && vars.unlocked_air && vars.unlocked_fire && vars.unlocked_void) {
            return;
        }
        if (!IterBugFixHelper.isSurvival(entity)) {
            return;
        }
        boolean near = false;
        double ex = entity.getX();
        double ez = entity.getZ();
        for (int i = 0; i < 12; i++) {
            if (Math.abs(ex - MONOLITH_CENTER_X[i]) <= 50.0 && Math.abs(ez - MONOLITH_CENTER_Z[i]) <= 50.0) {
                near = true;
                break;
            }
        }
        if (!near) {
            return;
        }
        if (entity instanceof Player player) {
            ItemStack mainHand = player.getMainHandItem();
            if (!mainHand.isEmpty()) {
                player.getCooldowns().addCooldown(mainHand.getItem(), 20);
            }
            if (!player.level().isClientSide()) {
                Component msg = IterBugFixConfig.isHardcodedLocalizationEnabled()
                        ? Component.translatable("iterpg.message.monolith_protect")
                        : Component.literal(Component.translatable("iterpg.message.monolith_protect").getString());
                player.displayClientMessage(msg, true);
            }
        }
        if (event != null && event.isCancelable()) {
            event.setCanceled(true);
        }
    }

    // ==================== 奥术花与 Twiffle 作物 ====================

    public static void handleArcaneFlowerAdded(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be != null) {
            be.getPersistentData().putDouble("GrowthTime", 0.0);
            be.setChanged();
        }
        BlockState state = serverLevel.getBlockState(pos);
        if (state.hasProperty(ArcaneFlowerSeedsBlock.STAGE) && state.getValue(ArcaneFlowerSeedsBlock.STAGE) != 0) {
            serverLevel.setBlock(pos, state.setValue(ArcaneFlowerSeedsBlock.STAGE, 0), 3);
        }
    }

    public static void handleArcaneFlowerGrow(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double growthTime = Math.max(0.0, data.getDouble("GrowthTime"));
        if (growthTime >= 12.0) {
            data.putDouble("GrowthTime", 0.0);
            be.setChanged();
            int stage = blockstate.hasProperty(ArcaneFlowerSeedsBlock.STAGE) ? blockstate.getValue(ArcaneFlowerSeedsBlock.STAGE) : -1;
            if (stage >= 2) {
                BlockState cur = serverLevel.getBlockState(pos);
                BlockState flower = copyMatchingProperties(cur, IterRpgModBlocks.ETHERBLOOM.get().defaultBlockState());
                serverLevel.setBlock(pos, flower, 3);
            } else if (stage >= 0) {
                BlockState cur = serverLevel.getBlockState(pos);
                if (cur.hasProperty(ArcaneFlowerSeedsBlock.STAGE) && ArcaneFlowerSeedsBlock.STAGE.getPossibleValues().contains(stage + 1)) {
                    serverLevel.setBlock(pos, cur.setValue(ArcaneFlowerSeedsBlock.STAGE, stage + 1), 3);
                }
            }
        } else {
            data.putDouble("GrowthTime", growthTime + 1.0);
            be.setChanged();
        }
    }

    public static void handleArcaneFlowerUpdateReverse(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double cur = data.getDouble("GrowthTime");
        double next = Math.max(0.0, cur - 1.0);
        if (next != cur) {
            data.putDouble("GrowthTime", next);
            be.setChanged();
        }
    }

    public static void handleTwiffleGrow(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double moisture = data.getDouble("moisture");
        double nutrients = data.getDouble("nutrients");
        double growProgress = data.getDouble("growprogress");
        boolean changed = false;

        if (moisture > 5.0 && nutrients > 5.0) {
            moisture -= 5.0;
            nutrients -= 5.0;
            growProgress += 5.0;
            data.putDouble("moisture", moisture);
            data.putDouble("nutrients", nutrients);
            data.putDouble("growprogress", growProgress);
            changed = true;
        }

        if (growProgress >= 20.0) {
            Direction growDir = Direction.getRandom(serverLevel.random);
            BlockPos targetPos = pos.relative(growDir);
            int bsVal = blockstate.hasProperty(TwiffleBlockBlock.BLOCKSTATE) ? blockstate.getValue(TwiffleBlockBlock.BLOCKSTATE) : -1;
            if (bsVal == 2 && serverLevel.isEmptyBlock(targetPos)
                    && IterRpgModBlocks.TWIFFLE.get().defaultBlockState().canSurvive(serverLevel, targetPos)) {
                // 修复原代码误将 nutrients - 20 写入 growprogress 的笔误
                data.putDouble("growprogress", Math.max(0.0, growProgress - 20.0));
                changed = true;
                serverLevel.setBlock(targetPos, IterRpgModBlocks.TWIFFLE.get().defaultBlockState(), 3);
            } else if (bsVal == 1 && serverLevel.isEmptyBlock(targetPos)) {
                data.putDouble("growprogress", Math.max(0.0, growProgress - 20.0));
                changed = true;
                BlockState bulb = IterRpgModBlocks.TWIFFLE_BULB.get().defaultBlockState();
                if (bulb.hasProperty(TwiffleBulbBlock.FACING)) {
                    bulb = bulb.setValue(TwiffleBulbBlock.FACING, growDir);
                }
                serverLevel.setBlock(targetPos, bulb, 3);
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    public static void handleTwiffleShare(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity srcBe = serverLevel.getBlockEntity(pos);
        if (srcBe == null) {
            return;
        }
        CompoundTag srcData = srcBe.getPersistentData();
        double srcMoisture = srcData.getDouble("moisture");
        double srcNutrients = srcData.getDouble("nutrients");
        if (srcNutrients < 10.0 && srcMoisture < 10.0) {
            return;
        }
        RandomSource random = serverLevel.random;
        int dx = Mth.nextInt(random, -1, 1);
        int dy = Mth.nextInt(random, -1, 1);
        int dz = Mth.nextInt(random, -1, 1);
        if (dx == 0 && dy == 0 && dz == 0) {
            return;
        }
        BlockPos targetPos = pos.offset(dx, dy, dz);
        if (serverLevel.getBlockState(targetPos).getBlock() != IterRpgModBlocks.TWIFFLE_BLOCK.get()) {
            return;
        }
        BlockEntity dstBe = serverLevel.getBlockEntity(targetPos);
        if (dstBe == null) {
            return;
        }
        CompoundTag dstData = dstBe.getPersistentData();
        boolean srcChanged = false;
        boolean dstChanged = false;

        double dstMoisture = dstData.getDouble("moisture");
        if (srcMoisture - 0.5 > dstMoisture && dstMoisture < 32.0) {
            double transfer = Math.min(Math.round(srcMoisture / 2.0), 32.0 - dstMoisture);
            if (transfer > 0.0) {
                dstData.putDouble("moisture", Math.min(32.0, dstMoisture + transfer));
                srcData.putDouble("moisture", Math.max(0.0, srcMoisture - transfer));
                srcChanged = true;
                dstChanged = true;
            }
        }
        double dstNutrients = dstData.getDouble("nutrients");
        if (srcNutrients - 0.5 > dstNutrients && dstNutrients < 32.0) {
            double transfer = Math.min(Math.round(srcNutrients / 2.0), 32.0 - dstNutrients);
            if (transfer > 0.0) {
                dstData.putDouble("nutrients", Math.min(32.0, dstNutrients + transfer));
                srcData.putDouble("nutrients", Math.max(0.0, srcNutrients - transfer));
                srcChanged = true;
                dstChanged = true;
            }
        }
        if (srcChanged) {
            srcBe.setChanged();
        }
        if (dstChanged) {
            dstBe.setChanged();
        }
    }

    public static void handleTwiffleResourceAbsorb(LevelAccessor world, double x, double y, double z, String key, TagKey<Block> sourceTag) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (be == null) {
            return;
        }
        CompoundTag data = be.getPersistentData();
        double current = data.getDouble(key);
        if (current >= 32.0) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.values()) {
            cursor.setWithOffset(pos, dir);
            if (serverLevel.getBlockState(cursor).is(sourceTag)) {
                data.putDouble(key, Math.min(32.0, current + 1.0));
                be.setChanged();
                return;
            }
        }
    }

    public static void handleTwiffleBonemeal(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.setBlock(BlockPos.containing(x, y, z), IterRpgModBlocks.TWIFFLE_BLOCK.get().defaultBlockState(), 3);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, x + 0.5, y + 0.5, z + 0.5, 16, 0.25, 0.25, 0.25, 0.025);
    }

    // ==================== 其他方块过程修复 ====================

    public static void handleCrumblingHivestoneBreak(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof Player) || entity.isShiftKeyDown()) {
            return;
        }
        BlockPos center = BlockPos.containing(x, y, z);
        Block crumbling = IterRpgModBlocks.CRUMBLING_HIVESTONE.get();
        serverLevel.destroyBlock(center, false);
        RandomSource random = serverLevel.random;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 8; i++) {
            cursor.set(center.getX() + Mth.nextInt(random, -1, 1), center.getY(), center.getZ() + Mth.nextInt(random, -1, 1));
            if (serverLevel.getBlockState(cursor).getBlock() == crumbling) {
                BlockPos target = cursor.immutable();
                serverLevel.destroyBlock(target, false);
                serverLevel.updateNeighborsAt(target, serverLevel.getBlockState(target).getBlock());
            }
        }
        serverLevel.updateNeighborsAt(center, serverLevel.getBlockState(center).getBlock());
    }

    public static void handleTearCatcherInteract(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack held = living.getMainHandItem();
        if (!held.is(Items.GLASS_BOTTLE)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = serverLevel.getBlockState(pos);
        if (!state.hasProperty(TearCatcherBlock.BLOCKSTATE) || state.getValue(TearCatcherBlock.BLOCKSTATE) != 3) {
            return;
        }
        serverLevel.setBlock(pos, state.setValue(TearCatcherBlock.BLOCKSTATE, 0), 3);
        if (!IterBugFixHelper.isCreative(entity)) {
            held.shrink(1);
        }
        if (entity instanceof Player player) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(IterRpgModItems.BOTTLE_OF_OBSIDIAN_TEARS.get(), 1));
        }
        playSoundSafe(serverLevel, pos, SOUND_BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        playSoundSafe(serverLevel, pos, SOUND_SOUL_ESCAPE, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void handleTearCatcherTick(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockState state = serverLevel.getBlockState(pos);
        if (!state.hasProperty(TearCatcherBlock.BLOCKSTATE)) {
            return;
        }
        int levelVal = state.getValue(TearCatcherBlock.BLOCKSTATE);
        if (levelVal >= 3) {
            return;
        }
        BlockEntity be = serverLevel.getBlockEntity(pos);
        if (serverLevel.getBlockState(pos.above(2)).getBlock() == Blocks.CRYING_OBSIDIAN && serverLevel.isEmptyBlock(pos.above())) {
            if (be != null) {
                double tears = be.getPersistentData().getDouble("tears") + 1.0;
                if (tears >= 8.0) {
                    be.getPersistentData().putDouble("tears", 0.0);
                    be.setChanged();
                    levelVal++;
                    serverLevel.setBlock(pos, state.setValue(TearCatcherBlock.BLOCKSTATE, levelVal), 3);
                    state = serverLevel.getBlockState(pos);
                } else {
                    be.getPersistentData().putDouble("tears", tears);
                    be.setChanged();
                }
            }
        } else if (be != null && be.getPersistentData().getDouble("tears") >= 8.0) {
            be.getPersistentData().putDouble("tears", 0.0);
            be.setChanged();
            levelVal++;
            serverLevel.setBlock(pos, state.setValue(TearCatcherBlock.BLOCKSTATE, levelVal), 3);
            state = serverLevel.getBlockState(pos);
        }

        if (levelVal < 3 && serverLevel.getBlockState(pos.above()).getBlock() == Blocks.CRYING_OBSIDIAN) {
            serverLevel.setBlock(pos.above(), Blocks.OBSIDIAN.defaultBlockState(), 3);
            if (state.hasProperty(TearCatcherBlock.BLOCKSTATE)) {
                serverLevel.setBlock(pos, state.setValue(TearCatcherBlock.BLOCKSTATE, 3), 3);
            }
        }
    }

    public static void handleGrimKeyPass(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        Block block = serverLevel.getBlockState(pos).getBlock();
        BlockState replacement = null;
        if (block == IterRpgModBlocks.GRIM_KEYHOLE.get()
                || block == IterRpgModBlocks.SPIRE_SPAWNER.get()
                || block == IterRpgModBlocks.GRAND_SPIRE_SPAWNER.get()) {
            // 修复原代码写入 Blocks.VOID_AIR 的问题，统一使用标准 AIR
            replacement = Blocks.AIR.defaultBlockState();
        } else if (block == IterRpgModBlocks.CHARGED_GRIMSTONE_BRICKS.get()) {
            replacement = IterRpgModBlocks.GRIMSTONE_BRICKS.get().defaultBlockState();
        } else if (block == IterRpgModBlocks.GRIM_SOULTRAP.get()
                || block == IterRpgModBlocks.BARRIER_PROJECTOR.get()
                || block == IterRpgModBlocks.RUNIC_GRIMSTONE.get()
                || block == IterRpgModBlocks.GRIMACE_TRAP.get()) {
            replacement = IterRpgModBlocks.POLISHED_GRIMSTONE.get().defaultBlockState();
        }
        if (replacement == null) {
            return;
        }
        serverLevel.setBlock(pos, replacement, 3);
        serverLevel.sendParticles((SimpleParticleType) IterRpgModParticleTypes.WEEPER_TEAR_PARTICLE.get(),
                x + 0.5, y + 0.5, z + 0.5, 32, 0.25, 0.25, 0.25, 0.025);
        playSoundSafe(serverLevel, pos, SOUND_ENDER_EYE_DEATH, SoundSource.BLOCKS, 1.0F, 0.5F);
        serverLevel.updateNeighborsAt(pos, replacement.getBlock());
    }

    public static void handleCoinpileDestroyed(LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || IterBugFixHelper.isCreative(entity)) {
            return;
        }
        if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            return;
        }
        int stage = blockstate.hasProperty(CoinPileBlock.STAGE) ? blockstate.getValue(CoinPileBlock.STAGE) : -1;
        int count = 4 + stage;
        if (count <= 0) {
            return;
        }
        ItemEntity drop = new ItemEntity(serverLevel, x + 0.5, y + 0.25, z + 0.5, new ItemStack(IterRpgModItems.COIN.get(), count));
        drop.setPickUpDelay(Mth.nextInt(serverLevel.random, 9, 11));
        serverLevel.addFreshEntity(drop);
    }

    public static void handleCoinPilePutCoinEvent(PlayerInteractEvent.RightClickBlock event) {
        if (event == null || event.isCanceled() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (player == null || level == null || pos == null) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() != IterRpgModBlocks.COIN_PILE.get() || !state.hasProperty(CoinPileBlock.STAGE)) {
            return;
        }
        int stage = state.getValue(CoinPileBlock.STAGE);
        ItemStack mainHand = player.getMainHandItem();
        if (mainHand.is(IterRpgModItems.COIN.get()) && stage < 6) {
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.setBlock(pos, state.setValue(CoinPileBlock.STAGE, stage + 1), 3);
                if (!IterBugFixHelper.isCreative(player)) {
                    mainHand.shrink(1);
                }
            }
            player.swing(InteractionHand.MAIN_HAND);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        } else if (mainHand.isEmpty() && stage > 0) {
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.setBlock(pos, state.setValue(CoinPileBlock.STAGE, stage - 1), 3);
                ItemEntity drop = new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        new ItemStack(IterRpgModItems.COIN.get(), 1));
                drop.setPickUpDelay(5);
                serverLevel.addFreshEntity(drop);
            }
            player.swing(InteractionHand.MAIN_HAND);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    public static void handleCoinPilePutCoinDirect(@Nullable Event event, LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity) {
        if (event instanceof PlayerInteractEvent.RightClickBlock clickEvent) {
            handleCoinPilePutCoinEvent(clickEvent);
            return;
        }
        if (event != null && event.isCanceled()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        if (blockstate.getBlock() != IterRpgModBlocks.COIN_PILE.get() || !blockstate.hasProperty(CoinPileBlock.STAGE)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        int stage = blockstate.getValue(CoinPileBlock.STAGE);
        ItemStack mainHand = living.getMainHandItem();
        if (mainHand.is(IterRpgModItems.COIN.get()) && stage < 6) {
            living.swing(InteractionHand.MAIN_HAND, true);
            serverLevel.setBlock(pos, blockstate.setValue(CoinPileBlock.STAGE, stage + 1), 3);
            if (!IterBugFixHelper.isCreative(living)) {
                mainHand.shrink(1);
            }
        } else if (mainHand.isEmpty() && stage > 0) {
            serverLevel.setBlock(pos, blockstate.setValue(CoinPileBlock.STAGE, stage - 1), 3);
            ItemEntity drop = new ItemEntity(serverLevel, x + 0.5, y + 0.5, z + 0.5, new ItemStack(IterRpgModItems.COIN.get(), 1));
            drop.setPickUpDelay(5);
            serverLevel.addFreshEntity(drop);
        }
    }

    public static void handleTntBarrelDrop(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || IterBugFixHelper.isCreative(entity)) {
            return;
        }
        if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS)) {
            return;
        }
        ItemEntity drop = new ItemEntity(serverLevel, x + 0.5, y + 0.5, z + 0.5, new ItemStack(IterRpgModBlocks.GUNPOWDER_BARREL.get()));
        drop.setPickUpDelay(10);
        serverLevel.addFreshEntity(drop);
    }

    public static void handleTntBarrelExplosion(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        serverLevel.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        serverLevel.explode(null, x + 0.5, y + 0.5, z + 0.5, 5.0F, Level.ExplosionInteraction.TNT);
        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + 0.5, y + 0.5, z + 0.5, 64, 1.25, 1.25, 1.25,
                Mth.nextDouble(serverLevel.random, 0.1, 0.25));
        serverLevel.sendParticles(ParticleTypes.FLAME, x + 0.5, y + 0.5, z + 0.5, 64, 1.25, 1.25, 1.25,
                Mth.nextDouble(serverLevel.random, 0.1, 0.25));
    }

    public static void handleVaseProjectileDestroy(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!serverLevel.getGameRules().getBoolean(IterRpgModGameRules.FRAGILEBLOCKS)) {
            return;
        }
        serverLevel.destroyBlock(BlockPos.containing(x, y, z), true);
        ExplosionExpDropProcedure.execute(serverLevel, x, y, z);
    }

    public static void handleVaseBatSpawn(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !IterBugFixHelper.isSurvival(entity)) {
            return;
        }
        if (Mth.nextInt(serverLevel.random, 1, 25) == 5) {
            Entity bat = EntityType.BAT.spawn(serverLevel, BlockPos.containing(x + 0.5, y + 0.5, z + 0.5), MobSpawnType.MOB_SUMMONED);
            if (bat != null) {
                bat.setYRot(serverLevel.random.nextFloat() * 360.0F);
            }
        }
    }

    public static void handleRandomVasePlace(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        double chance = Mth.nextDouble(serverLevel.random, 1.0, 12.0);
        Block chosen;
        if (chance >= 9.0) {
            chosen = IterRpgModBlocks.BIG_VASE.get();
        } else if (chance >= 5.0) {
            chosen = IterRpgModBlocks.VASE.get();
        } else {
            chosen = IterRpgModBlocks.SMALL_VASE.get();
        }
        serverLevel.setBlock(BlockPos.containing(x, y, z), chosen.defaultBlockState(), 3);
    }

    public static void handleRandomCaveEncounterActivate(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        RandomSource random = serverLevel.random;
        int decide = Mth.nextInt(random, 1, 6);
        Block chosen;
        if (decide <= 4) {
            double chance = Mth.nextDouble(random, 1.0, 12.0);
            if (chance >= 9.0) {
                chosen = IterRpgModBlocks.BIG_VASE.get();
            } else if (chance >= 5.0) {
                chosen = IterRpgModBlocks.VASE.get();
            } else {
                chosen = IterRpgModBlocks.SMALL_VASE.get();
            }
        } else if (decide == 5) {
            chosen = IterRpgModBlocks.SPIDER_EGG.get();
        } else {
            chosen = IterRpgModBlocks.GUNPOWDER_BARREL.get();
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        serverLevel.setBlock(pos, chosen.defaultBlockState(), 3);
        serverLevel.updateNeighborsAt(pos, chosen);
    }

    // ==================== 蜘蛛相关方块过程 ====================

    public static void handleCocoonBreak(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !IterBugFixHelper.isSurvival(entity)) {
            return;
        }
        ItemStack held = entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, held) != 0) {
            return;
        }
        OreExpDropProcedure.execute(serverLevel, x, y, z, entity);
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        RandomSource random = serverLevel.random;
        int count = Mth.nextInt(random, 2, 4);
        for (int i = 0; i < count; i++) {
            Entity spawned = IterRpgModEntities.SPIDERLING.get().spawn(
                    serverLevel,
                    BlockPos.containing(
                            x + Mth.nextDouble(random, 0.3, 0.7),
                            y + Mth.nextDouble(random, 0.2, 0.8),
                            z + Mth.nextDouble(random, 0.3, 0.7)),
                    MobSpawnType.MOB_SUMMONED);
            if (spawned != null) {
                spawned.setYRot(random.nextFloat() * 360.0F);
            }
        }
    }

    public static void handleInfestedHivestoneBreak(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || entity == null || !IterBugFixHelper.isSurvivalOrAdventure(entity)) {
            return;
        }
        ItemStack held = entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, held) != 0) {
            return;
        }
        if (serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        RandomSource random = serverLevel.random;
        int silverfishCount = Mth.nextInt(random, 1, 2);
        for (int i = 0; i < silverfishCount; i++) {
            spawnJittered(serverLevel, EntityType.SILVERFISH, x, y, z);
        }
        if (random.nextBoolean()) {
            spawnJittered(serverLevel, EntityType.CAVE_SPIDER, x, y, z);
        } else {
            int spiderCount = Mth.nextInt(random, 1, 2);
            for (int i = 0; i < spiderCount; i++) {
                spawnJittered(serverLevel, IterRpgModEntities.SPIDERLING.get(), x, y, z);
            }
        }
    }

    public static void handleInfestedHivestoneExplode(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel) || serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        RandomSource random = serverLevel.random;
        int spiderCount = Mth.nextInt(random, 1, 2);
        for (int i = 0; i < spiderCount; i++) {
            spawnJittered(serverLevel, IterRpgModEntities.SPIDERLING.get(), x, y, z);
        }
        if (random.nextBoolean()) {
            spawnJittered(serverLevel, EntityType.CAVE_SPIDER, x, y, z);
        } else {
            int silverfishCount = Mth.nextInt(random, 1, 2);
            for (int i = 0; i < silverfishCount; i++) {
                spawnJittered(serverLevel, EntityType.SILVERFISH, x, y, z);
            }
        }
    }

    private static void spawnJittered(ServerLevel serverLevel, EntityType<?> type, double x, double y, double z) {
        RandomSource random = serverLevel.random;
        Entity spawned = type.spawn(
                serverLevel,
                BlockPos.containing(
                        x + Mth.nextDouble(random, 0.2, 0.8),
                        y + Mth.nextDouble(random, 0.2, 0.8),
                        z + Mth.nextDouble(random, 0.2, 0.8)),
                MobSpawnType.MOB_SUMMONED);
        if (spawned != null) {
            spawned.setYRot(random.nextFloat() * 360.0F);
        }
    }

    public static void handleSpiderEggHatch(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel) || serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        AABB playerBox = new AABB(x - 6.0, y - 6.0, z - 6.0, x + 6.0, y + 6.0, z + 6.0);
        List<Player> players = serverLevel.getEntitiesOfClass(Player.class, playerBox, IterBugFixHelper::isSurvivalOrAdventure);
        if (players.isEmpty()) {
            return;
        }
        // 限制附近小蜘蛛密度，防止洞穴密集虫卵雪崩刷怪
        AABB densityBox = new AABB(x - 12.0, y - 12.0, z - 12.0, x + 12.0, y + 12.0, z + 12.0);
        if (serverLevel.getEntitiesOfClass(SpiderlingEntity.class, densityBox).size() >= 16) {
            return;
        }
        RandomSource random = serverLevel.random;
        Vec3 eggCenter = new Vec3(x + 0.5, y + 0.4, z + 0.5);
        for (Player player : players) {
            double dist = eggCenter.distanceTo(new Vec3(player.getX(), player.getY() + player.getBbHeight() * 0.5, player.getZ()));
            if (dist <= Mth.nextDouble(random, 0.0, 6.0)) {
                BlockPos pos = BlockPos.containing(x, y, z);
                serverLevel.destroyBlock(pos, false);
                int count = Mth.nextInt(random, 3, 5);
                for (int i = 0; i < count; i++) {
                    Entity spawned = IterRpgModEntities.SPIDERLING.get().spawn(
                            serverLevel,
                            BlockPos.containing(
                                    x + Mth.nextDouble(random, 0.3, 0.7),
                                    y + Mth.nextDouble(random, 0.2, 0.8),
                                    z + Mth.nextDouble(random, 0.3, 0.7)),
                            MobSpawnType.MOB_SUMMONED);
                    if (spawned != null) {
                        spawned.setYRot(random.nextFloat() * 360.0F);
                    }
                }
                break;
            }
        }
    }

    public static void handleSpiderEggMagicHatch(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel) || serverLevel.getDifficulty() == Difficulty.PEACEFUL) {
            return;
        }
        if (serverLevel.getGameRules().getBoolean(IterRpgModGameRules.BUILDINGDEBUG)) {
            return;
        }
        AABB playerBox = AABB.ofSize(new Vec3(x, y, z), 16.0, 16.0, 16.0);
        if (serverLevel.getEntitiesOfClass(Player.class, playerBox).isEmpty()) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.ENCHANT, x + 0.5, y + 1.5, z + 0.5, 16, 0.3, 0.3, 0.3, 0.0);
        BlockPos pos = BlockPos.containing(x, y, z);
        int delay = Mth.nextInt(serverLevel.random, 20, 30);
        IterRpgMod.queueServerWork(delay, () -> {
            if (!serverLevel.isLoaded(pos)) {
                return;
            }
            if (serverLevel.getBlockState(pos).getBlock() == IterRpgModBlocks.SPIDER_EGG.get()) {
                serverLevel.destroyBlock(pos, false);
                CocoonExplodeProcedure.execute(serverLevel, x, y, z);
            }
        });
    }

    public static void handleRunicHivestoneHatch(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        // 合并原 64 个单粒子包为 1 个批量发包
        serverLevel.sendParticles(ParticleTypes.ENCHANT, x + 0.5, y + 0.5, z + 0.5, 64, 0.25, 0.25, 0.25, 0.0);
        RandomSource random = serverLevel.random;
        Block spiderEgg = IterRpgModBlocks.SPIDER_EGG.get();
        int bx = Mth.floor(x);
        int by = Mth.floor(y);
        int bz = Mth.floor(z);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        Set<BlockPos> triggered = new HashSet<>();
        for (int i = 0; i < 64; i++) {
            int dx = Mth.nextInt(random, -6, 6);
            int dy = Mth.nextInt(random, -3, 3);
            int dz = Mth.nextInt(random, -6, 6);
            cursor.set(bx + dx, by + dy, bz + dz);
            if (serverLevel.getBlockState(cursor).getBlock() == spiderEgg) {
                BlockPos eggPos = cursor.immutable();
                if (triggered.add(eggPos)) {
                    handleSpiderEggMagicHatch(serverLevel, eggPos.getX(), eggPos.getY(), eggPos.getZ());
                }
            }
        }
    }

    // ==================== 巫泥与元素封印与深渊石英 ====================

    private static boolean isBaseWitchmudPotion(ItemStack stack) {
        if (stack.isEmpty() || !stack.is(Items.POTION)) {
            return false;
        }
        String potion = IterBugFixHelper.getTagString(stack, "Potion");
        return "minecraft:awkward".equals(potion)
                || "minecraft:thick".equals(potion)
                || "minecraft:mundane".equals(potion);
    }

    public static void handleWitchmudConvertEvent(PlayerInteractEvent.RightClickBlock event) {
        if (event == null || event.isCanceled()) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (player == null || level == null || pos == null) {
            return;
        }
        InteractionHand hand = event.getHand();
        ItemStack held = player.getItemInHand(hand);
        if (!isBaseWitchmudPotion(held)) {
            return;
        }
        Block target = level.getBlockState(pos).getBlock();
        if (target != Blocks.DIRT && target != Blocks.MUD) {
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.setBlock(pos, IterRpgModBlocks.WITCHMUD.get().defaultBlockState(), 3);
            serverLevel.sendParticles(ParticleTypes.ENTITY_EFFECT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16, 0.25, 0.25, 0.25, 0.025);
            if (!IterBugFixHelper.isCreative(player)) {
                held.shrink(1);
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.GLASS_BOTTLE, 1));
            }
        }
        player.swing(hand);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    public static void handleWitchmudConvertDirect(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
        if (event instanceof PlayerInteractEvent.RightClickBlock clickEvent) {
            handleWitchmudConvertEvent(clickEvent);
            return;
        }
        if (event != null && event.isCanceled()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof LivingEntity living)) {
            return;
        }
        ItemStack held = living.getMainHandItem();
        if (!isBaseWitchmudPotion(held)) {
            held = living.getOffhandItem();
            if (!isBaseWitchmudPotion(held)) {
                return;
            }
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        Block target = serverLevel.getBlockState(pos).getBlock();
        if (target != Blocks.DIRT && target != Blocks.MUD) {
            return;
        }
        serverLevel.setBlock(pos, IterRpgModBlocks.WITCHMUD.get().defaultBlockState(), 3);
        serverLevel.sendParticles(ParticleTypes.ENTITY_EFFECT, x + 0.5, y + 0.5, z + 0.5, 16, 0.25, 0.25, 0.25, 0.025);
        if (!IterBugFixHelper.isCreative(living)) {
            held.shrink(1);
            if (living instanceof Player player) {
                ItemHandlerHelper.giveItemToPlayer(player, new ItemStack(Items.GLASS_BOTTLE, 1));
            }
        }
    }

    public static void handleWitchmudGolemSpawn(@Nullable Event event, LevelAccessor world, double x, double y, double z, BlockState blockstate, Entity entity) {
        if (event != null && event.isCanceled()) {
            return;
        }
        if (!(world instanceof ServerLevel serverLevel) || entity == null || blockstate == null) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        if (blockstate.getBlock() != IterRpgModBlocks.CATTAIL.get()
                || serverLevel.getBlockState(pos.below()).getBlock() != IterRpgModBlocks.WITCHMUD.get()) {
            return;
        }
        // 删除原 y=-69 虚空 dropResources 漏洞，直接移除香蒲与巫泥并生成泥偶
        serverLevel.destroyBlock(pos, false);
        int cattailId = Block.getId(IterRpgModBlocks.CATTAIL.get().defaultBlockState());
        serverLevel.levelEvent(2001, pos, cattailId);
        serverLevel.levelEvent(2001, pos.above(), cattailId);
        serverLevel.destroyBlock(pos.below(), false);

        Entity spawned = IterRpgModEntities.MUDKIN.get().spawn(
                serverLevel, BlockPos.containing(x + 0.5, y - 0.5, z + 0.5), MobSpawnType.MOB_SUMMONED);
        if (spawned != null) {
            spawned.setYRot(serverLevel.random.nextFloat() * 360.0F);
            if (spawned instanceof TamableAnimal tamable && entity instanceof Player owner) {
                tamable.tame(owner);
            }
        }
    }

    /** 5 个元素封印破坏统一处理：服务端 sendParticles 替换 350 次空转 addParticle，直接发可翻译广播组件 */
    public static void handleSealBroken(LevelAccessor world, double x, double y, double z, String element) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        IterRpgModVariables.MapVariables vars = IterRpgModVariables.MapVariables.get(serverLevel);
        SimpleParticleType particle;
        EntityType<?> elemental;
        String key1;
        String key2;
        switch (element) {
            case "air" -> {
                if (vars.unlocked_air) {
                    return;
                }
                vars.unlocked_air = true;
                particle = (SimpleParticleType) IterRpgModParticleTypes.AIR_SIGIL.get();
                elemental = IterRpgModEntities.AIR_ELEMENTAL.get();
                key1 = "iterpg.global.airseal";
                key2 = "iterpg.global.airseal1";
            }
            case "earth" -> {
                if (vars.unlocked_earth) {
                    return;
                }
                vars.unlocked_earth = true;
                particle = (SimpleParticleType) IterRpgModParticleTypes.EARTH_SIGIL.get();
                elemental = IterRpgModEntities.EARTH_ELEMENTAL.get();
                key1 = "iterpg.global.earthseal";
                key2 = "iterpg.global.earthseal1";
            }
            case "fire" -> {
                if (vars.unlocked_fire) {
                    return;
                }
                vars.unlocked_fire = true;
                particle = (SimpleParticleType) IterRpgModParticleTypes.FIRE_SIGIL.get();
                elemental = IterRpgModEntities.FIRE_ELEMENTAL.get();
                key1 = "iterpg.global.fireseal";
                key2 = "iterpg.global.fireseal1";
            }
            case "void" -> {
                if (vars.unlocked_void) {
                    return;
                }
                vars.unlocked_void = true;
                particle = (SimpleParticleType) IterRpgModParticleTypes.VOID_SIGIL.get();
                elemental = IterRpgModEntities.VOID_ELEMENTAL.get();
                key1 = "iterpg.global.voidseal";
                key2 = "iterpg.global.voidseal1";
            }
            case "water" -> {
                if (vars.unlocked_water) {
                    return;
                }
                vars.unlocked_water = true;
                particle = (SimpleParticleType) IterRpgModParticleTypes.WATER_SIGIL.get();
                elemental = IterRpgModEntities.WATER_ELEMENTAL.get();
                key1 = "iterpg.global.waterseal";
                key2 = "iterpg.global.waterseal1";
            }
            default -> {
                return;
            }
        }
        vars.syncData(serverLevel);
        // 用服务端 sendParticles 替换原 350 次服务端空转 world.addParticle，双端可见且仅 2 个网络包
        serverLevel.sendParticles(particle, x + 0.5, y + 0.5, z + 0.5, 80, 0.5, 0.5, 0.5, 0.25);
        serverLevel.sendParticles(particle, x + 0.5, y + 2.0, z + 0.5, 100, 12.0, 3.0, 12.0, 0.05);

        Entity spawned = elemental.spawn(serverLevel, BlockPos.containing(x + 0.5, y, z + 0.5), MobSpawnType.MOB_SUMMONED);
        if (spawned != null) {
            RandomSource random = serverLevel.random;
            spawned.setDeltaMovement(Mth.nextDouble(random, -0.05, 0.05), 0.05, Mth.nextDouble(random, -0.05, 0.05));
        }

        if (serverLevel.getServer() != null) {
            boolean localize = IterBugFixConfig.isHardcodedLocalizationEnabled();
            Component msg1 = localize ? Component.translatable(key1) : Component.literal(Component.translatable(key1).getString());
            Component msg2 = localize ? Component.translatable(key2) : Component.literal(Component.translatable(key2).getString());
            serverLevel.getServer().getPlayerList().broadcastSystemMessage(msg1, false);
            serverLevel.getServer().getPlayerList().broadcastSystemMessage(msg2, false);
        }
        SealsAdvancementsProcedure.execute(serverLevel, x, y, z);
    }

    public static void handleAbyssQuartzGrow(LevelAccessor world, double x, double y, double z) {
        if (!(world instanceof ServerLevel serverLevel)) {
            return;
        }
        if (y > -58.0 || serverLevel.dimension() != Level.OVERWORLD || serverLevel.random.nextDouble() < 0.95) {
            return;
        }
        BlockPos pos = BlockPos.containing(x, y, z);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean nearBedrock = false;
        for (Direction dir : Direction.values()) {
            cursor.setWithOffset(pos, dir);
            if (serverLevel.getBlockState(cursor).getBlock() == Blocks.BEDROCK) {
                nearBedrock = true;
                break;
            }
        }
        if (!nearBedrock) {
            return;
        }
        Direction chosenDir = null;
        for (int i = 0; i < 8; i++) {
            Direction dir = Direction.getRandom(serverLevel.random);
            cursor.setWithOffset(pos, dir);
            if (serverLevel.isEmptyBlock(cursor)) {
                chosenDir = dir;
                break;
            }
        }
        if (chosenDir == null) {
            cursor.setWithOffset(pos, Direction.UP);
            if (serverLevel.isEmptyBlock(cursor)) {
                chosenDir = Direction.UP;
            }
        }
        if (chosenDir != null) {
            BlockState quartz = IterRpgModBlocks.ABYSS_QUARTZ.get().defaultBlockState();
            if (quartz.hasProperty(AbyssQuartzBlock.FACING)) {
                quartz = quartz.setValue(AbyssQuartzBlock.FACING, chosenDir);
            }
            serverLevel.setBlock(pos.relative(chosenDir), quartz, 3);
        }
    }
}
