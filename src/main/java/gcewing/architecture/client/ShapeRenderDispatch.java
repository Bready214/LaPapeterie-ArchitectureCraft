//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape rendering dispatch (produces BakedQuads)
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import java.util.Collections;
import java.util.List;

import gcewing.architecture.*;
import gcewing.architecture.BaseModClient.ITexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.level.block.state.BlockState;

public class ShapeRenderDispatch {

    public static TextureAtlasSprite spriteFor(BlockState state) {
        if (state == null)
            return null;
        return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
    }

    public static boolean isSolid(BlockState state) {
        return ItemBlockRenderTypes.getChunkRenderType(state) == RenderType.solid();
    }

    /** Port of ShapeRenderDispatch.renderShapeTE. */
    public static List<BakedQuad> renderShape(ShapeTE te, Trans3 t, boolean renderBase, boolean renderSecondary) {
        if (te.shape == null || !(renderBase || renderSecondary))
            return Collections.emptyList();
        BlockState base = te.baseBlockState;
        if (base == null)
            return Collections.emptyList();
        TextureAtlasSprite icon = spriteFor(base);
        TextureAtlasSprite icon2 = spriteFor(te.secondaryBlockState);
        if (icon == null)
            return Collections.emptyList();
        ITexture[] textures = new ITexture[4];
        if (renderBase) {
            textures[0] = BaseTexture.fromSprite(icon).tinted(0);
            textures[1] = textures[0].projected();
        }
        if (renderSecondary) {
            if (icon2 != null) {
                textures[2] = BaseTexture.fromSprite(icon2).tinted(1);
                textures[3] = textures[2].projected();
            }
            else
                renderSecondary = false;
        }
        if (renderBase && te.shape.kind.secondaryDefaultsToBase()) {
            if (icon2 == null || (te.secondaryBlockState != null && !isSolid(te.secondaryBlockState))) {
                textures[2] = textures[0];
                textures[3] = textures[1];
                renderSecondary = renderBase;
            }
        }
        QuadRenderTarget target = new QuadRenderTarget();
        try {
            te.shape.kind.renderShape(te, textures, target, t, renderBase, renderSecondary);
        }
        catch (RuntimeException e) {
            return target.quads;
        }
        return target.quads;
    }
}
