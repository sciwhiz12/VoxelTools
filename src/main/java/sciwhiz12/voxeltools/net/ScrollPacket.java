package sciwhiz12.voxeltools.net;

import net.minecraft.network.FriendlyByteBuf;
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

    public static void encode(ScrollPacket pkt, FriendlyByteBuf buf) {
        buf.writeEnum(pkt.hand);
        buf.writeDouble(pkt.scrollDelta);
    }

    public static ScrollPacket decode(FriendlyByteBuf buf) {
        return new ScrollPacket(buf.readEnum(InteractionHand.class), buf.readDouble());
    }

    public static void handlePacket(ScrollPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ItemStack stack = ctx.get().getSender().getItemInHand(pkt.hand);
            if (stack.getItem() instanceof IScrollListener) {
                ((IScrollListener) stack.getItem()).onScroll(stack, ctx.get().getSender(), pkt.scrollDelta);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
