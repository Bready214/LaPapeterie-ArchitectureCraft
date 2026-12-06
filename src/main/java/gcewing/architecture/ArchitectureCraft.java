//------------------------------------------------------------------------------
//   ArchitectureCraft - Main (port 1.20.1 / Forge 47)
//   Original mod by gcewing (Greg Ewing), MIT licence.
//   The Fabric build has its own class with the same name and fields (fabric/).
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.*;

@Mod(ArchitectureCraft.MODID)
public class ArchitectureCraft {

    public static final String MODID = "architecturecraft";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<SawbenchBlock> SAWBENCH = BLOCKS.register("sawbench", SawbenchBlock::new);
    public static final RegistryObject<ShapeBlock> SHAPE = BLOCKS.register("shape", ForgeShapeBlock::new);

    public static final RegistryObject<Item> SAWBENCH_ITEM = ITEMS.register("sawbench", () -> new BlockItem(SAWBENCH.get(), new Item.Properties()));
    public static final RegistryObject<ShapeItem> SHAPE_ITEM = ITEMS.register("shape", () -> new ShapeItem(SHAPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> SAWBLADE = ITEMS.register("sawblade", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> LARGE_PULLEY = ITEMS.register("large_pulley", () -> new Item(new Item.Properties()));
    public static final RegistryObject<ChiselItem> CHISEL = ITEMS.register("chisel", ChiselItem::new);
    public static final RegistryObject<HammerItem> HAMMER = ITEMS.register("hammer", HammerItem::new);
    public static final RegistryObject<CladdingItem> CLADDING = ITEMS.register("cladding", CladdingItem::new);

    public static final RegistryObject<BlockEntityType<SawbenchTE>> SAWBENCH_TE = BLOCK_ENTITIES.register("sawbench",
        () -> BlockEntityType.Builder.of(SawbenchTE::new, SAWBENCH.get()).build(null));
    public static final RegistryObject<BlockEntityType<ShapeTE>> SHAPE_TE = BLOCK_ENTITIES.register("shape",
        () -> BlockEntityType.Builder.<ShapeTE>of(ForgeShapeTE::new, SHAPE.get()).build(null));

    public static final RegistryObject<MenuType<SawbenchMenu>> SAWBENCH_MENU = MENUS.register("sawbench",
        () -> IForgeMenuType.create(SawbenchMenu::fromNetwork));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
        .title(ModTab.TITLE)
        .icon(ModTab::icon)
        .displayItems(ModTab::fill)
        .build());

    public ArchitectureCraft() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> gcewing.architecture.client.ClientSetup.init(bus));
    }

    /** Opens the sawbench screen; the client menu reads the position back (SawbenchMenu.fromNetwork). */
    public static void openSawbench(ServerPlayer player, SawbenchTE te) {
        NetworkHooks.openScreen(player, te, te.getBlockPos());
    }
}
