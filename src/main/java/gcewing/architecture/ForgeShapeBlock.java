//------------------------------------------------------------------------------
//   ArchitectureCraft - Shape block, Forge per-position sound and blast resistance
//------------------------------------------------------------------------------
package gcewing.architecture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public class ForgeShapeBlock extends ShapeBlock {

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        BlockState base = getBaseBlockState(level, pos);
        if (base != null && !(base.getBlock() instanceof ShapeBlock))
            return base.getExplosionResistance(level, pos, explosion);
        return super.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
        BlockState base = getBaseBlockState(level, pos);
        if (base != null && !(base.getBlock() instanceof ShapeBlock))
            return base.getSoundType();
        return super.getSoundType(state, level, pos, entity);
    }
}
