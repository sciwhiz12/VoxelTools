package sciwhiz12.voxeltools.util;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiPredicate;

public class BlockUtil {
    public static String toStringFromState(BlockState state) {
        final String serializedState = BlockStateParser.serialize(state);
        final int stateStart = serializedState.indexOf('[');
        if (stateStart == -1) return "[]"; // Empty state
        return serializedState.substring(stateStart);
    }

    public static HitResult rangedRayTrace(Level worldIn, Player player, ClipContext.Fluid fluidMode,
            double range) {
        // See Entity#pick
        Vec3 startVector = player.getEyePosition(1.0F);
        Vec3 viewVector = player.getViewVector(1.0F);
        Vec3 endVector = startVector.add(viewVector.x * range, viewVector.y * range, viewVector.z * range);
        return worldIn.clip(new ClipContext(startVector, endVector, ClipContext.Block.OUTLINE, fluidMode, player));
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
