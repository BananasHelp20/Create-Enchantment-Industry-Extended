package com.williamriegler.ceie;

import com.simibubi.create.AllTags;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Rarity;
import com.simibubi.create.content.processing.AssemblyOperatorBlockItem;
import plus.dragons.createenchantmentindustry.common.registry.CEIBlocks;
import plus.dragons.createenchantmentindustry.api.registry.CEIRegistries;
import plus.dragons.createenchantmentindustry.common.fluids.printer.behaviour.PrintingBehaviourProvider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ExpansionContent {
    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath("create_enchantment_industry", "base"));
    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(CreateEnchantmentIndustryExpansion.MOD_ID)
            .defaultCreativeTab(TAB_KEY);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CreateEnchantmentIndustryExpansion.MOD_ID);
    private static final DeferredRegister<PrintingBehaviourProvider> PRINTING = DeferredRegister.create(
            CEIRegistries.PRINTING_BEHAVIOUR_PROVIDER, CreateEnchantmentIndustryExpansion.MOD_ID);

    public static final BlockEntry<SuperPrinterBlock> SUPER_PRINTER = REGISTRATE
            .block("super_printer", SuperPrinterBlock::new)
            .initialProperties(CEIBlocks.PRINTER::get)
            .tag(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
            .item(AssemblyOperatorBlockItem::new).build()
            .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SuperPrinterBlockEntity>> SUPER_PRINTER_ENTITY = BLOCK_ENTITIES.register("super_printer",
            () -> BlockEntityType.Builder.of(SuperPrinterBlockEntity::new, SUPER_PRINTER.get()).build(null));

    static {
        PRINTING.register("super_enchantments", () -> new PrintingBehaviourProvider(
                PrintingBehaviourProvider.BUILTIN_PRIORITY + 1000, SuperEnchantmentPrintingBehaviour::create));
    }

    public static final BlockEntry<ChargingGlassBlock> CHARGING_GLASS = REGISTRATE
            .block("charging_glass", ChargingGlassBlock::new)
            .initialProperties(() -> Blocks.GLASS)
            .register();

    public static final BlockEntry<ThunderBlock> THUNDER_BLOCK = REGISTRATE
            .block("thunder_block", ThunderBlock::new)
            .initialProperties(() -> Blocks.GLASS)
            .properties(p -> p.strength(1.5f).lightLevel(state -> 12))
            .tag(AllTags.AllBlockTags.FAN_TRANSPARENT.tag)
            .simpleItem()
            .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThunderBlockEntity>> THUNDER_BLOCK_ENTITY = BLOCK_ENTITIES.register("thunder_block",
            () -> BlockEntityType.Builder.of(ThunderBlockEntity::new, THUNDER_BLOCK.get()).build(null));

    public static final FluidEntry<BaseFlowingFluid.Flowing> SUPER_EXPERIENCE = REGISTRATE
            .fluid("super_experience", SuperExperienceFluidType.STILL_TEXTURE,
                    SuperExperienceFluidType.FLOWING_TEXTURE, SuperExperienceFluidType.factory())
            .properties(p -> p.rarity(Rarity.UNCOMMON).lightLevel(15).fallDistanceModifier(0f)
                    .canPushEntity(false).canSwim(false).canDrown(false)
                    .pathType(PathType.BLOCKED).adjacentPathType(PathType.BLOCKED))
            .fluidProperties(p -> p.explosionResistance(100f))
            .tag(AllTags.AllFluidTags.BOTTOMLESS_DENY.tag)
            .source(BaseFlowingFluid.Source::new)
            .block().properties(p -> p.lightLevel(state -> 15)).build()
            .bucket().properties(p -> p.rarity(Rarity.UNCOMMON)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true))
            .tag(Tags.Items.BUCKETS).build()
            .register();

    public static void register(IEventBus bus) {
        REGISTRATE.registerEventListeners(bus);
        BLOCK_ENTITIES.register(bus);
        PRINTING.register(bus);
    }

    private ExpansionContent() {}
}
