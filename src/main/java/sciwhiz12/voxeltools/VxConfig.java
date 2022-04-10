package sciwhiz12.voxeltools;

import net.minecraft.commands.Commands;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@EventBusSubscriber(modid = VoxelTools.MODID, bus = Bus.MOD)
public final class VxConfig {
    public static final Logger LOGGER = LogManager.getLogger();

    static final ForgeConfigSpec serverSpec;
    public static final Server SERVER;

    static {
        final Pair<Server, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Server::new);
        serverSpec = specPair.getRight();
        SERVER = specPair.getLeft();
    }

    public static final String ITEM_USE_PERMISSION = "voxeltools.item";

    public static class Server {
        public final BooleanValue enableItems;
        public final IntValue defaultPermLevel;
        public final BooleanValue allowOverwrite;

        public final IntValue paintbrushRange;

        public final IntValue shovelDigRadiusX;
        public final IntValue shovelDigRadiusY;
        public final IntValue shovelDigRadiusZ;

        public final IntValue shovelFlattenRadius;
        public final IntValue shovelFlattenHeight;
        public final IntValue shovelFlattenHeightOffset;

        public final IntValue chainsawCutRadius;
        public final IntValue chainsawCleanRadius;

        public Server(ForgeConfigSpec.Builder builder) {
            builder.comment("General settings").push("general");

            enableItems = builder.translation("config.voxeltools.enableItems")
                    .comment("Enables/disables the functionality of all items.")
                    .define("enableItems", true);
            defaultPermLevel = builder.translation("config.voxeltools.defaultPermLevel").comment(
                    "The default permission level of the permission [voxeltools.item], which grants players access to " +
                            "VoxelTools.")
                    .defineInRange("defaultPermLevel", Commands.LEVEL_GAMEMASTERS, Commands.LEVEL_ALL, Commands.LEVEL_OWNERS);
            allowOverwrite = builder.translation("config.voxeltools.allowOverwrite").comment(
                    "Whether to allow block-moving items (ie Graviton Sledge) to destroy blocks in their way when the " +
                            "player is sneaking.")
                    .define("allowOverwrite", true);
            builder.pop();

            builder.comment("Item settings").push("items");

            builder.comment("Settings for paintbrush item (Magical Paintbrush)").push("paintbrush");
            paintbrushRange = builder.translation("config.voxeltools.paintbrush.range")
                    .comment("The range of the paintbrush when remotely painting a block.",
                            "Anything below the player's reach distance (default 5) will disable remote painting.")
                    .defineInRange("range", 16, 0, 48);
            builder.pop();

            builder.comment("Settings for shovel item (Auto-Shoveler 9001)").push("shovel");
            shovelDigRadiusX = builder.translation("config.voxeltools.shovel.digRadiusX")
                    .comment("The radius of the shovel's dig ability on the X axis. Set to 0 to disable.")
                    .defineInRange("digRadiusX", 1, 0, 16);
            shovelDigRadiusY = builder.translation("config.voxeltools.shovel.digRadiusY")
                    .comment("The radius of the shovel's dig ability on the Y axis. Set to 0 to disable.")
                    .defineInRange("digRadiusY", 1, 0, 16);
            shovelDigRadiusZ = builder.translation("config.voxeltools.shovel.digRadiusZ")
                    .comment("The radius of the shovel's dig ability on the Z axis. Set to 0 to disable.")
                    .defineInRange("digRadiusZ", 1, 0, 16);

            shovelFlattenRadius = builder.translation("config.voxeltools.shovel.flattenRadius")
                    .comment("The radius of the shovel's flatten ability. Set to 0 to disable.")
                    .defineInRange("flattenRadius", 2, 0, 16);
            shovelFlattenHeight = builder.translation("config.voxeltools.shovel.flattenHeight")
                    .comment("The height of the shovel's flatten ability.",
                            "Set to 0 to only flatten blocks on the same horizontal plane.")
                    .defineInRange("flattenHeight", 4, 0, 128);
            shovelFlattenHeightOffset = builder.translation("config.voxeltools.shovel.flattenHeightOffset")
                    .comment("The shovel's flatten ability's height offset from the block clicked.",
                            "A value of 0 is the plane of the block clicked, and 'n' is the plane 'n' blocks above the " + "block.")
                    .defineInRange("flattenHeightOffset", 1, 0, 8);
            builder.pop();

            builder.comment("Settings for chainsaw (A.S.H. Chainsaw)").push("chainsaw");
            chainsawCutRadius = builder.translation("config.voxeltools.chainsaw.cutRadius")
                    .comment("The radius of the chainsaw's cutting (trees) ability. Set to 0 to disable.")
                    .defineInRange("cutRadius", 4, 0, 32);
            chainsawCleanRadius = builder.translation("config.voxeltools.chainsaw.cleanRadius")
                    .comment("The radius of the chainsaw's cleaning (vegetation in general) ability. Set to 0 to disable.")
                    .defineInRange("cleanRadius", 5, 0, 32);
            builder.pop();

            builder.pop();
        }
    }
}
