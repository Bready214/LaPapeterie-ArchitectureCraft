//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape block entity
//------------------------------------------------------------------------------
package gcewing.architecture;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

public class ShapeTE extends BlockEntity {

    public static final ModelProperty<ShapeTE> TE_PROPERTY = new ModelProperty<>();

    public Shape shape = Shape.RoofTile;
    public BlockState baseBlockState = Blocks.OAK_PLANKS.defaultBlockState();
    public BlockState secondaryBlockState;
    public int disabledConnections;
    private byte offsetX;
    public byte side, turn;

    private VoxelShape outlineShape, collisionShape;

    public ShapeTE(BlockPos pos, BlockState state) {
        super(ArchitectureCraft.SHAPE_TE.get(), pos, state);
    }

    public static ShapeTE get(BlockGetter world, BlockPos pos) {
        if (world != null) {
            BlockEntity te = world.getBlockEntity(pos);
            if (te instanceof ShapeTE)
                return (ShapeTE) te;
        }
        return null;
    }

    public double getOffsetX() {
        return offsetX * (1 / 16.0);
    }

    public void setOffsetX(double value) {
        offsetX = (byte) (16 * value);
    }

    public void setSide(int side) {
        this.side = (byte) side;
    }

    public void setTurn(int turn) {
        this.turn = (byte) turn;
    }

    //------------------------------------------------------------------------------

    public Trans3 localToGlobalRotation() {
        return localToGlobalTransformation(Vector3.zero);
    }

    public Trans3 localToGlobalTransformation() {
        return localToGlobalTransformation(Vector3.blockCenter(worldPosition));
    }

    public Trans3 localToGlobalTransformation(Vector3 origin) {
        int s = side < 0 || side > 5 ? 0 : side;
        return Trans3.sideTurn(origin, s, turn & 3).translate(getOffsetX(), 0, 0);
    }

    public Direction globalFace(Direction face) {
        return localToGlobalRotation().t(face);
    }

    public Direction localFace(Direction face) {
        return localToGlobalRotation().it(face);
    }

    //------------------------------------------------------------------------------

    public boolean connectionIsEnabledGlobal(Direction dir) {
        return (disabledConnections & (1 << dir.ordinal())) == 0;
    }

    public void setConnectionEnabledGlobal(Direction dir, boolean state) {
        int bit = 1 << dir.ordinal();
        if (state)
            disabledConnections &= ~bit;
        else
            disabledConnections |= bit;
        markBlockChanged();
    }

    public void toggleConnectionGlobal(Direction dir) {
        boolean newState = !connectionIsEnabledGlobal(dir);
        setConnectionEnabledGlobal(dir, newState);
        ShapeTE nte = getNeighbourGlobal(dir);
        if (nte != null)
            nte.setConnectionEnabledGlobal(dir.getOpposite(), newState);
    }

    public ShapeTE getNeighbourGlobal(Direction dir) {
        return ShapeTE.get(level, worldPosition.relative(dir));
    }

    public ShapeTE getConnectedNeighbourGlobal(Direction dir) {
        if (level != null) {
            if (connectionIsEnabledGlobal(dir)) {
                ShapeTE nte = getNeighbourGlobal(dir);
                if (nte != null && nte.connectionIsEnabledGlobal(dir.getOpposite()))
                    return nte;
            }
        }
        return null;
    }

