package rosegold.dankclient.modules.qol;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Tuple;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.ButtonsDrawnEvent;
import rosegold.dankclient.utils.DevUtils;
import rosegold.dankclient.utils.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InventoryButtons {
    private final Pattern PET_NAME_LEVEL_REGEX = Pattern.compile("([\\w \\-+]+) Pet \\(Level (\\d+)\\)");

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

            if (screen instanceof GuiChest) {
                ContainerChest container = (ContainerChest) ((GuiChest) screen).inventorySlots;
                String containerName = StringUtils.removeFormatting(container.getLowerChestInventory().getDisplayName().getUnformattedText());
                if (containerName.equals("Pet BackPack")) {
                    buttonList.add(new GuiButton(400, scaledResolution.getScaledWidth() / 2 - 65, (scaledResolution.getScaledHeight() - 20) / 2 - 125, 130, 20, "Copy Pets To Clipboard"));
                }
            }

            buttonList.add(new GuiButton(501, (scaledResolution.getScaledWidth() / 2) + 95, (scaledResolution.getScaledHeight() - 20) / 2, 20, 20, ""));
            buttonList.add(new GuiButton(502, (scaledResolution.getScaledWidth() / 2) + 95, (scaledResolution.getScaledHeight() - 20) / 2 + 25, 20, 20, ""));

            event.setButtonList(buttonList);
        }
    }

    @SubscribeEvent
    public void onActionPerformedGui(GuiScreenEvent.ActionPerformedEvent.Post event) {
        if (!DankClientConfig.inventoryButtons) return;
        GuiScreen screen = event.getGui();
        if (screen instanceof GuiInventory || screen instanceof GuiChest) {
            int buttonId = event.getButton().id;
            switch (buttonId) {
                case 400:
                    if (screen instanceof GuiChest) {
                        ContainerChest container = (ContainerChest) ((GuiChest) screen).inventorySlots;
                        ArrayList<Tuple<String, Integer>> pets = new ArrayList<>();

                        for (Slot slot : container.inventorySlots) {
                            if (!slot.getHasStack()) continue;
                            Matcher matcher = PET_NAME_LEVEL_REGEX.matcher(StringUtils.removeFormatting(slot.getStack().getDisplayName()));

                            if (matcher.find()) {
                                String petName = matcher.group(1);
                                String petLevel = matcher.group(2);

                                pets.add(new Tuple<>(petName, Integer.valueOf(petLevel)));
                            }
                        }

                        pets.sort(Comparator.comparing(Tuple::getFirst));

                        StringBuilder stringBuilder = new StringBuilder();
                        for (Tuple<String, Integer> tuple : pets) {
                            stringBuilder.append(tuple.getFirst()).append(" (Level ").append(tuple.getSecond()).append(")\n");
                        }

                        DevUtils.writeToClipboard(stringBuilder.toString(), "Copied Pet List To Clipboard!");
                    }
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
