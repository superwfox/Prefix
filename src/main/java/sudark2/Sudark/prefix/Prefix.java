package sudark2.Sudark.prefix;

import org.bukkit.entity.TextDisplay;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import sudark2.Sudark.prefix.Command.TitleCommand;
import sudark2.Sudark.prefix.Command.TitleTabCompleter;
import sudark2.Sudark.prefix.File.TitleData;
import sudark2.Sudark.prefix.Title.TitleBoard;
import sudark2.Sudark.prefix.Title.TitleListener;

import static sudark2.Sudark.prefix.Title.TitleListener.topTag;

public final class Prefix extends JavaPlugin {

    @Override
    public void onEnable() {
        TitleData.init(this);
        getCommand("titleTag").setExecutor(new TitleCommand());
        getCommand("titleTag").setTabCompleter(new TitleTabCompleter());
        getServer().getPluginManager().registerEvents(new TitleListener(), this);
        TitleBoard.startRgbTask(this);
    }

    public static Plugin get() {
        return JavaPlugin.getPlugin(Prefix.class);
    }

    @Override
    public void onDisable() {
        topTag.forEach((k, t) -> {
            if (t != null) t.remove();
        });
    }
}
