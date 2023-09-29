package rosegold.dankclient.hud;

import cc.polyfrost.oneconfig.hud.TextHud;
import rosegold.dankclient.modules.mining.MovementMacro;

import java.util.List;

public class MiningHud extends TextHud {
    public MiningHud() {
        super(true);
    }
    @Override
    protected void getLines(List<String> lines, boolean example) {
        lines.addAll(MovementMacro.getMiningData());
    }
}
