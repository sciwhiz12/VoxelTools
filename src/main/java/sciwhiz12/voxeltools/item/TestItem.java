package sciwhiz12.voxeltools.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.function.UnaryOperator;

public class TestItem extends Item implements ILeftClicker.OnEmpty, ILeftClicker.OnBlock {
    public TestItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onLeftClickEmpty(Player player, Level level, InteractionHand hand) {
        printInfo("onLeftClickEmpty: LeftClick on Empty", player, level, hand, null, null);
    }

    @Override
    public void onLeftClickBlock(Player player, Level level, InteractionHand hand, BlockPos pos, Direction direction) {
        printInfo("onLeftClickBlock: LeftClick on Block", player, level, hand, null, null);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getPlayer() != null) {
            printInfo("onItemUse: RightClick on Block", context.getPlayer(), context.getLevel(), context.getHand(),
                    context.getClickedPos(), context.getClickedFace());
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        printInfo("onItemRightClick: RightClick on Empty", player, world, hand, null, null);
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    public static void printInfo(String infoString, Player player, Level level, InteractionHand hand, @Nullable BlockPos pos,
            @Nullable Direction direction) {
        UnaryOperator<Style> whiteBold = style -> style.withBold(true).applyFormat(ChatFormatting.WHITE);
        MutableComponent text = new TextComponent("")
                .append(new TextComponent("[TEST_ITEM] ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
                        .append(new TextComponent(infoString).withStyle(whiteBold))).append("\n")
                .append(new TextComponent("  logical side: ").withStyle(ChatFormatting.DARK_AQUA)
                        .append(new TextComponent(level.isClientSide ? "CLIENT" : "SERVER")
                                .withStyle(ChatFormatting.ITALIC, ChatFormatting.WHITE))).append("\n")
                .append(new TextComponent("  player: ").withStyle(ChatFormatting.DARK_AQUA)
                        .append(player.getName().plainCopy().withStyle(ChatFormatting.ITALIC, ChatFormatting.WHITE)));
        if (hand != null) {
            text.append("\n").append(new TextComponent("  hand: ").withStyle(ChatFormatting.DARK_AQUA)
                    .append(new TextComponent(hand.toString())
                            .withStyle(ChatFormatting.ITALIC, ChatFormatting.WHITE)));
        }
        if (pos != null) {
            text.append("\n").append(new TextComponent("  pos: ").withStyle(ChatFormatting.DARK_AQUA)
                    .append(new TextComponent(pos.toString())
                            .withStyle(ChatFormatting.ITALIC, ChatFormatting.WHITE)));
        }
        text.append("\n").append(new TextComponent("  dimension: ").withStyle(ChatFormatting.DARK_AQUA)
                .append(new TextComponent(player.level.dimension().location().toString())
                        .withStyle(ChatFormatting.ITALIC, ChatFormatting.WHITE)));
        player.displayClientMessage(text, false);
    }
}
