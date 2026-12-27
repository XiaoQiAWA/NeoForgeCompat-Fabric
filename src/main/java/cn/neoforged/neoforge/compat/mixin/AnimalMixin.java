package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;

/**  动物繁殖事件。 */
@Mixin(Animal.class)
public abstract class AnimalMixin {
  @WrapMethod(method = "spawnChildFromBreeding")
  private void neocompat$spawnChild(ServerLevel level, Animal partner, Operation<Void> original) {
    Animal self = (Animal) (Object) this;
    AgeableMob offspring = self.getBreedOffspring(level, partner);
    BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(self, partner, offspring);
    if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
      self.setAge(6000);
      partner.setAge(6000);
      self.resetLove();
      partner.resetLove();
      return;
    }
    offspring = event.getChild();
    if (offspring != null) {
      offspring.setBaby(true);
      offspring.snapTo(self.getX(), self.getY(), self.getZ(), 0.0F, 0.0F);
      self.finalizeSpawnChildFromBreeding(level, partner, offspring);
      level.addFreshEntityWithPassengers(offspring);
    }
  }
}
