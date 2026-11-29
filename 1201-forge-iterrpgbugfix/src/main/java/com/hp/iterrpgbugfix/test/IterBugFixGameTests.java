package com.hp.iterrpgbugfix.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.hp.iterrpgbugfix.IterRpgBugFixMod;
import com.hp.iterrpgbugfix.mixin.block.RandomizableContainerLootAccessor;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.tags.ITag;
import net.minecraftforge.registries.tags.ITagManager;
import net.thirdlife.iterrpg.IterRpgMod;
import net.thirdlife.iterrpg.block.entity.GrimLockerBlockEntity;
import net.thirdlife.iterrpg.block.entity.NetherChestBlockEntity;
import net.thirdlife.iterrpg.entity.FireballProjectileProjectileEntity;
import net.thirdlife.iterrpg.entity.PebbleheadEntity;
import net.thirdlife.iterrpg.init.IterRpgModBlockEntities;
import net.thirdlife.iterrpg.init.IterRpgModBlocks;
import net.thirdlife.iterrpg.init.IterRpgModEnchantments;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.procedures.GetBulletDamageBonusProcedure;
import net.thirdlife.iterrpg.procedures.GrimLockerTickProcedure;
import net.thirdlife.iterrpg.procedures.RingCalculateProcedure;
import net.thirdlife.iterrpg.procedures.StarlessnessStrikeProcedure;
import net.thirdlife.iterrpg.procedures.StatCalculateProcedure;
import net.thirdlife.iterrpg.procedures.WandReturnManaProcedure;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import net.thirdlife.iterrpg.world.inventory.CoinPouchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GrimLockerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherChestGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SpellbookGuiMenu;
import net.thirdlife.iterrpg.world.inventory.TradingScreenMenu;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.InputStreamReader;
import java.io.StringReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * Iter RPG Bug Fixes（1.20.1 Forge）服务端综合自动化 GameTest 验收套件。
 * 使用 @PrefixGameTestTemplate(false) 统一复用 1x1 空结构模板 iterrpgbugfix:empty。
 */
