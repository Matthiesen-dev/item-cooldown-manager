package dev.matthiesen.item_cooldown_manager.common.menu;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.item_cooldown_manager.common.registry.PermissionRegistry;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.server_menu.ServerUIManager;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.Button;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.ServerButton;
import dev.matthiesen.matthiesen_core.common.api.server_menu.page.ServerPage;
import dev.matthiesen.matthiesen_core.common.api.server_menu.template.types.ChestTemplate;
import dev.matthiesen.matthiesen_core.common.utility.SoundsPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;

import java.util.Map;

public final class CooldownEditorMenu {
    private static final int ITEM_SLOT = 13;
    private static final int DECREASE_ONE_SLOT = 20;
    private static final int DECREASE_TEN_SLOT = 21;
    private static final int INCREASE_ONE_SLOT = 23;
    private static final int INCREASE_TEN_SLOT = 24;
    private static final int REMOVE_SLOT = 31;
    private static final int BACK_SLOT = 32;
    private static final int CLOSE_SLOT = 49;

    private final ServerPlayer player;
    private final ResourceLocation itemId;

    public CooldownEditorMenu(ServerPlayer player, ResourceLocation itemId) {
        this.player = player;
        this.itemId = itemId;
    }

    public void open() {
        if (!PermissionRegistry.checkPermission(player, PermissionRegistry.ADMIN)) {
            player.sendSystemMessage(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.noPermission.get()));
            return;
        }

        Integer cooldown = CooldownManager.INSTANCE.getCooldown(itemId);
        if (cooldown == null) {
            new CooldownListMenu(player).open();
            return;
        }

        Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(itemId);
        Button frame = ServerButton.builder().display(CooldownMenuItems.background()).build();

        ChestTemplate template = ChestTemplate.builder(6)
                .fill(frame)
                .set(ITEM_SLOT, ServerButton.builder().display(CooldownMenuItems.editorCurrent(item, itemId, cooldown)).build())
                .set(DECREASE_ONE_SLOT, adjustButton(-1))
                .set(DECREASE_TEN_SLOT, adjustButton(-10))
                .set(INCREASE_ONE_SLOT, adjustButton(1))
                .set(INCREASE_TEN_SLOT, adjustButton(10))
                .set(REMOVE_SLOT, removeButton())
                .set(BACK_SLOT, backButton())
                .set(CLOSE_SLOT, closeButton())
                .build();

        ServerPage page = ServerPage.builder()
                .title(Component.literal("Cooldown Editor"))
                .template(template)
                .build();

        ServerUIManager.openUIForcefully(player, page);
        new SoundsPlayer(SoundEvents.UI_BUTTON_CLICK.value()).play(player);
    }

    private Button adjustButton(int delta) {
        int magnitude = Math.abs(delta);
        return ServerButton.builder()
                .display(delta > 0 ? CooldownMenuItems.editorIncrease(magnitude) : CooldownMenuItems.editorDecrease(magnitude))
                .onClick(action -> {
                    Integer current = CooldownManager.INSTANCE.getCooldown(itemId);
                    if (current == null) {
                        new CooldownListMenu(action.getPlayer()).open();
                        return;
                    }
                    int next = Math.max(0, current + delta);
                    CooldownManager.INSTANCE.setCooldown(itemId, next);
                    new CooldownEditorMenu(action.getPlayer(), itemId).open();
                })
                .build();
    }

    private Button removeButton() {
        return ServerButton.builder()
                .display(CooldownMenuItems.editorRemove())
                .onClick(action -> {
                    CooldownManager.INSTANCE.removeCooldown(itemId);
                    action.getPlayer().sendSystemMessage(ModMessages.parse(
                            ItemCooldownManagerConfig.MESSAGES_CONFIG.guiRemoved.get(),
                            Map.of("%item%", itemId.toString())
                    ));
                    new CooldownListMenu(action.getPlayer()).open();
                })
                .build();
    }

    private Button backButton() {
        return ServerButton.builder()
                .display(CooldownMenuItems.editorBack())
                .onClick(action -> new CooldownListMenu(action.getPlayer()).open())
                .build();
    }

    private Button closeButton() {
        return ServerButton.builder()
                .display(CooldownMenuItems.close())
                .onClick(() -> ServerUIManager.closeUI(player))
                .build();
    }
}
