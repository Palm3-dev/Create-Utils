package com.palm3.createutils.foundation.items.svb_modifier.implementations;

import com.palm3.createutils.foundation.block_entities.behaviour.scroll_value.NoGuiScrollValueBehaviour;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBMMouseInteraction;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBModifier;
import com.palm3.createutils.foundation.items.svb_modifier.SVBMClientEvents;
import com.palm3.createutils.foundation.items.svb_modifier.SVBModifier;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.function.Function;

public class NoGuiSVBModifier extends SVBModifier<NoGuiScrollValueBehaviour> implements ISVBMMouseInteraction {

    /**
     * Default implementation for {@link ISVBModifier#getNewValue(ISVBModifier.ModifyContext)}, registered in {@link #create()}
     * method.
     */
    public static final Function<ISVBModifier.ModifyContext, Integer> DEFAULT_NEW_VALUE_GETTER = ctx -> {
        NoGuiScrollValueBehaviour ngsvb = (NoGuiScrollValueBehaviour) ctx.svb();
        int currentValue = ngsvb.getValue();
        int step = ctx.step();
        int newValue = ctx.increment() ? (currentValue + step) : (currentValue - step);

        // Fix to avoid 1 -> 33 and do 1 -> 32 instead (with hypothetical step of 32)
        if (step != 1 && (currentValue == 1 || currentValue == -1)) {
            if (ctx.increment())
                newValue--;
            else
                newValue++;
        }

        // Remove 0 if not allowed.
        if (newValue == 0 && !ngsvb.allowsZero())
            newValue = ctx.increment() ? newValue + 1 : newValue - 1;
        return newValue;  // Auto clamped by behaviour.
    };

    /**
     * Constructs a modifier with parameters:
     * <pre>{@code
     *                  NoGuiScrollValueBehaviour.class,
     *                  NoGuiScrollValueBehaviour.TYPE,
     *                  Integer.MAX_VALUE,
     *                  false  // Any item is valid, even AIR.
     *              }
     * </pre>
     */
    protected NoGuiSVBModifier() {
        super(NoGuiScrollValueBehaviour.class, NoGuiScrollValueBehaviour.TYPE, Integer.MAX_VALUE, false);  // Max value depends on behaviour instance.
    }

    /**
     * Creates a new modifier instance and registers this custom value getter {@link #DEFAULT_NEW_VALUE_GETTER}
     * in {@link ISVBModifier}.
     * @return A new instance of this modifier.
     * {@code null} if when called world doesn't exist, as defined in {@link SVBMClientEvents#isInWorld()}.
     */
    public static @Nullable NoGuiSVBModifier create() {
        if (!SVBMClientEvents.isInWorld())
            return null;
        ISVBModifier.FunctionsRegister.registerCustomValueGetter(
                new ISVBModifier.FunctionsRegister.Behaviour(NoGuiScrollValueBehaviour.class, NoGuiScrollValueBehaviour.TYPE),
                DEFAULT_NEW_VALUE_GETTER
        );
        return new NoGuiSVBModifier();
    }

    @Override
    protected ValueSettingsPacket getServerPacket(NoGuiScrollValueBehaviour ngsvb) {
        return ngsvb.getValueSettingsPacket();
    }

    @Override
    public void modifyScrollValueOnClient(int newValue, boolean playSound) {
        NoGuiScrollValueBehaviour ngsvb = getBehaviour();  // null if on server.
        if (ngsvb == null)
            return;
        ngsvb.setModifiedOnClient(true);  // Avoid client value update.
        ngsvb.setValue(newValue);  // Client wants actual value, not capped to the max for every scroll value row.
        if (playSound)
            playScrollSound(newValue, ngsvb.getCurrentMaxValue());  // Only difference from super is the max value.
    }

    @Override
    public boolean tryUpdateServer(BlockEntity be, @NotNull Level level) {
        boolean superResult = super.tryUpdateServer(be, level);
        if (superResult && getBehaviour() != null)
            getBehaviour().setModifiedOnClient(false);  // Now can update again when value is set.
        return superResult;
    }

    @Override
    public boolean canDisableScroll() {
        Player player = Minecraft.getInstance().player;
        if (player == null)
            return false;
        if (getBehaviour() == null)
            return false;
        return hasBehaviour(getBlockEntity()) && ISVBMMouseInteraction.isLookingAtBox(player, getBehaviour());  // Never open this scroll value if looked be implements behaviour.
    }

    @Override
    public @NotNull SVBModifier<?> getModifier() {
        return this;
    }
}
