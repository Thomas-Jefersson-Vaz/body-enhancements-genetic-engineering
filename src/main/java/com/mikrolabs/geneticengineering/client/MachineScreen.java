package com.mikrolabs.geneticengineering.client;

import java.util.ArrayList;
import java.util.List;

import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.machine.Face;
import com.mikrolabs.geneticengineering.machine.MachineKind;
import com.mikrolabs.geneticengineering.machine.MachineMenu;
import com.mikrolabs.geneticengineering.machine.SideMode;
import com.mikrolabs.geneticengineering.machine.Status;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final WidgetSprites EJECT_ON = new WidgetSprites(GeneticEngineering.id("eject_on"), GeneticEngineering.id("eject_on_hover"));
    private static final WidgetSprites EJECT_OFF = new WidgetSprites(GeneticEngineering.id("eject_off"), GeneticEngineering.id("eject_off_hover"));

    private static final WidgetSprites SIDES = new WidgetSprites(GeneticEngineering.id("sides"), GeneticEngineering.id("sides_hover"));
    private static final WidgetSprites SIDES_OPEN = new WidgetSprites(GeneticEngineering.id("sides_open"), GeneticEngineering.id("sides_open_hover"));
    private static final Identifier WARNING = GeneticEngineering.id("warning");
    /** The chamber: progress, status and, with JEI, the way to the recipes. */
    private static final Rect2i CHAMBER = new Rect2i(75, 16, 36, 54);
    private static final int GRAY = 0xFFAAAAAA;
    private static final Identifier PANEL = GeneticEngineering.id("sides_panel");
    private static final int PANEL_W = 70, PANEL_H = 80;

    private final List<FaceButton> faces = new ArrayList<>();
    private boolean sidesOpen;
    private final Identifier texture;

    public MachineScreen(MachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 173);
        inventoryLabelY = MachineMenu.INVENTORY_Y - 12;
        texture = GeneticEngineering.id("textures/gui/" + menu.kind().id() + ".png");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        g.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        if (sidesOpen) g.blitSprite(RenderPipelines.GUI_TEXTURED, PANEL, leftPos - PANEL_W - 2, topPos, PANEL_W, PANEL_H);
        // Tubes fill from the bottom; the gel and the helix appear from the top.
        int done = Math.round(menu.progress() * 54), from = menu.kind() == MachineKind.EXTRACTOR ? 54 - done : 0;
        if (done > 0) g.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + 75, topPos + 16 + from, 176, from, 36, done, 256, 256);
        if (menu.status().blocked()) g.blitSprite(RenderPipelines.GUI_TEXTURED, WARNING, leftPos + 86, topPos + 37, 13, 12);
        int bar = Math.round(menu.energyFraction() * 52);
        if (bar > 0) g.blit(RenderPipelines.GUI_TEXTURED, texture, leftPos + 152, topPos + 17 + 52 - bar, 176, 56 + 52 - bar, 12, bar, 256, 256);
    }

    @Override
    protected void init() {
        super.init();
        faces.clear();
        for (Face face : Face.values()) faces.add(addRenderableWidget(new FaceButton(face)));
        addRenderableWidget(new ImageButton(leftPos + 136, topPos + 38, 14, 14, SIDES, b -> {
            sidesOpen = !sidesOpen;
            faces.forEach(f -> f.visible = sidesOpen);
        }, Component.translatable("screen.geneticengineering.sides")) {
            @Override
            public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED, (sidesOpen ? SIDES_OPEN : SIDES).get(true, isHoveredOrFocused()), getX(), getY(), width, height);
            }
        }).setTooltip(Tooltip.create(Component.translatable("screen.geneticengineering.sides")));
        addRenderableWidget(new ImageButton(leftPos + 136, topPos + 55, 14, 14, EJECT_OFF,
                b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0), Component.translatable("screen.geneticengineering.eject")) {
            @Override
            public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED, (menu.autoEject() ? EJECT_ON : EJECT_OFF).get(true, isHoveredOrFocused()), getX(), getY(), width, height);
                setTooltip(Tooltip.create(Component.translatable(menu.autoEject() ? "screen.geneticengineering.eject.on" : "screen.geneticengineering.eject.off")));
            }
        });
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, 9, 5, 0xFFE8F4EF, false);
        if (sidesOpen) g.text(font, Component.translatable("screen.geneticengineering.sides.title"), 6 - PANEL_W - 2, 5, 0xFFE8F4EF, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0xFF9FB8B0, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (isHovering(152, 17, 12, 52, mouseX, mouseY)) {
            long stored = (long) (menu.energyFraction() * menu.capacity());
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("screen.geneticengineering.energy", number(stored), number(menu.capacity())));
            if (menu.cost() > 0) lines.add(Component.translatable("screen.geneticengineering.cost", number(menu.cost()), number(menu.costPerTick())).withColor(GRAY));
            g.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        }
        if (isHovering(CHAMBER.getX(), CHAMBER.getY(), CHAMBER.getWidth(), CHAMBER.getHeight(), mouseX, mouseY))
            g.setComponentTooltipForNextFrame(font, chamberTooltip(), mouseX, mouseY);
    }

    private static String number(long n) { return String.format("%,d", n); }

    private List<Component> chamberTooltip() {
        Status status = menu.status();
        List<Component> lines = new ArrayList<>();
        if (status.running()) {
            lines.add(Component.translatable("screen.geneticengineering.progress", (int) (menu.progress() * 100),
                    String.format("%.1f", menu.ticks() * (1 - menu.progress()) / 20)));
            if (status == Status.SLOW) lines.add(Component.translatable("status.geneticengineering.slow").withColor(GRAY));
        } else {
            int detail = menu.statusDetail();
            Object[] args = switch (status) {
                case NO_MATRIX -> // The detail can arrive a moment after the status.
                        new Object[] {new ItemStack(ModRegistry.MATRICES.get(Math.clamp(detail - 1, 0, ModRegistry.MATRICES.size() - 1)).get()).getHoverName()};
                case NO_AMINO -> new Object[] {Status.amount(detail), new ItemStack(ModRegistry.AMINOS.get(Status.amino(detail)).get()).getHoverName()};
                default -> new Object[0];
            };
            lines.add(Component.translatable("status.geneticengineering." + status.id(), args).withColor(status.blocked() ? 0xFFF4C542 : 0xFFFFFFFF));
        }
        if (ModList.get().isLoaded("jei")) lines.add(Component.translatable("screen.geneticengineering.recipes").withColor(GRAY));
        return lines;
    }

    /** Relative to the main panel, for JEI. */
    public static Rect2i chamber() { return CHAMBER; }

    /** Screen space outside the main panel, so JEI moves away and clicks there do not drop the held item. */
    public List<Rect2i> extraAreas() { return sidesOpen ? List.of(new Rect2i(leftPos - PANEL_W - 2, topPos, PANEL_W, PANEL_H)) : List.of(); }

    @Override
    protected boolean hasClickedOutside(double x, double y, int left, int top) {
        return super.hasClickedOutside(x, y, left, top) && extraAreas().stream().noneMatch(r -> r.contains((int) x, (int) y));
    }

    /** One face of the unfolded machine: left click for the next mode, right click for the previous. */
    private final class FaceButton extends ImageButton {
        private static final int[][] CELLS = {{1, 1}, {2, 2}, {0, 1}, {2, 1}, {1, 0}, {1, 2}}; // in Face order

        private final Face face;
        private final Identifier block;

        FaceButton(Face face) {
            super(leftPos - PANEL_W + 4 + CELLS[face.ordinal()][0] * 20, topPos + 17 + CELLS[face.ordinal()][1] * 20, 18, 18, SIDES,
                    b -> press(menu, face, false), Component.translatable("face.geneticengineering." + face.id()));
            this.face = face;
            block = GeneticEngineering.id("textures/block/" + (face == Face.FRONT ? menu.kind().id() + "_front" : face == Face.TOP ? menu.kind().id() + "_top" : "machine_side") + ".png");
            visible = sidesOpen;
        }

        private static void press(MachineMenu menu, Face face, boolean back) {
            net.minecraft.client.Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, MachineMenu.sideButton(face, back));
        }

        @Override
        protected boolean isValidClickButton(MouseButtonInfo button) { return button.button() <= 1; }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) { press(menu, face, event.buttonInfo().button() == 1); }

        @Override
        public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
            SideMode now = menu.side(face);
            String mode = now.id();
            g.blit(RenderPipelines.GUI_TEXTURED, block, getX() + 1, getY() + 1, 0, 0, 16, 16, 16, 16);
            g.blitSprite(RenderPipelines.GUI_TEXTURED, GeneticEngineering.id("side_" + mode), getX(), getY(), 18, 18);
            if (isHoveredOrFocused()) g.fill(getX() + 1, getY() + 1, getX() + 17, getY() + 17, 0x30FFFFFF);
            setTooltip(Tooltip.create(Component.translatable("screen.geneticengineering.side", getMessage(), name(now)).append("\n").append(
                    Component.translatable("screen.geneticengineering.side.clicks", name(now.step(1)), name(now.step(-1))).withColor(GRAY))));
        }

        private static Component name(SideMode mode) { return Component.translatable("side.geneticengineering." + mode.id());
        }
    }
}
