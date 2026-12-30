package com.williamriegler.ceie.mixin;

import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.williamriegler.ceie.ExpansionContent;
import com.williamriegler.ceie.SuperPrinterBlockEntity;
import com.williamriegler.ceie.SuperEnchantmentPrintingBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour.ProcessingResult;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterBlockEntity;

@Mixin(value = PrinterBlockEntity.class, remap = false)
public abstract class PrinterExperienceMixin {
    @Shadow protected SmartFluidTankBehaviour tank;

    @Inject(method = "addBehaviours", at = @At("RETURN"))
    private void ceie$rejectSuperExperience(CallbackInfo ci) {
        if ((Object) this instanceof SuperPrinterBlockEntity) return;
        tank.getPrimaryHandler().setValidator(fluid ->
                !fluid.getFluid().isSame(ExpansionContent.SUPER_EXPERIENCE.get().getSource()));
    }

    @Inject(method = {"onItemEnters", "onItemHeld"}, at = @At("HEAD"), cancellable = true)
    private void ceie$rejectEnchantedTargets(TransportedItemStack transported,
            TransportedItemStackHandlerBehaviour handler, CallbackInfoReturnable<ProcessingResult> cir) {
        if (transported.stack.is(Items.ENCHANTED_BOOK)
                || !SuperEnchantmentPrintingBehaviour.readEnchantments(transported.stack).isEmpty()) {
            cir.setReturnValue(ProcessingResult.PASS);
        }
    }
}
