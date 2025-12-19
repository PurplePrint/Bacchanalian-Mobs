package com.purplerupter.bacchanalianmobs;

import com.purplerupter.bacchanalianmobs.aaalib.provider.world.WorldDataProvider;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class Compat {
    public static final String srparasitesId = "srparasites";
    public static final String techgunsId = "techguns";
    public static final String mixinBooterId = "mixinbooter";
    public static final String mixinBooterWithVersion = mixinBooterId + "@[10.0,)";
    public static final String abstractRPGid = "arpg";
    public static final String abstractRPG_ClassPathKeyword = ".Vivern.Arpg.";

    /*
    Techguns stuff
     */
    public static final Set<String> notRangedWeapon = new HashSet<>();
    public static void initNotRangedWeapon(final @Nullable Set<String> additionalWeapon) {
        notRangedWeapon.addAll(Arrays.asList(
                "player", // актуально для данных из события урона, но не как название оружия
                "chainsaw", "powerhammer", "miningdrill",
                "shishkebap" // TODO что-то непонятное
        ));
        if (additionalWeapon != null && !additionalWeapon.isEmpty()) {
            notRangedWeapon.addAll(additionalWeapon);
        }
    }

    /*
    SRParasites stuff
     */
    public static byte fallbackSrpEvoPhase() {
        /*
        Если в экземпляре игры не установлен мод SRParasites, то невозможно получить фазу эволюции.
        В таком случае, будет использован этот фаллбэк.
         */
        return BMobsConstants.SRP_LOWEST_EVOLUTION_PHASE;
    }

    public static int getWorldHeight(WorldDataProvider world) {
        // TODO задел для мода 'MuchMore!'
        return 256;
    }
}
