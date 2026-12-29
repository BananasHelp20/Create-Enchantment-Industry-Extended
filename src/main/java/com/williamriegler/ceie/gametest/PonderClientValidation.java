package com.williamriegler.ceie.gametest;

import com.williamriegler.ceie.CreateEnchantmentIndustryExpansion;
import com.williamriegler.ceie.ExpansionContent;
import java.util.List;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.createmod.ponder.foundation.PonderScene;
import com.williamriegler.ceie.SuperExperienceFluidType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Opt-in development check: compiles and executes all expansion storyboards on world join. */
@EventBusSubscriber(modid = CreateEnchantmentIndustryExpansion.MOD_ID, value = Dist.CLIENT)
public final class PonderClientValidation {
    private static boolean ran;

    @SubscribeEvent
    public static void afterTick(ClientTickEvent.Post event) {
        if (ran || !Boolean.getBoolean("ceie.validatePonder") || Minecraft.getInstance().level == null) return;
        ran = true;
        try {
            for (ResourceLocation texture : List.of(SuperExperienceFluidType.STILL_TEXTURE, SuperExperienceFluidType.FLOWING_TEXTURE)) {
                var sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(texture);
                if (!sprite.contents().name().equals(texture)) {
                    throw new IllegalStateException("Super experience fluid sprite is missing from the block atlas: " + texture);
                }
            }
            List<ResourceLocation> components = List.of(ExpansionContent.THUNDER_BLOCK.getId(),
                    BuiltInRegistries.ITEM.getKey(ExpansionContent.SUPER_EXPERIENCE.getBucket().get()));
            int total = 0;
            for (ResourceLocation component : components) {
                var scenes = PonderIndex.getSceneAccess().compile(component);
                if (scenes.size() != (component.equals(ExpansionContent.THUNDER_BLOCK.getId()) ? 2 : 1)) {
                    throw new IllegalStateException("Unexpected Ponder scene count for " + component + ": " + scenes.size());
                }
                for (var scene : scenes) {
                    if (scene.getBounds().getXSpan() < 5) throw new IllegalStateException("Ponder structure was not loaded");
                    validateLayout(scene);
                    int ticks = 0;
                    while (!scene.isFinished() && ticks++ < 2500) scene.tick();
                    if (!scene.isFinished()) throw new IllegalStateException("Ponder scene did not finish");
                    validateBucketResult(scene);
                    total++;
                }
            }
            CreateEnchantmentIndustryExpansion.LOGGER.info("CEIE_PONDER_VALIDATION_PASSED: {} storyboards compiled and executed", total);
        } catch (Throwable failure) {
            CreateEnchantmentIndustryExpansion.LOGGER.error("CEIE_PONDER_VALIDATION_FAILED", failure);
        }
    }

    private static void validateLayout(PonderScene scene) {
        int size = scene.getBasePlateSize();
        var world = scene.getWorld();
        for (int x = 0; x < size; x++) {
            for (int z = 0; z < size; z++) {
                var expected = (x + z) % 2 == 0 ? Blocks.WHITE_CONCRETE : Blocks.SNOW_BLOCK;
                if (!world.getBlockState(new BlockPos(x, 0, z)).is(expected)) {
                    throw new IllegalStateException("Ponder base must use Create's checkerboard: " + scene.getId());
                }
            }
        }
        String id = scene.getId().getPath();
        if (id.equals("thundering") || id.equals("super_experience")) {
            if (!AllBlocks.ENCASED_FAN.has(world.getBlockState(new BlockPos(1, 2, 2)))
                    || !world.getBlockState(new BlockPos(2, 2, 2)).is(ExpansionContent.THUNDER_BLOCK.get())
                    || !AllBlocks.DEPOT.has(world.getBlockState(new BlockPos(4, 1, 2)))) {
                throw new IllegalStateException("Fan and catalyst must be elevated one block above the depot");
            }
            for (int x = 0; x <= 2; x++) {
                if (!AllBlocks.ANDESITE_CASING.has(world.getBlockState(new BlockPos(x, 1, 2)))) {
                    throw new IllegalStateException("Elevated fan setup must be supported");
                }
            }
        }
    }

    private static void validateBucketResult(PonderScene scene) {
        if (!scene.getId().getPath().equals("super_experience")) return;
        var depot = (DepotBlockEntity) scene.getWorld().getBlockEntity(new BlockPos(4, 1, 2));
        if (depot == null || !depot.getHeldItem().is(ExpansionContent.SUPER_EXPERIENCE.getBucket().get())) {
            throw new IllegalStateException("Bucket Ponder must finish with the converted super bucket on the depot");
        }
        if (!scene.getWorld().getBlockState(new BlockPos(3, 1, 4)).isAir()
                || !scene.getWorld().getBlockState(new BlockPos(2, 1, 4)).isAir()) {
            throw new IllegalStateException("Bucket Ponder must not contain the removed tank and hatch demonstration");
        }
    }
}
