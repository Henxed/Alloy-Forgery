package io.wispforest.alloyforgery.compat.jei;

import io.wispforest.alloyforgery.AlloyForgery;
import io.wispforest.alloyforgery.forges.ForgeRegistry;
import io.wispforest.alloyforgery.recipe.AlloyForgeRecipe;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;

public class AlloyForgeJeiCategory implements IRecipeCategory<RecipeEntry<AlloyForgeRecipe>> {
    private final IDrawable background;
    private final IDrawable icon;

    public AlloyForgeJeiCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(142, 78);
        this.icon = guiHelper.createDrawableItemStack(
            ForgeRegistry.getControllerBlocks().isEmpty()
                ? Items.BLAST_FURNACE.getDefaultStack()
                : ForgeRegistry.getControllerBlocks().get(0).asItem().getDefaultStack()
        );
    }

    @Override
    public RecipeType<RecipeEntry<AlloyForgeRecipe>> getRecipeType() {
        return AlloyForgeryJeiPlugin.ALLOY_FORGE;
    }

    @Override
    public Text getTitle() {
        return Text.translatable("title.alloy-forgery.forge_controller");
    }

    @Override
    public @Nullable IDrawable getBackground() {
        return background;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeEntry<AlloyForgeRecipe> entry, IFocusGroup focuses) {
        var recipe = entry.value();
        var slot = 0;

        for (var ingredientEntry : recipe.getIngredientsMap().entrySet()) {
            for (var remaining = ingredientEntry.getValue(); remaining > 0; remaining -= 64) {
                var stackCount = Math.min(remaining, 64);
                var stacks = new ArrayList<ItemStack>();

                Arrays.stream(ingredientEntry.getKey().getMatchingStacks()).forEach(stack -> {
                    var copy = stack.copy();
                    copy.setCount(stackCount);
                    stacks.add(copy);
                });

                builder.addInputSlot(7 + slot % 5 * 18, 35 + slot / 5 * 18)
                    .setStandardSlotBackground()
                    .addIngredients(VanillaTypes.ITEM_STACK, stacks);
                slot++;
            }
        }

        builder.addOutputSlot(104, 38)
            .setOutputSlotBackground()
            .addItemStack(recipe.getBaseResult());
    }

    @Override
    public void draw(RecipeEntry<AlloyForgeRecipe> entry, IRecipeSlotsView recipeSlotsView, DrawContext context, double mouseX, double mouseY) {
        var textRenderer = MinecraftClient.getInstance().textRenderer;
        var recipe = entry.value();

        context.drawText(textRenderer, Text.translatable("tooltip.alloy-forgery.recipe.min_tier", recipe.getMinForgeTier()), 8, 7, 0x404040, false);
        context.drawText(textRenderer, Text.translatable("tooltip.alloy-forgery.recipe.fuel_per_tick", recipe.getFuelPerTick()), 8, 20, 0x404040, false);
    }

    @Override
    public @Nullable net.minecraft.util.Identifier getRegistryName(RecipeEntry<AlloyForgeRecipe> recipe) {
        return recipe.id();
    }
}
