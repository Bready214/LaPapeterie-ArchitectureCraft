//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape block entity, Forge model data
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

public class ForgeShapeTE extends ShapeTE {

    public static final ModelProperty<ShapeTE> TE_PROPERTY = new ModelProperty<>();

    public ForgeShapeTE(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    protected void refreshClient() {
        requestModelDataUpdate();
        super.refreshClient();
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(TE_PROPERTY, this).build();
    }
}