@GameTestHolder(IterRpgBugFixMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class IterBugFixGameTests {

    /** 全部 10 个 Curios 物品标签槽位名 */
    private static final List<String> ALL_10_CURIOS_SLOTS = List.of(
            "back", "belt", "body", "bracelet", "charm",
            "curio", "hands", "head", "necklace", "ring"
    );

    /** 全部 22 张实体战利品表名称 */
    private static final List<String> ALL_22_ENTITY_LOOT_TABLES = List.of(
            "air_elemental", "axebeak", "chaos_apparition", "earth_elemental",
            "fire_elemental", "giant_spider", "goblin", "goblin_warrior",
            "griever", "grimace", "hobgoblin", "insatiable",
            "mournstone", "prismauler", "prismaw", "sorrowsealed",
            "spiderling", "star_worm", "void_elemental", "water_elemental",
            "weeper", "witchmud_golem"
    );

    private IterBugFixGameTests() {
    }

    /**
     * 1. 全量 Mixin 字节码审计，确保全部注入目标、签名与映射零异常。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void mixinAuditAllTargetsClean(GameTestHelper helper) {
        MixinEnvironment.getCurrentEnvironment().audit();
        helper.succeed();
    }

    /**
     * 2. 校验全部 132 个方块的地图色、按钮/压力板无碰撞箱、遮光值与 MCR-08/MCR-41 挖掘及原版功能标签。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyBlocksMapColorsHarvestAndCollision(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(new BlockPos(0, 1, 0));

        // 2.1 遍历全部 132 个注册方块，校验均具备有效地图色（非 MapColor.NONE）
        int totalBlocks = 0;
        List<String> missingMapColors = new ArrayList<>();
        for (RegistryObject<Block> entry : IterRpgModBlocks.REGISTRY.getEntries()) {
            totalBlocks++;
            MapColor color = entry.get().defaultBlockState().getMapColor(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
            if (color == MapColor.NONE) {
                missingMapColors.add(entry.getId().toString());
            }
        }
        helper.assertTrue(totalBlocks == 132, "期望 Iter RPG 注册方块数为 132，实际为 " + totalBlocks);
        helper.assertTrue(missingMapColors.isEmpty(),
                "仍有 " + missingMapColors.size() + " 个方块返回 MapColor.NONE：" + missingMapColors);

        // 2.2 校验神圣木按钮与神圣木压力板碰撞箱为空
        helper.assertTrue(
                IterRpgModBlocks.SACRED_BUTTON.get().defaultBlockState().getCollisionShape(level, absPos).isEmpty(),
                "SacredButtonBlock 碰撞箱必须为空"
        );
        helper.assertTrue(
                IterRpgModBlocks.SACRED_PRESSURE_PLATE.get().defaultBlockState().getCollisionShape(level, absPos).isEmpty(),
                "SacredPressurePlateBlock 碰撞箱必须为空"
        );

        // 2.3 校验实心遮光 15 与镂空刷怪笼遮光 0
        int grimaceTrapLight = IterRpgModBlocks.GRIMACE_TRAP.get().defaultBlockState().getLightBlock(level, absPos);
        helper.assertTrue(grimaceTrapLight == 15, "GrimaceTrapBlock 遮光值应为 15，实际为 " + grimaceTrapLight);

        BlockState doubleSacredSlab = IterRpgModBlocks.SACRED_SLAB.get().defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.DOUBLE);
        int doubleSlabLight = doubleSacredSlab.getLightBlock(level, absPos);
        helper.assertTrue(doubleSlabLight == 15, "SacredSlabBlock(DOUBLE) 遮光值应为 15，实际为 " + doubleSlabLight);

        int goblinSpawnerLight = IterRpgModBlocks.GOBLIN_SPAWNER.get().defaultBlockState().getLightBlock(level, absPos);
        helper.assertTrue(goblinSpawnerLight == 0, "GoblinSpawnerBlock 遮光值应为 0，实际为 " + goblinSpawnerLight);

        // 2.4 校验 9 个新增 mineable/pickaxe 标签与 2 个新增 mineable/axe 标签全部生效
        List<RegistryObject<Block>> addedPickaxeBlocks = List.of(
                IterRpgModBlocks.ABYSS_QUARTZ,
                IterRpgModBlocks.ABYSSQUARTZ_BLOCK,
                IterRpgModBlocks.AIR_RUNESTONE,
                IterRpgModBlocks.EARTH_RUNESTONE,
                IterRpgModBlocks.FIRE_RUNESTONE,
                IterRpgModBlocks.GRIM_LOCKER,
                IterRpgModBlocks.TEAR_CATCHER,
                IterRpgModBlocks.VOID_RUNESTONE,
                IterRpgModBlocks.WATER_RUNESTONE
        );
        for (RegistryObject<Block> blockObj : addedPickaxeBlocks) {
            helper.assertTrue(blockObj.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_PICKAXE),
                    "方块缺失 minecraft:mineable/pickaxe 标签：" + blockObj.getId());
        }

        List<RegistryObject<Block>> addedAxeBlocks = List.of(
                IterRpgModBlocks.SACRED_SLAB,
                IterRpgModBlocks.SACRED_STAIRS
        );
        for (RegistryObject<Block> blockObj : addedAxeBlocks) {
            helper.assertTrue(blockObj.get().defaultBlockState().is(BlockTags.MINEABLE_WITH_AXE),
                    "方块缺失 minecraft:mineable/axe 标签：" + blockObj.getId());
        }

        // 2.5 校验补充挖掘等级与神圣木/植物原版功能标签
        helper.assertTrue(IterRpgModBlocks.ABYSSQUARTZ_BLOCK.get().defaultBlockState().is(BlockTags.NEEDS_STONE_TOOL),
                "abyssquartz_block 缺失 minecraft:needs_stone_tool 标签");
        helper.assertTrue(IterRpgModBlocks.GRIM_LOCKER.get().defaultBlockState().is(BlockTags.NEEDS_IRON_TOOL),
                "grim_locker 缺失 minecraft:needs_iron_tool 标签");
        helper.assertTrue(IterRpgModBlocks.TEAR_CATCHER.get().defaultBlockState().is(BlockTags.NEEDS_DIAMOND_TOOL),
                "tear_catcher 缺失 minecraft:needs_diamond_tool 标签");
        helper.assertTrue(IterRpgModBlocks.SACRED_PLANKS.get().defaultBlockState().is(BlockTags.PLANKS),
                "sacred_planks 缺失 minecraft:planks 标签");
        helper.assertTrue(IterRpgModBlocks.TWIFFLE.get().defaultBlockState().is(BlockTags.SMALL_FLOWERS),
                "twiffle 缺失 minecraft:small_flowers 标签");

        helper.succeed();
    }

    /**
     * 3. 校验全部 77 实体追踪半径、核心 MobCategory、Pebblehead /kill 放行、29 种投射物安全与火球进水不删发射者。
     */
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void verifyEntitiesRegistrationAndP0Fixes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relPos = new BlockPos(0, 1, 0);
        BlockPos absPos = helper.absolutePos(relPos);

        // 3.1 遍历全部 77 个注册实体，校验 clientTrackingRange() <= 10 区块
        int totalEntities = 0;
        List<String> oversizedRanges = new ArrayList<>();
        for (RegistryObject<EntityType<?>> entry : IterRpgModEntities.REGISTRY.getEntries()) {
            totalEntities++;
            int range = entry.get().clientTrackingRange();
            if (range < 4 || range > 10) {
                oversizedRanges.add(entry.getId() + "=" + range);
            }
        }
        helper.assertTrue(totalEntities == 77, "期望 Iter RPG 注册实体数为 77，实际为 " + totalEntities);
        helper.assertTrue(oversizedRanges.isEmpty(), "存在追踪半径不在 [4, 10] 区块内的实体：" + oversizedRanges);

        // 3.2 校验 Dwarf=CREATURE、Goblin 系=MONSTER、技能特效与炮台体=MISC
        helper.assertTrue(IterRpgModEntities.DWARF.get().getCategory() == MobCategory.CREATURE,
                "dwarf 必须为 CREATURE，实际为 " + IterRpgModEntities.DWARF.get().getCategory());
        helper.assertTrue(IterRpgModEntities.MUDKIN.get().getCategory() == MobCategory.CREATURE,
                "mudkin 必须为 CREATURE，实际为 " + IterRpgModEntities.MUDKIN.get().getCategory());

        for (RegistryObject<? extends EntityType<?>> goblinType : List.of(
                IterRpgModEntities.GOBLIN, IterRpgModEntities.GOBLIN_WARRIOR, IterRpgModEntities.HOBGOBLIN)) {
            helper.assertTrue(goblinType.get().getCategory() == MobCategory.MONSTER,
                    "哥布林系必须为 MONSTER：" + goblinType.getId() + "=" + goblinType.get().getCategory());
        }

        List<RegistryObject<? extends EntityType<?>>> miscSkillTypes = List.of(
                IterRpgModEntities.AURA_SOULFIRE, IterRpgModEntities.AURA_TEARBURST,
                IterRpgModEntities.AURA_MOBSPAWN, IterRpgModEntities.AURA_BOULDER,
                IterRpgModEntities.GRIM_BOULDER, IterRpgModEntities.DEMONSPINE,
                IterRpgModEntities.FOREST_VINES, IterRpgModEntities.CHAIN_HANDLE,
                IterRpgModEntities.WINDSWIRL, IterRpgModEntities.CALTROP_THROWN,
                IterRpgModEntities.EARTH_BOULDER, IterRpgModEntities.VOID_PORTAL,
                IterRpgModEntities.HARVEST_SPIRAL, IterRpgModEntities.SOLSPHERE,
                IterRpgModEntities.GRIMHOOK, IterRpgModEntities.HYDRA_BUBBLE,
                IterRpgModEntities.BLOB, IterRpgModEntities.PEBBLEHEAD,
                IterRpgModEntities.DAMAGE_TEST, IterRpgModEntities.DEBUG_MOBMORPH,
                IterRpgModEntities.MAGIC_SQUID
        );
        for (RegistryObject<? extends EntityType<?>> skillType : miscSkillTypes) {
            helper.assertTrue(skillType.get().getCategory() == MobCategory.MISC,
                    "技能/特效/炮台实体必须为 MISC：" + skillType.getId() + "=" + skillType.get().getCategory());
        }

        // 3.3 校验 PebbleheadEntity 可被 genericKill() (/kill) 击杀
        PebbleheadEntity pebblehead = IterRpgModEntities.PEBBLEHEAD.get().create(level);
        helper.assertTrue(pebblehead != null, "无法创建 PebbleheadEntity");
        pebblehead.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        level.addFreshEntity(pebblehead);
        try {
            boolean hurt = pebblehead.hurt(level.damageSources().genericKill(), 10000.0F);
            boolean defeated = !pebblehead.isAlive() || pebblehead.isDeadOrDying() || pebblehead.isRemoved();
            helper.assertTrue(hurt && defeated,
                    "PebbleheadEntity 未能被 genericKill() 击杀 (hurt=" + hurt + ", hp=" + pebblehead.getHealth() + ")");
        } finally {
            if (!pebblehead.isRemoved()) {
                pebblehead.discard();
            }
        }

        // 3.4 校验全部 29 种 AbstractArrow 投射物：getPickupItem 返回独立副本 + doPostHurtEffects 不让 arrowCount 下溢
        Method getPickupMethod;
        Method doPostHurtMethod;
        try {
            getPickupMethod = resolveProtectedMethod(AbstractArrow.class, "getPickupItem", "m_7941_");
            doPostHurtMethod = resolveProtectedMethod(AbstractArrow.class, "doPostHurtEffects", "m_7761_", LivingEntity.class);
        } catch (NoSuchMethodException e) {
            helper.fail("反射定位 AbstractArrow 保护方法失败：" + e.getMessage());
            return;
        }

        Zombie arrowVictim = EntityType.ZOMBIE.create(level);
        helper.assertTrue(arrowVictim != null, "无法创建测试目标僵尸");
        int projectileCount = 0;
        try {
            for (RegistryObject<EntityType<?>> entry : IterRpgModEntities.REGISTRY.getEntries()) {
                Entity created = entry.get().create(level);
                if (created instanceof AbstractArrow arrow) {
                    projectileCount++;
                    try {
                        ItemStack first = (ItemStack) getPickupMethod.invoke(arrow);
                        ItemStack second = (ItemStack) getPickupMethod.invoke(arrow);
                        if (!first.isEmpty()) {
                            helper.assertTrue(first != second,
                                    "投射物 getPickupItem() 返回了共享静态单例引用：" + entry.getId());
                            int secondCountBefore = second.getCount();
                            first.setCount(0);
                            ItemStack third = (ItemStack) getPickupMethod.invoke(arrow);
                            helper.assertTrue(third.getCount() == secondCountBefore && !third.isEmpty(),
                                    "修改 getPickupItem() 返回值污染了投射物静态单例：" + entry.getId());
                        }
                        arrowVictim.setArrowCount(0);
                        doPostHurtMethod.invoke(arrow, arrowVictim);
                        helper.assertTrue(arrowVictim.getArrowCount() >= 0,
                                "投射物 doPostHurtEffects 导致 arrowCount 下溢为负数："
                                        + entry.getId() + " -> " + arrowVictim.getArrowCount());
                    } catch (ReflectiveOperationException e) {
                        helper.fail("调用投射物方法失败 " + entry.getId() + "：" + e.getMessage());
                        return;
                    }
                }
            }
        } finally {
            arrowVictim.discard();
        }
        helper.assertTrue(projectileCount == 29, "期望 AbstractArrow 投射物数量为 29，实际为 " + projectileCount);

        // 3.5 校验 FireballProjectileProjectileEntity 进水不删除发射者本体
        helper.setBlock(relPos, Blocks.WATER);
        Zombie owner = EntityType.ZOMBIE.create(level);
        FireballProjectileProjectileEntity fireball = IterRpgModEntities.FIREBALL_PROJECTILE_PROJECTILE.get().create(level);
        helper.assertTrue(owner != null && fireball != null, "无法创建火球或发射者实体");
        try {
            owner.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.1, absPos.getZ() + 0.5);
            level.addFreshEntity(owner);
            // 推动一次实体 tick，确保发射者正确更新浸水状态 isInWater() == true
            owner.tick();
            helper.assertTrue(owner.isInWater(), "测试环境未能令发射者进入浸水状态，无法有效验收火球进水修复");

            fireball.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
            fireball.setOwner(owner);
            level.addFreshEntity(fireball);
            fireball.tick();

            helper.assertTrue(!owner.isRemoved() && owner.isAlive(),
                    "FireballProjectileProjectileEntity 进水时错误删除了发射者本体！");
        } finally {
            fireball.discard();
            owner.discard();
            helper.setBlock(relPos, Blocks.AIR);
        }

        helper.succeed();
    }

    /**
     * 4. 校验非玩家调用 RingCalculate/StatCalculate/GetBulletDamageBonus 不抛 NPE（MCMOD 50 楼），
     *    并校验 WandReturnManaProcedure 在 Rigour III 附魔下实际降低法力消耗。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyCuriosRingNonPlayerAndStatsFixes(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(new BlockPos(0, 1, 0));

        // 4.1 非玩家活体（僵尸）调用戒指计算、属性计算与子弹增伤计算均不抛 NPE
        Zombie zombie = EntityType.ZOMBIE.create(level);
        helper.assertTrue(zombie != null, "无法创建测试僵尸");
        zombie.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        level.addFreshEntity(zombie);
        try {
            RingCalculateProcedure.execute(zombie);
            StatCalculateProcedure.execute(zombie);
            double bulletBonus = GetBulletDamageBonusProcedure.execute(zombie);
            helper.assertTrue(Double.isFinite(bulletBonus),
                    "非玩家调用 GetBulletDamageBonusProcedure 返回非有限值：" + bulletBonus);
        } catch (Throwable t) {
            helper.fail("非玩家调用 RingCalculate/StatCalculate/GetBulletDamageBonus 抛出异常：" + t);
            return;
        } finally {
            zombie.discard();
        }

        // 4.2 校验 Rigour III 附魔法杖在 WandReturnManaProcedure 中实际降低法力消耗（修复整数除法 3/15 == 0）
        Player mockPlayer = helper.makeMockSurvivalPlayer();
        mockPlayer.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        ItemStack plainWand = new ItemStack(IterRpgModItems.AMETHYST_WAND.get());
        mockPlayer.setItemInHand(InteractionHand.MAIN_HAND, plainWand);
        // 触发一次 tick 使 LivingEntity#detectEquipmentUpdates 挂载主手法杖的 ItemAttributeModifierEvent 属性修饰符
        mockPlayer.tick();
        double baseManaMultiplier = WandReturnManaProcedure.execute(mockPlayer);

        ItemStack rigourWand = new ItemStack(IterRpgModItems.AMETHYST_WAND.get());
        rigourWand.enchant(IterRpgModEnchantments.RIGOUR.get(), 3);
        mockPlayer.setItemInHand(InteractionHand.MAIN_HAND, rigourWand);
        mockPlayer.tick();
        double rigourManaMultiplier = WandReturnManaProcedure.execute(mockPlayer);

        helper.assertTrue(baseManaMultiplier > 0.0,
                "无附魔法杖基础法力倍率异常：" + baseManaMultiplier);
        helper.assertTrue(rigourManaMultiplier < baseManaMultiplier,
                "Rigour III 附魔未能降低法力消耗（疑似整数除法未修复）：base="
                        + baseManaMultiplier + ", rigour3=" + rigourManaMultiplier);

        helper.succeed();
    }

    /**
     * 5. 校验紫黄晶全套受击不触发递归 StackOverflowError、Solstice 不误拦普通带 CustomModelData 的剑且不污染 ItemStack.EMPTY、
     *    以及 Starlessness 单挑/无周围额外目标不抛 NPE。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyCombatRecursionAndGlobalSafety(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos absPos = helper.absolutePos(new BlockPos(0, 1, 0));

        // 5.1 穿戴全套紫黄晶甲的僵尸受击 <= 10 不发生 StackOverflowError
        Zombie attacker = EntityType.ZOMBIE.create(level);
        Zombie ametrineDefender = EntityType.ZOMBIE.create(level);
        helper.assertTrue(attacker != null && ametrineDefender != null, "无法创建战斗测试实体");
        attacker.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        ametrineDefender.moveTo(absPos.getX() + 1.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        ametrineDefender.setItemSlot(EquipmentSlot.HEAD, new ItemStack(IterRpgModItems.AMETRINE_HELMET.get()));
        ametrineDefender.setItemSlot(EquipmentSlot.CHEST, new ItemStack(IterRpgModItems.AMETRINE_CHESTPLATE.get()));
        ametrineDefender.setItemSlot(EquipmentSlot.LEGS, new ItemStack(IterRpgModItems.AMETRINE_LEGGINGS.get()));
        ametrineDefender.setItemSlot(EquipmentSlot.FEET, new ItemStack(IterRpgModItems.AMETRINE_BOOTS.get()));
        level.addFreshEntity(attacker);
        level.addFreshEntity(ametrineDefender);
        try {
            ametrineDefender.hurt(level.damageSources().mobAttack(attacker), 6.0F);
        } catch (StackOverflowError e) {
            helper.fail("穿戴全套紫黄晶甲受击 <= 10 时发生无限递归 StackOverflowError！");
            return;
        } finally {
            attacker.discard();
            ametrineDefender.discard();
        }

        // 5.2 校验 SolsticeFailProcedure 不拦截手持带 CustomModelData:1 的原版钻石剑攻击，且空手时不污染 ItemStack.EMPTY
        Zombie swordAttacker = EntityType.ZOMBIE.create(level);
        Zombie dummyVictim = EntityType.ZOMBIE.create(level);
        helper.assertTrue(swordAttacker != null && dummyVictim != null, "无法创建 Solstice 验收测试实体");
        swordAttacker.moveTo(absPos.getX() + 0.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        dummyVictim.moveTo(absPos.getX() + 1.5, absPos.getY() + 0.5, absPos.getZ() + 0.5);
        level.addFreshEntity(swordAttacker);
        level.addFreshEntity(dummyVictim);
        try {
            ItemStack customModelDiamondSword = new ItemStack(Items.DIAMOND_SWORD);
            customModelDiamondSword.getOrCreateTag().putInt("CustomModelData", 1);
            swordAttacker.setItemInHand(InteractionHand.MAIN_HAND, customModelDiamondSword);

            LivingAttackEvent diamondSwordEvent = new LivingAttackEvent(
                    dummyVictim, level.damageSources().mobAttack(swordAttacker), 5.0F);
            MinecraftForge.EVENT_BUS.post(diamondSwordEvent);
            helper.assertTrue(!diamondSwordEvent.isCanceled(),
                    "SolsticeFailProcedure 误拦截了手持带 CustomModelData=1 原版钻石剑的普通攻击！");

            // 空手攻击时不得给全局单例 ItemStack.EMPTY 写入 NBT
            swordAttacker.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            LivingAttackEvent emptyHandEvent = new LivingAttackEvent(
                    dummyVictim, level.damageSources().mobAttack(swordAttacker), 2.0F);
            MinecraftForge.EVENT_BUS.post(emptyHandEvent);
            helper.assertTrue(!ItemStack.EMPTY.hasTag() && ItemStack.EMPTY.isEmpty(),
                    "SolsticeFailProcedure 污染了全局 ItemStack.EMPTY 单例 NBT！");

            // 5.3 校验 StarlessnessStrikeProcedure 在单挑/周围无额外目标时不抛 NPE
            StarlessnessStrikeProcedure.execute(level, dummyVictim, swordAttacker);
        } catch (Throwable t) {
            helper.fail("Solstice/Starlessness 安全测试失败：" + t);
            return;
        } finally {
            swordAttacker.discard();
            dummyVictim.discard();
        }

        helper.succeed();
    }

    /**
     * 6. 校验数据包修复：全 10 个 Curios 标签、earth_hoe_smith 配方、insatiable 与全 22 张实体战利品表、
     *    spider_egg 与新增方块战利品表、以及 spell_domain_elemental 等断链标签加载。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyDatapackRecipesLootAndCuriosTags(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();

        // 6.1 校验全部 10 个 Curios 物品标签：JSON 布尔 false、无 minecraft:air 且运行时标签有效
        ITagManager<Item> itemTagManager = ForgeRegistries.ITEMS.tags();
        helper.assertTrue(itemTagManager != null, "无法获取 Forge 物品标签管理器");

        for (String slot : ALL_10_CURIOS_SLOTS) {
            ResourceLocation tagFile = new ResourceLocation("curios", "tags/items/" + slot + ".json");
            Optional<Resource> resOpt = server.getResourceManager().getResource(tagFile);
            helper.assertTrue(resOpt.isPresent(), "缺失 Curios 标签资源文件：" + tagFile);
            try (InputStreamReader isr = new InputStreamReader(resOpt.get().open(), StandardCharsets.UTF_8);
                 JsonReader reader = new JsonReader(isr)) {
                reader.setLenient(false);
                JsonObject obj = JsonParser.parseReader(reader).getAsJsonObject();
                helper.assertTrue(obj.has("replace") && obj.get("replace").isJsonPrimitive()
                                && obj.getAsJsonPrimitive("replace").isBoolean()
                                && !obj.get("replace").getAsBoolean(),
                        "Curios 标签 replace 字段必须为布尔 false：" + tagFile);
                JsonArray values = obj.getAsJsonArray("values");
                for (JsonElement elem : values) {
                    helper.assertTrue(!"minecraft:air".equals(elem.getAsString()),
                            "Curios 标签残留非法条目 minecraft:air：" + tagFile);
                }
            } catch (Exception e) {
                helper.fail("解析 Curios 标签 JSON 失败 " + tagFile + "：" + e.getMessage());
                return;
            }

            ITag<Item> runtimeTag = itemTagManager.getTag(ItemTags.create(new ResourceLocation("curios", slot)));
            helper.assertTrue(!runtimeTag.contains(Items.AIR),
                    "运行时 Curios 标签不应包含 minecraft:air：" + slot);
        }

        helper.assertTrue(
                itemTagManager.getTag(ItemTags.create(new ResourceLocation("curios", "ring")))
                        .contains(IterRpgModItems.IRON_RING.get()),
                "curios:ring 运行时标签缺失 iter_rpg:iron_ring"
        );
        helper.assertTrue(
                itemTagManager.getTag(ItemTags.create(new ResourceLocation("curios", "back")))
                        .contains(IterRpgModItems.FESTERING_WINGS.get()),
                "curios:back 运行时标签缺失 iter_rpg:festering_wings"
        );
        helper.assertTrue(
                itemTagManager.getTag(ItemTags.create(new ResourceLocation("curios", "charm")))
                        .contains(IterRpgModItems.BLESSED_APPLE.get()),
                "curios:charm 运行时标签缺失 iter_rpg:blessed_apple"
        );

        // 6.2 校验 earth_hoe_smith 配方产出 iter_rpg:earth_hoe，且 3 个坏/重复配方已禁用
        Optional<? extends Recipe<?>> earthHoeRecipe = server.getRecipeManager()
                .byKey(new ResourceLocation("iter_rpg", "earth_hoe_smith"));
        helper.assertTrue(earthHoeRecipe.isPresent(), "缺失配方 iter_rpg:earth_hoe_smith");
        ItemStack result = earthHoeRecipe.get().getResultItem(level.registryAccess());
        helper.assertTrue(result.is(IterRpgModItems.EARTH_HOE.get()),
                "iter_rpg:earth_hoe_smith 配方产出错误，期望 earth_hoe，实际为 " + result);

        for (String disabled : List.of("bounding_sword_recipe", "otherwordly_ingot_craft", "grimstone_cut_cracked_bricks")) {
            helper.assertTrue(
                    server.getRecipeManager().byKey(new ResourceLocation("iter_rpg", disabled)).isEmpty(),
                    "损坏或重复配方未被干净禁用：iter_rpg:" + disabled
            );
        }

        // 6.3 校验 insatiable 及全部 22 张实体战利品表正常加载非空且含 looting_enchant
        LootTable insatiableTable = server.getLootData().getLootTable(new ResourceLocation("iter_rpg", "entities/insatiable"));
        helper.assertTrue(insatiableTable != LootTable.EMPTY, "iter_rpg:entities/insatiable 战利品表加载为空！");

        for (String entityTable : ALL_22_ENTITY_LOOT_TABLES) {
            ResourceLocation tableId = new ResourceLocation("iter_rpg", "entities/" + entityTable);
            helper.assertTrue(server.getLootData().getLootTable(tableId) != LootTable.EMPTY,
                    "实体战利品表加载为空：" + tableId);

            ResourceLocation fileId = new ResourceLocation("iter_rpg", "loot_tables/entities/" + entityTable + ".json");
            Optional<Resource> resOpt = server.getResourceManager().getResource(fileId);
            helper.assertTrue(resOpt.isPresent(), "未找到实体战利品表资源：" + fileId);
            try (var in = resOpt.get().open()) {
                String content = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                helper.assertTrue(content.contains("looting_enchant"),
                        "实体战利品表缺失 looting_enchant：" + fileId);
                try (JsonReader jr = new JsonReader(new StringReader(content))) {
                    jr.setLenient(false);
                    JsonParser.parseReader(jr);
                }
            } catch (Exception e) {
                helper.fail("校验实体战利品表失败 " + fileId + "：" + e.getMessage());
                return;
            }
        }

        // 6.4 校验修复与新增的方块/矮人战利品表均加载非空
        for (String extraTable : List.of(
                "blocks/spider_egg",
                "blocks/arcane_flower_seeds",
                "blocks/offering_altar",
                "dwarf_sell_farmer",
                "gameplay/dwarf_sell_basic")) {
            ResourceLocation tableId = new ResourceLocation("iter_rpg", extraTable);
            helper.assertTrue(server.getLootData().getLootTable(tableId) != LootTable.EMPTY,
                    "战利品表加载为空：" + tableId);
        }

        // 6.5 校验 spell_domain_elemental 及补全的断链标签均非空加载
        ITag<Item> elementalSpells = itemTagManager.getTag(ItemTags.create(new ResourceLocation("iter_rpg", "spell_domain_elemental")));
        helper.assertTrue(!elementalSpells.isEmpty(), "iter_rpg:spell_domain_elemental 物品标签为空！");
        helper.assertTrue(elementalSpells.contains(IterRpgModItems.SPELL_CULTIVATE.get()),
                "spell_domain_elemental 缺失大地法术 spell_cultivate");
        helper.assertTrue(elementalSpells.contains(IterRpgModItems.SPELL_SPLASHES.get()),
                "spell_domain_elemental 缺失水系法术 spell_splashes");
        helper.assertTrue(elementalSpells.contains(IterRpgModItems.SPELL_GUST.get()),
                "spell_domain_elemental 缺失风系法术 spell_gust");
        helper.assertTrue(elementalSpells.contains(IterRpgModItems.SPELL_IGNITE.get()),
                "spell_domain_elemental 缺失火系法术 spell_ignite");

        helper.assertTrue(
                !itemTagManager.getTag(ItemTags.create(new ResourceLocation("iter_rpg", "primitive_spells"))).isEmpty(),
                "iter_rpg:primitive_spells 物品标签为空！"
        );
        helper.assertTrue(
                !itemTagManager.getTag(ItemTags.create(new ResourceLocation("forge", "bow"))).isEmpty(),
                "forge:bow 物品标签为空！"
        );
        helper.assertTrue(
                !itemTagManager.getTag(ItemTags.create(new ResourceLocation("forge", "bows"))).isEmpty(),
                "forge:bows 物品标签为空！"
        );

        ITagManager<EntityType<?>> entityTagManager = ForgeRegistries.ENTITY_TYPES.tags();
        helper.assertTrue(entityTagManager != null, "无法获取 Forge 实体类型标签管理器");
        helper.assertTrue(
                !entityTagManager.getTag(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "bullets"))).isEmpty(),
                "forge:bullets 实体类型标签为空！"
        );
        helper.assertTrue(
                !entityTagManager.getTag(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("forge", "humanoid"))).isEmpty(),
                "forge:humanoid 实体类型标签为空！"
        );

        helper.succeed();
    }

    /**
     * 7. 校验 IterRpgMod.workQueue 对 tick=0 钳位执行与异常隔离，以及花瓶/泪滴收集器漏斗拒收和暗岩储物柜仅允许抽取槽 2。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyWorkQueueAndBlockEntitiesHardening(GameTestHelper helper) {
        BlockPos absPos = helper.absolutePos(new BlockPos(0, 1, 0));
        ItemStack probe = new ItemStack(Items.DIAMOND);

        // 7.1 校验 SmallVaseDecoBlockEntity 与 TearCatcherBlockEntity 拒绝 ITEM_HANDLER 与漏斗塞入
        BlockEntity smallVaseBe = IterRpgModBlockEntities.SMALL_VASE_DECO.get()
                .create(absPos, IterRpgModBlocks.SMALL_VASE_DECO.get().defaultBlockState());
        helper.assertTrue(smallVaseBe != null, "无法实例化 SmallVaseDecoBlockEntity");
        helper.assertTrue(!smallVaseBe.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).isPresent(),
                "SmallVaseDecoBlockEntity 必须隐藏 ITEM_HANDLER 能力以防漏斗吞物");
        if (smallVaseBe instanceof WorldlyContainer wc) {
            helper.assertTrue(!wc.canPlaceItemThroughFace(0, probe, Direction.UP),
                    "SmallVaseDecoBlockEntity 必须拒绝漏斗塞入");
        }

        BlockEntity tearCatcherBe = IterRpgModBlockEntities.TEAR_CATCHER.get()
                .create(absPos, IterRpgModBlocks.TEAR_CATCHER.get().defaultBlockState());
        helper.assertTrue(tearCatcherBe != null, "无法实例化 TearCatcherBlockEntity");
        helper.assertTrue(!tearCatcherBe.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).isPresent(),
                "TearCatcherBlockEntity 必须隐藏 ITEM_HANDLER 能力以防漏斗吞物");
        if (tearCatcherBe instanceof WorldlyContainer wc) {
            helper.assertTrue(!wc.canPlaceItemThroughFace(0, probe, Direction.UP),
                    "TearCatcherBlockEntity 必须拒绝漏斗塞入");
        }

        // 7.2 校验 GrimLockerBlockEntity 仅允许漏斗抽取槽 2（拒绝抽空槽 0 燃料与槽 1 装备）且复用槽位数组
        BlockEntity grimLockerBe = IterRpgModBlockEntities.GRIM_LOCKER.get()
                .create(absPos, IterRpgModBlocks.GRIM_LOCKER.get().defaultBlockState());
        helper.assertTrue(grimLockerBe instanceof WorldlyContainer, "GrimLockerBlockEntity 未实现 WorldlyContainer");
        WorldlyContainer grimContainer = (WorldlyContainer) grimLockerBe;
        helper.assertTrue(!grimContainer.canTakeItemThroughFace(0, probe, Direction.DOWN),
                "GrimLockerBlockEntity 不得允许漏斗抽取槽 0");
        helper.assertTrue(!grimContainer.canTakeItemThroughFace(1, probe, Direction.DOWN),
                "GrimLockerBlockEntity 不得允许漏斗抽取槽 1");
        helper.assertTrue(grimContainer.canTakeItemThroughFace(2, probe, Direction.DOWN),
                "GrimLockerBlockEntity 应允许漏斗抽取产出槽 2");
        helper.assertTrue(grimContainer.getSlotsForFace(Direction.DOWN) == grimContainer.getSlotsForFace(Direction.DOWN),
                "GrimLockerBlockEntity#getSlotsForFace 未缓存复用数组");

        // 7.3 校验 IterRpgMod.queueServerWork(0, ...) 与异常回调不中断后续任务调度
        AtomicBoolean zeroTickExecuted = new AtomicBoolean(false);
        AtomicBoolean postErrorExecuted = new AtomicBoolean(false);
        IterRpgMod.queueServerWork(0, () -> {
            throw new RuntimeException("GameTest 预期异常：验证 IterRpgMod.workQueue 异常隔离");
        });
        IterRpgMod.queueServerWork(0, () -> zeroTickExecuted.set(true));
        IterRpgMod.queueServerWork(2, () -> postErrorExecuted.set(true));

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(zeroTickExecuted.get(),
                    "IterRpgMod.queueServerWork(0, ...) 任务未能执行（疑似永久泄漏）");
            helper.assertTrue(postErrorExecuted.get(),
                    "workQueue 前置回调抛出异常后阻断了后续任务执行");
            helper.succeed();
        });
    }

    /**
     * 8. 校验附魔铁砧兼容修复：Firepower -> 矮人手炮、Attunement/Rigour/Dexterity -> 法杖、Automatic -> Driftbow，
     *    同时拒绝普通铁剑。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyEnchantmentsAndTeleportSafety(GameTestHelper helper) {
        ItemStack ironSword = new ItemStack(Items.IRON_SWORD);
        ItemStack handcannon = new ItemStack(IterRpgModItems.DWARVEN_HANDCANNON.get());
        ItemStack amethystWand = new ItemStack(IterRpgModItems.AMETHYST_WAND.get());
        ItemStack driftbow = new ItemStack(IterRpgModItems.DRIFTBOW.get());

        // 8.1 Firepower 可附魔至矮人手炮，拒绝普通铁剑
        Enchantment firepower = IterRpgModEnchantments.FIREPOWER.get();
        helper.assertTrue(firepower.canEnchant(handcannon),
                "Firepower 附魔必须允许附魔至 DwarvenHandcannonItem");
        helper.assertTrue(!firepower.canEnchant(ironSword),
                "Firepower 附魔不应允许附魔至普通铁剑");

        // 8.2 Attunement / Rigour / Dexterity 可附魔至法杖，拒绝普通铁剑
        for (RegistryObject<Enchantment> enchObj : List.of(
                IterRpgModEnchantments.ATTUNEMENT,
                IterRpgModEnchantments.RIGOUR,
                IterRpgModEnchantments.DEXTERITY)) {
            Enchantment ench = enchObj.get();
            helper.assertTrue(ench.canEnchant(amethystWand),
                    enchObj.getId() + " 必须允许通过 canEnchant 附魔至法杖");
            helper.assertTrue(!ench.canEnchant(ironSword),
                    enchObj.getId() + " 必须拒绝附魔至普通铁剑");
        }

        // 8.3 Automatic 可附魔至 DriftbowItem，拒绝普通铁剑
        Enchantment automatic = IterRpgModEnchantments.AUTOMATIC.get();
        helper.assertTrue(automatic.canEnchant(driftbow),
                "Automatic 附魔必须允许附魔至 DriftbowItem");
        helper.assertTrue(!automatic.canEnchant(ironSword),
                "Automatic 附魔不应允许附魔至普通铁剑");

        helper.succeed();
    }

    /**
     * 9. 校验 MCR-61 修复：全部 9 个覆写 moveItemStackTo 的容器菜单在堆叠合并分支中
     *    必须将待移入栈 incomingStack（而非槽内现有栈或空槽 ItemStack.EMPTY）传入 Slot#mayPlace。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyMenuMoveItemStackToMayPlaceFix(GameTestHelper helper) {
        Player mockPlayer = helper.makeMockSurvivalPlayer();
        Inventory inv = mockPlayer.getInventory();

        List<AbstractContainerMenu> menus = List.of(
                new ArcanistTableGuiMenu(0, inv, null),
                new CoinPouchGuiMenu(0, inv, null),
                new GnawerGuiMenu(0, inv, null),
                new GrimLockerGuiMenu(0, inv, null),
                new NetherBundleGuiMenu(0, inv, null),
                new NetherChestGuiMenu(0, inv, null),
                new SpellbookGuiMenu(0, inv, null),
                new TradingScreenMenu(0, inv, null),
                new VoidMawGuiMenu(0, inv, null)
        );
        helper.assertTrue(menus.size() == 9, "期望覆写 moveItemStackTo 的容器菜单数量为 9，实际为 " + menus.size());

        for (AbstractContainerMenu menu : menus) {
            String menuName = menu.getClass().getSimpleName();
            Method moveMethod;
            try {
                moveMethod = resolveProtectedMethod(
                        menu.getClass(), "moveItemStackTo", "m_38903_",
                        ItemStack.class, int.class, int.class, boolean.class
                );
            } catch (NoSuchMethodException e) {
                helper.fail(menuName + " 未找到自身覆写的 moveItemStackTo 方法：" + e.getMessage());
                return;
            }

            try {
                // 场景 A：槽内旧栈允许放入、待移入栈被拒绝时，必须拒绝合并并传递 incomingStack
                SimpleContainer rejectContainer = new SimpleContainer(1);
                ItemStack existingA = new ItemStack(Items.APPLE, 1);
                rejectContainer.setItem(0, existingA);
                ItemStack incomingA = new ItemStack(Items.APPLE, 2);
                Mcr61ProbeSlot probeA = new Mcr61ProbeSlot(rejectContainer, 0, stack -> stack != incomingA);
                menu.slots.set(0, probeA);

                boolean movedA = (boolean) moveMethod.invoke(menu, incomingA, 0, 1, false);
                helper.assertTrue(!movedA,
                        menuName + " 合并分支未校验 incomingStack，导致被拒绝的待移入栈被错误合并！");
                helper.assertTrue(!probeA.observedStacks.isEmpty(),
                        menuName + " 合并分支未触发 Slot#mayPlace 校验！");
                for (ItemStack observed : probeA.observedStacks) {
                    helper.assertTrue(observed == incomingA,
                            menuName + " 合并分支向 Slot#mayPlace 传入了错误物品栈（非 incomingStack）！");
                }
                helper.assertTrue(existingA.getCount() == 1 && incomingA.getCount() == 2,
                        menuName + " 拒绝合并后槽内或待移入数量被异常修改！");

                // 场景 B：槽内旧栈被拒绝、待移入栈允许放入时，必须成功合并并传递 incomingStack
                SimpleContainer acceptContainer = new SimpleContainer(1);
                ItemStack existingB = new ItemStack(Items.APPLE, 1);
                acceptContainer.setItem(0, existingB);
                ItemStack incomingB = new ItemStack(Items.APPLE, 2);
                Mcr61ProbeSlot probeB = new Mcr61ProbeSlot(acceptContainer, 0, stack -> stack == incomingB);
                menu.slots.set(0, probeB);

                boolean movedB = (boolean) moveMethod.invoke(menu, incomingB, 0, 1, false);
                helper.assertTrue(movedB,
                        menuName + " 合并分支未校验 incomingStack，导致允许的待移入栈被错误拒绝！");
                helper.assertTrue(!probeB.observedStacks.isEmpty(),
                        menuName + " 允许合并场景未触发 Slot#mayPlace 校验！");
                for (ItemStack observed : probeB.observedStacks) {
                    helper.assertTrue(observed == incomingB,
                            menuName + " 允许合并场景向 Slot#mayPlace 传入了槽内旧栈而非 incomingStack！");
                }
                helper.assertTrue(existingB.getCount() == 3 && incomingB.isEmpty(),
                        menuName + " 合并后数量不正确：existing=" + existingB.getCount() + ", incoming=" + incomingB.getCount());

                // 场景 C：空槽时不得向 Slot#mayPlace 传入 ItemStack.EMPTY
                SimpleContainer emptyContainer = new SimpleContainer(1);
                ItemStack incomingC = new ItemStack(Items.APPLE, 2);
                Mcr61ProbeSlot probeC = new Mcr61ProbeSlot(emptyContainer, 0, stack -> !stack.isEmpty() && stack == incomingC);
                menu.slots.set(0, probeC);

                boolean movedC = (boolean) moveMethod.invoke(menu, incomingC, 0, 1, false);
                helper.assertTrue(movedC, menuName + " 空槽放入待移入栈失败！");
                helper.assertTrue(!probeC.observedStacks.isEmpty(), menuName + " 空槽场景未触发 Slot#mayPlace！");
                helper.assertTrue(!probeC.sawEmptyStack,
                        menuName + " 空槽扫描时向 Slot#mayPlace 误传了 ItemStack.EMPTY！");
                for (ItemStack observed : probeC.observedStacks) {
                    helper.assertTrue(observed == incomingC,
                            menuName + " 空槽扫描时向 Slot#mayPlace 传入了非 incomingStack！");
                }
                helper.assertTrue(emptyContainer.getItem(0).getCount() == 2 && incomingC.isEmpty(),
                        menuName + " 空槽放入后数量异常！");
            } catch (ReflectiveOperationException e) {
                helper.fail("反射调用 " + menuName + "#moveItemStackTo 失败：" + e.getMessage());
                return;
            }
        }

        helper.succeed();
    }

    /**
     * 10. 校验 MCR-63 修复：GrimLockerGuiMenu 与方块容器菜单在服务端以非旁观者 ServerPlayer 构造时
     *     立即以玩家上下文解包 RandomizableContainerBlockEntity 战利品表；
     *     同时验证 GrimLockerTickProcedure 不会在玩家打开前以 null 玩家偷跑解包，且旁观者玩家不触发解包。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyGrimLockerAndBlockContainerLootUnpack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos relPos = new BlockPos(0, 1, 0);
        BlockPos absPos = helper.absolutePos(relPos);
        ResourceLocation testLootTable = new ResourceLocation("iter_rpg", "gameplay/spell_roll");

        EmbeddedChannel embeddedChannel = null;
        try {
            // 10.1 放置 grim_locker 并挂载测试战利品表
            helper.setBlock(relPos, IterRpgModBlocks.GRIM_LOCKER.get());
            BlockEntity rawBe = level.getBlockEntity(absPos);
            helper.assertTrue(rawBe instanceof GrimLockerBlockEntity,
                    "放置 iter_rpg:grim_locker 后未获取到 GrimLockerBlockEntity");
            GrimLockerBlockEntity grimBe = (GrimLockerBlockEntity) rawBe;
            grimBe.setLootTable(testLootTable, 12345L);

            RandomizableContainerLootAccessor grimAccessor = (RandomizableContainerLootAccessor) grimBe;
            helper.assertTrue(grimAccessor.iter$getLootTable() != null && grimBe.isEmpty(),
                    "挂载测试战利品表后在打开前应保持未解包且槽位为空");

            // 10.2 验证 GrimLockerTickProcedure 不会在打开前以 null 玩家偷跑解包
            GrimLockerTickProcedure.execute(level, absPos.getX(), absPos.getY(), absPos.getZ());
            helper.assertTrue(grimAccessor.iter$getLootTable() != null && grimBe.isEmpty(),
                    "GrimLockerTickProcedure 在玩家打开前偷跑触发了 unpackLootTable(null)！");

            // 10.3 验证旁观者玩家打开菜单不触发战利品表解包
            ServerPlayer spectatorPlayer = new ServerPlayer(
                    level.getServer(), level, new GameProfile(UUID.randomUUID(), "test-spectator")) {
                @Override
                public boolean isSpectator() {
                    return true;
                }
            };
            new GrimLockerGuiMenu(0, spectatorPlayer.getInventory(),
                    new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(absPos));
            helper.assertTrue(grimAccessor.iter$getLootTable() != null && grimBe.isEmpty(),
                    "旁观者模式玩家构造 GrimLockerGuiMenu 时不应提前解包战利品表！");

            // 10.4 用带连接的模拟 ServerPlayer 构造 GrimLockerGuiMenu，断言立即以玩家上下文解包非空
            Connection mockConnection = new Connection(PacketFlow.SERVERBOUND);
            embeddedChannel = new EmbeddedChannel(mockConnection);
            ServerPlayer mockServerPlayer = new ServerPlayer(
                    level.getServer(), level, new GameProfile(UUID.randomUUID(), "test-mcr63-player")) {
                @Override
                public boolean isSpectator() {
                    return false;
                }
            };
            mockServerPlayer.connection = new ServerGamePacketListenerImpl(
                    level.getServer(), mockConnection, mockServerPlayer);

            new GrimLockerGuiMenu(0, mockServerPlayer.getInventory(),
                    new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(absPos));
            helper.assertTrue(grimAccessor.iter$getLootTable() == null,
                    "GrimLockerGuiMenu 构造完成后仍未解包战利品表（MCR-63 未生效）！");
            helper.assertTrue(!grimBe.isEmpty(),
                    "GrimLockerGuiMenu 构造完成后 GrimLockerBlockEntity 战利品槽位仍为空！");

            int grimItemTotal = 0;
            for (int i = 0; i < grimBe.getContainerSize(); i++) {
                ItemStack stack = grimBe.getItem(i);
                if (!stack.isEmpty()) {
                    grimItemTotal += stack.getCount();
                }
            }
            helper.assertTrue(grimItemTotal > 0,
                    "GrimLockerBlockEntity 解包后实际物品总数必须大于 0，实际为 " + grimItemTotal);

            // 10.5 同步验证 NetherChestGuiMenu 同样在构造尾部以 ServerPlayer 上下文完成战利品解包
            helper.setBlock(relPos, IterRpgModBlocks.NETHER_CHEST.get());
            BlockEntity rawNetherBe = level.getBlockEntity(absPos);
            helper.assertTrue(rawNetherBe instanceof NetherChestBlockEntity,
                    "放置 iter_rpg:nether_chest 后未获取到 NetherChestBlockEntity");
            NetherChestBlockEntity netherBe = (NetherChestBlockEntity) rawNetherBe;
            netherBe.setLootTable(testLootTable, 54321L);
            RandomizableContainerLootAccessor netherAccessor = (RandomizableContainerLootAccessor) netherBe;
            helper.assertTrue(netherAccessor.iter$getLootTable() != null && netherBe.isEmpty(),
                    "NetherChestBlockEntity 挂载测试战利品表后在打开前应保持未解包");

            new NetherChestGuiMenu(0, mockServerPlayer.getInventory(),
                    new FriendlyByteBuf(Unpooled.buffer()).writeBlockPos(absPos));
            helper.assertTrue(netherAccessor.iter$getLootTable() == null && !netherBe.isEmpty(),
                    "NetherChestGuiMenu 构造完成后未完成战利品表解包或容器为空！");
        } finally {
            if (embeddedChannel != null) {
                embeddedChannel.finishAndReleaseAll();
            }
            helper.setBlock(relPos, Blocks.AIR);
        }

        helper.succeed();
    }

    /**
     * 11. 校验 MCR-66 修复：全部 5 枚元素符文在 getCraftingRemainingItem 中必须返回保留全部附魔、
     *     铁砧自定义命名与自定义 NBT 的单件独立副本，且不误伤其他容器返还类物品（如血瓶返还玻璃瓶）。
     */
    @GameTest(template = "empty", timeoutTicks = 40)
    public static void verifyElementalRunesCraftingRemainderMcr66(GameTestHelper helper) {
        List<RegistryObject<Item>> runes = List.of(
                IterRpgModItems.AIR_RUNE,
                IterRpgModItems.EARTH_RUNE,
                IterRpgModItems.FIRE_RUNE,
                IterRpgModItems.VOID_RUNE,
                IterRpgModItems.WATER_RUNE
        );
        helper.assertTrue(runes.size() == 5, "元素符文数量应为 5 枚");

        for (RegistryObject<Item> runeObj : runes) {
            Item rune = runeObj.get();
            String id = runeObj.getId().toString();
            ItemStack stack = new ItemStack(rune, 2);
            stack.enchant(Enchantments.UNBREAKING, 3);
            stack.setHoverName(Component.literal("定制符文_" + id));
            stack.getOrCreateTag().putString("Mcr66Key", "rune_preserved");
            stack.getOrCreateTag().putDouble("lure", 7.0);

            ItemStack rem = stack.getCraftingRemainingItem();
            helper.assertTrue(!rem.isEmpty() && rem != stack, "MCR-66: " + id + " 应返回非空独立副本");
            helper.assertTrue(rem.is(rune) && rem.getCount() == 1,
                    "MCR-66: " + id + " 返还件数必须严格为 1，实际=" + rem.getCount());
            helper.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, rem) == 3,
                    "MCR-66: " + id + " 合成后丢失了附魔");
            helper.assertTrue(rem.hasCustomHoverName() && rem.getHoverName().getString().equals("定制符文_" + id),
                    "MCR-66: " + id + " 合成后丢失了自定义命名");
            helper.assertTrue(rem.hasTag()
                            && "rune_preserved".equals(rem.getTag().getString("Mcr66Key"))
                            && rem.getTag().getDouble("lure") == 7.0,
                    "MCR-66: " + id + " 合成后丢失了自定义 NBT");
            helper.assertTrue(stack.getCount() == 2,
                    "MCR-66: " + id + " 获取合成保留副本不应篡改原栈堆叠数量");
        }

        // 确认非自身返还类（如血瓶返还空玻璃瓶）保持原行为未受误伤
        ItemStack bloodBottle = new ItemStack(IterRpgModItems.BLOOD_BOTTLE.get());
        ItemStack bottleRem = bloodBottle.getCraftingRemainingItem();
        helper.assertTrue(bottleRem.is(Items.GLASS_BOTTLE),
                "血瓶的合成返还物品仍应为原版空玻璃瓶，实际=" + bottleRem);

        helper.succeed();
    }

    /**
     * 用于 MCR-61 回归测试的探针槽位，记录每次 mayPlace 收到的精确 ItemStack 参数引用及调用瞬间是否为空栈。
     */
    private static final class Mcr61ProbeSlot extends Slot {
        private final Predicate<ItemStack> predicate;
        private final List<ItemStack> observedStacks = new ArrayList<>();
        private boolean sawEmptyStack = false;

        private Mcr61ProbeSlot(SimpleContainer container, int slot, Predicate<ItemStack> predicate) {
            super(container, slot, 0, 0);
            this.predicate = predicate;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            this.observedStacks.add(stack);
            if (stack.isEmpty()) {
                this.sawEmptyStack = true;
            }
            return this.predicate.test(stack);
        }
    }

    /**
     * 兼容 Mojmap 与 SRG 名称反射定位基类受保护方法。
     */
    private static Method resolveProtectedMethod(Class<?> owner, String mojmapName, String srgName, Class<?>... params)
            throws NoSuchMethodException {
        Method method;
        try {
            method = owner.getDeclaredMethod(mojmapName, params);
        } catch (NoSuchMethodException ignored) {
            method = owner.getDeclaredMethod(srgName, params);
        }
        method.setAccessible(true);
        return method;
    }
}
