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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import sciwhiz12.voxeltools.util.PermissionUtil;

public class JackhammerItem extends Item implements ILeftClicker.OnBlock {
    public JackhammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickBlock(Player player, Level world, InteractionHand hand, BlockPos pos, Direction face) {
        if (player.isEffectiveAi() && PermissionUtil.checkForPermission(player)) {
            player.level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos,
                    Block.getId(player.level.getBlockState(pos)));
            player.level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {
        return true;
    }

    public boolean canAttackBlock(BlockState state, Level worldIn, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (!world.isClientSide && PermissionUtil.checkForPermission(context.getPlayer())) {
            BlockPos pos = context.getClickedPos();
            world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos,
                    Block.getId(context.getPlayer().level.getBlockState(pos)));
            world.setBlock(pos, Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
