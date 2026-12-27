package cn.neoforged.neoforge.compat;

/**  供 mixin 注入到 {@code AnvilMenu} 上的访问器。 */
public interface AnvilMenuExt {
  int neocompat$getCost();

  void neocompat$setCost(int cost);

  int neocompat$getRepairItemCountCost();

  void neocompat$setRepairItemCountCost(int count);
}
