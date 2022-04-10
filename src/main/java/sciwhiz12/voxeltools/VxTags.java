package sciwhiz12.voxeltools;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

import static java.util.Objects.requireNonNull;

public class VxTags {
    public static final TagKey<Block> GROUND = blockTag("ground");

    public static final TagKey<Block> TREE_MATTER = blockTag("tree_matter");

    public static final TagKey<Block> NETHER_VEGETATION = blockTag("nether_vegetation");
    public static final TagKey<Block> VEGETATION = blockTag("vegetation");

    private static TagKey<Block> blockTag(String name) {
        return requireNonNull(ForgeRegistries.BLOCKS.tags())
                .createOptionalTagKey(new ResourceLocation(VoxelTools.MODID, name), Set.of());
    }
}
