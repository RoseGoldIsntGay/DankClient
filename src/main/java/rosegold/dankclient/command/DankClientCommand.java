package rosegold.dankclient.command;

import cc.polyfrost.oneconfig.utils.commands.annotations.Command;
import cc.polyfrost.oneconfig.utils.commands.annotations.Greedy;
import cc.polyfrost.oneconfig.utils.commands.annotations.Main;
import cc.polyfrost.oneconfig.utils.commands.annotations.SubCommand;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.modules.mining.MovementMacro;
import rosegold.dankclient.object.Corner;
import rosegold.dankclient.object.CornerList;
import rosegold.dankclient.utils.DevUtils;
import rosegold.dankclient.utils.ModUtils;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * An example command implementing the Command api of OneConfig.
 * Registered in ExampleMod.java with `CommandManager.INSTANCE.registerCommand(new ExampleCommand());`
 *
 * @see Command
 * @see Main
 * @see DankClient
 */
@Command(value = DankClient.MODID, description = "Access the " + DankClient.NAME + " GUI.", aliases = {"dc"})
public class DankClientCommand {
    @Main
    private void handle() {
        DankClient.config.openGui();
    }

    @SubCommand(description = "Copies all entities in range to clipboard")
    private void entities(String arg) {
        if (!isInteger(arg)) {
            ModUtils.sendMessage("Invalid range.");
            return;
        }

        int range = Integer.parseInt(arg);
        List<Entity> entityList = DankClient.mc.world.loadedEntityList.stream().filter(
                entity -> entity.getDistanceToEntity(DankClient.mc.player) <= range
        ).filter(
                entity -> entity != DankClient.mc.player
        ).sorted(
                Comparator.comparingDouble(entity -> entity.getDistanceToEntity(DankClient.mc.player))
        ).collect(Collectors.toList());

        StringBuilder stringBuilder = new StringBuilder();

        for (Entity entity : entityList) {
            stringBuilder.append(DevUtils.getEntityData(entity));
        }

        ModUtils.sendMessage("Copied NBT data of " + entityList.size() + " Entities");
        saveToClipboard(stringBuilder.toString());
    }

    @SubCommand
    private void movement(@Greedy String s) {
        String[] args = s.split(" ");
        CornerList activeList = getActiveList();

        if (activeList == null) {
            ModUtils.sendMessage("No selected list");
            return;
        }

        switch (args.length) {
            case 1:
                switch (args[0]) {
                    case "clear":
                        activeList.corners.clear();
                        MovementMacro.saveConfig();
                        ModUtils.sendMessage("Cleared Movement Macro Corners");
                        break;
                    case "rm":
                        int closest = -1;
                        for (Map.Entry<Integer, Corner> entry : activeList.corners.entrySet()) {
                            if (closest == -1 || entry.getValue().getBlockPos().distanceSq(DankClient.mc.player.getPosition()) < activeList.corners.get(closest).getBlockPos().distanceSq(DankClient.mc.player.getPosition())) {
                                closest = entry.getKey();
                            }
                        }

                        if (closest != -1) {
                            activeList.corners.remove(closest);
                            MovementMacro.saveConfig();
                            ModUtils.sendMessage("Removed Corner " + closest);
                        }
                        break;
                    case "add":
                        BlockPos blockPos = new BlockPos(DankClient.mc.player.posX, DankClient.mc.player.posY, DankClient.mc.player.posZ);
                        if (MovementMacro.addBlockToPath(blockPos) != null) {
                            MovementMacro.saveConfig();
                            ModUtils.sendMessage("Added Corner At " + blockPos);
                        } else {
                            MovementMacro.saveConfig();
                            ModUtils.sendMessage("Removed Corner At " + blockPos);
                        }
                        break;
                }
                break;
            default:
                ModUtils.sendMessage("Incorrect Usage! use /dc movement clear");
                break;
        }
    }

    private static CornerList getActiveList() {
        for (CornerList cornerList : MovementMacro.allPaths) {
            if (cornerList.enabled) return cornerList;
        }

        return null;
    }

    private void saveToClipboard(String string) {
        StringSelection selection = new StringSelection(string);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
    }

    private boolean isNumeric(String str) {
        try {
            Double.parseDouble(str);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

    private boolean isInteger(String str) {
        try {
            Integer.parseInt(str);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }
}