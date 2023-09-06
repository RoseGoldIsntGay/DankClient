package rosegold.dankclient.modules.qol;

import cc.polyfrost.oneconfig.utils.Multithreading;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.PacketReceivedEvent;
import rosegold.dankclient.object.Macro;
import rosegold.dankclient.utils.HttpsUtils;
import rosegold.dankclient.utils.ModUtils;
import rosegold.dankclient.utils.StringUtils;
import rosegold.dankclient.utils.WebhookUtils;

import javax.net.ssl.HttpsURLConnection;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class Failsafe {
    enum FailsafeType {
        TELEPORT(
                new WebhookUtils.Embed(
                        16711680,
                        "Teleport",
                        "",
                        "",
                        new WebhookUtils.EmbedFooter("v" + DankClient.VERSION)
                )
        ),
        VANISH(
                new WebhookUtils.Embed(
                        16711680,
                        "Vanish",
                        "",
                        "",
                        new WebhookUtils.EmbedFooter("v" + DankClient.VERSION)
                )
        );

        private final WebhookUtils.Embed embed;

        public WebhookUtils.Embed getEmbed() {
            return embed;
        }

        FailsafeType(WebhookUtils.Embed embed) {
            this.embed = embed;
        }
    }
    WebhookUtils webhook = new WebhookUtils();
    private List<String> playersOnline;

    public Failsafe() {
        webhook.username = "DankClient";
        webhook.avatar_url = "https://cdn.discordapp.com/attachments/1135969635821436988/1142512610495975555/image.png";
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
    }

    @SubscribeEvent
    public void onPacketReceived(PacketReceivedEvent event) {
        if (!DankClientConfig.macroFailsafe) return;
        if (event.packet instanceof SPacketPlayerPosLook) {
            SPacketPlayerPosLook packetPlayerPosLook = (SPacketPlayerPosLook) event.packet;
            // dont trigger failsafe on lagback
            if (DankClient.mc.player.posY == packetPlayerPosLook.getY()) return;
            boolean hadRunningMacros = false;

            for (Macro macro : DankClient.macros) {
                if (macro.isEnabled()) {
                    hadRunningMacros = true;
                    macro.stop();
                }
            }

            if (hadRunningMacros) {
                ModUtils.sendMessage("Failsafe!!!!! You were either teleported or your looking angles were changed!");
                sendWebhook(FailsafeType.TELEPORT,
                        new WebhookUtils.Field("Position Before", DankClient.mc.player.posX + ", " + DankClient.mc.player.posY + ", " + DankClient.mc.player.posZ, true),
                        new WebhookUtils.Field("Position After", packetPlayerPosLook.getX() + ", " + packetPlayerPosLook.getY() + ", " + packetPlayerPosLook.getZ(), true)
                );
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) return;
        if (DankClient.mc.player == null) return;
        if (DankClient.mc.player.ticksExisted % 20 != 0) return;
        if (!DankClientConfig.macroFailsafe) return;
        List<String> currentPlayers = getTabList();

        if (playersOnline != null) {
            List<String> playersLeft = playersOnline.stream().filter(s -> !currentPlayers.contains(s))
                    .collect(Collectors.toList());

            if (!playersLeft.isEmpty()) {
                Multithreading.schedule(() -> {
                    for (String playerName : playersLeft) {
                        JsonObject playerOnlineData = getJson("https://gumtune.net/api/dank/staff/" + playerName).getAsJsonObject();
                        if (playerOnlineData.has("online")) {
                            boolean online = playerOnlineData.get("online").getAsBoolean();
                            long lastLogoutTimestamp = playerOnlineData.get("last_online").getAsLong();

                            ModUtils.sendMessage("online: " + online + " last_online: " + lastLogoutTimestamp + " last_online raw: " + playerOnlineData.get("last_online").getAsString());

                            ModUtils.sendMessage(playerName + " last logged out " + (System.currentTimeMillis() / 1000 - lastLogoutTimestamp) + " seconds ago");
                            if (online && System.currentTimeMillis() / 1000 - lastLogoutTimestamp > 10) {
                                ModUtils.sendMessage(playerName + " has turned on vanish because the bot did not detect them leaving and their last logout was more than 10 seconds ago");

                                boolean hadRunningMacros = false;

                                for (Macro macro : DankClient.macros) {
                                    if (macro.isEnabled()) {
                                        hadRunningMacros = true;
                                        macro.stop();
                                    }
                                }

                                if (hadRunningMacros) {
                                    ModUtils.sendMessage("Failsafe!!!!! " + playerName + " went into vanish!!!");
                                    sendWebhook(FailsafeType.VANISH,
                                            new WebhookUtils.Field("Player Vanished", playerName, true)
                                    );
                                }
                            }
                        } else {
                            ModUtils.sendMessage("Somehow player " + playerName + " was not registered in the database! check if the bot or api are down");
                        }
                    }
                }, 5, TimeUnit.SECONDS);
            }
        }

        playersOnline = currentPlayers;
    }

    private JsonElement getJson(String uri) {
        try {
            URL url = new URL(uri);
            HttpsURLConnection connection = (HttpsURLConnection) url.openConnection();
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            return new JsonParser().parse(new InputStreamReader(connection.getInputStream()));
        } catch (IOException ioException) {
            ioException.printStackTrace();
        }
        return new JsonObject();
    }

    private void sendWebhook(FailsafeType failsafeType, WebhookUtils.Field... fields) {
        if (DankClientConfig.webhookURL.isEmpty()) return;
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";
        webhook.embeds.clear();

        WebhookUtils.Embed embed = failsafeType.getEmbed();
        embed.fields.clear();
        embed.fields.addAll(Arrays.asList(fields));

        webhook.embeds.add(embed);
        Multithreading.runAsync(() -> {
            HttpsUtils https = new HttpsUtils(DankClientConfig.webhookURL);
            webhook.sendWebhook(https);
        });
    }

    private List<String> getTabList() {
        if (DankClient.mc.player != null) {
            return DankClient.mc.player.connection.getPlayerInfoMap().stream()
                    .map(DankClient.mc.ingameGUI.getTabList()::getPlayerName)
                    .map(StringUtils::removeFormatting)
                    .filter(playerName -> playerName.chars().filter(ch -> ch == ' ').count() == 2)
                    .map(playerName -> playerName.substring(playerName.indexOf(' ') + 1, playerName.indexOf(' ', playerName.indexOf(' ') + 1))) // i hate java
                    .collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }
    }
}
