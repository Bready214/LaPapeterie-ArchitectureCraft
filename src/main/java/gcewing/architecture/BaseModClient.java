//------------------------------------------------------------------------------
//   ArchitectureCraft - rendering interfaces (from Greg's Mod Base, gcewing, MIT)
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

public class BaseModClient {

    public interface ITexture {
        int tintIndex();
        double red();
        double green();
        double blue();
        double interpolateU(double u);
        double interpolateV(double v);
        boolean isEmissive();
        boolean isProjected();
        boolean isSolid();
        ITexture tinted(int index);
        ITexture colored(double red, double green, double blue);
        ITexture projected();
        ITexture emissive();
    }

    public interface IRenderTarget {
        boolean isRenderingBreakEffects();
        void setTexture(ITexture texture);
        void setColor(double r, double g, double b, double a);
        void setNormal(Vector3 n);
        void beginTriangle();
        void beginQuad();
        void addVertex(Vector3 p, double u, double v);
        void addProjectedVertex(Vector3 p, Direction face);
        void endFace();
    }

    public interface IModel {
        AABB getBounds();
        void addBoxesToList(Trans3 t, List list);
        void render(Trans3 t, IRenderTarget renderer, ITexture... textures);
    }
}
