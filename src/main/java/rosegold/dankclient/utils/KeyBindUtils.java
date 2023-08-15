package rosegold.dankclient.utils;

import cc.polyfrost.oneconfig.config.core.OneKeyBind;
import cc.polyfrost.oneconfig.libs.universal.UKeyboard;
import net.minecraft.util.MouseHelper;
import org.lwjgl.input.Mouse;
import rosegold.dankclient.DankClient;

import java.util.ArrayList;

public class KeyBindUtils {
    public static boolean isUngrabbed = false;
    private static MouseHelper oldMouseHelper;
    private static boolean doesGameWantUngrab = true;

    public static void ungrabMouse() {
        if (!DankClient.mc.inGameHasFocus || isUngrabbed)
            return;

        if (oldMouseHelper == null)
            oldMouseHelper = DankClient.mc.mouseHelper;

        DankClient.mc.gameSettings.pauseOnLostFocus = false;

        doesGameWantUngrab = !Mouse.isGrabbed();
        oldMouseHelper.ungrabMouseCursor();
        DankClient.mc.inGameHasFocus = true;
        DankClient.mc.mouseHelper = new MouseHelper() {
            public void mouseXYChange() {}

            public void grabMouseCursor() {
                doesGameWantUngrab = false;
            }

            public void ungrabMouseCursor() {
                doesGameWantUngrab = true;
            }
        };
        isUngrabbed = true;
    }

    public static void regrabMouse() {
        if (!isUngrabbed)
            return;

        isUngrabbed = false;
        DankClient.mc.mouseHelper = oldMouseHelper;
        if (!doesGameWantUngrab)
            DankClient.mc.mouseHelper.grabMouseCursor();
        oldMouseHelper = null;
    }

    public static void mouseUnGrabbed(boolean state) {
        if (state) {
            ungrabMouse();
        } else {
            regrabMouse();
        }
    }

    public static boolean isKeybindActive(OneKeyBind oneKeyBind, int eventKey) {
        ArrayList<Integer> phaseKeys = oneKeyBind.getKeyBinds();
        if (!phaseKeys.contains(eventKey)) {
            return false;
        }

        for (int key : phaseKeys) {
            // don't check if eventKey is down, as this method is only to be called from InputEvent.KeyInputEvent event
            if (key != eventKey && !UKeyboard.isKeyDown(key)) {
                return false;
            }
        }

        return true;
    }
}
