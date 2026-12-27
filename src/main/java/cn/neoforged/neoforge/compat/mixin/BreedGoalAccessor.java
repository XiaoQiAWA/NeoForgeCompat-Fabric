package cn.neoforged.neoforge.compat.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**  通过访问器读取 {@link BreedGoal} 的受保护字段。 */
@Mixin(BreedGoal.class)
public interface BreedGoalAccessor {
  @Accessor("animal")
  Animal neocompat$getAnimal();

  @Accessor("partner")
  @Nullable Animal neocompat$getPartner();

  @Accessor("level")
  ServerLevel neocompat$getLevel();

  @Accessor("partner")
  void neocompat$setPartner(@Nullable Animal partner);
}
