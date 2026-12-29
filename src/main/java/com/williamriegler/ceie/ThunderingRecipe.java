package com.williamriegler.ceie;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public final class ThunderingRecipe extends StandardProcessingRecipe<SingleRecipeInput> {
    public ThunderingRecipe(ProcessingRecipeParams params) {
        super(ExpansionRecipes.THUNDERING, params);
    }

    @Override
    protected int getMaxInputCount() { return 1; }

    @Override
    protected int getMaxOutputCount() { return 1; }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return !getIngredients().isEmpty() && getIngredients().getFirst().test(input.item());
    }
}
