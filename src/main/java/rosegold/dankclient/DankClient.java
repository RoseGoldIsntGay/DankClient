package rosegold.dankclient;

import cc.polyfrost.oneconfig.events.event.InitializationEvent;
import cc.polyfrost.oneconfig.utils.commands.CommandManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import rosegold.dankclient.command.DankClientCommand;
import rosegold.dankclient.config.DankClientConfig;
import rosegold.dankclient.events.MillisecondEvent;
import rosegold.dankclient.modules.dev.CopyNBTData;
import rosegold.dankclient.modules.dev.PacketLogger;
import rosegold.dankclient.modules.fishing.AutoFish;
import rosegold.dankclient.modules.fishing.FishingPuzzleSolver;
import rosegold.dankclient.modules.mining.AutoClicker;
import rosegold.dankclient.modules.mining.CancelBlockBreak;
import rosegold.dankclient.modules.mining.MovementMacro;
import rosegold.dankclient.modules.movement.InventoryWalk;
import rosegold.dankclient.modules.qol.*;
import rosegold.dankclient.modules.render.CustomScoreboard;
import rosegold.dankclient.modules.render.PoseidonLayerESP;
import rosegold.dankclient.modules.webhook.OutpostPing;
import rosegold.dankclient.object.Macro;
import rosegold.dankclient.utils.LocationUtils;
import rosegold.dankclient.utils.ModUtils;
import rosegold.dankclient.utils.RotationUtils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * The entrypoint of the Example Mod that initializes it.
 *
 * @see Mod
 * @see InitializationEvent
 */
@Mod(modid = DankClient.MODID, name = DankClient.NAME, version = DankClient.VERSION)
public class DankClient {
    public static final String MODID = "@ID@";
    public static final String NAME = "@NAME@";
    public static final String VERSION = "@VER@";
    // Sets the variables from `gradle.properties`. See the `blossom` config in `build.gradle.kts`.
    @Mod.Instance(MODID)
    public static DankClient INSTANCE; // Adds the instance of the mod, so we can access other variables.
    public static DankClientConfig config;

    public static Minecraft mc = Minecraft.getMinecraft();
    private final ArrayList<Object> modules;
    public static ArrayList<Macro> macros;
    private boolean initialized;
    private boolean movementMacroIssue;

    public DankClient() {
        macros = new ArrayList<>(Arrays.asList(
                new MovementMacro(),
                new AutoClicker(),
                new AutoFish()
        ));

        this.modules = new ArrayList<>(Arrays.asList(
                this,
                new CancelBlockBreak(),
                new PacketLogger(),
                new FishingPuzzleSolver(),
                new CopyNBTData(),
                new ChatFilters(),
                new InventoryButtons(),
                new InventoryTweaks(),
                new RotationUtils(),
                new PoseidonLayerESP(),
                new LocationUtils(),
                new CustomScoreboard(),
                new OutpostPing(),
                new Failsafe(),
                new InventoryWalk()
        ));

        this.modules.addAll(macros);
    }

    @Mod.EventHandler
    public void preFMLInitialization(FMLPreInitializationEvent event) {
        File configDirectory = new File(event.getModConfigurationDirectory(), MODID);
        if (!configDirectory.exists() && !configDirectory.mkdir()) {
            throw new RuntimeException("DankClient - Unable to create config directory under " + configDirectory.getAbsolutePath());
        }

        loadConfigs();
    }

    // Register the config and commands.
    @Mod.EventHandler
    public void onInit(FMLInitializationEvent event) {
        config = new DankClientConfig();
        CommandManager.INSTANCE.registerCommand(new DankClientCommand());

        modules.forEach(this::registerModule);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        LocalDateTime now = LocalDateTime.now();
        Duration initialDelay = Duration.between(now, now);
        long initialDelaySeconds = initialDelay.getSeconds();

        Executors.newScheduledThreadPool(1).scheduleAtFixedRate(() -> MinecraftForge.EVENT_BUS.post(new MillisecondEvent()), initialDelaySeconds, 1, TimeUnit.MILLISECONDS);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (mc.player == null || mc.world == null) return;
        if (!initialized) {
            onLogin();
            initialized = true;
        }
    }

    private void loadConfigs() {
        try {
            MovementMacro.loadConfig();
        } catch (Exception exception) {
            exception.printStackTrace();
            movementMacroIssue = true;
        }

        MovementMacroRecapLogger.acquireInstance();
    }

    private void onLogin() {
        if (movementMacroIssue) {
            Path path = Paths.get("./config/" + DankClient.MODID + "/movementMacroCorners.json");

            ModUtils.sendMessage("Movement Macro config was not loaded properly! check the file at " + path.toAbsolutePath());
        }
    }

    private void registerModule(Object obj) {
        MinecraftForge.EVENT_BUS.register(obj);
    }
}
