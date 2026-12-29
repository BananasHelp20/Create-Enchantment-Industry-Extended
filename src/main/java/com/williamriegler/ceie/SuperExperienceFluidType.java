package com.williamriegler.ceie;

import com.tterrag.registrate.builders.FluidBuilder.FluidTypeFactory;
import net.createmod.catnip.theme.Color;
import net.minecraft.resources.ResourceLocation;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceFluidType;
import plus.dragons.createenchantmentindustry.config.CEIConfig;

/** Inherits CEI's placement/vaporization rules and shares its physical settings. */
public final class SuperExperienceFluidType extends ExperienceFluidType {
    public static final ResourceLocation STILL_TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateEnchantmentIndustryExpansion.MOD_ID, "fluid/super_experience_still");
    public static final ResourceLocation FLOWING_TEXTURE = ResourceLocation.fromNamespaceAndPath(CreateEnchantmentIndustryExpansion.MOD_ID, "fluid/super_experience_flow");

    private SuperExperienceFluidType(Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture) {
        super(properties, stillTexture, flowingTexture,
                NO_TINT, new Color(0x20c5b5).asVectorF(),
                () -> CEIConfig.client().experienceVisionMultiplier.getF() / 32f);
    }

    public static FluidTypeFactory factory() {
        return SuperExperienceFluidType::new;
    }
}
