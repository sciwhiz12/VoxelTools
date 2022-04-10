package sciwhiz12.voxeltools.client.render;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.EmptyModelData;
import sciwhiz12.voxeltools.item.PaintbrushItem;

import java.util.Random;

public class PaintbrushRenderer extends BlockEntityWithoutLevelRenderer {
    public PaintbrushRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher, EntityModelSet entityModelSet) {
        super(blockEntityRenderDispatcher, entityModelSet);
    }

    @Override
    public void renderByItem(ItemStack itemStack, TransformType transform, PoseStack matrixStack,
            MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
        final Minecraft mc = Minecraft.getInstance();
        final ItemRenderer itemRenderer = mc.getItemRenderer();
        boolean renderItem = true;
        BakedModel brushModel = itemRenderer.getModel(itemStack, null, null, 0);
        if (transform == TransformType.GUI) {
            CompoundTag tag = itemStack.getTagElement(PaintbrushItem.TAG_ID_STOREDBLOCK);
            if (tag != null) {
                matrixStack.pushPose();
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(30));
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(225));
                if (Screen.hasShiftDown()) {
                    renderItem = false;
                    matrixStack.translate(-0.66D, 0.25D, -0.66D);
                    matrixStack.scale(0.625F, 0.625F, 0.625F);
                } else {
                    matrixStack.scale(0.35F, 0.35F, 0.35F);
                    matrixStack.translate(-2D, 0.5D, -2D);
                }
                Lighting.setupFor3DItems();
                BlockState state = NbtUtils.readBlockState(tag);
                MultiBufferSource.BufferSource specialBuffer = Minecraft.getInstance().renderBuffers().bufferSource();
                Minecraft.getInstance().getBlockRenderer()
                        .renderSingleBlock(state, matrixStack, specialBuffer, combinedLight, combinedOverlay,
                                EmptyModelData.INSTANCE);
                specialBuffer.endBatch();
                Lighting.setupForFlatItems();
                matrixStack.popPose();
            }
        }
        if (renderItem) {
            matrixStack.pushPose();
            VertexConsumer builder = ItemRenderer
                    .getFoilBuffer(buffer, ItemBlockRenderTypes.getRenderType(itemStack, true), true, itemStack.hasFoil());
            itemRenderer.renderQuadList(matrixStack, builder,
                    brushModel.getQuads(null, null, new Random(42L), EmptyModelData.INSTANCE), itemStack, combinedLight,
                    combinedOverlay);
            matrixStack.popPose();
        }
    }
}
