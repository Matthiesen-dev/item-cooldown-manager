package dev.matthiesen.item_cooldown_manager.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class ItemCooldownManagerConfig {
    public static final CommonConfig COMMON_CONFIG;
    public static final ModConfigSpec COMMON_SPEC;

    public static final PermissionsConfig PERMISSIONS_CONFIG;
    public static final ModConfigSpec PERMISSIONS_SPEC;

    public static final MessagesConfig MESSAGES_CONFIG;
    public static final ModConfigSpec MESSAGES_SPEC;

    static {
        Pair<CommonConfig, ModConfigSpec> commonPair = new ModConfigSpec.Builder().configure(CommonConfig::new);
        COMMON_CONFIG = commonPair.getLeft();
        COMMON_SPEC = commonPair.getRight();

        Pair<PermissionsConfig, ModConfigSpec> permissionsPair = new ModConfigSpec.Builder().configure(PermissionsConfig::new);
        PERMISSIONS_CONFIG = permissionsPair.getLeft();
        PERMISSIONS_SPEC = permissionsPair.getRight();

        Pair<MessagesConfig, ModConfigSpec> messagesPair = new ModConfigSpec.Builder().configure(MessagesConfig::new);
        MESSAGES_CONFIG = messagesPair.getLeft();
        MESSAGES_SPEC = messagesPair.getRight();
    }
}
