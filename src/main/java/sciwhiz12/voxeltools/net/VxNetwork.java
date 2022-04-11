package sciwhiz12.voxeltools.net;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import sciwhiz12.voxeltools.VoxelTools;

public class VxNetwork {
    public static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry
            .newSimpleChannel(new ResourceLocation(VoxelTools.MODID, "channel"), () -> PROTOCOL_VERSION,
                    PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);

    private static int id = 1;

    public static void registerPackets() {
        CHANNEL.messageBuilder(LeftClickEmptyPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(LeftClickEmptyPacket::encode)
                .decoder(LeftClickEmptyPacket::new)
                .consumer(LeftClickEmptyPacket::handle)
                .add();
        CHANNEL.messageBuilder(ScrollPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ScrollPacket::encode)
                .decoder(ScrollPacket::new)
                .consumer(ScrollPacket::handle)
                .add();
        CHANNEL.messageBuilder(SetFreezeTimePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SetFreezeTimePacket::encode)
                .decoder(SetFreezeTimePacket::new)
                .consumer(SetFreezeTimePacket::handle)
                .add();
    }
}
