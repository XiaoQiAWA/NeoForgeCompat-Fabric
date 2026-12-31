package cn.neoforged.neoforge.registries.holdersets;

/**
 * NeoForge 兼容层：HolderSet 的序列化类型。
 *
 * <p>NeoForge 把该枚举挂在原版 HolderSet 上；兼容层作为同包顶级类型提供。</p>
 */
public enum SerializationType {
  /** 序列化为字符串（单个标签键）。 */
  STRING,
  /** 序列化为列表（多个 id）。 */
  LIST,
  /** 序列化为对象（自定义 HolderSet）。 */
  OBJECT,
  /** 未知/混合类型。 */
  UNKNOWN
}
