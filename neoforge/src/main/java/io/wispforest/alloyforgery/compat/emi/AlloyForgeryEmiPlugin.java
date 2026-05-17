package io.wispforest.alloyforgery.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import io.wispforest.alloyforgery.AlloyForgeScreenHandler;
import io.wispforest.alloyforgery.AlloyForgery;
import io.wispforest.alloyforgery.forges.ForgeRegistry;
import io.wispforest.alloyforgery.recipe.AlloyForgeRecipe;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeEntry;
import net.minecraft.util.Identifier;

@EmiEntrypoint
public class AlloyForgeryEmiPlugin implements EmiPlugin {
    public static final Identifier FORGE_ID = AlloyForgery.id("alloy_forge");

    public static final EmiRecipeCategory FORGE_CATEGORY = new EmiRecipeCategory(
        FORGE_ID,
        EmiStack.of(
            ForgeRegistry.getControllerBlocks().isEmpty()
                ? Items.BLAST_FURNACE
                : ForgeRegistry.getControllerBlocks().get(0).asItem()
        )
    );

    @Override
    public void register(EmiRegistry registry) {
        AlloyForgery.LOGGER.info("Registering EMI plugin for Alloy Forgery");
        registry.addCategory(FORGE_CATEGORY);
        ForgeRegistry.getControllerBlocks().forEach(controller -> registry.addWorkstation(FORGE_CATEGORY, EmiStack.of(controller)));

        int added = 0;
        int failed = 0;
        for (RecipeEntry<AlloyForgeRecipe> entry : registry.getRecipeManager().listAllOfType(AlloyForgeRecipe.Type.INSTANCE)) {
            try {
                registry.addRecipe(new AlloyForgeryEmiRecipe(entry));
                added++;
            } catch (Throwable t) {
                failed++;
                AlloyForgery.LOGGER.error("Failed to register EMI recipe [{}]", entry.id(), t);
            }
        }
        AlloyForgery.LOGGER.info("EMI Alloy Forge recipes added: {}, failed: {}", added, failed);

        registry.addRecipeHandler(AlloyForgeScreenHandler.ALLOY_FORGE_SCREEN_HANDLER_TYPE, new AlloyForgeryEmiRecipeHandler());
    }
}
