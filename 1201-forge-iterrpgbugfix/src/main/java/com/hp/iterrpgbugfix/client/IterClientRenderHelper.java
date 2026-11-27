package com.hp.iterrpgbugfix.client;

import com.hp.iterrpgbugfix.config.IterBugFixConfig;
import com.hp.iterrpgbugfix.helper.IterBugFixHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.thirdlife.iterrpg.IterRpgMod;
import net.thirdlife.iterrpg.client.gui.ArcanistTableGuiScreen;
import net.thirdlife.iterrpg.client.gui.CoinPouchGuiScreen;
import net.thirdlife.iterrpg.client.gui.ElementalArmorModeSwitchGuiScreen;
import net.thirdlife.iterrpg.client.gui.ElementalControllerGuiScreen;
import net.thirdlife.iterrpg.client.gui.GnawerGuiScreen;
import net.thirdlife.iterrpg.client.gui.GrimLockerGuiScreen;
import net.thirdlife.iterrpg.client.gui.MobPlacerGUIScreen;
import net.thirdlife.iterrpg.client.gui.NetherBundleGuiScreen;
import net.thirdlife.iterrpg.client.gui.NetherChestGuiScreen;
import net.thirdlife.iterrpg.client.gui.SkillIdolGuiScreen;
import net.thirdlife.iterrpg.client.gui.SpellbookGuiScreen;
import net.thirdlife.iterrpg.client.gui.TradingScreenScreen;
import net.thirdlife.iterrpg.client.gui.VoidMawGuiScreen;
import net.thirdlife.iterrpg.client.model.Modeldwarf;
import net.thirdlife.iterrpg.client.model.Modeldwarf_blacksmith;
import net.thirdlife.iterrpg.client.model.Modeldwarf_cook;
import net.thirdlife.iterrpg.client.model.Modeldwarf_handitem;
import net.thirdlife.iterrpg.client.model.Modeldwarf_mason;
import net.thirdlife.iterrpg.client.model.Modeldwarf_miner;
import net.thirdlife.iterrpg.client.model.Modeldwarf_warrior;
import net.thirdlife.iterrpg.client.model.Modelstar_worm_body;
import net.thirdlife.iterrpg.client.model.Modelstar_worm_head;
import net.thirdlife.iterrpg.client.model.Modelstar_worm_tail;
import net.thirdlife.iterrpg.client.model.Modeltech_goblin_warrior;
import net.thirdlife.iterrpg.client.model.Modeltech_goblin_warrior_handheld;
import net.thirdlife.iterrpg.client.model.Modelunbound_soul;
import net.thirdlife.iterrpg.client.renderer.AuraBoulderRenderer;
import net.thirdlife.iterrpg.client.renderer.AuraMobspawnRenderer;
import net.thirdlife.iterrpg.client.renderer.AuraSoulfireRenderer;
import net.thirdlife.iterrpg.client.renderer.AuraTearburstRenderer;
import net.thirdlife.iterrpg.client.renderer.AxebeakRenderer;
import net.thirdlife.iterrpg.client.renderer.BlobRenderer;
import net.thirdlife.iterrpg.client.renderer.CaltropThrownRenderer;
import net.thirdlife.iterrpg.client.renderer.ChainHandleRenderer;
import net.thirdlife.iterrpg.client.renderer.ChaosApparitionRenderer;
import net.thirdlife.iterrpg.client.renderer.DamageTestRenderer;
import net.thirdlife.iterrpg.client.renderer.DebugMobmorphRenderer;
import net.thirdlife.iterrpg.client.renderer.DemonspineRenderer;
import net.thirdlife.iterrpg.client.renderer.DwarfRenderer;
import net.thirdlife.iterrpg.client.renderer.EarthBoulderRenderer;
import net.thirdlife.iterrpg.client.renderer.EarthElementalRenderer;
import net.thirdlife.iterrpg.client.renderer.EventSpawnRenderer;
import net.thirdlife.iterrpg.client.renderer.FireElementalRenderer;
import net.thirdlife.iterrpg.client.renderer.ForestVinesRenderer;
import net.thirdlife.iterrpg.client.renderer.GiantSpiderRenderer;
import net.thirdlife.iterrpg.client.renderer.GoblinRenderer;
import net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer;
import net.thirdlife.iterrpg.client.renderer.GrieverRenderer;
import net.thirdlife.iterrpg.client.renderer.GrimBoulderRenderer;
import net.thirdlife.iterrpg.client.renderer.GrimaceRenderer;
import net.thirdlife.iterrpg.client.renderer.GrimhookRenderer;
import net.thirdlife.iterrpg.client.renderer.HarvestSpiralRenderer;
import net.thirdlife.iterrpg.client.renderer.HobgoblinRenderer;
import net.thirdlife.iterrpg.client.renderer.HydraBubbleRenderer;
import net.thirdlife.iterrpg.client.renderer.MagicSquidRenderer;
import net.thirdlife.iterrpg.client.renderer.MournstoneRenderer;
import net.thirdlife.iterrpg.client.renderer.MudkinRenderer;
import net.thirdlife.iterrpg.client.renderer.PebbleheadRenderer;
import net.thirdlife.iterrpg.client.renderer.PeeperRenderer;
import net.thirdlife.iterrpg.client.renderer.PrismaulerRenderer;
import net.thirdlife.iterrpg.client.renderer.PrismawRenderer;
import net.thirdlife.iterrpg.client.renderer.SolsphereRenderer;
import net.thirdlife.iterrpg.client.renderer.SorrowsealedRenderer;
import net.thirdlife.iterrpg.client.renderer.SpiderlingRenderer;
import net.thirdlife.iterrpg.client.renderer.StarWormRenderer;
import net.thirdlife.iterrpg.client.renderer.StarWormSegmentRenderer;
import net.thirdlife.iterrpg.client.renderer.UnboundSoulRenderer;
import net.thirdlife.iterrpg.client.renderer.VoidPortalRenderer;
import net.thirdlife.iterrpg.client.renderer.WeeperRenderer;
import net.thirdlife.iterrpg.client.renderer.WindswirlRenderer;
import net.thirdlife.iterrpg.entity.AirElementalEntity;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import net.thirdlife.iterrpg.entity.EarthElementalEntity;
import net.thirdlife.iterrpg.entity.FireElementalEntity;
import net.thirdlife.iterrpg.entity.GoblinEntity;
import net.thirdlife.iterrpg.entity.GoblinWarriorEntity;
import net.thirdlife.iterrpg.entity.GrieverEntity;
import net.thirdlife.iterrpg.entity.HobgoblinEntity;
import net.thirdlife.iterrpg.entity.InsatiableEntity;
import net.thirdlife.iterrpg.entity.MournstoneEntity;
import net.thirdlife.iterrpg.entity.PrismaulerEntity;
import net.thirdlife.iterrpg.entity.SpiderlingEntity;
import net.thirdlife.iterrpg.entity.StarWormSegmentEntity;
import net.thirdlife.iterrpg.entity.UnboundSoulEntity;
import net.thirdlife.iterrpg.entity.VoidElementalEntity;
import net.thirdlife.iterrpg.entity.WaterElementalEntity;
import net.thirdlife.iterrpg.entity.WeeperEntity;
import net.thirdlife.iterrpg.entity.model.AirElementalModel;
import net.thirdlife.iterrpg.entity.model.InsatiableModel;
import net.thirdlife.iterrpg.entity.model.VoidElementalModel;
import net.thirdlife.iterrpg.entity.model.WaterElementalModel;
import net.thirdlife.iterrpg.init.IterRpgModEntities;
import net.thirdlife.iterrpg.init.IterRpgModItems;
import net.thirdlife.iterrpg.network.JumpKeybindMessage;
import net.thirdlife.iterrpg.network.SetBonusToggleKeyMessage;
import net.thirdlife.iterrpg.network.SpellScrollBMessage;
import net.thirdlife.iterrpg.network.SpellScrollFMessage;
import net.thirdlife.iterrpg.procedures.CookDwarfConditionProcedure;
import net.thirdlife.iterrpg.procedures.DwarfAxeConditionProcedure;
import net.thirdlife.iterrpg.procedures.DwarfPickaxeConditionProcedure;
import net.thirdlife.iterrpg.procedures.DwarfSwordConditionProcedure;
import net.thirdlife.iterrpg.procedures.GoblinButchererConditionProcedure;
import net.thirdlife.iterrpg.procedures.GoblinGobsteelAxeConditionProcedure;
import net.thirdlife.iterrpg.procedures.GoblinIronDaggerConditionProcedure;
import net.thirdlife.iterrpg.procedures.GoblinStoneDaggerConditionProcedure;
import net.thirdlife.iterrpg.procedures.GoblinStoneSpearConditionProcedure;
import net.thirdlife.iterrpg.procedures.MasonDwarfConditionProcedure;
import net.thirdlife.iterrpg.procedures.MinerDwarfConditionProcedure;
import net.thirdlife.iterrpg.procedures.SmithDwarfConditionProcedure;
import net.thirdlife.iterrpg.procedures.StarWormBodyConditionProcedure;
import net.thirdlife.iterrpg.procedures.StarWormTailConditionProcedure;
import net.thirdlife.iterrpg.procedures.WarriorDwarfConditionProcedure;
import net.thirdlife.iterrpg.utils.AnimUtils;
import net.thirdlife.iterrpg.world.inventory.ArcanistTableGuiMenu;
import net.thirdlife.iterrpg.world.inventory.CoinPouchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.ElementalArmorModeSwitchGuiMenu;
import net.thirdlife.iterrpg.world.inventory.ElementalControllerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GnawerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.GrimLockerGuiMenu;
import net.thirdlife.iterrpg.world.inventory.MobPlacerGUIMenu;
import net.thirdlife.iterrpg.world.inventory.NetherBundleGuiMenu;
import net.thirdlife.iterrpg.world.inventory.NetherChestGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SkillIdolGuiMenu;
import net.thirdlife.iterrpg.world.inventory.SpellbookGuiMenu;
import net.thirdlife.iterrpg.world.inventory.TradingScreenMenu;
import net.thirdlife.iterrpg.world.inventory.VoidMawGuiMenu;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.util.RenderUtils;
import top.theillusivec4.curios.api.CuriosApi;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * 客户端渲染、模型缓存、HUD/GUI 资源常量与按键保护集中辅助类（位于 mixin 包之外，确保不触发 Mixin 类加载冲突）。
 */
