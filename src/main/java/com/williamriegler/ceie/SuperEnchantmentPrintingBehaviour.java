package com.williamriegler.ceie;

import com.mojang.serialization.DataResult;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceHelper;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterBlockEntity;
import plus.dragons.createenchantmentindustry.common.fluids.printer.behaviour.EnchantedBookPrintingBehaviour;
import plus.dragons.createenchantmentindustry.common.fluids.printer.behaviour.PrintingBehaviour;
import plus.dragons.createenchantmentindustry.common.processing.enchanter.EnchantingTemplateItem;
import plus.dragons.createenchantmentindustry.common.registry.CEIEnchantments;
import plus.dragons.createenchantmentindustry.config.CEIConfig;

/** Registered ahead of EI's book copier, and selected only by Super Printers. */
public final class SuperEnchantmentPrintingBehaviour implements PrintingBehaviour {
    private final SmartFluidTankBehaviour tank;
    private final ItemStack original;
    private final ItemEnchantments enchantments;
    private final int cost;

    private SuperEnchantmentPrintingBehaviour(SmartFluidTankBehaviour tank, ItemStack original, ItemEnchantments enchantments) {
        this.tank = tank;
        this.original = original.copyWithCount(1);
        this.enchantments = enchantments;
        long total = enchantments.entrySet().stream().mapToLong(entry ->
                Math.max(0, EnchantedBookPrintingBehaviour.getPrintingCost(entry.getKey(), entry.getIntValue()))).sum();
        this.cost = (int) Math.min(Integer.MAX_VALUE, total);
    }

    public static ItemEnchantments readEnchantments(ItemStack stack) {
        var merged = new ItemEnchantments.Mutable(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        for (var entry : stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).entrySet()) {
            merged.upgrade(entry.getKey(), entry.getIntValue());
        }
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            merged.upgrade(entry.getKey(), entry.getIntValue());
        }
        return merged.toImmutable();
    }

    public static Optional<DataResult<PrintingBehaviour>> create(Level level, SmartFluidTankBehaviour tank, ItemStack source) {
        if (!(tank.blockEntity instanceof SuperPrinterBlockEntity)
                || !CEIConfig.fluids().enableEnchantedBookPrinting.get()) return Optional.empty();
        ItemEnchantments sourceEnchantments = readEnchantments(source);
        if (sourceEnchantments.isEmpty()) return Optional.empty();
        if (sourceEnchantments.keySet().stream().anyMatch(enchantment -> enchantment.is(CEIEnchantments.MOD_TAGS.printingDeny))) {
            if (CEIConfig.fluids().printingEnchantedBookDenylistStopCopying.get()) {
                return Optional.of(DataResult.error(() -> "create_enchantment_industry.gui.printer.enchanted_book.denied"));
            }
            var allowed = new ItemEnchantments.Mutable(sourceEnchantments);
            allowed.removeIf(enchantment -> enchantment.is(CEIEnchantments.MOD_TAGS.printingDeny));
            sourceEnchantments = allowed.toImmutable();
            if (sourceEnchantments.isEmpty()) {
                return Optional.of(DataResult.error(() -> "create_enchantment_industry.gui.printer.enchanted_book.all_denied"));
            }
        }
        return Optional.of(DataResult.success(new SuperEnchantmentPrintingBehaviour(tank, source, sourceEnchantments)));
    }

    private boolean storesEnchantments(ItemStack stack) {
        return stack.is(Items.BOOK) || stack.getItem() instanceof EnchantingTemplateItem;
    }

    private ItemStack resultFor(ItemStack target) {
        if (target.isEmpty() || target.is(Items.ENCHANTED_BOOK)) return ItemStack.EMPTY;
        if (!readEnchantments(target).isEmpty()) return ItemStack.EMPTY;
        boolean stored = storesEnchantments(target);
        var merged = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (var entry : enchantments.entrySet()) {
            var incoming = entry.getKey();
            if (!stored) {
                if (!target.supportsEnchantment(incoming)) return ItemStack.EMPTY;
                for (var existing : merged.keySet()) {
                    if (!incoming.equals(existing) && !Enchantment.areCompatible(incoming, existing)) return ItemStack.EMPTY;
                }
            }
            merged.upgrade(incoming, entry.getIntValue());
        }
        ItemStack result = target.is(Items.BOOK) ? target.transmuteCopy(Items.ENCHANTED_BOOK, 1) : target.copyWithCount(1);
        result.set(stored ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS, merged.toImmutable());
        return result;
    }

    @Override public boolean isValid() { return cost > 0 && cost <= tank.getPrimaryHandler().getCapacity(); }
    @Override public boolean isSafeNBT() { return false; }
    @Override public int getRequiredItemCount(Level level, ItemStack stack) { return resultFor(stack).isEmpty() ? 0 : 1; }

    @Override public int getRequiredFluidAmount(Level level, ItemStack stack, FluidStack fluid) {
        if (!fluid.getFluid().isSame(ExpansionContent.SUPER_EXPERIENCE.get().getSource()) || resultFor(stack).isEmpty()) return 0;
        return ExperienceHelper.getFluidFromExperience(fluid, cost);
    }

    @Override public ItemStack getResult(Level level, ItemStack stack, FluidStack fluid) {
        return getRequiredFluidAmount(level, stack, fluid) > 0 ? resultFor(stack) : ItemStack.EMPTY;
    }

    @Override public void onFinished(Level level, BlockPos pos, PrinterBlockEntity printer) {
        level.playSound(null, pos.below(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1, 1);
    }

    @Override public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        tooltip.add(Component.translatable("create_enchantment_industry_expansion.super_printer.source", original.getHoverName()));
        tooltip.add(Component.translatable("create_enchantment_industry_expansion.super_printer.cost", cost).withStyle(ChatFormatting.AQUA));
        for (var entry : enchantments.entrySet()) tooltip.add(Enchantment.getFullname(entry.getKey(), entry.getIntValue()));
        return true;
    }
}
