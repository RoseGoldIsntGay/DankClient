package rosegold.dankclient.modules.qol;

import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiContainerEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.StringUtils;

public class InventoryTweaks {
    private static long lastContainerCloseTimestamp;
    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() == null && DankClient.mc.currentScreen instanceof GuiContainer) {
            lastContainerCloseTimestamp = System.currentTimeMillis();
        }
    }

    @SubscribeEvent
    public void onGuiRender(GuiContainerEvent.DrawForeground event) {
        if (!DankClientConfig.inventoryTweaksImproveGuis) return;
        if (event.getGuiContainer() instanceof GuiChest) {
            ContainerChest container = (ContainerChest) event.getGuiContainer().inventorySlots;
            String containerName = StringUtils.removeFormatting(container.getLowerChestInventory().getDisplayName().getUnformattedText());
            int loreIndex = 0;
            switch (containerName) {
                case "Crate BackPack":
                    loreIndex = 1;
                    // fallthrough
                case "Key BackPack":
                    for (Slot slot : container.inventorySlots) {
                        if (slot.slotNumber > 36) break;
                        if (slot.getHasStack() && (slot.getStack().getItem() == Item.getItemFromBlock(Blocks.CHEST) ||
                                                   slot.getStack().getItem() == Item.getItemFromBlock(Blocks.TRIPWIRE_HOOK))) {
                            String amount = getItemLore(slot.getStack(), loreIndex);
                            if (amount != null && !amount.isEmpty()) {
                                String finalAmount = amount.replace("§7Amount: §b", "").replace(",", "");
                                if (!finalAmount.isEmpty()) {
                                    int itemAmount = Integer.parseInt(finalAmount);
                                    GlStateManager.pushMatrix();
                                    GlStateManager.scale(0.7, 0.7, 0.7);
                                    DankClient.mc.getRenderItem().renderItemOverlayIntoGUI(DankClient.mc.fontRenderer, slot.getStack(), (int) (slot.xPos / 0.7) + 5, (int) (slot.yPos / 0.7) + 5, formatNumber(itemAmount));
                                    GlStateManager.popMatrix();
                                }
                            }
                        }
                    }
                    break;
            }
        }
    }

    public static boolean shouldResetMouse() {
        return System.currentTimeMillis() - lastContainerCloseTimestamp > 100;
    }

    private String formatNumber(int num) {
        if (num < 1000) return num + "";
        if (num < 1000000) return num / 1000 + "k";
        if (num < 1000000000) return num / 1000000 + "m";
        return num / 1000000000 + "b";
    }

    private String getItemLore(ItemStack itemStack, int index) {
        if (itemStack.hasTagCompound()) {
            return itemStack.getTagCompound().getCompoundTag("display").getTagList("Lore", 8).getStringTagAt(index);
        }
        return null;
    }
}
