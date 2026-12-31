package cn.neoforged.neoforge.client.event;

import cn.neoforged.bus.api.Event;
import cn.neoforged.fml.event.IModBusEvent;
import cn.neoforged.neoforge.client.RecipeBookManager;
import cn.neoforged.neoforge.client.recipebook.RecipeDisplayResultIdExtractor;
import cn.neoforged.neoforge.client.recipebook.RecipeDisplayResultTooltipExtractor;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategory;

/**
 * NeoForge 兼容层：注册可搜索的 {@link ExtendedRecipeBookCategory} 的事件（原版 SearchRecipeBookCategory 的模组等价物）。
 *
 * <p>在模组事件总线上、仅逻辑客户端触发。</p>
 */
public class RegisterRecipeBookSearchCategoriesEvent extends Event implements IModBusEvent {
    private final Map<ExtendedRecipeBookCategory, List<RecipeBookCategory>> categories;
    private final List<RecipeBookManager.RecipeDisplayResultInfo> recipeDisplaySearchInfo;

    public RegisterRecipeBookSearchCategoriesEvent(Map<ExtendedRecipeBookCategory, List<RecipeBookCategory>> categories,
            List<RecipeBookManager.RecipeDisplayResultInfo> recipeDisplaySearchInfo) {
        this.categories = categories;
        this.recipeDisplaySearchInfo = recipeDisplaySearchInfo;
    }

    /** 注册一个搜索类别及其包含的原版配方书类别。 */
    public void register(ExtendedRecipeBookCategory searchCategory, RecipeBookCategory... includedCategories) {
        if (includedCategories.length == 0) {
            throw new IllegalArgumentException("Forgot to register included categories.");
        }
        if (categories.containsKey(searchCategory)) {
            throw new IllegalArgumentException("Duplicate registration of search category " + searchCategory);
        }
        categories.put(searchCategory, List.of(includedCategories));
    }

    /**
     * 注册配方结果索引器，使搜索索引可以包含物品之外的结果元素。
     *
     * @param tooltipExtractor 从结果显示中提取提示文本的逻辑
     * @param idExtractor      从结果显示中提取元素 id 的逻辑
     */
    public void registerResultIndexer(RecipeDisplayResultTooltipExtractor tooltipExtractor, RecipeDisplayResultIdExtractor idExtractor) {
        recipeDisplaySearchInfo.add(new RecipeBookManager.RecipeDisplayResultInfo(tooltipExtractor, idExtractor));
    }
}
