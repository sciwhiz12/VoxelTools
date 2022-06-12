package sciwhiz12.voxeltools.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.forge.event.lifecycle.GatherDataEvent;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import static sciwhiz12.voxeltools.VoxelTools.LOGGER;
import static sciwhiz12.voxeltools.VoxelTools.MODID;

@EventBusSubscriber(modid = MODID, bus = Bus.MOD)
public class DataGen {
    public static final Marker DATAGEN = MarkerFactory.getMarker("DATAGEN");

    @SubscribeEvent
    static void onGatherData(GatherDataEvent event) {
        LOGGER.debug(DATAGEN, "Gathering data for data generation");
        DataGenerator gen = event.getGenerator();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        gen.addProvider(event.includeClient(), new Languages(gen));
        gen.addProvider(event.includeClient(), new ItemModels(gen, existingFileHelper));
        gen.addProvider(event.includeServer(), new TagsBlock(gen, existingFileHelper));
    }
}
