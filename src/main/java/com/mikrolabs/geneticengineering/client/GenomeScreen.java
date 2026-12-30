package com.mikrolabs.geneticengineering.client;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.mikrolabs.geneticengineering.Config;
import com.mikrolabs.geneticengineering.GeneticEngineering;
import com.mikrolabs.geneticengineering.ModRegistry;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.DeNovo;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mikrolabs.geneticengineering.data.Genome;
import com.mikrolabs.geneticengineering.data.Protein;
import com.mikrolabs.geneticengineering.data.ProteinData;
import com.mikrolabs.geneticengineering.item.AmpouleItem;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;

/** Read-only overview of the player's genome: one row per slot. */
public class GenomeScreen extends Screen {
    private static final Identifier TEXTURE = GeneticEngineering.id("textures/gui/genome.png");
    private static final int W = 248, SHEET_H = 256, PAD = 12, ROWS = 46, FOOT = 8, BAR = W - 2 * PAD;
    private static final int TEXT = 0xFFE8F4EF, MUTED = 0xFF9FB8B0, GRAY = 0xFFAAAAAA;

    public GenomeScreen() { super(Component.translatable("screen.geneticengineering.genome")); }

    @Override
    public boolean isPauseScreen() { return false; }

    private Genome genome() { return minecraft.player == null ? Genome.EMPTY : minecraft.player.getData(ModRegistry.GENOME); }

    /** Nine slots still fit the smallest window. */
    private int rowHeight(int rows) { return Math.min(26, (height - ROWS - FOOT) / rows); }

    private static int rows(Genome genome) { return Math.max(genome.slots(), genome.entries().size()); }

