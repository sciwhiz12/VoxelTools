package sciwhiz12.voxeltools.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import sciwhiz12.voxeltools.VxConfig;
import sciwhiz12.voxeltools.VxTags;
import sciwhiz12.voxeltools.util.PermissionUtil;

import java.util.Collections;

public class ChainsawItem extends Item implements ILeftClicker.OnBlock {
    public ChainsawItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickBlock(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) {
        if (player.isEffectiveAi() && PermissionUtil.checkForPermission(player)) {
            for (BlockPos targetPos : getDestroyRadius(VxConfig.SERVER.chainsawCutRadius.get(), pos)) {
                if (player.level.getBlockState(targetPos).is(VxTags.TREE_MATTER)) {
                    player.level.setBlockAndUpdate(targetPos, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide && player != null && PermissionUtil.checkForPermission(player)) {
            if (!player.isCrouching()) {
                for (BlockPos targetPos : getDestroyRadius(VxConfig.SERVER.chainsawCleanRadius.get(), context.getClickedPos())) {
                    if (level.getBlockState(targetPos).is(VxTags.VEGETATION)) {
                        level.setBlockAndUpdate(targetPos, Blocks.AIR.defaultBlockState());
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    private Iterable<BlockPos> getDestroyRadius(int radius, BlockPos origin) {
        if (radius <= 0) { return Collections.emptyList(); }
        BlockPos cornerOne = origin.offset(radius, radius, radius);
        BlockPos cornerTwo = origin.offset(-radius, -radius, -radius);
        return BlockPos.betweenClosed(cornerOne, cornerTwo);
    }
}
