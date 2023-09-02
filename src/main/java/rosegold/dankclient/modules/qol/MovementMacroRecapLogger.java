package rosegold.dankclient.modules.qol;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import rosegold.dankclient.DankClient;
import rosegold.dankclient.object.MovementRecap;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MovementMacroRecapLogger {
    public static MovementMacroRecapLogger INSTANCE;
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private transient String date = todayDate();
    private transient List<MovementRecap> daily = new ArrayList<>();
    public transient MovementRecap total = new MovementRecap();

    public void updateTotal() {
        total = daily.stream().reduce(new MovementRecap(), MovementRecap::add);
    }

    public void addSession(MovementRecap newSession) {
        String newDate = todayDate();
        if (!newDate.equals(date)) {
            writeInstanceToFile(fileNameFromDate(date));
            date = newDate;
            daily = new ArrayList<>();
            total = new MovementRecap();
        }

        daily.add(newSession);
        total = total.add(newSession);
        writeInstanceToFile(fileNameFromDate(date));
    }

    public static void acquireInstance() {
        INSTANCE = new MovementMacroRecapLogger();
        INSTANCE.daily = loadFromFile(fileNameFromDate(todayDate()));
        INSTANCE.updateTotal();
    }

    public static void writeInstanceToFile(String fileName) {
        // TODO: figure out if this needs to be in a different thread
        INSTANCE.updateTotal();
        saveToFile(INSTANCE, fileName);
    }

    private static List<MovementRecap> loadFromFile(String fileName) {
        File file = Paths.get("./config/" + DankClient.MODID + "/logs/" + fileName).toFile();
        file.getParentFile().mkdirs();
        try {
            Type movementRecapList = new TypeToken<ArrayList<MovementRecap>>() {}.getType();
            List<MovementRecap> list = gson.fromJson(new FileReader(file), movementRecapList);
            if (list == null) return new ArrayList<>();
            return list;
        } catch (FileNotFoundException e) {
            return new ArrayList<>();
        }
    }

    private static void saveToFile(MovementMacroRecapLogger recap, String fileName) {
        File file = Paths.get("./config/" + DankClient.MODID + "/logs/" + fileName).toFile();
        try {
            if (!file.exists()) {
                file.createNewFile();
            }

            Writer writer = new FileWriter(file);
            gson.toJson(recap.daily, writer);
            writer.flush();
            writer.close();
        }
        catch (IOException e) { e.printStackTrace(); }
    }

    private static String fileNameFromDate(String date) {
        return date + "-MMLog.json";
    }

    private static String todayDate() {
        Date date = Date.from(Instant.now());
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        return formatter.format(date);
    }
}
