//------------------------------------------------------------------------------
//   ArchitectureCraft - Creative tab contents (shared by Forge and Fabric)
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

public final class ModTab {

    public static final Component TITLE = Component.translatable("itemGroup.architecturecraft");

    public static ItemStack icon() {
        return new ItemStack(ArchitectureCraft.SAWBENCH_ITEM.get());
    }

    public static void fill(CreativeModeTab.ItemDisplayParameters params, CreativeModeTab.Output out) {
        out.accept(ArchitectureCraft.SAWBENCH_ITEM.get());
        out.accept(ArchitectureCraft.SAWBLADE.get());
        out.accept(ArchitectureCraft.LARGE_PULLEY.get());
        out.accept(ArchitectureCraft.CHISEL.get());
        out.accept(ArchitectureCraft.HAMMER.get());
        Set<Shape> seen = new HashSet<>();
        for (ShapePage page : SawbenchTE.pages)
            for (Shape shape : page.shapes)
                if (seen.add(shape))
                    out.accept(shape.kind.newStack(shape, Blocks.OAK_PLANKS.defaultBlockState(), 1));
    }
}
