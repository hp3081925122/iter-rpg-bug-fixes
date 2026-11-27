package com.hp.iterrpgbugfix.mixin.block;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 修复 MCR-07：为原模组缺失 MapColor 的全部 112 个方块补齐精确材质地图色，
 * 避免在原版地图与 Xaero 等小地图中隐形；保留原模组已显式声明的 20 个方块地图色。
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateMapColorMixin {

    @Unique
    private static final Map<ResourceLocation, MapColor> ITERRPGBUGFIX_MAP_COLORS = iterrpgbugfix$buildMapColors();

    @Unique
    private static final Map<Block, MapColor> ITERRPGBUGFIX_BLOCK_CACHE = new ConcurrentHashMap<>();

    @Shadow
    public abstract Block getBlock();

    @Unique
    private static Map<ResourceLocation, MapColor> iterrpgbugfix$buildMapColors() {
        Map<ResourceLocation, MapColor> map = new HashMap<>(256);
        map.put(new ResourceLocation("iter_rpg", "abyss_quartz"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "abyssquartz_block"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "air_runestone"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "air_seal"), MapColor.WOOL);
        map.put(new ResourceLocation("iter_rpg", "ametrine_block"), MapColor.COLOR_MAGENTA);
        map.put(new ResourceLocation("iter_rpg", "ametrine_bricks"), MapColor.COLOR_MAGENTA);
        map.put(new ResourceLocation("iter_rpg", "arthropod_catacombs_gen_block"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "barrier_projector"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "big_vase"), MapColor.TERRACOTTA_BROWN);
        map.put(new ResourceLocation("iter_rpg", "big_vase_deco"), MapColor.TERRACOTTA_BROWN);
        map.put(new ResourceLocation("iter_rpg", "blackstone_geodite"), MapColor.COLOR_BLACK);
        map.put(new ResourceLocation("iter_rpg", "charged_grimstone_bricks"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "chiseled_grimstone_bricks"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "cloud_block"), MapColor.SNOW);
        map.put(new ResourceLocation("iter_rpg", "coin_block"), MapColor.GOLD);
        map.put(new ResourceLocation("iter_rpg", "coin_pile"), MapColor.GOLD);
        map.put(new ResourceLocation("iter_rpg", "compacted_sorrowsealed"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "cracked_grimstone_bricks"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "cracked_hivestone"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "crumbling_hivestone"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "cruncher"), MapColor.WARPED_STEM);
        map.put(new ResourceLocation("iter_rpg", "cut_hivestone"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "deepslate_geodite"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "drill"), MapColor.METAL);
        map.put(new ResourceLocation("iter_rpg", "dwarven_bricks_slab"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "dwarven_bricks_stairs"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "dwarven_bricks_wall"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "earth_runestone"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "earth_seal"), MapColor.COLOR_GREEN);
        map.put(new ResourceLocation("iter_rpg", "elemental_controller"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "endstone_geodite"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "fire_runestone"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "fire_seal"), MapColor.TERRACOTTA_RED);
        map.put(new ResourceLocation("iter_rpg", "generic_dungeon_gen_block"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "geodite"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "giant_chain"), MapColor.COLOR_BLACK);
        map.put(new ResourceLocation("iter_rpg", "giant_phantom_chain"), MapColor.COLOR_BLACK);
        map.put(new ResourceLocation("iter_rpg", "gnawer"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "goblin_dungeon_gen"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "goblin_spawner"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "gobsteel_block"), MapColor.METAL);
        map.put(new ResourceLocation("iter_rpg", "grand_spire_spawner"), MapColor.COLOR_BLACK);
        map.put(new ResourceLocation("iter_rpg", "grim_keyhole"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "grim_soultrap"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "grimace_trap"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "grimstone_bricks_slab"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "grimstone_bricks_stairs"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "grimstone_bricks_wall"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "grimstone_slab"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "gunpowder_barrel"), MapColor.WOOD);
        map.put(new ResourceLocation("iter_rpg", "hivestone_slab"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "hivestone_stairs"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "hivestone_wall"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "infested_hivestone"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "magmanum_block"), MapColor.CRIMSON_NYLIUM);
        map.put(new ResourceLocation("iter_rpg", "magmanum_ore"), MapColor.NETHER);
        map.put(new ResourceLocation("iter_rpg", "monolith_bricks"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_bricks_slab"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_bricks_stairs"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_bricks_wall"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_door"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_door_starter"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_slab"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_stairs"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_stone"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "monolith_wall"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "nether_chest"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "netherrack_geodite"), MapColor.NETHER);
        map.put(new ResourceLocation("iter_rpg", "pebble_launcher"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "polished_grimstone"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "polished_grimstone_slab"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "polished_grimstone_stairs"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "polished_grimstone_wall"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "runic_grimstone"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "runic_grimstone_active"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "runic_hivestone"), MapColor.COLOR_GRAY);
        map.put(new ResourceLocation("iter_rpg", "sacred_button"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_door"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_fence"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_fence_gate"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_leaves"), MapColor.TERRACOTTA_YELLOW);
        map.put(new ResourceLocation("iter_rpg", "sacred_log"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_planks"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_pressure_plate"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_slab"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_stairs"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_trapdoor"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "sacred_wood"), MapColor.QUARTZ);
        map.put(new ResourceLocation("iter_rpg", "sanguarnet_block"), MapColor.COLOR_RED);
        map.put(new ResourceLocation("iter_rpg", "silky_hivestone"), MapColor.COLOR_LIGHT_GRAY);
        map.put(new ResourceLocation("iter_rpg", "small_vase"), MapColor.TERRACOTTA_BROWN);
        map.put(new ResourceLocation("iter_rpg", "small_vase_deco"), MapColor.TERRACOTTA_BROWN);
        map.put(new ResourceLocation("iter_rpg", "smooth_monolith_stairs"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "smooth_monolith_stone"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "smooth_monolith_stone_slab"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "smooth_monolith_stone_wall"), MapColor.STONE);
        map.put(new ResourceLocation("iter_rpg", "sorrow_spire_gen_block"), MapColor.TERRACOTTA_BLUE);
        map.put(new ResourceLocation("iter_rpg", "spider_egg"), MapColor.WOOL);
        map.put(new ResourceLocation("iter_rpg", "spider_silk_block"), MapColor.WOOL);
        map.put(new ResourceLocation("iter_rpg", "spire_spawner"), MapColor.COLOR_BLACK);
        map.put(new ResourceLocation("iter_rpg", "stripped_sacred_log"), MapColor.SAND);
        map.put(new ResourceLocation("iter_rpg", "twiffle_block"), MapColor.COLOR_ORANGE);
        map.put(new ResourceLocation("iter_rpg", "twiffle_bulb"), MapColor.COLOR_ORANGE);
        map.put(new ResourceLocation("iter_rpg", "vase"), MapColor.TERRACOTTA_BROWN);
        map.put(new ResourceLocation("iter_rpg", "vase_deco"), MapColor.TERRACOTTA_BROWN);
        map.put(new ResourceLocation("iter_rpg", "void_maw"), MapColor.COLOR_BLACK);
        map.put(new ResourceLocation("iter_rpg", "void_runestone"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "void_seal"), MapColor.COLOR_PURPLE);
        map.put(new ResourceLocation("iter_rpg", "water_runestone"), MapColor.DEEPSLATE);
        map.put(new ResourceLocation("iter_rpg", "water_seal"), MapColor.COLOR_CYAN);
        map.put(new ResourceLocation("iter_rpg", "weaved_hivestone"), MapColor.COLOR_LIGHT_GRAY);
        map.put(new ResourceLocation("iter_rpg", "witchmud"), MapColor.TERRACOTTA_BROWN);
        return Map.copyOf(map);
    }

    @Inject(method = "getMapColor", at = @At("RETURN"), cancellable = true)
    private void iterrpgbugfix$fillMissingMapColor(BlockGetter level, BlockPos pos, CallbackInfoReturnable<MapColor> cir) {
        if (cir.getReturnValue() != MapColor.NONE || !IterBugFixConfig.isBlocksAndBlockEntitiesEnabled()) {
            return;
        }
        Block block = this.getBlock();
        MapColor cached = ITERRPGBUGFIX_BLOCK_CACHE.get(block);
        if (cached != null) {
            if (cached != MapColor.NONE) {
                cir.setReturnValue(cached);
            }
            return;
        }
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(block);
        if (key == null) {
            return;
        }
        MapColor mapped = ITERRPGBUGFIX_MAP_COLORS.get(key);
        ITERRPGBUGFIX_BLOCK_CACHE.put(block, mapped != null ? mapped : MapColor.NONE);
        if (mapped != null) {
            cir.setReturnValue(mapped);
        }
    }
}
