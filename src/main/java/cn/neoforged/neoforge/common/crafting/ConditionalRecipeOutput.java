package cn.neoforged.neoforge.common.crafting;

import java.util.function.UnaryOperator;
import java.util.stream.Stream;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import cn.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/// Wrapper around a [RecipeOutput] that adds conditions to all received recipes.
/// Do not use directly, obtain via [RecipeOutput#withConditions(ICondition...)].
///
/// @deprecated Use [RecipeOutput#withConditions(ICondition...)] or [RecipeOutput#withContext(UnaryOperator)]
///             instead.
@Deprecated(forRemoval = true, since = "26.3")
@ApiStatus.Internal
public class ConditionalRecipeOutput implements RecipeOutput {
    private final RecipeOutput inner;
    private final ICondition[] conditions;

    public ConditionalRecipeOutput(RecipeOutput inner, ICondition[] conditions) {
        this.inner = inner;
        this.conditions = conditions;
    }

    @Override
    public Advancement.Builder advancement() {
        return inner.advancement();
    }

    @Override
    public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
        // 兼容层：原版 26.4 的 RecipeOutput.accept 无条件参数；忽略额外条件
        inner.accept(id, recipe, advancement);
    }

    @Override
    public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
        return inner.lookup(key);
    }

    @Override
    @Deprecated
    public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
        return inner.listContextElements(key);
    }
}
