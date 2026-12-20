package dev.matthiesen.item_cooldown_manager.common.cooldown;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.lp.MetaSource;
import dev.matthiesen.matthiesen_core.common.utility.item.ItemDecoder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {
    public static final CooldownManager INSTANCE = new CooldownManager();

    private final Map<String, Integer> cooldowns = new ConcurrentHashMap<>();
    private MetaSource metaSource;

    private CooldownManager() {}

    public void initialize() {
        metaSource = ItemCooldownManagerCommon.INSTANCE.luckPerms();
        reload();
    }

    public void reload() {
        cooldowns.clear();

        for (String line : ItemCooldownManagerConfig.COMMON_CONFIG.itemCooldowns.get()) {
            if (line == null || line.isBlank()) continue;

            int equalsIndex = line.lastIndexOf('=');
            if (equalsIndex < 0 || equalsIndex == line.length() - 1) {
                ItemCooldownManagerCommon.INSTANCE.createWarnLog("Skipping invalid cooldown entry '" + line + "'. Expected format item_definition=seconds.");
                continue;
            }

            String itemKey = normalizeItemKey(line.substring(0, equalsIndex));
            if (itemKey == null) {
                ItemCooldownManagerCommon.INSTANCE.createWarnLog("Skipping cooldown with invalid item definition '" + line.substring(0, equalsIndex) + "'.");
                continue;
            }

            Integer seconds = parseSeconds(line.substring(equalsIndex + 1));
            if (seconds == null) {
                ItemCooldownManagerCommon.INSTANCE.createWarnLog("Skipping cooldown with invalid seconds value '" + line + "'.");
                continue;
            }

            cooldowns.put(itemKey, seconds);
        }
    }

    public CooldownRule getCooldown(ItemStack stack) {
        String exactKey = itemKey(stack);
        Integer exact = cooldowns.get(exactKey);
        if (exact != null) {
            return new CooldownRule(exactKey, exact);
        }

        String itemKey = itemKey(stack.getItem());
        Integer fallback = cooldowns.get(itemKey);
        if (fallback != null) {
            return new CooldownRule(itemKey, fallback);
        }

        return null;
    }

    public int getCooldownForPlayer(ServerPlayer player, ItemStack stack, int defaultSeconds) {
        int seconds = defaultSeconds;
        if (seconds <= 0 || metaSource == null) return Math.max(0, seconds);

        ResourceLocation itemId = itemId(stack.getItem());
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

    public Integer getCooldownExact(String itemKey) {
        return cooldowns.get(itemKey);
    }

    public void setCooldown(String itemKey, int seconds) {
        cooldowns.put(itemKey, Math.max(0, seconds));
        save();
    }

    public boolean removeCooldown(String itemKey) {
        Integer removed = cooldowns.remove(itemKey);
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
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .toList();

        ItemCooldownManagerConfig.COMMON_CONFIG.itemCooldowns.set(new ArrayList<>(serialized));
        ItemCooldownManagerConfig.COMMON_CONFIG.itemCooldowns.save();
    }

    public Map<String, Integer> snapshot() {
        return new LinkedHashMap<>(cooldowns);
    }

    public static String normalizeItemKey(String rawItem) {
        ItemStack stack = parseItemStack(rawItem);
        if (stack.isEmpty()) return null;
        return itemKey(stack);
    }

    public static ItemStack parseItemStack(String rawItem) {
        if (rawItem == null || rawItem.isBlank()) return ItemStack.EMPTY;

        ItemStack decoded = ItemDecoder.stringToItemStack(normalizeItemInput(rawItem));
        if (decoded.isEmpty()) return ItemStack.EMPTY;
        return decoded.copyWithCount(1);
    }

    private static String normalizeItemInput(String rawItem) {
        String input = rawItem.trim();
        if (input.isEmpty() || input.startsWith("{")) {
            return input;
        }

        int bracket = input.indexOf('[');
        String itemPart = bracket < 0 ? input : input.substring(0, bracket);
        if (itemPart.contains(":")) {
            return input;
        }

        String suffix = bracket < 0 ? "" : input.substring(bracket);
        return "minecraft:" + itemPart + suffix;
    }

    public static String itemKey(ItemStack stack) {
        if (stack.isEmpty()) return itemKey(Items.AIR);
        return ItemDecoder.serialize(stack.copyWithCount(1));
    }

    public static String itemKey(Item item) {
        return ItemDecoder.serialize(item);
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

    public record CooldownRule(String key, int seconds) {}
}
