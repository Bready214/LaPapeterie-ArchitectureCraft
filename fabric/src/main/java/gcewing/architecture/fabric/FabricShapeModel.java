//------------------------------------------------------------------------------
//   ArchitectureCraft - Fabric shape model (Fabric Rendering API)
//------------------------------------------------------------------------------
package gcewing.architecture.fabric;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import gcewing.architecture.ShapeTE;
import gcewing.architecture.client.ShapeBakedModel;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public class FabricShapeModel extends ShapeBakedModel implements FabricBakedModel {

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
        return Collections.emptyList();
    }

    @Override
    public boolean isVanillaAdapter() {
        return false;
    }

    @Override
    public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
        Supplier<RandomSource> rand, RenderContext ctx)
    {
        ShapeTE te = ShapeTE.get(level, pos);
        if (te == null || te.shape == null)
            return;
        // Base and secondary material each go in the layer of their own block (glass, leaves...).
        emit(ctx, shapeQuads(te, true, false, "base"), te.baseBlockState);
        if (te.secondaryBlockState != null)
            emit(ctx, shapeQuads(te, false, true, "secondary"), te.secondaryBlockState);
    }

    static void emit(RenderContext ctx, List<BakedQuad> quads, BlockState material) {
        RenderMaterial mat = RendererAccess.INSTANCE.getRenderer().materialFinder()
            .blendMode(BlendMode.fromRenderLayer(ItemBlockRenderTypes.getChunkRenderType(material))).find();
        QuadEmitter emitter = ctx.getEmitter();
        for (BakedQuad quad : quads)
            emitter.fromVanilla(quad, mat, null).emit();
    }

    @Override
    public void emitItemQuads(ItemStack stack, Supplier<RandomSource> rand, RenderContext ctx) {
        // Items go through SHAPE_OVERRIDES, which return plain vanilla models.
    }
}
