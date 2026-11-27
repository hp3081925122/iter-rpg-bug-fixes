package com.hp.iterrpgbugfix.helper;

import com.hp.iterrpgbugfix.IterRpgBugFixMod;
import com.mojang.util.UUIDTypeAdapter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import net.thirdlife.iterrpg.TradefilesInitialize;
import net.thirdlife.iterrpg.entity.DwarfEntity;
import net.thirdlife.iterrpg.network.IterRpgModVariables;
import net.thirdlife.iterrpg.world.inventory.TradingScreenMenu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 矮人交易池初始化、内存缓存、权重抽取与服务端交易事务辅助类。
 */
public final class IterTradeHelper {
    private static final String TRADE_DIR = "iter_rpg/trade_pools";
    private static final List<String> TRADE_FILES = List.of(
            "dwarf_trade_blacksmith.txt",
            "dwarf_trade_miner.txt",
            "dwarf_trade_cook.txt",
            "dwarf_trade_mason.txt"
    );
    private static final String BROKEN_MELON_ID = "minecraft:glistening_melon";
    private static final String FIXED_MELON_ID = "minecraft:glistering_melon_slice";
    private static final double MAX_TRADE_DISTANCE_SQR = 64.0;

    private static final Map<String, CachedTradePool> POOL_CACHE = new ConcurrentHashMap<>();

    static {
        IterBugFixHelper.clearCachesCallback = POOL_CACHE::clear;
    }

    private IterTradeHelper() {
    }

    /**
     * 安全初始化配置目录下的矮人交易池文本文件：
     * 去重文件名、使用 try-with-resources、规范日志占位符并修复厨师交易池中错误物品 ID。
     */
    public static void initializeTradeFiles() {
        Path configTradeDir = FMLPaths.CONFIGDIR.get().resolve(TRADE_DIR);
        try {
            if (!Files.exists(configTradeDir)) {
                Files.createDirectories(configTradeDir);
                IterRpgBugFixMod.LOGGER.info("Created Iter RPG trade directory: {}", configTradeDir);
            }
            for (String fileName : TRADE_FILES) {
                Path targetFile = configTradeDir.resolve(fileName);
                if (!Files.exists(targetFile)) {
                    String resourcePath = "/assets/iter_rpg/trade_pools/" + fileName;
                    try (InputStream source = TradefilesInitialize.class.getResourceAsStream(resourcePath)) {
                        if (source != null) {
                            byte[] bytes = source.readAllBytes();
                            if ("dwarf_trade_cook.txt".equals(fileName)) {
                                String content = new String(bytes, StandardCharsets.UTF_8)
                                        .replace(BROKEN_MELON_ID, FIXED_MELON_ID);
                                Files.writeString(targetFile, content, StandardCharsets.UTF_8);
                            } else {
                                Files.write(targetFile, bytes);
                            }
                            IterRpgBugFixMod.LOGGER.info("Copied Iter RPG trade file: {}", fileName);
                        } else {
                            IterRpgBugFixMod.LOGGER.error("Missing Iter RPG trade pool resource: {}", resourcePath);
                        }
                    }
                } else if ("dwarf_trade_cook.txt".equals(fileName)) {
                    // 兼容已有配置文件，自动修补残留的 minecraft:glistening_melon 错名
                    String existing = Files.readString(targetFile, StandardCharsets.UTF_8);
                    if (existing.contains(BROKEN_MELON_ID)) {
                        Files.writeString(targetFile, existing.replace(BROKEN_MELON_ID, FIXED_MELON_ID), StandardCharsets.UTF_8);
                        IterRpgBugFixMod.LOGGER.info("Patched broken item ID in existing dwarf_trade_cook.txt");
                    }
                }
            }
        } catch (IOException e) {
            IterRpgBugFixMod.LOGGER.error("Error initializing Iter RPG trade files", e);
        }
    }

    /**
     * 规范化交易物品 ID，修复厨师交易池旧错名。
     */
    public static String normalizeTradeItemId(String rawId) {
        if (rawId == null) {
            return "";
        }
        String lower = rawId.trim().toLowerCase(Locale.ENGLISH);
        if (BROKEN_MELON_ID.equals(lower)) {
            return FIXED_MELON_ID;
        }
        return lower;
    }

