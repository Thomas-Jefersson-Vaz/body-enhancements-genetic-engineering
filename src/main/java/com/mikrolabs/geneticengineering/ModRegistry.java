package com.mikrolabs.geneticengineering;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.mikrolabs.geneticengineering.core.Ability;
import com.mikrolabs.geneticengineering.core.Amino;
import com.mikrolabs.geneticengineering.core.Balance;
import com.mikrolabs.geneticengineering.core.Promoter;
import com.mikrolabs.geneticengineering.data.Codecs;
import com.mikrolabs.geneticengineering.data.Extraction;
import com.mikrolabs.geneticengineering.data.Genome;
import com.mikrolabs.geneticengineering.data.Protein;
import com.mikrolabs.geneticengineering.data.ProteinData;
import com.mikrolabs.geneticengineering.item.AminoItem;
import com.mikrolabs.geneticengineering.item.AmpouleItem;
import com.mikrolabs.geneticengineering.item.ChaperoneItem;
import com.mikrolabs.geneticengineering.item.GuideItem;
import com.mikrolabs.geneticengineering.item.ModifierItem;
import com.mikrolabs.geneticengineering.item.SequenceItem;
import com.mikrolabs.geneticengineering.item.SerumItem;
import com.mikrolabs.geneticengineering.machine.MachineBlock;
import com.mikrolabs.geneticengineering.machine.MachineBlockEntity;
import com.mikrolabs.geneticengineering.machine.MachineKind;
import com.mikrolabs.geneticengineering.machine.MachineMenu;
import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

