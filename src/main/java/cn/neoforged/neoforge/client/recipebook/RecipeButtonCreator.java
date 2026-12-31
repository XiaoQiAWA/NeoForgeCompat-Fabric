package cn.neoforged.neoforge.client.recipebook;

import java.util.function.Predicate;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import net.minecraft.client.gui.screens.recipebook.SlotSelectTime;

@FunctionalInterface
public interface RecipeButtonCreator {
    /// Creates a new recipe button.
    RecipeButton create(SlotSelectTime slotSelectTime, RecipeBookComponent.RecipePlacer recipePlacer, Predicate<RecipeButton> tryOpenOverlay);
}
