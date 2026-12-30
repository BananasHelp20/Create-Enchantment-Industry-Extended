package com.williamriegler.ceie.gametest;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.williamriegler.ceie.*;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterBehaviour;
import plus.dragons.createenchantmentindustry.common.fluids.printer.behaviour.PrintingBehaviour;
import plus.dragons.createenchantmentindustry.common.registry.CEIBlocks;
import plus.dragons.createenchantmentindustry.common.registry.CEIFluids;
import plus.dragons.createenchantmentindustry.common.registry.CEIItems;
import plus.dragons.createenchantmentindustry.util.CEIDyeFluids;

@GameTestHolder(CreateEnchantmentIndustryExpansion.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SuperPrinterGameTests {
    private static final BlockPos PRINTER = new BlockPos(3, 3, 3);

    private static FluidStack superFluid(int amount) {
        return new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), amount);
    }

    private static ItemStack enchanted(GameTestHelper helper, ItemStack stack, int level) {
        var enchantment = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
        var mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        mutable.set(enchantment, level);
        boolean stored = stack.is(Items.ENCHANTED_BOOK)
                || stack.is(CEIItems.ENCHANTING_TEMPLATE.get()) || stack.is(CEIItems.SUPER_ENCHANTING_TEMPLATE.get());
        stack.set(stored ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS, mutable.toImmutable());
        return stack;
    }

    private static int unbreaking(GameTestHelper helper, ItemStack stack) {
        return SuperEnchantmentPrintingBehaviour.readEnchantments(stack).getLevel(helper.getLevel().registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING));
    }

    private static PrinterBehaviour printer(GameTestHelper helper) {
        return BlockEntityBehaviour.get(helper.getLevel(), helper.absolutePos(PRINTER), PrinterBehaviour.TYPE);
    }

    private static PrintingBehaviour source(GameTestHelper helper, ItemStack input) {
        helper.assertTrue(printer(helper).setFilter(input), "Super printer must accept enchanted source " + input);
        return printer(helper).getPrintingBehaviour();
    }

    @GameTest(template = "test_empty")
    public static void recipeRequiresHorizontalIngotsAroundPrinter(GameTestHelper helper) {
        var recipe = (CraftingRecipe) helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(
                CreateEnchantmentIndustryExpansion.MOD_ID, "crafting/super_printer")).orElseThrow().value();
        var input = CraftingInput.of(3, 1, List.of(new ItemStack(Items.NETHERITE_INGOT), CEIBlocks.PRINTER.asStack(),
                new ItemStack(Items.NETHERITE_INGOT)));
        helper.assertTrue(recipe.matches(input, helper.getLevel()), "Recipe must place a printer between two netherite ingots horizontally");
        var result = recipe.assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ExpansionContent.SUPER_PRINTER.asItem()) && result.getCount() == 1, "Recipe must make one Super Printer");
        var wrong = CraftingInput.of(3, 1, List.of(new ItemStack(Items.NETHERITE_BLOCK), CEIBlocks.PRINTER.asStack(),
                new ItemStack(Items.NETHERITE_BLOCK)));
        helper.assertTrue(!recipe.matches(wrong, helper.getLevel()), "Netherite blocks must not substitute for ingots");
        var oldRecipe = CraftingInput.of(1, 3, List.of(new ItemStack(Items.NETHERITE_BLOCK), CEIBlocks.PRINTER.asStack(),
                new ItemStack(Items.NETHER_STAR)));
        var vertical = CraftingInput.of(1, 3, input.items());
        helper.assertTrue(!recipe.matches(oldRecipe, helper.getLevel()) && !recipe.matches(vertical, helper.getLevel()),
                "The old ingredients and a vertical arrangement must not craft a Super Printer");
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    public static void experienceSeparationCapacityAndOtherInks(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        BlockPos normalPos = new BlockPos(5, 3, 3);
        helper.setBlock(normalPos, CEIBlocks.PRINTER.get());
        helper.runAtTickTime(5, () -> {
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.NORTH);
            var normal = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(normalPos), Direction.NORTH);
            helper.assertTrue(fluid != null && normal != null && fluid.getTankCapacity(0) == 50_000, "Super Printer must expose a 50,000 mB tank");
            helper.assertTrue(fluid.fill(new FluidStack(CEIFluids.EXPERIENCE, 1000), FluidAction.EXECUTE) == 0
                            && !fluid.isFluidValid(0, new FluidStack(CEIFluids.EXPERIENCE, 1000)), "Super Printer must reject normal experience");
            helper.assertTrue(normal.fill(superFluid(1000), FluidAction.EXECUTE) == 0 && !normal.isFluidValid(0, superFluid(1000)),
                    "Normal Printer must reject super experience");
            helper.assertTrue(fluid.fill(superFluid(51_000), FluidAction.SIMULATE) == 50_000 && fluid.getFluidInTank(0).isEmpty(),
                    "Simulating a fill must not change tank contents");
            helper.assertTrue(fluid.fill(superFluid(51_000), FluidAction.EXECUTE) == 50_000
                            && fluid.fill(superFluid(1), FluidAction.EXECUTE) == 0, "Capacity must accept exactly 50 buckets without overflow");
            var be = helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER));
            var saved = be.saveWithoutMetadata(helper.getLevel().registryAccess());
            be.loadWithComponents(saved, helper.getLevel().registryAccess());
            helper.assertTrue(fluid.getFluidInTank(0).getAmount() == 50_000 && fluid.getTankCapacity(0) == 50_000,
                    "Tank capacity and contents must survive saving");
            fluid.drain(50_000, FluidAction.EXECUTE);
            FluidStack ink = new FluidStack(CEIDyeFluids.get(DyeColor.BLACK), 1000);
            helper.assertTrue(fluid.fill(ink, FluidAction.EXECUTE) == 1000 && normal.fill(ink, FluidAction.EXECUTE) == 1000,
                    "Both printer variants must retain support for other printing inks");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void allEnchantedSourcesPrintToItemsBooksAndBothTemplates(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        helper.runAtTickTime(5, () -> {
            var inputs = List.of(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_CHESTPLATE),
                    new ItemStack(Items.ENCHANTED_BOOK), CEIItems.ENCHANTING_TEMPLATE.asStack(), CEIItems.SUPER_ENCHANTING_TEMPLATE.asStack());
            for (var input : inputs) {
                enchanted(helper, input, 3);
                var before = input.copy();
                var printing = source(helper, input);
                helper.assertTrue(printing instanceof SuperEnchantmentPrintingBehaviour, "Super provider must handle every enchanted source kind");
                var targets = List.of(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_CHESTPLATE), new ItemStack(Items.BOOK),
                        CEIItems.ENCHANTING_TEMPLATE.asStack(), CEIItems.SUPER_ENCHANTING_TEMPLATE.asStack());
                for (var target : targets) {
                    var targetBefore = target.copy();
                    int amount = printing.getRequiredFluidAmount(helper.getLevel(), target, superFluid(50_000));
                    helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), target) == 1 && amount > 0 && amount <= 50_000,
                            "Every compatible target kind needs a valid cost");
                    var result = printing.getResult(helper.getLevel(), target, superFluid(amount));
                    helper.assertTrue(unbreaking(helper, result) == 3 && result.getCount() == 1,
                            "Unbreaking III must copy exactly from " + input + " to " + target);
                    helper.assertTrue(result.is(target.is(Items.BOOK) ? Items.ENCHANTED_BOOK : target.getItem()),
                            "Target item must stay the same, except a blank book becomes enchanted");
                    helper.assertTrue(ItemStack.isSameItemSameComponents(target, targetBefore), "Previewing printing must not mutate target items");
                }
                helper.assertTrue(ItemStack.isSameItemSameComponents(input, before), "Source must not be consumed or modified");
            }
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void preservesUnenchantedItemDataAndRejectsEnchantedTargets(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        helper.runAtTickTime(5, () -> {
            var printing = source(helper, enchanted(helper, new ItemStack(Items.DIAMOND_SWORD), 3));
            var target = new ItemStack(Items.IRON_SWORD);
            target.setDamageValue(17);
            target.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Keep this name"));
            var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            var result = printing.getResult(helper.getLevel(), target, superFluid(50_000));
            helper.assertTrue(result.getDamageValue() == 17 && result.getHoverName().getString().equals("Keep this name")
                            && unbreaking(helper, result) == 3,
                    "Copying must preserve the unenchanted target's damage and name");
            for (var alreadyEnchanted : List.of(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_CHESTPLATE),
                    new ItemStack(Items.ENCHANTED_BOOK), CEIItems.ENCHANTING_TEMPLATE.asStack(), CEIItems.SUPER_ENCHANTING_TEMPLATE.asStack())) {
                enchanted(helper, alreadyEnchanted, 1);
                helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), alreadyEnchanted) == 0
                                && printing.getRequiredFluidAmount(helper.getLevel(), alreadyEnchanted, superFluid(50_000)) == 0
                                && printing.getResult(helper.getLevel(), alreadyEnchanted, superFluid(50_000)).isEmpty(),
                        "Every enchanted target kind must be rejected, even when its enchantment level is lower");
            }
            helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), new ItemStack(Items.DIRT)) == 0,
                    "Unsupported target items must be rejected");
            helper.assertTrue(printing.getRequiredFluidAmount(helper.getLevel(), new ItemStack(Items.IRON_SWORD),
                    new FluidStack(CEIFluids.EXPERIENCE, 50_000)) == 0, "Normal experience must not pay for super printing");
            var sharp = new ItemStack(Items.DIAMOND_SWORD);
            sharp.enchant(enchantments.getOrThrow(Enchantments.SHARPNESS), 3);
            printing = source(helper, sharp);
            var smite = new ItemStack(Items.IRON_SWORD);
            smite.enchant(enchantments.getOrThrow(Enchantments.SMITE), 3);
            helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), smite) == 0,
                    "Incompatible enchantments must not be overwritten");
            helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), new ItemStack(Items.IRON_CHESTPLATE)) == 0,
                    "Sword-only enchantments must not be copied onto armor");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 300)
    public static void enchantedBooksAreSourcesButNeverPrintingTargets(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        helper.setBlock(PRINTER.below(2), AllBlocks.DEPOT.get());
        var target = enchanted(helper, new ItemStack(Items.ENCHANTED_BOOK), 1);
        var before = target.copy();
        helper.runAtTickTime(5, () -> {
            var printing = source(helper, enchanted(helper, new ItemStack(Items.ENCHANTED_BOOK), 3));
            helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), target) == 0
                            && printing.getRequiredFluidAmount(helper.getLevel(), target, superFluid(1000)) == 0
                            && printing.getResult(helper.getLevel(), target, superFluid(1000)).isEmpty(),
                    "Existing enchanted books must not be printed on or charged for");
            helper.assertTrue(printing.getRequiredItemCount(helper.getLevel(), new ItemStack(Items.BOOK)) == 1,
                    "Enchanted book sources must still be able to print onto blank books");
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.UP);
            fluid.fill(superFluid(1000), FluidAction.EXECUTE);
            var depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER.below(2)));
            depot.setHeldItem(target);
        });
        helper.runAtTickTime(100, () -> {
            var depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER.below(2)));
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.UP);
            helper.assertTrue(ItemStack.isSameItemSameComponents(depot.getHeldItem(), before)
                            && fluid.getFluidInTank(0).getAmount() == 1000,
                    "An enchanted book on a real depot must remain unchanged and consume no super experience");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 300)
    public static void realDepotPrintingConsumesOnlyTheRequiredSuperFluid(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        helper.setBlock(PRINTER.below(2), AllBlocks.DEPOT.get());
        int[] cost = {0};
        ItemStack original = enchanted(helper, new ItemStack(Items.DIAMOND_SWORD), 3);
        helper.runAtTickTime(5, () -> {
            var printing = source(helper, original);
            var depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER.below(2)));
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.UP);
            cost[0] = printing.getRequiredFluidAmount(helper.getLevel(), new ItemStack(Items.IRON_SWORD), superFluid(50_000));
            fluid.fill(superFluid(50_000), FluidAction.EXECUTE);
            depot.setHeldItem(new ItemStack(Items.IRON_SWORD));
        });
        helper.succeedWhen(() -> {
            var depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER.below(2)));
            helper.assertTrue(depot != null && unbreaking(helper, depot.getHeldItem()) == 3, "Actual depot output must gain Unbreaking III");
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.UP);
            helper.assertTrue(cost[0] > 0 && fluid.getFluidInTank(0).getAmount() == 50_000 - cost[0],
                    "Actual printing must consume the configured enchantment cost exactly once");
            helper.assertTrue(ItemStack.isSameItemSameComponents(printer(helper).getFilter(), original),
                    "Ghost source enchantments must remain intact after printing");
        });
    }

    @GameTest(template = "test_empty")
    public static void enchantedSourceSurvivesReloadButIsNotCopiedIntoSchematics(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        helper.runAtTickTime(5, () -> {
            var original = enchanted(helper, CEIItems.SUPER_ENCHANTING_TEMPLATE.asStack(), 3);
            source(helper, original);
            var be = helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER));
            var saved = be.saveWithoutMetadata(helper.getLevel().registryAccess());
            be.loadWithComponents(saved, helper.getLevel().registryAccess());
            helper.assertTrue(ItemStack.isSameItemSameComponents(printer(helper).getFilter(), original)
                            && printer(helper).getPrintingBehaviour().getRequiredItemCount(helper.getLevel(), new ItemStack(Items.IRON_SWORD)) == 1,
                    "Saving and loading must retain the enchanted template and restore the custom copying behaviour");
            var safe = new net.minecraft.nbt.CompoundTag();
            printer(helper).writeSafe(safe, helper.getLevel().registryAccess());
            helper.assertTrue(!safe.contains(PrinterBehaviour.TEMPLATE), "Schematic data must not create free enchanted source templates");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 300)
    public static void otherNormalPrinterModesStillProcessOnDepots(GameTestHelper helper) {
        helper.setBlock(PRINTER, ExpansionContent.SUPER_PRINTER.get());
        helper.setBlock(PRINTER.below(2), AllBlocks.DEPOT.get());
        int[] cost = {0};
        helper.runAtTickTime(5, () -> {
            var nameTag = new ItemStack(Items.NAME_TAG);
            nameTag.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Printed by Super Printer"));
            helper.assertTrue(printer(helper).setFilter(nameTag), "Super Printer must retain normal name-tag printing");
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.UP);
            fluid.fill(new FluidStack(CEIDyeFluids.get(DyeColor.BLACK), 1000), FluidAction.EXECUTE);
            cost[0] = printer(helper).getPrintingBehaviour().getRequiredFluidAmount(helper.getLevel(), new ItemStack(Items.STONE), fluid.getFluidInTank(0));
            var depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER.below(2)));
            depot.setHeldItem(new ItemStack(Items.STONE));
        });
        helper.succeedWhen(() -> {
            var depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(PRINTER.below(2)));
            helper.assertTrue(depot != null && depot.getHeldItem().getHoverName().getString().equals("Printed by Super Printer"),
                    "Inherited name printing must produce the named item on a real depot");
            var fluid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, helper.absolutePos(PRINTER), Direction.UP);
            helper.assertTrue(cost[0] > 0 && fluid.getFluidInTank(0).getAmount() == 1000 - cost[0],
                    "Inherited printing modes must retain their normal ink cost");
        });
    }

    @GameTest(template = "test_empty")
    public static void normalPrinterKeepsItsBookOnlyEnchantmentPrinting(GameTestHelper helper) {
        helper.setBlock(PRINTER, CEIBlocks.PRINTER.get());
        helper.runAtTickTime(5, () -> {
            var book = enchanted(helper, new ItemStack(Items.ENCHANTED_BOOK), 3);
            helper.assertTrue(printer(helper).setFilter(book), "Normal printer must still accept enchanted books");
            var printing = printer(helper).getPrintingBehaviour();
            helper.assertTrue(!(printing instanceof SuperEnchantmentPrintingBehaviour)
                            && printing.getRequiredItemCount(helper.getLevel(), new ItemStack(Items.BOOK)) == 1
                            && printing.getRequiredItemCount(helper.getLevel(), new ItemStack(Items.IRON_SWORD)) == 0,
                    "Normal printer must retain its book-to-book restrictions");
            helper.assertTrue(printing.getRequiredFluidAmount(helper.getLevel(), new ItemStack(Items.BOOK),
                    new FluidStack(CEIFluids.EXPERIENCE, 1000)) > 0, "Normal experience must still work in normal printers");
            helper.succeed();
        });
    }
}
