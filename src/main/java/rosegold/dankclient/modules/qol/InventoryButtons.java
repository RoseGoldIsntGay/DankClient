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

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InventoryButtons {
    private final Pattern PET_NAME_LEVEL_REGEX = Pattern.compile("([§\\w \\-+]+) Pet §7\\(Level (\\d+)\\)");
    private final String[] tierZeroPets  = {"§5§lCrate Opener§e§l", "§5§lMaster§e§l",       "§5§lNetherMine§e§l",       "§5§lPortKey§e§l",       "§6§lChampion§e§l",       "§6§lConvoy§e§l",       "§7§lArtifact§e§l",       "§7§lRankup§e§l",       "§8§lDragonEgg§e§l",        "§a§lGem§e§l",      "§a§lInfinite Sell Multi§e§l",       "§a§lMoney§e§l",       "§a§lPersonal Booster§e§l",       "§a§lVote Points§e§l",       "§b§lCrate Doubler§e§l",       "§b§lCrate Finder§e§l",       "§b§lExtraFish§e§l",       "§b§lExtra§a§lMoney§e§l",       "§b§lInfinite Token Multi§e§l",       "§b§lKey Doubler§e§l",       "§b§lKey Finder§e§l",       "§b§lKeyRankup§e§l",       "§b§lLure§e§l",       "§b§lMore§a§lMoney§e§l",       "§b§lPLairRewards§e§l",       "§b§lToken§e§l",       "§b§lVoteRewards§e§l",       "§c§lEmblem§e§l",       "§c§lMine Reset§e§l",       "§c§lPrestige§e§l",        "§d§lLucky §3§lPlinko§e§l",      "§d§lLucky §e§lSlots",           "§d§lMomentum§e§l",       "§d§lRelic§e§l",       "§e§lLucky Block",           "§e§lLucky Block§6§l+§e§l",   "§e§lLucky W§6§lo§e§lF",           "§e§lLucky §c§lAuto-Miner§e§l",       "§e§lLucky §c§lKeys§e§l",       "§e§lLucky §c§lOverDrive§e§l",       "§e§lLuckyDay §c§lRe-Roll§e§l"};
    private final String[] tierOnePets   = {null,                   "§5§lMaster§6§l+§e§l",  "§5§lNetherMine§6§l+§e§l",  "§5§lPortKey§6§l+§e§l",  "§6§lChampion§c§l+§e§l",  "§6§lConvoy§c§l+§e§l",  "§7§lArtifact§6§l+§e§l",  "§7§lRankup§6§l+§e§l",  "§8§lDragonEgg§c§l+§e§l",  "§a§lGem§6§l+§e§l",  "§a§lInfinite Sell Multi§6§l+§e§l",  "§a§lMoney§6§l+§e§l",  "§a§lPersonal Booster§6§l+§e§l",  "§a§lVote Points§6§l+§e§l",  "§b§lCrate Doubler§6§l+§e§l",  "§b§lCrate Finder§6§l+§e§l",  "§b§lExtraFish§6§l+§e§l",  "§b§lExtra§a§lMoney§6§l+§e§l",  "§b§lInfinite Token Multi§6§l+§e§l",  "§b§lKey Doubler§6§l+§e§l",  "§b§lKey Finder§6§l+§e§l",  "§b§lKeyRankup§6§l+§e§l",  "§b§lLure§6§l+§e§l",  "§b§lMore§a§lMoney§6§l+§e§l",  "§b§lPLairRewards§6§l+§e§l",  "§b§lToken§6§l+§e§l",  "§b§lVoteRewards§6§l+§e§l",  "§c§lEmblem§6§l+§e§l",  "§c§lMine Reset§6§l+§e§l",  "§c§lPrestige§6§l+§e§l",  "§d§lLucky §3§lPlinko§6§l+§e§l",  "§d§lLucky §e§lSlots§6§l+§e§l",  "§d§lMomentum§c§l+§e§l",  "§d§lRelic§6§l+§e§l",  "§e§lLucky Block§c§l+§e§l",  "§e§lLucky Block§c§l++§e§l",  "§e§lLucky W§6§lo§e§lF§6§l+§e§l",  "§e§lLucky §c§lAuto-Miner§6§l+§e§l",  "§e§lLucky §c§lKeys§6§l+§e§l",  "§e§lLucky §c§lOverDrive§6§l+§e§l",  "§e§lLuckyDay §c§lRe-Roll§6§l+§e§l"};
    private final String[] tierTwoPets   = {null,                   "§5§lMaster§6§l++§e§l", "§5§lNetherMine§6§l++§e§l", "§5§lPortKey§6§l++§e§l", "§6§lChampion§c§l++§e§l", "§6§lConvoy§c§l++§e§l", "§7§lArtifact§6§l++§e§l", "§7§lRankup§6§l++§e§l", "§8§lDragonEgg§c§l++§e§l", "§a§lGem§6§l++§e§l", "§a§lInfinite Sell Multi§6§l++§e§l", "§a§lMoney§6§l++§e§l", "§a§lPersonal Booster§6§l++§e§l", "§a§lVote Points§6§l++§e§l", "§b§lCrate Doubler§6§l++§e§l", "§b§lCrate Finder§6§l++§e§l", "§b§lExtraFish§6§l++§e§l", "§b§lExtra§a§lMoney§6§l++§e§l", "§b§lInfinite Token Multi§6§l++§e§l", "§b§lKey Doubler§6§l++§e§l", "§b§lKey Finder§6§l++§e§l", "§b§lKeyRankup§6§l++§e§l", "§b§lLure§6§l++§e§l", "§b§lMore§a§lMoney§6§l++§e§l", "§b§lPLairRewards§6§l++§e§l", "§b§lToken§6§l++§e§l", "§b§lVoteRewards§6§l++§e§l", "§c§lEmblem§6§l++§e§l", "§c§lMine Reset§6§l++§e§l", "§c§lPrestige§6§l++§e§l", "§d§lLucky §3§lPlinko§6§l++§e§l", "§d§lLucky §e§lSlots§6§l++§e§l", "§d§lMomentum§c§l++§e§l", "§d§lRelic§6§l++§e§l", "§e§lLucky Block§d§l++§e§l", "§e§lLucky Block§d§l+++§e§l", "§e§lLucky W§6§lo§e§lF§6§l++§e§l", "§e§lLucky §c§lAuto-Miner§6§l++§e§l", "§e§lLucky §c§lKeys§6§l++§e§l", "§e§lLucky §c§lOverDrive§6§l++§e§l", "§e§lLuckyDay §c§lRe-Roll§6§l++§e§l"};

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
                switch (containerName) {
                    case "Pets":
                    case "Pet Combine":
                    case "Champion Pet Combine":
                    case "Knight Pet Upgrades":
                        buttonList.add(new GuiButton(400, scaledResolution.getScaledWidth() / 2 - 65, (scaledResolution.getScaledHeight() - 20) / 2 - 125, 130, 20, "Debug"));
                        break;
                    case "Pet BackPack":
                        buttonList.add(new GuiButton(401, scaledResolution.getScaledWidth() / 2 - 65, (scaledResolution.getScaledHeight() - 20) / 2 - 125, 130, 20, "Copy Pets To Clipboard"));
                        break;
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
                            Matcher matcher = PET_NAME_LEVEL_REGEX.matcher(slot.getStack().getDisplayName());

                            if (matcher.find()) {
                                String petName = matcher.group(1);
                                String petLevel = matcher.group(2);

                                pets.add(new Tuple<>(petName, Integer.valueOf(petLevel)));
                            }
                        }

                        pets.sort(Comparator.comparing(Tuple::getFirst));

                        StringBuilder stringBuilder = new StringBuilder();
                        for (Tuple<String, Integer> tuple : pets) {
                            stringBuilder.append(tuple.getFirst()).append("\n");
                        }

                        DevUtils.writeToClipboard(stringBuilder.toString(), "Copied Pet List To Clipboard!");
                    }
                    break;
                case 401:
                    if (screen instanceof GuiChest) {
                        ContainerChest container = (ContainerChest) ((GuiChest) screen).inventorySlots;
                        ArrayList<Tuple<String, Integer>> pets = new ArrayList<>();

                        for (Slot slot : container.inventorySlots) {
                            if (!slot.getHasStack()) continue;
                            Matcher matcher = PET_NAME_LEVEL_REGEX.matcher(slot.getStack().getDisplayName());

                            if (matcher.find()) {
                                String petName = matcher.group(1);
                                String petLevel = matcher.group(2);

                                pets.add(new Tuple<>(petName, Integer.valueOf(petLevel)));
                            }
                        }

                        HashMap<Integer, ArrayList<Tuple<String, Integer>>> sortedPets = new HashMap<Integer, ArrayList<Tuple<String, Integer>>>() {{
                            put(-1, new ArrayList<>());
                            put(0, new ArrayList<>());
                            put(1, new ArrayList<>());
                            put(2, new ArrayList<>());
                        }};

                        StringBuilder stringBuilder = new StringBuilder();

                        for (int i = 0; i < tierZeroPets.length; i++) {
                            boolean foundPet = false;

                            for (Tuple<String, Integer> tuple : pets) {
                                String petName = tuple.getFirst();
                                int petLevel = tuple.getSecond();

                                if (petName.equals(tierZeroPets[i])) {
                                    sortedPets.get(0).add(new Tuple<>(StringUtils.removeFormatting(petName), petLevel));
                                    foundPet = true;
                                } else if (petName.equals(tierOnePets[i])) {
                                    sortedPets.get(1).add(new Tuple<>(StringUtils.removeFormatting(petName), petLevel));
                                    foundPet = true;
                                } else if (petName.equals(tierTwoPets[i])) {
                                    sortedPets.get(2).add(new Tuple<>(StringUtils.removeFormatting(petName), petLevel));
                                    foundPet = true;
                                }
                            }

                            if (!foundPet) {
                                sortedPets.get(-1).add(new Tuple<>(StringUtils.removeFormatting(tierZeroPets[i]), -1));
                            }
                        }

                        sortedPets.get(2).sort((o1, o2) -> o2.getSecond().compareTo(o1.getSecond()));
                        for (Tuple<String, Integer> tuple : sortedPets.get(2)) {
                            stringBuilder.append(tuple.getFirst()).append(" (Level ").append(tuple.getSecond()).append(") (Tier 2)\n");
                        }

                        sortedPets.get(1).sort((o1, o2) -> o2.getSecond().compareTo(o1.getSecond()));
                        for (Tuple<String, Integer> tuple : sortedPets.get(1)) {
                            stringBuilder.append(tuple.getFirst()).append(" (Level ").append(tuple.getSecond()).append(") (Tier 1)\n");
                        }

                        sortedPets.get(0).sort((o1, o2) -> o2.getSecond().compareTo(o1.getSecond()));
                        for (Tuple<String, Integer> tuple : sortedPets.get(0)) {
                            stringBuilder.append(tuple.getFirst()).append(" (Level ").append(tuple.getSecond()).append(") (Tier 0)\n");
                        }

                        stringBuilder.append("\nMissing Pets:\n");

                        sortedPets.get(-1).sort(Comparator.comparing(Tuple::getFirst));
                        for (Tuple<String, Integer> tuple : sortedPets.get(-1)) {
                            stringBuilder.append(tuple.getFirst()).append("\n");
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
