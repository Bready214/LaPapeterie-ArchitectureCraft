//------------------------------------------------------------------------------
//   Greg's Mod Base - Render target generating BakedQuads (1.20.1)
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import java.util.ArrayList;
import java.util.List;

import gcewing.architecture.BaseModClient.*;
import gcewing.architecture.Vector3;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;

public class QuadRenderTarget implements IRenderTarget {

    protected static final int INTS_PER_VERTEX = 8;

    public final List<BakedQuad> quads = new ArrayList<>();

    protected int verticesPerFace;
    protected int vertexCount;
    protected BaseTexture texture;
    protected Vector3 normal;
    protected Direction face;
    protected float red = 1, green = 1, blue = 1, alpha = 1;
    protected int[] data = new int[INTS_PER_VERTEX * 4];

    public boolean isRenderingBreakEffects() {
        return false;
    }

    public void beginTriangle() {
        setMode(3);
    }

    public void beginQuad() {
        setMode(4);
    }

    protected void setMode(int mode) {
        if (vertexCount != 0)
            throw new IllegalStateException("Changing mode in mid-face");
        verticesPerFace = mode;
    }

    public void setTexture(ITexture texture) {
        if (texture == null)
            throw new IllegalArgumentException("Setting null texture");
        this.texture = (BaseTexture) texture;
    }

    public void setColor(double r, double g, double b, double a) {
        red = (float) r;
        green = (float) g;
        blue = (float) b;
        alpha = (float) a;
    }

    public void setNormal(Vector3 n) {
        normal = n;
        face = n.facing();
    }

    public void addVertex(Vector3 p, double u, double v) {
        if (texture.isProjected())
            addProjectedVertex(p, face);
        else
            addUVVertex(p, u, v);
    }

    public void addUVVertex(Vector3 p, double u, double v) {
        if (verticesPerFace == 0)
            throw new IllegalStateException("No face active");
        if (vertexCount >= verticesPerFace)
            throw new IllegalStateException("Too many vertices in face");
        if (normal == null)
            throw new IllegalStateException("No normal");
        rawAddVertex(vertexCount, p, texture.interpolateU(u), texture.interpolateV(v));
        ++vertexCount;
    }

    public void addProjectedVertex(Vector3 p, Direction face) {
        double x = p.x(), y = p.y(), z = p.z();
        double u, v;
        switch (face) {
            case DOWN:   u = x;      v = 1 - z;  break;
            case UP:     u = x;      v = z;      break;
            case NORTH:  u = 1 - x;  v = 1 - y;  break;
            case SOUTH:  u = x;      v = 1 - y;  break;
            case EAST:   u = 1 - z;  v = 1 - y;  break;
            case WEST:   u = z;      v = 1 - y;  break;
            default:     u = 0;      v = 0;
        }
        addUVVertex(p, u, v);
    }

    public void endFace() {
        if (vertexCount < verticesPerFace)
            throw new IllegalStateException("Too few vertices in face");
        if (verticesPerFace == 3)
            System.arraycopy(data, 2 * INTS_PER_VERTEX, data, 3 * INTS_PER_VERTEX, INTS_PER_VERTEX);
        quads.add(new BakedQuad(data.clone(), texture.tintIndex(), face, texture.sprite(), true));
        vertexCount = 0;
        verticesPerFace = 0;
    }

    protected void rawAddVertex(int i, Vector3 p, double u, double v) {
        int k = i * INTS_PER_VERTEX;
        float r = (float) (red * texture.red()), g = (float) (green * texture.green()), b = (float) (blue * texture.blue());
        int color = ((int) (alpha * 255) & 0xff) << 24 | ((int) (b * 255) & 0xff) << 16
            | ((int) (g * 255) & 0xff) << 8 | ((int) (r * 255) & 0xff);
        data[k] = Float.floatToRawIntBits((float) p.x());
        data[k + 1] = Float.floatToRawIntBits((float) p.y());
        data[k + 2] = Float.floatToRawIntBits((float) p.z());
        data[k + 3] = color;
        data[k + 4] = Float.floatToRawIntBits((float) u);
        data[k + 5] = Float.floatToRawIntBits((float) v);
        data[k + 6] = 0;
        int nx = (int) Math.round(normal.x() * 127) & 0xff;
        int ny = (int) Math.round(normal.y() * 127) & 0xff;
        int nz = (int) Math.round(normal.z() * 127) & 0xff;
        data[k + 7] = nx | ny << 8 | nz << 16;
    }
}
