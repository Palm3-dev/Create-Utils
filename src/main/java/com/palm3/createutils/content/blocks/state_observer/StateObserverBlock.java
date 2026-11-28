package com.palm3.createutils.content.blocks.state_observer;

import com.palm3.createutils.register.CUBlockEntities;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class StateObserverBlock extends DirectedDirectionalBlock implements IBE<StateObserverBlockEntity> {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final DirectionProperty H_FACING = DirectedDirectionalBlock.FACING;  // It's still H_FACING, IDK why it's called just "FACING".

    public StateObserverBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(POWERED, false)
                .setValue(H_FACING, Direction.NORTH)
                .setValue(TARGET, AttachFace.WALL)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POWERED));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getPlayer() == null)
            return defaultBlockState();

        Direction lookingDir = context.getNearestLookingDirection();
        if (context.getPlayer().isShiftKeyDown()) {
            return defaultBlockState()
                    .setValue(H_FACING, context.getHorizontalDirection())
                    .setValue(TARGET, lookingDir == Direction.UP ? AttachFace.CEILING
                            : lookingDir == Direction.DOWN ? AttachFace.FLOOR : AttachFace.WALL);
        } else {
            return defaultBlockState()
                    .setValue(H_FACING, context.getHorizontalDirection().getOpposite())
                    .setValue(TARGET, lookingDir == Direction.UP ? AttachFace.FLOOR
                            : lookingDir == Direction.DOWN ? AttachFace.CEILING : AttachFace.WALL);
        }
    }

    @Override
    public Class<StateObserverBlockEntity> getBlockEntityClass() {
        return StateObserverBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StateObserverBlockEntity> getBlockEntityType() {
        return CUBlockEntities.STATE_OBSERVER_BE.get();
    }

    @Override
    public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
        IBE.onRemove(state, worldIn, pos, newState);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction side) {
        return side != getTargetDirection(state).getOpposite();
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.NORMAL;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        // The Direction parameter 'side' indicates in which direction for the requesting block (block that called getSignal()) this block is.
        return state.getValue(POWERED) && getTargetDirection(state).getOpposite() != side ? 15 : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getSignal(level, pos, side);  // Same as getSignal()
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        BlockEntity be = context.getLevel().getBlockEntity(context.getClickedPos());
        if (be instanceof StateObserverBlockEntity sobe)
            sobe.onWrenched(context);
        return super.onWrenched(state, context);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (AllItems.WRENCH.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> withBlockEntityDo(level, pos, be -> openScreen(be, player)));
        return ItemInteractionResult.SUCCESS;
    }

    @OnlyIn(Dist.CLIENT)
    protected void openScreen(StateObserverBlockEntity sobe, Player player) {
        if (player instanceof LocalPlayer)
            ScreenOpener.open(new StateObserverScreen(sobe));
    }
}