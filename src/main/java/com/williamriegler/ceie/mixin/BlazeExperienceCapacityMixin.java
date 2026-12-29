package com.williamriegler.ceie.mixin;

import com.williamriegler.ceie.BlazeExperienceFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createdragonsplus.common.fluids.tank.ConfigurableFluidTank;
import plus.dragons.createenchantmentindustry.common.fluids.experience.BlazeExperienceBlockEntity;
import plus.dragons.createenchantmentindustry.common.processing.enchanter.BlazeEnchanterBlockEntity;
import plus.dragons.createenchantmentindustry.common.processing.forger.BlazeForgerBlockEntity;
import plus.dragons.createenchantmentindustry.common.processing.classic_enchanter.ClassicBlazeEnchanterBlockEntity;

@Mixin(value = {BlazeEnchanterBlockEntity.class, BlazeForgerBlockEntity.class,
        ClassicBlazeEnchanterBlockEntity.class}, remap = false)
public abstract class BlazeExperienceCapacityMixin {
    @Unique private IFluidHandler ceie$fluidHandler;

    @Inject(method = {"createNormalTank", "createSpecialTank"}, at = @At("RETURN"))
    private void ceie$increaseCapacity(CallbackInfoReturnable<ConfigurableFluidTank> cir) {
        cir.getReturnValue().setCapacity(BlazeExperienceFluidHandler.CAPACITY);
    }

    @Inject(method = "getFluidHandler", at = @At("RETURN"), cancellable = true)
    private void ceie$acceptSuperExperience(CallbackInfoReturnable<IFluidHandler> cir) {
        // Upstream exposes only the underside. Let pipes connect to the sides too.
        var machine = (BlazeExperienceBlockEntity) (Object) this;
        if (machine.isRemoved()) return;
        if (ceie$fluidHandler == null) {
            ceie$fluidHandler = new BlazeExperienceFluidHandler(machine);
        }
        cir.setReturnValue(ceie$fluidHandler);
    }
}