    private int panelHeight(Genome genome) { return ROWS + rowHeight(rows(genome)) * rows(genome) + FOOT; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        int h = panelHeight(genome()), top = Math.min(h - FOOT, SHEET_H - 2 * FOOT), x = (width - W) / 2, y = (height - h) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0, 0, W, top, 256, 256);
        int middle = h - FOOT - top; // a tall panel repeats a plain strip
        if (middle > 0) g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + top, 0, FOOT, W, middle, 256, 256);
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y + h - FOOT, 0, SHEET_H - FOOT, W, FOOT, 256, 256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        if (minecraft.player == null) return;
        Genome genome = genome();
        var access = minecraft.player.registryAccess();
        int x = (width - W) / 2 + PAD, y = (height - panelHeight(genome)) / 2 + 10;
        int load = genome.load(access), cap = genome.capacity(), stage = Balance.rejectionStage(load, cap);

        g.text(font, title, x, y, TEXT, false);
        g.text(font, Component.translatable("screen.geneticengineering.load", load, cap, genome.entries().size(), genome.slots()), x, y + 13, MUTED, false);
        g.fill(x, y + 25, x + BAR, y + 29, 0xFF101418);
        g.fill(x, y + 25, x + (int) Math.min(BAR, (long) BAR * load / cap), y + 29, GeneticEngineeringClient.stageColor(stage));
        if (inside(mouseX, mouseY, x, y + 11, BAR, 20)) tooltip(g, loadTooltip(stage), mouseX, mouseY);

        int row = y + ROWS - 10, pitch = rowHeight(rows(genome));
        for (Genome.Entry e : genome.entries()) {
            ProteinData data = e.data();
            var protein = data.resolve(access);
            boolean over = inside(mouseX, mouseY, x, row, BAR, pitch);
            if (over) g.fill(x - 4, row - 2, x + BAR + 4, row + pitch - 3, 0x18FFFFFF);
            g.fill(x, row, x + 3, row + 19, protein == null ? 0xFF777777 : protein.color());

            Component time = e.permanent() ? Component.translatable("screen.geneticengineering.permanent")
                    : Component.literal(String.format("%d:%02d", e.seconds() / 60, e.seconds() % 60));
            pair(g, name(data), TEXT, time, e.permanent() ? 0xFF54D6A8 : MUTED, x + 8, row);
            boolean conditional = data.promoter() != Promoter.CONSTITUTIVE;
            String about = conditional ? Component.translatable("item.geneticengineering.promoter_" + data.promoter().id()).getString() : effect(data, protein); // the tooltip explains the condition
            pair(g, about, conditional ? 0xFFCBA2EC : MUTED, Component.translatable("screen.geneticengineering.weight", genome.load(e, access)), MUTED, x + 8, row + 10);
            if (over) tooltip(g, rowTooltip(data, protein), mouseX, mouseY);
            row += pitch;
        }
        if (genome.entries().isEmpty()) {
            g.text(font, Component.translatable("screen.geneticengineering.empty"), x, row, TEXT, false);
            for (FormattedCharSequence line : font.split(Component.translatable("screen.geneticengineering.empty.next"), BAR)) g.text(font, line, x, row += 12, MUTED, false);
        } else for (int i = genome.entries().size(); i < genome.slots(); i++, row += pitch) {
            g.fill(x, row, x + 3, row + 19, 0xFF3A4A54);
            g.text(font, Component.translatable("screen.geneticengineering.free"), x + 8, row + 5, 0xFF8399A0, false);
        }
    }

    /** Text on the left, cut when needed so that it never touches the text on the right. */
    private void pair(GuiGraphicsExtractor g, String left, int leftColor, Component right, int rightColor, int x, int y) {
        int end = x - 8 + BAR, room = end - x - font.width(right) - 6;
        if (font.width(left) > room) left = font.plainSubstrByWidth(left, room - font.width("...")).stripTrailing() + "...";
        g.text(font, left, x, y, leftColor, false);
        g.text(font, right, end - font.width(right), y, rightColor, false);
    }

    private static boolean inside(int mouseX, int mouseY, int x, int y, int w, int h) { return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h; }

    /** Beside the panel when there is room, so the rows stay readable. */
    private void tooltip(GuiGraphicsExtractor g, List<Component> lines, int mouseX, int mouseY) {
        int side = (width - W) / 2 - 16;
        boolean beside = side >= 90;
        List<FormattedCharSequence> split = new ArrayList<>();
        for (Component line : lines) split.addAll(font.split(line, beside ? Math.min(side, 200) : 200));
        g.setTooltipForNextFrame(font, split, beside ? (width + W) / 2 - 4 : mouseX, mouseY);
    }

    /** The composition of an invented protein is long, so the row says only that and leaves "Protein" to the tooltip. */
    private static String name(ProteinData data) {
        return data.isDeNovo() ? Component.translatable("screen.geneticengineering.de_novo", DeNovo.signature(data.composition())).getString() : fullName(data);
    }

    private static String fullName(ProteinData data) {
        return Component.translatable("item.geneticengineering.ampoule.short", data.name(), "I".repeat(data.potency())).getString();
    }

    /** Invented proteins, and datapack proteins without a text for this level, list their bonuses. */
    private static String effect(ProteinData data, ProteinData.Resolved protein) {
        if (protein != null && !protein.attributes().isEmpty() && (data.isDeNovo() || data.potency() > 1 && !Protein.hasLevelText(data.protein(), data.potency())))
            return bonuses(data, protein).stream().map(Component::getString).collect(Collectors.joining(", "));
        return data.isDeNovo() ? "" : Protein.description(data.protein(), data.potency()).getString();
    }

    private static List<Component> bonuses(ProteinData data, ProteinData.Resolved protein) {
        List<Component> out = new ArrayList<>();
        for (Protein.Modifier m : protein.attributes())
            out.add(m.attribute().value().toComponent(new AttributeModifier(ProteinData.DE_NOVO, m.at(data.potency()), m.operation()), TooltipFlag.NORMAL));
        return out;
    }

    private static List<Component> rowTooltip(ProteinData data, ProteinData.Resolved protein) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(fullName(data)));
        AmpouleItem.describe(data, lines::add);
        if (protein != null && data.potency() > 1 && !Protein.hasLevelText(data.protein(), data.potency()) && !protein.attributes().isEmpty()) {
            lines.add(Component.translatable("screen.geneticengineering.level", "I".repeat(data.potency())).withColor(GRAY));
            lines.addAll(bonuses(data, protein));
        }
        return lines;
    }

    private static List<Component> loadTooltip(int stage) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("screen.geneticengineering.overload"));
        if (!Config.REJECTION.get()) lines.add(Component.translatable("screen.geneticengineering.overload.off").withColor(GRAY));
        else for (int i = 1; i <= 3; i++)
            lines.add(Component.translatable("screen.geneticengineering.overload." + i).withColor(stage == i ? GeneticEngineeringClient.stageColor(i) : GRAY));
        lines.add(Component.translatable("screen.geneticengineering.overload.more").withColor(GRAY));
        return lines;
    }
}
