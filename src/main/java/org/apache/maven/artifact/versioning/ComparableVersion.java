package org.apache.maven.artifact.versioning;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * NeoForge 兼容层：Maven 版本比较实现。
 *
 * <p>按点分段比较，数字段按数值比较，非数字段按字典序。</p>
 */
public class ComparableVersion implements Comparable<ComparableVersion> {
  private final String value;
  private final List<Object> parts = new ArrayList<>();

  public ComparableVersion(String version) {
    this.value = version == null ? "" : version.trim();
    parse(this.value);
  }

  private void parse(String version) {
    for (String segment : version.split("\\.")) {
      String s = segment.trim();
      if (s.isEmpty()) {
        continue;
      }
      try {
        parts.add(new BigInteger(s));
      } catch (NumberFormatException e) {
        parts.add(s);
      }
    }
  }

  @Override
  public int compareTo(ComparableVersion other) {
    int n = Math.max(parts.size(), other.parts.size());
    for (int i = 0; i < n; i++) {
      Object a = i < parts.size() ? parts.get(i) : BigInteger.ZERO;
      Object b = i < other.parts.size() ? other.parts.get(i) : BigInteger.ZERO;
      int cmp = comparePart(a, b);
      if (cmp != 0) {
        return cmp;
      }
    }
    return 0;
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  private static int comparePart(Object a, Object b) {
    if (a instanceof BigInteger na && b instanceof BigInteger nb) {
      return na.compareTo(nb);
    }
    if (a instanceof BigInteger) {
      return 1;
    }
    if (b instanceof BigInteger) {
      return -1;
    }
    return ((Comparable) String.valueOf(a)).compareTo(String.valueOf(b));
  }

  @Override
  public boolean equals(Object obj) {
    return obj instanceof ComparableVersion other && compareTo(other) == 0;
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }

  @Override
  public String toString() {
    return value;
  }
}