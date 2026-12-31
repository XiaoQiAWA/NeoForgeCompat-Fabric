package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import cn.neoforged.fml.loading.FMLEnvironment;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.components.debug.DebugScreenProfile;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.slf4j.Logger;

/**
 * NeoForge 兼容层：在调试屏幕条目列表初始化时触发，允许向调试档案追加模组条目。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public final class AppendDebugScreenProfilesEvent extends Event implements IModBusEvent {
    private final Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> defaultProfile;
    private final Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> performanceProfile;

    public AppendDebugScreenProfilesEvent(Map<DebugScreenProfile, Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> profiles) {
        // 原版为不可变映射，这里复制为可变以允许自定义条目加入
        this.defaultProfile = new HashMap<>(profiles.get(DebugScreenProfile.DEFAULT));
        this.performanceProfile = new HashMap<>(profiles.get(DebugScreenProfile.PERFORMANCE));
    }

    /** 将给定条目加入指定档案；重复加入会抛出异常。 */
    public void includeInProfile(ResourceKey<DebugScreenEntry> id, DebugScreenProfile profile, DebugScreenEntryStatus profileStatus) {
        if (getProfileMap(profile).putIfAbsent(id, profileStatus) != null) {
            throw new IllegalStateException("Duplicate DebugScreenEntry " + profile.getSerializedName() + "-profile inclusion: " + id);
        }
    }

    /** {@return 给定条目是否已包含在指定档案中} */
    public boolean isIncludedInProfile(ResourceKey<DebugScreenEntry> id, DebugScreenProfile profile) {
        return getProfileMap(profile).containsKey(id);
    }

    private Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus> getProfileMap(DebugScreenProfile profile) {
        return switch (profile) {
            case DEFAULT -> defaultProfile;
            case PERFORMANCE -> performanceProfile;
        };
    }

    /** 校验两个档案后返回不可变的档案映射。 */
    public Map<DebugScreenProfile, Map<ResourceKey<DebugScreenEntry>, DebugScreenEntryStatus>> validateProfiles() {
        var defaultError = validateProfile(DebugScreenProfile.DEFAULT);
        var performanceError = validateProfile(DebugScreenProfile.PERFORMANCE);

        if (defaultError != null && performanceError != null) {
            var error = new IllegalStateException("Fatal errors occurred while validating DebugScreenProfiles");
            error.addSuppressed(defaultError);
            error.addSuppressed(performanceError);
            throw error;
        } else if (defaultError != null) {
            throw defaultError;
        } else if (performanceError != null) {
            throw performanceError;
        }

        return Map.of(
                DebugScreenProfile.DEFAULT, Map.copyOf(defaultProfile),
                DebugScreenProfile.PERFORMANCE, Map.copyOf(performanceProfile));
    }

    private IllegalStateException validateProfile(DebugScreenProfile profile) {
        var profileMap = getProfileMap(profile);
        var invalidIds = profileMap.keySet().stream()
                .filter(id -> !BuiltInClientRegistries.DEBUG_SCREEN_ENTRY.registryKeySet().contains(id))
                .collect(Collectors.toSet());

        if (!invalidIds.isEmpty()) {
            Logger logger = LogUtils.getLogger();

            logger.error("Found {} unregistered debug entries in profile: {}", invalidIds.size(), profile.getSerializedName());
            logger.error("Unregistered debug entries: {}", invalidIds.stream().map(ResourceKey::identifier).map(Identifier::toString).collect(Collectors.joining(",", "[", "]")));

            // 开发环境直接抛错，确保条目已正确注册
            if (!FMLEnvironment.production) {
                return new IllegalStateException("Fatal error occurred while validating DebugScreenProfile: " + profile.getSerializedName());
            }
        }

        return null;
    }
}
