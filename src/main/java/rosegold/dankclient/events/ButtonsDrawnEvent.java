package rosegold.dankclient.events;

import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.Event;

public class ButtonsDrawnEvent extends Event {
    private final GuiScreen guiScreen;
    public ButtonsDrawnEvent(GuiScreen guiScreen) {
        this.guiScreen = guiScreen;
    }

    public GuiScreen getGui() {
        return this.guiScreen;
    }
}
