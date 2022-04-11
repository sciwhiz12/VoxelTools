package sciwhiz12.voxeltools.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import sciwhiz12.voxeltools.item.ILeftClicker;

import java.util.function.Supplier;

public class LeftClickEmptyPacket {
    private final InteractionHand hand;

    public LeftClickEmptyPacket(final InteractionHand hand) {
        this.hand = hand;
    }

    public LeftClickEmptyPacket(final FriendlyByteBuf buf) {
        this.hand = buf.readEnum(InteractionHand.class);
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeEnum(this.hand);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            final ServerPlayer player = ctx.get().getSender();
            if (player == null) return;

            final ItemStack stack = player.getItemInHand(this.hand);
            if (!stack.isEmpty() && stack.getItem() instanceof ILeftClicker.OnEmpty item) {
                item.onLeftClickEmpty(player, player.level, this.hand);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
