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
import net.minecraftforge.registries.ForgeRegistries;
import sciwhiz12.voxeltools.VxConfig;
import sciwhiz12.voxeltools.VxTags;
import sciwhiz12.voxeltools.util.PermissionUtil;

import static java.util.Objects.requireNonNull;

public class ShovelItem extends Item implements ILeftClicker.OnBlock {
    public ShovelItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickBlock(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) {
        if (player.isEffectiveAi() && PermissionUtil.checkForPermission(player)) {
            for (BlockPos targetPos : getDigRadius(pos)) {
                if (requireNonNull(ForgeRegistries.BLOCKS.tags()).getTag(VxTags.GROUND)
                        .contains(level.getBlockState(targetPos).getBlock())) {
                    level.setBlockAndUpdate(targetPos, Blocks.AIR.defaultBlockState());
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
        if (!level.isClientSide && player != null && PermissionUtil
                .checkForPermission(player) && VxConfig.SERVER.shovelFlattenRadius.get() != 0) {
            BlockPos pos = context.getClickedPos();
            if (player.isCrouching()) {
                for (BlockPos targetPos : getFlattenRadius(pos)) {
                    if (requireNonNull(ForgeRegistries.BLOCKS.tags()).getTag(VxTags.GROUND)
                            .contains(level.getBlockState(targetPos).getBlock())) {
                        level.setBlockAndUpdate(targetPos, Blocks.AIR.defaultBlockState());
                    }
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    private Iterable<BlockPos> getDigRadius(BlockPos origin) {
        int x = VxConfig.SERVER.shovelDigRadiusX.get();
        int y = VxConfig.SERVER.shovelDigRadiusY.get();
        int z = VxConfig.SERVER.shovelDigRadiusZ.get();
        BlockPos cornerOne = origin.offset(x, y, z);
        BlockPos cornerTwo = origin.offset(-x, -y, -z);
        return BlockPos.betweenClosed(cornerOne, cornerTwo);
    }

    private Iterable<BlockPos> getFlattenRadius(BlockPos origin) {
        int radius = VxConfig.SERVER.shovelFlattenRadius.get();
        int height = VxConfig.SERVER.shovelFlattenHeight.get();
        int offset = VxConfig.SERVER.shovelFlattenHeightOffset.get();
        BlockPos cornerOne = origin.offset(radius, offset, radius);
        BlockPos cornerTwo = origin.offset(-radius, offset + height, -radius);
        return BlockPos.betweenClosed(cornerOne, cornerTwo);
    }
}
