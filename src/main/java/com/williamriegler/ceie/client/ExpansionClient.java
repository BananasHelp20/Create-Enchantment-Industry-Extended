package com.williamriegler.ceie.client;

import com.williamriegler.ceie.CreateEnchantmentIndustryExpansion;
import com.williamriegler.ceie.ExpansionContent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.createmod.ponder.foundation.PonderIndex;
import com.williamriegler.ceie.client.ponder.ExpansionPonderPlugin;

@EventBusSubscriber(modid = CreateEnchantmentIndustryExpansion.MOD_ID, value = Dist.CLIENT)
public final class ExpansionClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ExpansionContent.THUNDER_BLOCK_ENTITY.get(), ThunderBlockRenderer::new);
        event.registerBlockEntityRenderer(ExpansionContent.SUPER_PRINTER_ENTITY.get(),
                plus.dragons.createenchantmentindustry.common.fluids.printer.PrinterRenderer::new);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new ExpansionPonderPlugin());
    }
}
