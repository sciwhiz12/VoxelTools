package sciwhiz12.voxeltools.util;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.server.permission.PermissionAPI;
import sciwhiz12.voxeltools.VoxelTools;
import sciwhiz12.voxeltools.VxConfig;

public class PermissionUtil {
    public static boolean hasPermission(Player player) {
        return VxConfig.SERVER.enableItems.get() && player instanceof ServerPlayer serverPlayer &&
                PermissionAPI.getPermission(serverPlayer, VoxelTools.ITEM_USE_PERMISSION);
    }

    public static boolean checkForPermission(Player player) {
        if (!VxConfig.SERVER.enableItems.get()) {
            if (!player.getLevel().isClientSide() && player.acceptsFailure() && player.acceptsSuccess()) {
                player.sendMessage(new TranslatableComponent("error.voxeltools.disabled").withStyle(ChatFormatting.RED),
                        Util.NIL_UUID);
            }
            return false;
        } else if (player instanceof ServerPlayer serverPlayer && !PermissionAPI.getPermission(serverPlayer, VoxelTools.ITEM_USE_PERMISSION)) {
            if (!player.getLevel().isClientSide() && player.acceptsFailure() && player.acceptsSuccess()) {
                player.sendMessage(
                        new TranslatableComponent("error.voxeltools.no_permission").withStyle(ChatFormatting.RED),
                        Util.NIL_UUID);
            }
            return false;
        }
        return true;
    }
}
