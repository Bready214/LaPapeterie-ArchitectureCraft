//------------------------------------------------------------------------------
//   ArchitectureCraft - Main (port 1.20.1 / Forge 47)
//   Original mod by gcewing (Greg Ewing), MIT licence.
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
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
    public static final RegistryObject<ShapeBlock> SHAPE = BLOCKS.register("shape", ShapeBlock::new);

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
        () -> BlockEntityType.Builder.of(ShapeTE::new, SHAPE.get()).build(null));

    public static final RegistryObject<MenuType<SawbenchMenu>> SAWBENCH_MENU = MENUS.register("sawbench",
        () -> IForgeMenuType.create(SawbenchMenu::fromNetwork));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.architecturecraft"))
        .icon(() -> new ItemStack(SAWBENCH_ITEM.get()))
        .displayItems((params, out) -> {
            out.accept(SAWBENCH_ITEM.get());
            out.accept(SAWBLADE.get());
            out.accept(LARGE_PULLEY.get());
            out.accept(CHISEL.get());
            out.accept(HAMMER.get());
            java.util.Set<Shape> seen = new java.util.HashSet<>();
            for (ShapePage page : SawbenchTE.pages)
                for (Shape shape : page.shapes)
                    if (seen.add(shape))
                        out.accept(shape.kind.newStack(shape, Blocks.OAK_PLANKS.defaultBlockState(), 1));
        })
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
}