    //------------------------------------------------------------------------------

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        readShapeFromNBT(nbt);
        secondaryBlockState = readState(nbt, "Block2");
        offsetX = nbt.getByte("offsetX");
        side = nbt.getByte("side");
        turn = nbt.getByte("turn");
        invalidateShapes();
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        writeShapeToNBT(nbt);
        if (secondaryBlockState != null)
            nbt.put("Block2", NbtUtils.writeBlockState(secondaryBlockState));
        if (offsetX != 0)
            nbt.putByte("offsetX", offsetX);
        nbt.putByte("side", side);
        nbt.putByte("turn", turn);
    }

    public void readFromItemStack(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null)
            readShapeFromNBT(tag);
    }

    protected void readShapeFromNBT(CompoundTag nbt) {
        shape = Shape.forId(nbt.getInt("Shape"));
        baseBlockState = readState(nbt, "BaseBlock");
        if (baseBlockState == null)
            baseBlockState = Blocks.OAK_PLANKS.defaultBlockState();
        disabledConnections = nbt.getInt("Disconnected");
    }

    protected void writeShapeToNBT(CompoundTag nbt) {
        if (shape != null) {
            nbt.putInt("Shape", shape.id);
            nbt.put("BaseBlock", NbtUtils.writeBlockState(baseBlockState));
        }
        if (disabledConnections != 0)
            nbt.putInt("Disconnected", disabledConnections);
    }

    public static BlockState readState(CompoundTag nbt, String key) {
        if (nbt.contains(key, 10)) {
            BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), nbt.getCompound(key));
            if (!state.isAir())
                return state;
        }
        return null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null)
            load(pkt.getTag());
        refreshClient();
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
        refreshClient();
    }

    protected void refreshClient() {
        requestModelDataUpdate();
        if (level != null && level.isClientSide)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8);
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(TE_PROPERTY, this).build();
    }

    public void markBlockChanged() {
        setChanged();
        invalidateShapes();
        if (level != null) {
            if (level.isClientSide)
                refreshClient();
            else
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    //------------------------------------------------------------------------------

    public void invalidateShapes() {
        outlineShape = null;
        collisionShape = null;
    }

    public VoxelShape getShape(boolean forCollision) {
        VoxelShape result = forCollision ? collisionShape : outlineShape;
        if (result == null) {
            List<AABB> list = new ArrayList<>();
            try {
                Trans3 t = localToGlobalTransformation(Vector3.blockCenter);
                shape.kind.addCollisionBoxesToList(this, level, worldPosition, getBlockState(),
                    forCollision ? Boolean.TRUE : null, t, list);
            }
            catch (Exception e) {
                list.clear();
            }
            result = Utils.shapeOfBoxes(list);
            if (forCollision)
                collisionShape = result;
            else
                outlineShape = result;
        }
        return result;
    }

    //------------------------------------------------------------------------------

    public void onChiselUse(Player player, Direction face, Vec3 click) {
        shape.kind.onChiselUse(this, player, face, hitVec(click));
    }

    public void onHammerUse(Player player, Direction face, Vec3 click) {
        shape.kind.onHammerUse(this, player, face, hitVec(click));
    }

    protected Vector3 hitVec(Vec3 click) {
        return new Vector3(click.x - worldPosition.getX() - 0.5, click.y - worldPosition.getY() - 0.5,
            click.z - worldPosition.getZ() - 0.5);
    }

    public boolean applySecondaryMaterial(ItemStack stack, Player player) {
        BlockState materialState = null;
        Item item = stack.getItem();
        if (item instanceof CladdingItem && shape.kind.acceptsCladding())
            materialState = CladdingItem.blockStateFromStack(stack);
        else if (item instanceof BlockItem) {
            BlockState state = ((BlockItem) item).getBlock().defaultBlockState();
            if (shape.kind.isValidSecondaryMaterial(state))
                materialState = state;
        }
        if (materialState != null) {
            if (secondaryBlockState == null) {
                if (level != null && !level.isClientSide) {
                    setSecondaryMaterial(materialState);
                    if (!player.getAbilities().instabuild)
                        stack.shrink(1);
                }
            }
            return true;
        }
        return false;
    }

    public void setSecondaryMaterial(BlockState state) {
        secondaryBlockState = state;
        markBlockChanged();
    }

    public ItemStack newItemStack(int size) {
        return shape.kind.newStack(shape, baseBlockState, size);
    }
}
