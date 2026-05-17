package io.wispforest.alloyforgery.compat.emi;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import io.wispforest.alloyforgery.recipe.AlloyForgeRecipe;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

public class AlloyForgeryEmiRecipe implements EmiRecipe {
    private final RecipeEntry<AlloyForgeRecipe> entry;
    private final List<EmiIngredient> inputs;
    private final List<EmiStack> outputs;
    private final Identifier id;

    public AlloyForgeryEmiRecipe(RecipeEntry<AlloyForgeRecipe> entry) {
        this.entry = entry;
        this.id = entry.value().secondaryID().orElse(entry.id());

        this.inputs = new ArrayList<>();
        entry.value().getIngredientsMap().forEach((ingredient, count) -> inputs.add(EmiIngredient.of(ingredient, count)));

        this.outputs = List.of(EmiStack.of(entry.value().getBaseResult()));
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return AlloyForgeryEmiPlugin.FORGE_CATEGORY;
    }

    @Override
    public Identifier getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return 142;
    }

    @Override
    public int getDisplayHeight() {
        return 78;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        var recipe = entry.value();

        widgets.addText(Text.translatable("tooltip.alloy-forgery.recipe.min_tier", recipe.getMinForgeTier()).asOrderedText(), 8, 7, 0x404040, false);
        widgets.addText(Text.translatable("tooltip.alloy-forgery.recipe.fuel_per_tick", recipe.getFuelPerTick()).asOrderedText(), 8, 20, 0x404040, false);

        for (int i = 0; i < inputs.size(); i++) {
            int x = 7 + i % 5 * 18;
            int y = 35 + i / 5 * 18;
            widgets.addSlot(inputs.get(i), x, y);
        }

        widgets.addSlot(outputs.get(0), 104, 38).recipeContext(this);
    }
}
