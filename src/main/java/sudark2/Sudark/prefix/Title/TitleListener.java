package sudark2.Sudark.prefix.Title;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Display;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static sudark2.Sudark.prefix.Prefix.get;

public class TitleListener implements Listener {

    public static final Map<UUID, TextDisplay> topTag = new ConcurrentHashMap<>();

    private static final float SCALE = 1.5f;
    private static final float TOP_EXTRA_Y = 1.05f;

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        TitleBoard.setupPlayer(e.getPlayer());

        Player p = e.getPlayer();

        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        Team team = main.getEntryTeam(p.getName());

        cleanupDisplays(p);
        TextDisplay top = spawnTextDisplay(p, "[§b友§f]", TOP_EXTRA_Y, SCALE);

        p.addPassenger(top);
        topTag.put(p.getUniqueId(), top);

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.hideEntity(get(), top);
        }

        for (Player viewer : Bukkit.getOnlinePlayers()) {
            applyTopVisibility(viewer, p, team);

            Team viewerTeam = main.getEntryTeam(viewer.getName());
            applyTopVisibility(p, viewer, viewerTeam);
        }

        p.hideEntity(get(), top);
    }

    private void applyTopVisibility(Player viewer, Player target, Team targetTeamOnMain) {
        TextDisplay targetTop = topTag.get(target.getUniqueId());
        if (targetTop == null) return;

        Scoreboard main = Bukkit.getScoreboardManager().getMainScoreboard();
        Team viewerTeam = main.getEntryTeam(viewer.getName());

        boolean sameTeam = (viewerTeam != null && targetTeamOnMain != null && viewerTeam.equals(targetTeamOnMain));

        if (sameTeam) {
            viewer.showEntity(get(), targetTop);
        } else {
            viewer.hideEntity(get(), targetTop);
        }
    }

    private TextDisplay spawnTextDisplay(Player owner, String text, float yOffset, float scale) {
        TextDisplay td = owner.getWorld().spawn(owner.getLocation(), TextDisplay.class, ent -> {
            ent.setPersistent(false);
            ent.setBillboard(Display.Billboard.CENTER); // 始终朝向观察者

            ent.setText(text);

            Transformation tf = new Transformation(
                    new Vector3f(0f, yOffset, 0f),              // 平移
                    new Quaternionf(),                         // 左旋转
                    new Vector3f(scale, scale, scale),         // 缩放
                    new Quaternionf()                          // 右旋转
            );
            ent.setTransformation(tf);

            ent.setViewRange(1.0f); // 视距（按需调大）
        });
        return td;
    }

    private void cleanupDisplays(Player p) {
        UUID uuid = p.getUniqueId();
        TextDisplay t = topTag.remove(uuid);
        if (t != null && !t.isDead()) t.remove();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        TitleBoard.removePlayer(e.getPlayer());
        cleanupDisplays(e.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();

        Scoreboard sb = p.getScoreboard();
        Team t = sb.getEntryTeam(p.getName());

        String prefix = (t != null) ? nullToEmpty(t.getDisplayName()) : "";
        String suffix = (t != null) ? nullToEmpty(t.getSuffix()) : "";

        e.setFormat(prefix + ChatColor.RESET + "<" + p.getName() + ">" + suffix + org.bukkit.ChatColor.RESET + ": %2$s");
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

}
