package gcewing.architecture;

import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

public class Utils {

    public static int turnToFace(net.minecraft.core.Direction local, net.minecraft.core.Direction global) {
        return (turnToFaceEast(local) - turnToFaceEast(global)) & 3;
    }

    public static int turnToFaceEast(net.minecraft.core.Direction f) {
        switch (f) {
            case SOUTH: return 1;
            case WEST: return 2;
            case NORTH: return 3;
            default: return 0;
        }
    }

    public static AABB unionOfBoxes(List<AABB> list) {
        AABB box = list.get(0);
        for (int i = 1; i < list.size(); i++)
            box = box.minmax(list.get(i));
        return box;
    }

    public static VoxelShape shapeOfBoxes(List<AABB> list) {
        if (list.isEmpty())
            return Shapes.block();
        VoxelShape result = Shapes.empty();
        for (AABB b : list) {
            if (b.getXsize() < 1e-4 || b.getYsize() < 1e-4 || b.getZsize() < 1e-4)
                b = b.inflate(1e-3);
            result = Shapes.joinUnoptimized(result, Shapes.create(b), BooleanOp.OR);
        }
        return result.optimize();
    }
}
