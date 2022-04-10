package sciwhiz12.voxeltools.item;

import com.google.common.collect.ImmutableList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.PacketDistributor;
import sciwhiz12.voxeltools.net.SetFreezeTimePacket;
import sciwhiz12.voxeltools.net.VxNetwork;
import sciwhiz12.voxeltools.util.PermissionUtil;

public class ClockItem extends Item implements IScrollListener {
    public static final ResourceLocation TIME_PREDICATE = new ResourceLocation("time");
    public static final String TAG_ENABLED = "Active";
    public static final String TAG_FIXED_TIME = "StoredTime";
    public static final long TIME_SCROLL_INCREMENT = 500;

    public ClockItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!world.isClientSide && PermissionUtil.checkForPermission(player)) {
            if (player.isCrouching()) {
                boolean newState = !isActive(stack);
                stack.getOrCreateTag().putBoolean(TAG_ENABLED, newState);
                float pitch = newState ? 1.1F : 0.9F;
                world.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, pitch);
                checkConflicts(stack, player);
                checkActiveAndUpdate(stack, player);
            }
            printStatus(player, stack);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    // Client side only
    @Override
    public boolean shouldSendScrollEvent(LocalPlayer player, double scrollDelta) {
        return player.isShiftKeyDown() && !player.isSpectator();
    }

    @Override
    public void onScroll(ItemStack stack, Player player, double scrollDelta) {
        long time = getStoredTime(stack);
        time = (long) (time + TIME_SCROLL_INCREMENT * Math.copySign(1.0D, scrollDelta));
        setStoredTime(stack, time);
        checkActiveAndUpdate(stack, player);
        player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.UI_BUTTON_CLICK,
                SoundSource.PLAYERS, 0.25F, 0.8F);
        printStatus(player, stack);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (isActive(stack)) { setActive(stack, false); }
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected) {
        if (entityIn instanceof Player && isActive(stack)) {
            checkConflicts(stack, (Player) entityIn);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isActive(stack);
    }

    public void printStatus(Player player, ItemStack stack) {
        MutableComponent status;
        if (isActive(stack)) {
            status = new TranslatableComponent("status.voxeltools.clock.active").withStyle(ChatFormatting.GREEN);
        } else {
            status = new TranslatableComponent("status.voxeltools.clock.inactive").withStyle(ChatFormatting.RED);
        }
        MutableComponent worldTime = new TextComponent(
                String.valueOf(parseTime(player.level.getDayTime() % 24000L)))
                .withStyle(ChatFormatting.BLUE, ChatFormatting.BOLD);
        MutableComponent storedTime = new TextComponent(String.valueOf(parseTime(getStoredTime(stack))))
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);

        player.displayClientMessage(new TranslatableComponent("status.voxeltools.clock", worldTime, storedTime,
                status.withStyle(ChatFormatting.BOLD)).withStyle(ChatFormatting.DARK_GRAY), true);
    }

    public static void setStoredTime(ItemStack stack, long time) {
        if (time >= 24000L) time -= 24000L;
        if (time < 0) time += 24000L;
        stack.getOrCreateTag().putLong(TAG_FIXED_TIME, time);
    }

    public static long getStoredTime(ItemStack stack) {
        return stack.getOrCreateTag().getLong(TAG_FIXED_TIME);
    }

    public static boolean isActive(ItemStack stack) {
        return stack.getOrCreateTag().getBoolean(TAG_ENABLED);
    }

    public static void setActive(ItemStack stack, boolean active) {
        stack.getOrCreateTag().putBoolean(TAG_ENABLED, active);
    }

    public static void checkActiveAndUpdate(ItemStack stack, Player player) {
        boolean freeze = isActive(stack);
        long time = 0;
        if (freeze) { time = (player.level.getDayTime() / 24000L) + getStoredTime(stack); }
        VxNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> ((ServerPlayer) player)),
                new SetFreezeTimePacket(freeze, time));
    }

    public static void checkConflicts(ItemStack stack, Player player) {
        for (NonNullList<ItemStack> inv : ImmutableList
                .of(player.getInventory().items, player.getInventory().offhand)) {
            for (ItemStack invStack : inv) {
                if (!invStack.isEmpty() && invStack != stack && invStack.getItem() == VxItems.clock.get()) {
                    setActive(invStack, false);
                }
            }
        }
    }

    private static String parseTime(long time) {
        int hours = (int) ((time / 1000 + 6) % 24);
        int minutes = (int) (60 * (time % 1000) / 1000);
        return String.format("%02d:%02d", hours, minutes);
    }
}