    /**
     * 服务端为矮人分配随机交易列表：内存缓存避免主线程双次读盘，
     * 修复权重抽取 Off-By-One、weight<1 崩服、substring 越界、空气商品与矮人战士误读盘。
     */
    public static void assignDwarfTrades(Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        int profId = 0;
        if (entity instanceof DwarfEntity dwarf) {
            profId = dwarf.getEntityData().get(DwarfEntity.DATA_profession);
        }
        // 跳过矮人战士（profession == 2），其不可交易
        if (profId == 2) {
            return;
        }
        String profession;
        if (profId == 1) {
            profession = "miner";
        } else if (profId == 3) {
            profession = "blacksmith";
        } else if (profId == 4) {
            profession = "mason";
        } else if (profId == 5) {
            profession = "cook";
        } else {
            profession = "miner";
        }

        Map<Integer, SlotPool> pools = getOrLoadPool(profession);
        if (pools.isEmpty()) {
            return;
        }

        RandomSource random = entity.level().getRandom();
        CompoundTag data = entity.getPersistentData();
        for (Map.Entry<Integer, SlotPool> entry : pools.entrySet()) {
            int slotNum = entry.getKey();
            SlotPool slotPool = entry.getValue();
            if (slotPool == null || slotPool.totalWeight < 1 || slotPool.entries.isEmpty()) {
                continue;
            }
            int roll = Mth.nextInt(random, 1, slotPool.totalWeight);
            TradeEntry chosen = null;
            for (TradeEntry candidate : slotPool.entries) {
                roll -= candidate.weight;
                if (roll <= 0) {
                    chosen = candidate;
                    break;
                }
            }
            if (chosen == null) {
                chosen = slotPool.entries.get(slotPool.entries.size() - 1);
            }
            double finalPrice = Math.max(1.0, Math.ceil(chosen.price * Mth.nextDouble(random, 0.8, 1.4)));
            double finalAmount = Math.max(1.0, Math.ceil(chosen.amount * Mth.nextDouble(random, 0.5, 1.5)));
            data.putDouble("price" + slotNum, finalPrice);
            data.putString("trade" + slotNum, chosen.itemId);
            data.putDouble("limit" + slotNum, (double) Math.round(finalAmount));
        }
    }

    private static Map<Integer, SlotPool> getOrLoadPool(String profession) {
        Path file = FMLPaths.CONFIGDIR.get().resolve(TRADE_DIR).resolve("dwarf_trade_" + profession + ".txt");
        if (!Files.exists(file)) {
            return Collections.emptyMap();
        }
        long lastModified = 0L;
        try {
            lastModified = Files.getLastModifiedTime(file).toMillis();
        } catch (IOException ignored) {
        }
        CachedTradePool cached = POOL_CACHE.get(profession);
        if (cached != null && cached.lastModified == lastModified) {
            return cached.slots;
        }
        Map<Integer, SlotPool> parsed = parseTradeFile(file);
        POOL_CACHE.put(profession, new CachedTradePool(lastModified, parsed));
        return parsed;
    }

