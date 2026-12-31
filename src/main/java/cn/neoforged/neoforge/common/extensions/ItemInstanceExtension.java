package cn.neoforged.neoforge.common.extensions;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import cn.neoforged.neoforge.common.ItemAbilities;
import cn.neoforged.neoforge.common.ItemAbility;
import cn.neoforged.neoforge.event.EventHooks;
import org.jspecify.annotations.Nullable;

public interface ItemInstanceExtension {
    private ItemInstance self() {
        return (ItemInstance) this;
    }

    /**
     * Queries if an item can perform the given action.
     * See {@link ItemAbilities} for a description of each stock action
     *
     * @param itemAbility The action being queried
     * @return True if the stack can perform the action
     */
    default boolean canPerformAction(ItemAbility itemAbility) {
        return self().typeHolder().value().canPerformAction(self(), itemAbility);
    }

    /**
     * Gets all enchantments from NBT. Use {@link ItemStack#getAllEnchantments} for gameplay logic.
     */
    default ItemEnchantments getTagEnchantments() {
        return self().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
    }

    /**
     * Gets the gameplay level of the target enchantment on this stack.
     * <p>
     * Use in place of {@link EnchantmentHelper#getTagEnchantmentLevel} for gameplay logic.
     * <p>
     * Use {@link EnchantmentHelper#getEnchantmentsForCrafting} and {@link EnchantmentHelper#setEnchantments} when modifying the item's enchantments.
     *
     * @param enchantment The enchantment being checked for.
     * @return The level of the enchantment, or 0 if not present.
     * @see {@link IItemStackExtension#getAllEnchantments} to get all gameplay enchantments
     */
    default int getEnchantmentLevel(Holder<Enchantment> enchantment) {
        int level = self().typeHolder().value().getEnchantmentLevel(self(), enchantment);
        return EventHooks.getEnchantmentLevelSpecific(level, self(), enchantment);
    }

    /**
     * ItemInstance sensitive version of {@link Item#getCraftingRemainder()}.
     * Returns a full ItemStackTemplate instance of the result.
     *
     * @return The resulting ItemStackTemplate
     */
    default @Nullable ItemStackTemplate getCraftingRemainder() {
        // 兼容层：原版 26.4 的 getCraftingRemainder 无 ItemInstance 重载
        return self().typeHolder().value().getCraftingRemainder();
    }
}
