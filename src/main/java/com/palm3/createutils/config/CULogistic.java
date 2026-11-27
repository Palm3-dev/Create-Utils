package com.palm3.createutils.config;

import net.createmod.catnip.config.ConfigBase;

public class CULogistic extends ConfigBase {

    public final ConfigBool preventStateObserverDetectOnRotate = b(false, "preventStateObserverDetectOnRotate", Comments.preventStateObserverDetectOnRotate);

    @Override
    public String getName() {
        return "logistic";
    }

    private static class Comments {
        static String preventStateObserverDetectOnRotate = "If enabled, disables the state observer detection when it's rotated by a wrench.";
    }
}
