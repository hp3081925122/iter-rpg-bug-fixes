package com.hp.iterrpgbugfix.helper;

import net.minecraft.world.entity.MobCategory;

import java.util.HashMap;
import java.util.Map;

/**
 * IterRpgModEntities 注册期静态覆写表。
 * 独立类加载，避免在目标类 &lt;clinit&gt; 中途调用 register 时读取到尚未初始化的 Mixin 静态字段。
 */
public final class IterEntityRegistrationHelper {

    private static final Map<String, Integer> TRACKING_RANGE_OVERRIDES = new HashMap<>(128);
    private static final Map<String, Integer> UPDATE_INTERVAL_OVERRIDES = new HashMap<>(64);
    private static final Map<String, MobCategory> CATEGORY_OVERRIDES = new HashMap<>(64);

    static {
        // 10 区块追踪半径（9 个）：2 个 Boss、5 大元素怪、多节星虫主头与躯干
        putTracking(10,
                "air_elemental", "earth_elemental", "fire_elemental", "insatiable",
                "sorrowsealed", "star_worm", "star_worm_segment", "void_elemental", "water_elemental"
        );

        // 8 区块追踪半径（24 个）：常规生物、NPC、友军召唤物与大范围技能体
        putTracking(8,
                "axebeak", "chaos_apparition", "dwarf", "giant_spider", "goblin",
                "goblin_warrior", "griever", "grimace", "harvest_spiral", "hobgoblin",
                "hydra_bubble", "magic_squid", "mournstone", "mudkin", "pebblehead",
                "peeper", "prismauler", "prismaw", "solsphere", "spiderling",
                "unbound_soul", "void_portal", "weeper", "windswirl"
        );

        // 6 区块追踪半径（15 个）：光环特效、地面陷阱、锁链锚点、小技能体、事件代理与调试实体
        putTracking(6,
                "aura_boulder", "aura_mobspawn", "aura_soulfire", "aura_tearburst", "blob",
                "caltrop_thrown", "chain_handle", "damage_test", "debug_mobmorph", "demonspine",
                "earth_boulder", "event_spawn", "forest_vines", "grim_boulder", "grimhook"
        );

        // 4 区块追踪半径 + 10 tick 更新间隔（全部 29 个 AbstractArrow 投射物）
        String[] projectiles = {
                "arcane_blast", "arcane_bolt", "bonb_projectile", "demonblood_projectile",
                "diamond_bullet", "droplet_magic", "droplet_projectile_projectile", "dwarven_bullet",
                "echo_aftermath", "echo_arrow_projectile", "ember_proj", "empty_projectile",
                "fireball_projectile_projectile", "flamebolt", "flint_bullet", "frost_spike",
                "hellblaze_bolt_projectile", "homing_bubble", "homing_tear", "homing_zap",
                "iron_bullet", "javelin_projectile", "magmanum_bullet", "rock_projectile",
                "sea_arrow", "seed_bullet", "seeking_charge", "volatile_fireball", "wind_spear"
        };
        putTracking(4, projectiles);
        putUpdateInterval(10, projectiles);

        // MISC -> MONSTER（3 个敌对哥布林）：纳入敌对生物刷怪上限池
        putCategory(MobCategory.MONSTER,
                "goblin", "goblin_warrior", "hobgoblin"
        );

        // MONSTER -> CREATURE（2 个）：友好交易矮人 NPC 与玩家可驯服友军 Mudkin
        putCategory(MobCategory.CREATURE,
                "dwarf", "mudkin"
        );

        // MONSTER -> MISC（21 个）：光环、技能体、陷阱、锁链锚点、友军炮台、孤儿实体与调试实体
        // 说明：event_spawn 需维持原版 NaturalSpawner 事件刷怪管线，故保留 MONSTER，并由 EventSpawnProceduresMixin 强制 1 tick 清理
        putCategory(MobCategory.MISC,
                "aura_boulder", "aura_mobspawn", "aura_soulfire", "aura_tearburst", "blob",
                "caltrop_thrown", "chain_handle", "damage_test", "debug_mobmorph", "demonspine",
                "earth_boulder", "forest_vines", "grim_boulder", "grimhook", "harvest_spiral",
                "hydra_bubble", "magic_squid", "pebblehead", "solsphere", "void_portal", "windswirl"
        );
    }

    private IterEntityRegistrationHelper() {
    }

    private static void putTracking(int chunks, String... ids) {
        for (String id : ids) {
            TRACKING_RANGE_OVERRIDES.put(id, chunks);
        }
    }

    private static void putUpdateInterval(int ticks, String... ids) {
        for (String id : ids) {
            UPDATE_INTERVAL_OVERRIDES.put(id, ticks);
        }
    }

    private static void putCategory(MobCategory category, String... ids) {
        for (String id : ids) {
            CATEGORY_OVERRIDES.put(id, category);
        }
    }

    public static Integer getTrackingRangeOverride(String registryName) {
        return TRACKING_RANGE_OVERRIDES.get(registryName);
    }

    public static Integer getUpdateIntervalOverride(String registryName) {
        return UPDATE_INTERVAL_OVERRIDES.get(registryName);
    }

    public static MobCategory getCategoryOverride(String registryName) {
        return CATEGORY_OVERRIDES.get(registryName);
    }
}
