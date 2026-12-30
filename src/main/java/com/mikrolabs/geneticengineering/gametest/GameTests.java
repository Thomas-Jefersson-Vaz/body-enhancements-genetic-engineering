package com.mikrolabs.geneticengineering.gametest;

import java.util.Map;
import java.util.function.Consumer;

import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.data.Extraction;
import com.mikrolabs.geneticengineering.data.Genome;
import com.mikrolabs.geneticengineering.data.Protein;
import com.mikrolabs.geneticengineering.data.ProteinData;
import com.mikrolabs.geneticengineering.item.AminoItem;
import com.mikrolabs.geneticengineering.item.SequenceItem;
import com.mikrolabs.geneticengineering.machine.MachineBlock;
import com.mikrolabs.geneticengineering.machine.MachineBlockEntity;
import com.mikrolabs.geneticengineering.machine.Face;
import com.mikrolabs.geneticengineering.machine.SideMode;
import com.mikrolabs.geneticengineering.machine.Status;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** In-game tests. Registered only in development: gradlew runGameTestServer */
public final class GameTests {
    private static final DeferredRegister<Consumer<GameTestHelper>> FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, GeneticEngineering.MOD_ID);
    private static final BlockPos POS = new BlockPos(0, 1, 0);

    private GameTests() {}

    public static void register(IEventBus bus) {
        add("data_loads", GameTests::dataLoads);
        add("extractor_without_power", GameTests::extractor);
        add("synthesizer_with_power", GameTests::synthesizer);
        add("levels_follow_materials", GameTests::levels);
        add("sequencer", GameTests::sequencer);
        add("automation_rules", GameTests::automation);
        add("auto_eject", GameTests::eject);
        add("side_modes", GameTests::sides);
        add("stop_reasons", GameTests::stopReasons);
        add("genome_round_trip", GameTests::genome);
        add("ampoules_stack", GameTests::stacking);
        FUNCTIONS.register(bus);
        bus.addListener(RegisterGameTestsEvent.class, event -> {
            var env = event.registerEnvironment(GeneticEngineering.id("default"));
            for (DeferredHolder<Consumer<GameTestHelper>, ? extends Consumer<GameTestHelper>> f : FUNCTIONS.getEntries())
                event.registerTest(f.getId(), data -> new FunctionGameTestInstance(f.getKey(), data),
                        new TestData<>(env, Identifier.withDefaultNamespace("empty"), 1000, 0, true));
        });
    }

    private static void add(String name, Consumer<GameTestHelper> test) { FUNCTIONS.register(name, () -> test); }

    private static MachineBlockEntity place(GameTestHelper h, DeferredBlock<MachineBlock> block) {
        h.setBlock(POS, block.get());
        return h.getBlockEntity(POS, MachineBlockEntity.class);
    }

    private static void put(MachineBlockEntity be, int slot, ItemStack stack) {
        be.items().set(slot, ItemResource.of(stack), stack.getCount());
    }

    private static ItemStack amino(Amino a, int n) { return AminoItem.create(a, 1, n); }

    private static void dataLoads(GameTestHelper h) {
        var proteins = h.getLevel().registryAccess().lookupOrThrow(Protein.KEY);
        long count = proteins.listElements().count();
        h.assertTrue(count == 32, "32 proteins expected, got " + count);
        Extraction iron = Extraction.of(new ItemStack(Items.IRON_INGOT));
        h.assertTrue(iron != null && iron.amino() == Amino.STRUCTURAL, "iron must give structural amino acid");
        Extraction netherite = Extraction.of(new ItemStack(Items.NETHERITE_INGOT)), beacon = Extraction.of(new ItemStack(Items.BEACON)), apple = Extraction.of(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
        h.assertTrue(iron.level() == 1 && netherite.level() == 3 && netherite.tier() == 3, "netherite must give level III, with Matrix II");
        h.assertTrue(beacon != null && beacon.level() == 2 && apple.level() == 3, "without AllTheModium a beacon gives stellar II");
        Extraction wart = Extraction.of(new ItemStack(Items.NETHER_WART));
        h.assertTrue(wart != null && wart.amino() == Amino.VOLATILE, "nether wart must be volatile, not organic");
        // 33 files: 6 are replaced by the conditional pair that does not apply, and the guide book needs GuideME
        long recipes = h.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(r -> r.id().identifier().getNamespace().equals(GeneticEngineering.MOD_ID)).count();
        h.assertTrue(recipes == 26, "26 active recipes expected, got " + recipes);
        h.succeed();
    }

    private static void extractor(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.EXTRACTOR);
        put(be, 0, new ItemStack(Items.IRON_INGOT, 1));
        h.succeedWhen(() -> h.assertTrue(be.stack(MachineBlockEntity.FIRST_OUTPUT).getItem() == ModRegistry.AMINOS.get(Amino.STRUCTURAL).get(),
                "no amino acid yet"));
    }

    private static void sequencer(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.SEQUENCER);
        power(h);
        put(be, 0, new ItemStack(Items.SUGAR));
        put(be, MachineBlockEntity.SPECIAL, new ItemStack(ModRegistry.TEMPLATE.get()));
        h.succeedWhen(() -> h.assertTrue(GeneticEngineering.id("sucrase").equals(be.stack(MachineBlockEntity.FIRST_OUTPUT).get(ModRegistry.SEQUENCE.get())),
                "no sequence yet"));
    }

    private static void synthesizer(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.SYNTHESIZER);
        power(h);
        put(be, 0, amino(Amino.ORGANIC, 20));
        put(be, 1, amino(Amino.CONDUCTIVE, 20));
        put(be, MachineBlockEntity.SPECIAL, SequenceItem.create(GeneticEngineering.id("sucrase")));
        h.succeedWhen(() -> {
            ProteinData data = be.stack(MachineBlockEntity.FIRST_OUTPUT).get(ModRegistry.PROTEIN.get());
            h.assertTrue(data != null && data.protein().equals(GeneticEngineering.id("sucrase")), "no ampoule yet");
            h.assertTrue(be.stack(0).getCount() == 8, "12 organic must be consumed");
            h.assertTrue(!be.stack(MachineBlockEntity.SPECIAL).isEmpty(), "the sequence must be kept");
        });
    }

    /** The weakest amino acid decides the level, the cheapest good ones go first, and a weak matrix never wastes strong ones. */
    private static void levels(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.SYNTHESIZER);
        int out = MachineBlockEntity.FIRST_OUTPUT;
        put(be, 0, AminoItem.create(Amino.ORGANIC, 3, 24));
        put(be, 1, AminoItem.create(Amino.CONDUCTIVE, 2, 6));
        put(be, 2, AminoItem.create(Amino.CONDUCTIVE, 3, 6));
        put(be, MachineBlockEntity.SPECIAL, SequenceItem.create(GeneticEngineering.id("sucrase")));
        var steps = expect(h, h.startSequence(), be, () -> {}, Status.NO_MATRIX, 2);
        steps = expect(h, steps, be, () -> put(be, MachineBlockEntity.MATRIX, new ItemStack(ModRegistry.MATRICES.get(1).get())), Status.NO_POWER, 0);
        steps.thenExecute(() -> { power(h); put(be, 2, ItemStack.EMPTY); }).thenWaitUntil(() -> {
            ProteinData data = be.stack(out).get(ModRegistry.PROTEIN.get());
            h.assertTrue(data != null && data.potency() == 2, "level II expected, got " + data);
            h.assertTrue(be.stack(0).getCount() == 12 && be.stack(1).isEmpty(), "12 organic and 6 conductive must be consumed");
        }).thenSucceed();
    }

    /** Every stop reason, in the order in which a player meets them. */
    private static void stopReasons(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.SYNTHESIZER);
        int out = MachineBlockEntity.FIRST_OUTPUT;
        var steps = h.startSequence();
        steps = expect(h, steps, be, () -> {}, Status.EMPTY, 0);
        steps = expect(h, steps, be, () -> put(be, 0, amino(Amino.ORGANIC, 20)), Status.NO_SEQUENCE, 0);
        steps = expect(h, steps, be, () -> put(be, MachineBlockEntity.SPECIAL, new ItemStack(ModRegistry.TEMPLATE.get())), Status.TOO_FEW_FAMILIES, 0);
        steps = expect(h, steps, be, () -> put(be, MachineBlockEntity.SPECIAL, SequenceItem.create(GeneticEngineering.id("fluixin"))), Status.NO_MATRIX, 2);
        steps = expect(h, steps, be, () -> {
            put(be, MachineBlockEntity.MATRIX, new ItemStack(ModRegistry.MATRICES.get(1).get()));
            put(be, 1, amino(Amino.CONDUCTIVE, 40));
            put(be, 2, amino(Amino.ENDER, 10));
        }, Status.NO_AMINO, -1);
        steps = steps.thenExecute(() -> h.assertTrue(Status.amino(be.statusDetail()) == Amino.ENDER && Status.amount(be.statusDetail()) == 6, "6 ender are missing"));
        steps = expect(h, steps, be, () -> put(be, 2, amino(Amino.ENDER, 16)), Status.NO_POWER, 0);
        steps = expect(h, steps, be, () -> { for (int i = 0; i < 3; i++) put(be, out + i, new ItemStack(Items.STONE, 64)); }, Status.OUTPUT_FULL, 0);
        steps = expect(h, steps, be, () -> {
            be.items().set(out, ItemResource.EMPTY, 0);
            put(be, MachineBlockEntity.SPECIAL, SequenceItem.create(GeneticEngineering.id("sucrase")));
        }, Status.SLOW, 0);
        steps = expect(h, steps, be, () -> power(h), Status.WORKING, 0);
        steps.thenSucceed();
    }

    /** A detail of -1 is not compared. */
    private static GameTestSequence expect(GameTestHelper h, GameTestSequence steps, MachineBlockEntity be, Runnable change, Status status, int detail) {
        return steps.thenExecute(change).thenIdle(2).thenExecute(() -> h.assertTrue(be.status() == status && (detail < 0 || be.statusDetail() == detail),
                status + " " + detail + " expected, got " + be.status() + " " + be.statusDetail()));
    }

    private static void power(GameTestHelper h) {
        var energy = h.getLevel().getCapability(Capabilities.Energy.BLOCK, h.absolutePos(POS), Direction.UP);
        h.assertTrue(energy != null, "machine exposes no energy");
        try (var tx = Transaction.openRoot()) {
            h.assertTrue(energy.insert(10_000, tx) == 10_000, "machine refuses energy");
            tx.commit();
        }
    }

    private static void automation(GameTestHelper h) {
        place(h, ModRegistry.SYNTHESIZER);
        var items = h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(POS), Direction.NORTH);
        h.assertTrue(items != null, "machine exposes no items");
        ItemResource organic = ItemResource.of(amino(Amino.ORGANIC, 1));
        try (var tx = Transaction.openRoot()) {
            h.assertTrue(items.insert(0, organic, 10, tx) == 10, "input refused");
            h.assertTrue(items.insert(1, organic, 10, tx) == 0, "same family accepted twice");
            h.assertTrue(items.insert(MachineBlockEntity.FIRST_OUTPUT, organic, 1, tx) == 0, "output accepts items");
            h.assertTrue(items.extract(0, organic, 1, tx) == 0, "pipes can steal inputs");
        }
        h.succeed();
    }

    private static void eject(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.EXTRACTOR);
        h.setBlock(POS.above(), Blocks.CHEST);
        put(be, 0, new ItemStack(Items.IRON_INGOT, 2));
        be.items().set(MachineBlockEntity.FIRST_OUTPUT, ItemResource.of(amino(Amino.ORGANIC, 1)), 5);
        h.runAfterDelay(20, () -> {
            h.assertTrue(be.stack(MachineBlockEntity.FIRST_OUTPUT).getCount() == 5, "ejects while switched off");
            be.toggleEject();
        });
        h.runAfterDelay(40, () -> {
            h.assertContainerContains(POS.above(), ModRegistry.AMINOS.get(Amino.ORGANIC).get());
            h.assertTrue(be.stack(0).getCount() > 0, "inputs must stay");
            h.succeed();
        });
    }

    private static void sides(GameTestHelper h) {
        MachineBlockEntity be = place(h, ModRegistry.SYNTHESIZER); // faces north
        put(be, MachineBlockEntity.FIRST_OUTPUT, new ItemStack(Items.STICK, 9));
        be.setSide(Face.FRONT, SideMode.INPUT);
        be.setSide(Face.BACK, SideMode.OUTPUT);
        be.setSide(Face.LEFT, SideMode.EXTRA);
        be.setSide(Face.RIGHT, SideMode.ENERGY);
        be.setSide(Face.TOP, SideMode.NONE);
        ItemStack matrix = new ItemStack(ModRegistry.MATRICES.get(0).get()), organic = amino(Amino.ORGANIC, 1), template = new ItemStack(ModRegistry.TEMPLATE.get()), stick = new ItemStack(Items.STICK);
        h.assertTrue(insert(h, Direction.NORTH, organic) == 1 && insert(h, Direction.NORTH, template) == 0 && extract(h, Direction.NORTH, stick) == 0, "front must only take ingredients");
        h.assertTrue(insert(h, Direction.SOUTH, organic) == 0 && extract(h, Direction.SOUTH, stick) == 1, "back must only give results");
        h.assertTrue(insert(h, Direction.EAST, matrix) == 1 && insert(h, Direction.EAST, template) == 1 && insert(h, Direction.EAST, organic) == 0, "left must only take extras");
        h.assertTrue(items(h, Direction.WEST) == null && energy(h, Direction.WEST) && !energy(h, Direction.NORTH), "right must only take energy");
        h.assertTrue(items(h, Direction.UP) == null && !energy(h, Direction.UP), "top must be closed");
        h.assertTrue(insert(h, Direction.DOWN, organic) == 1 && extract(h, Direction.DOWN, stick) == 1 && energy(h, Direction.DOWN), "untouched sides stay open");

        be.toggleEject();
        var saved = be.saveWithoutMetadata(h.getLevel().registryAccess());
        MachineBlockEntity copy = new MachineBlockEntity(be.getBlockPos(), be.getBlockState());
        copy.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, h.getLevel().registryAccess(), saved));
        h.assertTrue(copy.energy(Direction.WEST) != null && copy.automation(Direction.WEST) == null, "sides are lost when saved");
        h.assertTrue(copy.saveWithoutMetadata(h.getLevel().registryAccess()).getBooleanOr("autoEject", false), "auto-eject is lost when saved");

        h.setBlock(POS, be.getBlockState().setValue(MachineBlock.FACING, Direction.EAST));
        h.assertTrue(insert(h, Direction.EAST, organic) == 1 && extract(h, Direction.EAST, stick) == 0, "the setup must turn with the machine");
        h.succeed();
    }

    private static ResourceHandler<ItemResource> items(GameTestHelper h, Direction side) { return h.getLevel().getCapability(Capabilities.Item.BLOCK, h.absolutePos(POS), side); }

    private static boolean energy(GameTestHelper h, Direction side) { return h.getLevel().getCapability(Capabilities.Energy.BLOCK, h.absolutePos(POS), side) != null; }

    /** Simulated: the transaction is never committed. */
    private static int insert(GameTestHelper h, Direction side, ItemStack stack) {
        try (var tx = Transaction.openRoot()) { return items(h, side).insert(ItemResource.of(stack), 1, tx); }
    }

    private static int extract(GameTestHelper h, Direction side, ItemStack stack) {
        try (var tx = Transaction.openRoot()) { return items(h, side).extract(ItemResource.of(stack), 1, tx); }
    }

    private static void stacking(GameTestHelper h) {
        ProteinData dose = ProteinData.of(GeneticEngineering.id("levitin"), 1);
        int[] highest = {1, 1, 2, 2, 2, 2, 2}; // by Chaperones used: level I alone stops at II
        for (int c = 0; c < highest.length; c++) {
            Genome g = new Genome(c, java.util.List.of());
            for (int i = 0; i < 4; i++) g = g.inject(dose, 60 + i, true);
            h.assertTrue(g.entries().size() == 1 && g.entries().getFirst().equals(new Genome.Entry(dose.withPotency(highest[c]), 63)), c + " Chaperones: " + g);
        }
        ProteinData two = dose.withPotency(2);
        for (int c = 0; c < highest.length; c++)
            h.assertTrue(level(new Genome(c, java.util.List.of()).inject(two, 60, true).inject(two, 60, true)) == (c >= 4 ? 3 : 2), c + " Chaperones, two doses of level II");
        Genome none = new Genome(0, java.util.List.of()), all = new Genome(6, java.util.List.of());
        h.assertTrue(level(none.inject(dose.withPotency(3), 60, true).inject(dose, 60, true)) == 3, "a weak dose must not lower a strong one");
        h.assertTrue(level(all.inject(dose, 60, true).inject(dose, 60, false)) == 1, "sneaking must only renew the time");
        Genome graft = all.inject(dose.withGraft(), 60, true);
        h.assertTrue(graft.inject(dose, 60, true).equals(graft), "a temporary dose must not change a graft");
        h.assertTrue(level(graft.inject(dose.withGraft(), 60, true)) == 2, "a grafted dose raises a graft");
        var fixed = h.getLevel().registryAccess().lookupOrThrow(Protein.KEY).listElements().map(p -> p.key().identifier())
                .filter(id -> !ProteinData.of(id, 1).resolve(h.getLevel().registryAccess()).scales()).map(net.minecraft.resources.Identifier::getPath).sorted().toList();
        h.assertTrue(fixed.isEmpty(), "proteins that gain nothing from levels: " + fixed);
        h.succeed();
    }

    private static int level(Genome genome) { return genome.entries().getFirst().data().potency(); }

    private static void genome(GameTestHelper h) {
        ProteinData made = ProteinData.deNovo(Map.of(Amino.ORGANIC, 8, Amino.STRUCTURAL, 8), 1);
        Genome genome = Genome.EMPTY.inject(ProteinData.of(GeneticEngineering.id("ferritin"), 2), 60, true).inject(made.withGraft(), 60, true);
        var json = Genome.CODEC.encodeStart(JsonOps.INSTANCE, genome).getOrThrow();
        h.assertTrue(Genome.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow().equals(genome), "genome changes when saved");
        h.assertTrue(genome.load(h.getLevel().registryAccess()) > 0, "genome has no load");
        ProteinData unobtin = ProteinData.of(GeneticEngineering.id("unobtin"), 1), harmonin = ProteinData.of(GeneticEngineering.id("harmonin"), 3);
        int load = new Genome(6, java.util.List.of()).inject(unobtin, 60, true).inject(harmonin, 60, true).load(h.getLevel().registryAccess());
        h.assertTrue(load == 85 + 40, "Harmonin III must take 35% off the 130 of Unobtin and nothing off itself, got " + load);
        h.succeed();
    }
}
