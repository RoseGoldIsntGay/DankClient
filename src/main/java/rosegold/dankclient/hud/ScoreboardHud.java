package rosegold.dankclient.hud;

import cc.polyfrost.oneconfig.hud.TextHud;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.modules.qol.CrateLuckTracker;
import rosegold.dankclient.modules.qol.SunriseTracker;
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
        if (DankClientConfig.sunriseTracker)
            lines.add(SunriseTracker.INSTANCE.getSunriseData());
        if (DankClientConfig.crateLuckTracker)
            lines.add(CrateLuckTracker.INSTANCE.getCrateLuckData());
    }
}
