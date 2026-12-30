package net.minecraft.client.renderer.item;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * (Freecode) 26.4 用数据驱动的 range_dispatch 取代了旧版 ItemProperties。
 * 这里保留旧注册入口，并把属性名登记为兼容层的 range property。
 */
public final class ItemProperties {
  private static final Map<Item, Map<Identifier, ItemPropertyFunction>> PROPERTIES = new IdentityHashMap<>();
  // (Freecode) 26.4 把物品所属实体作为 ItemOwner 传入，旧式函数只收 LivingEntity，这里补一个线程内传递
  private static final ThreadLocal<ItemOwner> CURRENT_OWNER = new ThreadLocal<>();

  private ItemProperties() {
  }

  public static @Nullable ItemOwner currentOwner() {
    return CURRENT_OWNER.get();
  }

  public static @Nullable ItemOwner setCurrentOwner(@Nullable ItemOwner owner) {
    ItemOwner previous = CURRENT_OWNER.get();
    if (owner == null) {
      CURRENT_OWNER.remove();
    } else {
      CURRENT_OWNER.set(owner);
    }
    return previous;
  }

  public static void register(Item item, Identifier id, ItemPropertyFunction function) {
    PROPERTIES.computeIfAbsent(item, k -> new HashMap<>()).put(id, function);
    cn.neoforged.neoforge.client.item.LegacyItemPropertyRegistry.ensureRegistered(id);
  }

  public static @Nullable ItemPropertyFunction getProperty(ItemStack stack, Identifier id) {
    Map<Identifier, ItemPropertyFunction> map = PROPERTIES.get(stack.getItem());
    return map == null ? null : map.get(id);
  }
}
