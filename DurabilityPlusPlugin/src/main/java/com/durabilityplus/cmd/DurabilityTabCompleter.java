package com.durabilityplus.cmd;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DurabilityTabCompleter implements TabCompleter {

    private static final List<String> SUBS = Arrays.asList(
        "setmultiplier", "add", "take", "set", "reload", "unbreakable", "toggleunbreakable"
    );

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            // Suggest subcommands
            String start = args[0].toLowerCase();
            return SUBS.stream()
                    .filter(s -> s.startsWith(start))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();

            switch (sub) {
                case "unbreakable":
                    return Arrays.asList("true", "false").stream()
                            .filter(v -> v.startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
            
                case "setmultiplier":
                    // Common multiplier values
                    return Arrays.asList("0.0", "0.5", "1.0", "2.0", "5.0").stream()
                            .filter(v -> v.startsWith(args[1]))
                            .collect(Collectors.toList());

                case "add":
                case "take":
                case "set":
                    // Common durability amounts
                    return Arrays.asList("1", "10", "50", "100", "500").stream()
                            .filter(v -> v.startsWith(args[1]))
                            .collect(Collectors.toList());
            }
        }

        return new ArrayList<>();
    }
}
