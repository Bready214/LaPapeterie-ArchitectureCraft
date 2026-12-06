//------------------------------------------------------------------------------
//   ArchitectureCraft - Main (port 1.20.1 / Fabric)
//   Same class name and fields as the Forge one, so the shared code uses either.
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.function.Supplier;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ArchitectureCraft implements ModInitializer {

    public static final String MODID = "architecturecraft";

    // Registered when the class loads (from onInitialize); Supplier keeps the Forge RegistryObject API (.get()).
    static <T> Supplier<T> reg(Registry<? super T> registry, String name, T value) {
        Registry.register(registry, new ResourceLocation(MODID, name), value);
        return () -> value;
    }

    public static final Supplier<SawbenchBlock> SAWBENCH = reg(BuiltInRegistries.BLOCK, "sawbench", new SawbenchBlock());
    public static final Supplier<ShapeBlock> SHAPE = reg(BuiltInRegistries.BLOCK, "shape", new ShapeBlock());

    public static final Supplier<Item> SAWBENCH_ITEM = reg(BuiltInRegistries.ITEM, "sawbench", new BlockItem(SAWBENCH.get(), new Item.Properties()));
    public static final Supplier<ShapeItem> SHAPE_ITEM = reg(BuiltInRegistries.ITEM, "shape", new ShapeItem(SHAPE.get(), new Item.Properties()));
    public static final Supplier<Item> SAWBLADE = reg(BuiltInRegistries.ITEM, "sawblade", new Item(new Item.Properties()));
    public static final Supplier<Item> LARGE_PULLEY = reg(BuiltInRegistries.ITEM, "large_pulley", new Item(new Item.Properties()));
    public static final Supplier<ChiselItem> CHISEL = reg(BuiltInRegistries.ITEM, "chisel", new ChiselItem());
    public static final Supplier<HammerItem> HAMMER = reg(BuiltInRegistries.ITEM, "hammer", new HammerItem());
    public static final Supplier<CladdingItem> CLADDING = reg(BuiltInRegistries.ITEM, "cladding", new CladdingItem());

    public static final Supplier<BlockEntityType<SawbenchTE>> SAWBENCH_TE = reg(BuiltInRegistries.BLOCK_ENTITY_TYPE, "sawbench",
        BlockEntityType.Builder.of(SawbenchTE::new, SAWBENCH.get()).build(null));
    public static final Supplier<BlockEntityType<ShapeTE>> SHAPE_TE = reg(BuiltInRegistries.BLOCK_ENTITY_TYPE, "shape",
        BlockEntityType.Builder.of(ShapeTE::new, SHAPE.get()).build(null));

    public static final Supplier<MenuType<SawbenchMenu>> SAWBENCH_MENU = reg(BuiltInRegistries.MENU, "sawbench",
        new ExtendedScreenHandlerType<>(SawbenchMenu::fromNetwork));

    public static final Supplier<CreativeModeTab> TAB = reg(BuiltInRegistries.CREATIVE_MODE_TAB, "main", FabricItemGroup.builder()
        .title(ModTab.TITLE)
        .icon(ModTab::icon)
        .displayItems(ModTab::fill)
        .build());

    @Override
    public void onInitialize() {
        // Nothing else: the static fields above did the registration.
    }

    /** Opens the sawbench screen; the client menu reads the position back (SawbenchMenu.fromNetwork). */
    public static void openSawbench(ServerPlayer player, SawbenchTE te) {
        player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayer p, FriendlyByteBuf buf) {
                buf.writeBlockPos(te.getBlockPos());
            }

            @Override
            public Component getDisplayName() {
                return te.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
                return te.createMenu(id, inv, p);
            }
        });
    }
}
