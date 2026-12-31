package cn.neoforged.neoforge.client.model.quad;

import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * NeoForge 兼容层：可变的模型 Quad。
 *
 * <p>NeoForge 允许模组在 bake 阶段修改/合并 Quad，兼容层保留数据结构。</p>
 */
public class MutableQuad {
  private final List<Vector3f> vertices;
  private final int[] lightCoords;
  @Nullable
  private CuboidFace face;

  public MutableQuad(List<Vector3f> vertices, int[] lightCoords, @Nullable CuboidFace face) {
    this.vertices = vertices;
    this.lightCoords = lightCoords;
    this.face = face;
  }

  public List<Vector3f> vertices() {
    return vertices;
  }

  public int[] lightCoords() {
    return lightCoords;
  }

  @Nullable
  public CuboidFace face() {
    return face;
  }

  public void setFace(@Nullable CuboidFace face) {
    this.face = face;
  }
}
