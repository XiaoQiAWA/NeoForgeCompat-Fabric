package cn.neoforged.neoforge.event.village;

import cn.neoforged.bus.api.Event;
import java.util.ArrayList;
import java.util.List;

/**
 * NeoForge 兼容层：流浪商人交易注册事件。
 *
 * <p>26.4 原版流浪商人交易同样改为数据驱动注册表，这里保留通用/稀有列表，
 * 生成交易时按旧 NeoForge 的规则分别抽取 5 个通用交易与 1 个稀有交易。</p>
 */
public class WandererTradesEvent extends Event {
  private final List<ItemListing> genericTrades = new ArrayList<>();
  private final List<ItemListing> rareTrades = new ArrayList<>();

  public List<ItemListing> getGenericTrades() {
    return this.genericTrades;
  }

  public List<ItemListing> getRareTrades() {
    return this.rareTrades;
  }
}
