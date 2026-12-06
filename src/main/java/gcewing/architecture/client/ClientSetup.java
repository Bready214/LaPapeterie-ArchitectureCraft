//------------------------------------------------------------------------------
//   ArchitectureCraft - Client setup (Forge)
//------------------------------------------------------------------------------
package gcewing.architecture.client;

import gcewing.architecture.*;
import net.minecraft.client.gui.screens.MenuScreens;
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

    static void modifyBakingResult(ModelEvent.ModifyBakingResult e) {
        e.getModels().putAll(ShapeBakedModel.createModels(new ForgeShapeModel(), ForgeShapeModel.Sawbench::new));
    }

    static void bakingCompleted(ModelEvent.BakingCompleted e) {
        ShapeBakedModel.clearCaches();
    }

    static void blockColors(RegisterColorHandlersEvent.Block e) {
        e.register(ShapeColors.BLOCK, ArchitectureCraft.SHAPE.get());
    }

    static void itemColors(RegisterColorHandlersEvent.Item e) {
        e.register(ShapeColors.ITEM, ArchitectureCraft.SHAPE_ITEM.get(), ArchitectureCraft.CLADDING.get());
    }
}
