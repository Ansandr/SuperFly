package me.ansandr.superfly.commands;

import me.ansandr.superfly.ArrowTrailManager;
import me.ansandr.superfly.ParticleTrail;
import me.ansandr.superfly.menu.TrailMenu;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.util.StringUtil;

import java.util.ArrayList;
import java.util.List;

public class TrailCommand implements TabExecutor {

    private final ArrowTrailManager manager;

    public TrailCommand(ArrowTrailManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Только для игроков");
            return true;
        }
        handle(manager, player, args, 0);
        return true;
    }

    public static void handle(ArrowTrailManager manager, Player player, String[] args, int from) {
        if (args.length <= from) {
            new TrailMenu(manager, player).open();
            return;
        }
        String arg = args[from];

        if (arg.equalsIgnoreCase("off")) {
            manager.deselect(player);
            player.sendMessage(Component.text("След выключен", NamedTextColor.YELLOW));
            return;
        }

        ParticleTrail style = manager.getStyle(arg);
        if (style == null) {
            player.sendMessage(Component.text("Такого стиля нет", NamedTextColor.RED));
        } else if (!manager.canUse(player, style)) {
            player.sendMessage(Component.text("Этот стиль не куплен", NamedTextColor.RED));
        } else {
            manager.select(player, style.id());
            player.sendMessage(Component.text("Выбран стиль: " + style.displayName(), NamedTextColor.GREEN));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1 || !(sender instanceof Player player)) return List.of();
        return complete(manager, player, args[0]);
    }

    public static List<String> complete(ArrowTrailManager manager, Player player, String prefix) {
        List<String> options = new ArrayList<>();
        options.add("off");
        for (ParticleTrail t : manager.getStyles()) {
            if (manager.canUse(player, t)) options.add(t.id());
        }
        List<String> result = new ArrayList<>();
        StringUtil.copyPartialMatches(prefix, options, result);
        return result;
    }
}