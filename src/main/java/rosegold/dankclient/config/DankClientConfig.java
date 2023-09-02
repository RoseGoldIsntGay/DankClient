package rosegold.dankclient.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.*;
import cc.polyfrost.oneconfig.config.annotations.Number;
import cc.polyfrost.oneconfig.config.core.OneKeyBind;
import cc.polyfrost.oneconfig.config.data.InfoType;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import cc.polyfrost.oneconfig.config.data.PageLocation;
import cc.polyfrost.oneconfig.libs.universal.UKeyboard;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.config.pages.MovementMacroRoutes;
import rosegold.dankclient.hud.MovementMacroHud;
import rosegold.dankclient.hud.PoseidonMinimapHud;
import rosegold.dankclient.hud.ScoreboardHud;

/**
 * The main Config entrypoint that extends the Config type and inits the config options.
 * See <a href="https://docs.polyfrost.cc/oneconfig/config/adding-options">this link</a> for more config Options
 */
public class DankClientConfig extends Config {
    private transient static final String MINING = "Mining";
    private transient static final String ANIMATIONS = "Animations";
    private transient static final String DEV = "Dev";
    private transient static final String FISHING = "Fishing";
    private transient static final String RENDER = "Render";
    private transient static final String QOL = "QoL";

    private transient static final String CANCEL_BLOCK_BREAK = "Cancel Block Break";
    private transient static final String AUTO_CLICKER = "Auto Clicker";
    private transient static final String CUSTOM_ANIMATIONS = "Custom Animations";
    private transient static final String PACKET_LOGGER = "Packet Logger";
    private transient static final String FISHING_PUZZLE_SOLVER = "Fishing Puzzle Solver";
    private transient static final String COPY_NBT_DATA = "Copy NBT Data";
    private transient static final String AUTO_FISH = "Auto Fish";
    private transient static final String CHAT_FILTERS = "Chat Filters";
    private transient static final String INVENTORY_BUTTONS = "Inventory Buttons";
    private transient static final String INVENTORY_TWEAKS = "Inventory Tweaks";
    private transient static final String MOVEMENT_MACRO = "Movement Macro";
    private transient static final String CUSTOM_SCOREBOARD = "Custom Scoreboard";
    private transient static final String POSEIDON_LAYER_ESP = "Poseidon Layer ESP";
    private transient static final String WEBHOOK = "Webhook";
    private transient static final String WEBHOOK_CONFIG = "Config";
    private transient static final String WEBHOOK_FEATURES = "Config";
    private transient static final String DARK_MODE = "Dark Mode";
    private transient static final String MOVEMENT = "Movement";
    private transient static final String INVENTORY_WALK = "Inventory Walk";

    @Switch(
            name = "Movement Macro",
            category = MINING,
            subcategory = MOVEMENT_MACRO,
            size = 2
    )
    public static boolean movementMacro = false;

        @SuppressWarnings("unused")
        @Page(
                name = "Movement Macro Routes",
                description = "Create and select routes",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                location = PageLocation.TOP
        )
        public MovementMacroRoutes movementMacroRoutes = new MovementMacroRoutes();

        @KeyBind(
                name = "Keybind",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                size = 2
        )
        public static OneKeyBind movementMacroKeybind = new OneKeyBind(UKeyboard.KEY_R);

        @KeyBind(
                name = "Pause",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                size = 2
        )
        public static OneKeyBind movementMacroPause = new OneKeyBind(UKeyboard.KEY_P);

        @Slider(
                name = "Rotation Delay",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                min = 50, max = 500
        )
        public static int movementMacroRotationDelay = 200;

        @Slider(
                name = "Rotation Fix Delay",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                min = 50, max = 500
        )
        public static int movementMacroRotationFixDelay = 200;

        @Number(
                name = "Pickaxe Slot",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                min = 1, max = 9,
                size = 2
        )
        public static int movementMacroPickaxeSlot = 1;

