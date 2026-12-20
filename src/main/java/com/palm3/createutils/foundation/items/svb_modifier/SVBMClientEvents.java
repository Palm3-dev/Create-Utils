package com.palm3.createutils.foundation.items.svb_modifier;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import com.palm3.createutils.foundation.items.svb_modifier.implementations.KSVBModifier;
import com.palm3.createutils.foundation.items.svb_modifier.implementations.NoGuiSVBModifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.jetbrains.annotations.Nullable;
import oshi.annotation.concurrent.Immutable;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

@EventBusSubscriber
public final class SVBMClientEvents {
    // Defaults are all null, not in a world.
    private static boolean inWorld = false;
    private static Player player = null;
    private static ClientLevel cLevel = null;

    private static final HashMap<Supplier<ISVBMMouseInteraction>, ISVBMMouseInteraction> MODIFIERS = new HashMap<>();  // ISVBMMouseInteraction are all null if level is null.

    /**
     * @return {@code true} if the method gets called when the level exists.
     * Specifically, checks the {@link ClientLevel} and player existence from {@link Minecraft#getInstance()}.
     */
    @SuppressWarnings("all")
    public static boolean isInWorld() {
        return inWorld;
    }

    /**
     * @return If the scroll value behaviour (or an extending class) should
     * be disabled. Used in mixins, see {@link com.palm3.createutils.foundation.mixins.ValueSettingsInputHandlerMixin}
     * for an example.
     */
    public static boolean shouldDisableScroll() {
        AtomicBoolean flag = new AtomicBoolean(false);
        MODIFIERS.forEach((supplier, m) -> {
            if (m == null)
                return;
            if (m.shouldDisableScroll() && !flag.get())
                flag.set(true);
        });
        return flag.get();
    }

    /**
     * Registers a new modifier that must implement {@link ISVBMMouseInteraction}.
     * @param modifierSupplier A supplier for the modifier, that cannot be instantiated in a static context since
     *                         level and configs (that might be needed) are {@code null};
     */
    public static void registerModifier(Supplier<ISVBMMouseInteraction> modifierSupplier) {
        MODIFIERS.put(modifierSupplier, null);
    }

    /**
     * @return A list (immutable) of all the registered modifiers, implementing {@link ISVBMMouseInteraction}.
     * {@code null} if the method is called when the level doesn't exist as specified in {@link #isInWorld()}.
     */
    public static @Nullable ImmutableList<ISVBMMouseInteraction> getModifiers() {
        if (!isInWorld())
            return null;
        return ImmutableList.copyOf(MODIFIERS.values());
    }

    @SubscribeEvent
    public static void onLevelCompleteLoad(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!inWorld && mc.player != null && mc.level != null) {
            // Init only when client level and player exist.
            player = mc.player;
            cLevel = mc.level;
            inWorld = true;
            MODIFIERS.forEach((creator, instance) -> {
                MODIFIERS.put(creator, creator.get());  // Inits all modifiers.
            });
            LogUtils.getLogger().info("Done init, level loaded.");
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        MODIFIERS.forEach(((creator, instance) -> {
            MODIFIERS.put(creator, null);  // Nullifies all modifiers.
        }));
        player = null;
        cLevel = null;
        inWorld = false;
        LogUtils.getLogger().info("Done unload, level closed.");
    }

    @SubscribeEvent
    public static void onMouseScrollInWorld(InputEvent.MouseScrollingEvent event) {
        if (!inWorld)
            return;

        MODIFIERS.forEach((creator, m) -> {
            boolean shouldCancel = m.onMouseScroll(event.getScrollDeltaY() > 0, player);
            if (shouldCancel)
                event.setCanceled(true);  // Avoids inventory slot change
        });
    }

    @SubscribeEvent
    public static void onLeftClickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        if (!inWorld || !event.isAttack())
            return;

        ItemStack stackInHand = SVBModifier.getStackInHand();
        if (stackInHand == null)
            return;

        // Cooldown, otherwise it's too fast and applies to many changes.
        if (player.getCooldowns().isOnCooldown(stackInHand.getItem())) {
            event.setCanceled(true);
            return;
        }

        MODIFIERS.forEach((creator, m) -> {
            boolean shouldCancelAndApplyCooldown = m.onBlockLeftClick(player);
            if (shouldCancelAndApplyCooldown) {
                event.setCanceled(true);  // Avoids inventory slot change
                player.getCooldowns().addCooldown(stackInHand.getItem(), 5);  // Avoids multiple consecutive changes
            }
        });
    }

    @SubscribeEvent
    public static void onRightClickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        if (!inWorld || !event.isUseItem())
            return;

        // For compatibility with IFilterSelector implementors, otherwise there's no way to set filter on blocks with ScrollValueBehaviour.
        if (player.isShiftKeyDown())
            return;

        ItemStack stackInHand = SVBModifier.getStackInHand();
        if (stackInHand == null)
            return;

        if (player.getCooldowns().isOnCooldown(stackInHand.getItem()))
            return;

        MODIFIERS.forEach((creator, m) -> {
            boolean shouldCancelAndApplyCooldown = m.onBlockRightClick(player);
            if (shouldCancelAndApplyCooldown) {
                event.setCanceled(true);  // Avoids inventory slot change
                player.getCooldowns().addCooldown(stackInHand.getItem(), 5);  // Avoids multiple consecutive changes
            }
        });
    }
}
