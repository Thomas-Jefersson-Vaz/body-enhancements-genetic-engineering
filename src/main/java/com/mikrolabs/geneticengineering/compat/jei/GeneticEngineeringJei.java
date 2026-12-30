package com.mikrolabs.geneticengineering.compat.jei;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.client.MachineScreen;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.data.Extraction;
import com.mikrolabs.geneticengineering.data.Protein;
import com.mikrolabs.geneticengineering.data.ProteinData;
import com.mikrolabs.geneticengineering.item.AminoItem;
import com.mikrolabs.geneticengineering.item.AmpouleItem;
import com.mikrolabs.geneticengineering.item.SequenceItem;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IRecipesGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

@JeiPlugin
public final class GeneticEngineeringJei implements IModPlugin {
    /** Every machine recipe has the same shape: inputs, one output and a tier. */
    public record Display(List<List<ItemStack>> inputs, ItemStack output, int tier) {}

    static final IRecipeType<Display> EXTRACTION = IRecipeType.create(GeneticEngineering.MOD_ID, "extraction", Display.class);
    static final IRecipeType<Display> SEQUENCING = IRecipeType.create(GeneticEngineering.MOD_ID, "sequencing", Display.class);
    static final IRecipeType<Display> SYNTHESIS = IRecipeType.create(GeneticEngineering.MOD_ID, "synthesis", Display.class);

    @Override
    public Identifier getPluginUid() { return GeneticEngineering.id("jei"); }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModRegistry.AMPOULE.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) { return stack.get(ModRegistry.PROTEIN.get()); }
        });
        for (var amino : ModRegistry.AMINOS.values()) registration.registerSubtypeInterpreter(amino.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) { return stack.get(ModRegistry.LEVEL.get()); }
        });
        registration.registerSubtypeInterpreter(ModRegistry.SEQUENCE_ITEM.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) { return stack.get(ModRegistry.SEQUENCE.get()); }
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new MachineCategory(gui, EXTRACTION, ModRegistry.EXTRACTOR.get()),
                new MachineCategory(gui, SEQUENCING, ModRegistry.SEQUENCER.get()),
                new MachineCategory(gui, SYNTHESIS, ModRegistry.SYNTHESIZER.get()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(EXTRACTION, ModRegistry.EXTRACTOR.get());
        registration.addCraftingStation(SEQUENCING, ModRegistry.SEQUENCER.get());
        registration.addCraftingStation(SYNTHESIS, ModRegistry.SYNTHESIZER.get());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<MachineScreen>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(MachineScreen screen) { return screen.extraAreas(); }

            /** Clicking the chamber opens the recipes; the screen itself draws the tooltip. */
            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(MachineScreen screen, double mouseX, double mouseY) {
                IRecipeType<Display> type = switch (screen.getMenu().kind()) {
                    case EXTRACTOR -> EXTRACTION;
                    case SEQUENCER -> SEQUENCING;
                    case SYNTHESIZER -> SYNTHESIS;
                };
                return List.of(new IGuiClickableArea() {
                    @Override public Rect2i getArea() { return MachineScreen.chamber(); }

                    @Override public boolean isTooltipEnabled() { return false; }

                    @Override public void onClick(IFocusFactory focus, IRecipesGui gui) { gui.showTypes(List.of(type)); }
                });
            }
        });
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        // Extraction: one page per family and yield, cycling through every matching item.
        List<Display> extraction = new ArrayList<>();
        for (Amino amino : Amino.values()) {
            for (int level = 1; level <= Balance.MAX_POTENCY; level++) for (int yield = 1; yield <= 64; yield++) {
                List<ItemStack> sources = new ArrayList<>();
                for (Item item : BuiltInRegistries.ITEM) {
                    ItemStack stack = new ItemStack(item);
                    Extraction ex = Extraction.of(stack);
                    if (ex != null && ex.equals(new Extraction(amino, yield, level))) sources.add(stack);
                }
                if (!sources.isEmpty())
                    extraction.add(new Display(List.of(sources), AminoItem.create(amino, level, yield), new Extraction(amino, yield, level).tier()));
            }
        }
        registration.addRecipes(EXTRACTION, extraction);

        var level = Minecraft.getInstance().level;
        if (level == null) return;
        List<Display> sequencing = new ArrayList<>(), synthesis = new ArrayList<>();
        level.registryAccess().lookupOrThrow(Protein.KEY).listElements().forEach(h -> {
            Protein p = h.value();
            Identifier id = h.key().identifier();
            List<ItemStack> sources = new ArrayList<>();
            BuiltInRegistries.ITEM.getTagOrEmpty(p.source()).forEach(i -> sources.add(new ItemStack(i.value())));
            if (sources.isEmpty()) return; // the mod that provides the source is not installed
            ItemStack sequence = SequenceItem.create(id);
            sequencing.add(new Display(List.of(sources, List.of(new ItemStack(ModRegistry.TEMPLATE.get()))), sequence, p.tier()));

            for (int l = 1; l <= Balance.MAX_POTENCY; l++) {
                int potency = l;
                List<List<ItemStack>> inputs = new ArrayList<>();
                inputs.add(List.of(sequence));
                p.sequence().forEach((a, n) -> inputs.add(List.of(AminoItem.create(a, potency, n))));
                synthesis.add(new Display(inputs, AmpouleItem.create(ProteinData.of(id, l), 0xFF000000 | p.color()), Balance.workTier(p.tier(), l)));
            }
        });
        registration.addRecipes(SEQUENCING, sequencing);
        registration.addRecipes(SYNTHESIS, synthesis);

        registration.addItemStackInfo(new ItemStack(ModRegistry.TEMPLATE.get()), Component.translatable("jei.geneticengineering.de_novo"));
        registration.addItemStackInfo(new ItemStack(ModRegistry.GRAFT_VECTOR.get()), Component.translatable("jei.geneticengineering.modifier"));
    }
}
