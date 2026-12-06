//------------------------------------------------------------------------------
//   ArchitectureCraft - Sawbench block entity
//------------------------------------------------------------------------------
package gcewing.architecture;

import static gcewing.architecture.Shape.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class SawbenchTE extends BlockEntity implements Container, MenuProvider {

    final public static int materialSlot = 0;
    final public static int resultSlot = 1;

    public static ShapePage[] pages = {
        new ShapePage("Roofing",
            RoofTile, RoofOuterCorner, RoofInnerCorner,
            RoofRidge, RoofSmartRidge, RoofValley,
            RoofSmartValley, RoofOverhang, RoofOverhangOuterCorner,
            RoofOverhangInnerCorner, RoofOverhangGableLH, RoofOverhangGableRH,
            RoofOverhangGableEndLH, RoofOverhangGableEndRH, RoofOverhangRidge,
            RoofOverhangValley, BevelledOuterCorner, BevelledInnerCorner),
        new ShapePage("Rounded",
            Cylinder, CylinderHalf, CylinderQuarter, CylinderLargeQuarter, AnticylinderLargeQuarter,
            Pillar, Post, Pole, SphereFull, SphereHalf,
            SphereQuarter, SphereEighth, SphereEighthLarge, SphereEighthLargeRev),
        new ShapePage("Classical",
            PillarBase, Pillar, DoricCapital, DoricTriglyph, DoricTriglyphCorner, DoricMetope,
            IonicCapital, CorinthianCapital, Architrave, ArchitraveCorner, CorniceLH, CorniceRH,
            CorniceEndLH, CorniceEndRH, CorniceRidge, CorniceValley, CorniceBottom),
        new ShapePage("Window",
            WindowFrame, WindowCorner, WindowMullion),
        new ShapePage("Arches",
            ArchD1, ArchD2, ArchD3A, ArchD3B, ArchD3C, ArchD4A, ArchD4B, ArchD4C),
        new ShapePage("Railings",
            BalustradePlain, BalustradePlainOuterCorner, BalustradePlainInnerCorner,
            BalustradePlainWithNewel, BalustradePlainEnd,
            BanisterPlainTop, BanisterPlain, BanisterPlainBottom, BanisterPlainEnd, BanisterPlainInnerCorner,
            BalustradeFancy, BalustradeFancyCorner, BalustradeFancyWithNewel, BalustradeFancyNewel,
            BanisterFancyTop, BanisterFancy, BanisterFancyBottom, BanisterFancyEnd, BanisterFancyNewelTall),
        new ShapePage("Other",
            CladdingSheet, Slab, Stairs, StairsOuterCorner, StairsInnerCorner),
    };

    protected final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
    public int selectedPage = 0;
    public int[] selectedSlots = new int[pages.length];
    public boolean pendingMaterialUsage = false; // Material for the stack in the result slot

    public SawbenchTE(BlockPos pos, BlockState state) {
        super(ArchitectureCraft.SAWBENCH_TE.get(), pos, state);
    }

    public Shape getSelectedShape() {
        if (selectedPage >= 0 && selectedPage < pages.length) {
            int slot = selectedSlots[selectedPage];
            if (slot >= 0 && slot < pages[selectedPage].size())
                return pages[selectedPage].get(slot);
        }
        return null;
    }

    protected boolean isServer() {
        return level != null && !level.isClientSide;
    }

    //------------------------------ Container ------------------------------

    @Override
    public int getContainerSize() {
        return 2;
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot == resultSlot)
            usePendingMaterial();
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        updateResultSlot();
        super.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot == resultSlot && pendingMaterialUsage) {
            items.set(resultSlot, ItemStack.EMPTY);
            pendingMaterialUsage = false;
            return ItemStack.EMPTY;
        }
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        updateResultSlot();
        super.setChanged();
    }

    @Override
    public void setChanged() {
        updateResultSlot();
        super.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == materialSlot;
    }

    //------------------------------ Logic ------------------------------

    public ItemStack usePendingMaterial() {
        ItemStack origMaterialStack = getItem(materialSlot).copy();
        if (pendingMaterialUsage) {
            pendingMaterialUsage = false;
            ContainerHelper.removeItem(items, materialSlot, materialMultiple());
        }
        return origMaterialStack;
    }

    public void setSelectedShape(int page, int slot) {
        if (page >= 0 && page < pages.length) {
            selectedPage = page;
            if (slot >= 0 && slot < pages[selectedPage].size()) {
                selectedSlots[selectedPage] = slot;
                setChanged();
                if (level != null)
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    }

    void updateResultSlot() {
        if (!isServer())
            return;
        ItemStack oldResult = getItem(resultSlot);
        if (oldResult.isEmpty() || pendingMaterialUsage) {
            ItemStack resultStack = makeResultStack();
            if (!ItemStack.matches(resultStack, oldResult))
                items.set(resultSlot, resultStack);
            pendingMaterialUsage = !resultStack.isEmpty();
        }
    }

    protected ItemStack makeResultStack() {
        Shape resultShape = getSelectedShape();
        if (resultShape != null) {
            ItemStack materialStack = getItem(materialSlot);
            if (!materialStack.isEmpty() && materialStack.getCount() >= materialMultiple()) {
                if (materialStack.getItem() instanceof BlockItem) {
                    Block materialBlock = ((BlockItem) materialStack.getItem()).getBlock();
                    if (isAcceptableMaterial(materialBlock)) {
                        BlockState state = materialBlock.defaultBlockState();
                        if (materialBlock instanceof SlabBlock && state.hasProperty(SlabBlock.TYPE))
                            state = state.setValue(SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.DOUBLE);
                        return resultShape.kind.newStack(resultShape, state, resultShape.itemsProduced);
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean isAcceptableMaterial(Block block) {
        if (block instanceof ShapeBlock || block instanceof SawbenchBlock)
            return false;
        if (block instanceof AbstractGlassBlock || block instanceof SlabBlock)
            return true;
        BlockState state = block.defaultBlockState();
        return state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)
            && !(block instanceof EntityBlock);
    }

    public int materialMultiple() {
        int factor = 1;
        ItemStack materialStack = getItem(materialSlot);
        if (!materialStack.isEmpty() && materialStack.getItem() instanceof BlockItem
            && ((BlockItem) materialStack.getItem()).getBlock() instanceof SlabBlock)
            factor = 2;
        Shape shape = getSelectedShape();
        if (shape != null)
            return factor * shape.materialUsed;
        return 0;
    }

    public int resultMultiple() {
        Shape shape = getSelectedShape();
        return shape != null ? shape.itemsProduced : 0;
    }

    //------------------------------ NBT ------------------------------

    @Override
    public void load(CompoundTag tc) {
        super.load(tc);
        items.clear();
        ContainerHelper.loadAllItems(tc, items);
        selectedPage = tc.getInt("Page");
        int[] ss = tc.getIntArray("Slots");
        for (int page = 0; page < pages.length; page++) {
            int slot = page < ss.length ? ss[page] : 0;
            selectedSlots[page] = slot >= 0 && slot < pages[page].size() ? slot : 0;
        }
        pendingMaterialUsage = tc.getBoolean("PMU");
    }

    @Override
    protected void saveAdditional(CompoundTag tc) {
        super.saveAdditional(tc);
        ContainerHelper.saveAllItems(tc, items);
        tc.putInt("Page", selectedPage);
        tc.putIntArray("Slots", selectedSlots);
        tc.putBoolean("PMU", pendingMaterialUsage);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tc = new CompoundTag();
        tc.putInt("Page", selectedPage);
        tc.putIntArray("Slots", selectedSlots);
        return tc;
    }

    // Forge extension (IForgeBlockEntity); vanilla/Fabric sync through load() instead.
    public void handleUpdateTag(CompoundTag tc) {
        selectedPage = tc.getInt("Page");
        int[] ss = tc.getIntArray("Slots");
        for (int page = 0; page < pages.length && page < ss.length; page++)
            selectedSlots[page] = ss[page];
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // Forge extension (IForgeBlockEntity).
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null)
            handleUpdateTag(pkt.getTag());
    }

    //------------------------------ MenuProvider ------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.architecturecraft.sawbench");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new SawbenchMenu(id, inv, this);
    }
}
