package com.hp.iterrpgbugfix.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Iter RPG Bug Fixes 双端配置，全部高频与引导期读取均带 SPEC.isLoaded() 安全守卫。
 */
public final class IterBugFixConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
        COMMON = new Common(commonBuilder);
        COMMON_SPEC = commonBuilder.build();

        ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    private IterBugFixConfig() {
    }

    private static boolean getCommon(ForgeConfigSpec.BooleanValue value) {
        return COMMON_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    private static int getCommonInt(ForgeConfigSpec.IntValue value) {
        return COMMON_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    private static boolean getClient(ForgeConfigSpec.BooleanValue value) {
        return CLIENT_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static boolean isCoreAndVariablesEnabled() {
        return getCommon(COMMON.fixCoreFrameworkAndVariables);
    }

    public static boolean isDedicatedServerFixesEnabled() {
        return getCommon(COMMON.fixDedicatedServerCrashes);
    }

    public static boolean isContainerAndPacketFixesEnabled() {
        return getCommon(COMMON.fixContainersPacketsAndDupes);
    }

    public static boolean isBlocksAndBlockEntitiesEnabled() {
        return getCommon(COMMON.fixBlocksMapColorsAndBlockEntities);
    }

    public static boolean isEntitiesAndProjectilesEnabled() {
        return getCommon(COMMON.fixEntitiesProjectilesAndSpawning);
    }

    public static boolean isCombatStatsAndProceduresEnabled() {
        return getCommon(COMMON.fixCombatStatsAndProcedures);
    }

    public static boolean isWorldgenAndStructureFixesEnabled() {
        return getCommon(COMMON.fixWorldgenAndStructures);
    }

    public static boolean isMobGriefingProtectionEnabled() {
        return getCommon(COMMON.fixMobGriefingProtection);
    }

    public static boolean isHardcodedLocalizationEnabled() {
        return getCommon(COMMON.localizeHardcodedTexts);
    }

    public static int getProjectileMaxLifetimeTicks() {
        return getCommonInt(COMMON.projectileMaxLifetimeTicks);
    }

    public static boolean isClientRenderOptimizationEnabled() {
        return getClient(CLIENT.optimizeClientRenderingAndGeckoLib);
    }

    public static boolean isClientHudAndGuiFixesEnabled() {
        return getClient(CLIENT.optimizeHudOverlaysAndGuis);
    }

    public static final class Common {
        public final ForgeConfigSpec.BooleanValue fixCoreFrameworkAndVariables;
        public final ForgeConfigSpec.BooleanValue fixDedicatedServerCrashes;
        public final ForgeConfigSpec.BooleanValue fixContainersPacketsAndDupes;
        public final ForgeConfigSpec.BooleanValue fixBlocksMapColorsAndBlockEntities;
        public final ForgeConfigSpec.BooleanValue fixEntitiesProjectilesAndSpawning;
        public final ForgeConfigSpec.BooleanValue fixCombatStatsAndProcedures;
        public final ForgeConfigSpec.BooleanValue fixWorldgenAndStructures;
        public final ForgeConfigSpec.BooleanValue fixMobGriefingProtection;
        public final ForgeConfigSpec.BooleanValue localizeHardcodedTexts;
        public final ForgeConfigSpec.IntValue projectileMaxLifetimeTicks;

        Common(ForgeConfigSpec.Builder builder) {
            builder.push("core_and_stability");
            fixCoreFrameworkAndVariables = builder
                    .comment("修复 workQueue 泄漏与停服清理、启动并发注册、PlayerVariables/MapVariables 同步风暴与进度空指针。")
                    .define("fixCoreFrameworkAndVariables", true);
            fixDedicatedServerCrashes = builder
                    .comment("修复物理专用服务端上 Curios 渲染器、元素控制器、符文诱怪、30+ 处 checkGamemode 与客户端直引导致的崩溃。")
                    .define("fixDedicatedServerCrashes", true);
            fixContainersPacketsAndDupes = builder
                    .comment("修复矮人交易与钱币袋 0 成本无限刷物、下界包裹吞 NBT 与跨维触发、MobPlacer 越权炸服、13 个容器 stillValid、9 个容器 moveItemStackTo 参数误传、5 个方块容器战利品表以玩家上下文解包（MCR-63）与便携背包崩溃。")
                    .define("fixContainersPacketsAndDupes", true);
            builder.pop();

            builder.push("world_blocks_and_entities");
            fixBlocksMapColorsAndBlockEntities = builder
                    .comment("补齐 112 个方块 MapColor、移除 85 个硬编码挖掘门控、修复光照碰撞与 12 个高频区块重编译风暴方块、加固全部 23 个方块实体。")
                    .define("fixBlocksMapColorsAndBlockEntities", true);
            fixEntitiesProjectilesAndSpawning = builder
                    .comment("收敛 77 实体追踪半径与 27 处 MobCategory 错配、修复火球进水删发射者与 Pebblehead 免疫 /kill、3 处冲锋 NPE、全 29 投射物与星虫刷掉落。")
                    .define("fixEntitiesProjectilesAndSpawning", true);
            fixWorldgenAndStructures = builder
                    .comment("修复 StructureFeature 裁剪、节肢地牢坐标笔误与 /fill 卡服、哥布林营地无限叠刷、通用地牢平原错刷丛林与首次进服远端区块冻服。")
                    .define("fixWorldgenAndStructures", true);
            fixMobGriefingProtection = builder
                    .comment("为火元素放火、巨型蜘蛛铺网与弹射物爆炸补充 mobGriefing 与服务端守卫。")
                    .define("fixMobGriefingProtection", true);
            projectileMaxLifetimeTicks = builder
                    .comment("Iter RPG 全部 AbstractArrow 弹射物的最大服务端存活刻数上限，防止滞空或无重力飞行永久泄漏。")
                    .defineInRange("projectileMaxLifetimeTicks", 300, 60, 6000);
            builder.pop();

            builder.push("gameplay_and_polish");
            fixCombatStatsAndProcedures = builder
                    .comment("修复紫黄晶甲与岩浆套递归爆栈、Solstice 全局误拦攻击、27 枚戒指非玩家崩档与重登失效、四维属性 DEX 错乘与重生丢失、附魔绝版、法术除零、5 枚元素符文合成保留附魔/改名/NBT（MCR-66）与各类战斗逻辑缺陷。")
                    .define("fixCombatStatsAndProcedures", true);
            localizeHardcodedTexts = builder
                    .comment("将硬编码英文容器标题与服务端预翻译消息转换为标准可翻译组件。")
                    .define("localizeHardcodedTexts", true);
            builder.pop();
        }
    }

    public static final class Client {
        public final ForgeConfigSpec.BooleanValue optimizeClientRenderingAndGeckoLib;
        public final ForgeConfigSpec.BooleanValue optimizeHudOverlaysAndGuis;

        Client(ForgeConfigSpec.Builder builder) {
            builder.push("client");
            optimizeClientRenderingAndGeckoLib = builder
                    .comment("缓存 4 个实体渲染器 16 处每帧 bakeLayer、优化 GeckoLib 动画工厂/模型/手炮渲染器、修复祭坛客户端改方块与 44 处渲染纹理分配。")
                    .define("optimizeClientRenderingAndGeckoLib", true);
            optimizeHudOverlaysAndGuis = builder
                    .comment("修复魔力条 GL 状态外泄与 ItemStack.EMPTY 污染、MobPlacer GUI 每帧建实体、13 个 GUI 静态泄漏与隐藏按钮穿透。")
                    .define("optimizeHudOverlaysAndGuis", true);
            builder.pop();
        }
    }
}
