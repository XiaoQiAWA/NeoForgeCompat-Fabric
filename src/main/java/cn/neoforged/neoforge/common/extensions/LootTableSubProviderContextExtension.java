package cn.neoforged.neoforge.common.extensions;

import java.util.List;
import net.minecraft.data.loot.LootTableSubProvider;
import cn.neoforged.neoforge.common.conditions.ICondition;
import cn.neoforged.neoforge.common.data.ConditionalLootTableSubProviderContext;

public interface LootTableSubProviderContextExtension {
    /// Builds a wrapper around this context that adds the provided conditions to all loot tables registered to this context.
    default LootTableSubProvider.Context withConditions(List<ICondition> conditions) {
        return conditions.isEmpty() ? self() : new ConditionalLootTableSubProviderContext(self(), conditions);
    }

    private LootTableSubProvider.Context self() {
        return (LootTableSubProvider.Context) this;
    }
}
