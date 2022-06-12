package sciwhiz12.voxeltools.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import sciwhiz12.voxeltools.util.PermissionUtil;

import static net.minecraft.network.chat.Component.*;

public class DooplicatorItem extends Item {
    public DooplicatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.isClientSide && player != null && PermissionUtil.checkForPermission(player)) {
            BlockState state = level.getBlockState(context.getClickedPos());
            Item i = state.getBlock().asItem();
            ItemStack stack = new ItemStack(state.getBlock().asItem());
            stack.setCount(stack.getMaxStackSize());
            if (player.getInventory().add(stack)) {
                player.displayClientMessage(translatable("status.voxeltools.dooplicator.dooped",
                        literal(String.valueOf(stack.getMaxStackSize()))
                                .withStyle(ChatFormatting.DARK_PURPLE),
                        translatable(state.getBlock().getDescriptionId()).withStyle(ChatFormatting.GREEN))
                        .withStyle(ChatFormatting.BLUE), false);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
