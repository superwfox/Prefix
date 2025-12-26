package sudark2.Sudark.prefix.Command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import sudark2.Sudark.prefix.File.TitleData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TitleTabCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("give", "remove", "[ 头衔ID ]"));
            return filter(completions, args[0]);
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("give") || sub.equals("remove")) {
            if (args.length == 2) {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    completions.add(p.getName());
                }
                return filter(completions, args[1]);
            }
            if (args.length == 3) {
                completions.addAll(TitleData.getAllTitles());
                return filter(completions, args[2]);
            }
        } else {
            if (args.length == 2) {
                completions.add("[ 头衔显示名称 ]");
                return completions;
            }
        }

        if (sub.equals("give") || sub.equals("remove")) return completions;

        if (args.length == 2) {
            return filter(completions, args[1]);
        }

        if (args.length == 3) {
            completions.add("RGB");
            completions.add("无");
            return filter(completions, args[2]);
        }

        return completions;
    }

    private List<String> filter(List<String> list, String prefix) {
        return list.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
