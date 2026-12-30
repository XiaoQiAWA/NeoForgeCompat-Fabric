package cn.neoforged.neoforge.event.village;

import cn.neoforged.bus.api.Event;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;

/**
 * NeoForge 兼容层：村民交易注册事件。
 *
 * <p>26.4 原版交易已改为数据驱动注册表，事件中的各等级列表初始为空，
 * 模组向对应等级添加的 {@link ItemListing} 会在村民更新交易时转换为 {@code MerchantOffer}。</p>
 */
public class VillagerTradesEvent extends Event {
  private final Int2ObjectMap<List<ItemListing>> trades = new Int2ObjectOpenHashMap<>();
  private final ResourceKey<VillagerProfession> type;

  public VillagerTradesEvent(ResourceKey<VillagerProfession> type) {
    this.type = type;
    for (int level = 1; level <= 5; level++) {
      this.trades.put(level, new ArrayList<>());
    }
  }

  public Int2ObjectMap<List<ItemListing>> getTrades() {
    return this.trades;
  }

  public ResourceKey<VillagerProfession> getType() {
    return this.type;
  }
}
