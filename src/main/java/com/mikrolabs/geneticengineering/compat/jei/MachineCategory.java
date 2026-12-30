package com.mikrolabs.geneticengineering.compat.jei;

import com.mikrolabs.geneticengineering.compat.jei.GeneticEngineeringJei.Display;
import com.mikrolabs.geneticengineering.core.Balance;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

final class MachineCategory implements IRecipeCategory<Display> {
    private final IRecipeType<Display> type;
    private final Component title;
    private final IDrawable icon;

    MachineCategory(IGuiHelper gui, IRecipeType<Display> type, Block machine) {
        this.type = type;
        this.title = machine.getName();
        this.icon = gui.createDrawableItemLike(machine);
    }

    @Override public IRecipeType<Display> getRecipeType() { return type; }

    @Override public Component getTitle() { return title; }

    @Override public int getWidth() { return 160; }

    @Override public int getHeight() { return 36; }

    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Display recipe, IFocusGroup focuses) {
        int x = 1;
        for (var options : recipe.inputs()) {
            // The sequence is reusable; as an input, AE2 patterns made from JEI would ask for a new one per ampoule.
            var role = type == GeneticEngineeringJei.SYNTHESIS && x == 1 ? RecipeIngredientRole.CRAFTING_STATION : RecipeIngredientRole.INPUT;
            builder.addSlot(role, x, 1).setStandardSlotBackground().addItemStacks(options);
            x += 18;
        }
        builder.addSlot(RecipeIngredientRole.OUTPUT, 139, 1).setStandardSlotBackground().add(recipe.output());
    }

    @Override
    public void draw(Display recipe, IRecipeSlotsView slots, GuiGraphicsExtractor g, double mouseX, double mouseY) {
        int energy = type == GeneticEngineeringJei.EXTRACTION ? Balance.extractionEnergy(recipe.tier()) : Balance.energy(recipe.tier());
        String cost = String.format("%,d", energy);
        // The matrix, not the tier: every metal is tier 1, however rare, because the tier belongs to the amino acid family.
        var text = recipe.tier() == 1 ? Component.translatable("jei.geneticengineering.requirements.none", cost)
                : Component.translatable("jei.geneticengineering.requirements", Component.translatable("enchantment.level." + (recipe.tier() - 1)), cost);
        g.text(Minecraft.getInstance().font, text, 1, 24, 0xFF606060, false);
    }
}
