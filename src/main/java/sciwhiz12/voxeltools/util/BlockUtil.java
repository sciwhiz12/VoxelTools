package sciwhiz12.voxeltools.util;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map.Entry;
import java.util.function.BiPredicate;

public class BlockUtil {
    public static final String TAG_ID_STOREDBLOCK = "StoredBlock";

    public static String toStringFromState(BlockState state) {
        StringBuilder str = new StringBuilder();
        str.append("[");
        boolean first = true;
        ImmutableMap<Property<?>, Comparable<?>> immutablemap = state.getValues();
        if (!immutablemap.isEmpty()) {
            for (Entry<Property<?>, Comparable<?>> entry : immutablemap.entrySet()) {
                if (!first) str.append(",");
                first = false;
                Property<?> prop = entry.getKey();
                str.append(prop.getName());
                str.append("=");
                str.append(getName(prop, entry.getValue()));
            }
        }
        return str.append("]").toString();
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> String getName(Property<T> prop, Comparable<?> val) {
        return prop.getName((T) val);
    }

    public static HitResult rangedRayTrace(Level worldIn, Player player, ClipContext.Fluid fluidMode,
            double range) {
        float f = player.getXRot();
        float f1 = player.getYRot();
        Vec3 vec3d = player.getEyePosition(1.0F);
        float f2 = Mth.cos(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
        float f3 = Mth.sin(-f1 * ((float) Math.PI / 180F) - (float) Math.PI);
        float f4 = -Mth.cos(-f * ((float) Math.PI / 180F));
        float f5 = Mth.sin(-f * ((float) Math.PI / 180F));
        float f6 = f3 * f4;
        float f7 = f2 * f4;
        Vec3 vec3d1 = vec3d.add((double) f6 * range, (double) f5 * range, (double) f7 * range);
        return worldIn
                .clip(new ClipContext(vec3d, vec3d1, ClipContext.Block.OUTLINE, fluidMode, player));
    }

    /**
     * Moves a block in the world.
     *
     * @param world        The world where the move takes place
     * @param origin       The position of the original block
     * @param target       The target position
     * @param allowMove    A {@link BiPredicate} on whether to perform the move
     *                     operation
     * @param deleteOrigin A {@link BiPredicate} on whether to delete the original
     *                     block
     * @return Whether the move operation was successful
     */
    public static boolean moveBlock(Level world, BlockPos origin, BlockPos target,
            BiPredicate<LevelReader, BlockPos> allowMove, BiPredicate<LevelReader, BlockPos> deleteOrigin) {
        boolean moveSuccess = false;
        if (allowMove.test(world, target)) {
            BlockState originState = world.getBlockState(origin);
            BlockEntity originTile = world.getBlockEntity(origin);

            moveSuccess = world.setBlock(target, originState, Block.UPDATE_ALL);

            if (moveSuccess) {
                if (deleteOrigin.test(world, origin)) {
                    world.setBlock(origin, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    if (originTile != null) { world.removeBlockEntity(origin); }
                }
                if (originTile != null) {
                    final CompoundTag originData = originTile.saveWithFullMetadata();
                    originData.putInt("x", target.getX());
                    originData.putInt("y", target.getX());
                    originData.putInt("z", target.getX());
                    final BlockEntity newTile = BlockEntity.loadStatic(target, originState, originData);
                    if (newTile != null) {
                        world.setBlockEntity(newTile);
                    }
                }
                world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, target, Block.getId(originState));
            }
        }
        return moveSuccess;
    }
}
