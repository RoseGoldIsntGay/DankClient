package rosegold.dankclient.modules.dev;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.DevUtils;
import rosegold.dankclient.utils.KeyBindUtils;

import java.util.ArrayList;

public class CopyNBTData {
    @SubscribeEvent
    public void onKeyInput(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (!DankClientConfig.copyNBTData) return;
        int eventKey = Keyboard.getEventKey();
        if (!Keyboard.isKeyDown(eventKey)) return;
        if (KeyBindUtils.isKeybindActive(DankClientConfig.copyNBTDataKeybind, eventKey)) {
            GuiScreen currentScreen = event.getGui();

            if (GuiContainer.class.isAssignableFrom(currentScreen.getClass())) {
                Slot currentSlot = ((GuiContainer) currentScreen).getSlotUnderMouse();

                if (currentSlot != null && currentSlot.getHasStack()) {
                    DevUtils.copyNBTTagToClipboard(currentSlot.getStack().serializeNBT(), "&aItem data was copied to clipboard!");
                }
            }
        }
    }

    @SubscribeEvent
    public void keyPress(InputEvent.KeyInputEvent event) {
        if (!DankClientConfig.copyNBTData) return;
        int eventKey = Keyboard.getEventKey();
        if (KeyBindUtils.isKeybindActive(DankClientConfig.copyNBTDataKeybind, eventKey)) {
            if (DankClient.mc.objectMouseOver.typeOfHit == RayTraceResult.Type.ENTITY) {
                DevUtils.copyStringToClipboard(DevUtils.getEntityData(DankClient.mc.objectMouseOver.entityHit), "&aEntity data of " + DankClient.mc.objectMouseOver.entityHit + " was copied to clipboard!");
            } else if (DankClient.mc.objectMouseOver.typeOfHit == RayTraceResult.Type.MISS) {
                DevUtils.copyStringToClipboard(DevUtils.getEntityData(DankClient.mc.player), "&aEntity data of the player was copied to clipboard!");
            }
        }
    }
}
