package com.palm3.createutils.foundation.level_ticks;

import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/*
    Waits the given amount of ticks (settable) and can run an action
    or just get as boolean if a tick is valid (necessary time passed since last valid tick).
 */

public class TickWaiter {
    protected final Supplier<@NotNull Level> levelSupplier;
    protected long defaultWaitTicks;
    protected long lastTick = 0;

    public TickWaiter(long defaultWaitTicks, Supplier<@NotNull Level> levelSupplier) {
        this.levelSupplier = levelSupplier;
        this.defaultWaitTicks = defaultWaitTicks;
    }

    public boolean isValidTick() {
        if (levelSupplier.get().getGameTime() - lastTick >= defaultWaitTicks) {
            lastTick = levelSupplier.get().getGameTime();
            return true;
        }
        return false;
    }

    public boolean maybeAct(Runnable action) {
        if (isValidTick()) {
            action.run();
            return true;
        }
        return false;
    }

    public boolean isValidTick(long waitTicksOverride) {
        if (levelSupplier.get().getGameTime() - lastTick >= waitTicksOverride) {
            lastTick = levelSupplier.get().getGameTime();
            return true;
        }
        return false;
    }

    public boolean maybeAct(long waitTicksOverride, Runnable action) {
        if (isValidTick(waitTicksOverride)) {
            action.run();
            return true;
        }
        return false;
    }

    public void setWaitTicks(long ticks) {
        defaultWaitTicks = ticks;
    }
}
