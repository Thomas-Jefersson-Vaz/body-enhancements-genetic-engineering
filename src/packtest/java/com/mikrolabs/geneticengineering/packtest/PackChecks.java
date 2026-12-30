package com.mikrolabs.geneticengineering.packtest;

import static com.mikrolabs.geneticengineering.packtest.PackTest.ORIGIN;
import static com.mikrolabs.geneticengineering.packtest.PackTest.check;
import static com.mikrolabs.geneticengineering.packtest.PackTest.client;
import static com.mikrolabs.geneticengineering.packtest.PackTest.server;
import static com.mikrolabs.geneticengineering.packtest.PackTest.until;

import java.util.List;
import java.util.Set;
import java.util.concurrent.Future;

import com.enderio.enderio.api.conduits.Conduit;
import com.enderio.enderio.api.conduits.ConduitApi;
import com.enderio.enderio.api.conduits.bundle.ConduitBundle;
import com.enderio.enderio.content.conduits.type.item.ItemConduitConnectionConfig;
import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.data.Genome;
import com.mikrolabs.geneticengineering.data.ProteinData;
import com.mikrolabs.geneticengineering.item.AmpouleItem;
import com.mikrolabs.geneticengineering.item.SequenceItem;
import com.mikrolabs.geneticengineering.machine.Face;
import com.mikrolabs.geneticengineering.machine.MachineBlockEntity;
import com.mikrolabs.geneticengineering.machine.SideMode;

import appeng.api.config.Actionable;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingPlan;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import de.maxhenkel.pipez.blocks.PipeBlock;
import guideme.Guides;
import guideme.compiler.ParsedGuidePage;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** Real networks from AE2, Pipez and Ender IO around our machines. */
final class PackChecks {
    private static final Identifier SUCRASE = GeneticEngineering.id("sucrase"), GUIDE = GeneticEngineering.id("guide");
    private static final int AMPOULES = 4, IRON = 8, GOLD = 5;
    static final BlockPos AE2 = ORIGIN.offset(0, 0, 4), PIPEZ = ORIGIN.offset(0, 0, 9), ENDERIO = ORIGIN.offset(0, 0, 14);
    private static final BlockPos PROVIDER = AE2.east(3), SYNTHESIZER = AE2.east(4);

    private static List<ItemStack> ingredients;
    private static ItemStack ampoule;
    private static Future<ICraftingPlan> plan;

    private PackChecks() {}

