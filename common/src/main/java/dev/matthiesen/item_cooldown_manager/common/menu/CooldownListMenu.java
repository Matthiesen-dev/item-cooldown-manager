package dev.matthiesen.item_cooldown_manager.common.menu;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.Button;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.ButtonClick;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.ServerButton;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class CooldownListMenu extends PaginatedCooldownScreen {
    public CooldownListMenu(ServerPlayer player) {
        super(player);
    }

    @Override
    protected Component title() {
        return Component.literal("Item Cooldowns");
    }

    @Override
    protected List<Button> contentButtons() {
        List<Button> buttons = new ArrayList<>();
        CooldownManager.INSTANCE.snapshot().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> buttons.add(entryButton(entry.getKey(), entry.getValue())));
        return buttons;
    }

    @Override
    protected Button addButton() {
        return ServerButton.builder()
                .display(CooldownMenuItems.addHeldItem())
                .onClick(action -> {
                    ItemStack stack = action.getPlayer().getMainHandItem();
                    if (stack.isEmpty()) {
                        action.getPlayer().sendSystemMessage(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.holdItemToAdd.get()));
                        return;
                    }

                    String itemKey = CooldownManager.itemKey(stack);
                    int existing = CooldownManager.INSTANCE.getCooldownExact(itemKey) == null ? 10 : CooldownManager.INSTANCE.getCooldownExact(itemKey);
                    CooldownManager.INSTANCE.setCooldown(itemKey, existing);
                    action.getPlayer().sendSystemMessage(ModMessages.parse(
                            ItemCooldownManagerConfig.MESSAGES_CONFIG.guiAddedOrUpdated.get(),
                            Map.of("%item%", itemKey)
                    ));
                    new CooldownEditorMenu(action.getPlayer(), itemKey).open();
                })
                .build();
    }

    @Override
    protected Button reloadButton() {
        return ServerButton.builder()
                .display(CooldownMenuItems.reload())
                .onClick(action -> {
                    CooldownManager.INSTANCE.reload();
                    action.getPlayer().sendSystemMessage(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.reloaded.get()));
                    new CooldownListMenu(action.getPlayer()).open();
                })
                .build();
    }

    private Button entryButton(String itemKey, int seconds) {
        ItemStack preview = CooldownManager.parseItemStack(itemKey);
        return ServerButton.builder()
                .display(CooldownMenuItems.cooldownEntry(
                        preview,
                        itemKey,
                        seconds
                ))
                .onClick(action -> {
                    if (action.getClickType() == ButtonClick.RIGHT_CLICK || action.getClickType() == ButtonClick.SHIFT_RIGHT_CLICK) {
                        CooldownManager.INSTANCE.removeCooldown(itemKey);
                        action.getPlayer().sendSystemMessage(ModMessages.parse(
                                ItemCooldownManagerConfig.MESSAGES_CONFIG.guiRemoved.get(),
                                Map.of("%item%", itemKey)
                        ));
                        new CooldownListMenu(action.getPlayer()).open();
                        return;
                    }
                    new CooldownEditorMenu(action.getPlayer(), itemKey).open();
                })
                .build();
    }
}
