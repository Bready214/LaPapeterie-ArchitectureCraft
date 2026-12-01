//------------------------------------------------------------------------------
//   ArchitectureCraft - Hammer
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class HammerItem extends Item {

    public HammerItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level world = ctx.getLevel();
        ShapeTE te = ShapeTE.get(world, ctx.getClickedPos());
        if (te != null) {
            if (!world.isClientSide && ctx.getPlayer() != null)
                te.onHammerUse(ctx.getPlayer(), ctx.getClickedFace(), ctx.getClickLocation());
            return InteractionResult.sidedSuccess(world.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