        @Switch(
                name = "Ungrab Mouse",
                category = MINING,
                subcategory = MOVEMENT_MACRO
        )
        public static boolean movementMacroUngrabMouse = false;

        @Switch(
                name = "Auto Reset Mine",
                category = MINING,
                subcategory = MOVEMENT_MACRO
        )
        public static boolean movementMacroAutoResetMine = false;

        @Switch(
                name = "Unpress Forwards On Corner Turn",
                category = MINING,
                subcategory = MOVEMENT_MACRO
        )
        public static boolean movementMacroUnpressForwardsOnCornerTurn = false;

        @KeyBind(
                name = "Add Corner",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                size = 2
        )
        public static OneKeyBind movementMacroAddCornerKeybind = new OneKeyBind(UKeyboard.KEY_Z);

        @SuppressWarnings("unused")
        @Info(
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                text = "The following feature requires (/cbp) messages to be enabled!",
                type = InfoType.WARNING
        )
        public static boolean ignoredMovementMacroCrateProfitTrackerWarning;

        @Switch(
                name = "Crate Profit Tracker",
                category = MINING,
                subcategory = MOVEMENT_MACRO
        )
        public static boolean movementMacroCrateProfitTracker = false;

        @Dropdown(
                name = "Calculate Progress To Crate",
                category = MINING,
                subcategory = MOVEMENT_MACRO,
                options = {"Common", "UnCommon", "Rare", "UltraRare", "Legendary", "UltraLegendary", "Pure", "UltraPure", "Dank", "UltraDank", "OG", "UltraOG", "MasterOG", "Immortal", "The-Dankest", "The-2ndDankest", "The-MostDankest"}
        )
        public static int movementMacroCalculateProgressToCrate = 12;

        @SuppressWarnings("unused")
        @HUD(
                name = "Movement Macro Hud",
                category = MINING,
                subcategory = MOVEMENT_MACRO
        )
        public MovementMacroHud movementMacroHud = new MovementMacroHud();

    @Switch(
            name = "Cancel Block Break",
            category = MINING,
            subcategory = CANCEL_BLOCK_BREAK
    )
    public static boolean cancelBlockBreak = false;

    @Switch(
            name = "Auto Clicker",
            category = MINING,
            subcategory = AUTO_CLICKER
    )
    public static boolean autoClicker = false;

        @KeyBind(
                name = "Keybind",
                category = MINING,
                subcategory = AUTO_CLICKER,
                size = 2
        )
        public static OneKeyBind autoClickerKeybind = new OneKeyBind(UKeyboard.KEY_F);

        @Slider(
                name = "Auto Clicker Millisecond Delay",
                category = MINING,
                subcategory = AUTO_CLICKER,
                min = 50, max = 200
        )
        public static int autoClickerMillisecondDelay = 110;

    @Switch(
            name = "Custom Animations",
            category = ANIMATIONS,
            subcategory = CUSTOM_ANIMATIONS
    )
    public static boolean customAnimations = false;

        @Switch(
                name = "Ignore Haste",
                category = ANIMATIONS,
                subcategory = CUSTOM_ANIMATIONS
        )
        public static boolean ignoreHaste = false;

        @Slider(
                name = "Custom Swing Speed",
                description = "Speed of the swing animation.",
                category = ANIMATIONS,
                subcategory = CUSTOM_ANIMATIONS,
                min = -2f, max = 1f
        )
        public static float customSwingSpeed = 0;

    @Switch(
            name = "Packet Logger",
            category = DEV,
            subcategory = PACKET_LOGGER
    )
    public static boolean packetLogger = false;

        @Switch(
                name = "Sent Packets",
                category = DEV,
                subcategory = PACKET_LOGGER
        )
        public static boolean packetLoggerSentPackets = false;

    @Switch(
            name = "Fishing Puzzle Solver",
            category = FISHING,
            subcategory = FISHING_PUZZLE_SOLVER
    )
    public static boolean fishingPuzzleSolver = false;

    @Switch(
            name = "Copy NBT Data",
            category = DEV,
            subcategory = COPY_NBT_DATA
    )
    public static boolean copyNBTData = false;

