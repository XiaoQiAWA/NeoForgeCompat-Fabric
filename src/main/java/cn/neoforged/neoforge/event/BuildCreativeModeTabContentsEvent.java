package cn.neoforged.neoforge.event;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTabOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import cn.neoforged.bus.api.Event;

/**
 * NeoForge 兼容层：创造模式标签页内容构建事件。
 *
 * <p>Fabric 上由 {@code CreativeTabBridge} 通过 {@code CreativeModeTabEvents.MODIFY_OUTPUT_ALL} 触发。
 * Fabric 的输出对象支持在指定物品前后插入，这里把 NeoForge 的插入/查询接口转发过去。</p>
 */
public class BuildCreativeModeTabContentsEvent extends Event implements CreativeModeTab.Output {
  private final ResourceKey<CreativeModeTab> tabKey;
  private final CreativeModeTab.Output output;
  private final CreativeModeTab.ItemDisplayParameters parameters;
  private final FabricCreativeModeTabOutput fabricOutput;

  public BuildCreativeModeTabContentsEvent(ResourceKey<CreativeModeTab> tabKey, CreativeModeTab.Output output,
                                           CreativeModeTab.ItemDisplayParameters parameters) {
    this.tabKey = tabKey;
    this.output = output;
    this.parameters = parameters;
    this.fabricOutput = output instanceof FabricCreativeModeTabOutput fabric ? fabric : null;
  }

  public ResourceKey<CreativeModeTab> getTabKey() {
    return tabKey;
  }

  public FeatureFlagSet getFlags() {
    return parameters == null ? FeatureFlagSet.of() : parameters.enabledFeatures();
  }

  public CreativeModeTab.ItemDisplayParameters getParameters() {
    return parameters;
  }

  public boolean hasPermissions() {
    return parameters != null && parameters.hasPermissions();
  }

  /** 返回当前父标签页（显示列表）中的条目。 */
  public Set<ItemStack> getParentEntries() {
    Set<ItemStack> entries = ItemStackLinkedSet.createTypeAndComponentsSet();
    if (fabricOutput != null) {
      entries.addAll(fabricOutput.getDisplayStacks());
    }
    return Collections.unmodifiableSet(entries);
  }

  /** 返回当前搜索标签页中的条目。 */
  public Set<ItemStack> getSearchEntries() {
    Set<ItemStack> entries = ItemStackLinkedSet.createTypeAndComponentsSet();
    if (fabricOutput != null) {
      entries.addAll(fabricOutput.getSearchTabStacks());
    }
    return Collections.unmodifiableSet(entries);
  }

  @Override
  public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
    output.accept(stack, visibility);
  }

  /** 在指定条目之前插入新条目。 */
  public void insertBefore(ItemStack existingEntry, ItemStack newEntry, CreativeModeTab.TabVisibility visibility) {
    if (fabricOutput != null) {
      fabricOutput.insertBefore(existingEntry, List.of(newEntry), visibility);
    } else {
      output.accept(newEntry, visibility);
    }
  }

  /** 在指定条目之后插入新条目。 */
  public void insertAfter(ItemStack existingEntry, ItemStack newEntry, CreativeModeTab.TabVisibility visibility) {
    if (fabricOutput != null) {
      fabricOutput.insertAfter(existingEntry, List.of(newEntry), visibility);
    } else {
      output.accept(newEntry, visibility);
    }
  }

  /** 在标签页开头插入新条目。 */
  public void insertFirst(ItemStack newEntry, CreativeModeTab.TabVisibility visibility) {
    if (fabricOutput != null) {
      fabricOutput.prepend(newEntry, visibility);
    } else {
      output.accept(newEntry, visibility);
    }
  }
}
