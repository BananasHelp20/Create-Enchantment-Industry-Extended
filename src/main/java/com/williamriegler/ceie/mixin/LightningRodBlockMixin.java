package com.williamriegler.ceie.mixin;

import com.williamriegler.ceie.ThunderBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningRodBlock.class)
public abstract class LightningRodBlockMixin {
    // Called once per bolt, unlike the bolt's repeated visual flashes.
    @Inject(method = "onLightningStrike", at = @At("TAIL"))
    private void ceie$chargeGlass(BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        ThunderBlock.chargeBelowRod(level, pos, state);
    }
}
