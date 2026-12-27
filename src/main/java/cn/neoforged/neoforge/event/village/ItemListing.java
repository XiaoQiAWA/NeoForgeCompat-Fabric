package cn.neoforged.neoforge.event.village;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：村民交易列表项。
 *
 * <p>原 NeoForge 使用 {@code VillagerTrades.ItemListing}；26.4 原版改为数据驱动的
 * {@code VillagerTrade} 注册表后不再提供此接口，这里保留同名形状供模组使用，
 * 由兼容层在村民/流浪商人生成交易时转换回 {@link MerchantOffer}。</p>
 */
@FunctionalInterface
public interface ItemListing {
  @Nullable MerchantOffer getOffer(Entity entity, RandomSource random);
}
