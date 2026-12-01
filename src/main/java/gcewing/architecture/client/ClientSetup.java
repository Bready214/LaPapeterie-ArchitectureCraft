//------------------------------------------------------------------------------
//   ArchitectureCraft - Client setup
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import java.util.Map;

import gcewing.architecture.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientSetup {

    public static void init(IEventBus bus) {
        bus.addListener(ClientSetup::clientSetup);
        bus.addListener(ClientSetup::modifyBakingResult);
        bus.addListener(ClientSetup::bakingCompleted);
        bus.addListener(ClientSetup::blockColors);
        bus.addListener(ClientSetup::itemColors);
    }

    static void clientSetup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> MenuScreens.register(ArchitectureCraft.SAWBENCH_MENU.get(), SawbenchScreen::new));
    }

    static ResourceLocation rl(String path) {
        return new ResourceLocation(ArchitectureCraft.MODID, path);
    }

    static void modifyBakingResult(ModelEvent.ModifyBakingResult e) {
        Map<ResourceLocation, BakedModel> models = e.getModels();
        ShapeBakedModel shapeModel = new ShapeBakedModel();
        for (BlockState state : ArchitectureCraft.SHAPE.get().getStateDefinition().getPossibleStates())
            models.put(BlockModelShaper.stateToModelLocation(state), shapeModel);
        models.put(new ModelResourceLocation(rl("shape"), "inventory"), shapeModel);
        models.put(new ModelResourceLocation(rl("cladding"), "inventory"), new ShapeBakedModel.CladdingModel());
        for (BlockState state : ArchitectureCraft.SAWBENCH.get().getStateDefinition().getPossibleStates()) {
            int turn = SawbenchBlock.turnFor(state.getValue(HorizontalDirectionalBlock.FACING));
            models.put(BlockModelShaper.stateToModelLocation(state), new ShapeBakedModel.SawbenchModel(turn));
        }
        models.put(new ModelResourceLocation(rl("sawbench"), "inventory"), new ShapeBakedModel.SawbenchModel(0));
        ShapeBakedModel.clearCaches();
    }

    static void bakingCompleted(ModelEvent.BakingCompleted e) {
        ShapeBakedModel.clearCaches();
    }

    static int colorOf(BlockState state, net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos) {
        if (state == null || state.getBlock() instanceof ShapeBlock)
            return -1;
        return Minecraft.getInstance().getBlockColors().getColor(state, level, pos, 0);
    }

    static void blockColors(RegisterColorHandlersEvent.Block e) {
        e.register((state, level, pos, tintIndex) -> {
            if (level == null || pos == null)
                return -1;
            ShapeTE te = ShapeTE.get(level, pos);
            if (te == null)
                return -1;
            return colorOf(tintIndex == 1 ? te.secondaryBlockState : te.baseBlockState, level, pos);
        }, ArchitectureCraft.SHAPE.get());
    }

    static void itemColors(RegisterColorHandlersEvent.Item e) {
        e.register((ItemStack stack, int tintIndex) -> {
            if (tintIndex != 0)
                return -1;
            BlockState state = stack.getItem() instanceof CladdingItem
                ? CladdingItem.blockStateFromStack(stack) : ShapeItem.baseOf(stack);
            return colorOf(state, null, null);
        }, ArchitectureCraft.SHAPE_ITEM.get(), ArchitectureCraft.CLADDING.get());
    }
}
