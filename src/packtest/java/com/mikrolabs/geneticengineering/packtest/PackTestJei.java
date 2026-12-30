package com.mikrolabs.geneticengineering.packtest;

import java.util.List;

import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.compat.jei.GeneticEngineeringJei.Display;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Reads our recipes the way pattern encoders do: through the JEI slots and their roles. */
@JeiPlugin
public final class PackTestJei implements IModPlugin {
    static IJeiRuntime runtime;

    @Override
    public Identifier getPluginUid() { return Identifier.fromNamespaceAndPath(PackTest.MOD_ID, "jei"); }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jei) { runtime = jei; }

    static IRecipeType<Display> type(String name) {
        return runtime.getRecipeManager().getRecipeType(GeneticEngineering.id(name), Display.class).orElseThrow();
    }

    static boolean lists(ItemStack stack) {
        return runtime.getIngredientManager().getAllIngredients(mezz.jei.api.constants.VanillaTypes.ITEM_STACK).stream().anyMatch(s -> ItemStack.isSameItemSameComponents(s, stack));
    }

    /** What an encoder would write in the pattern for the synthesis of this protein. */
    static List<ItemStack> synthesis(Identifier protein, RecipeIngredientRole role) {
        var recipes = runtime.getRecipeManager();
        var type = type("synthesis");
        Display recipe = recipes.createRecipeLookup(type).get()
                .filter(d -> d.output().get(ModRegistry.PROTEIN.get()).protein().equals(protein)).findFirst().orElseThrow();
        IRecipeSlotsView slots = recipes.createRecipeLayoutDrawable(recipes.getRecipeCategory(type), recipe,
                runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup()).orElseThrow().getRecipeSlotsView();
        return slots.getSlotViews(role).stream().map(s -> s.getDisplayedItemStack().orElseThrow().copy()).toList();
    }
}
