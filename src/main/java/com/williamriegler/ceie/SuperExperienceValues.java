package com.williamriegler.ceie;

import plus.dragons.createenchantmentindustry.common.registry.CEIDataMaps;
import plus.dragons.createenchantmentindustry.common.registry.CEIItems;

/** Uses the upstream super nugget value and its 3 mB grinding yield. */
public final class SuperExperienceValues {
    public static final int MILLIBUCKETS_PER_NUGGET = 3;

    public static int getNuggetExperience() {
        var fuel = CEIItems.SUPER_EXPERIENCE_NUGGET.get().builtInRegistryHolder().getData(CEIDataMaps.EXPERIENCE_FUEL);
        return fuel == null ? 3 : fuel.experience();
    }

    public static int getExperience(int milliBuckets) {
        return (int) Math.clamp((long) milliBuckets * getNuggetExperience() / MILLIBUCKETS_PER_NUGGET, 0, Integer.MAX_VALUE);
    }

    public static int getFluidForExperience(int points) {
        return (int) Math.clamp((long) points * MILLIBUCKETS_PER_NUGGET / getNuggetExperience(), 0, Integer.MAX_VALUE);
    }

    private SuperExperienceValues() {}
}
