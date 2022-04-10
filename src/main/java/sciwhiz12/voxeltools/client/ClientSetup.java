package sciwhiz12.voxeltools.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import sciwhiz12.voxeltools.VoxelTools;
import sciwhiz12.voxeltools.item.ClockItem;
import sciwhiz12.voxeltools.item.VxItems;

import static sciwhiz12.voxeltools.VoxelTools.LOGGER;

@EventBusSubscriber(value = Dist.CLIENT, modid = VoxelTools.MODID, bus = Bus.MOD)
public class ClientSetup {
    public static final Marker CLIENT = MarkerManager.getMarker("CLIENT");

    public static final ClampedItemPropertyFunction CLOCK_PROPERTY = (stack, clientWorld, livingEntity, seed) -> {
        double value = 0F;
        Entity entity = livingEntity != null ? livingEntity : stack.getEntityRepresentation();
        if (entity != null) {
            if (clientWorld == null && entity.level instanceof ClientLevel) {
                clientWorld = (ClientLevel) entity.level;
            }
            if (clientWorld != null) {
                value = clientWorld.dimensionType().timeOfDay(stack.getOrCreateTag().getLong(ClockItem.TAG_FIXED_TIME));
            }
        }
        return (float) Mth.positiveModulo(value, 1.0D);
    };

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        LOGGER.debug(CLIENT, "Setting up client...");
        ItemProperties.register(VxItems.clock.get(), ClockItem.TIME_PREDICATE, CLOCK_PROPERTY);
    }
}