    private static Map<Integer, SlotPool> parseTradeFile(Path file) {
        Map<Integer, List<TradeEntry>> grouped = new HashMap<>();
        int currentSlot = 0;
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (trimmed.startsWith("-")) {
                    currentSlot = (int) Math.round(parseDoubleSafe(trimmed.substring(1)));
                } else if (trimmed.startsWith("[") && currentSlot >= 1 && currentSlot <= 6) {
                    String rawId = extractToken(trimmed, "*id\"", "\"id*");
                    String rawPrice = extractToken(trimmed, "*pr\"", "\"pr*");
                    String rawAmount = extractToken(trimmed, "*am\"", "\"am*");
                    String rawWeight = extractToken(trimmed, "*wg\"", "\"wg*");
                    if (rawId == null || rawPrice == null || rawAmount == null || rawWeight == null) {
                        continue;
                    }
                    int weight = (int) Math.round(parseDoubleSafe(rawWeight));
                    if (weight < 1) {
                        continue;
                    }
                    String normalizedId = normalizeTradeItemId(rawId);
                    ResourceLocation rl = ResourceLocation.tryParse(normalizedId);
                    if (rl == null) {
                        continue;
                    }
                    Item item = ForgeRegistries.ITEMS.getValue(rl);
                    if (item == null || item == Items.AIR) {
                        continue;
                    }
                    ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
                    if (key == null) {
                        continue;
                    }
                    double price = Math.max(0.0, parseDoubleSafe(rawPrice));
                    double amount = Math.max(1.0, parseDoubleSafe(rawAmount));
                    grouped.computeIfAbsent(currentSlot, k -> new ArrayList<>())
                            .add(new TradeEntry(key.toString(), price, amount, weight));
                }
            }
        } catch (IOException e) {
            IterRpgBugFixMod.LOGGER.error("Error reading Iter RPG trade file: {}", file, e);
            return Collections.emptyMap();
        }

        Map<Integer, SlotPool> result = new HashMap<>();
        for (Map.Entry<Integer, List<TradeEntry>> entry : grouped.entrySet()) {
            int total = 0;
            for (TradeEntry t : entry.getValue()) {
                total += t.weight;
            }
            if (total >= 1) {
                result.put(entry.getKey(), new SlotPool(Collections.unmodifiableList(entry.getValue()), total));
            }
        }
        return Collections.unmodifiableMap(result);
    }

    private static String extractToken(String line, String startMarker, String endMarker) {
        int start = line.indexOf(startMarker);
        if (start < 0) {
            return null;
        }
        int contentStart = start + startMarker.length();
        int end = line.indexOf(endMarker, contentStart);
        if (end < contentStart) {
            return null;
        }
        return line.substring(contentStart, end);
    }

    private static double parseDoubleSafe(String s) {
        if (s == null) {
            return 0.0;
        }
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException ignored) {
            return 0.0;
        }
    }

    /**
     * 安全解析玩家正在交易的矮人实体（仅服务端有效）。
     */
    public static LivingEntity findTradingDwarf(LevelAccessor world, Player player) {
        if (!(world instanceof ServerLevel serverLevel) || player == null) {
            return null;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(player);
        String uuidStr = vars.CurrentlyTrading;
        if (uuidStr == null || uuidStr.isEmpty() || "\"\"".equals(uuidStr)) {
            return null;
        }
        UUID uuid;
        try {
            uuid = UUIDTypeAdapter.fromString(uuidStr);
        } catch (Exception ignored) {
            try {
                uuid = UUID.fromString(uuidStr);
            } catch (Exception ignored2) {
                return null;
            }
        }
        Entity target = serverLevel.getEntity(uuid);
        if (target instanceof LivingEntity living && living.isAlive() && !living.isRemoved()) {
            return living;
        }
        return null;
    }

    /**
     * 校验交易界面是否仍然有效：矮人存活且距玩家不超过 8 格。
     */
    public static boolean isTradingMenuValid(Level world, Player player) {
        if (player == null || !player.isAlive()) {
            return false;
        }
        if (world == null || world.isClientSide()) {
            return true;
        }
        LivingEntity dwarf = findTradingDwarf(world, player);
        return dwarf != null && dwarf.level() == player.level() && player.distanceToSqr(dwarf) <= MAX_TRADE_DISTANCE_SQR;
    }

    /**
     * 获取价格槽位条件（返回 true 表示不可购买，与原版 !TradePriceNCondition 语义一致）：
     * 修正严格大于为大于等于，并在服务端额外校验矮人存活、距离与限购数量。
     */
    public static boolean cannotBuyTradeSlot(Entity entity, int slotNum) {
        if (!(entity instanceof Player player) || slotNum < 1 || slotNum > 5) {
            return true;
        }
        IterRpgModVariables.PlayerVariables vars = IterBugFixHelper.getPlayerVarsOrDefault(player);
        if (player.level() instanceof ServerLevel serverLevel) {
            LivingEntity dwarf = findTradingDwarf(serverLevel, player);
            if (dwarf == null || dwarf.level() != player.level() || player.distanceToSqr(dwarf) > MAX_TRADE_DISTANCE_SQR) {
                return true;
            }
            CompoundTag nbt = dwarf.getPersistentData();
            double limit = nbt.getDouble("limit" + slotNum);
            if (limit < 1.0) {
                return true;
            }
            double price = Math.max(0.0, nbt.getDouble("price" + slotNum));
            return !(vars.PlayerCoinAmount >= price);
        }
        double clientPrice = getClientPrice(vars, slotNum);
        if (player.containerMenu instanceof TradingScreenMenu menu) {
            Slot slot = menu.get().get(slotNum - 1);
            if (slot == null || !slot.hasItem()) {
                return true;
            }
        }
        return !(vars.PlayerCoinAmount >= clientPrice);
    }

    /**
     * 服务端原子执行单次矮人商品购买扣金币与扣限购库存。
     */
    public static void executeServerTradeTake(LevelAccessor world, Entity entity, int slotNum) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof ServerPlayer sp) || slotNum < 1 || slotNum > 5) {
            return;
        }
        if (!(sp.containerMenu instanceof TradingScreenMenu)) {
            return;
        }
        LivingEntity dwarf = findTradingDwarf(serverLevel, sp);
        if (dwarf == null || dwarf.level() != sp.level() || sp.distanceToSqr(dwarf) > MAX_TRADE_DISTANCE_SQR) {
            return;
        }
        CompoundTag nbt = dwarf.getPersistentData();
        String limitKey = "limit" + slotNum;
        String priceKey = "price" + slotNum;
        double limit = nbt.getDouble(limitKey);
        double price = Math.max(0.0, nbt.getDouble(priceKey));
        if (limit < 1.0) {
            return;
        }
        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            if (vars.PlayerCoinAmount < price) {
                return;
            }
            vars.PlayerCoinAmount = Math.max(0.0, vars.PlayerCoinAmount - price);
            double newLimit = Math.max(0.0, limit - 1.0);
            nbt.putDouble(limitKey, newLimit);
            if (newLimit < 1.0) {
                setClientPrice(vars, slotNum, 0.0);
            } else {
                setClientPrice(vars, slotNum, price);
            }
            vars.syncPlayerVariables(sp);
        });
    }

    /**
     * 仅服务端执行的交易槽位脏检查同步：彻底消除每 tick 5 连发包与 5 连 broadcastChanges 风暴。
     */
    public static void syncTradeMenuSlots(LevelAccessor world, Entity entity) {
        if (!(world instanceof ServerLevel serverLevel) || !(entity instanceof ServerPlayer sp)) {
            return;
        }
        if (!(sp.containerMenu instanceof TradingScreenMenu menu)) {
            return;
        }
        Map<Integer, Slot> slots = menu.get();
        if (slots == null) {
            return;
        }
        LivingEntity dwarf = findTradingDwarf(serverLevel, sp);
        if (dwarf == null || dwarf.level() != sp.level() || sp.distanceToSqr(dwarf) > MAX_TRADE_DISTANCE_SQR) {
            boolean cleared = false;
            for (int i = 0; i < 5; i++) {
                Slot slot = slots.get(i);
                if (slot != null && !slot.getItem().isEmpty()) {
                    slot.set(ItemStack.EMPTY);
                    cleared = true;
                }
            }
            if (cleared) {
                menu.broadcastChanges();
            }
            return;
        }

        CompoundTag nbt = dwarf.getPersistentData();
        final boolean[] slotsDirty = {false};
        final boolean[] varsDirty = {false};

        sp.getCapability(IterRpgModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            for (int slotNum = 1; slotNum <= 5; slotNum++) {
                Slot slot = slots.get(slotNum - 1);
                if (slot == null) {
                    continue;
                }
                double limit = nbt.getDouble("limit" + slotNum);
                ItemStack expected = ItemStack.EMPTY;
                double expectedPrice = 0.0;

                if (limit >= 1.0) {
                    String rawTrade = normalizeTradeItemId(nbt.getString("trade" + slotNum));
                    ResourceLocation rl = ResourceLocation.tryParse(rawTrade);
                    Item item = rl != null ? ForgeRegistries.ITEMS.getValue(rl) : null;
                    if (item != null && item != Items.AIR) {
                        expected = new ItemStack(item, 1);
                        expectedPrice = Math.max(0.0, nbt.getDouble("price" + slotNum));
                    }
                }

                ItemStack current = slot.getItem();
                boolean stackDiff = current.isEmpty() != expected.isEmpty()
                        || (!expected.isEmpty() && (!ItemStack.isSameItemSameTags(current, expected) || current.getCount() != expected.getCount()));
                if (stackDiff) {
                    slot.set(expected);
                    slotsDirty[0] = true;
                }

                if (Double.compare(getClientPrice(vars, slotNum), expectedPrice) != 0) {
                    setClientPrice(vars, slotNum, expectedPrice);
                    varsDirty[0] = true;
                }
            }

            if (varsDirty[0]) {
                vars.syncPlayerVariables(sp);
            }
        });

        if (slotsDirty[0]) {
            menu.broadcastChanges();
        }
    }

    private static double getClientPrice(IterRpgModVariables.PlayerVariables vars, int slotNum) {
        return switch (slotNum) {
            case 1 -> vars.price1;
            case 2 -> vars.price2;
            case 3 -> vars.price3;
            case 4 -> vars.price4;
            case 5 -> vars.price5;
            default -> 0.0;
        };
    }

    private static void setClientPrice(IterRpgModVariables.PlayerVariables vars, int slotNum, double value) {
        switch (slotNum) {
            case 1 -> vars.price1 = value;
            case 2 -> vars.price2 = value;
            case 3 -> vars.price3 = value;
            case 4 -> vars.price4 = value;
            case 5 -> vars.price5 = value;
            default -> {
            }
        }
    }

    private static final class TradeEntry {
        final String itemId;
        final double price;
        final double amount;
        final int weight;

        TradeEntry(String itemId, double price, double amount, int weight) {
            this.itemId = itemId;
            this.price = price;
            this.amount = amount;
            this.weight = weight;
        }
    }

    private static final class SlotPool {
        final List<TradeEntry> entries;
        final int totalWeight;

        SlotPool(List<TradeEntry> entries, int totalWeight) {
            this.entries = entries;
            this.totalWeight = totalWeight;
        }
    }

    private static final class CachedTradePool {
        final long lastModified;
        final Map<Integer, SlotPool> slots;

        CachedTradePool(long lastModified, Map<Integer, SlotPool> slots) {
            this.lastModified = lastModified;
            this.slots = slots;
        }
    }
}
