package com.palm3.createutils.config;

import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import net.createmod.catnip.config.ConfigBase;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class CULogistic extends ConfigBase {

    public final ConfigEnum<PreventDetectOnRotate> preventStateObserverDetectOnRotateMode = e(PreventDetectOnRotate.PLAYER, "preventStateObserverDetectOnRotateMode", Comments.preventStateObserverDetectOnRotateMode);
    public final ConfigInt maxPulseCounterPulses = i(1024, 1, Integer.MAX_VALUE, "maxPulseCounterPulses", Comments.maxPulseCounterPulses);

    @Override
    public @NotNull String getName() {
        return "logistic";
    }

    private static class Comments {
        static String preventStateObserverDetectOnRotateMode = "Defines when to prevent the observer to detect if wrench rotated." +
                " ALWAYS will always prevent detection, PLAYER will prevent when rotated by players but not deployers, NEVER will never prevent detection.";
        static String maxPulseCounterPulses = "The maximum settable number of counted pulses for the counter.";
    }

    public enum PreventDetectOnRotate {
        ALWAYS,
        PLAYER,
        NEVER;

        PreventDetectOnRotate() {}

        public boolean shouldPrevent(Player player) {
            if (this == ALWAYS)
                return true;
            if (this == NEVER)
                return false;
            return !(player instanceof DeployerFakePlayer);
        }
    }
}
