package org.apache.maven.artifact.versioning;

/**
 * NeoForge 兼容层：Maven 版本范围判断桩。
 *
 * <p>Fabric 上仅支持精确版本与 "任意版本" 的简单匹配。</p>
 */
public class ArtifactVersion {
  private final String label;
  private final ComparableVersion version;

  public ArtifactVersion(String label, String version) {
    this.label = label;
    this.version = new ComparableVersion(version);
  }

  public static ArtifactVersion newArtifactVersion(String version) {
    return new ArtifactVersion("", version);
  }

  public String getLabel() {
    return label;
  }

  public ComparableVersion getComparableVersion() {
    return version;
  }

  @Override
  public String toString() {
    return version.toString();
  }

  public boolean containsVersion(ArtifactVersion other) {
    return version.compareTo(other.version) == 0;
  }
}