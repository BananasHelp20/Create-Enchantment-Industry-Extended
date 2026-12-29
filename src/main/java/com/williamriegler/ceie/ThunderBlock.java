package com.williamriegler.ceie;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

public final class ThunderBlock extends TransparentBlock implements EntityBlock {
    public static final MapCodec<ThunderBlock> CODEC = simpleCodec(ThunderBlock::new);

    public ThunderBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends TransparentBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ThunderBlockEntity(pos, state);
    }

    public static void chargeBelowRod(Level level, BlockPos rodPos, BlockState rod) {
        if (level.isClientSide || rod.getValue(LightningRodBlock.FACING) != Direction.UP) return;
        BlockPos glassPos = rodPos.below();
        BlockState glass = level.getBlockState(glassPos);
        if (glass.is(Blocks.GLASS)) {
            level.setBlockAndUpdate(glassPos, ExpansionContent.CHARGING_GLASS.getDefaultState());
        } else if (glass.is(ExpansionContent.CHARGING_GLASS.get())) {
            int strikes = glass.getValue(ChargingGlassBlock.STRIKES);
            level.setBlockAndUpdate(glassPos, strikes == 4
                    ? ExpansionContent.THUNDER_BLOCK.getDefaultState()
                    : glass.setValue(ChargingGlassBlock.STRIKES, strikes + 1));
        }
    }
}
