package sciwhiz12.voxeltools.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import sciwhiz12.voxeltools.VxConfig;
import sciwhiz12.voxeltools.VxTags;
import sciwhiz12.voxeltools.util.PermissionUtil;

import java.util.Collections;

import static java.util.Objects.requireNonNull;

public class ChainsawItem extends Item implements ILeftClicker.OnBlock {
    public ChainsawItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickBlock(Player player, Level world, InteractionHand hand, BlockPos pos, Direction face) {
        if (player.isEffectiveAi() && PermissionUtil.checkForPermission(player)) {
            for (BlockPos targetPos : getDestroyRadius(VxConfig.SERVER.chainsawCutRadius.get(), pos)) {
                if (requireNonNull(ForgeRegistries.BLOCKS.tags()).getTag(VxTags.TREE_MATTER)
                        .contains(player.level.getBlockState(targetPos).getBlock())) {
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
        Level world = context.getLevel();
        Player player = context.getPlayer();
        if (!world.isClientSide && player != null && PermissionUtil.checkForPermission(player)) {
            ServerLevel serverWorld = (ServerLevel) world;

            if (!player.isCrouching()) {
                for (BlockPos targetPos : getDestroyRadius(VxConfig.SERVER.chainsawCleanRadius.get(), context.getClickedPos())) {
                    if (requireNonNull(ForgeRegistries.BLOCKS.tags()).getTag(VxTags.VEGETATION)
                            .contains(world.getBlockState(targetPos).getBlock())) {
                        world.setBlockAndUpdate(targetPos, Blocks.AIR.defaultBlockState());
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
