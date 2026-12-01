//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape item
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ShapeItem extends BlockItem {

    public ShapeItem(Block block, Properties props) {
        super(block, props);
    }

    public static ItemStack newStack(Shape shape, BlockState base, int count) {
        ItemStack stack = new ItemStack(ArchitectureCraft.SHAPE_ITEM.get(), count);
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("Shape", shape.id);
        tag.put("BaseBlock", NbtUtils.writeBlockState(base));
        return stack;
    }

    public static Shape shapeOf(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null ? Shape.forId(tag.getInt("Shape")) : Shape.RoofTile;
    }

    public static BlockState baseOf(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        BlockState state = tag != null ? ShapeTE.readState(tag, "BaseBlock") : null;
        return state != null ? state : net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState();
    }

    @Override
    protected BlockState getPlacementState(BlockPlaceContext ctx) {
        BlockState state = super.getPlacementState(ctx);
        if (state != null && state.hasProperty(ShapeBlock.LIGHT))
            state = state.setValue(ShapeBlock.LIGHT, Math.min(15, baseOf(ctx.getItemInHand()).getLightEmission()));
        return state;
    }

    @Override
    public InteractionResult place(BlockPlaceContext ctx) {
        ItemStack stack = ctx.getItemInHand().copy();
        InteractionResult result = super.place(ctx);
        if (result.consumesAction()) {
            Level level = ctx.getLevel();
            BlockPos pos = ctx.getClickedPos();
            ShapeTE te = ShapeTE.get(level, pos);
            if (te != null) {
                te.readFromItemStack(stack);
                Player player = ctx.getPlayer();
                if (te.shape != null && player != null) {
                    Direction face = ctx.getClickedFace();
                    Vec3 click = ctx.getClickLocation();
                    Vector3 hit = new Vector3(click.x - pos.getX() - 0.5, click.y - pos.getY() - 0.5,
                        click.z - pos.getZ() - 0.5);
                    BlockPos npos = pos.relative(face.getOpposite());
                    BlockState nstate = level.getBlockState(npos);
                    BlockEntity nte = level.getBlockEntity(npos);
                    te.shape.orientOnPlacement(player, te, npos, nstate, nte, face, hit);
                }
                te.markBlockChanged();
            }
        }
        return result;
    }

    @Override
    public Component getName(ItemStack stack) {
        Shape shape = shapeOf(stack);
        return Component.translatableWithFallback("architecturecraft.shape." + shape.name(), shape.title);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        if (stack.getTag() != null)
            lines.add(Component.translatable("architecturecraft.cut_from", baseOf(stack).getBlock().getName())
                .withStyle(ChatFormatting.GRAY));
    }
}