public final class IterClientRenderHelper {

    // ==================== GeckoLib 模型静态资源路径 ====================

    public static final ResourceLocation DWARVEN_HANDCANNON_ANIM =
            new ResourceLocation("iter_rpg", "animations/dwarven_handcannon.animation.json");
    public static final ResourceLocation DWARVEN_HANDCANNON_MODEL =
            new ResourceLocation("iter_rpg", "geo/dwarven_handcannon.geo.json");
    public static final ResourceLocation DWARVEN_HANDCANNON_TEX =
            new ResourceLocation("iter_rpg", "textures/item/dwarven_handcannon.png");

    public static final ResourceLocation OFFERING_ALTAR_ANIM =
            new ResourceLocation("iter_rpg", "animations/artisan_altar.animation.json");
    public static final ResourceLocation OFFERING_ALTAR_MODEL =
            new ResourceLocation("iter_rpg", "geo/artisan_altar.geo.json");
    public static final ResourceLocation OFFERING_ALTAR_TEX =
            new ResourceLocation("iter_rpg", "textures/block/offering_altar_mossy.png");

    public static final ResourceLocation AIR_ELEMENTAL_ANIM =
            new ResourceLocation("iter_rpg", "animations/air_elemental.animation.json");
    public static final ResourceLocation AIR_ELEMENTAL_MODEL =
            new ResourceLocation("iter_rpg", "geo/air_elemental.geo.json");

    public static final ResourceLocation INSATIABLE_ANIM =
            new ResourceLocation("iter_rpg", "animations/insatiable.animation.json");
    public static final ResourceLocation INSATIABLE_MODEL =
            new ResourceLocation("iter_rpg", "geo/insatiable.geo.json");

    public static final ResourceLocation VOID_ELEMENTAL_ANIM =
            new ResourceLocation("iter_rpg", "animations/void_elemental.animation.json");
    public static final ResourceLocation VOID_ELEMENTAL_MODEL =
            new ResourceLocation("iter_rpg", "geo/void_elemental.geo.json");

    public static final ResourceLocation WATER_ELEMENTAL_ANIM =
            new ResourceLocation("iter_rpg", "animations/water_elemental.animation.json");
    public static final ResourceLocation WATER_ELEMENTAL_MODEL =
            new ResourceLocation("iter_rpg", "geo/water_elemental.geo.json");

    // ==================== HUD 与 GUI 静态纹理与标签常量 ====================

    public static final ResourceLocation MANA_OVERLAY_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/mana_overlay.png");
    public static final ResourceLocation ETHERBAR_FULL_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/etherbar_full.png");

    public static final TagKey<Item> SPELL_SCROLLS_TAG =
            ItemTags.create(new ResourceLocation("iter_rpg", "spell_scrolls"));
    public static final TagKey<Item> SPECIAL_SPELLCASTS_TAG =
            ItemTags.create(new ResourceLocation("iter_rpg", "special_spellcasts"));

