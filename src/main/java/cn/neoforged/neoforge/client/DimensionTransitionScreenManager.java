package cn.neoforged.neoforge.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

/**
 * NeoForge 兼容层：维度切换界面管理。
 */
public final class DimensionTransitionScreenManager {
  /**
   * 维度接收界面工厂函数。
   */
  @FunctionalInterface
  public interface ReceivingLevelScreenFactory {
    /** 为给定维度创建界面；返回 {@code null} 表示走原版逻辑。 */
    Screen createScreen(Identifier dimension);
  }

  /** 为给定维度创建切换界面；没有注册时返回 {@code null}。 */
  public static Screen createScreen(Identifier dimension) {
    return null;
  }

  private DimensionTransitionScreenManager() {
  }
}
