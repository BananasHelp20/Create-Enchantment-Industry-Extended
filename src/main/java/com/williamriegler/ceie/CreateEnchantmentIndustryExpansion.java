package com.williamriegler.ceie;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import net.minecraft.world.level.block.DispenserBlock;
import plus.dragons.createdragonsplus.common.fluids.StandardDispenserBehaviour;
import plus.dragons.createenchantmentindustry.common.fluids.experience.ExperienceEffectHandler;

/** Entry point for the Create: Enchantment Industry expansion. */
@Mod(CreateEnchantmentIndustryExpansion.MOD_ID)
public final class CreateEnchantmentIndustryExpansion {
    public static final String MOD_ID = "create_enchantment_industry_expansion";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateEnchantmentIndustryExpansion(IEventBus modBus) {
        ExpansionContent.register(modBus);
        ExpansionRecipes.register(modBus);
        modBus.addListener(this::setup);
        modBus.addListener(this::capabilities);
        LOGGER.info("Create Enchantment Industry Expansion loaded");
    }

    private void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ExpansionContent.SUPER_PRINTER_ENTITY.get(),
                SuperPrinterBlockEntity::getFluidHandler);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            OpenPipeEffectHandler.REGISTRY.register(ExpansionContent.SUPER_EXPERIENCE.getSource(), new ExperienceEffectHandler());
            DispenserBlock.registerBehavior(ExpansionContent.SUPER_EXPERIENCE.getBucket().get(), StandardDispenserBehaviour.INSTANCE);
        });
    }
}
