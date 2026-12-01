//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape block
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ShapeBlock extends Block implements EntityBlock {

    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    public ShapeBlock() {
        super(BlockBehaviour.Properties.of()
            .mapColor(MapColor.STONE)
            .strength(1.5f, 6.0f)
            .noOcclusion()
            .dynamicShape()
            .lightLevel(s -> s.getValue(LIGHT))
            .isRedstoneConductor((s, l, p) -> false)
            .isSuffocating((s, l, p) -> false)
            .isViewBlocking((s, l, p) -> false));
        registerDefaultState(stateDefinition.any().setValue(LIGHT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIGHT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShapeTE(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 0.8f;
    }

    //------------------------------------------------------------------------------

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        ShapeTE te = ShapeTE.get(level, pos);
        return te != null ? te.getShape(false) : Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        ShapeTE te = ShapeTE.get(level, pos);
        if (te == null)
            return Shapes.block();
        boolean entity = ctx instanceof EntityCollisionContext && ((EntityCollisionContext) ctx).getEntity() != null;
        return te.getShape(entity);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState nstate, LevelAccessor level,
        BlockPos pos, BlockPos npos)
    {
        ShapeTE te = ShapeTE.get(level, pos);
        if (te != null)
            te.invalidateShapes();
        return state;
    }

    //------------------------------------------------------------------------------

    public BlockState getBaseBlockState(BlockGetter world, BlockPos pos) {
        ShapeTE te = ShapeTE.get(world, pos);
        return te != null ? te.baseBlockState : null;
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        BlockState base = getBaseBlockState(level, pos);
        if (base != null && !(base.getBlock() instanceof ShapeBlock))
            return base.getDestroyProgress(player, level, pos);
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        BlockState base = getBaseBlockState(level, pos);
        if (base != null && !(base.getBlock() instanceof ShapeBlock))
            return base.getExplosionResistance(level, pos, explosion);
        return super.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
        BlockState base = getBaseBlockState(level, pos);
        if (base != null && !(base.getBlock() instanceof ShapeBlock))
            return base.getSoundType();
        return super.getSoundType(state, level, pos, entity);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> result = new ArrayList<>();
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ShapeTE) {
            ShapeTE ste = (ShapeTE) be;
            result.add(ste.shape.kind.newStack(ste.shape, ste.baseBlockState, 1));
            if (ste.secondaryBlockState != null) {
                ItemStack stack = ste.shape.kind.newSecondaryMaterialStack(ste.secondaryBlockState);
                if (stack != null && !stack.isEmpty())
                    result.add(stack);
            }
        }
        return result;
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
        ShapeTE te = ShapeTE.get(level, pos);
        if (te != null)
            return te.newItemStack(1);
        return ItemStack.EMPTY;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
        InteractionHand hand, BlockHitResult hit)
    {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty()) {
            ShapeTE te = ShapeTE.get(level, pos);
            if (te != null && te.applySecondaryMaterial(stack, player))
                return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
