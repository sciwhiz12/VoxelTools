package sciwhiz12.voxeltools.client.model;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.ForgeRegistries;
import sciwhiz12.voxeltools.VoxelTools;
import sciwhiz12.voxeltools.item.VxItems;

import java.util.Objects;
import java.util.function.Function;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD, modid = VoxelTools.MODID)
public class ModelHandler {
    @SubscribeEvent
    public static void onModelBake(ModelBakeEvent event) {
        overrideItemModel(event, VxItems.paintbrush.get(), ISTERWrapper::new);
    }

    private static void overrideItemModel(ModelBakeEvent event, Item item, Function<BakedModel, BakedModel> transform) {
        overrideModel(event, new ModelResourceLocation(Objects.requireNonNull(ForgeRegistries.ITEMS.getKey(item)), "inventory"), transform);
    }

    private static void overrideModel(ModelBakeEvent event, ModelResourceLocation mrl,
            Function<BakedModel, BakedModel> transform) {
        BakedModel originalModel = event.getModelRegistry().get(mrl);
        if (originalModel != null) {
            BakedModel transformedModel = transform.apply(originalModel);
            event.getModelRegistry().put(mrl, transformedModel);
        }
    }
}