    static void schedule() {
        server("go to the test area", 0, p -> {
            p.level().getGameRules().set(GameRules.SPAWN_MOBS, false, p.level().getServer()); // a slime killed the test player once
            p.teleportTo(p.level(), ORIGIN.getX() + 2.5, ORIGIN.getY(), ORIGIN.getZ() + .5, Set.of(), 0, 10, true);
        });
        client("JEI recipe", 60, PackChecks::jei);
        server("take an Extractor", 1, p -> p.getInventory().add(new ItemStack(ModRegistry.EXTRACTOR.get())));
        server("guide book", 20, p -> check("The first Extractor gives the guide book, once", p.getInventory().countItem(ModRegistry.GUIDE.get()) == 1,
                p.getInventory().countItem(ModRegistry.GUIDE.get())));
        client("guide in JEI", 1, () -> check("JEI lists the guide book with this mod", PackTestJei.lists(new ItemStack(ModRegistry.GUIDE.get())), ""));
        server("inject twice", 1, p -> {
            p.setData(ModRegistry.GENOME, new Genome(2, List.of()));
            for (int i = 0; i < 2; i++) AmpouleItem.create(ProteinData.of(GeneticEngineering.id("levitin"), 1), 0).finishUsingItem(p.level(), p);
        });
        server("stacked Levitin", 40, p -> {
            check("Two ampoules make Levitin II, with 75% less fall damage", Math.abs(p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) - .25) < 1e-6, p.getData(ModRegistry.GENOME));
            p.setData(ModRegistry.GENOME, Genome.EMPTY);
        });
        elements();
        PackProteins.schedule();
        client("guide pages", 1, PackChecks::guidePages);
        server("build AE2", 1, PackChecks::buildAe2);
        server("build Pipez", 1, p -> buildLine(p, PIPEZ, new ItemStack(item("pipez:item_pipe")), new ItemStack(item("pipez:energy_pipe"))));
        server("build Ender IO", 1, p -> buildLine(p, ENDERIO, conduit(p.level(), "enderio:item"), conduit(p.level(), "enderio:energy")));
        server("configure Pipez", 40, PackChecks::configurePipez);
        server("configure Ender IO", 1, PackChecks::configureEnderIo);
        server("stock AE2", 1, PackChecks::stockAe2);
        server("request ampoules", 40, PackChecks::request);
        server("submit the job", 20, PackChecks::submit);
        until("AE2 result", 90, l -> stored(l) == AMPOULES, l -> {
            check("AE2 returns every ampoule without an Import Bus", stored(l) == AMPOULES, stored(l) + " of " + AMPOULES);
            check("AE2 leaves the Sequence in the machine and nothing else", !machine(l, SYNTHESIZER).stack(MachineBlockEntity.SPECIAL).isEmpty()
                    && machine(l, SYNTHESIZER).stack(0).isEmpty() && machine(l, SYNTHESIZER).stack(1).isEmpty(), machine(l, SYNTHESIZER).items());
        });
        lineResult("Pipez", PIPEZ);
        lineResult("Ender IO", ENDERIO);
    }

    // --- JEI --------------------------------------------------------------------------------------------------------

    private static void jei() {
        ingredients = PackTestJei.synthesis(SUCRASE, RecipeIngredientRole.INPUT);
        ampoule = PackTestJei.synthesis(SUCRASE, RecipeIngredientRole.OUTPUT).getFirst();
        check("JEI gives pattern encoders only amino acids", ingredients.size() == 2 && ingredients.stream().noneMatch(s -> s.has(ModRegistry.SEQUENCE.get())), ingredients);
    }

    // --- fire, water and sight proteins, on a real player in survival ---------------------------------------------------

    private static net.minecraft.world.entity.animal.pig.Pig pig;

    static void express(ServerPlayer p, String... proteins) {
        p.setData(ModRegistry.GENOME, new Genome(6, java.util.Arrays.stream(proteins).map(n -> new Genome.Entry(
                ProteinData.of(GeneticEngineering.id(n.split(" ")[0]), Integer.parseInt(n.split(" ")[1])), 600)).toList()));
        p.setHealth(2);
        p.getFoodData().setFoodLevel(10); // too hungry to heal by itself
    }

    private static void elements() {
        server("burn", 1, p -> {
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            express(p, "salamandrin 2", "ignase 3", "opsin 3");
        });
        server("burn", 25, p -> {
            p.igniteForSeconds(10);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS, 600));
            pig = net.minecraft.world.entity.EntityType.PIG.create(p.level(), net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            pig.snapTo(p.getX() + 1, p.getY(), p.getZ());
            p.level().addFreshEntity(pig);
            p.attack(pig);
        });
        server("burned", 70, p -> {
            check("Salamandrin II heals a burning player", p.getHealth() >= 7, p.getHealth());
            check("Ignase III sets the target on fire", pig.isOnFire() || !pig.isAlive(), pig.getRemainingFireTicks());
            check("Opsin III clears Blindness and reveals creatures", !p.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS) && pig.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING), p.getActiveEffects());
            pig.discard();
            p.clearFire();
            express(p, "axolotin 1");
            set(p.level(), p.blockPosition(), Blocks.WATER);
        });
        server("bathed", 85, p -> {
            check("Axolotin heals in water", p.getHealth() >= 4 && p.getHealth() <= 8, p.getHealth());
            BlockPos at = p.blockPosition();
            for (BlockPos b : BlockPos.betweenClosed(at.offset(-8, -1, -8), at.offset(8, 1, 8))) if (p.level().getBlockState(b).is(Blocks.WATER)) set(p.level(), b, Blocks.AIR);
            p.setData(ModRegistry.GENOME, Genome.EMPTY);
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        });
    }

    // --- GuideME ----------------------------------------------------------------------------------------------------

    /** GuideME writes its errors into the page: a missing item, recipe, link or tag. */
    static void guidePages() {
        var guide = Guides.getById(GUIDE);
        var pages = guide.getPages().stream().map(ParsedGuidePage::getId).toList();
        var broken = pages.stream().filter(id -> guide.getPage(id).document().getTextContent().matches("(?s).*(mdxJsx\\w+|link|image) \\(\\d+:.*")).toList();
        check("The guide book has 8 pages without errors", pages.size() == 8 && broken.isEmpty(), pages.size() + " pages, broken: " + broken);
    }

    // --- AE2: energy, crafting storage, drive, pattern provider, synthesizer ----------------------------------------

    private static void buildAe2(ServerPlayer p) {
        ServerLevel l = p.level();
        set(l, AE2, block("ae2:creative_energy_cell"));
        set(l, AE2.east(1), block("ae2:1k_crafting_storage"));
        set(l, AE2.east(2), block("ae2:drive"));
        set(l, PROVIDER, block("ae2:pattern_provider"));
        set(l, SYNTHESIZER, ModRegistry.SYNTHESIZER.get());
        ((DriveBlockEntity) l.getBlockEntity(AE2.east(2))).getInternalInventory().addItems(new ItemStack(item("ae2:item_storage_cell_64k")));
        MachineBlockEntity machine = machine(l, SYNTHESIZER);
        machine.items().set(MachineBlockEntity.SPECIAL, ItemResource.of(SequenceItem.create(SUCRASE)), 1);
        machine.toggleEject();
        power(l, SYNTHESIZER, 40_000);
    }

    private static void stockAe2(ServerPlayer p) {
        var storage = grid(p.level()).getStorageService().getInventory();
        for (ItemStack s : ingredients) storage.insert(AEItemKey.of(s), (long) s.getCount() * AMPOULES, Actionable.MODULATE, IActionSource.empty());
        // The pattern is exactly what JEI shows, as the encoding terminal would write it.
        ItemStack pattern = PatternDetailsHelper.encodeProcessingPattern(
                ingredients.stream().map(s -> new GenericStack(AEItemKey.of(s), s.getCount())).toList(), List.of(new GenericStack(AEItemKey.of(ampoule), 1)));
        provider(p.level()).getLogic().getPatternInv().addItems(pattern);
    }

    private static void request(ServerPlayer p) {
        IActionSource source = source(p.level());
        plan = grid(p.level()).getCraftingService().beginCraftingCalculation(p.level(), () -> source, AEItemKey.of(ampoule), AMPOULES, CalculationStrategy.REPORT_MISSING_ITEMS);
    }

    private static void submit(ServerPlayer p) {
        try {
            var result = grid(p.level()).getCraftingService().submitJob(plan.get(), null, null, false, source(p.level()));
            check("AE2 accepts the job", result.successful(), result.errorCode() + ", missing " + plan.get().missingItems().keySet());
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static PatternProviderBlockEntity provider(ServerLevel l) { return (PatternProviderBlockEntity) l.getBlockEntity(PROVIDER); }

    private static IGrid grid(ServerLevel l) { return provider(l).getMainNode().getGrid(); }

    private static IActionSource source(ServerLevel l) { return IActionSource.ofMachine((IActionHost) provider(l)); }

    private static long stored(ServerLevel l) { return grid(l).getStorageService().getInventory().getAvailableStacks().get(AEItemKey.of(ampoule)); }

    // --- Pipez and Ender IO: chest, pipe, extractor, pipe, chest; power from above; Pipez also has an extra chest behind

    private static void buildLine(ServerPlayer p, BlockPos start, ItemStack itemPipe, ItemStack energyPipe) {
        ServerLevel l = p.level();
        BlockPos machine = start.east(2);
        set(l, start, Blocks.CHEST);
        set(l, machine, ModRegistry.EXTRACTOR.get());
        set(l, start.east(4), Blocks.CHEST);
        set(l, machine.above(2), block("powah:energy_cell_creative"));
        // The machine faces north, so its right is west and its left is east.
        MachineBlockEntity be = machine(l, machine);
        be.setSide(Face.RIGHT, SideMode.INPUT);
        be.setSide(Face.LEFT, SideMode.OUTPUT);
        be.setSide(Face.TOP, SideMode.ENERGY);
        be.setSide(Face.BACK, SideMode.EXTRA);
        be.setSide(Face.FRONT, SideMode.NONE);
        chest(l, start).setItem(0, new ItemStack(Items.IRON_INGOT, IRON));
        place(p, itemPipe.copy(), start.east(1), Direction.WEST);
        place(p, itemPipe.copy(), start.east(3), Direction.EAST);
        place(p, energyPipe.copy(), machine.above(), Direction.DOWN);
        if (!start.equals(PIPEZ)) return;
        set(l, machine.south(2), Blocks.CHEST);
        chest(l, machine.south(2)).setItem(0, new ItemStack(Items.GOLD_INGOT, GOLD));
        chest(l, machine.south(2)).setItem(1, new ItemStack(ModRegistry.MATRICES.getFirst().get()));
        place(p, itemPipe.copy(), machine.south(), Direction.SOUTH);
    }

    private static void configurePipez(ServerPlayer p) {
        BlockPos machine = PIPEZ.east(2);
        extract(p.level(), PIPEZ.east(1), Direction.WEST);
        extract(p.level(), PIPEZ.east(3), Direction.WEST);
        extract(p.level(), machine.above(), Direction.UP);
        extract(p.level(), machine.south(), Direction.SOUTH);
    }

    private static void extract(ServerLevel l, BlockPos pipe, Direction from) { ((PipeBlock) l.getBlockState(pipe).getBlock()).setExtracting(l, pipe, from, true); }

    private static void configureEnderIo(ServerPlayer p) {
        for (BlockPos at : List.of(ENDERIO.east(1), ENDERIO.east(3))) {
            var bundle = (ConduitBundle) p.level().getBlockEntity(at);
            var conduit = bundle.getConduits().getFirst();
            bundle.setConnectionConfig(conduit, Direction.WEST, flow((ItemConduitConnectionConfig) bundle.getConnectionConfig(conduit, Direction.WEST), false));
            bundle.setConnectionConfig(conduit, Direction.EAST, flow((ItemConduitConnectionConfig) bundle.getConnectionConfig(conduit, Direction.EAST), true));
        }
    }

    /** Copies the config with one direction and redstone ignored. By field name, because the record changes between Ender IO alphas. */
    private static ItemConduitConnectionConfig flow(ItemConduitConnectionConfig config, boolean insert) {
        try {
            var fields = ItemConduitConnectionConfig.class.getRecordComponents();
            Object[] values = new Object[fields.length];
            Class<?>[] types = new Class<?>[fields.length];
            for (int i = 0; i < fields.length; i++) {
                types[i] = fields[i].getType();
                values[i] = switch (fields[i].getName()) {
                    case "isInsert" -> insert;
                    case "isExtract" -> !insert;
                    case "extractRedstoneControl" -> java.util.Arrays.stream(types[i].getEnumConstants()).filter(c -> ((Enum<?>) c).name().contains("ALWAYS")).findFirst().orElseThrow();
                    default -> fields[i].getAccessor().invoke(config);
                };
            }
            return ItemConduitConnectionConfig.class.getDeclaredConstructor(types).newInstance(values);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void lineResult(String mod, BlockPos start) {
        Item amino = ModRegistry.AMINOS.get(Amino.STRUCTURAL).get();
        BlockPos machine = start.east(2);
        until(mod + " result", 60, l -> count(l, start.east(4), amino) == IRON, l -> {
            check(mod + " feeds the machine and takes the results", count(l, start.east(4), amino) == IRON, count(l, start.east(4), amino) + " of " + IRON);
            check(mod + " powers the machine", machine(l, machine).energy(Direction.UP).getAmountAsLong() > 0, machine(l, machine).energy(Direction.UP).getAmountAsLong() + " FE");
            if (start.equals(PIPEZ)) check("an extra face takes the matrix and refuses the gold",
                    !machine(l, machine).stack(MachineBlockEntity.MATRIX).isEmpty() && count(l, machine.south(2), Items.GOLD_INGOT) == GOLD, machine(l, machine).stack(MachineBlockEntity.MATRIX));
        });
    }

    // --- helpers ----------------------------------------------------------------------------------------------------

    static Block block(String id) { return BuiltInRegistries.BLOCK.getOptional(Identifier.parse(id)).orElseThrow(() -> new IllegalStateException("no block " + id)); }

    static Item item(String id) { return BuiltInRegistries.ITEM.getOptional(Identifier.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id)); }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ItemStack conduit(ServerLevel l, String id) {
        ResourceKey registry = ResourceKey.<Conduit<?, ?>>createRegistryKey(Identifier.parse("enderio:conduit"));
        return ConduitApi.INSTANCE.getConduitItem((Holder) l.registryAccess().lookupOrThrow(registry).get(Identifier.parse(id)).orElseThrow(), 1);
    }

    static void set(ServerLevel l, BlockPos pos, Block block) { l.setBlock(pos, block.defaultBlockState(), 3); }

    static MachineBlockEntity machine(ServerLevel l, BlockPos pos) { return (MachineBlockEntity) l.getBlockEntity(pos); }

    private static ChestBlockEntity chest(ServerLevel l, BlockPos pos) { return (ChestBlockEntity) l.getBlockEntity(pos); }

    private static int count(ServerLevel l, BlockPos pos, Item item) { return chest(l, pos).countItem(item); }

    static void power(ServerLevel l, BlockPos pos, int amount) {
        try (var tx = Transaction.openRoot()) {
            l.getCapability(Capabilities.Energy.BLOCK, pos, Direction.UP).insert(amount, tx);
            tx.commit();
        }
    }

    /** Places like a player clicking on a neighbour, because pipes and cables connect in their item code. */
    static void place(ServerPlayer p, ItemStack stack, BlockPos at, Direction towards) {
        BlockPos clicked = at.relative(towards);
        Direction face = towards.getOpposite();
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(p.level(), p, InteractionHand.MAIN_HAND, stack, new BlockHitResult(clicked.getCenter().relative(face, .5), face, clicked, false)));
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }
}
