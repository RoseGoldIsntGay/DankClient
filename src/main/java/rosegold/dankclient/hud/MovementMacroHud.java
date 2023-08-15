package rosegold.dankclient.hud;

import cc.polyfrost.oneconfig.hud.TextHud;
import rosegold.dankclient.modules.mining.MovementMacro;

import java.util.List;

public class MovementMacroHud extends TextHud {
    public MovementMacroHud() {
        super(true);
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        lines.addAll(MovementMacro.getMovementMacroData());
    }
}
