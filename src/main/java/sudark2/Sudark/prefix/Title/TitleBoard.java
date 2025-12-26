package sudark2.Sudark.prefix.Title;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import sudark2.Sudark.prefix.File.TitleData;

import java.util.*;

public class TitleBoard {
    private static final Scoreboard scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
    private static final Map<UUID, Team> playerTeams = new HashMap<>();
    private static final Set<UUID> rgbPlayers = new HashSet<>();
    private static final String[] RGB_COLORS = {"§c", "§6", "§e", "§a", "§b", "§9", "§d"};
    private static int rgbOffset = 0;

    public static void startRgbTask(Plugin plugin) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (rgbPlayers.isEmpty()) return;
                rgbOffset++;
                for (UUID uuid : rgbPlayers) {
                    Player player = Bukkit.getPlayer(uuid);
                    if (player == null) continue;
                    Team team = playerTeams.get(uuid);
                    if (team == null) continue;
                    
                    String titleId = TitleData.getPlayerTitle(player.getName());
                    if (titleId == null) continue;
                    String display = TitleData.getDisplay(titleId);
                    team.setPrefix(applyRgb(display, rgbOffset) + " ");
                    team.setDisplayName(applyRgb(display, rgbOffset));
                }
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    public static void setupPlayer(Player player) {
        player.setScoreboard(scoreboard);
        
        String titleId = TitleData.getPlayerTitle(player.getName());
        String prefix = "";
        boolean isRgb = false;
        
        if (titleId != null && TitleData.hasTitle(titleId)) {
            String display = TitleData.getDisplay(titleId);
            String preset = TitleData.getPreset(titleId);
            if ("RGB".equalsIgnoreCase(preset)) {
                prefix = applyRgb(display, rgbOffset) + " ";
                isRgb = true;
            } else {
                prefix = display + " ";
            }
        }
        
        String suffix = getMainScoreboardSuffix(player);
        
        Team team = scoreboard.registerNewTeam("p_" + player.getUniqueId().toString().substring(0, 8));
        team.addEntry(player.getName());
        team.setPrefix(prefix);
        team.setSuffix(suffix);
        team.setDisplayName(prefix);
        
        playerTeams.put(player.getUniqueId(), team);
        
        if (isRgb) {
            rgbPlayers.add(player.getUniqueId());
        } else {
            rgbPlayers.remove(player.getUniqueId());
        }
    }

    public static void removePlayer(Player player) {
        Team team = playerTeams.remove(player.getUniqueId());
        rgbPlayers.remove(player.getUniqueId());
        if (team != null) team.unregister();
    }

    public static void refreshPlayer(Player player) {
        removePlayer(player);
        setupPlayer(player);
    }

    public static void refreshAllPlayers() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            refreshPlayer(p);
        }
    }

    private static String getMainScoreboardSuffix(Player player) {
        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        Team mainTeam = main.getEntryTeam(player.getName());
        if (mainTeam != null) {
            String displayName = mainTeam.getDisplayName();
            return displayName != null && !displayName.isEmpty() ? " " + displayName : "";
        }
        return "";
    }

    private static String applyRgb(String display, int offset) {
        String clean = display.replaceAll("§.", "");
        StringBuilder result = new StringBuilder();
        int colorIndex = offset;
        for (char c : clean.toCharArray()) {
            if (c == ' ') {
                result.append(c);
            } else {
                result.append(RGB_COLORS[colorIndex % RGB_COLORS.length]).append(c);
                colorIndex++;
            }
        }
        return result.toString();
    }

    public static String translateColor(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
