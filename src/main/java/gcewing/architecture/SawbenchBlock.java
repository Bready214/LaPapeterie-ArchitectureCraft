//------------------------------------------------------------------------------
//   ArchitectureCraft - Sawbench block
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class SawbenchBlock extends HorizontalDirectionalBlock implements EntityBlock {

    public SawbenchBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection());
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SawbenchTE(pos, state);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
        InteractionHand hand, BlockHitResult hit)
    {
        if (player.isShiftKeyDown())
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof SawbenchTE && player instanceof ServerPlayer)
                NetworkHooks.openScreen((ServerPlayer) player, (SawbenchTE) te, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity te = level.getBlockEntity(pos);
            if (te instanceof SawbenchTE) {
                SawbenchTE ste = (SawbenchTE) te;
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), ste.getItem(SawbenchTE.materialSlot));
                if (!ste.pendingMaterialUsage)
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), ste.getItem(SawbenchTE.resultSlot));
            }
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    /** Rotation index used by the original mod's 4-way orientation handler. */
    public static int turnFor(Direction f) {
        switch (f) {
            case WEST: return 1;
            case SOUTH: return 2;
            case EAST: return 3;
            default: return 0;
        }
    }
}
