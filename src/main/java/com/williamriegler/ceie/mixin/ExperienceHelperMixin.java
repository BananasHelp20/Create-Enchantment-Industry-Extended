package com.williamriegler.ceie.mixin;

import com.williamriegler.ceie.ExpansionContent;
import com.williamriegler.ceie.SuperExperienceValues;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceHelper;

@Mixin(value = ExperienceHelper.class, remap = false)
public abstract class ExperienceHelperMixin {
    @Inject(method = "getExperienceFromFluid", at = @At("HEAD"), cancellable = true)
    private static void ceie$useSuperNuggetValue(FluidStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!stack.isEmpty() && (stack.is(ExpansionContent.SUPER_EXPERIENCE.get().getSource()) || stack.is(ExpansionContent.SUPER_EXPERIENCE.get()))) {
            cir.setReturnValue(SuperExperienceValues.getExperience(stack.getAmount()));
        }
    }
}
