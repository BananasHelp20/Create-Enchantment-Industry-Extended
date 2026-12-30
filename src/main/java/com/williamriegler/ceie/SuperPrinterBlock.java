package com.williamriegler.ceie;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterBlock;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterBlockEntity;

/** Reuses the printer's placement, wrench, comparator, and depot/belt support. */
public final class SuperPrinterBlock extends PrinterBlock {
    public SuperPrinterBlock(Properties properties) { super(properties); }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(SuperPrinterBlock::new);
    }

    @Override public BlockEntityType<? extends PrinterBlockEntity> getBlockEntityType() {
        return ExpansionContent.SUPER_PRINTER_ENTITY.get();
    }
}
