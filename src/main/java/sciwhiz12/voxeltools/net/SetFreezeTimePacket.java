package sciwhiz12.voxeltools.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import sciwhiz12.voxeltools.client.event.TimeInterceptor;

import java.util.function.Supplier;

public class SetFreezeTimePacket {
    private final boolean freeze;
    private final long time;

    public SetFreezeTimePacket(final boolean freeze, final long freezeTime) {
        this.freeze = freeze;
        this.time = freezeTime;
    }

    public SetFreezeTimePacket(final FriendlyByteBuf buf) {
        this.freeze = buf.readBoolean();
        this.time = buf.readLong();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBoolean(this.freeze);
        buf.writeLong(this.time);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            if (this.freeze) {
                // When freezing, ensure the stored time is set first before freezing time, to avoid flickering
                TimeInterceptor.frozenTime = this.time;
                TimeInterceptor.freezeTime = true;
            } else {
                // When thawing, ensure we unset the frozen state first before setting stored time, to avoid flickering
                TimeInterceptor.freezeTime = false;
                TimeInterceptor.frozenTime = this.time;
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
