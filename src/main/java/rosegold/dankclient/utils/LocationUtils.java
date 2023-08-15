package rosegold.dankclient.utils;

import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;

public class LocationUtils {
    public enum Location {
        AM1("Am1"),
        PVP("Pvp"),
        DRAGON("Dragon"),
        SLOTS("Slots"),
        WOF("Wof"),
        PLINKO("Plinko"),
        DRAGON_LAIR_PLUS("Dragon Lair+"),
        SPAWN("Spawn"),
        FISHING("Fishing"),
        PL("Pl"),
        A("A"),
        B("B"),
        C("C"),
        D("D"),
        E("E"),
        F("F"),
        G("G"),
        H("H"),
        I("I"),
        J("J"),
        K("K"),
        L("L"),
        M("M"),
        N("N"),
        O("O"),
        P("P"),
        Q("Q"),
        R("R"),
        S("S"),
        T("T"),
        U("U"),
        V("V"),
        W("W"),
        X("X"),
        Y("Y"),
        Z("Z"),
        Free("Free"),
        P1("P1"),
        P5("P5"),
        P10("P10"),
        P25("P25"),
        P50("P50"),
        P75("P75"),
        M1("M1"),
        M5("M5"),
        M10("M10"),
        M15("M15"),
        M25("M25"),
        M50("M50"),
        C1("C1"),
        YOUR_PRIVATE_MINE("Your Private Mine"),
        DONATOR("Donator"),
        ELITE("Elite"),
        LEGENDARY("Legendary"),
        PLATINUM("Platinum"),
        GANG("Gang"),
        NULL(null);

        private final String name;

        public String getName() {
            return name;
        }

        Location(String name) {
            this.name = name;
        }
    }
    public static Location location;

    @SubscribeEvent(receiveCanceled = true)
    public void onChat(ClientChatReceivedEvent event) {
        String message = StringUtils.removeFormatting(event.getMessage().getUnformattedText());

        if (message.startsWith("(Warps) You have Successfully warped to ")) {
            String locationName = message.substring(40);
            System.out.println(message + ";" + locationName);

            for (Location loc : Location.values()) {
                if (locationName.equals(loc.getName())) {
                    location = loc;
                }
            }
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        location = Location.NULL;
    }
}
