package com.williamriegler.ceie.mixin;

import com.williamriegler.ceie.ExpansionContent;
import com.williamriegler.ceie.SuperExperienceValues;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceFuel;

@Mixin(value = ExperienceFuel.class, remap = false)
public abstract class ExperienceFuelMixin {
    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private static void ceie$superBucketIsSpecialFuel(Level level, ItemStack stack,
            CallbackInfoReturnable<ExperienceFuel> cir) {
        if (stack.is(ExpansionContent.SUPER_EXPERIENCE.getBucket().get())) {
            cir.setReturnValue(ExperienceFuel.special(SuperExperienceValues.getExperience(1000), new ItemStack(Items.BUCKET)));
        }
    }
}
