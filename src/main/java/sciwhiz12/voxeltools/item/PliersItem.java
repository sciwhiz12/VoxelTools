package sciwhiz12.voxeltools.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import sciwhiz12.voxeltools.util.BlockUtil;
import sciwhiz12.voxeltools.util.PermissionUtil;

public class PliersItem extends Item implements ILeftClicker.OnBlock {
    public PliersItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickBlock(Player player, Level world, InteractionHand hand, BlockPos pos, Direction face) {
        if (player.isEffectiveAi() && PermissionUtil.checkForPermission(player)) {
            BlockPos target = pos.relative(face.getOpposite());
            BlockUtil.moveBlock(world, pos, target, (w, p) -> player.isCrouching() || w.isEmptyBlock(p) || w.getBlockState(p)
                    .getBlock() instanceof LiquidBlock, (w, p) -> false);
        }
        return;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (!world.isClientSide && PermissionUtil.checkForPermission(context.getPlayer())) {
            BlockPos pos = context.getClickedPos();
            BlockPos target = pos.relative(context.getClickedFace());
            BlockUtil.moveBlock(world, pos, target,
                    (w, p) -> context.getPlayer().isCrouching() || w.isEmptyBlock(p) || w.getBlockState(p)
                            .getBlock() instanceof LiquidBlock, (w, p) -> false);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
