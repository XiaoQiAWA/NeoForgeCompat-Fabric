package cn.neoforged.neoforge.common.dispenser;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.Item;

/**
 * (Freecode) 26.4: 发射行为迁移为数据驱动后，为仍按物品注册行为的旧式代码提供兼容注册表。
 * 由 {@code DispenserBlockMixin} 在 DispenserBlock#getDispenseMethods 返回时把登记的行为放到列表最前。
 */
public final class LegacyDispenseRegistry {
	private static final Map<Item, DispenseBehavior> BEHAVIORS = new ConcurrentHashMap<>();

	private LegacyDispenseRegistry() {
	}

	public static void put(Item item, DispenseBehavior behavior) {
		BEHAVIORS.put(item, behavior);
	}

	public static void remove(Item item) {
		BEHAVIORS.remove(item);
	}

	public static DispenseBehavior get(Item item) {
		return BEHAVIORS.get(item);
	}

	public static boolean containsKey(Item item) {
		return BEHAVIORS.containsKey(item);
	}
}
