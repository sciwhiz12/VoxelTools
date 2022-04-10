package sciwhiz12.voxeltools.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.IItemRenderProperties;
import net.minecraftforge.common.ForgeMod;
import sciwhiz12.voxeltools.VxConfig;
import sciwhiz12.voxeltools.client.render.PaintbrushRenderer;
import sciwhiz12.voxeltools.util.BlockUtil;
import sciwhiz12.voxeltools.util.PermissionUtil;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

import static sciwhiz12.voxeltools.util.BlockUtil.toStringFromState;

public class PaintbrushItem extends Item implements ILeftClicker.OnBlock {
    public static final String TAG_ID_STOREDBLOCK = "StoredBlock";

    public PaintbrushItem(Properties properties) {
        super(properties);
    }

    @Override
    public void initializeClient(Consumer<IItemRenderProperties> consumer) {
        consumer.accept(new IItemRenderProperties() {
            @Override
            public BlockEntityWithoutLevelRenderer getItemStackRenderer() {
                return new PaintbrushRenderer(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
            }
        });
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn) {
        if (!stack.hasTag() || !stack.getOrCreateTag().contains(TAG_ID_STOREDBLOCK)) {
            tooltip.add(new TranslatableComponent("tooltip.voxeltools.paintbrush.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        BlockState state = NbtUtils.readBlockState(stack.getOrCreateTagElement(TAG_ID_STOREDBLOCK));
        tooltip.add(new TranslatableComponent("tooltip.voxeltools.paintbrush.block.name",
                new TranslatableComponent(state.getBlock().getDescriptionId()).withStyle(ChatFormatting.GREEN))
                .withStyle(ChatFormatting.GRAY));
        if (!state.getBlock().getStateDefinition().getProperties().isEmpty()) {
            if (Screen.hasShiftDown()) {
                tooltip.add(new TranslatableComponent("tooltip.voxeltools.paintbrush.block.state",
                        new TextComponent(toStringFromState(state)).withStyle(ChatFormatting.GREEN))
                        .withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(
                        new TranslatableComponent("tooltip.voxeltools.paintbrush.sneak").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    @Override
    public void onLeftClickBlock(Player player, Level world, InteractionHand hand, BlockPos pos, Direction face) {
        if (player.isEffectiveAi() && PermissionUtil.checkForPermission(player)) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.isCrouching()) {
                stack.removeTagKey(TAG_ID_STOREDBLOCK);
                sendStatus(player, "status.voxeltools.paintbrush.clear", ChatFormatting.BLUE);
            } else {
                BlockState state = player.level.getBlockState(pos);
                stack.addTagElement(TAG_ID_STOREDBLOCK, NbtUtils.writeBlockState(state));
                sendStatus(player, "status.voxeltools.paintbrush.saved", ChatFormatting.BLUE,
                        state.getBlock().getDescriptionId());
            }
        }
    }

    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, Player player) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level world = context.getLevel();
        if (!world.isClientSide && PermissionUtil.checkForPermission(context.getPlayer())) {
            ItemStack stack = context.getItemInHand();
            if (!stack.hasTag() || !stack.getOrCreateTag().contains(TAG_ID_STOREDBLOCK)) {
                sendEmptyStatus(context.getPlayer());
                return InteractionResult.PASS;
            }
            BlockState state = NbtUtils.readBlockState(stack.getOrCreateTagElement(TAG_ID_STOREDBLOCK));
            world.setBlockAndUpdate(context.getClickedPos(), state);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && PermissionUtil.checkForPermission(player)) {
            if (!stack.hasTag() || !stack.getOrCreateTag().contains(TAG_ID_STOREDBLOCK)) {
                sendEmptyStatus(player);
                return InteractionResultHolder.pass(stack);
            }
            BlockState state = NbtUtils.readBlockState(stack.getOrCreateTagElement(TAG_ID_STOREDBLOCK));
            double reach = 5.0F;
            AttributeInstance reachAttr = player.getAttribute(ForgeMod.REACH_DISTANCE.get());
            if (reachAttr != null) {
                reach = reachAttr.getValue();
            }
            if (player.isCrouching()) {
                reach = Math.max(VxConfig.SERVER.paintbrushRange.get(), reach);
            }
            HitResult trace = BlockUtil.rangedRayTrace(world, player, ClipContext.Fluid.ANY, reach);
            if (trace.getType() == Type.BLOCK) {
                BlockPos pos = ((BlockHitResult) trace).getBlockPos();
                world.setBlockAndUpdate(pos, state);
                player.swing(hand, true);
            } else if (trace.getType() == Type.MISS) {
                sendStatus(player, "status.voxeltools.paintbrush.current", ChatFormatting.GRAY,
                        state.getBlock().getDescriptionId());
            }
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    private static void sendEmptyStatus(Player player) {
        sendStatus(player, "status.voxeltools.paintbrush.empty", ChatFormatting.RED);
    }

    private static void sendStatus(Player player, String translationKey, ChatFormatting customColor) {
        sendStatus(player, translationKey, customColor, null);
    }

    private static void sendStatus(Player player, String translationKey, ChatFormatting customColor, String extraKey) {
        Component extra = null;
        if (extraKey != null) {
            extra = new TranslatableComponent(extraKey).withStyle(ChatFormatting.GREEN);
        }
        player.displayClientMessage(new TranslatableComponent(translationKey, extra).withStyle(customColor), true);
    }
}
