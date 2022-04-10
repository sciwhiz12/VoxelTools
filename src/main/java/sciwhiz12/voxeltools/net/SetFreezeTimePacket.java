package sciwhiz12.voxeltools.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import sciwhiz12.voxeltools.client.event.TimeInterceptor;

import java.util.function.Supplier;

/**
 * Server to client packet ONLY
 */
public class SetFreezeTimePacket {
    private final boolean freeze;
    private final long time;

    public SetFreezeTimePacket(final boolean freeze, final long freezeTime) {
        this.freeze = freeze;
        this.time = freezeTime;
    }

    public static void encode(SetFreezeTimePacket pkt, FriendlyByteBuf buf) {
        buf.writeBoolean(pkt.freeze);
        buf.writeLong(pkt.time);
    }

    public static SetFreezeTimePacket decode(FriendlyByteBuf buf) {
        return new SetFreezeTimePacket(buf.readBoolean(), buf.readLong());
    }

    public static void handlePacket(SetFreezeTimePacket pkt, Supplier<NetworkEvent.Context> ctx) {
        if (ctx.get().getDirection().getReceptionSide() == LogicalSide.CLIENT) {
            ctx.get().enqueueWork(() -> {
                TimeInterceptor.freezeTime = pkt.freeze;
                TimeInterceptor.frozenTime = pkt.time;
            });
        }
        ctx.get().setPacketHandled(true);
    }
}
