//------------------------------------------------------------------------------
//   ArchitectureCraft - Client setup (Fabric)
//------------------------------------------------------------------------------
package gcewing.architecture.fabric;

import java.util.Map;

import gcewing.architecture.ArchitectureCraft;
import gcewing.architecture.client.SawbenchScreen;
import gcewing.architecture.client.ShapeBakedModel;
import gcewing.architecture.client.ShapeColors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourceReloadListenerKeys;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.Collection;
import java.util.List;

public class ArchitectureCraftClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MenuScreens.register(ArchitectureCraft.SAWBENCH_MENU.get(), SawbenchScreen::new);
        ColorProviderRegistry.BLOCK.register(ShapeColors.BLOCK, ArchitectureCraft.SHAPE.get());
        ColorProviderRegistry.ITEM.register(ShapeColors.ITEM, ArchitectureCraft.SHAPE_ITEM.get(), ArchitectureCraft.CLADDING.get());
        // Item render type comes from the block layer under Fabric (Forge: ItemModel.getRenderTypes).
        BlockRenderLayerMap.INSTANCE.putBlock(ArchitectureCraft.SHAPE.get(), RenderType.translucent());
        BlockRenderLayerMap.INSTANCE.putBlock(ArchitectureCraft.SAWBENCH.get(), RenderType.cutout());

        ModelLoadingPlugin.register(ctx -> {
            Map<ResourceLocation, BakedModel> models =
                ShapeBakedModel.createModels(new FabricShapeModel(), ShapeBakedModel.SawbenchModel::new);
            ctx.modifyModelAfterBake().register((model, c) -> models.getOrDefault(c.id(), model));
        });

        // Quads cached during the reload may hold sprites of the old atlas: drop them once models are applied.
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() {
                return new ResourceLocation(ArchitectureCraft.MODID, "clear_model_caches");
            }

            @Override
            public Collection<ResourceLocation> getFabricDependencies() {
                return List.of(ResourceReloadListenerKeys.MODELS);
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                ShapeBakedModel.clearCaches();
            }
        });
    }
}
