package rosegold.dankclient.utils;

import net.minecraft.util.text.TextComponentString;
import rosegold.dankclient.DankClient;

public class ModUtils {
    public static void sendMessage(Object object) {
        String message = "null";
        if (object != null) {
            message = object.toString().replace("&", "§");
        }
        if (DankClient.mc.player != null) {
            DankClient.mc.player.sendMessage(new TextComponentString("§7[§6" + DankClient.NAME + "§7] §f" + message));
        }
    }
}