    public static final ResourceLocation ELEMENTAL_CONTROLLER_BG =
            new ResourceLocation("iter_rpg", "textures/screens/elemental_controller_gui.png");
    public static final ResourceLocation ELEMENTAL_EARTH_ACTIVE =
            new ResourceLocation("iter_rpg", "textures/screens/earth_active.png");
    public static final ResourceLocation ELEMENTAL_WATER_ACTIVE =
            new ResourceLocation("iter_rpg", "textures/screens/water_active.png");
    public static final ResourceLocation ELEMENTAL_AIR_ACTIVE =
            new ResourceLocation("iter_rpg", "textures/screens/air_active.png");
    public static final ResourceLocation ELEMENTAL_FIRE_ACTIVE =
            new ResourceLocation("iter_rpg", "textures/screens/fire_active.png");
    public static final ResourceLocation ELEMENTAL_VOID_ACTIVE =
            new ResourceLocation("iter_rpg", "textures/screens/void_active.png");

    public static final ResourceLocation ARCANIST_TABLE_BG =
            new ResourceLocation("iter_rpg", "textures/screens/arcanist_table_gui.png");
    public static final ResourceLocation SCROLL_ICON_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/scroll_icon.png");
    public static final ResourceLocation SPELL_COPY_NEW_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/spell_copy_new.png");
    public static final ResourceLocation ARCANIST_BTN_DENY_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/arcanist_table_button_deny.png");
    public static final ResourceLocation SPELL_UPGRADE_BASE_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/spell_upgrade_base.png");
    public static final ResourceLocation SPELL_UPGRADE_LAPIS_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/spell_upgrade_lapis.png");
    public static final ResourceLocation SPELL_UPGRADE_DIAMOND_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/spell_upgrade_diamond.png");
    public static final ResourceLocation SPELL_UPGRADE_ESSENCE_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/spell_upgrade_essence.png");

    public static final ResourceLocation VOID_MAW_BG =
            new ResourceLocation("iter_rpg", "textures/screens/void_maw_gui.png");
    public static final ResourceLocation VOID_MAW_BTN_DENY_TEX =
            new ResourceLocation("iter_rpg", "textures/screens/void_maw_button_deny_1.png");

    public static final ResourceLocation GRIM_LOCKER_BG =
            new ResourceLocation("iter_rpg", "textures/screens/grim_locker_gui.png");
    public static final ResourceLocation GRIM_LOCKER_ARROW_0 =
            new ResourceLocation("iter_rpg", "textures/screens/grim_locker_arrow0.png");
    public static final ResourceLocation GRIM_LOCKER_ARROW_1 =
            new ResourceLocation("iter_rpg", "textures/screens/grim_locker_arrow1.png");
    public static final ResourceLocation GRIM_LOCKER_ARROW_2 =
            new ResourceLocation("iter_rpg", "textures/screens/grim_locker_arrow2.png");
    public static final ResourceLocation GRIM_LOCKER_ARROW_3 =
            new ResourceLocation("iter_rpg", "textures/screens/grim_locker_arrow3.png");
    public static final ResourceLocation GRIM_LOCKER_ARROW_4 =
            new ResourceLocation("iter_rpg", "textures/screens/grim_locker_arrow4.png");

    // ==================== 渲染层贴图常量 ====================

    private static final ResourceLocation DWARF_MINER_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/miner_outfit.png");
    private static final ResourceLocation DWARF_WARRIOR_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/warrior.png");
    private static final ResourceLocation DWARF_SMITH_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/smith.png");
    private static final ResourceLocation DWARF_MASON_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/mason.png");
    private static final ResourceLocation DWARF_COOK_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/cook.png");
    private static final ResourceLocation DWARF_SWORD_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/dwarf_sword.png");
    private static final ResourceLocation DWARF_AXE_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/dwarf_battleaxe.png");
    private static final ResourceLocation DWARF_PICKAXE_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/dwarf_pickaxe.png");

    private static final ResourceLocation GOBLIN_BUTCHERER_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/humies_butchering_knife.png");
    private static final ResourceLocation GOBLIN_IRON_DAGGER_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/iron_shortsword.png");
    private static final ResourceLocation GOBLIN_STONE_DAGGER_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/goblin_stone_dagger.png");
    private static final ResourceLocation GOBLIN_STONE_SPEAR_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/goblin_stone_spear.png");
    private static final ResourceLocation GOBLIN_GOBSTEEL_AXE_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/goblin_gobsteel_axe.png");

    private static final ResourceLocation STAR_WORM_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/starworm.png");
    private static final ResourceLocation UNBOUND_SOUL_TEX =
            new ResourceLocation("iter_rpg", "textures/entities/unbound_soul.png");

    // ==================== 动态纹理与 44 个 MobRenderer 静态纹理缓存 ====================

    private static final ConcurrentHashMap<String, ResourceLocation> GEO_ENTITY_TEXTURE_CACHE = new ConcurrentHashMap<>();
    private static final IdentityHashMap<Class<?>, ResourceLocation> MOB_RENDERER_TEXTURES = new IdentityHashMap<>(64);

