//------------------------------------------------------------------------------
//   ArchitectureCraft - Chisel
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ChiselItem extends Item {

    public ChiselItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level world = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        ShapeTE te = ShapeTE.get(world, pos);
        if (te != null) {
            if (!world.isClientSide && ctx.getPlayer() != null)
                te.onChiselUse(ctx.getPlayer(), ctx.getClickedFace(), ctx.getClickLocation());
            return InteractionResult.sidedSuccess(world.isClientSide);
        }
        BlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        if (block == Blocks.GLASS || block == Blocks.GLASS_PANE || block == Blocks.GLOWSTONE || block == Blocks.ICE) {
            if (!world.isClientSide) {
                world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                Block.popResource(world, pos, new ItemStack(block, 1));
                world.levelEvent(2001, pos, Block.getId(state));
            }
            return InteractionResult.sidedSuccess(world.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
