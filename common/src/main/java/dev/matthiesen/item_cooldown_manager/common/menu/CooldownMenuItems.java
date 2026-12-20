package dev.matthiesen.item_cooldown_manager.common.menu;

import dev.matthiesen.matthiesen_core.common.utility.item.ItemBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CooldownMenuItems {
    private CooldownMenuItems() {}

    private static ItemStack builder(Item item, Component name, Component... lore) {
        return new ItemBuilder(item)
                .hideAdditional()
                .setCustomName(name)
                .addLore(lore)
                .build();
    }

    public static ItemStack background() {
        return builder(Items.GRAY_STAINED_GLASS_PANE, Component.literal(" "));
    }

    public static ItemStack pageInfo(int page, int totalPages) {
        return builder(Items.PAPER, Component.literal("Page " + page + " of " + totalPages).withStyle(ChatFormatting.YELLOW));
    }

    public static ItemStack navNext() {
        return builder(Items.ARROW, Component.literal("Next Page").withStyle(ChatFormatting.GOLD));
    }

    public static ItemStack navPrevious() {
        return builder(Items.ARROW, Component.literal("Previous Page").withStyle(ChatFormatting.GOLD));
    }

    public static ItemStack close() {
        return builder(Items.BARRIER, Component.literal("Close").withStyle(ChatFormatting.RED));
    }

    public static ItemStack reload() {
        return builder(
                Items.COMPASS,
                Component.literal("Reload Cooldowns").withStyle(ChatFormatting.AQUA),
                Component.literal("Refresh cooldown data from config.")
        );
    }

    public static ItemStack addHeldItem() {
        return builder(
                Items.LIME_DYE,
                Component.literal("Add Held Item").withStyle(ChatFormatting.GREEN),
                Component.literal("Adds your main-hand item with a default cooldown."),
                Component.literal("Default cooldown: 10s")
        );
    }

    public static ItemStack cooldownEntry(ItemStack stack, String itemKey, int seconds) {
        Item item = stack.isEmpty() ? Items.BARRIER : stack.getItem();
        return builder(
                item,
                Component.literal(itemKey).withStyle(ChatFormatting.AQUA),
                Component.literal("Cooldown: " + seconds + "s").withStyle(ChatFormatting.YELLOW),
                Component.literal("Left Click: Edit"),
                Component.literal("Right Click: Remove").withStyle(ChatFormatting.RED)
        );
    }

    public static ItemStack editorCurrent(ItemStack stack, String itemKey, int seconds) {
        Item item = stack.isEmpty() ? Items.BARRIER : stack.getItem();
        return builder(
                item,
                Component.literal("Editing " + itemKey).withStyle(ChatFormatting.AQUA),
                Component.literal("Current cooldown: " + seconds + "s").withStyle(ChatFormatting.YELLOW),
                Component.literal("Use the buttons below to adjust.")
        );
    }

    public static ItemStack editorDecrease(int amount) {
        return builder(
                Items.RED_DYE,
                Component.literal("-" + amount + " second" + (amount == 1 ? "" : "s")).withStyle(ChatFormatting.RED),
                Component.literal("Decrease cooldown")
        );
    }

    public static ItemStack editorIncrease(int amount) {
        return builder(
                Items.GREEN_DYE,
                Component.literal("+" + amount + " second" + (amount == 1 ? "" : "s")).withStyle(ChatFormatting.GREEN),
                Component.literal("Increase cooldown")
        );
    }

    public static ItemStack editorRemove() {
        return builder(
                Items.BARRIER,
                Component.literal("Remove Cooldown").withStyle(ChatFormatting.RED),
                Component.literal("Delete this cooldown entry")
        );
    }

    public static ItemStack editorBack() {
        return builder(
                Items.ARROW,
                Component.literal("Back to Cooldown List").withStyle(ChatFormatting.GOLD)
        );
    }
}
