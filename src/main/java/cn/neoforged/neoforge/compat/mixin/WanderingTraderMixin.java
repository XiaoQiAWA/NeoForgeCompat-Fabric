package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.village.ItemListing;
import cn.neoforged.neoforge.event.village.WandererTradesEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在流浪商人刷新交易后触发 {@link WandererTradesEvent}，并追加模组提供的交易。 */
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin {
  @Inject(method = "updateTrades", at = @At("TAIL"))
  private void neocompat$fireWandererTrades(ServerLevel level, CallbackInfo ci) {
    WanderingTrader self = (WanderingTrader) (Object) this;
    WandererTradesEvent event = new WandererTradesEvent();
    NeoForgeRegistrationBridge.post(event);

    RandomSource random = level.getRandom();
    neocompat$appendOffers(self, event.getGenericTrades(), 5, random);
    neocompat$appendOffers(self, event.getRareTrades(), 1, random);
  }

  private static void neocompat$appendOffers(WanderingTrader trader, List<ItemListing> listings, int count, RandomSource random) {
    List<ItemListing> pool = new ArrayList<>(listings);
    int added = 0;
    while (added < count && !pool.isEmpty()) {
      int index = random.nextInt(pool.size());
      MerchantOffer offer = pool.get(index).getOffer(trader, random);
      if (offer == null) {
        pool.remove(index);
      } else {
        trader.getOffers().add(offer);
        added++;
      }
    }
  }
}
