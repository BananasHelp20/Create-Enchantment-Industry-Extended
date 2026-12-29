package com.williamriegler.ceie;

import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import plus.dragons.createdragonsplus.common.recipe.RecipeTypeInfo;

public final class ExpansionRecipes {
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateEnchantmentIndustryExpansion.MOD_ID);
    private static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, CreateEnchantmentIndustryExpansion.MOD_ID);
    private static final DeferredRegister<FanProcessingType> FAN_TYPES = DeferredRegister.create(CreateRegistries.FAN_PROCESSING_TYPE, CreateEnchantmentIndustryExpansion.MOD_ID);

    public static final RecipeTypeInfo<ThunderingRecipe> THUNDERING = new RecipeTypeInfo<>("thundering",
            () -> new StandardProcessingRecipe.Serializer<>(ThunderingRecipe::new), SERIALIZERS, TYPES);
    public static final DeferredHolder<FanProcessingType, ThunderingFanProcessingType> THUNDERING_FAN = FAN_TYPES.register("thundering", ThunderingFanProcessingType::new);

    public static void register(IEventBus bus) {
        SERIALIZERS.register(bus);
        TYPES.register(bus);
        FAN_TYPES.register(bus);
    }

    private ExpansionRecipes() {}
}
