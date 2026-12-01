//------------------------------------------------------------------------------
//   Greg's Mod Base - Texture (ported to 1.20.1)
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import gcewing.architecture.BaseModClient.ITexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public abstract class BaseTexture implements ITexture {

    public int tintIndex = -1;
    public double red = 1, green = 1, blue = 1;
    public boolean isEmissive;
    public boolean isProjected;

    public int tintIndex() {return tintIndex;}
    public double red() {return red;}
    public double green() {return green;}
    public double blue() {return blue;}
    public boolean isEmissive() {return isEmissive;}
    public boolean isProjected() {return isProjected;}
    public boolean isSolid() {return false;}

    public abstract TextureAtlasSprite sprite();

    public static Sprite fromSprite(TextureAtlasSprite icon) {
        return new Sprite(icon);
    }

    public ITexture tinted(int index) {
        BaseTexture result = new Proxy(this);
        result.tintIndex = index;
        return result;
    }

    public ITexture colored(double red, double green, double blue) {
        BaseTexture result = new Proxy(this);
        result.red = red;
        result.green = green;
        result.blue = blue;
        return result;
    }

    public ITexture emissive() {
        BaseTexture result = new Proxy(this);
        result.isEmissive = true;
        return result;
    }

    public ITexture projected() {
        BaseTexture result = new Proxy(this);
        result.isProjected = true;
        return result;
    }

    public static class Proxy extends BaseTexture {

        public BaseTexture base;

        public Proxy(BaseTexture base) {
            this.base = base;
            this.tintIndex = base.tintIndex();
            this.red = base.red();
            this.green = base.green();
            this.blue = base.blue();
            this.isEmissive = base.isEmissive();
            this.isProjected = base.isProjected();
        }

        @Override
        public boolean isSolid() {
            return base.isSolid();
        }

        public TextureAtlasSprite sprite() {
            return base.sprite();
        }

        public double interpolateU(double u) {
            return base.interpolateU(u);
        }

        public double interpolateV(double v) {
            return base.interpolateV(v);
        }
    }

    public static class Sprite extends BaseTexture {

        public TextureAtlasSprite icon;

        public Sprite(TextureAtlasSprite icon) {
            this.icon = icon;
        }

        public TextureAtlasSprite sprite() {
            return icon;
        }

        public double interpolateU(double u) {
            return icon.getU(u * 16);
        }

        public double interpolateV(double v) {
            return icon.getV(v * 16);
        }
    }
}
