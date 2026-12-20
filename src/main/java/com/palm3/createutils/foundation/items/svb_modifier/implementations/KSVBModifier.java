package com.palm3.createutils.foundation.items.svb_modifier.implementations;

import com.mojang.logging.LogUtils;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBMMouseInteraction;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBModifier;
import com.palm3.createutils.foundation.items.svb_modifier.SVBMClientEvents;
import com.palm3.createutils.foundation.items.svb_modifier.SVBModifier;
import com.simibubi.create.AllKeys;
import com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsPacket;
import com.simibubi.create.infrastructure.config.AllConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Function;

public class KSVBModifier extends SVBModifier<KineticScrollValueBehaviour> implements ISVBMMouseInteraction {

    /**
     * Default implementation for {@link ISVBModifier#getNewValue(ISVBModifier.ModifyContext)}, registered in {@link #create()}
     * method.
     */
    public static final Function<ISVBModifier.ModifyContext, Integer> DEFAULT_NEW_VALUE_GETTER = ctx -> {
        KineticScrollValueBehaviour ksvb = (KineticScrollValueBehaviour) ctx.svb();
        int currentValue = ksvb.getValue();
        int currentAbsValue = Math.abs(currentValue);
        boolean positive = currentValue > 0;
        int step = ctx.step();
        int newAbsValue = ctx.increment() ? (currentAbsValue + step) : (currentAbsValue - step);
        newAbsValue = Math.max(1, (currentAbsValue == 1 && step == 32 ? newAbsValue - 1 : newAbsValue));  // To have from 1 to 32 instead of 1 to 33
        return positive ? newAbsValue : -newAbsValue;
    };

    /**
     * Constructs a modifier with parameters:
     * <pre>{@code
     *                  KineticScrollValueBehaviour.class,
     *                  KineticScrollValueBehaviour.TYPE,
     *                  AllConfigs.server().kinetics.maxRotationSpeed.get(),
     *                  true  // Used item must implement ISVBModifier.
     *              }
     * </pre>
     */
    protected KSVBModifier() {
        super(KineticScrollValueBehaviour.class, KineticScrollValueBehaviour.TYPE, AllConfigs.server().kinetics.maxRotationSpeed.get(),true);
    }

    /**
     * Creates a new modifier instance and registers this custom value getter {@link #DEFAULT_NEW_VALUE_GETTER}
     * in {@link ISVBModifier}.
     * @return A new instance of this modifier.
     * {@code null} if when called world doesn't exist, as defined in {@link SVBMClientEvents#isInWorld()}.
     */
    public static @Nullable KSVBModifier create() {
        if (!SVBMClientEvents.isInWorld())
            return null;
        ISVBModifier.FunctionsRegister.registerCustomValueGetter(
                new ISVBModifier.FunctionsRegister.Behaviour(KineticScrollValueBehaviour.class, KineticScrollValueBehaviour.TYPE),
                DEFAULT_NEW_VALUE_GETTER
        );
        return new KSVBModifier();
    }

    @Override
    protected ValueSettingsPacket getServerPacket(KineticScrollValueBehaviour ksvb) {
        int currentValue = ksvb.getValue();
        return new ValueSettingsPacket(
                ksvb.getPos(),
                currentValue > 0 ? 1 : 0,  // As in KineticScrollValueBehaviour:39, raw index 0 is negative.
                Math.abs(currentValue),  // Requires absolute value, direction (sign) determined above with row index. Should cap automatically in bounds.
                null,
                null,
                Direction.UP,
                AllKeys.ctrlDown(),
                ksvb.netId()
        );
    }

    /**
     * Inverts the scroll value sign, thus inverting the rotation direction.
     * Utility method for {@link #modifyScrollValueOnClient(int, boolean)}, doesn't play sound.
     */
    public void reverseDirection() {
        KineticScrollValueBehaviour ksvb = getBehaviour();
        if (ksvb == null)
            return;
        modifyScrollValueOnClient(ksvb.getValue() * -1, false);
    }

    /**
     * @return {@code true} when the item in hand is an implementor of {@link ISVBModifier}
     * and the BE the player is looking at has {@link KineticScrollValueBehaviour}.
     */
    @Override
    public boolean canDisableScroll() {
        if (getImplementorItemInHand() == null)
            return false;
        Player player = Minecraft.getInstance().player;
        if (player == null)
            return false;
        if (getBehaviour() == null)
            return false;
        return hasBehaviour(getBlockEntity()) && ISVBMMouseInteraction.isLookingAtBox(player, getBehaviour());
    }

    @Override
    public @NotNull SVBModifier<KineticScrollValueBehaviour> getModifier() {
        return this;
    }

    @Override
    public boolean onBlockLeftClick(@NotNull Player player) {
        Item itemInHand = SVBModifier.getImplementorItemInHand();
        if (itemInHand == null)  // Must implement
            return false;

        // Cooldown, otherwise it's too fast and applies to many changes.
        if (player.getCooldowns().isOnCooldown(itemInHand))
            return true;

        // No value box check
        reverseDirection();

        ClientLevel cLevel = Minecraft.getInstance().level;
        if (cLevel == null)
            return false;

        // Instantly update the server
        if (tryUpdateServer(getBlockEntity(), cLevel)) {
            player.getCooldowns().addCooldown(itemInHand, 5);  // Avoids multiple consecutive changes
            return true;  // Avoids block breaking
        }

        return false;  // If didn't update, do not cancel.
    }
}
