package sciwhiz12.voxeltools.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import sciwhiz12.voxeltools.item.ILeftClicker;

import java.util.function.Supplier;

public class LeftClickEmptyPacket {
    protected InteractionHand hand;

    public LeftClickEmptyPacket(final InteractionHand hand) {
        this.hand = hand;
    }

    public static void encode(LeftClickEmptyPacket pkt, FriendlyByteBuf buf) {
        buf.writeEnum(pkt.hand);
    }

    public static LeftClickEmptyPacket decode(FriendlyByteBuf buf) {
        return new LeftClickEmptyPacket(buf.readEnum(InteractionHand.class));
    }

    public static void handlePacket(LeftClickEmptyPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            ItemStack stack = player.getItemInHand(pkt.hand);
            if (stack != null && !stack.isEmpty()) {
                Item item = stack.getItem();
                if (item instanceof ILeftClicker.OnEmpty) {
                    ILeftClicker.OnEmpty tool = (ILeftClicker.OnEmpty) item;
                    tool.onLeftClickEmpty(player, player.level, pkt.hand);
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
