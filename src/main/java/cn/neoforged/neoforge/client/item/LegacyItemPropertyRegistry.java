package cn.neoforged.neoforge.client.item;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * (Freecode) 把旧版 ItemProperties 注册的属性桥接到 26.4 的 range_dispatch 属性注册表。
 *
 * <p>每个属性名对应一个不读取额外字段的单元 MapCodec，求值时按物品查回旧式谓词。</p>
 */
public final class LegacyItemPropertyRegistry {
  private static final Set<Identifier> REGISTERED = ConcurrentHashMap.newKeySet();

  private LegacyItemPropertyRegistry() {
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public static void ensureRegistered(Identifier id) {
    if (!REGISTERED.add(id)) {
      return;
    }
    WritableRegistry<MapCodec<? extends RangeSelectItemModelProperty>> registry =
      (WritableRegistry<MapCodec<? extends RangeSelectItemModelProperty>>) (Object) BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE;
    if (registry.getValue(id) != null) {
      return;
    }
    Registry.register(registry, id, MapCodec.unit(new LegacyItemProperty(id)));
  }

  public record LegacyItemProperty(Identifier id) implements RangeSelectItemModelProperty {
    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
      ItemPropertyFunction function = ItemProperties.getProperty(stack, this.id);
      if (function == null) {
        return 0.0F;
      }
      LivingEntity entity = owner == null ? null : owner.asLivingEntity();
      ClientLevel effectiveLevel = level;
      if (effectiveLevel == null && entity != null && entity.level() instanceof ClientLevel clientLevel) {
        effectiveLevel = clientLevel;
      }
      // (Freecode) 旧式函数执行期间可通过 ItemProperties.currentOwner() 取得完整 ItemOwner（例如物品展示框）
      net.minecraft.world.entity.ItemOwner previous = ItemProperties.setCurrentOwner(owner);
      try {
        return function.call(stack, effectiveLevel, entity, seed);
      } finally {
        ItemProperties.setCurrentOwner(previous);
      }
    }

    @Override
    public MapCodec<? extends RangeSelectItemModelProperty> type() {
      return BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE.getValue(this.id);
    }
  }
}
