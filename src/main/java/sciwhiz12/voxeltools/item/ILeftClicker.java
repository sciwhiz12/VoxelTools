package sciwhiz12.voxeltools.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface ILeftClicker {
    interface OnEmpty extends ILeftClicker {
        void onLeftClickEmpty(Player player, Level world, InteractionHand hand);
    }

    interface OnBlock extends ILeftClicker {
        void onLeftClickBlock(Player player, Level world, InteractionHand hand, BlockPos pos, Direction face);
    }

    interface OnBoth extends OnEmpty, OnBlock {}
}
