package com.williamriegler.ceie;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterBlockEntity;
import plus.dragons.createenchantmentindustry.common.registry.CEIFluids;

public final class SuperPrinterBlockEntity extends PrinterBlockEntity {
    public static final int CAPACITY = 50_000;

    public SuperPrinterBlockEntity(BlockPos pos, BlockState state) {
        this(ExpansionContent.SUPER_PRINTER_ENTITY.get(), pos, state);
    }

    public SuperPrinterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        tank.getPrimaryHandler().setCapacity(CAPACITY);
        // Other printing inks still work; only normal experience is excluded.
        tank.getPrimaryHandler().setValidator(fluid -> !fluid.getFluid().isSame(CEIFluids.EXPERIENCE.get()));
    }
}
