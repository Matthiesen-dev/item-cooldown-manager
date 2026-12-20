package dev.matthiesen.item_cooldown_manager.common.menu;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.registry.PermissionRegistry;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.server_menu.ServerUIManager;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.Button;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.PlaceholderButton;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.ServerButton;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.linked.LinkType;
import dev.matthiesen.matthiesen_core.common.api.server_menu.button.linked.LinkedPageButton;
import dev.matthiesen.matthiesen_core.common.api.server_menu.helpers.PaginationHelper;
import dev.matthiesen.matthiesen_core.common.api.server_menu.page.LinkedPage;
import dev.matthiesen.matthiesen_core.common.api.server_menu.page.Page;
import dev.matthiesen.matthiesen_core.common.api.server_menu.template.slot.TemplateSlotDelegate;
import dev.matthiesen.matthiesen_core.common.api.server_menu.template.types.ChestTemplate;
import dev.matthiesen.matthiesen_core.common.utility.SoundsPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;

import java.util.List;

public abstract class PaginatedCooldownScreen {
    protected static final int PREVIOUS_SLOT = 45;
    protected static final int ADD_SLOT = 46;
    protected static final int CLOSE_SLOT = 49;
    protected static final int RELOAD_SLOT = 50;
    protected static final int INFO_SLOT = 52;
    protected static final int NEXT_SLOT = 53;

    protected final ServerPlayer player;

    protected PaginatedCooldownScreen(ServerPlayer player) {
        this.player = player;
    }

    protected abstract Component title();

    protected abstract List<Button> contentButtons();

    protected Button addButton() {
        return ServerButton.builder().display(CooldownMenuItems.addHeldItem()).build();
    }

    protected Button reloadButton() {
        return ServerButton.builder().display(CooldownMenuItems.reload()).build();
    }

    protected Page buildPage() {
        Button frame = ServerButton.builder().display(CooldownMenuItems.background()).build();
        LinkedPageButton previous = LinkedPageButton.builder()
                .display(CooldownMenuItems.navPrevious())
                .linkType(LinkType.Previous)
                .onClick(() -> new SoundsPlayer(SoundEvents.UI_BUTTON_CLICK.value()).play(player))
                .build();
        LinkedPageButton next = LinkedPageButton.builder()
                .display(CooldownMenuItems.navNext())
                .linkType(LinkType.Next)
                .onClick(() -> new SoundsPlayer(SoundEvents.UI_BUTTON_CLICK.value()).play(player))
                .build();
        Button close = ServerButton.builder()
                .display(CooldownMenuItems.close())
                .onClick(() -> {
                    ServerUIManager.closeUI(player);
                    new SoundsPlayer(SoundEvents.UI_BUTTON_CLICK.value()).play(player);
                })
                .build();

        ChestTemplate template = ChestTemplate.builder(6)
                .rectangle(0, 0, 5, 9, new PlaceholderButton())
                .set(PREVIOUS_SLOT, previous)
                .set(ADD_SLOT, addButton())
                .set(CLOSE_SLOT, close)
                .set(RELOAD_SLOT, reloadButton())
                .set(INFO_SLOT, getInfoButton(1, 1))
                .set(NEXT_SLOT, next)
                .fill(frame)
                .build();

        LinkedPage page = PaginationHelper.createPagesFromPlaceholders(template, contentButtons(), null);
        decoratePages(page);
        return page;
    }

    public void open() {
        if (!PermissionRegistry.checkPermission(player, PermissionRegistry.ADMIN)) {
            player.sendSystemMessage(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.noPermission.get()));
            return;
        }
        ServerUIManager.openUIForcefully(player, buildPage());
        new SoundsPlayer(SoundEvents.UI_BUTTON_CLICK.value()).play(player);
    }

    private Button getInfoButton(int page, int totalPages) {
        return ServerButton.builder().display(CooldownMenuItems.pageInfo(page, totalPages)).build();
    }

    private void decoratePages(LinkedPage first) {
        int totalPages = Math.max(1, first.getTotalPages());
        Component title = title();
        for (LinkedPage page = first; page != null; page = page.getNext()) {
            page.setTitle(title);
            page.getTemplate().setSlot(INFO_SLOT,
                    new TemplateSlotDelegate(getInfoButton(Math.max(1, page.getCurrentPage()), totalPages), INFO_SLOT));
        }
    }
}
