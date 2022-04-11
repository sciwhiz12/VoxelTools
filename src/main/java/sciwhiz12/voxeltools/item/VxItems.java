package sciwhiz12.voxeltools.item;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import sciwhiz12.voxeltools.VoxelTools;

public class VxItems {
    public static final CreativeModeTab CREATIVE_TAB = (new CreativeModeTab("voxelTools") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(VxItems.dooplicator.get());
        }
    }).setRecipeFolderName("voxel_tools");

    private static final Item.Properties TOOL_PROPERTIES = new Item.Properties()
            .setNoRepair()
            .defaultDurability(0)
            .stacksTo(1)
            .tab(VxItems.CREATIVE_TAB);

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, VoxelTools.MODID);

    public static final RegistryObject<Item> test_item = ITEMS.register("test_item", () -> new TestItem(TOOL_PROPERTIES));

    public static final RegistryObject<DooplicatorItem> dooplicator = ITEMS
            .register("dooplicator", () -> new DooplicatorItem(TOOL_PROPERTIES));

    public static final RegistryObject<JackhammerItem> jackhammer = ITEMS
            .register("jackhammer", () -> new JackhammerItem(TOOL_PROPERTIES));

    public static final RegistryObject<PaintbrushItem> paintbrush = ITEMS
            .register("paintbrush", () -> new PaintbrushItem(TOOL_PROPERTIES));

    public static final RegistryObject<SledgeItem> sledge = ITEMS.register("sledge", () -> new SledgeItem(TOOL_PROPERTIES));

    public static final RegistryObject<PliersItem> pliers = ITEMS.register("pliers", () -> new PliersItem(TOOL_PROPERTIES));

    public static final RegistryObject<ShovelItem> shovel = ITEMS.register("shovel", () -> new ShovelItem(TOOL_PROPERTIES));

    public static final RegistryObject<ChainsawItem> chainsaw = ITEMS
            .register("chainsaw", () -> new ChainsawItem(TOOL_PROPERTIES));

    public static final RegistryObject<ClockItem> clock = ITEMS.register("clock", () -> new ClockItem(TOOL_PROPERTIES));
}
