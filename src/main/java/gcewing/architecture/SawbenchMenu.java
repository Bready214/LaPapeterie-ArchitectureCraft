//------------------------------------------------------------------------------
//   ArchitectureCraft - Sawbench container
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SawbenchMenu extends AbstractContainerMenu {

    public static int guiWidth = 242;
    public static int guiHeight = 224;
    public static int inputSlotLeft = 12;
    public static int inputSlotTop = 19;
    public static int outputSlotLeft = 12;
    public static int outputSlotTop = 57;

    public final SawbenchTE te;
    protected Slot materialSlot, resultSlot;

    public static SawbenchMenu fromNetwork(int id, Inventory inv, FriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        return new SawbenchMenu(id, inv, (SawbenchTE) be);
    }

    public SawbenchMenu(int id, Inventory inv, SawbenchTE te) {
        super(ArchitectureCraft.SAWBENCH_MENU.get(), id);
        this.te = te;
        materialSlot = addSlot(new Slot(te, SawbenchTE.materialSlot, inputSlotLeft, inputSlotTop));
        resultSlot = addSlot(new Slot(te, SawbenchTE.resultSlot, outputSlotLeft, outputSlotTop) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        int x = 8, y = guiHeight - 81;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, 9 + row * 9 + col, x + col * 18, y + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, x + col * 18, y + 58));
    }

    @Override
    public boolean stillValid(Player player) {
        return te.stillValid(player);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        te.setSelectedShape(id / 100, id % 100);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem())
            return ItemStack.EMPTY;
        int playerStart = 2, playerEnd = slots.size();
        if (index == SawbenchTE.resultSlot) {
            ItemStack orig = slot.getItem().copy();
            ItemStack moving = orig.copy();
            if (!moveItemStackTo(moving, playerStart, playerEnd, true))
                return ItemStack.EMPTY;
            int moved = orig.getCount() - moving.getCount();
            if (moved > 0) {
                ItemStack taken = te.removeItem(SawbenchTE.resultSlot, moved);
                slot.onTake(player, taken);
            }
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();
        if (index == SawbenchTE.materialSlot) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, true))
                return ItemStack.EMPTY;
        }
        else if (!moveItemStackTo(stack, 0, 1, false))
            return ItemStack.EMPTY;
        if (stack.isEmpty())
            slot.set(ItemStack.EMPTY);
        else
            slot.setChanged();
        return result;
    }
}
