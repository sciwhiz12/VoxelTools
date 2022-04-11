package sciwhiz12.voxeltools.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import sciwhiz12.voxeltools.item.IScrollListener;

import java.util.function.Supplier;

public class ScrollPacket {
    private final InteractionHand hand;
    private final double scrollDelta;

    public ScrollPacket(final InteractionHand hand, final double scrollDelta) {
        this.hand = hand;
        this.scrollDelta = scrollDelta;
    }

    public ScrollPacket(final FriendlyByteBuf buf) {
        this.hand = buf.readEnum(InteractionHand.class);
        this.scrollDelta = buf.readDouble();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(this.hand);
        buf.writeDouble(this.scrollDelta);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            final ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            final ItemStack stack = player.getItemInHand(this.hand);
            if (stack.getItem() instanceof IScrollListener item) {
                item.onScroll(stack, player, this.scrollDelta);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
