package com.williamriegler.ceie.gametest;

import com.mojang.serialization.JsonOps;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlock;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.williamriegler.ceie.ChargingGlassBlock;
import com.williamriegler.ceie.CreateEnchantmentIndustryExpansion;
import com.williamriegler.ceie.ExpansionContent;
import com.williamriegler.ceie.ExpansionRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.capabilities.Capabilities;
import plus.dragons.createdragonsplus.common.registry.CDPBlocks;
import plus.dragons.createenchantmentindustry.common.registry.CEICreativeModeTabs;
import plus.dragons.createenchantmentindustry.common.fluids.experience.BlazeExperienceBlockEntity;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceFuel;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour.ValueSettings;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.AABB;
import net.minecraft.nbt.CompoundTag;
import com.williamriegler.ceie.SuperExperienceValues;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceHatchBlockEntity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceHelper;
import plus.dragons.createenchantmentindustry.common.registry.CEIBlocks;
import plus.dragons.createenchantmentindustry.common.registry.CEIFluids;
import plus.dragons.createenchantmentindustry.common.registry.CEIItems;

/** Development-only integration tests; excluded from release jars. */
@GameTestHolder(CreateEnchantmentIndustryExpansion.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExpansionGameTests {
    @GameTest(template = "test_empty")
    public static void creativeInventoryBuildsWithoutDuplicateItems(GameTestHelper helper) {
        CreativeModeTab tab = CEICreativeModeTabs.BASE.value();
        helper.assertTrue(BuiltInRegistries.CREATIVE_MODE_TAB.keySet().stream()
                .noneMatch(id -> id.getNamespace().equals(CreateEnchantmentIndustryExpansion.MOD_ID)),
                "Expansion must not register its own creative tab");
        // Opening the inventory rebuilds tab contents, including Registrate's event additions.
        for (boolean hasPermissions : new boolean[]{true, false, true}) {
            CreativeModeTabs.tryRebuildTabContents(FeatureFlags.DEFAULT_FLAGS, hasPermissions, helper.getLevel().registryAccess());
            var items = tab.getDisplayItems();
            helper.assertTrue(items.stream().anyMatch(stack -> stack.is(CEIBlocks.BLAZE_ENCHANTER.asItem())),
                    "Enchantment Industry's original items must remain in the shared tab");
            helper.assertTrue(items.stream().filter(stack -> stack.is(ExpansionContent.THUNDER_BLOCK.get().asItem())).count() == 1, "Thunder block must appear exactly once");
            helper.assertTrue(items.stream().filter(stack -> stack.is(ExpansionContent.SUPER_EXPERIENCE.getBucket().get())).count() == 1, "Super experience bucket must appear exactly once");
            helper.assertTrue(items.stream().filter(stack -> stack.is(ExpansionContent.SUPER_PRINTER.asItem())).count() == 1,
                    "Super Printer must appear exactly once in Enchantment Industry's existing tab");
        }
        helper.succeed();
    }

    @GameTest(template = "test_empty", timeoutTicks = 240)
    public static void fiveDistinctLightningBolts(GameTestHelper helper) {
        BlockPos glass = new BlockPos(3, 1, 3);
        BlockPos rod = glass.above();
        helper.setBlock(glass, Blocks.GLASS);
        helper.setBlock(rod, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING, Direction.UP));
        for (int strike = 1; strike <= 5; strike++) {
            int number = strike;
            int tick = 5 + (strike - 1) * 40;
            helper.runAtTickTime(tick, () -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(helper.getLevel());
                bolt.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(rod).above()));
                helper.getLevel().addFreshEntity(bolt);
            });
            helper.runAtTickTime(tick + 30, () -> {
                if (number == 5) {
                    helper.assertBlockPresent(ExpansionContent.THUNDER_BLOCK.get(), glass);
                    helper.assertBlockPresent(Blocks.LIGHTNING_ROD, rod);
                    helper.succeed();
                } else {
                    BlockState state = helper.getLevel().getBlockState(helper.absolutePos(glass));
                    helper.assertTrue(state.is(ExpansionContent.CHARGING_GLASS.get()), "Glass must remain partially charged before strike five");
                    helper.assertTrue(state.getValue(ChargingGlassBlock.STRIKES) == number, "Each bolt must count once despite repeated flashes");
                }
            });
        }
    }

    @GameTest(template = "test_empty")
    public static void chargeSurvivesSerializationAndReplacementResets(GameTestHelper helper) {
        BlockPos glass = new BlockPos(2, 1, 2);
        BlockPos rod = helper.absolutePos(glass.above());
        helper.setBlock(glass, Blocks.GLASS);
        helper.setBlock(glass.above(), Blocks.LIGHTNING_ROD);
        strikeRod(helper, rod, 3);
        BlockState state = helper.getLevel().getBlockState(helper.absolutePos(glass));
        var saved = BlockState.CODEC.encodeStart(JsonOps.INSTANCE, state).getOrThrow();
        BlockState restored = BlockState.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow();
        helper.assertTrue(restored.getValue(ChargingGlassBlock.STRIKES) == 3, "Partial charges must serialize with the block");
        helper.setBlock(glass, restored);
        strikeRod(helper, rod, 2);
        helper.assertBlockPresent(ExpansionContent.THUNDER_BLOCK.get(), glass);
        helper.setBlock(glass, Blocks.GLASS);
        strikeRod(helper, rod, 1);
        helper.assertTrue(helper.getLevel().getBlockState(helper.absolutePos(glass)).getValue(ChargingGlassBlock.STRIKES) == 1, "Replacement glass must start at one strike");
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    public static void onlyGlassDirectlyBelowUprightRodCharges(GameTestHelper helper) {
        BlockPos rod = new BlockPos(3, 2, 3);
        helper.setBlock(rod.below(), Blocks.GLASS);
        helper.setBlock(rod, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING, Direction.EAST));
        strikeRod(helper, helper.absolutePos(rod), 5);
        helper.assertBlockPresent(Blocks.GLASS, rod.below());
        helper.setBlock(rod, Blocks.LIGHTNING_ROD);
        helper.setBlock(rod.below(), Blocks.WHITE_STAINED_GLASS);
        strikeRod(helper, helper.absolutePos(rod), 5);
        helper.assertBlockPresent(Blocks.WHITE_STAINED_GLASS, rod.below());
        helper.setBlock(rod.below(), Blocks.GLASS);
        helper.setBlock(rod, Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.POWERED, true));
        helper.assertBlockPresent(Blocks.GLASS, rod.below());
        helper.succeed();
    }

    @GameTest(template = "test_empty", timeoutTicks = 1200)
    public static void fanProcessesDepotThroughThunderGlass(GameTestHelper helper) {
        BlockPos fanPos = new BlockPos(1, 2, 3);
        BlockPos thunder = fanPos.east();
        BlockPos depotPos = new BlockPos(4, 1, 3);
        helper.setBlock(fanPos, AllBlocks.ENCASED_FAN.getDefaultState().setValue(EncasedFanBlock.FACING, Direction.EAST));
        helper.setBlock(fanPos.west(), AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(CreativeMotorBlock.FACING, Direction.EAST));
        helper.setBlock(thunder, ExpansionContent.THUNDER_BLOCK.get());
        helper.setBlock(depotPos, AllBlocks.DEPOT.get());
        helper.runAtTickTime(5, () -> {
            EncasedFanBlockEntity fan = (EncasedFanBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(fanPos));
            CreativeMotorBlockEntity motor = (CreativeMotorBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(fanPos.west()));
            motor.generatedSpeed.setValue(256);
            motor.updateGeneratedRotation();
            fan.airCurrent.rebuild();
            helper.assertTrue(AirCurrent.getFlowLimit(helper.getLevel(), helper.absolutePos(fanPos), 5, Direction.EAST) >= 4, "Thunder glass must allow fan airflow through");
            DepotBlockEntity depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(depotPos));
            depot.setHeldItem(AllBlocks.EXPERIENCE_BLOCK.asStack(32));
        });
        helper.succeedWhen(() -> {
            DepotBlockEntity depot = (DepotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(depotPos));
            EncasedFanBlockEntity fan = (EncasedFanBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(fanPos));
            helper.assertTrue(depot != null && depot.getHeldItem().is(CEIBlocks.SUPER_EXPERIENCE_BLOCK.get().asItem()) && depot.getHeldItem().getCount() == 32, "Fan must convert all 32 experience blocks on a depot; held=" + (depot == null ? "missing" : depot.getHeldItem()) + ", fan speed=" + (fan == null ? "missing" : fan.getSpeed()));
            helper.assertBlockPresent(ExpansionContent.THUNDER_BLOCK.get(), thunder);
        });
    }

    @GameTest(template = "test_empty")
    public static void bulkNuggetsAndUnrelatedItems(GameTestHelper helper) {
        var fan = ExpansionRecipes.THUNDERING_FAN.get();
        var level = helper.getLevel();
        ItemStack input = AllItems.EXP_NUGGET.asStack(64);
        ItemEntity dropped = new ItemEntity(level, 0, 0, 0, input);
        helper.assertTrue(fan.canProcess(input, level), "Experience nuggets need a thundering recipe");
        boolean converted = false;
        for (int tick = 0; tick < 2000 && !converted; tick++) converted = FanProcessing.applyProcessing(dropped, fan);
        helper.assertTrue(converted && dropped.getItem().is(CEIItems.SUPER_EXPERIENCE_NUGGET.get()) && dropped.getItem().getCount() == 64, "Dropped stack conversion must preserve all 64 nuggets");
        helper.assertTrue(!fan.canProcess(new ItemStack(Items.COBBLESTONE), level), "Unrelated items must be unaffected");
        helper.assertTrue(!fan.canProcess(CEIItems.SUPER_EXPERIENCE_NUGGET.asStack(), level), "Super nuggets must not be processed again");
        helper.assertTrue(fan.process(new ItemStack(Items.COBBLESTONE), level) == null, "Missing recipes must leave items alone");
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    public static void experienceBucketThundersWithoutDuplicatingContainer(GameTestHelper helper) {
        var fan = ExpansionRecipes.THUNDERING_FAN.get();
        var level = helper.getLevel();
        ItemStack input = new ItemStack(CEIItems.EXPERIENCE_BUCKET.get());
        var superBucket = ExpansionContent.SUPER_EXPERIENCE.getBucket().get();
        helper.assertTrue(fan.canProcess(input, level), "Experience buckets must have a thundering recipe");
        var outputs = fan.process(input, level);
        helper.assertTrue(outputs != null && outputs.size() == 1 && outputs.getFirst().is(superBucket)
                && outputs.getFirst().getCount() == 1, "One experience bucket must become exactly one super experience bucket, without an extra empty bucket");
        helper.assertTrue(input.getCount() == 1 && input.is(CEIItems.EXPERIENCE_BUCKET.get()), "Recipe checks must not mutate the input stack");

        ItemEntity dropped = new ItemEntity(level, 0, 0, 0, input.copy());
        boolean converted = false;
        for (int tick = 0; tick < 2000 && !converted; tick++) converted = FanProcessing.applyProcessing(dropped, fan);
        helper.assertTrue(converted && dropped.getItem().is(superBucket) && dropped.getItem().getCount() == 1,
                "Dropped experience buckets must convert through standard fan processing");

        TransportedItemStack transported = new TransportedItemStack(input.copy());
        boolean transportedConverted = false;
        for (int tick = 0; tick < 2000 && !transportedConverted; tick++) {
            var result = FanProcessing.applyProcessing(transported, level, fan);
            if (!result.doesNothing()) {
                helper.assertTrue(result.getOutputs().size() == 1 && result.getOutputs().getFirst().stack.is(superBucket)
                        && result.getOutputs().getFirst().stack.getCount() == 1,
                        "Belt and depot processing must return exactly one filled bucket");
                transportedConverted = true;
            }
        }
        helper.assertTrue(transportedConverted, "Transported experience bucket processing must finish");
        helper.assertTrue(!fan.canProcess(new ItemStack(Items.BUCKET), level), "Empty buckets must stay unchanged");
        helper.assertTrue(!fan.canProcess(new ItemStack(superBucket), level), "Super experience buckets must not be processed again");
        helper.succeed();
    }




    @GameTest(template = "test_empty")
    public static void normalHatchCannotUpgradePlayerExperience(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CEIBlocks.EXPERIENCE_HATCH.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        helper.setBlock(pos.east(), AllBlocks.FLUID_TANK.get());
        helper.runAtTickTime(5, () -> {
            var hatch = (ExperienceHatchBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos));
            ItemStack bucket = new ItemStack(ExpansionContent.SUPER_EXPERIENCE.getBucket().get());
            helper.assertTrue(hatch.behaviour.setFilter(bucket), "Normal hatch must permit selecting super experience for withdrawal");
            CompoundTag oldFilter = new CompoundTag();
            oldFilter.put("Filter", bucket.saveOptional(helper.getLevel().registryAccess()));
            oldFilter.putInt("Scroll", 0);
            hatch.behaviour.read(oldFilter, helper.getLevel().registryAccess(), false);
            helper.assertTrue(hatch.behaviour.getFluidToFill(100).isEmpty()
                            && hatch.behaviour.getFluidToDrain().is(ExpansionContent.SUPER_EXPERIENCE.get().getSource()),
                    "Super filters must block player deposits while permitting withdrawal, including saved filters");
            var tank = (FluidTankBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos.east()));
            tank.getTankInventory().fill(new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), 1000), FluidAction.EXECUTE);
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.giveExperiencePoints(50);
            var state = helper.getLevel().getBlockState(helper.absolutePos(pos));
            var hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(pos)), Direction.WEST, helper.absolutePos(pos), false);
            state.useWithoutItem(helper.getLevel(), player, hit);
            helper.assertTrue(player.totalExperience == 50 && tank.getTankInventory().getFluidAmount() == 1000,
                    "Player XP must never become super fluid");
            player.setShiftKeyDown(true);
            state.useWithoutItem(helper.getLevel(), player, hit);
            helper.assertTrue(tank.getTankInventory().isEmpty()
                            && player.totalExperience == 50 + SuperExperienceValues.getExperience(1000),
                    "Withdrawing super fluid must award the same XP per mB as super nuggets");
            hatch.behaviour.setFilter(ItemStack.EMPTY);
            helper.assertTrue(hatch.behaviour.getFluidToFill(50).is(CEIFluids.EXPERIENCE.get()), "Normal hatch must still deposit normal XP normally");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void fluidHatchTransfersSuperBuckets(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, CDPBlocks.FLUID_HATCH.getDefaultState().setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        helper.setBlock(pos.east(), AllBlocks.FLUID_TANK.get());
        helper.runAtTickTime(5, () -> {
            var tank = (FluidTankBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos.east()));
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            player.giveExperiencePoints(50);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ExpansionContent.SUPER_EXPERIENCE.getBucket().get()));
            var state = helper.getLevel().getBlockState(helper.absolutePos(pos));
            var hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(pos)), Direction.WEST, helper.absolutePos(pos), false);
            state.useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(tank.getTankInventory().getFluidAmount() == 1000
                            && tank.getTankInventory().getFluid().is(ExpansionContent.SUPER_EXPERIENCE.get().getSource())
                            && player.getMainHandItem().is(Items.BUCKET) && player.totalExperience == 50,
                    "Fluid Hatch must store a super bucket and return exactly its empty container, without consuming XP");
            state.useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(tank.getTankInventory().isEmpty()
                            && player.getMainHandItem().is(ExpansionContent.SUPER_EXPERIENCE.getBucket().get()),
                    "Fluid Hatch must refill a bucket with the same super fluid");
            tank.getTankInventory().fill(new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(),
                    tank.getTankInventory().getCapacity() - 500), FluidAction.EXECUTE);
            state.useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(player.getMainHandItem().is(ExpansionContent.SUPER_EXPERIENCE.getBucket().get())
                            && tank.getTankInventory().getFluidAmount() == tank.getTankInventory().getCapacity() - 500,
                    "A hatch must not consume any part of a bucket when less than 1000 mB fits");
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void blazeMachinesHoldFortyBucketsPerExperienceType(GameTestHelper helper) {
        var blocks = java.util.List.of(CEIBlocks.BLAZE_ENCHANTER, CEIBlocks.BLAZE_FORGER, CEIBlocks.CLASSIC_BLAZE_ENCHANTER);
        for (int i = 0; i < blocks.size(); i++) helper.setBlock(new BlockPos(1 + i * 2, 1, 2), blocks.get(i).get());
        helper.runAtTickTime(5, () -> {
            for (int i = 0; i < blocks.size(); i++) {
                BlockPos pos = helper.absolutePos(new BlockPos(1 + i * 2, 1, 2));
                var machine = (BlazeExperienceBlockEntity) helper.getLevel().getBlockEntity(pos);
                var fluids = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.DOWN);
                helper.assertTrue(fluids != null && fluids.getTankCapacity(0) == 40_000 && fluids.getTankCapacity(1) == 40_000,
                        "Both experience reserves must hold 40,000 mB: " + blocks.get(i).getId());
                var normal = new FluidStack(CEIFluids.EXPERIENCE, 41_000);
                var special = new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), 41_000);
                helper.assertTrue(fluids.fill(normal, FluidAction.SIMULATE) == 40_000 && machine.getTotalExperience() == 0,
                        "Simulated insertion must respect capacity without changing contents");
                helper.assertTrue(fluids.fill(normal, FluidAction.EXECUTE) == 40_000
                                && fluids.fill(special, FluidAction.EXECUTE) == 40_000,
                        "Normal and super fluid must fill their own 40,000 mB reserves");
                helper.assertTrue(fluids.fill(normal, FluidAction.EXECUTE) == 0 && fluids.fill(special, FluidAction.EXECUTE) == 0
                                && fluids.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), FluidAction.EXECUTE) == 0,
                        "Full machines must reject overflow and unrelated fluids");
                var saved = machine.saveWithoutMetadata(helper.getLevel().registryAccess());
                machine.loadWithComponents(saved, helper.getLevel().registryAccess());
                helper.assertTrue(machine.getNormalExperience() == 40_000 && machine.getSpecialExperience() == 40_000
                                && fluids.getFluidInTank(1).is(ExpansionContent.SUPER_EXPERIENCE.get().getSource()),
                        "Both reserves and their exposed fluid types must survive saving");
                helper.assertTrue(machine.consumeExperience(1000, true, true) && machine.getSpecialExperience() == 40_000
                                && machine.consumeExperience(1000, true, false) && machine.getSpecialExperience() == 39_000,
                        "Super fluid must remain usable by the machine's special processing");
                var drained = fluids.drain(new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), 1000), FluidAction.EXECUTE);
                helper.assertTrue(drained.getAmount() == 1000 && drained.is(ExpansionContent.SUPER_EXPERIENCE.get().getSource())
                                && machine.getNormalExperience() == 40_000 && machine.getSpecialExperience() == 38_000,
                        "Extracting super fluid must preserve its type and leave normal experience alone");
                helper.assertTrue(machine.applyExperienceFuel(ExperienceFuel.special(3), false, false)
                                && machine.getSpecialExperience() == 38_003,
                        "Existing super nugget fuel must still work alongside liquid fuel");
                var fuel = ExperienceFuel.get(helper.getLevel(), new ItemStack(ExpansionContent.SUPER_EXPERIENCE.getBucket().get()));
                helper.assertTrue(fuel != null && fuel.special() && fuel.usingConvertTo().orElseThrow().is(Items.BUCKET)
                                && machine.applyExperienceFuel(fuel, false, false)
                                && machine.getSpecialExperience() == 38_003 + SuperExperienceValues.getExperience(1000),
                        "Super buckets must feed the special reserve and return an empty bucket");
            }
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty")
    public static void superBucketClickActivatesBlazeMachines(GameTestHelper helper) {
        var blocks = java.util.List.of(CEIBlocks.BLAZE_ENCHANTER, CEIBlocks.BLAZE_FORGER);
        for (int i = 0; i < blocks.size(); i++) helper.setBlock(new BlockPos(2 + i * 2, 1, 2), blocks.get(i).get());
        helper.runAtTickTime(5, () -> {
            for (int i = 0; i < blocks.size(); i++) {
                BlockPos pos = helper.absolutePos(new BlockPos(2 + i * 2, 1, 2));
                var player = helper.makeMockPlayer(GameType.SURVIVAL);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ExpansionContent.SUPER_EXPERIENCE.getBucket().get()));
                var state = helper.getLevel().getBlockState(pos);
                state.useItemOn(player.getMainHandItem(), helper.getLevel(), player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(pos), Direction.WEST, pos, false));
                var machine = (BlazeExperienceBlockEntity) helper.getLevel().getBlockEntity(pos);
                helper.assertTrue(machine.getNormalExperience() == 0 && machine.getSpecialExperience() == 1000
                                && machine.getHeatLevelFromBlock() == com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel.SEETHING,
                        "Right-clicking with a super bucket must fill only the super reserve and immediately activate super mode");
                helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "Survival bucket use must return its empty bucket");
            }
            helper.succeed();
        });
    }

    @GameTest(template = "test_empty", timeoutTicks = 400)
    public static void createPumpsActivateBlazeMachinesWithSuperFluid(GameTestHelper helper) {
        var blocks = java.util.List.of(CEIBlocks.BLAZE_ENCHANTER, CEIBlocks.BLAZE_FORGER);
        for (int i = 0; i < blocks.size(); i++) {
            int z = 2 + i * 3;
            helper.setBlock(new BlockPos(1, 1, z), AllBlocks.FLUID_TANK.get());
            helper.setBlock(new BlockPos(2, 1, z), AllBlocks.MECHANICAL_PUMP.getDefaultState()
                    .setValue(com.simibubi.create.content.fluids.pump.PumpBlock.FACING, Direction.EAST));
            helper.setBlock(new BlockPos(3, 1, z), AllBlocks.FLUID_PIPE.getDefaultState()
                    .setValue(net.minecraft.world.level.block.PipeBlock.WEST, true)
                    .setValue(net.minecraft.world.level.block.PipeBlock.EAST, true));
            helper.setBlock(new BlockPos(4, 1, z), blocks.get(i).get());
        }
        helper.runAtTickTime(5, () -> {
            for (int i = 0; i < blocks.size(); i++) {
                int z = 2 + i * 3;
                var tank = (FluidTankBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(1, 1, z)));
                tank.getTankInventory().fill(new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), 1000), FluidAction.EXECUTE);
                var pump = (com.simibubi.create.content.fluids.pump.PumpBlockEntity) helper.getLevel()
                        .getBlockEntity(helper.absolutePos(new BlockPos(2, 1, z)));
                pump.setSpeed(64);
                pump.onSpeedChanged(0);
            }
        });
        helper.succeedWhen(() -> {
            for (int i = 0; i < blocks.size(); i++) {
                int z = 2 + i * 3;
                var machine = (BlazeExperienceBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(4, 1, z)));
                var tank = (FluidTankBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(new BlockPos(1, 1, z)));
                helper.assertTrue(machine.getSpecialExperience() == 1000 && machine.getNormalExperience() == 0
                                && tank.getTankInventory().isEmpty()
                                && machine.getHeatLevelFromBlock() == com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel.SEETHING,
                        "A Create pump must move 1000 mB through a side pipe into the super reserve and activate super mode; "
                                + blocks.get(i).getId() + " super=" + machine.getSpecialExperience());
            }
        });
    }

    @GameTest(template = "test_empty")
    public static void hatchValueMatchesNuggetUse(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(helper.absolutePos(new BlockPos(3, 2, 3))));
        var area = new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(4);
        player.setItemInHand(InteractionHand.MAIN_HAND, AllItems.EXP_NUGGET.asStack());
        AllItems.EXP_NUGGET.get().use(level, player, InteractionHand.MAIN_HAND);
        var normalOrbs = level.getEntitiesOfClass(ExperienceOrb.class, area);
        int normalXp = normalOrbs.stream().mapToInt(ExperienceOrb::getValue).sum();
        normalOrbs.forEach(ExperienceOrb::discard);
        player.setItemInHand(InteractionHand.MAIN_HAND, CEIItems.SUPER_EXPERIENCE_NUGGET.asStack());
        CEIItems.SUPER_EXPERIENCE_NUGGET.get().use(level, player, InteractionHand.MAIN_HAND);
        var superOrbs = level.getEntitiesOfClass(ExperienceOrb.class, area);
        int superXp = superOrbs.stream().mapToInt(ExperienceOrb::getValue).sum();
        superOrbs.forEach(ExperienceOrb::discard);
        helper.assertTrue(normalXp == 3 && superXp > 0, "Nugget use must spawn the expected XP orbs");
        helper.assertTrue(SuperExperienceValues.getExperience(3) == superXp,
                "Withdrawing a nugget's 3 mB grinding yield must award the same XP as using that super nugget");
        helper.succeed();
    }

    @GameTest(template = "test_empty")
    public static void superFluidMatchesExperiencePropertiesAndRecipes(GameTestHelper helper) {
        var normal = CEIFluids.EXPERIENCE.get().getFluidType();
        var source = ExpansionContent.SUPER_EXPERIENCE.get().getSource();
        var fluid = source.getFluidType();
        var probe = new ItemEntity(helper.getLevel(), 0, 0, 0, new ItemStack(Items.STONE));
        helper.assertTrue(normal.getDensity() == fluid.getDensity() && normal.getViscosity() == fluid.getViscosity()
                && normal.getTemperature() == fluid.getTemperature() && normal.getLightLevel() == fluid.getLightLevel(), "Fluid density, viscosity, temperature and luminosity must match normal experience");
        helper.assertTrue(normal.canPushEntity(probe) == fluid.canPushEntity(probe) && normal.canSwim(probe) == fluid.canSwim(probe)
                && normal.getFallDistanceModifier(probe) == fluid.getFallDistanceModifier(probe) && normal.motionScale(probe) == fluid.motionScale(probe), "Fluid entity physics must match normal experience");
        helper.assertTrue(source.getTickDelay(helper.getLevel()) == CEIFluids.EXPERIENCE.get().getTickDelay(helper.getLevel())
                && source.defaultFluidState().getExplosionResistance() == CEIFluids.EXPERIENCE.get().defaultFluidState().getExplosionResistance(), "Fluid flow rate and blast resistance must match");
        helper.assertTrue(ExperienceHelper.getExperienceFromFluid(new FluidStack(source, 27)) == 27, "Experience data map must recognize super experience");
        helper.assertTrue(fluid.isVaporizedOnPlacement(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1)), new FluidStack(source, 1000))
                == normal.isVaporizedOnPlacement(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 1)), new FluidStack(CEIFluids.EXPERIENCE.get(), 1000)), "Both fluids must honor the same CEI placement configuration");
        for (String item : new String[]{"super_experience_nugget", "super_experience_block"}) {
            var recipe = helper.getLevel().getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath("create_enchantment_industry", "grinding/" + item)).orElseThrow().value();
            var processing = (com.simibubi.create.content.processing.recipe.ProcessingRecipe<?, ?>) recipe;
            helper.assertTrue(processing.getFluidResults().getFirst().getFluid() == source, "Super experience grinding must produce the new fluid");
            helper.assertTrue(processing.getFluidResults().getFirst().getAmount() == (item.endsWith("nugget") ? 3 : 27), "Grinding must retain the 3/27 mB ratios");
        }
        helper.succeed();
    }

    private static void strikeRod(GameTestHelper helper, BlockPos rod, int times) {
        for (int i = 0; i < times; i++) {
            BlockState state = helper.getLevel().getBlockState(rod);
            ((LightningRodBlock) state.getBlock()).onLightningStrike(state, helper.getLevel(), rod);
        }
    }
}
