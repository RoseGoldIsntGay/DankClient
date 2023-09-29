package rosegold.dankclient.modules.mining;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.minecraft.util.text.ChatType;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.utils.ModUtils;
import rosegold.dankclient.utils.StringUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CrateLuckTracker {
    static class Crate {
        public String name;
        public double percentGainedAt;
        public Crate(String name, double percentGainedAt) {
            this.name = name;
            this.percentGainedAt = percentGainedAt;
        }
    }

    public static HashMap<String, ArrayList<Double>> crateLucks = new HashMap<>();
    private boolean waitingForClHistory;
    private long receivedHistoryTimestamp;
    private boolean receivedHistory;
    private final Pattern CRATE_LUCK_HISTORY_MESSAGE = Pattern.compile("\\(\\d+\\) ([\\w\\-]+) - ([\\d,.]+)%");
    private Crate currentCrate;

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (event.getType() != ChatType.CHAT) return;
        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());
        if (message.startsWith("(Enchants) CrateLuck has chosen ")) {
            waitingForClHistory = true;
            DankClient.mc.player.sendChatMessage("/clh");
        }

        if (waitingForClHistory) {
            Matcher matcher = CRATE_LUCK_HISTORY_MESSAGE.matcher(message);

            if (matcher.find()) {
                receivedHistoryTimestamp = System.currentTimeMillis();
                receivedHistory = true;
                currentCrate = new Crate(matcher.group(1), Double.parseDouble(matcher.group(2).replaceAll(",", "")));
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (waitingForClHistory && receivedHistory && System.currentTimeMillis() - receivedHistoryTimestamp > 1000) {
            waitingForClHistory = false;
            receivedHistory = false;
            if (crateLucks.containsKey(currentCrate.name)) {
                crateLucks.get(currentCrate.name).add(currentCrate.percentGainedAt);
            } else {
                crateLucks.put(currentCrate.name, new ArrayList<>(Collections.singletonList(currentCrate.percentGainedAt)));
            }

            saveConfig();
        }
    }

    public static void saveConfig() {
        try {
            Files.write(Paths.get("./config/" + DankClient.MODID + "/crateLuckTracker.json"), new Gson().toJson(crateLucks).getBytes(StandardCharsets.UTF_8));
        } catch (IOException ioException) {
            ioException.printStackTrace();
            ModUtils.sendMessage("Failed saving Gemstone Macro path!");
        }
    }

    public static void loadConfig() {
        try {
            Path path = Paths.get("./config/" + DankClient.MODID + "/crateLuckTracker.json");
            if (new File(path.toUri()).exists()) {
                crateLucks = new Gson().fromJson(new String(Files.readAllBytes(path)), new TypeToken<HashMap<String, ArrayList<Double>>>() {
                }.getType());
            }
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
    }
}
