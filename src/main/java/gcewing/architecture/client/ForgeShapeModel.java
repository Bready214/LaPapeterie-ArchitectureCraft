//------------------------------------------------------------------------------
//   ArchitectureCraft - Forge shape model (ModelData + per-layer render types)
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import java.util.Collections;
import java.util.List;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import gcewing.architecture.ForgeShapeTE;
import gcewing.architecture.ShapeTE;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.IDynamicBakedModel;
import net.minecraftforge.client.model.data.ModelData;

public class ForgeShapeModel extends ShapeBakedModel implements IDynamicBakedModel {

    static ChunkRenderTypeSet layersOf(BlockState state) {
        return state == null ? ChunkRenderTypeSet.none() : ItemBlockRenderTypes.getRenderLayers(state);
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
        @NotNull RandomSource rand, @NotNull ModelData data, @Nullable RenderType renderType)
    {
        if (side != null)
            return Collections.emptyList();
        ShapeTE te = data.get(ForgeShapeTE.TE_PROPERTY);
        if (te == null || te.shape == null)
            return Collections.emptyList();
        boolean renderBase = renderType == null || layersOf(te.baseBlockState).contains(renderType);
        boolean renderSecondary = te.secondaryBlockState != null
            && (renderType == null || layersOf(te.secondaryBlockState).contains(renderType));
        return shapeQuads(te, renderBase, renderSecondary, renderType);
    }

    @Override
    public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand,
        @NotNull ModelData data)
    {
        ShapeTE te = data.get(ForgeShapeTE.TE_PROPERTY);
        if (te == null)
            return ChunkRenderTypeSet.of(RenderType.solid());
        return ChunkRenderTypeSet.union(layersOf(te.baseBlockState), layersOf(te.secondaryBlockState));
    }

    @Override
    public TextureAtlasSprite getParticleIcon(@NotNull ModelData data) {
        return particleOf(data.get(ForgeShapeTE.TE_PROPERTY));
    }

    public static class Sawbench extends SawbenchModel {
        public Sawbench(int turn) {
            super(turn);
        }

        @Override
        public @NotNull ChunkRenderTypeSet getRenderTypes(@NotNull BlockState state, @NotNull RandomSource rand,
            @NotNull ModelData data)
        {
            return ChunkRenderTypeSet.of(RenderType.cutout());
        }
    }
}
