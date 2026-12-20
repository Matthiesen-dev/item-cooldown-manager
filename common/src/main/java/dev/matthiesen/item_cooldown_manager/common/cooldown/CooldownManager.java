package dev.matthiesen.item_cooldown_manager.common.cooldown;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.lp.MetaSource;
import dev.matthiesen.matthiesen_core.common.utility.item.ItemDecoder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {
    public static final CooldownManager INSTANCE = new CooldownManager();

    private final Map<ResourceLocation, Integer> cooldowns = new ConcurrentHashMap<>();
    private MetaSource metaSource;

    private CooldownManager() {}

    public void initialize() {
        metaSource = ItemCooldownManagerCommon.INSTANCE.luckPerms();
        reload();
    }

    public void test() {
        Item diamondSwordItem = ItemDecoder.stringToItem("minecraft:diamond_sword[minecraft:damage=5,minecraft:unbreakable={}]");
    }

    public void reload() {
        cooldowns.clear();

        for (String line : ItemCooldownManagerConfig.COMMON_CONFIG.itemCooldowns.get()) {
            if (line == null || line.isBlank()) continue;

            int equalsIndex = line.indexOf('=');
            if (equalsIndex < 0 || equalsIndex == line.length() - 1) {
                ItemCooldownManagerCommon.INSTANCE.createWarnLog("Skipping invalid cooldown entry '" + line + "'. Expected format namespace:item=seconds.");
                continue;
            }

            ResourceLocation itemId = normalizeItem(line.substring(0, equalsIndex));
            if (itemId == null || !BuiltInRegistries.ITEM.containsKey(itemId)) {
                ItemCooldownManagerCommon.INSTANCE.createWarnLog("Skipping cooldown with unknown item id '" + line.substring(0, equalsIndex) + "'.");
                continue;
            }

            Integer seconds = parseSeconds(line.substring(equalsIndex + 1));
            if (seconds == null) {
                ItemCooldownManagerCommon.INSTANCE.createWarnLog("Skipping cooldown with invalid seconds value '" + line + "'.");
                continue;
            }

            cooldowns.put(itemId, seconds);
        }
    }

    public Integer getCooldown(ResourceLocation itemId) {
        return cooldowns.get(itemId);
    }

    public int getCooldownForPlayer(ServerPlayer player, ResourceLocation itemId, int defaultSeconds) {
        int seconds = defaultSeconds;
        if (seconds <= 0 || metaSource == null) return Math.max(0, seconds);

        String path = itemId.getPath().toLowerCase(Locale.ROOT);
        String prefix = ItemCooldownManagerConfig.COMMON_CONFIG.luckPermsMetaPrefix.get();
        String overrideValue = metaSource.meta(player, prefix + path);
        Integer overrideSeconds = parseSeconds(overrideValue);
        if (overrideSeconds != null) {
            seconds = overrideSeconds;
        }

        String multiplierRaw = metaSource.meta(player, ItemCooldownManagerConfig.COMMON_CONFIG.luckPermsMultiplierMetaKey.get());
        Double multiplier = parseMultiplier(multiplierRaw);
        if (multiplier != null) {
            seconds = (int) Math.round(seconds * multiplier);
        }

        return Math.max(0, seconds);
    }

    public void setCooldown(ResourceLocation itemId, int seconds) {
        cooldowns.put(itemId, Math.max(0, seconds));
        save();
    }

    public boolean removeCooldown(ResourceLocation itemId) {
        Integer removed = cooldowns.remove(itemId);
        if (removed != null) {
            save();
            return true;
        }
        return false;
    }

    public void clearCooldowns() {
        cooldowns.clear();
        save();
    }

    private void save() {
        List<String> serialized = cooldowns.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().toString()))
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .toList();

        ItemCooldownManagerConfig.COMMON_CONFIG.itemCooldowns.set(new ArrayList<>(serialized));
        ItemCooldownManagerConfig.COMMON_CONFIG.itemCooldowns.save();
    }

    public Map<ResourceLocation, Integer> snapshot() {
        return new LinkedHashMap<>(cooldowns);
    }

    public static ResourceLocation normalizeItem(String rawItemId) {
        if (rawItemId == null || rawItemId.isBlank()) return null;

        String normalized = rawItemId.trim().toLowerCase(Locale.ROOT);
        if (!normalized.contains(":")) {
            normalized = "minecraft:" + normalized;
        }
        return ResourceLocation.tryParse(normalized);
    }

    private static Integer parseSeconds(String rawSeconds) {
        if (rawSeconds == null || rawSeconds.isBlank()) return null;
        try {
            return Math.max(0, Integer.parseInt(rawSeconds.trim()));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Double parseMultiplier(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            double value = Double.parseDouble(raw.trim());
            return Double.isFinite(value) && value >= 0 ? value : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public static int secondsToTicks(int seconds) {
        return (int) Math.min((long) Math.max(0, seconds) * 20L, Integer.MAX_VALUE);
    }

    public static ResourceLocation itemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }
}
