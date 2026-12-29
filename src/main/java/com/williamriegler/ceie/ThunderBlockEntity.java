package com.williamriegler.ceie;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ThunderBlockEntity extends BlockEntity {
    public ThunderBlockEntity(BlockPos pos, BlockState state) {
        super(ExpansionContent.THUNDER_BLOCK_ENTITY.get(), pos, state);
    }
}
