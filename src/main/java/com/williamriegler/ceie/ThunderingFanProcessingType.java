package com.williamriegler.ceie;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class ThunderingFanProcessingType implements FanProcessingType {
    @Override
    public boolean isValidAt(Level level, BlockPos pos) {
        return level.getBlockState(pos).is(ExpansionContent.THUNDER_BLOCK.get());
    }

    @Override
    public int getPriority() { return 450; }

    @Override
    public boolean canProcess(ItemStack stack, Level level) {
        return level.getRecipeManager().getRecipeFor(ExpansionRecipes.THUNDERING.getType(), new SingleRecipeInput(stack), level).isPresent();
    }

    @Override
    public List<ItemStack> process(ItemStack stack, Level level) {
        return level.getRecipeManager().getRecipeFor(ExpansionRecipes.THUNDERING.getType(), new SingleRecipeInput(stack), level)
                // Thundering transforms the whole item, including its container.
                // A bucket-to-bucket conversion must not also return a crafting remainder.
                .map(holder -> RecipeApplier.applyRecipeOn(level, stack, holder.value(), false)).orElse(null);
    }

    @Override
    public void spawnProcessingParticles(Level level, Vec3 pos) {
        if (level.random.nextInt(4) == 0) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 0.3, pos.z, 0, 0.03, 0);
        }
    }

    @Override
    public void morphAirFlow(AirFlowParticleAccess access, RandomSource random) {
        access.setColor(0xBCEAFF);
        access.setAlpha(0.9f);
        if (random.nextInt(16) == 0) access.spawnExtraParticle(ParticleTypes.ELECTRIC_SPARK, 0.1f);
    }

    @Override
    public void affectEntity(Entity entity, Level level) {
        // The contained lightning processes items without damaging nearby entities.
    }
}
