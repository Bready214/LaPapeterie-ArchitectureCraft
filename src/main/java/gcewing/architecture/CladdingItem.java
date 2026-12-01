//------------------------------------------------------------------------------
//   ArchitectureCraft - Cladding item
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CladdingItem extends Item {

    public CladdingItem() {
        super(new Item.Properties());
    }

    public static ItemStack newStack(BlockState state, int stackSize) {
        ItemStack result = new ItemStack(ArchitectureCraft.CLADDING.get(), stackSize);
        CompoundTag nbt = result.getOrCreateTag();
        nbt.put("BaseBlock", NbtUtils.writeBlockState(state));
        return result;
    }

    public static BlockState blockStateFromStack(ItemStack stack) {
        CompoundTag nbt = stack.getTag();
        return nbt != null ? ShapeTE.readState(nbt, "BaseBlock") : null;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        BlockState state = blockStateFromStack(stack);
        if (state != null)
            lines.add(Component.translatable("architecturecraft.cut_from", state.getBlock().getName())
                .withStyle(ChatFormatting.GRAY));
    }
}
