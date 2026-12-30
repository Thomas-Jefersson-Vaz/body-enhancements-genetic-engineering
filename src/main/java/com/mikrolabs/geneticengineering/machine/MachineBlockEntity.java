package com.mikrolabs.geneticengineering.machine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.mikrolabs.geneticengineering.Config;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.DeNovo;
import com.mikrolabs.geneticengineering.data.Extraction;
import com.mikrolabs.geneticengineering.data.Protein;
import com.mikrolabs.geneticengineering.data.ProteinData;
import com.mikrolabs.geneticengineering.item.AminoItem;
import com.mikrolabs.geneticengineering.item.AmpouleItem;
import com.mikrolabs.geneticengineering.item.SequenceItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/** One block entity drives the three machines; {@link MachineKind} selects the rules. */
public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    public static final int INPUTS = 6, MATRIX = 6, SPECIAL = 7, FIRST_OUTPUT = 8, SIZE = 11;

    /** A planned operation. {@code run} consumes the inputs; it is only called when the output fits. */
    private record Job(int tier, int energy, ItemStack result, Runnable run) {}

    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(SIZE) {
        @Override
        public boolean isValid(int slot, ItemResource resource) { return accepts(slot, resource); }

        @Override
        protected void onContentsChanged(int slot, ItemStack previous) {
            setChanged();
            dirty = true;
        }
    };
    private final Battery battery = new Battery();
    private final Map<SideMode, ResourceHandler<ItemResource>> automation = new EnumMap<>(SideMode.class);
    private final SideMode[] sides = new SideMode[Face.values().length];

    private boolean dirty = true;
    private boolean autoEject;
    private int work;
    private int workNeeded = 1;
    private @Nullable Job job;
    private Status status = Status.EMPTY;
    private int detail;

    /** Synced to the screen: progress permille, energy permille, capacity in kFE, auto-eject, status, detail, ticks and FE per operation, then one mode per face. */
    final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> (int) (1000L * work / Math.max(1, workNeeded));
                case 1 -> (int) (1000L * battery.getAmountAsLong() / Math.max(1, battery.getCapacityAsLong()));
                case 2 -> (int) (battery.getCapacityAsLong() / 1000);
                case 3 -> autoEject ? 1 : 0;
                case MachineMenu.STATUS -> status.ordinal();
                case MachineMenu.DETAIL -> detail;
                case MachineMenu.TICKS -> job == null ? 0 : workNeeded / Balance.POWERED_WORK;
                // Values travel as shorts, so the cost needs two.
                case MachineMenu.COST -> cost() & 0x7FFF;
                case MachineMenu.COST + 1 -> cost() >> 15;
                default -> sides[i - MachineMenu.SIDES].ordinal();
            };
        }

        @Override
        public void set(int i, int value) {}

        @Override
        public int getCount() { return MachineMenu.DATA; }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.MACHINE_BE.get(), pos, state);
        Arrays.fill(sides, SideMode.ALL);
        for (SideMode mode : SideMode.values()) if (mode.items()) automation.put(mode, new Automation(mode));
    }

    private int cost() { return job == null ? 0 : (int) Math.min((1 << 30) - 1, job.energy() * Config.ENERGY.get()); }

    public Status status() { return status; }

    public int statusDetail() { return detail; }

    private void stop(Status why, int number) {
        status = why;
        detail = number;
    }

    public MachineKind kind() { return getBlockState().getBlock() instanceof MachineBlock b ? b.kind() : MachineKind.EXTRACTOR; }

    public ItemStacksResourceHandler items() { return items; }

    /** A null side means the caller does not care, as information mods do. */
    public @Nullable ResourceHandler<ItemResource> automation(@Nullable Direction side) { return automation.get(mode(side)); }

    public @Nullable EnergyHandler energy(@Nullable Direction side) { return mode(side).energy() ? battery : null; }

    private SideMode mode(@Nullable Direction side) { return side == null ? SideMode.ALL : sides[Face.of(side, getBlockState().getValue(MachineBlock.FACING)).ordinal()]; }

    public void setSide(Face face, SideMode mode) {
        sides[face.ordinal()] = mode;
        setChanged();
        if (level == null) return;
        // Pipes remember what a face offers: drop that and let them reconnect.
        level.invalidateCapabilities(worldPosition);
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
    }

    void cycleSide(Face face, int step) { setSide(face, sides[face.ordinal()].step(step)); }

    @Override
    public void setBlockState(BlockState state) {
        boolean turned = state.getValue(MachineBlock.FACING) != getBlockState().getValue(MachineBlock.FACING);
        super.setBlockState(state);
        if (turned) invalidateCapabilities();
    }

    public ItemStack stack(int slot) { return items.getResource(slot).toStack(items.getAmountAsInt(slot)); }

    // --- slot rules -----------------------------------------------------------------------------------------------

    private boolean accepts(int slot, ItemResource resource) {
        if (resource.isEmpty() || slot >= FIRST_OUTPUT) return false;
        ItemStack stack = resource.toStack(1);
        if (slot == MATRIX) return matrixTier(stack) > 0;
        if (slot == SPECIAL) return switch (kind()) {
            case EXTRACTOR -> false;
            case SEQUENCER -> stack.getItem() == ModRegistry.TEMPLATE.get();
            case SYNTHESIZER -> stack.getItem() == ModRegistry.TEMPLATE.get() || stack.has(ModRegistry.SEQUENCE.get());
        };
        return switch (kind()) {
            case EXTRACTOR -> Extraction.of(stack) != null;
            case SEQUENCER -> level != null && findProtein(stack) != null;
            case SYNTHESIZER -> stack.getItem() instanceof AminoItem && !hasElsewhere(slot, resource);
        };
    }

    /** Pipes spread items over every slot; one family per slot keeps the synthesizer from clogging. */
    private boolean hasElsewhere(int slot, ItemResource resource) {
        for (int i = 0; i < INPUTS; i++) if (i != slot && items.getResource(i).equals(resource)) return true;
        return false;
    }

    public static int matrixTier(ItemStack stack) {
        for (int i = 0; i < ModRegistry.MATRICES.size(); i++) if (stack.getItem() == ModRegistry.MATRICES.get(i).get()) return i + 1;
        return 0;
    }

    private int matrixTier() { return matrixTier(stack(MATRIX)); }

    private Holder.@Nullable Reference<Protein> findProtein(ItemStack stack) {
        return level.registryAccess().lookupOrThrow(Protein.KEY).listElements()
                .filter(h -> stack.is(h.value().source())).findFirst().orElse(null);
    }

    // --- ticking --------------------------------------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) { be.tick(level, pos, state); }

    private void tick(Level level, BlockPos pos, BlockState state) {
        if (dirty) {
            dirty = false;
            Job next = plan();
            if (next == null || job != null && !ItemStack.isSameItemSameComponents(next.result(), job.result())) work = 0;
            job = next;
            if (job != null) workNeeded = Balance.ticks(kind().baseTicks, matrixTier()) * Balance.POWERED_WORK;
        }
        boolean running = false;
        if (job != null) {
            stop(Status.NO_POWER, 0);
            int perTick = (int) Math.ceil(job.energy() * Config.ENERGY.get() * Balance.POWERED_WORK / workNeeded);
            if (battery.spend(perTick)) {
                work += Balance.POWERED_WORK;
                running = true;
                status = Status.WORKING;
            } else if (job.tier() <= Balance.MANUAL_TIER_LIMIT) {
                work += Balance.MANUAL_WORK;
                running = true;
                status = Status.SLOW;
            }
            if (running) setChanged();
            if (work >= workNeeded) {
                Job done = job;
                work = 0;
                done.run().run();
                insertOutput(done.result());
                dirty = true;
                if (kind() != MachineKind.EXTRACTOR && Config.MACHINE_SOUND.get())
                    level.playSound(null, pos, ModRegistry.SOUND_COMPLETE.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
            }
        }
        if (autoEject && level.getGameTime() % 10 == 0) eject(level, pos);
        if (running && Config.MACHINE_SOUND.get() && level.getGameTime() % 60 == 0)
            level.playSound(null, pos, ModRegistry.SOUND_MACHINE.get(), SoundSource.BLOCKS, 0.25F, 1.0F);
        if (state.getValue(MachineBlock.LIT) != running) level.setBlock(pos, state.setValue(MachineBlock.LIT, running), 3);
    }

    public void toggleEject() {
        autoEject = !autoEject;
        setChanged();
    }

    /** Pushes the outputs through the open and output faces into every neighbour that takes them, such as a chest, a pipe or an AE2 pattern provider. */
    private void eject(Level level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (stack(FIRST_OUTPUT).isEmpty() && stack(FIRST_OUTPUT + 1).isEmpty() && stack(FIRST_OUTPUT + 2).isEmpty()) return;
            if (!mode(side).ejects()) continue;
            var target = level.getCapability(Capabilities.Item.BLOCK, pos.relative(side), side.getOpposite());
            if (target != null) ResourceHandlerUtil.moveStacking(automation.get(SideMode.OUTPUT), target, r -> true, 64, null);
        }
    }

    /** The next operation, or null after saying in {@link #status} why there is none. */
    private @Nullable Job plan() {
        stop(Status.EMPTY, 0);
        boolean empty = true;
        for (int i = 0; i < INPUTS; i++) empty &= stack(i).isEmpty();
        if (empty) return null;
        Job plan = switch (kind()) {
            case EXTRACTOR -> planExtraction();
            case SEQUENCER -> planSequencing();
            case SYNTHESIZER -> planSynthesis();
        };
        if (plan == null || outputFits(plan.result())) return plan;
        stop(Status.OUTPUT_FULL, 0);
        return null;
    }

    /** False, with the reason, when the matrix is too weak for the tier. Of several blocked items, the easiest one is reported. */
    private boolean tierAllowed(int matrix, int tier) {
        if (Balance.canProcess(matrix, tier)) return true;
        if (status != Status.NO_MATRIX || tier - 1 < detail) stop(Status.NO_MATRIX, tier - 1);
        return false;
    }

    private @Nullable Job planExtraction() {
        int matrix = matrixTier();
        boolean full = false;
        for (int i = 0; i < INPUTS; i++) {
            ItemStack stack = stack(i);
            Extraction ex = Extraction.of(stack);
            if (ex == null || !tierAllowed(matrix, ex.tier())) continue;
            int n = Math.min(Math.min(stack.getCount(), Balance.batch(matrix)), Math.max(1, 64 / ex.amount()));
            int slot = i;
            Job job = new Job(ex.tier(), Balance.extractionEnergy(ex.tier()) * n, AminoItem.create(ex.amino(), ex.level(), ex.amount() * n), () -> take(slot, n));
            if (outputFits(job.result())) return job;
            full = true;
        }
        if (full) stop(Status.OUTPUT_FULL, 0);
        return null;
    }

    private @Nullable Job planSequencing() {
        if (stack(SPECIAL).isEmpty()) {
            stop(Status.NO_TEMPLATE, 0);
            return null;
        }
        int matrix = matrixTier();
        for (int i = 0; i < INPUTS; i++) {
            ItemStack stack = stack(i);
            if (stack.isEmpty()) continue;
            var protein = findProtein(stack);
            if (protein == null || !tierAllowed(matrix, protein.value().tier())) continue;
            int slot = i, tier = protein.value().tier();
            return new Job(tier, Balance.energy(tier), SequenceItem.create(protein.key().identifier()), () -> {
                take(slot, 1);
                take(SPECIAL, 1);
            });
        }
        return null;
    }

    private @Nullable Job planSynthesis() {
        ItemStack special = stack(SPECIAL);
        if (special.isEmpty()) {
            stop(Status.NO_SEQUENCE, 0);
            return null;
        }
        Map<Amino, Integer> available = aminos(1);
        int matrix = matrixTier();

        Identifier id = special.get(ModRegistry.SEQUENCE.get());
        if (id != null) {
            Protein p = level.registryAccess().lookupOrThrow(Protein.KEY).getValue(id);
            if (p == null) {
                stop(Status.NO_SEQUENCE, 0); // its datapack is gone
                return null;
            }
            if (!tierAllowed(matrix, p.tier())) return null;
            // The weakest amino acid decides, and a weak matrix waits instead of wasting good ones.
            for (int l = Balance.MAX_POTENCY; l >= 1; l--) {
                Map<Amino, Integer> good = aminos(l);
                if (!p.sequence().entrySet().stream().allMatch(e -> good.getOrDefault(e.getKey(), 0) >= e.getValue())) continue;
                int level = l, tier = Balance.workTier(p.tier(), l);
                return tierAllowed(matrix, tier) ? new Job(tier, Balance.energy(tier), AmpouleItem.create(ProteinData.of(id, l), 0xFF000000 | p.color()),
                        () -> takeAminos(p.sequence(), level)) : null;
            }
            for (var e : p.sequence().entrySet()) {
                int missing = e.getValue() - available.getOrDefault(e.getKey(), 0);
                if (missing <= 0) continue;
                stop(Status.NO_AMINO, Status.missing(e.getKey(), missing));
                break;
            }
            return null;
        }
        // Blank template: invent a protein from whatever is loaded.
        if (!DeNovo.isViable(available)) {
            stop(Status.TOO_FEW_FAMILIES, 0);
            return null;
        }
        Map<Amino, Integer> mix = DeNovo.clamp(available);
        int level = Balance.MAX_POTENCY;
        for (int i = 0; i < INPUTS; i++) if (!stack(i).isEmpty()) level = Math.min(level, AminoItem.level(stack(i)));
        int tier = Balance.workTier(DeNovo.tier(mix), level);
        if (!tierAllowed(matrix, tier)) return null;
        return new Job(tier, Balance.energy(tier), AmpouleItem.create(ProteinData.deNovo(mix, level), DeNovo.color(mix)), () -> {
            takeAminos(mix, 1);
            take(SPECIAL, 1);
        });
    }

    /** How many there are of each family, counting this level and better. */
    private Map<Amino, Integer> aminos(int level) {
        Map<Amino, Integer> out = new EnumMap<>(Amino.class);
        for (int i = 0; i < INPUTS; i++)
            if (stack(i).getItem() instanceof AminoItem a && AminoItem.level(stack(i)) >= level) out.merge(a.amino(), stack(i).getCount(), Integer::sum);
        return out;
    }

    /** Uses the lowest level that is good enough first. */
    private void takeAminos(Map<Amino, Integer> cost, int level) {
        cost.forEach((amino, n) -> {
            int left = n;
            for (int l = level; l <= Balance.MAX_POTENCY; l++) for (int i = 0; i < INPUTS && left > 0; i++) {
                ItemStack s = stack(i);
                if (s.getItem() instanceof AminoItem a && a.amino() == amino && AminoItem.level(s) == l) {
                    int t = Math.min(left, s.getCount());
                    take(i, t);
                    left -= t;
                }
            }
        });
    }

    private void take(int slot, int amount) {
        int left = items.getAmountAsInt(slot) - amount;
        items.set(slot, left > 0 ? items.getResource(slot) : ItemResource.EMPTY, Math.max(0, left));
    }

    private boolean outputFits(ItemStack result) {
        int room = 0;
        ItemResource res = ItemResource.of(result);
        for (int i = FIRST_OUTPUT; i < SIZE; i++) {
            if (items.getResource(i).isEmpty()) room += result.getMaxStackSize();
            else if (items.getResource(i).equals(res)) room += result.getMaxStackSize() - items.getAmountAsInt(i);
        }
        return room >= result.getCount();
    }

    private void insertOutput(ItemStack result) {
        ItemResource res = ItemResource.of(result);
        int left = result.getCount();
        for (int pass = 0; pass < 2 && left > 0; pass++) {
            for (int i = FIRST_OUTPUT; i < SIZE && left > 0; i++) {
                boolean empty = items.getResource(i).isEmpty();
                if (pass == 0 ? !items.getResource(i).equals(res) : !empty) continue;
                int now = empty ? 0 : items.getAmountAsInt(i);
                int add = Math.min(left, result.getMaxStackSize() - now);
                if (add > 0) {
                    items.set(i, res, now + add);
                    left -= add;
                }
            }
        }
    }

    // --- persistence, menu ----------------------------------------------------------------------------------------

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        items.deserialize(input.childOrEmpty("items"));
        battery.deserialize(input.childOrEmpty("battery"));
        work = input.getIntOr("work", 0);
        autoEject = input.getBooleanOr("autoEject", false);
        int[] modes = input.getIntArray("sides").orElse(new int[0]);
        for (int i = 0; i < sides.length; i++) sides[i] = i < modes.length ? SideMode.byIndex(modes[i]) : SideMode.ALL;
        dirty = true;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        items.serialize(output.child("items"));
        battery.serialize(output.child("battery"));
        output.putInt("work", work);
        output.putBoolean("autoEject", autoEject);
        output.putIntArray("sides", Arrays.stream(sides).mapToInt(SideMode::ordinal).toArray());
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level == null) return;
        List<ItemStack> drops = new ArrayList<>(items.copyToList());
        for (int i = 0; i < SIZE; i++) items.set(i, ItemResource.EMPTY, 0);
        for (ItemStack stack : drops) if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
    }

    @Override
    public Component getDisplayName() { return Component.translatable("block.geneticengineering." + kind().id()); }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return new MachineMenu(id, inventory, this, data); }

    /** Receives power from any side, never gives it back. The buffer grows with the matrix. */
    private final class Battery extends SimpleEnergyHandler {
        Battery() { super(Balance.energyCapacity(0), Integer.MAX_VALUE, 0); }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            capacity = Math.max(energy, Balance.energyCapacity(matrixTier()));
            return super.insert(amount, transaction);
        }

        @Override
        public long getCapacityAsLong() { return Math.max(energy, Balance.energyCapacity(matrixTier())); }

        @Override
        protected void onEnergyChanged(int previous) { setChanged(); }

        boolean spend(int amount) {
            if (energy < amount) return false;
            set(energy - amount);
            return true;
        }
    }

    /** What pipes, AE2 and Refined Storage see through a face in the given mode. */
    private final class Automation implements ResourceHandler<ItemResource> {
        private final SideMode mode;

        Automation(SideMode mode) { this.mode = mode; }

        @Override public int size() { return items.size(); }
        @Override public ItemResource getResource(int i) { return items.getResource(i); }
        @Override public long getAmountAsLong(int i) { return items.getAmountAsLong(i); }
        @Override public long getCapacityAsLong(int i, ItemResource r) { return items.getCapacityAsLong(i, r); }
        @Override public boolean isValid(int i, ItemResource r) { return mode.inserts(i) && items.isValid(i, r); }

        @Override
        public int insert(int i, ItemResource r, int amount, TransactionContext tx) { return mode.inserts(i) ? items.insert(i, r, amount, tx) : 0; }

        @Override
        public int extract(int i, ItemResource r, int amount, TransactionContext tx) { return mode.extracts(i) ? items.extract(i, r, amount, tx) : 0; }
    }
}
