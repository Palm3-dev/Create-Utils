package com.palm3.createutils.foundation.items.svb_modifier;

import com.palm3.createutils.foundation.mixins.create.ValueSettingsInputHandlerMixin;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.InputEvent;
import org.jetbrains.annotations.NotNull;

// Implement in classes extending SVBModifier.

public interface ISVBMMouseInteraction {

    /**
     * @return The implementor modifier, used in default implementations of this interface,
     * extending {@link SVBModifier}.
     */
    @NotNull SVBModifier<?> getModifier();

    /**
     * <b>Default behaviour</b>
     * <br>
     * Modifies the client config of the behaviour.
     * In other words, calls {@link SVBModifier#modifyScrollValueOnClient(int, boolean)}.
     * The applied step is 32 if the player is shifting, otherwise 1.
     * The value gets incremented if scrolling up, otherwise decremented.
     * The new value is determined by {@link ISVBModifier#getNewValueOrDefault(Item, ISVBModifier.ModifyContext)}.
     * <br>
     * <b>Does nothing</b> if the modifier requires an item that
     *      * implements {@link ISVBModifier} and it doesn't.
     * <br><br>
     * Gets called by {@link SVBMClientEvents} when the mouse is scrolled.
     * <br>
     * Related NeoForge event is {@link InputEvent.MouseScrollingEvent}.
     * @param scrollUp If the scroll mouse direction is up.
     * @param player The player.
     * @return {@code true} if the event should be cancelled, {@code false} otherwise.
     * The event could still get cancelled by other implementors.
     */
    default boolean onMouseScroll(boolean scrollUp, @NotNull Player player) {
        ScrollValueBehaviour svb =  getModifier().getBehaviour();
        if (svb == null)
            return false;

        if (getModifier().mustImplement && SVBModifier.getImplementorItemInHand() == null)  // Must implement and doesn't
            return false;

        if (!isLookingAtBox(player, svb))
            return false;

        ItemStack stackInHand = SVBModifier.getStackInHand();
        if (stackInHand == null)
            return false;

        getModifier().modifyScrollValueOnClient(
                ISVBModifier.getNewValueOrDefault(stackInHand.getItem(), new ISVBModifier.ModifyContext(
                        svb,
                        scrollUp,
                        AllKeys.altDown() ? 1024 : AllKeys.ctrlDown() ? 128 : AllKeys.shiftDown() ? 32 : 1
                )),
                true
        );

        return true;  // Avoids inventory slot change
    }

    /**
     * <b>Default behaviour</b>
     * <br>
     * Saves the current client config of the behaviour on the server.
     * In other words, calls {@link SVBModifier#tryUpdateServer(BlockEntity, Level)}.
     * <b>Does nothing</b> if the player is shifting, or the modifier requires an item that
     * implements {@link ISVBModifier} and it doesn't.
     * <br><br>
     * Gets called by {@link SVBMClientEvents} when a block gets right-clicked.
     * <br>
     * Related NeoForge event is {@link InputEvent.InteractionKeyMappingTriggered},
     * with check {@code event.isUseItem()}.
     * @return {@code true} if the event should be cancelled, {@code false} otherwise.
     * The event could still get cancelled by other implementors.
     */
    default boolean onBlockRightClick(@NotNull Player player) {
        // For compatibility with IFilterSelector implementors, otherwise there's no way to set filter on blocks with KineticScrollValueBehaviour.
        if (player.isShiftKeyDown())
            return false;

        if (getModifier().mustImplement && SVBModifier.getImplementorItemInHand() == null)  // Must implement
            return false;

        if (getModifier().getBehaviour() == null || !isLookingAtBox(player, getModifier().getBehaviour()))
            return false;

        ItemStack stackInHand = SVBModifier.getStackInHand();
        if (stackInHand == null)
            return false;

        if (player.getCooldowns().isOnCooldown(stackInHand.getItem()))
            return false;

        ClientLevel cLevel = Minecraft.getInstance().level;
        if (cLevel == null)
            return false;

        if (getModifier().tryUpdateServer(getModifier().getBlockEntity(), cLevel)) {
            player.getCooldowns().addCooldown(stackInHand.getItem(), 5);  // Avoids multiple consecutive changes
            return true;  // Avoids block interaction
        }
        return false;
    }

    /**
     * <b>Default behaviour</b>
     * <br>
     * Returns {@code false}.
     * <br><br>
     * Gets called by {@link SVBMClientEvents} when a block gets right-clicked.
     * <br>
     * Related NeoForge event is {@link InputEvent.InteractionKeyMappingTriggered},
     * with check {@code event.isAttack()}.
     * @return {@code true} if the event should be cancelled, {@code false} otherwise.
     * The event could still get cancelled by other implementors.
     */
    default boolean onBlockLeftClick(@NotNull Player player) {
        return false;
    }

    /**
     * <b>Default behaviour</b>
     * <br>
     * Returns the same value specified in {@link SVBModifier#canDisableScroll()} for the implementor modifier.
     * <br><br>
     * The method defines when the scroll value input screen should be disabled.
     * @return The method should return {@code true} when the scroll value can be disabled
     * (thus avoiding the screen opening), otherwise {@code false}.
     * An example usage in is mixins, with client events implementation, see in related classes.
     * @see ValueSettingsInputHandlerMixin
     * @see SVBMClientEvents#shouldDisableScroll()
     */
    default boolean shouldDisableScroll() {
        return getModifier().canDisableScroll();
    }

    /**
     * Defines if the player is looking at the scroll value behaviour value box.
     * @param player The player.
     * @param svb The behaviour.
     * @return {@code true} if the player is looking at the behaviour box, otherwise {@code false}.
     */
    @SuppressWarnings("all")
    static boolean isLookingAtBox(@NotNull Player player, @NotNull ScrollValueBehaviour svb) {
        float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        HitResult hitResult = player.pick(player.blockInteractionRange(), partialTicks, false);

        if (!(hitResult instanceof BlockHitResult blockHitResult))
            return false;

        return svb.testHit(blockHitResult.getLocation());
    }
}
