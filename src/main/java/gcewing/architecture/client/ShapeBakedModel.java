//------------------------------------------------------------------------------
//   ArchitectureCraft - Dynamic baked models (shapes, cladding, sawbench)
//   Loader-independent part; ForgeShapeModel / FabricShapeModel plug it in.
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import gcewing.architecture.*;
import gcewing.architecture.BaseModClient.ITexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ShapeBakedModel implements BakedModel {

    //------------------------------------------------------------------------------
    //   Shared bits
    //------------------------------------------------------------------------------

    static ItemTransform tr(float rx, float ry, float rz, float tx, float ty, float tz, float s) {
        return new ItemTransform(new Vector3f(rx, ry, rz), new Vector3f(tx / 16f, ty / 16f, tz / 16f), new Vector3f(s, s, s));
    }

    public static final ItemTransforms BLOCK_TRANSFORMS = new ItemTransforms(
        tr(75, 45, 0, 0, 2.5f, 0, 0.375f),   // third person left
        tr(75, 45, 0, 0, 2.5f, 0, 0.375f),   // third person right
        tr(0, 225, 0, 0, 0, 0, 0.4f),        // first person left
        tr(0, 45, 0, 0, 0, 0, 0.4f),         // first person right
        tr(0, 0, 0, 0, 0, 0, 1f),            // head
        tr(30, 225, 0, 0, 0, 0, 0.625f),     // gui
        tr(0, 0, 0, 0, 3, 0, 0.25f),         // ground
        tr(0, 0, 0, 0, 0, 0, 0.5f));         // fixed

    private static final Map<Object, List<BakedQuad>> blockCache = new ConcurrentHashMap<>();
    private static final Map<String, BakedModel> itemCache = new ConcurrentHashMap<>();

    public static void clearCaches() {
        blockCache.clear();
        itemCache.clear();
        SawbenchModel.quads.clear();
    }

    static ResourceLocation rl(String path) {
        return new ResourceLocation(ArchitectureCraft.MODID, path);
    }

    static TextureAtlasSprite blockSprite(String path) {
        return Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(rl(path));
    }

    /** Every model location this mod replaces, mapped to its dynamic model. Clears the caches. */
    public static Map<ResourceLocation, BakedModel> createModels(BakedModel shapeModel, IntFunction<BakedModel> sawbenchModel) {
        Map<ResourceLocation, BakedModel> models = new HashMap<>();
        for (BlockState state : ArchitectureCraft.SHAPE.get().getStateDefinition().getPossibleStates())
            models.put(BlockModelShaper.stateToModelLocation(state), shapeModel);
        models.put(new ModelResourceLocation(rl("shape"), "inventory"), shapeModel);
        models.put(new ModelResourceLocation(rl("cladding"), "inventory"), new CladdingModel());
        for (BlockState state : ArchitectureCraft.SAWBENCH.get().getStateDefinition().getPossibleStates()) {
            int turn = SawbenchBlock.turnFor(state.getValue(HorizontalDirectionalBlock.FACING));
            models.put(BlockModelShaper.stateToModelLocation(state), sawbenchModel.apply(turn));
        }
        models.put(new ModelResourceLocation(rl("sawbench"), "inventory"), sawbenchModel.apply(0));
        clearCaches();
        return models;
    }

    //------------------------------------------------------------------------------
    //   Shape block model
    //------------------------------------------------------------------------------

    private record CacheKey(int shape, BlockState base, BlockState secondary, int side, int turn, double offx,
        Object layer) {}

    /** Quads of a placed shape; layer only distinguishes cache entries (render type, pass...). */
    protected static List<BakedQuad> shapeQuads(ShapeTE te, boolean renderBase, boolean renderSecondary, Object layer) {
        Trans3 t = te.localToGlobalTransformation(Vector3.blockCenter);
        if (te.shape.kind instanceof ShapeKind.Model) {
            CacheKey key = new CacheKey(te.shape.id, te.baseBlockState, te.secondaryBlockState, te.side, te.turn,
                te.getOffsetX(), layer);
            return blockCache.computeIfAbsent(key, k -> ShapeRenderDispatch.renderShape(te, t, renderBase, renderSecondary));
        }
        return ShapeRenderDispatch.renderShape(te, t, renderBase, renderSecondary);
    }

    protected static TextureAtlasSprite particleOf(@Nullable ShapeTE te) {
        BlockState state = te != null && te.baseBlockState != null ? te.baseBlockState : Blocks.OAK_PLANKS.defaultBlockState();
        return ShapeRenderDispatch.spriteFor(state);
    }

    @Override public boolean useAmbientOcclusion() { return true; }
    @Override public boolean isGui3d() { return true; }
    @Override public boolean usesBlockLight() { return true; }
    @Override public boolean isCustomRenderer() { return false; }
    @Override public TextureAtlasSprite getParticleIcon() { return particleOf(null); }
    @Override public ItemTransforms getTransforms() { return BLOCK_TRANSFORMS; }
    @Override public ItemOverrides getOverrides() { return SHAPE_OVERRIDES; }

    static final ItemOverrides SHAPE_OVERRIDES = new ItemOverrides() {
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
            @Nullable LivingEntity entity, int seed)
        {
            String key = "shape:" + String.valueOf(stack.getTag());
            return itemCache.computeIfAbsent(key, k -> {
                ShapeTE te = new ShapeTE(BlockPos.ZERO, ArchitectureCraft.SHAPE.get().defaultBlockState());
                te.readFromItemStack(stack);
                List<BakedQuad> quads = ShapeRenderDispatch.renderShape(te, Trans3.blockCenter, true, false);
                return new ItemModel(quads, ShapeRenderDispatch.spriteFor(te.baseBlockState));
            });
        }
    };

    static final ItemOverrides CLADDING_OVERRIDES = new ItemOverrides() {
        @Override
        public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
            @Nullable LivingEntity entity, int seed)
        {
            String key = "cladding:" + String.valueOf(stack.getTag());
            return itemCache.computeIfAbsent(key, k -> {
                BlockState state = CladdingItem.blockStateFromStack(stack);
                if (state == null)
                    state = Blocks.OAK_PLANKS.defaultBlockState();
                TextureAtlasSprite sprite = ShapeRenderDispatch.spriteFor(state);
                QuadRenderTarget target = new QuadRenderTarget();
                ITexture tex = BaseTexture.fromSprite(sprite).tinted(0);
                BaseModel.get("shape/cladding.smeg").render(Trans3.blockCenter, target, tex);
                return new ItemModel(target.quads, sprite);
            });
        }
    };

    //------------------------------------------------------------------------------
    //   Simple static model used for item rendering
    //------------------------------------------------------------------------------

    public static class ItemModel implements BakedModel {

        protected final List<BakedQuad> quads;
        protected final TextureAtlasSprite particle;
        protected final ItemOverrides overrides;

        public ItemModel(List<BakedQuad> quads, TextureAtlasSprite particle) {
            this(quads, particle, ItemOverrides.EMPTY);
        }

        public ItemModel(List<BakedQuad> quads, TextureAtlasSprite particle, ItemOverrides overrides) {
            this.quads = quads;
            this.particle = particle;
            this.overrides = overrides;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return side == null ? quads : Collections.emptyList();
        }

        @Override public boolean useAmbientOcclusion() { return true; }
        @Override public boolean isGui3d() { return true; }
        @Override public boolean usesBlockLight() { return true; }
        @Override public boolean isCustomRenderer() { return false; }
        @Override public TextureAtlasSprite getParticleIcon() { return particle; }
        @Override public ItemTransforms getTransforms() { return BLOCK_TRANSFORMS; }
        @Override public ItemOverrides getOverrides() { return overrides; }

        // Forge item render types (IForgeBakedModel); same values as RenderTypeHelper.getEntityRenderType.
        // Fabric uses the block render layer instead (see ArchitectureCraftClient).
        public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
            return List.of(fabulous || !Minecraft.useShaderTransparency()
                ? Sheets.translucentCullBlockSheet() : Sheets.translucentItemSheet());
        }
    }

    /** Placeholder model whose overrides produce the real cladding item model. */
    public static class CladdingModel extends ItemModel {
        public CladdingModel() {
            super(Collections.emptyList(), null, CLADDING_OVERRIDES);
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return particleOf(null);
        }
    }

    //------------------------------------------------------------------------------
    //   Sawbench (static smeg model, rotated by FACING)
    //------------------------------------------------------------------------------

    public static class SawbenchModel extends ItemModel {

        static final Map<Integer, List<BakedQuad>> quads = new ConcurrentHashMap<>();
        protected final int turn;

        public SawbenchModel(int turn) {
            super(Collections.emptyList(), null);
            this.turn = turn;
        }

        protected List<BakedQuad> build() {
            return quads.computeIfAbsent(turn, k -> {
                QuadRenderTarget target = new QuadRenderTarget();
                ITexture wood = BaseTexture.fromSprite(blockSprite("block/sawbench-wood"));
                ITexture metal = BaseTexture.fromSprite(blockSprite("block/sawbench-metal"));
                BaseModel.get("block/sawbench.smeg").render(Trans3.blockCenter.turn(turn), target, wood, metal);
                return target.quads;
            });
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) {
            return side == null ? build() : Collections.emptyList();
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return blockSprite("block/sawbench-wood");
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
            return List.of(Sheets.cutoutBlockSheet());
        }
    }
}
