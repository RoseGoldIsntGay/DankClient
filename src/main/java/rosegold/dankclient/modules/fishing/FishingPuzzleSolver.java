package rosegold.dankclient.modules.fishing;

import cc.polyfrost.oneconfig.utils.Multithreading;
import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.renderer.entity.layers.LayerSheepWool;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.utils.DevUtils;
import rosegold.dankclient.utils.ModUtils;
import rosegold.dankclient.utils.StringUtils;

import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FishingPuzzleSolver {
    private long timestamp;
    private final String[] colors = {
        "White Wool",
        "Orange Wool",
        "Magenta Wool",
        "Light Blue Wool",
        "Yellow Wool",
        "Lime Wool",
        "Pink Wool",
        "Gray Wool",
        "Light Gray Wool",
        "Cyan Wool",
        "Purple Wool",
        "Blue Wool",
        "Brown Wool",
        "Green Wool",
        "Red Wool",
        "Black Wool"
    };
    private final Pattern CHALLENGE_REGEX = Pattern.compile("Click the ([\\w ]+)$");

    @SubscribeEvent
    public void onGuiDraw(GuiScreenEvent.BackgroundDrawnEvent event) {
        if (!DankClientConfig.fishingPuzzleSolver) return;
        if (!(event.getGui() instanceof GuiChest)) return;
        if (!(((GuiChest) event.getGui()).inventorySlots instanceof ContainerChest)) return;
        if (System.currentTimeMillis() - timestamp > 1000) {
            timestamp = System.currentTimeMillis();
            ContainerChest container = (ContainerChest) ((GuiChest) event.getGui()).inventorySlots;
            String containerName = StringUtils.removeFormatting(container.getLowerChestInventory().getDisplayName().getUnformattedText());
            if (containerName.endsWith("Challenge")) {
                Slot paperSlot = container.inventorySlots.get(4);
                if (paperSlot.getHasStack()) {
                    String challenge = StringUtils.removeFormatting(paperSlot.getStack().getDisplayName());
                    ModUtils.sendMessage(challenge);

                    int damage = -1;
                    int index = 0;
                    String challengeColor = "";
                    for (String color : colors) {
                        Matcher matcher = CHALLENGE_REGEX.matcher(challenge);

                        if (matcher.find() && matcher.group(1) != null) {
                             System.out.println(matcher.group(1) + " " + color);
                            if (matcher.group(1).equals(color)) {
                                challengeColor = color;
                                damage = index;
                                break;
                            }
                        }
                        index++;
                    }

                    if (damage != -1) {
                        for (Slot slot : container.inventorySlots) {
                            if (!slot.getHasStack()) continue;
                            if (slot.getStack().getItem() == Item.getItemFromBlock(Blocks.WOOL) && slot.getStack().getItemDamage() == damage) {
                                String itemName = StringUtils.removeFormatting(slot.getStack().getDisplayName());
                                ModUtils.sendMessage(itemName);
                                if (itemName.equals(challengeColor)) {
                                    Multithreading.schedule(() -> DankClient.mc.playerController.windowClick(
                                            DankClient.mc.player.openContainer.windowId,
                                            slot.slotNumber,
                                            0,
                                            ClickType.PICKUP,
                                            DankClient.mc.player
                                    ), 500, TimeUnit.MILLISECONDS);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
