package rosegold.dankclient.modules.qol;

import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.StringUtils;

import java.util.Random;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class CrateLuckTracker {
    public static CrateLuckTracker INSTANCE;
    private static final Pattern messageRegex = Pattern.compile("\\(Mining\\) CrateLuck Enchant is currently providing (.+) Bonus\\. You currently have an ([0-9,]*\\.?\\d+)% Increased Chance\\.");

    private long crateLuckTimestamp = 0L;
    private boolean expectMessage = false;
    private String lastCrate = "CrateLuck";
    private String lastProgress = "Unknown";
    private int commandVariance = 0;

    public CrateLuckTracker() {
        INSTANCE = this;
    }

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (!DankClientConfig.crateLuckTracker) return;
        if (event.getType() != ChatType.CHAT) return;

        if (!expectMessage) return;

        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        Matcher matcher = messageRegex.matcher(message);
        boolean found = matcher.find();
        if (!found) return;
        lastCrate = matcher.group(1);
        lastProgress = matcher.group(2);

        expectMessage = false;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) return;
        if (DankClient.mc.player == null) return;
        if (DankClient.mc.world == null) return;
        if (DankClient.mc.currentScreen != null) return;
        if (!DankClientConfig.crateLuckTracker) return;

        if (crateLuckTimestamp + DankClientConfig.crateLuckTrackerDelay * 1000L + commandVariance > System.currentTimeMillis()) return;

        expectMessage = true;
        DankClient.mc.player.sendChatMessage("/cl");
        updateVariance();
        crateLuckTimestamp = System.currentTimeMillis();
    }

    private void updateVariance() {
        float varianceFactor = 0.1f;
        int bounds = (int) (DankClientConfig.crateLuckTrackerDelay * 1000L * varianceFactor);

        Random random = new Random();
        int variance = random.nextInt(bounds);
        variance = variance - bounds / 2;
        commandVariance = variance;
    }

    public String getCrateLuckData() {
        return lastCrate + ": " + lastProgress;
    }
}
