package wild.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public int killEffect = 1, sky = 0, time = 0, knife = 1, nickColor = 0, nickFont = 0, cape = 1;
    public boolean fps = true, ping = true, xyz = true, cps = true, keys = true, dir = false, clock = false, zoom = true;
    public boolean target = true, targetHead = true, targetArmor = true, mortal = true;
    public int particle = 1, amount = 8, targetColor = 0;
    public float targetX = 0.54f, targetY = 0.56f, targetScale = 1f;
    public static final String[] PARTICLES = {"Brak", "Serca", "Płomienie", "Krytyki", "Iskry", "Totem", "Nuty", "Dusze", "Śnieg"};
    public static final int[] ACCENT = {0xFF8B6CFF, 0xFF3DBBFF, 0xFFFF5C9D, 0xFF4DE38A, 0xFFFFB83D};
    public static final String[] ACCENTS = {"Fiolet", "Błękit", "Róż", "Zieleń", "Złoto"};

    public static final String[] EFFECTS = {"Wył.", "UFO", "Pogrzeb", "Piorun", "Dusza", "Czarna dziura", "Anioł", "Rakieta", "Kowadło"};
    public static final String[] SKIES = {"Vanilla", "Fiolet", "Róż", "Zachód", "Mięta", "Krew", "Noc neon"};
    public static final int[] SKY = {0, 0x7B4DFF, 0xFF7AC8, 0xFF8A4C, 0x5CE1C2, 0x8B0F1A, 0x0B0F3A};
    public static final int[] FOG = {0, 0xC3A6FF, 0xFFC4E4, 0xFFC08A, 0xC8FFF0, 0x3A0509, 0x2B1B6B};
    public static final String[] TIMES = {"Serwer", "Dzień", "Zachód", "Noc"};
    public static final long[] TIME = {-1, 6000, 12800, 18000};
    public static final String[] KNIVES = {"Wył.", "Talon niebieski", "Talon czerwony", "Talon fioletowy"};
    public static final int[] BLADE = {0, 0xFF1E8CFF, 0xFFE0263C, 0xFF9B4DFF};
    public static final String[] COLORS = {"Domyślny", "Błękit", "Róż", "Złoty", "Zielony", "Tęcza"};
    public static final int[] COLOR = {0xFFFFFF, 0x3DBBFF, 0xFF66C4, 0xFFC83D, 0x55FF88, 0};
    public static final String[] FONTS = {"default", "uniform", "alt", "illageralt"};
    public static final String[] CAPES = {"Z konta", "Niebieska", "Fioletowa", "Ogień", "Brak"};
    public static final String[] CAPE_FILES = {"", "blue", "purple", "fire"};

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("wildvisuals.json"); }

    public static Config load() {
        try {
            Config c = GSON.fromJson(Files.readString(file()), Config.class);
            return c != null ? c : new Config();
        } catch (Exception e) { return new Config(); }
    }

    public void save() {
        try { Files.writeString(file(), GSON.toJson(this)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public int nickRgb() {
        if (nickColor == 5) return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 3000) / 3000f, 0.7f, 1f) & 0xFFFFFF;
        return COLOR[nickColor];
    }
}
