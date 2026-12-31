package cn.neoforged.neoforge.resource;

import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.AbstractPackMetadataResources;
import net.minecraft.server.packs.OverlayedPackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.util.FileUtil;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * NeoForge 兼容层：把一个目录/压缩包内容暴露为资源包。
 *
 * <p>原版基于 FML 的 {@code JarContents} 抽象；Fabric 侧没有对应物，这里以
 * {@link Path} 为内容源（模组 jar 会被 Fabric 解包或直接以文件路径提供），
 * 保持类名、构造签名与资源包语义不变。</p>
 */
public class JarContentsPackResources extends AbstractPackMetadataResources implements PackResources {
    static final Logger LOGGER = LogUtils.getLogger();
    private final Path root;
    private final String prefix;

    public JarContentsPackResources(PackLocationInfo locationInfo, Path contents, String prefix) {
        super(locationInfo);
        this.root = contents;
        this.prefix = prefix;
    }

    private static String getPathFromLocation(PackType packType, Identifier location) {
        return String.format(Locale.ROOT, "%s/%s/%s", packType.getDirectory(), location.getNamespace(), location.getPath());
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... pathSegments) {
        return this.getResource(String.join("/", pathSegments));
    }

    @Override
    public IoSupplier<InputStream> getResource(PackType packType, Identifier location) {
        return this.getResource(getPathFromLocation(packType, location));
    }

    private String addPrefix(String location) {
        return this.prefix.isEmpty() ? location : this.prefix + "/" + location;
    }

    @Nullable
    private IoSupplier<InputStream> getResource(String relativePath) {
        var resource = this.root.resolve(this.addPrefix(relativePath));
        return Files.isRegularFile(resource) ? IoSupplier.create(resource) : null;
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        Set<String> namespaces = Sets.newHashSet();
        String prefix = this.addPrefix(packType.getDirectory() + "/");
        var dir = this.root.resolve(prefix);
        if (!Files.isDirectory(dir)) {
            return namespaces;
        }
        try (Stream<Path> stream = Files.list(dir)) {
            stream.filter(Files::isDirectory).forEach(p -> {
                var namespace = p.getFileName().toString();
                if (Identifier.isValidNamespace(namespace)) {
                    namespaces.add(namespace);
                } else {
                    LOGGER.warn("Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", namespace, this.root);
                }
            });
        } catch (Exception e) {
            LOGGER.warn("Failed to list namespaces in pack {}", this.root, e);
        }
        return namespaces;
    }

    @Override
    public void close() {
        // 资源包不拥有模组文件
    }

    @Override
    public void listResources(PackType packType, String namespace, String prefix, PackResources.ResourceOutput output) {
        String s = this.addPrefix(packType.getDirectory() + "/" + namespace + "/");
        String s1 = s + prefix + "/";
        var dir = this.root.resolve(s1);
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            stream.filter(Files::isRegularFile).forEach(p -> {
                String s3 = this.root.resolve(s).relativize(p).toString().replace('\\', '/');
                Identifier resourcelocation = Identifier.tryBuild(namespace, s3);
                if (resourcelocation != null) {
                    output.accept(resourcelocation, IoSupplier.create(p));
                } else {
                    LOGGER.warn("Invalid path in datapack: {}:{}, ignoring", namespace, s3);
                }
            });
        } catch (Exception e) {
            LOGGER.warn("Failed to list resources in pack {}", this.root, e);
        }
    }

    /** 基于路径的资源包供应商。 */
    public static class JarContentsResourcesSupplier implements Pack.ResourcesSupplier {
        private final Path contents;
        private final String prefix;

        public JarContentsResourcesSupplier(Path contents) {
            this(contents, "");
        }

        public JarContentsResourcesSupplier(Path contents, String prefix) {
            this.contents = contents;
            while (prefix.endsWith("/")) {
                prefix = prefix.substring(0, prefix.length() - 1);
            }
            this.prefix = FileUtil.normalizeResourcePath(prefix);
        }

        @Override
        public PackResources openMetadata(PackLocationInfo locationInfo) {
            return new JarContentsPackResources(locationInfo, contents, prefix);
        }

        @Override
        public Stream<PackResources> openResources(PackLocationInfo locationInfo, Pack.Metadata metadata) {
            PackResources packresources = new JarContentsPackResources(locationInfo, contents, prefix);
            List<String> overlays = metadata.overlays();
            if (overlays.isEmpty()) {
                return Stream.of(packresources);
            } else {
                List<PackResources> effectiveOverlays = new ArrayList<>(overlays.size());
                for (String s : overlays) {
                    effectiveOverlays.add(new JarContentsPackResources(locationInfo, contents, s));
                }
                return Stream.of(new OverlayedPackResources(packresources, effectiveOverlays));
            }
        }
    }
}