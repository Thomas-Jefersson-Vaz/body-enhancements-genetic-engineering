package com.mikrolabs.geneticengineering.machine;

import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Balance;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class MachineMenu extends AbstractContainerMenu {
    /** Slot positions, shared with the texture generator and JEI. */
    public static final int[][] POSITIONS = {
            {17, 17}, {35, 17}, {53, 17}, {17, 35}, {35, 35}, {53, 35}, // inputs
            {17, 55}, {53, 55},                                         // matrix, template or sequence
            {116, 17}, {116, 35}, {116, 53}};                           // outputs

    /** The extractor has no template, so its matrix sits in the middle. */
    public static final int EXTRACTOR_MATRIX_X = 35;
    public static final int INVENTORY_Y = 91;

    /** Progress, energy, capacity, auto-eject, then these; the cost takes two places and every face one. */
    static final int STATUS = 4, DETAIL = 5, TICKS = 6, COST = 7, SIDES = 9, DATA = SIDES + Face.values().length;

    private final MachineBlockEntity machine;
    private final ContainerData data;

    /** Client side: the block entity is found through the position written by openMenu. */
    public MachineMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, (MachineBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(DATA));
    }

    public MachineMenu(int id, Inventory inventory, MachineBlockEntity machine, ContainerData data) {
        super(ModRegistry.MACHINE_MENU.get(), id);
        this.machine = machine;
        this.data = data;
        var items = machine.items();
        for (int i = 0; i < POSITIONS.length; i++) {
            boolean used = i != MachineBlockEntity.SPECIAL || machine.kind() != MachineKind.EXTRACTOR;
            int x = i == MachineBlockEntity.MATRIX && machine.kind() == MachineKind.EXTRACTOR ? EXTRACTOR_MATRIX_X : POSITIONS[i][0];
            addSlot(new ResourceHandlerSlot(items, items::set, i, x, POSITIONS[i][1]) {
                @Override
                public boolean isActive() { return used; }
            });
        }
        addStandardInventorySlots(inventory, 8, INVENTORY_Y);
        addDataSlots(data);
    }

    public MachineKind kind() { return machine.kind(); }

    public float progress() { return data.get(0) / 1000F; }

    public float energyFraction() { return data.get(1) / 1000F; }

    public long capacity() { return data.get(2) * 1000L; }

    public boolean autoEject() { return data.get(3) != 0; }

    public SideMode side(Face face) { return SideMode.byIndex(data.get(SIDES + face.ordinal())); }

    public Status status() { return Status.byIndex(data.get(STATUS)); }

    public int statusDetail() { return data.get(DETAIL); }

    /** Length of the current operation at its current speed; 0 when there is none. */
    public int ticks() { return data.get(TICKS) * (status() == Status.SLOW ? Balance.POWERED_WORK / Balance.MANUAL_WORK : 1); }

    /** FE of the current operation, and per tick. */
    public int cost() { return data.get(COST) | data.get(COST + 1) << 15; }

    public int costPerTick() { return (int) Math.ceil(cost() / (double) Math.max(1, data.get(TICKS))); }

    public static int sideButton(Face face, boolean back) { return 1 + face.ordinal() * 2 + (back ? 1 : 0); }

    /** Button 0 is auto-eject; then every face has one button for the next mode and one for the previous. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button < 0 || button > Face.values().length * 2) return false;
        if (button == 0) machine.toggleEject();
        else machine.cycleSide(Face.values()[(button - 1) / 2], button % 2 == 1 ? 1 : -1);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        int size = MachineBlockEntity.SIZE;
        boolean moved = index < size ? moveItemStackTo(stack, size, slots.size(), true)
                : moveItemStackTo(stack, 0, MachineBlockEntity.FIRST_OUTPUT, false);
        if (!moved) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setByPlayer(stack);
        slot.onTake(player, stack);
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return !machine.isRemoved() && player.distanceToSqr(machine.getBlockPos().getCenter()) <= 64.0;
    }
}
