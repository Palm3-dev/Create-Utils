package com.palm3.createutils.foundation.level_ticks;

import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.util.function.Supplier;

// Util periodic logger that uses slf4j Minecraft Logger, thus you can use {} patterns

public class TickLogger extends TickWaiter {
    private final Logger logger;

    public TickLogger(long defaultWaitTicks, Supplier<@NotNull Level> levelSupplier, Logger logger) {
        super(defaultWaitTicks, levelSupplier);
        this.logger = logger;
    }

    public void logI(String format, Object... arguments) {
        if (isValidTick())
            logger.info(format, arguments);
    }

    public void logW(String format, Object... arguments) {
        if (isValidTick())
            logger.warn(format, arguments);
    }

    public void logE(String format, Object... arguments) {
        if (isValidTick())
            logger.error(format, arguments);
    }

    public void levelInfo(String format, Object... arguments) {
        if (!isValidTick())
            return;
        if (levelSupplier.get().isClientSide)
            format = "CLIENT " + format;
        else
            format = "SERVER " + format;
        logger.info(format, arguments);
    }
}
