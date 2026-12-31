package cn.neoforged.neoforge.model.data;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * NeoForge 兼容层：模型数据管理器桩。
 *
 * <p>NeoForge 把 ModelData 挂在方块状态上并按区块缓存；
 * 原版 26.4 无此机制，兼容层保留 API 形状，查询返回 {@link ModelData#EMPTY}。</p>
 */
public final class ModelDataManager {
  /** 单例（兼容层无实际缓存）。 */
  public static final ModelDataManager INSTANCE = new ModelDataManager();

  /** 该位置的模型数据；兼容层始终返回 EMPTY。 */
  public ModelData getModelData(Level level, BlockPos pos) {
    return ModelData.EMPTY;
  }

  /** 该方块状态的模型数据；兼容层始终返回 EMPTY。 */
  public ModelData getModelData(BlockState state, Level level, BlockPos pos) {
    return ModelData.EMPTY;
  }

  private ModelDataManager() {
  }
}