public final class ModRegistry {
    private static final String ID = GeneticEngineering.MOD_ID;

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, ID);

    // --- data -----------------------------------------------------------------------------------------------------
    public static final DataMapType<Item, Extraction> EXTRACTION = DataMapType
            .builder(GeneticEngineering.id("extraction"), Registries.ITEM, Extraction.CODEC).synced(Extraction.CODEC, false).build();

    public static final Supplier<DataComponentType<ProteinData>> PROTEIN = COMPONENTS.registerComponentType("protein",
            b -> b.persistent(ProteinData.CODEC).networkSynchronized(ByteBufCodecs.fromCodec(ProteinData.CODEC)));
    /** Level of an amino acid; absent for level I. */
    public static final Supplier<DataComponentType<Integer>> LEVEL = COMPONENTS.registerComponentType("level",
            b -> b.persistent(Codec.intRange(1, Balance.MAX_POTENCY)).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final Supplier<DataComponentType<Identifier>> SEQUENCE = COMPONENTS.registerComponentType("sequence",
            b -> b.persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC));

    public static final Supplier<AttachmentType<Genome>> GENOME = ATTACHMENTS.register("genome",
            () -> AttachmentType.builder(() -> Genome.EMPTY).serialize(Genome.MAP_CODEC)
                    .sync((holder, to) -> holder == to, ByteBufCodecs.fromCodec(Genome.CODEC)).build());

    /** Game time at which Telomerin and Voidin work again. Kept after death, or dying would recharge them. */
    public static final Supplier<AttachmentType<Map<Ability, Long>>> COOLDOWNS = ATTACHMENTS.register("cooldowns",
            () -> AttachmentType.<Map<Ability, Long>>builder(() -> Map.of()).serialize(Codec.unboundedMap(Codecs.ABILITY, Codec.LONG).fieldOf("until")).copyOnDeath().build());

    // --- machines -------------------------------------------------------------------------------------------------
    public static final DeferredBlock<MachineBlock> EXTRACTOR = machine(MachineKind.EXTRACTOR);
    public static final DeferredBlock<MachineBlock> SEQUENCER = machine(MachineKind.SEQUENCER);
    public static final DeferredBlock<MachineBlock> SYNTHESIZER = machine(MachineKind.SYNTHESIZER);

    public static final Supplier<BlockEntityType<MachineBlockEntity>> MACHINE_BE = BLOCK_ENTITIES.register("machine",
            () -> new BlockEntityType<>(MachineBlockEntity::new, EXTRACTOR.get(), SEQUENCER.get(), SYNTHESIZER.get()));
    public static final Supplier<MenuType<MachineMenu>> MACHINE_MENU = MENUS.register("machine", () -> IMenuTypeExtension.create(MachineMenu::new));

    // --- items ----------------------------------------------------------------------------------------------------
    public static final Map<Amino, DeferredItem<AminoItem>> AMINOS = new EnumMap<>(Amino.class);
    public static final List<DeferredItem<Item>> MATRICES = new ArrayList<>();
    public static final List<DeferredItem<ChaperoneItem>> CHAPERONES = new ArrayList<>();
    public static final Map<Promoter, DeferredItem<ModifierItem>> PROMOTERS = new EnumMap<>(Promoter.class);

    static {
        for (Amino a : Amino.values()) AMINOS.put(a, ITEMS.registerItem(a.id() + "_amino", p -> new AminoItem(a, p)));
    }

    public static final DeferredItem<Item> TEMPLATE = ITEMS.registerSimpleItem("blank_template");
    public static final DeferredItem<SequenceItem> SEQUENCE_ITEM = ITEMS.registerItem("sequence", SequenceItem::new, p -> p.stacksTo(1));
    public static final DeferredItem<AmpouleItem> AMPOULE = ITEMS.registerItem("ampoule", AmpouleItem::new, p -> p.stacksTo(16));

    static {
        for (int t = 1; t <= Balance.MAX_TIER; t++) MATRICES.add(ITEMS.registerSimpleItem("matrix_" + t, p -> p.stacksTo(1)));
        for (int t = 1; t <= Balance.MAX_TIER; t++) {
            int tier = t;
            CHAPERONES.add(ITEMS.registerItem("chaperone_" + t, p -> new ChaperoneItem(tier, p), p -> p.stacksTo(16)));
        }
        for (Promoter pr : Promoter.values()) {
            if (pr != Promoter.CONSTITUTIVE)
                PROMOTERS.put(pr, ITEMS.registerItem("promoter_" + pr.id(), p -> new ModifierItem(d -> d.withPromoter(pr), p)));
        }
    }

    public static final DeferredItem<ModifierItem> GRAFT_VECTOR = ITEMS.registerItem("graft_vector", p -> new ModifierItem(ProteinData::withGraft, p));
    public static final DeferredItem<SerumItem> STABILIZER = ITEMS.registerItem("stabilizer", p -> new SerumItem(false, p), p -> p.stacksTo(16));
    public static final DeferredItem<SerumItem> GENOME_PURGE = ITEMS.registerItem("genome_purge", p -> new SerumItem(true, p), p -> p.stacksTo(16));

    public static final DeferredItem<GuideItem> GUIDE = ITEMS.registerItem("guide", GuideItem::new, p -> p.stacksTo(1));

    // --- sounds ---------------------------------------------------------------------------------------------------
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_INJECT = sound("inject");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_MACHINE = sound("machine_hum");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_COMPLETE = sound("synthesis_complete");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_BLINK = sound("blink");
    public static final DeferredHolder<SoundEvent, SoundEvent> SOUND_REJECT = sound("rejection");

    // --- creative tab ---------------------------------------------------------------------------------------------
    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.geneticengineering")).icon(() -> SYNTHESIZER.asItem().getDefaultInstance())
            .displayItems((params, out) -> {
                ITEMS.getEntries().forEach(h -> {
                    if (h.get() != AMPOULE.get() && h.get() != SEQUENCE_ITEM.get() && (h.get() != GUIDE.get() || GuideItem.available())) out.accept(h.get());
                    if (h.get() instanceof AminoItem a) for (int l = 2; l <= Balance.MAX_POTENCY; l++) out.accept(AminoItem.create(a.amino(), l, 1));
                });
                params.holders().lookupOrThrow(Protein.KEY).listElements()
                        .sorted(java.util.Comparator.comparingInt(h -> h.value().tier())).forEach(h -> {
                            Identifier id = h.key().identifier();
                            out.accept(SequenceItem.create(id));
                            out.accept(AmpouleItem.create(ProteinData.of(id, 1), 0xFF000000 | h.value().color()));
                        });
            }).build());

    private ModRegistry() {}

    private static DeferredBlock<MachineBlock> machine(MachineKind kind) {
        DeferredBlock<MachineBlock> block = BLOCKS.registerBlock(kind.id(), p -> new MachineBlock(kind, p),
                p -> p.strength(3.5F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()
                        .lightLevel(s -> s.getValue(MachineBlock.LIT) ? 7 : 0));
        ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, SoundEvent::createVariableRangeEvent);
    }

    static void register(IEventBus bus) {
        List.of(BLOCKS, ITEMS, COMPONENTS, BLOCK_ENTITIES, MENUS, SOUNDS, TABS, ATTACHMENTS).forEach(r -> r.register(bus));
    }
}
