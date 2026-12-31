package cn.neoforged.neoforge.resource;

import net.minecraft.resources.Identifier;
import cn.neoforged.neoforge.common.NeoForgeMod;
import cn.neoforged.neoforge.common.loot.LootModifierManager;
import cn.neoforged.neoforge.registries.DataMapLoader;

/**
 * Neo 新增资源监听器的键，用于在相应事件中做依赖排序。
 *
 * @see VanillaClientListeners
 * @see VanillaServerListeners
 */
public class NeoForgeReloadListeners {

    // Server Listeners
    public static final Identifier LOOT_MODIFIERS = key("loot_modifiers");
    public static final ListenerKey<LootModifierManager> LOOT_MODIFIERS_KEY = ListenerKey.create(LOOT_MODIFIERS);

    public static final Identifier RECIPE_PRIORITIES = key("recipe_priorities");

    public static final Identifier DATA_MAPS = key("data_maps");
    public static final ListenerKey<DataMapLoader> DATA_MAPS_KEY = ListenerKey.create(DATA_MAPS);

    public static final Identifier CREATIVE_TABS = key("creative_tabs");

    // Client Listeners
    public static final Identifier BRANDING = key("branding");

    public static final Identifier OBJ_LOADER = key("obj_loader");

    public static final Identifier ENTITY_ANIMATIONS = key("entity_animations");

    private static Identifier key(String path) {
        return Identifier.fromNamespaceAndPath(NeoForgeMod.MOD_ID, path);
    }
}