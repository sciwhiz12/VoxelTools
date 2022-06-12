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
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import sciwhiz12.voxeltools.util.BlockUtil;
import sciwhiz12.voxeltools.util.PermissionUtil;

import java.util.Objects;

public class SledgeItem extends Item implements ILeftClicker.OnBlock {
    public SledgeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickBlock(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) {
        if (!level.isClientSide() && PermissionUtil.checkForPermission(player)) {
            BlockPos target = pos.relative(direction.getOpposite());
            BlockUtil.moveBlock(level, pos, target, (w, p) -> player.isCrouching() || w.isEmptyBlock(p) || w.getBlockState(p)
                    .getBlock() instanceof LiquidBlock, (w, p) -> true);
        }
    }

    @Override
    public boolean onBlockStartBreak(ItemStack stack, BlockPos pos, Player player) {
        return true;
    }

    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide && PermissionUtil.checkForPermission(Objects.requireNonNull(player))) {
            BlockPos pos = context.getClickedPos();
            BlockPos target = pos.relative(context.getClickedFace());
            BlockUtil.moveBlock(level, pos, target, (w, p) -> player.isCrouching() || w.isEmptyBlock(p) || w.getBlockState(p)
                    .getBlock() instanceof LiquidBlock, (w, p) -> true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
