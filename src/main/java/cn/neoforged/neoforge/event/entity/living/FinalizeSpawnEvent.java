package cn.neoforged.neoforge.event.entity.living;

import com.mojang.datafixers.util.Either;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import cn.neoforged.bus.api.ICancellableEvent;
import cn.neoforged.neoforge.common.util.MobSpawnCompat;
import org.jspecify.annotations.Nullable;

/** NeoForge 兼容层：生物 finalizeSpawn 事件。 */
public class FinalizeSpawnEvent extends MobSpawnEvent implements ICancellableEvent {
  private final EntitySpawnReason spawnType;
  @Nullable
  private final Either<BlockEntity, Entity> spawner;
  private DifficultyInstance difficulty;
  @Nullable
  private SpawnGroupData spawnData;

  public FinalizeSpawnEvent(Mob entity, ServerLevelAccessor level, double x, double y, double z,
                            DifficultyInstance difficulty, EntitySpawnReason spawnType,
                            @Nullable SpawnGroupData spawnData, @Nullable Either<BlockEntity, Entity> spawner) {
    super(entity, level, x, y, z);
    this.difficulty = difficulty;
    this.spawnType = spawnType;
    this.spawnData = spawnData;
    this.spawner = spawner;
  }

  public DifficultyInstance getDifficulty() {
    return this.difficulty;
  }

  public void setDifficulty(DifficultyInstance inst) {
    this.difficulty = inst;
  }

  public EntitySpawnReason getSpawnType() {
    return this.spawnType;
  }

  @Nullable
  public SpawnGroupData getSpawnData() {
    return this.spawnData;
  }

  public void setSpawnData(@Nullable SpawnGroupData data) {
    this.spawnData = data;
  }

  @Nullable
  public Either<BlockEntity, Entity> getSpawner() {
    return this.spawner;
  }

  public void setSpawnCancelled(boolean cancel) {
    MobSpawnCompat.setSpawnCancelled(this.getEntity(), cancel);
  }

  public boolean isSpawnCancelled() {
    return MobSpawnCompat.isSpawnCancelled(this.getEntity());
  }
}
