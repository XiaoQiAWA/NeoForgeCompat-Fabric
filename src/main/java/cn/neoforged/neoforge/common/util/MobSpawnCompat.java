package cn.neoforged.neoforge.common.util;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Mob;

/**  保存生物生成是否被 {@code FinalizeSpawnEvent} 取消。 */
public final class MobSpawnCompat {
  private static final Map<Mob, Boolean> CANCELLED = Collections.synchronizedMap(new WeakHashMap<>());

  private MobSpawnCompat() {
  }

  public static boolean isSpawnCancelled(Mob mob) {
    return Boolean.TRUE.equals(CANCELLED.get(mob));
  }

  public static void setSpawnCancelled(Mob mob, boolean cancel) {
    if (cancel) {
      CANCELLED.put(mob, Boolean.TRUE);
    } else {
      CANCELLED.remove(mob);
    }
  }
}
