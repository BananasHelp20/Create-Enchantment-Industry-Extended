package com.williamriegler.ceie.client.ponder;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.williamriegler.ceie.ExpansionContent;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import plus.dragons.createenchantmentindustry.common.registry.CEIBlocks;
import plus.dragons.createenchantmentindustry.common.registry.CEIItems;

public final class ExpansionPonderScenes {
    public static void charging(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("thunder_charging", "Capturing Thunder in Glass");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(util.select().position(2, 1, 2), Direction.DOWN);
        scene.overlay().showText(65).text("Place an ordinary glass block, then place an upright lightning rod directly on top.")
                .pointAt(util.vector().centerOf(2, 1, 2)).placeNearTarget();
        scene.idle(20);
        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.idle(55);
        scene.overlay().showText(70).text("Five separate lightning strikes on this rod charge the glass. Repeated flashes of one bolt count only once.")
                .attachKeyFrame().pointAt(util.vector().topOf(2, 2, 2)).placeNearTarget();
        scene.idle(75);
        for (int strike = 1; strike <= 5; strike++) {
            scene.world().createEntity(level -> {
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
                bolt.moveTo(new Vec3(2.5, 3, 2.5));
                bolt.setVisualOnly(true);
                return bolt;
            });
            if (strike == 5) {
                scene.world().setBlock(util.grid().at(2, 1, 2), ExpansionContent.THUNDER_BLOCK.getDefaultState(), false);
            }
            scene.idle(28);
        }
        scene.overlay().showText(65).text("After the fifth strike, the glass becomes a Block of Thunder. The lightning stays enclosed inside.")
                .colored(PonderPalette.GREEN).attachKeyFrame().pointAt(util.vector().centerOf(2, 1, 2)).placeNearTarget();
        scene.idle(75);
        scene.overlay().showText(75).text("Partial charges survive world reloads. Breaking and replacing the glass resets them; stained glass and panes do not work.")
                .pointAt(util.vector().centerOf(2, 1, 2)).placeNearTarget();
        scene.idle(85);
        scene.markAsFinished();
    }

    public static void thundering(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("thundering", "Bulk Thundering with an Encased Fan");
        showProcessingSetup(scene, util);
        scene.overlay().showText(70).text("Power an Encased Fan and blow its air through a Block of Thunder.")
                .pointAt(util.vector().centerOf(2, 2, 2)).placeNearTarget();
        scene.idle(80);
        scene.overlay().showText(70).text("Put items downstream on a depot, belt, or on the ground. The thunder block is a reusable catalyst.")
                .attachKeyFrame().pointAt(util.vector().centerOf(4, 1, 2)).placeNearTarget();
        convertOnDepot(scene, util, AllItems.EXP_NUGGET.asStack(), CEIItems.SUPER_EXPERIENCE_NUGGET.asStack());
        scene.overlay().showText(90).text("Experience nuggets, blocks, and filled buckets upgrade to their super forms one for one.")
                .attachKeyFrame().pointAt(util.vector().centerOf(4, 1, 2)).placeNearTarget();
        convertOnDepot(scene, util, AllBlocks.EXPERIENCE_BLOCK.asStack(), CEIBlocks.SUPER_EXPERIENCE_BLOCK.asStack());
        convertOnDepot(scene, util, new ItemStack(CEIItems.EXPERIENCE_BUCKET.get()), superBucket());
        scene.overlay().showText(65).text("Whole stacks use Create's normal fan processing time. Other items remain unchanged.")
                .pointAt(util.vector().centerOf(4, 1, 2)).placeNearTarget();
        scene.idle(75);
        scene.markAsFinished();
    }

    public static void superExperience(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("super_experience", "Handling Liquid Super Experience");
        showProcessingSetup(scene, util);
        scene.overlay().showText(70).text("Thunder a Bucket o' Enchanting to obtain a Bucket o' Super Enchanting. No extra empty bucket is produced.")
                .pointAt(util.vector().centerOf(4, 1, 2)).placeNearTarget();
        convertOnDepot(scene, util, new ItemStack(CEIItems.EXPERIENCE_BUCKET.get()), superBucket());
        scene.idle(15);
        scene.markAsFinished();
    }

    private static void showProcessingSetup(CreateSceneBuilder scene, SceneBuildingUtil util) {
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.85f);
        scene.showBasePlate();
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 2, 1, 2), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(util.select().fromTo(0, 2, 2, 1, 2, 2), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(util.select().position(4, 1, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(0, 2, 2, 1, 2, 2), 64);
        scene.idle(15);
    }

    private static void convertOnDepot(CreateSceneBuilder scene, SceneBuildingUtil util, ItemStack input, ItemStack output) {
        BlockPos depot = util.grid().at(4, 1, 2);
        scene.world().modifyBlockEntity(depot, DepotBlockEntity.class, be -> be.setHeldItem(input.copy()));
        scene.overlay().showControls(util.vector().topOf(depot), Pointing.DOWN, 35).withItem(input);
        scene.idle(150);
        scene.world().modifyBlockEntity(depot, DepotBlockEntity.class, be -> be.setHeldItem(output.copy()));
        scene.effects().indicateSuccess(depot);
        scene.idle(35);
    }

    private static ItemStack superBucket() {
        return new ItemStack(ExpansionContent.SUPER_EXPERIENCE.getBucket().get());
    }
}
