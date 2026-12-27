package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.NeoForge;
import cn.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.animal.fox.Fox.FoxGroupData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.gamerules.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**  狐狸繁殖事件。 */
@Mixin(targets = "net.minecraft.world.entity.animal.fox.Fox$FoxBreedGoal")
public abstract class FoxBreedGoalMixin {
  @Unique
  private BreedGoalAccessor neocompat$goal() {
    return (BreedGoalAccessor) (Object) this;
  }

  @WrapMethod(method = "breed")
  private void neocompat$breed(Operation<Void> original) {
    BreedGoalAccessor goal = this.neocompat$goal();
    Animal animal = goal.neocompat$getAnimal();
    Animal partner = goal.neocompat$getPartner();
    ServerLevel level = goal.neocompat$getLevel();
    if (partner == null) {
      return;
    }
    Fox offspring = (Fox) animal.getBreedOffspring(level, partner);
    BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(animal, partner, offspring);
    if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
      animal.setAge(6000);
      partner.setAge(6000);
      animal.resetLove();
      partner.resetLove();
      return;
    }
    offspring = (Fox) event.getChild();
    if (offspring != null) {
      ServerPlayer animalLoveCause = animal.getLoveCause();
      ServerPlayer partnerLoveCause = partner.getLoveCause();
      ServerPlayer loveCause = animalLoveCause;
      if (animalLoveCause != null) {
        ((FoxInvoker) offspring).neocompat$addTrustedEntity(animalLoveCause);
      } else {
        loveCause = partnerLoveCause;
      }
      if (partnerLoveCause != null && animalLoveCause != partnerLoveCause) {
        ((FoxInvoker) offspring).neocompat$addTrustedEntity(partnerLoveCause);
      }
      if (loveCause != null) {
        loveCause.awardStat(Stats.ANIMALS_BRED);
        CriteriaTriggers.BRED_ANIMALS.trigger(loveCause, animal, partner, offspring);
      }
      animal.setAge(6000);
      partner.setAge(6000);
      animal.resetLove();
      partner.resetLove();
      offspring.setAge(-24000);
      offspring.snapTo(animal.getX(), animal.getY(), animal.getZ(), 0.0F, 0.0F);
      level.addFreshEntityWithPassengers(offspring);
      level.broadcastEntityEvent(animal, (byte) 18);
      if (level.getGameRules().get(GameRules.MOB_DROPS)) {
        level.addFreshEntity(new ExperienceOrb(level, animal.getX(), animal.getY(),
            animal.getZ(), animal.getRandom().nextInt(7) + 1));
      }
    }
  }
}
