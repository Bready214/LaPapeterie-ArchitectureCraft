//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape rendering base
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import gcewing.architecture.BaseModClient.*;

public abstract class RenderShape {

    protected BlockGetter blockWorld;
    protected BlockPos blockPos;
    protected ShapeTE te;
    protected ITexture[] textures;
    protected Trans3 t;
    protected IRenderTarget target;

    public RenderShape(ShapeTE te, ITexture[] textures, Trans3 t, IRenderTarget target) {
        this.te = te;
        this.blockWorld = te.getLevel();
        this.blockPos = te.getBlockPos();
        this.textures = textures;
        this.t = t;
        this.target = target;
    }

    protected abstract void render();

    protected IModel getModel(String name) {
        return BaseModel.get(name);
    }
}
