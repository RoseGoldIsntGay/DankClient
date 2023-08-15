package rosegold.dankclient.config.pages;

import cc.polyfrost.oneconfig.gui.elements.BasicButton;
import cc.polyfrost.oneconfig.gui.elements.text.TextInputField;
import cc.polyfrost.oneconfig.gui.pages.Page;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.InputHandler;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import net.minecraft.util.Tuple;
import rosegold.dankclient.modules.mining.MovementMacro;
import rosegold.dankclient.object.CornerList;

import java.awt.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class MovementMacroRoutes extends Page {
    private static final CopyOnWriteArrayList<Tuple<CornerList, TextInputField>> textInputFields = new CopyOnWriteArrayList<>();
    private static final CopyOnWriteArrayList<Route> routes = new CopyOnWriteArrayList<>();
    private final BasicButton addNewList = new BasicButton(120, BasicButton.SIZE_36, "Add New List", null, null, BasicButton.ALIGNMENT_CENTER, ColorPalette.PRIMARY);

    public MovementMacroRoutes() {
        super("Movement Macro Routes");
        addNewList.setClickAction(() -> {
            MovementMacro.allPaths.add(new CornerList("New Route"));
            redrawRoutes();
            MovementMacro.saveConfig();
        });
        redrawRoutes();
    }

    public static void redrawRoutes() {
        routes.clear();

        textInputFields.clear();

        for (CornerList list : MovementMacro.allPaths) {
            Route route = new Route(list.name);
            route.setEnabled(list.enabled);

            BasicButton selected = new BasicButton(80, BasicButton.SIZE_36, list.enabled ? "Selected" : "Select", null, null, BasicButton.ALIGNMENT_CENTER, list.enabled ? ColorPalette.PRIMARY : ColorPalette.SECONDARY);

            if (list.enabled) {
                selected.setToggleable(false);
                selected.setToggled(true);
                selected.disable(true);
            } else {
                selected.setToggleable(true);
                selected.disable(false);
            }

            selected.setClickAction(() -> {
                MovementMacro.allPaths.forEach(cornerList -> cornerList.enabled = false);
                list.enabled = true;
                redrawRoutes();
                MovementMacro.saveConfig();
            });
            route.selected = selected;

            route.nameField = new TextInputField(300, 40, list.name, false, false);
            textInputFields.add(new Tuple<>(list, route.nameField));

            BasicButton deleteButton = new BasicButton(80, BasicButton.SIZE_36, "Delete", null, null, BasicButton.ALIGNMENT_CENTER, ColorPalette.PRIMARY_DESTRUCTIVE);
            deleteButton.setClickAction(() -> {
                MovementMacro.allPaths.remove(list);
                redrawRoutes();
                MovementMacro.saveConfig();
            });
            route.deleteButton = deleteButton;

            routes.add(route);
        }
    }

    @Override
    public void draw(long vg, int x, int y, InputHandler inputHandler) {
        int iX = x + 16;
        int iY = y + 64;

        if (MovementMacro.allPaths == null || MovementMacro.allPaths.size() == 0 || routes.size() == 0) {
            NanoVGHelper.INSTANCE.drawText(vg, "No routes found!", iX, iY, Color.WHITE.getRGB(), 14, Fonts.MEDIUM);
            return;
        }

        for (Route list : routes) {
            NanoVGHelper.INSTANCE.drawRoundedRect(vg, iX, iY, 1008, 50, Color.DARK_GRAY.getRGB(), 12);

            list.selected.draw(vg, iX + 16, iY + 6, inputHandler);
            list.nameField.draw(vg, iX + 110, iY + 6, inputHandler);
            list.deleteButton.draw(vg, x + 1008 - 80 - 90, iY + 6, inputHandler);

            iY += 64;
        }
    }

    @Override
    public int drawStatic(long vg, int x, int y, InputHandler inputHandler) {
        addNewList.draw(vg, x + 8, y + 8, inputHandler);
        return addNewList.getHeight() + 16;
    }

    @Override
    public int getMaxScrollHeight() {
        return addNewList.getHeight() + 32 + routes.toArray().length * 64;
    }

    @Override
    public void keyTyped(char key, int keyCode) {
        super.keyTyped(key, keyCode);
        textInputFields.forEach(tuple -> {
            tuple.getSecond().keyTyped(key, keyCode);
            if (!tuple.getSecond().isToggled() && tuple.getSecond().getInput().length() > 0) {
                tuple.getFirst().name = tuple.getSecond().getInput();
                redrawRoutes();
                MovementMacro.saveConfig();
            }
        });
    }

    private static class Route {
        private String name;
        private boolean enabled = false;
        public BasicButton selected;
        public TextInputField nameField;
        public BasicButton deleteButton;

        public Route(String name) {
            this.name = name;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }
    }
}
