package com.palm3.createutils.foundation.items.svb_modifier;

import com.palm3.createutils.foundation.mixins.create.ValueSettingsInputHandlerMixin;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsPacket;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public abstract class SVBModifier<SVB extends ScrollValueBehaviour> {

    protected final Class<SVB> behaviourClass;
    protected final BehaviourType<? extends ScrollValueBehaviour> behaviourType;
    protected final int maxValue;
    protected final boolean mustImplement;

    /**
     * Construct an instance of a scroll value behaviour modifier.
     * The instance may be declared {@code final}.
     * @param behaviourClass The behaviour class.
     * @param behaviourType The behaviour type.
     * @param maxValue The maximum value of the scroll. It's the actual value, thus not the maximum row value of the scroll behaviour.
     * @param mustImplement If when getting values, the player held item should be an instance of {@link ISVBModifier}.
     *                      Modify methods will do nothing if this option is enabled and the held item doesn't implement such interface.
     */
    protected SVBModifier(Class<SVB> behaviourClass, BehaviourType<? extends ScrollValueBehaviour> behaviourType, int maxValue, boolean mustImplement) {
        this.behaviourClass = behaviourClass;
        this.behaviourType = behaviourType;
        this.maxValue = maxValue;
        this.mustImplement = mustImplement;
    }

    /**
     * @return The held {@link ItemStack} in the player used hand. {@code null} if player is also null.
     */
    public static @Nullable ItemStack getStackInHand() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null)
            return null;
        return player.getItemInHand(player.getUsedItemHand());
    }

    /**
     * @return The item in hand that must implement {@link ISVBModifier}.
     * If the stack in hand is null or the associated item is not an implementor, the method returns {@code null} instead.
     */
    public static @Nullable Item getImplementorItemInHand() {
        ItemStack stackInHand = getStackInHand();
        return stackInHand != null && stackInHand.getItem() instanceof ISVBModifier ? stackInHand.getItem() : null;
    }

    /**
     * @return {@code true} if the item in hand implements {@link ISVBModifier}, {@code false} otherwise.
     */
    public static boolean itemInHandIsImplementor() {
        return getImplementorItemInHand() != null;
    }

    /**
     * Plays scroll value sound with pitch depending on the scroll value.
     * @param value The current value.
     * @param max The maximum value of this scroll value.
     */
    @OnlyIn(Dist.CLIENT)
    protected static void playScrollSound(int value, float max) {
        // Scroll sound, formula from create code
        float pitch = Math.max(1, Math.abs(value)) / max;
        pitch = Mth.lerp(pitch, 1.15f, 1.5f);
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(AllSoundEvents.SCROLL_VALUE.getMainEvent(), pitch, 0.25F));
    }

    /**
     * Checks if the given {@link SmartBlockEntity} has the requested behaviour {@link SVB}, set in this class instance.
     * The check is done via {@code instanceof} on the SBE behaviours classes instead of
     * using {@link BlockEntityBehaviour#getType()} with {@link BlockEntityBehaviour#equals(Object)},
     * since some different behaviours share the same type.
     * @param sbe The block entity to check.
     * @return {@code true} if the block entity has the behaviour, {@code false} if doesn't or if the SBE is {@code null}.
     */
    public boolean hasBehaviour(@Nullable SmartBlockEntity sbe) {
        if (sbe == null)
            return false;
        for (BlockEntityBehaviour b : sbe.getAllBehaviours()) {
            if (b.getClass().equals(behaviourClass))
                return true;
        }
        return false;
    }

    /**
     * @return The requested behaviour {@link SVB}, specified in this class constructor, of the BE at the player looking pos.
     * <br>
     * Returns {@code null} if something fails, mostly because the looked BE doesn't have the behaviour, isn't a
     * {@link SmartBlockEntity} or the item in hand doesn't implement {@link ISVBModifier} with this class requiring it.
     */
    public @Nullable SVB getBehaviour() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        ClientLevel cLevel = mc.level;

        if (player == null || cLevel == null)
            return null;

        if (!itemInHandIsImplementor() && mustImplement)
            return null;

        if (!(mc.hitResult instanceof BlockHitResult hitResult))
            return null;

        BlockPos lookingPos = hitResult.getBlockPos();
        BlockEntity lookedBE = cLevel.getBlockEntity(lookingPos);

        if (!(lookedBE instanceof SmartBlockEntity sbe))
            return null;

        if (!hasBehaviour(sbe))
            return null;

        return behaviourClass.cast(sbe.getBehaviour(behaviourType));
    }

    /**
     * Modifies the {@link SVB} value <b>on the client side.</b> No server synchronization is done!
     * @param newValue The new value with sign (can be negative). It's the actual value, not the scroll row value.
     *                 A decently detailed explanation of this value, and the client/server difference
     *                 is provided in the description of {@link #getServerPacket(ScrollValueBehaviour)}.
     * @param playSound If {@link AllSoundEvents#SCROLL_VALUE} sound should be played when value is modified.
     */
    public void modifyScrollValueOnClient(int newValue, boolean playSound) {
        SVB svb = getBehaviour();  // null if on server.
        if (svb == null)
            return;
        svb.setValue(newValue);  // Client wants actual value, not capped to the max for every scroll value row.
        if (playSound)
            playScrollSound(newValue, maxValue);
    }

    /**
     * <b>Updates the server</b> SVB by taking the <b>client side</b> value of the {@link ScrollValueBehaviour} of the player looked block entity.
     * @param be The block entity, that should be instance of {@link SmartBlockEntity}, and also have the required behaviour.
     * @param level The current level. Call this method <b>before</b> level checks.
     * @return <ul>
     *     <li>{@code true} if the packed has been sent successfully (client -> server, method called on client).</li>
     *     <li>{@code true} if the method is called on the server side (skip).</li>
     *     <li>{@code false} if the packet send fails (for example the block entity doesn't have this {@link SVB}).</li>
     *     <li>{@code false} if the used item is not instance of this interface and {@code mustImplement} has been set to {@code true}.</li>
     * </ul>
     */
    public boolean tryUpdateServer(BlockEntity be, @NotNull Level level) {
        if (!itemInHandIsImplementor() && mustImplement)
            return false;

        if (!(be instanceof SmartBlockEntity sbe))
            return false;

        if (level.isClientSide && hasBehaviour(sbe)) {  // Only do on client: since settings are applied by screwdriver only in client event, we get from there the values.
            SVB svb = getBehaviour();
            if (svb != null) {
                // Sends to the server the current SBE settings stored on the client (on the client svb) to synchronize them.
                CatnipServices.NETWORK.sendToServer(getServerPacket(svb));
                return true;
            }
        } else return !level.isClientSide;
        return false;
    }

    /**
     * @return The block entity at the player looking pos, that must be a {@link SmartBlockEntity}
     * and must implement this {@link SVB}.
     * <br>
     * Returns {@code null} otherwise, specifically if level or the behaviour (from {@link #getBehaviour()}) are {@code null}.
     * The BE at the looking pos could technically also be {@code null} by method {@link ClientLevel#getBlockEntity(BlockPos)} definition.
     */
    public @Nullable SmartBlockEntity getBlockEntity() {
        ClientLevel cLevel = Minecraft.getInstance().level;
        if (cLevel == null)
            return null;
        ScrollValueBehaviour svb = getBehaviour();
        if (svb == null)
            return null;
        return (SmartBlockEntity) cLevel.getBlockEntity(svb.getPos());
    }

    /**
     * This method is used to update the scroll value on the server. This is done by sending to the server
     * a {@link ValueSettingsPacket}, that contains this behaviour (block) pos, the row value (not the actual value) and the row index,
     * plus other parameters.
     * <br><br>
     * The value used to determine the packet is the one in the {@link SVB} parameter that is <b>on client side,</b>
     * obtained with {@link ScrollValueBehaviour#getValue()}. This value is not the maximum row value but the maximum
     * overall value the scroll can have.
     * <br><br>
     * <b>Example</b>
     * <br>
     * For example, {@link com.simibubi.create.content.kinetics.motor.KineticScrollValueBehaviour} goes from -256 to +256 by default.
     * The scroll value cannot have a sign in the GUI, thus the maximum value for each row is +256, then
     * the row index (0-1) decides the actual value sign.
     * The returned value from above method ({@code getValue()}) returns the value in interval -256 <= value <= +256,
     * and not the row value that always has the same sign.
     * <br>
     * On the other hand, the packet requires the row value (positive) and the row index instead, that need to be determined here
     * in this method implementation from the actual value.
     * @param svb The {@link SVB} to take the current <b>client</b> value from.
     * @return The server packet to update the behaviour <b>on the server</b>. This is used internally in {@link #tryUpdateServer(BlockEntity, Level)}.
     */
    protected abstract ValueSettingsPacket getServerPacket(SVB svb);

    /**
     * The method defines when the scroll value input screen should be disabled.
     * @return The method should return {@code true} when the scroll value can be disabled
     * (thus avoiding the screen opening), otherwise {@code false}.
     * An example usage in is mixins, see {@link ValueSettingsInputHandlerMixin}.
     */
    public abstract boolean canDisableScroll();
}
