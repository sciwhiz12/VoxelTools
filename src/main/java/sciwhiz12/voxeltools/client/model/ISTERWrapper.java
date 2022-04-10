package sciwhiz12.voxeltools.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraftforge.client.model.BakedModelWrapper;

public class ISTERWrapper extends BakedModelWrapper<BakedModel> {
    private TransformType currentPerspective;

    public ISTERWrapper(BakedModel parent, TransformType perspective) {
        super(parent);
        this.currentPerspective = perspective;
    }

    public ISTERWrapper(BakedModel parent) {
        this(parent, TransformType.NONE);
    }

    public BakedModel getOriginalModel() {
        return originalModel;
    }

    public TransformType getCurrentPerspective() {
        return currentPerspective;
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public BakedModel handlePerspective(ItemTransforms.TransformType cameraTransformType, PoseStack mat) {
        this.currentPerspective = cameraTransformType;
        return new ISTERWrapper(originalModel.handlePerspective(cameraTransformType, mat), cameraTransformType);
    }
}
