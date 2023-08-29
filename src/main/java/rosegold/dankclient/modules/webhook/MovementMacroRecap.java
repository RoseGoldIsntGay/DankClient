package rosegold.dankclient.modules.webhook;

import java.util.HashMap;

import cc.polyfrost.oneconfig.utils.Multithreading;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.HttpsUtils;
import rosegold.dankclient.utils.WebhookUtils;
import rosegold.dankclient.utils.WebhookUtils.Embed;

public class MovementMacroRecap {
    private static WebhookUtils webhook = new WebhookUtils();

    static {
        webhook.username = "DankClient";
        webhook.avatar_url = "https://cdn.discordapp.com/attachments/1135969635821436988/1142512610495975555/image.png";
    }

    public static void sendWebhook(HashMap<String, Integer> cratesMined, int fortuneGained) {
        if (!DankClientConfig.movementMacroRecap) return;
        if (!DankClientConfig.webhookURL.isEmpty()) return;
        if (!DankClientConfig.discordId.isEmpty()) webhook.content = "<@" + DankClientConfig.discordId + ">";

        webhook.embeds.clear();
        Embed embed = new Embed(16711680, "Session Recap", "", "");
        cratesMined.forEach((String type, Integer amount) -> {
                embed.description += type + "§r§f: " + amount + '\n';
        });
        embed.description += "Fortune Gained: " + fortuneGained;
        webhook.embeds.add(embed);
        // Necessary to buildJson outside of the task.
        String json = webhook.buildJson();
        Multithreading.runAsync(() -> {
            HttpsUtils https = new HttpsUtils(DankClientConfig.webhookURL);
            https.sendMessage(json);
        });
    }
}
