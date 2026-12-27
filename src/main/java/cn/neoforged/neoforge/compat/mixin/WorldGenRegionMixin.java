package cn.neoforged.neoforge.compat.mixin;

import cn.neoforged.neoforge.common.util.MobSpawnCompat;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;

/**  世界生成阶段拒绝已被 {@code FinalizeSpawnEvent} 取消的生物。 */
@Mixin(WorldGenRegion.class)
public abstract class WorldGenRegionMixin {
  @WrapMethod(method = "addFreshEntity")
  private boolean neocompat$blockCancelledSpawn(Entity entity, Operation<Boolean> original) {
    if (entity instanceof Mob mob && MobSpawnCompat.isSpawnCancelled(mob)) {
      return false;
    }
    return original.call(entity);
  }
}
