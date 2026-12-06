//------------------------------------------------------------------------------
//   ArchitectureCraft - Tint of shapes and cladding (taken from their material)
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import gcewing.architecture.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class ShapeColors {

    static int colorOf(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        if (state == null || state.getBlock() instanceof ShapeBlock)
            return -1;
        return Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
    }

    public static final BlockColor BLOCK = (state, level, pos, tintIndex) -> {
        if (level == null || pos == null)
            return -1;
        ShapeTE te = ShapeTE.get(level, pos);
        if (te == null)
            return -1;
        return colorOf(tintIndex == 1 ? te.secondaryBlockState : te.baseBlockState, level, pos);
    };

    public static final ItemColor ITEM = (stack, tintIndex) -> {
        if (tintIndex != 0)
            return -1;
        BlockState state = stack.getItem() instanceof CladdingItem
            ? CladdingItem.blockStateFromStack(stack) : ShapeItem.baseOf(stack);
        return colorOf(state, null, null);
    };
}