        @KeyBind(
                name = "Keybind",
                category = DEV,
                subcategory = COPY_NBT_DATA,
                size = 2
        )
        public static OneKeyBind copyNBTDataKeybind = new OneKeyBind(UKeyboard.KEY_RCONTROL);

    @Switch(
            name = "Chat Filters",
            category = QOL,
            subcategory = CHAT_FILTERS,
            size = 2
    )
    public static boolean chatFilters = false;

        @Switch(
                name = "Mute Crate Mined Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteCrateMinedMessages = false;

        @Switch(
                name = "Mute Crate Combined Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteCrateCombinedMessages = false;

        @Switch(
                name = "Mute Crate Added To (/CBP) Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteCrateAddedToCBPMessages = false;

        @Switch(
                name = "Mute Crate Opener Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteCrateOpenerMessages = false;

        @Switch(
                name = "Mute Key Added To (/KBP) Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteKeyAddedToKBPMessages = false;

        @Switch(
                name = "Mute MaxRank Has Started Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteMaxRankHasStartedMessages = false;

        @Switch(
                name = "Mute Rampage Extended Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteRampageExtendedMessages = false;

        @Switch(
                name = "Mute Frenzy Extended Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteFrenzyExtendedMessages = false;

        @Switch(
                name = "Mute Lucky Money Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteLuckyMoneyMessages = false;

        @Switch(
                name = "Mute Fortune Increased Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteFortuneIncreasedMessages = false;

        @Switch(
                name = "Mute Lucky Keys Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersMuteLuckyKeysMessages = false;

        @Switch(
                name = "Truncate Money Messages",
                category = QOL,
                subcategory = CHAT_FILTERS
        )
        public static boolean chatFiltersTruncateMoneyMessages = false;

    @Switch(
            name = "Inventory Buttons",
            category = QOL,
            subcategory = INVENTORY_BUTTONS,
            size = 2
    )
    public static boolean inventoryButtons = false;


    /*
        Inventory Tweaks
     */

        @Switch(
                name = "Hold Shift To Scroll Tooltips",
                category = QOL,
                subcategory = INVENTORY_TWEAKS,
                size = 1
        )
        public static boolean inventoryTweaksHoldShiftToScrollTooltips = false;

        @Switch(
                name = "Improve GUIs",
                category = QOL,
                subcategory = INVENTORY_TWEAKS,
                size = 1
        )
        public static boolean inventoryTweaksImproveGuis = false;

    @Switch(
            name = "Custom Scoreboard",
            category = RENDER,
            subcategory = CUSTOM_SCOREBOARD
    )
    public static boolean customScoreboard = false;

        @Switch(
                name = "Hide Normal Scoreboard",
                category = RENDER,
                subcategory = CUSTOM_SCOREBOARD
        )
        public static boolean customScoreboardHideNormalScoreboard = false;

        @Switch(
                name = "SunRise Tracker",
                category = RENDER,
                subcategory = CUSTOM_SCOREBOARD
        )
        public static boolean customScoreboardSunriseTracker = false;

        @Switch(
                name = "CrateLuck Tracker",
                category = RENDER,
                subcategory = CUSTOM_SCOREBOARD
        )
        public static boolean customScoreboardCrateLuckTracker = false;

        @Slider(
                name = "CrateLuck Tracker Seconds Delay",
                category = RENDER,
                subcategory = CUSTOM_SCOREBOARD,
                min = 10, max = 600
        )
        public static int customScoreboardCrateLuckTrackerDelay = 30;

        @Switch(
                name = "Fortune Tracker",
                category = RENDER,
                subcategory = CUSTOM_SCOREBOARD
        )
        public static boolean customScoreboardFortuneTracker = false;

        @SuppressWarnings("unused")
        @HUD(
                name = "Scoreboard Hud",
                category = RENDER,
                subcategory = CUSTOM_SCOREBOARD
        )
        public ScoreboardHud scoreboardHud = new ScoreboardHud();

    @Switch(
            name = "Auto Fish",
            category = FISHING,
            subcategory = AUTO_FISH
    )
    public static boolean autoFish = false;

        @KeyBind(
                name = "Keybind",
                category = FISHING,
                subcategory = AUTO_FISH,
                size = 2
        )
        public static OneKeyBind autoFishKeybind = new OneKeyBind(UKeyboard.KEY_X);

        @Number(
                name = "Rod Slot",
                category = FISHING,
                subcategory = AUTO_FISH,
                min = 1, max = 9,
                size = 2
        )
        public static int autoFishRodSlot = 1;

        @Slider(
                name = "Cast Timeout",
                category = FISHING,
                subcategory = AUTO_FISH,
                min = 1, max = 30
        )
        public static int autoFishCastTimeout = 15;

        @Switch(
                name = "Ungrab Mouse",
                category = FISHING,
                subcategory = AUTO_FISH,
                size = 2
        )
        public static boolean autoFishUngrabMouse = false;

        @SuppressWarnings("unused")
        @Info(
                category = FISHING,
                subcategory = AUTO_FISH,
                text = "The following feature requires (/kbp) messages to be enabled!",
                type = InfoType.WARNING
        )
        public static boolean ignoredAutoFishKeyProfitTrackerWarning;

        @Switch(
                name = "Key Profit Tracker",
                category = FISHING,
                subcategory = AUTO_FISH
        )
        public static boolean autoFishKeyProfitTracker = false;

    @Switch(
            name = "Poseidon Layer ESP",
            category = RENDER,
            subcategory = POSEIDON_LAYER_ESP
    )
    public static boolean poseidonLayerESP = false;

        @Switch(
                name = "Remove Non-Gold Armor Stands",
                category = RENDER,
                subcategory = POSEIDON_LAYER_ESP
        )
        public static boolean poseidonLayerESPRemoveNonGoldArmorStands = false;

        @SuppressWarnings("unused")
        @HUD(
                name = "Minimap",
                category = RENDER,
                subcategory = POSEIDON_LAYER_ESP
        )
        public PoseidonMinimapHud poseidonMinimapHud = new PoseidonMinimapHud();

    @Text(
            name = "URL",
            category = WEBHOOK,
            subcategory = WEBHOOK_CONFIG
    )
    public static String webhookURL = "";

        @Text(
                name = "Discord Id To Ping",
                category = WEBHOOK,
                subcategory = WEBHOOK_CONFIG
        )
        public static String discordId = "";

        @Switch(
                name = "Outpost Ping",
                category = WEBHOOK,
                subcategory = WEBHOOK_FEATURES
        )
        public static boolean outpostPing = false;

        @Switch(
                name = "Macro Failsafe",
                category = WEBHOOK,
                subcategory = WEBHOOK_FEATURES
        )
        public static boolean macroFailsafe = false;

        @Text(
                name = "Gang Name",
                category = WEBHOOK,
                subcategory = WEBHOOK_FEATURES
        )
        public static String outpostPingGang = "";

        @Switch(
                name = "Movement Macro Recap",
                category = WEBHOOK,
                subcategory = WEBHOOK_FEATURES
        )
        public static boolean movementMacroRecap = false;

    @Switch(
            name = "Dark Mode",
            category = RENDER,
            subcategory = DARK_MODE
    )
    public static boolean darkMode = false;

    @Switch(
            name = "Inventory Walk",
            category = MOVEMENT,
            subcategory = INVENTORY_WALK
    )
    public static boolean inventoryWalk = false;

    public DankClientConfig() {
        super(new Mod(DankClient.NAME, ModType.UTIL_QOL), DankClient.MODID + ".json");
        registerKeyBind(autoClickerKeybind, () -> {});
        registerKeyBind(copyNBTDataKeybind, () -> {});
        registerKeyBind(movementMacroKeybind, () -> {});
        registerKeyBind(movementMacroAddCornerKeybind, () -> {});
        registerKeyBind(autoFishKeybind, () -> {});
        initialize();
    }
}

