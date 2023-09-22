package rosegold.dankclient.modules.qol;

import net.minecraft.util.text.ChatType;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.modules.mining.MovementMacro;
import rosegold.dankclient.utils.StringUtils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatFilters {
    private final Pattern MONEY_REGEX = Pattern.compile("\\$([\\d,]+)\\.?\\d*");
    private final Pattern MINUTE_RECAP_REGEX = Pattern.compile("\\(Mining\\) You've earned \\$([\\d,]+\\.?\\d*)(\\w+), ([\\d,]+\\.?\\d*) tokens, ([\\d,]+) Crates and ([\\d,]+) Keys from ([\\d,]+) blocks with (\\d+) swings");

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.chatFilters) return;
        if (event.getType() != ChatType.CHAT) return;
        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        if (DankClientConfig.chatFiltersMuteCrateMinedMessages && message.startsWith("(Crates) You've found ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteCrateCombinedMessages && message.startsWith("(CrateUpgrader) Combined ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteCrateAddedToCBPMessages && message.startsWith("(/CBP) Added: ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteCrateOpenerMessages && message.startsWith("(COpen) Opened")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteKeyAddedToKBPMessages && message.startsWith("(/KBP) Added: ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteMaxRankHasStartedMessages && message.equals("(Rankup) MaxRank Task has Started! Please wait for it to finish")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteRampageExtendedMessages && message.startsWith("Rampage Enchant has been Extended")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteFrenzyExtendedMessages && message.startsWith("Frenzy Enchant has been Extended")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteLuckyMoneyMessages && message.startsWith("(Enchants) LuckyMoney has found")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteFortuneIncreasedMessages && message.startsWith("(Enchants)") && message.contains(" increased Fortune ")) {
            event.setCanceled(true);
        } else if (DankClientConfig.chatFiltersMuteLuckyKeysMessages && message.startsWith("(Enchants) LuckyKeys has found ")) {
            event.setCanceled(true);
        }

        Matcher moneyMatcher = MONEY_REGEX.matcher(message);
        if (moneyMatcher.find()) {
            String money = moneyMatcher.group(1);
            String moneyStripped = money.replace(",", "").replaceFirst("^0+(?!$)", "");

            if (DankClientConfig.chatFiltersTruncateMoneyMessages) {
                ITextComponent iTextComponent = new TextComponentString(event.getMessage().getFormattedText().replaceFirst("\\$" + money + "\\.?\\d*", "\\$" + StringUtils.truncateNumber(moneyStripped))).setStyle(event.getMessage().getStyle());

                event.setMessage(iTextComponent);
            }

            if (message.startsWith("(Rankup) You have used ")) {
                MovementMacro.rankupMoneySpent(new BigDecimal(moneyStripped));
            }

            if (message.startsWith("(Enchants) RandomMoney has found ")) {
                MovementMacro.randomMoneyGained(new BigDecimal(moneyStripped));
            }
        }

        Matcher minuteRecapMatcher = MINUTE_RECAP_REGEX.matcher(message);
        if (minuteRecapMatcher.find()) {
            BigDecimal money = StringUtils.truncatedToBigDecimal(Double.parseDouble(minuteRecapMatcher.group(1)), minuteRecapMatcher.group(2));
            String tokens = minuteRecapMatcher.group(3);
            String crates = minuteRecapMatcher.group(4);
            String keys = minuteRecapMatcher.group(5);
            String blocks = minuteRecapMatcher.group(6);
            String swings = minuteRecapMatcher.group(7);

            MovementMacro.minuteRecap(money, tokens, crates, keys, blocks, swings);
        }

        if (message.contains("Dankest")) {
            System.out.println(message + ": " + event.getMessage().getFormattedText());
        }
    }
}
