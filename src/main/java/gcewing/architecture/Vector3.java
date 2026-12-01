//------------------------------------------------------------------------------------------------
//
//   Greg's Mod Base for 1.10 - 3D Vector
//
//------------------------------------------------------------------------------------------------

package gcewing.architecture;

import net.minecraft.core.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.resources.*;
import com.google.gson.*;
import java.io.*;
import gcewing.architecture.BaseModClient.*;

import static java.lang.Math.*;

public class Vector3 {

    public static Vector3 zero = new Vector3(0, 0, 0);
    public static Vector3 blockCenter = new Vector3(0.5, 0.5, 0.5);

    public static Vector3 unitX = new Vector3(1, 0, 0);
    public static Vector3 unitY = new Vector3(0, 1, 0);
    public static Vector3 unitZ = new Vector3(0, 0, 1);
    
    public static Vector3 unitNX = new Vector3(-1, 0, 0);
    public static Vector3 unitNY = new Vector3(0, -1, 0);
    public static Vector3 unitNZ = new Vector3(0, 0, -1);
    
    public static Vector3 unitPYNZ = new Vector3(0, 0.707, -0.707);
    public static Vector3 unitPXPY = new Vector3(0.707, 0.707, 0);
    public static Vector3 unitPYPZ = new Vector3(0, 0.707, 0.707);
    public static Vector3 unitNXPY = new Vector3(-0.707, 0.707, 0);
    
    public static Vector3 blockCenter(double x, double y, double z) {
        return blockCenter.add(x, y, z);
    }

    public static Vector3 blockCenter(BlockPos pos) {
        return blockCenter.add(pos);
    }

    double x, y, z;

    public double x() {return x;}
    public double y() {return y;}
    public double z() {return z;}
    
    public Vector3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    
    public Vector3(Vec3 v) {
        this(v.x, v.y, v.z);
    }

    public Vector3(Vec3i v) {
        this(v.getX(), v.getY(), v.getZ());
    }
    
    public Vector3(Direction f) {
        this(getDirectionVec(f));
    }
    
    public Vec3i toVec3i() {
        return new Vec3i((int)x, (int)y, (int)z);
    }
    
    public String toString() {
        return String.format("(%.3f,%.3f,%.3f)", x, y, z);
    }
    
    public Vector3 add(double x, double y, double z) {
        return new Vector3(this.x + x, this.y + y, this.z + z);
    }
    
    public Vector3 add(Vector3 v) {
        return add(v.x, v.y, v.z);
    }
    
    public Vector3 add(BlockPos pos) {
        return add(pos.getX(), pos.getY(), pos.getZ());
    }
    
    public Vector3 sub(double x, double y, double z) {
        return new Vector3(this.x - x, this.y - y, this.z - z);
    }
    
    public Vector3 sub(Vector3 v) {
        return sub(v.x, v.y, v.z);
    }
    
    public static Vector3 sub(double[] u, double[] v) {
        return new Vector3(u[0] - v[0], u[1] - v[1], u[2] - v[2]);
    }
    
    public Vector3 mul(double c) {
        return new Vector3(c * x, c * y, c * z);
    }
    
    public double dot(Vector3 v) {
        return dot(v.x, v.y, v.z);
    }
    
    public double dot(double[] v) {
        return dot(v[0], v[1], v[2]);
    }
    
    public double dot(Direction f) {
        Vec3i v = getDirectionVec(f);
        return dot(v.getX(), v.getY(), v.getZ());
    }
    
    public double dot(double vx, double vy, double vz) {
        return x * vx + y * vy + z * vz;
    }
    
    public Vector3 cross(Vector3 v) {
        return new Vector3(
            y * v.z - z * v.y,
            z * v.x - x * v.z,
            x * v.y - y * v.x);
    }
    
    public Vector3 min(Vector3 v) {
        return new Vector3(Math.min(x, v.x), Math.min(y, v.y), Math.min(z, v.z));
    }

    public Vector3 max(Vector3 v) {
        return new Vector3(Math.max(x, v.x), Math.max(y, v.y), Math.max(z, v.z));
    }
    
    public double length() {
        return Math.sqrt(x * x + y * y + z * z);
    }
    
    public double distance(Vector3 v) {
        double dx = x - v.x, dy = y - v.y, dz = z - v.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
    
    public static Vector3 unit(Vector3 v) {
        return v.mul(1/v.length());
    }
    
    public static Vector3 average(Vector3... va) {
        double x = 0, y = 0, z = 0;
        for (Vector3 v : va) {
            x += v.x; y += v.y; z += v.z;
        }
        int n = va.length;
        return new Vector3(x / n, y / n, z / n);
    }

    public static Vector3 average(double[]... va) {
        double x = 0, y = 0, z = 0;
        for (double[] v : va) {
            x += v[0]; y += v[1]; z += v[2];
        }
        int n = va.length;
        return new Vector3(x / n, y / n, z / n);
    }

    public int floorX() {
        return (int)Math.floor(x);
    }

    public int floorY() {
        return (int)Math.floor(y);
    }

    public int floorZ() {
        return (int)Math.floor(z);
    }

    public int roundX() {
        return (int)Math.round(x);
    }

    public int roundY() {
        return (int)Math.round(y);
    }

    public int roundZ() {
        return (int)Math.round(z);
    }

    public Direction facing() {
        return facing(x, y, z);
    }
    
    public BlockPos blockPos() {
        return new BlockPos(floorX(), floorY(), floorZ());
    }
    
    // Normals at 45 degrees are biased towards UP or DOWN.
    // In 1.8 this is important for item lighting in inventory to work well.
    
    public static Direction facing(double dx, double dy, double dz) {
        double ax = abs(dx), ay = abs(dy), az = abs(dz);
        if (ay >= ax && ay >= az)
            return dy < 0 ? Direction.DOWN : Direction.UP;
        else if (ax >= az)
            return dx < 0 ? Direction.WEST : Direction.EAST;
        else
            return dz < 0 ? Direction.NORTH : Direction.SOUTH;
    }

    public static Vector3[] faceBasis(Direction f) {
        return faceBases[f.ordinal()];
    }
    
    public static Vector3[][] faceBases = {
        {unitX, unitZ}, // DOWN
        {unitX, unitNZ}, // UP
        {unitNX, unitY}, // NORTH
        {unitX, unitY}, // SOUTH
        {unitZ, unitY}, // WEST
        {unitNZ, unitY}, // EAST
    };
    
    // Workaround for Direction.getDirectionVec being client-side only
    
    public static Vec3i[] directionVec = {
        new Vec3i(0, -1, 0),
        new Vec3i(0, 1, 0),
        new Vec3i(0, 0, -1),
        new Vec3i(0, 0, 1),
        new Vec3i(-1, 0, 0),
        new Vec3i(1, 0, 0)
    };
    
    public static Vec3i getDirectionVec(Direction f) {
        return directionVec[f.ordinal()];
    }

}
