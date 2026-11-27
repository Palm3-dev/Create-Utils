package com.palm3.createutils.config;

import net.createmod.catnip.config.ConfigBase;
import org.jetbrains.annotations.NotNull;

public class CUClient extends ConfigBase {

    public final ConfigBool nonexistentItemsTab = b(true, "nonexistentItemsTab", Comments.nonexistentItemsTab);

    @Override
    public @NotNull String getName() {
        return "client";
    }

    private static class Comments {
        static String nonexistentItemsTab = "Enables the non-existent items creative tab. Needs world reload to take effect.";
    }
}
