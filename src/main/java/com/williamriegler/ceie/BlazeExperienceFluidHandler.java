package com.williamriegler.ceie;

import com.simibubi.create.foundation.fluid.SmartFluidTank;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import plus.dragons.createdragonsplus.common.fluids.tank.ConfigurableFluidTank;
import plus.dragons.createenchantmentindustry.common.fluids.experience.BlazeExperienceBlockEntity;
import plus.dragons.createenchantmentindustry.common.registry.CEIFluids;

/** CEI stores both fuels as normal fluid internally; expose the special reserve as super fluid to pipes. */
public final class BlazeExperienceFluidHandler implements IFluidHandler {
    public static final int CAPACITY = 40_000;
    private final BlazeExperienceBlockEntity machine;

    public BlazeExperienceFluidHandler(BlazeExperienceBlockEntity machine) {
        this.machine = machine;
    }

    private SmartFluidTank tank(int index) {
        return switch (index) {
            case 0 -> machine.getNormalTank();
            case 1 -> machine.getSpecialTank();
            default -> throw new IndexOutOfBoundsException(index);
        };
    }

    @Override public int getTanks() { return 2; }
    @Override public int getTankCapacity(int index) { return tank(index).getCapacity(); }

    @Override public FluidStack getFluidInTank(int index) {
        FluidStack fluid = tank(index).getFluid();
        return index == 1 && !fluid.isEmpty()
                ? new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), fluid.getAmount()) : fluid.copy();
    }

    @Override public boolean isFluidValid(int index, FluidStack fluid) {
        tank(index); // Enforce the same index bounds as the other capability methods.
        return index == 0 ? fluid.is(CEIFluids.EXPERIENCE)
                : fluid.is(ExpansionContent.SUPER_EXPERIENCE.get().getSource());
    }

    @Override public int fill(FluidStack fluid, FluidAction action) {
        if (fluid.isEmpty()) return 0;
        if (fluid.is(CEIFluids.EXPERIENCE)) return updateAfterTransfer(tank(0).fill(fluid, action), action);
        if (!isFluidValid(1, fluid)) return 0;
        FluidStack internal = new FluidStack(CEIFluids.EXPERIENCE, fluid.getAmount());
        SmartFluidTank special = tank(1);
        int filled = special instanceof ConfigurableFluidTank configurable
                ? configurable.fill(internal, action, true) : special.fill(internal, action);
        return updateAfterTransfer(filled, action);
    }

    private int updateAfterTransfer(int amount, FluidAction action) {
        if (amount > 0 && action.execute() && machine.hasLevel() && !machine.getLevel().isClientSide) {
            machine.updateBlockState();
            machine.notifyUpdate();
        }
        return amount;
    }

    @Override public FluidStack drain(FluidStack fluid, FluidAction action) {
        if (fluid.isEmpty()) return FluidStack.EMPTY;
        if (fluid.is(CEIFluids.EXPERIENCE)) {
            FluidStack drained = tank(0).drain(fluid, action);
            updateAfterTransfer(drained.getAmount(), action);
            return drained;
        }
        if (!isFluidValid(1, fluid)) return FluidStack.EMPTY;
        FluidStack drained = tank(1).drain(new FluidStack(CEIFluids.EXPERIENCE, fluid.getAmount()), action);
        updateAfterTransfer(drained.getAmount(), action);
        return drained.isEmpty() ? FluidStack.EMPTY
                : new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), drained.getAmount());
    }

    @Override public FluidStack drain(int amount, FluidAction action) {
        FluidStack normal = tank(0).drain(amount, action);
        updateAfterTransfer(normal.getAmount(), action);
        return normal.isEmpty() ? drain(new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), amount), action) : normal;
    }
}
