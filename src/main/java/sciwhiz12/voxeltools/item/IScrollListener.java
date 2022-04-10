package sciwhiz12.voxeltools.item;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IScrollListener {
    /**
     * Client only method; only called on client-side
     *
     * @return whether to cancel the scroll event and send a packet to server
     */
    boolean shouldSendScrollEvent(LocalPlayer player, double scrollDelta);

    void onScroll(ItemStack stack, Player entity, double scrollDelta);
}
