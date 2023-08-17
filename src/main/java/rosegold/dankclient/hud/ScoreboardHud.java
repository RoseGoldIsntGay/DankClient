package rosegold.dankclient.hud;

import cc.polyfrost.oneconfig.hud.TextHud;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.modules.render.CustomScoreboard;

import java.util.List;

public class ScoreboardHud extends TextHud {

    public ScoreboardHud() {
        super(true);
    }

    @Override
    protected void getLines(List<String> lines, boolean example) {
        if (!DankClientConfig.customScoreboard) return;
        lines.addAll(CustomScoreboard.getScoreboard());
        if (DankClientConfig.customScoreboardSunriseTracker)
            lines.add(CustomScoreboard.getSunriseData());
        if (DankClientConfig.customScoreboardCrateLuckTracker)
            lines.add(CustomScoreboard.getCrateLuckData());
        if (DankClientConfig.customScoreboardFortuneTracker) {
            int fortune = CustomScoreboard.getPickaxeFortune();
            if (fortune != -1) {
                lines.add("Fortune: " + fortune);
            }
        }
    }
}
