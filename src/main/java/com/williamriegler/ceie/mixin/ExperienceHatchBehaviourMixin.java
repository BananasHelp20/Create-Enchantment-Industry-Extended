package com.williamriegler.ceie.mixin;

import com.williamriegler.ceie.ExpansionContent;
import com.williamriegler.ceie.SuperExperienceValues;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceHatchBehaviour;

/** Prevents using the normal hatch's fluid filter to upgrade ordinary player XP. */
@Mixin(value = ExperienceHatchBehaviour.class, remap = false)
public abstract class ExperienceHatchBehaviourMixin {
    @Inject(method = "getFluidToFill", at = @At("RETURN"), cancellable = true)
    private void ceie$preventUpgradingPlayerExperience(CallbackInfoReturnable<FluidStack> cir) {
        if (cir.getReturnValue().is(ExpansionContent.SUPER_EXPERIENCE.get().getSource())) cir.setReturnValue(FluidStack.EMPTY);
    }

    @Inject(method = "getFluidToDrain", at = @At("RETURN"), cancellable = true)
    private void ceie$withdrawByNuggetValue(CallbackInfoReturnable<FluidStack> cir) {
        if (!cir.getReturnValue().is(ExpansionContent.SUPER_EXPERIENCE.get().getSource())) return;
        int count = ((ExperienceHatchBehaviour) (Object) this).getValueSettings().value();
        int amount = SuperExperienceValues.getFluidForExperience(count == 0 ? Integer.MAX_VALUE : count * ExperienceHatchBehaviour.POINTS_PER_SCROLL);
        cir.setReturnValue(amount <= 0 ? FluidStack.EMPTY : new FluidStack(ExpansionContent.SUPER_EXPERIENCE.get().getSource(), amount));
    }
}
