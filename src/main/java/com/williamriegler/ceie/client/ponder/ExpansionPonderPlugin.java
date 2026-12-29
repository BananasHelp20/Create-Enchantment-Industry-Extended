package com.williamriegler.ceie.client.ponder;

import com.williamriegler.ceie.CreateEnchantmentIndustryExpansion;
import com.williamriegler.ceie.ExpansionContent;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ExpansionPonderPlugin implements PonderPlugin {
    @Override
    public String getModId() {
        return CreateEnchantmentIndustryExpansion.MOD_ID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(ExpansionContent.THUNDER_BLOCK.getId())
                .addStoryBoard("thunder_charging", ExpansionPonderScenes::charging)
                .addStoryBoard("thundering", ExpansionPonderScenes::thundering);
        helper.forComponents(BuiltInRegistries.ITEM.getKey(ExpansionContent.SUPER_EXPERIENCE.getBucket().get()))
                .addStoryBoard("super_experience", ExpansionPonderScenes::superExperience);
    }
}
