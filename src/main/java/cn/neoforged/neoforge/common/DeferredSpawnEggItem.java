package cn.neoforged.neoforge.common;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/**
 * NeoForge 兼容层：延迟解析实体类型的刷怪蛋。
 *
 * <p>26.4 原版 {@link SpawnEggItem} 改由 {@code ENTITY_DATA} 组件决定生成实体，
 * 这里在构造时把实体类型写入该组件。</p>
 */
public class DeferredSpawnEggItem extends SpawnEggItem {
  private final Supplier<? extends EntityType<? extends Mob>> type;
  private final int primaryColor;
  private final int secondaryColor;

  public DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int primaryColor, int secondaryColor, Item.Properties properties) {
    super(withType(properties, type.get()));
    this.type = type;
    this.primaryColor = primaryColor;
    this.secondaryColor = secondaryColor;
  }

  private static Item.Properties withType(Item.Properties properties, EntityType<?> type) {
    return properties.spawns(type);
  }

  public EntityType<? extends Mob> getType() {
    return this.type.get();
  }

  public int getPrimaryColor() {
    return this.primaryColor;
  }

  public int getSecondaryColor() {
    return this.secondaryColor;
  }
}