    static {
        MOB_RENDERER_TEXTURES.put(AuraBoulderRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/boulder.png"));
        MOB_RENDERER_TEXTURES.put(AuraMobspawnRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/aura_mobspawn.png"));
        MOB_RENDERER_TEXTURES.put(AuraSoulfireRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/soulfire_aura.png"));
        MOB_RENDERER_TEXTURES.put(AuraTearburstRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/tearburst_aura.png"));
        MOB_RENDERER_TEXTURES.put(AxebeakRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/axebeak.png"));
        MOB_RENDERER_TEXTURES.put(BlobRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/bubble.png"));
        MOB_RENDERER_TEXTURES.put(CaltropThrownRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/caltrop.png"));
        MOB_RENDERER_TEXTURES.put(ChainHandleRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/chain_handle.png"));
        MOB_RENDERER_TEXTURES.put(ChaosApparitionRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/demonsoul.png"));
        MOB_RENDERER_TEXTURES.put(DamageTestRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/goblin.png"));
        MOB_RENDERER_TEXTURES.put(DebugMobmorphRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/empty.png"));
        MOB_RENDERER_TEXTURES.put(DemonspineRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/spine.png"));
        MOB_RENDERER_TEXTURES.put(DwarfRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/dwarf_default.png"));
        MOB_RENDERER_TEXTURES.put(EarthBoulderRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/earthboulder.png"));
        MOB_RENDERER_TEXTURES.put(EarthElementalRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/earth_elemental.png"));
        MOB_RENDERER_TEXTURES.put(EventSpawnRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/empty.png"));
        MOB_RENDERER_TEXTURES.put(FireElementalRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/fire_elemental.png"));
        MOB_RENDERER_TEXTURES.put(ForestVinesRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/forest_vines.png"));
        MOB_RENDERER_TEXTURES.put(GiantSpiderRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/giant_spider.png"));
        MOB_RENDERER_TEXTURES.put(GoblinRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/tech_goblin.png"));
        MOB_RENDERER_TEXTURES.put(GoblinWarriorRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/tech_goblin_warrior.png"));
        MOB_RENDERER_TEXTURES.put(GrieverRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/griever.png"));
        MOB_RENDERER_TEXTURES.put(GrimaceRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/grimace.png"));
        MOB_RENDERER_TEXTURES.put(GrimBoulderRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/boulder_fall.png"));
        MOB_RENDERER_TEXTURES.put(GrimhookRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/grimhook.png"));
        MOB_RENDERER_TEXTURES.put(HarvestSpiralRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/harvest_spiral.png"));
        MOB_RENDERER_TEXTURES.put(HobgoblinRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/tech_hobgoblin.png"));
        MOB_RENDERER_TEXTURES.put(HydraBubbleRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/hydra_bubble.png"));
        MOB_RENDERER_TEXTURES.put(MagicSquidRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/magicsquid.png"));
        MOB_RENDERER_TEXTURES.put(MournstoneRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/mournstone.png"));
        MOB_RENDERER_TEXTURES.put(MudkinRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/witchmud_golem.png"));
        MOB_RENDERER_TEXTURES.put(PebbleheadRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/stonehead.png"));
        MOB_RENDERER_TEXTURES.put(PeeperRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/peeper.png"));
        MOB_RENDERER_TEXTURES.put(PrismaulerRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/golemaul.png"));
        MOB_RENDERER_TEXTURES.put(PrismawRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/orb_sentinel.png"));
        MOB_RENDERER_TEXTURES.put(SolsphereRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/solsphere.png"));
        MOB_RENDERER_TEXTURES.put(SorrowsealedRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/sorrowsealed.png"));
        MOB_RENDERER_TEXTURES.put(SpiderlingRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/spider_hatchling.png"));
        MOB_RENDERER_TEXTURES.put(StarWormRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/starworm.png"));
        MOB_RENDERER_TEXTURES.put(StarWormSegmentRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/empty.png"));
        MOB_RENDERER_TEXTURES.put(UnboundSoulRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/unbound_soul.png"));
        MOB_RENDERER_TEXTURES.put(VoidPortalRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/void_portal.png"));
        MOB_RENDERER_TEXTURES.put(WeeperRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/weeper.png"));
        MOB_RENDERER_TEXTURES.put(WindswirlRenderer.class, new ResourceLocation("iter_rpg", "textures/entities/windswirl.png"));
    }

    // ==================== MCR-37 按当前 EntityModelSet 缓存烘焙模型（资源热重载自动失效，零泄漏） ====================

    private static EntityModelSet activeModelSet;
    private static final Map<ModelLayerLocation, EntityModel<?>> BAKED_MODEL_CACHE = new HashMap<>();

    // ==================== MCR-50 MobPlacer 预览实体缓存（按弱引用 Level 自动失效） ====================

    private static WeakReference<Level> cachedPreviewLevel = new WeakReference<>(null);
    private static final Map<Integer, LivingEntity> MOB_PLACER_PREVIEW_CACHE = new HashMap<>();

    private IterClientRenderHelper() {
    }

    /**
     * 按当前 EntityModelSet 获取或烘焙并缓存实体模型实例，资源包重载更换 EntityModelSet 时自动清空旧缓存。
     */
    @SuppressWarnings("unchecked")
    public static synchronized <E extends Entity> EntityModel<E> getOrBakeEntityModel(
            EntityModelSet modelSet,
            ModelLayerLocation layerLocation,
            Function<ModelPart, EntityModel<E>> factory) {
        if (activeModelSet != modelSet) {
            BAKED_MODEL_CACHE.clear();
            activeModelSet = modelSet;
        }
        EntityModel<?> cached = BAKED_MODEL_CACHE.get(layerLocation);
        if (cached == null) {
            cached = factory.apply(modelSet.bakeLayer(layerLocation));
            BAKED_MODEL_CACHE.put(layerLocation, cached);
        }
        return (EntityModel<E>) cached;
    }

    /**
     * 精准替换 DwarfRenderer 中后 8 个每帧调用 bakeLayer 的匿名 RenderLayer（$37..$44）。
     */
    public static void replaceDwarfBakeLayers(
            RenderLayerParent<DwarfEntity, Modeldwarf<DwarfEntity>> parent,
            EntityRendererProvider.Context context,
            List<RenderLayer<DwarfEntity, Modeldwarf<DwarfEntity>>> layers) {
        if (context == null || layers == null) {
            return;
        }
        EntityModelSet modelSet = context.getModelSet();
        for (int i = 0; i < layers.size(); i++) {
            RenderLayer<DwarfEntity, Modeldwarf<DwarfEntity>> layer = layers.get(i);
            if (layer == null) {
                continue;
            }
            String className = layer.getClass().getName();
            switch (className) {
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$37" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_MINER_TEX,
                        MinerDwarfConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_miner.LAYER_LOCATION, Modeldwarf_miner::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$38" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_WARRIOR_TEX,
                        WarriorDwarfConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_warrior.LAYER_LOCATION, Modeldwarf_warrior::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$39" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_SMITH_TEX,
                        SmithDwarfConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_blacksmith.LAYER_LOCATION, Modeldwarf_blacksmith::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$40" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_MASON_TEX,
                        MasonDwarfConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_mason.LAYER_LOCATION, Modeldwarf_mason::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$41" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_COOK_TEX,
                        CookDwarfConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_cook.LAYER_LOCATION, Modeldwarf_cook::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$42" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_SWORD_TEX,
                        DwarfSwordConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_handitem.LAYER_LOCATION, Modeldwarf_handitem::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$43" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_AXE_TEX,
                        DwarfAxeConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_handitem.LAYER_LOCATION, Modeldwarf_handitem::new)));
                case "net.thirdlife.iterrpg.client.renderer.DwarfRenderer$44" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        DWARF_PICKAXE_TEX,
                        DwarfPickaxeConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modeldwarf_handitem.LAYER_LOCATION, Modeldwarf_handitem::new)));
                default -> {
                }
            }
        }
    }

    /**
     * 精准替换 GoblinWarriorRenderer 中 5 个每帧调用 bakeLayer 的武器层（$1..$5），共享单一缓存模型。
     */
    public static void replaceGoblinWarriorBakeLayers(
            RenderLayerParent<GoblinWarriorEntity, Modeltech_goblin_warrior<GoblinWarriorEntity>> parent,
            EntityRendererProvider.Context context,
            List<RenderLayer<GoblinWarriorEntity, Modeltech_goblin_warrior<GoblinWarriorEntity>>> layers) {
        if (context == null || layers == null) {
            return;
        }
        EntityModel<GoblinWarriorEntity> handheldModel = getOrBakeEntityModel(
                context.getModelSet(),
                Modeltech_goblin_warrior_handheld.LAYER_LOCATION,
                Modeltech_goblin_warrior_handheld::new);
        for (int i = 0; i < layers.size(); i++) {
            RenderLayer<GoblinWarriorEntity, Modeltech_goblin_warrior<GoblinWarriorEntity>> layer = layers.get(i);
            if (layer == null) {
                continue;
            }
            String className = layer.getClass().getName();
            switch (className) {
                case "net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer$1" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent, GOBLIN_BUTCHERER_TEX, GoblinButchererConditionProcedure::execute, handheldModel));
                case "net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer$2" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent, GOBLIN_IRON_DAGGER_TEX, GoblinIronDaggerConditionProcedure::execute, handheldModel));
                case "net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer$3" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent, GOBLIN_STONE_DAGGER_TEX, GoblinStoneDaggerConditionProcedure::execute, handheldModel));
                case "net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer$4" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent, GOBLIN_STONE_SPEAR_TEX, GoblinStoneSpearConditionProcedure::execute, handheldModel));
                case "net.thirdlife.iterrpg.client.renderer.GoblinWarriorRenderer$5" -> layers.set(i, new CachedModelRenderLayer<>(
                        parent, GOBLIN_GOBSTEEL_AXE_TEX, GoblinGobsteelAxeConditionProcedure::execute, handheldModel));
                default -> {
                }
            }
        }
    }

    /**
     * 精准替换 StarWormSegmentRenderer 中 2 个每帧调用 bakeLayer 的体节与尾部层（$1..$2）。
     */
    public static void replaceStarWormSegmentBakeLayers(
            RenderLayerParent<StarWormSegmentEntity, Modelstar_worm_head<StarWormSegmentEntity>> parent,
            EntityRendererProvider.Context context,
            List<RenderLayer<StarWormSegmentEntity, Modelstar_worm_head<StarWormSegmentEntity>>> layers) {
        if (context == null || layers == null) {
            return;
        }
        EntityModelSet modelSet = context.getModelSet();
        for (int i = 0; i < layers.size(); i++) {
            RenderLayer<StarWormSegmentEntity, Modelstar_worm_head<StarWormSegmentEntity>> layer = layers.get(i);
            if (layer == null) {
                continue;
            }
            String className = layer.getClass().getName();
            if ("net.thirdlife.iterrpg.client.renderer.StarWormSegmentRenderer$1".equals(className)) {
                layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        STAR_WORM_TEX,
                        StarWormBodyConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modelstar_worm_body.LAYER_LOCATION, Modelstar_worm_body::new)));
            } else if ("net.thirdlife.iterrpg.client.renderer.StarWormSegmentRenderer$2".equals(className)) {
                layers.set(i, new CachedModelRenderLayer<>(
                        parent,
                        STAR_WORM_TEX,
                        StarWormTailConditionProcedure::execute,
                        getOrBakeEntityModel(modelSet, Modelstar_worm_tail.LAYER_LOCATION, Modelstar_worm_tail::new)));
            }
        }
    }

    /**
     * 精准替换 UnboundSoulRenderer 的发光层（$1），直接复用父模型渲染，零每帧 bakeLayer 与重复实例化。
     */
    public static void replaceUnboundSoulGlowLayer(
            RenderLayerParent<UnboundSoulEntity, Modelunbound_soul<UnboundSoulEntity>> parent,
            List<RenderLayer<UnboundSoulEntity, Modelunbound_soul<UnboundSoulEntity>>> layers) {
        if (layers == null) {
            return;
        }
        for (int i = 0; i < layers.size(); i++) {
            RenderLayer<UnboundSoulEntity, Modelunbound_soul<UnboundSoulEntity>> layer = layers.get(i);
            if (layer != null && "net.thirdlife.iterrpg.client.renderer.UnboundSoulRenderer$1".equals(layer.getClass().getName())) {
                layers.set(i, new UnboundSoulEyesLayer(parent));
            }
        }
    }

    // ==================== MCR-38 GeckoLib 辅助方法 ====================

    /**
     * 安全绘制矮人手炮第一人称手臂：做空指针与 PlayerRenderer 类型检查，并在绘制后完整恢复手臂与袖子姿态。
     */
    public static void renderHandcannonArmSafely(
            String boneName,
            GeoBone bone,
            PoseStack stack,
            MultiBufferSource bufferSource,
            int packedLightIn) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.getEntityRenderDispatcher() == null || bufferSource == null) {
            return;
        }
        AbstractClientPlayer player = mc.player;
        EntityRenderer<? super AbstractClientPlayer> rawRenderer = mc.getEntityRenderDispatcher().getRenderer(player);
        if (!(rawRenderer instanceof PlayerRenderer playerRenderer)) {
            return;
        }
        PlayerModel<AbstractClientPlayer> model = playerRenderer.getModel();
        if (model == null) {
            return;
        }
        boolean isLeft = "left".equals(boneName);
        boolean isRight = "right".equals(boneName);
        if (!isLeft && !isRight) {
            return;
        }

        ModelPart arm = isLeft ? model.leftArm : model.rightArm;
        ModelPart sleeve = isLeft ? model.leftSleeve : model.rightSleeve;

        float armX = arm.x;
        float armY = arm.y;
        float armZ = arm.z;
        float armXRot = arm.xRot;
        float armYRot = arm.yRot;
        float armZRot = arm.zRot;

        float sleeveX = sleeve.x;
        float sleeveY = sleeve.y;
        float sleeveZ = sleeve.z;
        float sleeveXRot = sleeve.xRot;
        float sleeveYRot = sleeve.yRot;
        float sleeveZRot = sleeve.zRot;

        float armsAlpha = player.isInvisible() ? 0.15F : 1.0F;
        stack.pushPose();
        try {
            RenderUtils.translateMatrixToBone(stack, bone);
            RenderUtils.translateToPivotPoint(stack, bone);
            RenderUtils.rotateMatrixAroundBone(stack, bone);
            RenderUtils.scaleMatrixForBone(stack, bone);
            RenderUtils.translateAwayFromPivotPoint(stack, bone);

            ResourceLocation skinLoc = player.getSkinTextureLocation();
            VertexConsumer armBuilder = bufferSource.getBuffer(RenderType.entitySolid(skinLoc));
            VertexConsumer sleeveBuilder = bufferSource.getBuffer(RenderType.entityTranslucent(skinLoc));

            stack.translate(isLeft ? -0.0625F : 0.0625F, 0.125F, 0.0F);
            AnimUtils.renderPartOverBone(arm, bone, stack, armBuilder, packedLightIn, OverlayTexture.NO_OVERLAY, armsAlpha);
            AnimUtils.renderPartOverBone(sleeve, bone, stack, sleeveBuilder, packedLightIn, OverlayTexture.NO_OVERLAY, armsAlpha);
        } finally {
            arm.setPos(armX, armY, armZ);
            arm.xRot = armXRot;
            arm.yRot = armYRot;
            arm.zRot = armZRot;

            sleeve.setPos(sleeveX, sleeveY, sleeveZ);
            sleeve.xRot = sleeveXRot;
            sleeve.yRot = sleeveYRot;
            sleeve.zRot = sleeveZRot;

            stack.popPose();
        }
    }

    /**
     * 按 GeoEntityModel 类获取静态缓存的动画资源路径。
     */
    public static ResourceLocation getCachedGeoEntityAnim(Class<?> modelClass) {
        if (modelClass == AirElementalModel.class) {
            return AIR_ELEMENTAL_ANIM;
        }
        if (modelClass == InsatiableModel.class) {
            return INSATIABLE_ANIM;
        }
        if (modelClass == VoidElementalModel.class) {
            return VOID_ELEMENTAL_ANIM;
        }
        if (modelClass == WaterElementalModel.class) {
            return WATER_ELEMENTAL_ANIM;
        }
        return null;
    }

    /**
     * 按 GeoEntityModel 类获取静态缓存的模型资源路径。
     */
    public static ResourceLocation getCachedGeoEntityModel(Class<?> modelClass) {
        if (modelClass == AirElementalModel.class) {
            return AIR_ELEMENTAL_MODEL;
        }
        if (modelClass == InsatiableModel.class) {
            return INSATIABLE_MODEL;
        }
        if (modelClass == VoidElementalModel.class) {
            return VOID_ELEMENTAL_MODEL;
        }
        if (modelClass == WaterElementalModel.class) {
            return WATER_ELEMENTAL_MODEL;
        }
        return null;
    }

    /**
     * 按 GeoEntity 实例的纹理名缓存并返回纹理 ResourceLocation，防止非法字符串抛异常与每帧重复分配。
     */
    public static ResourceLocation getCachedGeoEntityTexture(GeoAnimatable animatable, Class<?> modelClass) {
        String textureName = null;
        String fallbackName = "air_elemental";
        if (animatable instanceof AirElementalEntity entity) {
            textureName = entity.getTexture();
            fallbackName = "air_elemental";
        } else if (animatable instanceof InsatiableEntity entity) {
            textureName = entity.getTexture();
            fallbackName = "insatiable";
        } else if (animatable instanceof VoidElementalEntity entity) {
            textureName = entity.getTexture();
            fallbackName = "void_elemental";
        } else if (animatable instanceof WaterElementalEntity entity) {
            textureName = entity.getTexture();
            fallbackName = "water_elemental";
        } else if (modelClass == InsatiableModel.class) {
            fallbackName = "insatiable";
        } else if (modelClass == VoidElementalModel.class) {
            fallbackName = "void_elemental";
        } else if (modelClass == WaterElementalModel.class) {
            fallbackName = "water_elemental";
        }

        String key = (textureName == null || textureName.isEmpty()) ? fallbackName : textureName;
        ResourceLocation cached = GEO_ENTITY_TEXTURE_CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        ResourceLocation parsed = ResourceLocation.tryParse("iter_rpg:textures/entities/" + key + ".png");
        if (parsed == null) {
            parsed = new ResourceLocation("iter_rpg", "textures/entities/" + fallbackName + ".png");
        }
        GEO_ENTITY_TEXTURE_CACHE.putIfAbsent(key, parsed);
        return parsed;
    }

    /**
     * 获取 44 个高频 MobRenderer 的静态缓存纹理路径。
     */
    public static ResourceLocation getCachedMobRendererTexture(Class<?> rendererClass) {
        return MOB_RENDERER_TEXTURES.get(rendererClass);
    }

    // ==================== MCR-39 法术卷轴名解析 ====================

    /**
     * 解析法术卷轴对应的本地化名称（覆盖原版全部 20 种卷轴，去除重复分支）。
     */
    public static String resolveSpellScrollName(ItemStack spell) {
        if (spell == null || spell.isEmpty()) {
            return "";
        }
        Item item = spell.getItem();
        if (item == IterRpgModItems.SPELL_ETHERBOLT.get()) {
            return Component.translatable("iterpg.spell.etherbolt").getString();
        }
        if (item == IterRpgModItems.SPELL_LESSER_HEAL.get()) {
            return Component.translatable("iterpg.spell.lesser_heal").getString();
        }
        if (item == IterRpgModItems.SPELL_IGNITE.get()) {
            return Component.translatable("iterpg.spell.ignite").getString();
        }
        if (item == IterRpgModItems.SPELL_GUST.get()) {
            return Component.translatable("iterpg.spell.gust").getString();
        }
        if (item == IterRpgModItems.SPELL_SPLASHES.get()) {
            return Component.translatable("iterpg.spell.splashes").getString();
        }
        if (item == IterRpgModItems.SPELL_CULTIVATE.get()) {
            return Component.translatable("iterpg.spell.cultivate").getString();
        }
        if (item == IterRpgModItems.SPELL_EMBERS.get()) {
            return Component.translatable("iterpg.spell.embers").getString();
        }
        if (item == IterRpgModItems.SPELL_ETHERBLAST.get()) {
            return Component.translatable("iterpg.spell.etherblast").getString();
        }
        if (item == IterRpgModItems.SPELL_SCRIBBLES.get()) {
            return Component.translatable("iterpg.spell.scribbles").getString();
        }
        if (item == IterRpgModItems.SPELL_DROPLETS.get()) {
            return Component.translatable("iterpg.spell.droplets").getString();
        }
        if (item == IterRpgModItems.SPELL_ZAP.get()) {
            return Component.translatable("iterpg.spell.zap").getString();
        }
        if (item == IterRpgModItems.SPELL_POISON_GAS.get()) {
            return Component.translatable("iterpg.spell.poison_gas").getString();
        }
        if (item == IterRpgModItems.SPELL_FLAMEBOLT.get()) {
            return Component.translatable("iterpg.spell.flamebolt").getString();
        }
        if (item == IterRpgModItems.SPELL_FROST_SPIKE.get()) {
            return Component.translatable("iterpg.spell.frost_spike").getString();
        }
        if (item == IterRpgModItems.SPELL_RECALL.get()) {
            return Component.translatable("iterpg.spell.recall").getString();
        }
        if (item == IterRpgModItems.SPELL_MEND.get()) {
            return Component.translatable("iterpg.spell.mend").getString();
        }
        if (item == IterRpgModItems.SPELL_SEEKING_CHARGE.get()) {
            return Component.translatable("iterpg.spell.seeking_charge").getString();
        }
        if (item == IterRpgModItems.SPELL_WINDSTRIKE.get()) {
            return Component.translatable("iterpg.spell.windstrike").getString();
        }
        if (item == IterRpgModItems.SPELL_LEAP.get()) {
            return Component.translatable("iterpg.spell.leap").getString();
        }
        if (item == IterRpgModItems.SPELL_STRIKE.get()) {
            return Component.translatable("iterpg.spell.strike").getString();
        }
        return "";
    }

    // ==================== MCR-50 MobPlacer 预览实体缓存与安全坐标格式化 ====================

    /**
     * 按 (Level, select) 缓存 MobPlacer 预览生物，只读访问主手 NBT，永不污染 ItemStack.EMPTY。
     */
    public static Entity getCachedMobPlacerPreview(LevelAccessor world, Entity entity) {
        if (entity == null || !(world instanceof Level level)) {
            return null;
        }
        ItemStack mainHand = entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
        double selectDouble = IterBugFixHelper.getTagDouble(mainHand, "select", 0.0);
        int select = (int) selectDouble;
        if (selectDouble != (double) select) {
            return null;
        }
        synchronized (MOB_PLACER_PREVIEW_CACHE) {
            if (cachedPreviewLevel.get() != level) {
                MOB_PLACER_PREVIEW_CACHE.clear();
                cachedPreviewLevel = new WeakReference<>(level);
            }
            if (MOB_PLACER_PREVIEW_CACHE.containsKey(select)) {
                return MOB_PLACER_PREVIEW_CACHE.get(select);
            }
            LivingEntity created = createMobPlacerPreviewEntity(level, select);
            if (created != null) {
                MOB_PLACER_PREVIEW_CACHE.put(select, created);
            }
            return created;
        }
    }

    /**
     * 关闭 MobPlacer 界面时清空预览实体缓存，释放 ClientLevel 引用。
     */
    public static void clearMobPlacerPreviewCache() {
        synchronized (MOB_PLACER_PREVIEW_CACHE) {
            MOB_PLACER_PREVIEW_CACHE.clear();
            cachedPreviewLevel = new WeakReference<>(null);
        }
    }

    private static LivingEntity createMobPlacerPreviewEntity(Level level, int select) {
        return switch (select) {
            case 0 -> new GoblinEntity(IterRpgModEntities.GOBLIN.get(), level);
            case 1, -2 -> new GoblinWarriorEntity(IterRpgModEntities.GOBLIN_WARRIOR.get(), level);
            case 2 -> new HobgoblinEntity(IterRpgModEntities.HOBGOBLIN.get(), level);
            case 3, -1 -> new GrieverEntity(IterRpgModEntities.GRIEVER.get(), level);
            case 4 -> new MournstoneEntity(IterRpgModEntities.MOURNSTONE.get(), level);
            case 5 -> new WeeperEntity(IterRpgModEntities.WEEPER.get(), level);
            case -3 -> new SpiderlingEntity(IterRpgModEntities.SPIDERLING.get(), level);
            case -4 -> new Zombie(EntityType.ZOMBIE, level);
            case -5 -> new EarthElementalEntity(IterRpgModEntities.EARTH_ELEMENTAL.get(), level);
            case -6 -> new WaterElementalEntity(IterRpgModEntities.WATER_ELEMENTAL.get(), level);
            case -7 -> new AirElementalEntity(IterRpgModEntities.AIR_ELEMENTAL.get(), level);
            case -8 -> new FireElementalEntity(IterRpgModEntities.FIRE_ELEMENTAL.get(), level);
            case -9 -> new VoidElementalEntity(IterRpgModEntities.VOID_ELEMENTAL.get(), level);
            case -10 -> new PrismaulerEntity(IterRpgModEntities.PRISMAULER.get(), level);
            default -> null;
        };
    }

    /**
     * 安全格式化 MobPlacer 坐标文本：只读 NBT 避免污染 ItemStack.EMPTY，并补全坐标间空格。
     */
    public static String formatMobPlacerCoordinates(Entity entity) {
        if (entity == null) {
            return "";
        }
        ItemStack mainHand = entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY;
        double x = IterBugFixHelper.getTagDouble(mainHand, "xcord", 0.0);
        double y = IterBugFixHelper.getTagDouble(mainHand, "ycord", 0.0);
        double z = IterBugFixHelper.getTagDouble(mainHand, "zcord", 0.0);
        return "x: " + x + " y: " + y + " z: " + z;
    }

    // ==================== 13 个 GUI Screen 静态 guistate 清理 ====================

    /**
     * 清理指定 Screen 对应的静态 Menu.guistate，消除切换世界后的 ClientLevel 与 Screen 内存泄漏。
     */
    public static void clearGuiStateForScreen(Screen screen) {
        if (screen instanceof ArcanistTableGuiScreen) {
            ArcanistTableGuiMenu.guistate.clear();
        } else if (screen instanceof CoinPouchGuiScreen) {
            CoinPouchGuiMenu.guistate.clear();
        } else if (screen instanceof ElementalArmorModeSwitchGuiScreen) {
            ElementalArmorModeSwitchGuiMenu.guistate.clear();
        } else if (screen instanceof ElementalControllerGuiScreen) {
            ElementalControllerGuiMenu.guistate.clear();
        } else if (screen instanceof GnawerGuiScreen) {
            GnawerGuiMenu.guistate.clear();
        } else if (screen instanceof GrimLockerGuiScreen) {
            GrimLockerGuiMenu.guistate.clear();
        } else if (screen instanceof MobPlacerGUIScreen) {
            MobPlacerGUIMenu.guistate.clear();
            clearMobPlacerPreviewCache();
        } else if (screen instanceof NetherBundleGuiScreen) {
            NetherBundleGuiMenu.guistate.clear();
        } else if (screen instanceof NetherChestGuiScreen) {
            NetherChestGuiMenu.guistate.clear();
        } else if (screen instanceof SkillIdolGuiScreen) {
            SkillIdolGuiMenu.guistate.clear();
        } else if (screen instanceof SpellbookGuiScreen) {
            SpellbookGuiMenu.guistate.clear();
        } else if (screen instanceof TradingScreenScreen) {
            TradingScreenMenu.guistate.clear();
        } else if (screen instanceof VoidMawGuiScreen) {
            VoidMawGuiMenu.guistate.clear();
        }
    }

    // ==================== 按键安全包装工厂与无污染跳跃速度预测 ====================

    /**
     * 创建带玩家/界面/连接空安全检查且不在客户端重复执行服务端状态的按键映射。
     */
    public static KeyMapping createSafeKeyMapping(String name, int keyCode, String category, int actionId) {
        return new SafeIterKeyMapping(name, keyCode, category, actionId);
    }

    /**
     * 仅做只读检查的客户端本地跳跃速度预测，不修改 NBT、Capability 或全局队列，保障空中二段跳手感且无状态错乱。
     */
    private static void predictSafeSkyJumpVelocity(Player player) {
        if (player == null || player.onGround()) {
            return;
        }
        ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (feet.getItem() == IterRpgModItems.ELEMENTAL_ARMOR_BOOTS.get()
                && legs.getItem() == IterRpgModItems.ELEMENTAL_ARMOR_LEGGINGS.get()
                && chest.getItem() == IterRpgModItems.ELEMENTAL_ARMOR_CHESTPLATE.get()
                && head.getItem() == IterRpgModItems.ELEMENTAL_ARMOR_HELMET.get()
                && IterBugFixHelper.getTagDouble(feet, "element", 0.0) == 2.0
                && IterBugFixHelper.getTagDouble(legs, "element", 0.0) == 2.0
                && IterBugFixHelper.getTagDouble(chest, "element", 0.0) == 2.0
                && IterBugFixHelper.getTagDouble(head, "element", 0.0) == 2.0
                && IterBugFixHelper.getTagDouble(chest, "cooldown", 0.0) < 2.0) {
            Vec3 look = player.getLookAngle();
            player.setDeltaMovement(new Vec3(look.x / 4.0, 0.5, look.z / 4.0));
        }
        if (CuriosApi.getCuriosHelper().findEquippedCurio(IterRpgModItems.FESTERING_WINGS.get(), player).isPresent()
                && IterBugFixHelper.getPlayerVarsOrDefault(player).flaps_left > 0.0) {
            Vec3 motion = player.getDeltaMovement();
            player.setDeltaMovement(new Vec3(motion.x(), 0.5, motion.z()));
        }
    }

    // ==================== 静态嵌套辅助类（避免放入 @Mixin 类） ====================

    /**
     * 使用预烘焙缓存模型的通用条件渲染层，消除每帧 bakeLayer 与 new Model 堆分配。
     */
    private static final class CachedModelRenderLayer<E extends LivingEntity, P extends EntityModel<E>> extends RenderLayer<E, P> {
        private final ResourceLocation texture;
        private final Predicate<Entity> condition;
        private final EntityModel<E> cachedModel;

        private CachedModelRenderLayer(
                RenderLayerParent<E, P> parent,
                ResourceLocation texture,
                Predicate<Entity> condition,
                EntityModel<E> cachedModel) {
            super(parent);
            this.texture = texture;
            this.condition = condition;
            this.cachedModel = cachedModel;
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource bufferSource,
                int packedLight,
                E entity,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch) {
            if (!this.condition.test(entity)) {
                return;
            }
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture));
            this.getParentModel().copyPropertiesTo(this.cachedModel);
            this.cachedModel.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
            this.cachedModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            this.cachedModel.renderToBuffer(
                    poseStack,
                    vertexConsumer,
                    packedLight,
                    LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F);
        }
    }

    /**
     * UnboundSoul 复用父模型的发光层，零 bakeLayer、零重复模型分配。
     */
    private static final class UnboundSoulEyesLayer extends RenderLayer<UnboundSoulEntity, Modelunbound_soul<UnboundSoulEntity>> {
        private UnboundSoulEyesLayer(RenderLayerParent<UnboundSoulEntity, Modelunbound_soul<UnboundSoulEntity>> parent) {
            super(parent);
        }

        @Override
        public void render(
                PoseStack poseStack,
                MultiBufferSource bufferSource,
                int packedLight,
                UnboundSoulEntity entity,
                float limbSwing,
                float limbSwingAmount,
                float partialTicks,
                float ageInTicks,
                float netHeadYaw,
                float headPitch) {
            VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.eyes(UNBOUND_SOUL_TEX));
            this.getParentModel().renderToBuffer(
                    poseStack,
                    vertexConsumer,
                    packedLight,
                    LivingEntityRenderer.getOverlayCoords(entity, 0.0F),
                    1.0F,
                    1.0F,
                    1.0F,
                    1.0F);
        }
    }

    /**
     * 安全按键映射：校验玩家、当前无弹窗且已建立网络连接后才向服务端发包，避免客户端本地重复执行引发状态错乱。
     */
    private static final class SafeIterKeyMapping extends KeyMapping {
        private final int actionId;
        private boolean isDownOld = false;

        private SafeIterKeyMapping(String name, int keyCode, String category, int actionId) {
            super(name, keyCode, category);
            this.actionId = actionId;
        }

        @Override
        public void setDown(boolean isDown) {
            super.setDown(isDown);
            boolean pressed = !this.isDownOld && isDown;
            this.isDownOld = isDown;
            if (!pressed) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.player == null || mc.getConnection() == null) {
                return;
            }
            if (IterBugFixConfig.isClientHudAndGuiFixesEnabled()) {
                if (mc.screen != null) {
                    return;
                }
                switch (this.actionId) {
                    case 0 -> IterRpgMod.PACKET_HANDLER.sendToServer(new SetBonusToggleKeyMessage(0, 0));
                    case 1 -> IterRpgMod.PACKET_HANDLER.sendToServer(new SpellScrollFMessage(0, 0));
                    case 2 -> IterRpgMod.PACKET_HANDLER.sendToServer(new SpellScrollBMessage(0, 0));
                    case 3 -> {
                        IterRpgMod.PACKET_HANDLER.sendToServer(new JumpKeybindMessage(0, 0));
                        predictSafeSkyJumpVelocity(mc.player);
                    }
                    default -> {
                    }
                }
            } else {
                switch (this.actionId) {
                    case 0 -> {
                        IterRpgMod.PACKET_HANDLER.sendToServer(new SetBonusToggleKeyMessage(0, 0));
                        SetBonusToggleKeyMessage.pressAction(mc.player, 0, 0);
                    }
                    case 1 -> {
                        IterRpgMod.PACKET_HANDLER.sendToServer(new SpellScrollFMessage(0, 0));
                        SpellScrollFMessage.pressAction(mc.player, 0, 0);
                    }
                    case 2 -> {
                        IterRpgMod.PACKET_HANDLER.sendToServer(new SpellScrollBMessage(0, 0));
                        SpellScrollBMessage.pressAction(mc.player, 0, 0);
                    }
                    case 3 -> {
                        IterRpgMod.PACKET_HANDLER.sendToServer(new JumpKeybindMessage(0, 0));
                        JumpKeybindMessage.pressAction(mc.player, 0, 0);
                    }
                    default -> {
                    }
                }
            }
        }
    }
}
