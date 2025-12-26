package sudark2.Sudark.prefix.File;

import org.bukkit.configuration.file.YamlConfiguration;
import sudark2.Sudark.prefix.Prefix;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class TitleData {
    private static File titlesFile, playerFile;
    private static YamlConfiguration titles, players;

    public static void init(Prefix plugin) {
        File folder = plugin.getDataFolder();
        if (!folder.exists()) folder.mkdirs();
        
        titlesFile = new File(folder, "titles.yml");
        playerFile = new File(folder, "playerData.yml");
        
        if (!titlesFile.exists()) try { titlesFile.createNewFile(); } catch (IOException ignored) {}
        if (!playerFile.exists()) try { playerFile.createNewFile(); } catch (IOException ignored) {}
        
        titles = YamlConfiguration.loadConfiguration(titlesFile);
        players = YamlConfiguration.loadConfiguration(playerFile);
    }

    public static void createTitle(String id, String display, String preset) {
        titles.set(id + ".display", display);
        titles.set(id + ".preset", preset);
        titles.set(id + ".prefix", "");
        titles.set(id + ".suffix", "");
        save(titles, titlesFile);
    }

    public static boolean hasTitle(String id) {
        return titles.contains(id);
    }

    public static String getDisplay(String id) {
        return titles.getString(id + ".display", "");
    }

    public static String getPreset(String id) {
        return titles.getString(id + ".preset", "RGB");
    }

    public static Set<String> getAllTitles() {
        return titles.getKeys(false);
    }

    public static boolean hasTitles() {
        return !titles.getKeys(false).isEmpty();
    }

    public static void setPlayerTitle(String playerName, String titleId) {
        players.set(playerName, titleId);
        save(players, playerFile);
    }

    public static void removePlayerTitle(String playerName) {
        players.set(playerName, null);
        save(players, playerFile);
    }

    public static String getPlayerTitle(String playerName) {
        return players.getString(playerName);
    }

    public static boolean playerHasTitle(String playerName) {
        return players.contains(playerName);
    }

    private static void save(YamlConfiguration config, File file) {
        try { config.save(file); } catch (IOException ignored) {}
    }
}
