package rosegold.dankclient.modules.qol;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.ButtonsDrawnEvent;

import java.util.List;

public class InventoryButtons {
    private final String[] buttonTypes = {"Mine Reset"};

    @SubscribeEvent
    public void onGuiRender(ButtonsDrawnEvent event) {
        if (!DankClientConfig.inventoryButtons) return;
        GuiScreen screen = event.getGui();
        if (screen instanceof GuiInventory || screen instanceof GuiChest) {
            ScaledResolution scaledResolution = new ScaledResolution(DankClient.mc);

            GlStateManager.enableDepth();
            RenderHelper.enableGUIStandardItemLighting();

            ItemStack chest = new ItemStack(Blocks.CHEST);
            DankClient.mc.getRenderItem().renderItemAndEffectIntoGUI(chest, (scaledResolution.getScaledWidth() / 2) + 97, (scaledResolution.getScaledHeight() - 20) / 2 + 1);
            DankClient.mc.getRenderItem().renderItemOverlayIntoGUI(DankClient.mc.fontRenderer, chest, (scaledResolution.getScaledWidth() / 2) + 97, (scaledResolution.getScaledHeight() - 20) / 2 + 1, null);

            ItemStack tripwireHook = new ItemStack(Blocks.TRIPWIRE_HOOK);
            DankClient.mc.getRenderItem().renderItemAndEffectIntoGUI(tripwireHook, (scaledResolution.getScaledWidth() / 2) + 97, (scaledResolution.getScaledHeight() - 20) / 2 + 26);
            DankClient.mc.getRenderItem().renderItemOverlayIntoGUI(DankClient.mc.fontRenderer, tripwireHook, (scaledResolution.getScaledWidth() / 2) + 97, (scaledResolution.getScaledHeight() - 20) / 2 + 26, null);

            GlStateManager.disableBlend();
            RenderHelper.disableStandardItemLighting();
        }
    }

    @SubscribeEvent
    public void onGuiInitialized(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!DankClientConfig.inventoryButtons) return;
        GuiScreen screen = event.getGui();
        if (screen instanceof GuiInventory || screen instanceof GuiChest) {
            ScaledResolution scaledResolution = new ScaledResolution(DankClient.mc);
            List<GuiButton> buttonList = event.getButtonList();

            if (screen instanceof GuiInventory) {
                for (int i = 0; i < buttonTypes.length; i++) {
                    buttonList.add(new GuiButton(
                            i + 110,
                            scaledResolution.getScaledWidth() / 2 - 55 * buttonTypes.length + 110 * i,
                            (scaledResolution.getScaledHeight() - 20) / 2 - 100,
                            100,
                            20,
                            "§a" + buttonTypes[i]
                    ));
                }
            }

            buttonList.add(new GuiButton(501, (scaledResolution.getScaledWidth() / 2) + 95, (scaledResolution.getScaledHeight() - 20) / 2, 20, 20, ""));
            buttonList.add(new GuiButton(502, (scaledResolution.getScaledWidth() / 2) + 95, (scaledResolution.getScaledHeight() - 20) / 2 + 25, 20, 20, ""));

            event.setButtonList(buttonList);
        }
    }

    @SubscribeEvent
    public void onActionPerformedGui(final GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (!DankClientConfig.inventoryButtons) return;
        GuiScreen screen = event.getGui();
        if (screen instanceof GuiInventory || screen instanceof GuiChest) {
            int buttonId = event.getButton().id;
            switch (buttonId) {
                case 110:
                    DankClient.mc.player.sendChatMessage("/rm");
                    break;
                case 501:
                    DankClient.mc.player.sendChatMessage("/cbp");
                    break;
                case 502:
                    DankClient.mc.player.sendChatMessage("/kbp");
                    break;
            }
        }
    }
}
