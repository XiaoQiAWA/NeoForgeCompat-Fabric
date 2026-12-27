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
import org.spongepowered.asm.mixin.Shadow;

/**  狐狸繁殖事件。 */
@Mixin(targets = "net.minecraft.world.entity.animal.fox.Fox$FoxBreedGoal")
public abstract class FoxBreedGoalMixin {
  @Shadow
  @Final
  protected Animal animal;

  @Shadow
  protected Animal partner;

  @Shadow
  @Final
  protected ServerLevel level;

  @WrapMethod(method = "breed")
  private void neocompat$breed(Operation<Void> original) {
    Fox offspring = (Fox) this.animal.getBreedOffspring(this.level, this.partner);
    BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(this.animal, this.partner, offspring);
    if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
      this.animal.setAge(6000);
      this.partner.setAge(6000);
      this.animal.resetLove();
      this.partner.resetLove();
      return;
    }
    offspring = (Fox) event.getChild();
    if (offspring != null) {
      ServerPlayer animalLoveCause = this.animal.getLoveCause();
      ServerPlayer partnerLoveCause = this.partner.getLoveCause();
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
        CriteriaTriggers.BRED_ANIMALS.trigger(loveCause, this.animal, this.partner, offspring);
      }
      this.animal.setAge(6000);
      this.partner.setAge(6000);
      this.animal.resetLove();
      this.partner.resetLove();
      offspring.setAge(-24000);
      offspring.snapTo(this.animal.getX(), this.animal.getY(), this.animal.getZ(), 0.0F, 0.0F);
      this.level.addFreshEntityWithPassengers(offspring);
      this.level.broadcastEntityEvent(this.animal, (byte) 18);
      if (this.level.getGameRules().get(GameRules.MOB_DROPS)) {
        this.level.addFreshEntity(new ExperienceOrb(this.level, this.animal.getX(), this.animal.getY(),
            this.animal.getZ(), this.animal.getRandom().nextInt(7) + 1));
      }
    }
  }
}
