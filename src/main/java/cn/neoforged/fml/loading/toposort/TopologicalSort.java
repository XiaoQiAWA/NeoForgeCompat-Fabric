package cn.neoforged.fml.loading.toposort;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** NeoForge 兼容层：拓扑排序（Kahn 算法）。 */
public final class TopologicalSort {
  private TopologicalSort() {
  }

  /**
   * 对节点做稳定拓扑排序。
   *
   * @param nodes          节点列表
   * @param edgeExtractor  节点 -> 该节点依赖（先于它）的节点集合
   */
  public static <T> List<T> sort(Iterable<T> nodes, Function<T, Set<T>> edgeExtractor) {
    List<T> order = new ArrayList<>();
    Map<T, Integer> inDegree = new HashMap<>();
    Map<T, Set<T>> edges = new HashMap<>();
    Set<T> known = new HashSet<>();
    for (T node : nodes) {
      known.add(node);
    }
    for (T node : nodes) {
      Set<T> deps = edgeExtractor.apply(node);
      deps.removeIf(d -> !known.contains(d));
      edges.put(node, deps);
      inDegree.merge(node, 0, Integer::sum);
      for (T dep : deps) {
        inDegree.merge(dep, 1, Integer::sum);
      }
    }
    // 稳定：按插入顺序选择零入度节点
    List<T> ready = new ArrayList<>();
    for (T node : nodes) {
      if (inDegree.getOrDefault(node, 0) == 0) {
        ready.add(node);
      }
    }
    while (!ready.isEmpty()) {
      T node = ready.remove(0);
      order.add(node);
      for (T dependent : nodes) {
        Set<T> deps = edges.getOrDefault(dependent, Set.of());
        if (deps.contains(node)) {
          int left = inDegree.merge(dependent, -1, Integer::sum);
          if (left == 0) {
            ready.add(dependent);
          }
        }
      }
    }
    if (order.size() != inDegree.size()) {
      throw new IllegalStateException("Cycle detected in topological sort");
    }
    return order;
  }
}