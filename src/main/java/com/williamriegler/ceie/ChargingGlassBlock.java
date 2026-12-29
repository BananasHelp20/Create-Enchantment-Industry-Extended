package com.williamriegler.ceie;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Ordinary-looking glass whose partial lightning charge is saved with the chunk. */
public final class ChargingGlassBlock extends TransparentBlock {
    public static final MapCodec<ChargingGlassBlock> CODEC = simpleCodec(ChargingGlassBlock::new);
    public static final IntegerProperty STRIKES = IntegerProperty.create("strikes", 1, 4);

    public ChargingGlassBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STRIKES, 1));
    }

    @Override
    protected MapCodec<? extends TransparentBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STRIKES);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(Items.GLASS);
    }
}
