package sudark2.Sudark.prefix.Command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import sudark2.Sudark.prefix.File.TitleData;
import sudark2.Sudark.prefix.Title.TitleBoard;

public class TitleCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§7用法: /titleTag <名称> <显示名称> [预设]");
            sender.sendMessage("§7子命令: /titleTag give/remove <玩家> <称号>");
            return true;
        }

        String sub = args[0].toLowerCase();

        if (sub.equals("give")) {
            if (args.length < 3) {
                sender.sendMessage("§7用法: /titleTag give <玩家> <称号>");
                return true;
            }
            if (!TitleData.hasTitles()) {
                sender.sendMessage("§7还没有创建称号");
                return true;
            }
            String playerName = args[1];
            String titleId = args[2];
            if (!TitleData.hasTitle(titleId)) {
                sender.sendMessage("§7称号不存在: " + titleId);
                return true;
            }
            TitleData.setPlayerTitle(playerName, titleId);
            Player target = Bukkit.getPlayer(playerName);
            if (target != null) TitleBoard.refreshPlayer(target);
            sender.sendMessage("§e已给予 " + playerName + " 称号: " + titleId);
            return true;
        }

        if (sub.equals("remove")) {
            if (args.length < 3) {
                sender.sendMessage("§7用法: /titleTag remove <玩家> <称号>");
                return true;
            }
            if (!TitleData.hasTitles()) {
                sender.sendMessage("§7还没有创建称号");
                return true;
            }
            String playerName = args[1];
            String titleId = args[2];
            String current = TitleData.getPlayerTitle(playerName);
            if (current == null || !current.equals(titleId)) {
                sender.sendMessage("§7该玩家没有此称号");
                return true;
            }
            TitleData.removePlayerTitle(playerName);
            Player target = Bukkit.getPlayer(playerName);
            if (target != null) TitleBoard.refreshPlayer(target);
            sender.sendMessage("§e已移除 " + playerName + " 的称号");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage("§7用法: /titleTag <名称> <显示名称> [预设]");
            return true;
        }

        String id = args[0];
        String display = TitleBoard.translateColor(args[1]);
        String preset = args.length >= 3 ? args[2] : "";

        if (TitleData.hasTitle(id)) {
            sender.sendMessage("§7称号已存在: " + id);
            return true;
        }

        TitleData.createTitle(id, display, preset);
        sender.sendMessage("§e已创建称号: " + id);
        return true;
    }
}
