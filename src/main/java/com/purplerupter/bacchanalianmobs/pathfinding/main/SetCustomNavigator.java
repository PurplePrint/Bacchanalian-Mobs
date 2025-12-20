package com.purplerupter.bacchanalianmobs.pathfinding.main;

import com.purplerupter.bacchanalianmobs.aaalib.debug.Crash;
import com.purplerupter.bacchanalianmobs.aaalib.provider.entity.EntityLivingDataProvider;
import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import com.purplerupter.bacchanalianmobs.etc.datastorage.CustomMobBreaking;
import com.purplerupter.bacchanalianmobs.innovationai.pathfinding.prototype.PrototypeNavigator;
import com.purplerupter.bacchanalianmobs.pathfinding.newattempt.PurpleNavigateClimber;
import com.purplerupter.bacchanalianmobs.pathfinding.v3.NavigateGroundV3;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.pathfinding.*;

import javax.annotation.Nullable;

import static com.purplerupter.bacchanalianmobs.BacchanalianMobs.debug;
import static com.purplerupter.bacchanalianmobs.etc.MobList.*;

public class SetCustomNavigator {

    public static void applyNavigatorIfAllowed(final EntityLiving mob, final @Nullable CustomMobBreaking breaking) {
//        // TODO remove debug
//        if (true) {
//            NewWalkNodeProcessor walkNode = new NewWalkNodeProcessor();
////            EntityLiving entity = ReflectionUtils.getFieldValue(this.entity, event.getNavigator());
////            EntityLiving entity = mob;
////            walkNode.setBreakBlocks(entity.getTags().contains(EventHandlerAI.breaker));
////            walkNode.setBreakBlocks(true);
////            walkNode.setCanEnterDoors(true);
////            walkNode.setCanOpenDoors(true);
////            ReflectionUtils.setFieldValue(this.nodeProcessor, event.getNavigator(), walkNode);
//            mob.navigator.pathFinder = new PathFinder(walkNode);
//            return;
//        }

        if (mob.world.isRemote)
            return;

//        // TODO remove debug
//        System.out.println("Entities with async navigator: " + entitiesWithAsyncNavigator);
//        System.out.println("ModIDs with async navigator: " + modIDsWithAsyncNavigator);

        final String modID = EntityList.getKey(mob).toString().split(":")[0];
        if (modIDsWithCustomNavigator.contains(modID)) {
            final boolean asyncMode = modIDsWithAsyncNavigator.contains(modID);
            setCustomNavigator(mob, asyncMode, breaking);
            return;
        }

        final String entity = EntityList.getKey(mob).toString();
        if (entitiesWithCustomNavigator.contains(entity)) {
            final boolean asyncMode = entitiesWithAsyncNavigator.contains(entity);
            setCustomNavigator(mob, asyncMode, breaking);
            return;
        }

        if (debug) { System.out.println("No custom navigator for entity " + EntityList.getKey(mob).toString()); }
    }

    public static void setCustomNavigator(final EntityLiving mob, final boolean asyncMode, final @Nullable CustomMobBreaking breaking) {
        // Уже назначаю навигатор через миксин
        if (true) {
            return;
        }

        final Class<? extends PathNavigate> navClass = mob.getNavigator().getClass();

        if (PrototypeNavigator.class.isAssignableFrom(navClass)) {
            /*
            Кастомный навигатор уже назначен
             */
            return;
        }

//        String navTag = "NAVIGATOR"; // TODO from constant

        // TODO temporary
        if (true) {
            mob.navigator = new PrototypeNavigator(
                    EntityLivingDataProvider.getProvider(mob),
                    WorldDataProvider.getProvider(mob.world),
                    navClass
//                    mob.getEntityData().hasKey(navTag)
//                            ? mob.getEntityData().getCompoundTag(navTag)
//                            : null
            );
            return;
        }

        if (navClass == PathNavigateGround.class) {

//            mob.navigator = PurpleNavigateGround.createNewNavigator(mob, mob.world, breaking, asyncMode);
            mob.navigator = NavigateGroundV3.createNewNavigator(mob, mob.world, breaking, asyncMode);

        } else if (navClass == PathNavigateClimber.class) {

            mob.navigator = PurpleNavigateClimber.createNewNavigator(mob, mob.world, breaking, asyncMode);

        } else if (navClass == PathNavigateSwimmer.class || navClass == PathNavigateFlying.class) {
            return;

        } else {
            // TODO remove debug
            if (debug || true) { System.err.println("Unable to set custom navigator: The navigator class for this mob is "
                    + navClass.getSimpleName()
                    + ", but not " + PathNavigateGround.class.getSimpleName()); }
            Crash.crashGameIfAllowed();
        }
    }

}
