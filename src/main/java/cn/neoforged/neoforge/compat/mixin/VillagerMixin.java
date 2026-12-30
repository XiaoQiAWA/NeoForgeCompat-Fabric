package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.event.village.ItemListing;
import cn.neoforged.neoforge.event.village.VillagerTradesEvent;
import cn.neoforged.neoforge.registries.NeoForgeRegistrationBridge;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在村民刷新交易后触发 {@link VillagerTradesEvent}，并追加模组提供的交易。 */
@Mixin(Villager.class)
public abstract class VillagerMixin {
  @Inject(method = "updateTrades", at = @At("TAIL"))
  private void neocompat$fireVillagerTrades(ServerLevel level, CallbackInfo ci) {
    Villager self = (Villager) (Object) this;
    VillagerData data = self.getVillagerData();
    VillagerTradesEvent event = new VillagerTradesEvent(data.profession().unwrapKey().orElse(VillagerProfession.NONE));
    NeoForgeRegistrationBridge.post(event);

    List<ItemListing> listings = event.getTrades().get(data.level());
    if (listings == null || listings.isEmpty()) {
      return;
    }
    RandomSource random = level.getRandom();
    for (ItemListing listing : listings) {
      MerchantOffer offer = listing.getOffer(self, random);
      if (offer != null) {
        self.getOffers().add(offer);
      }
    }
  }
}
