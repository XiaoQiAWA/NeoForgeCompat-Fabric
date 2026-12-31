package cn.neoforged.fml.classloading.transformation;

/** NeoForge 兼容层：类转换统计桩（Fabric 无字节码转换层）。 */
public record ClassTransformStatistics(int transformedClasses, int totalTransformations) {
  public static final ClassTransformStatistics EMPTY = new ClassTransformStatistics(0, 0);

  public ClassTransformStatistics add(int classes, int transformations) {
    return new ClassTransformStatistics(transformedClasses + classes, totalTransformations + transformations);
  }
}