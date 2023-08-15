package rosegold.dankclient.modules.qol;

import com.google.common.base.Strings;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.StringUtils;

public class SunriseTracker {
    private enum SunriseState {
        UNKNOWN,
        ACTIVE,
        INACTIVE
    }

    public static SunriseTracker INSTANCE;

    private static String sunriseActivatedMessage = "(Enchants) SunRise has been Activated if you have Enchant";
    private static String sunriseDeactivatedMessage = "(Enchants) SunRise has been Deactivated if you have Enchant";

    private SunriseState sunriseState = SunriseState.UNKNOWN;
    private long sunriseTimestamp = 0L;

    public SunriseTracker() {
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.sunriseTracker) return;
        if (event.getType() != ChatType.CHAT) return;

        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        if (message.equals(sunriseActivatedMessage)) {
            sunriseState = SunriseState.ACTIVE;
            sunriseTimestamp = System.currentTimeMillis();
        } else if (message.equals(sunriseDeactivatedMessage)) {
            sunriseState = SunriseState.INACTIVE;
            sunriseTimestamp = System.currentTimeMillis();
        }
    }

    private long getTimeLeft() {
        return ((600L * 1000L + sunriseTimestamp) - System.currentTimeMillis()) / 1000L;
    }

    private String getTimeLeftFormatted() {
        long timeLeft = getTimeLeft();
        if (timeLeft <= 0) {
            return "0";
        }
        int minutes = (int) (timeLeft / 60);
        String seconds = Long.toString(timeLeft % 60);
        if (minutes == 0) {
            return seconds;
        }
        return minutes + ":" + Strings.padStart(seconds, 2, '0');
    }

    public String getSunriseData() {
        if (sunriseState == SunriseState.UNKNOWN) {
            return "SunRise: Unknown";
        }
        return "SunRise: " + (sunriseState == SunriseState.ACTIVE ? "§a" : "§c") + getTimeLeftFormatted();
    }
}
