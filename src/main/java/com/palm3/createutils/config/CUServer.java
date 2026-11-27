package com.palm3.createutils.config;

import net.createmod.catnip.config.ConfigBase;

public class CUServer extends ConfigBase {

    public final ConfigBool disableKineticScrollValues = b(false, "disableKineticScrollValues", Comments.disableKineticScrollValues);
    public final CULogistic logistic = nested(0, CULogistic::new, Comments.logistic);

    @Override
    public String getName() {
        return "server";
    }

    public static class Comments {
        static String disableKineticScrollValues = "Disables all the kinetic scroll values used to set the generators speed, even from other mods.";
        static String logistic = "Tweaks for logistical components";
    }
}
