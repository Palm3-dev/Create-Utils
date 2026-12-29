package com.palm3.createutils;

import com.palm3.createutils.register.CUBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class CUClient {

    public static @NotNull ClientLevel getCLevel() {
        if (Minecraft.getInstance().level == null)
            throw new IllegalStateException("Tried to get client level when it's null!");
        return Minecraft.getInstance().level;
    }

    public static @NotNull Player getPlayer() {
        if (Minecraft.getInstance().player == null)
            throw new IllegalStateException("Tried to get player when it's null!");
        return Minecraft.getInstance().player;
    }

    public static @NotNull HitResult getHitResult() {
        if (Minecraft.getInstance().hitResult == null)
            throw new IllegalStateException("Tried to get hit result when it's null!");
        return Minecraft.getInstance().hitResult;
    }

    public static @NotNull BlockHitResult getBHitResult() {
        if (getHitResult() instanceof BlockHitResult bHitResult)
            return bHitResult;
        throw new IllegalStateException("Hit result is not a block hit result!");
    }

    public static void doOnBHitResult(Consumer<BlockHitResult> action) {
        try {
            action.accept(getBHitResult());
        } catch (IllegalStateException ignored) {}
    }

    @EventBusSubscriber
    public static class Events {
        @SubscribeEvent
        public static void interactionKeyMapping (InputEvent.InteractionKeyMappingTriggered event) {
            if (event.isUseItem())
                onBlockRightClick(event);
            if (event.isAttack())
                onBlockLeftClick(event);
        }

        public static void onBlockRightClick(InputEvent.InteractionKeyMappingTriggered event) {

        }

        public static void onBlockLeftClick(InputEvent.InteractionKeyMappingTriggered event) {
            doOnBHitResult(bHitResult -> {
                if (getCLevel().getBlockState(bHitResult.getBlockPos()).getBlock() == CUBlocks.INDESTRUCTIBLE_TEST_BLOCK.get())
                    event.setCanceled(true);
            });
        }
    }
}
