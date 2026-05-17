package io.wispforest.alloyforgery.compat.jei;

import io.wispforest.alloyforgery.AlloyForgery;
import io.wispforest.alloyforgery.forges.ForgeRegistry;
import io.wispforest.alloyforgery.recipe.AlloyForgeRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.MinecraftClient;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.util.Identifier;
import io.wispforest.alloyforgery.client.AlloyForgeScreen;

@JeiPlugin
public class AlloyForgeryJeiPlugin implements IModPlugin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static final RecipeType<RecipeEntry<AlloyForgeRecipe>> ALLOY_FORGE =
        RecipeType.create(AlloyForgery.MOD_ID, "alloy_forge", (Class) RecipeEntry.class);

    @Override
    public Identifier getPluginUid() {
        return AlloyForgery.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new AlloyForgeJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var world = MinecraftClient.getInstance().world;
        if (world == null) return;

        registration.addRecipes(ALLOY_FORGE, world.getRecipeManager().listAllOfType(AlloyForgeRecipe.Type.INSTANCE));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        ForgeRegistry.getControllerBlocks().forEach(block -> registration.addRecipeCatalyst(block, ALLOY_FORGE));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(AlloyForgeScreen.class, 143, 21, 20, 22, ALLOY_FORGE);
    }
}
