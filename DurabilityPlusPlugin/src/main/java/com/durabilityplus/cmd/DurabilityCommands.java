package com.durabilityplus.cmd;

import com.durabilityplus.DurabilityPlusPlugin;
import com.durabilityplus.logic.DurabilityService;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public class DurabilityCommands implements CommandExecutor {

    private final DurabilityPlusPlugin plugin;
    private final DurabilityService service;

    public DurabilityCommands(DurabilityPlusPlugin plugin, DurabilityService service) {
        this.plugin = plugin;
        this.service = service;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        String sub = args.length > 0 ? args[0].toLowerCase() : "";

        switch (sub) {
        
            case "unbreakable":
        if (!(sender instanceof Player pu)) {
            sender.sendMessage("§cPlayers only.");
            return true;
        }
        if (!sender.hasPermission("durabilityplus.modify")) {
            sender.sendMessage("§cNo permission: durabilityplus.modify");
            return true;
        }
        if (args.length != 2 || !(args[1].equalsIgnoreCase("true") || args[1].equalsIgnoreCase("false"))) {
            sender.sendMessage("§eUsage: /" + label + " unbreakable <true|false>");
            return true;
        }
        {
           boolean val = Boolean.parseBoolean(args[1]);
            if (service.setUnbreakable(pu, val)) {
                sender.sendMessage("§aSet Unbreakable to §6" + val + "§a for the item in your hand.");
            } else {
                sender.sendMessage("§cUnable to modify this item.");
            }
        }
                return true;

        case "toggleunbreakable":
            if (!(sender instanceof Player pu2)) {
                sender.sendMessage("§cPlayers only.");
                return true;
            }
            if (!sender.hasPermission("durabilityplus.modify")) {
                sender.sendMessage("§cNo permission: durabilityplus.modify");
                return true;
           }
            if (service.toggleUnbreakable(pu2)) {
                sender.sendMessage("§aToggled Unbreakable on the item in your hand.");
            } else {
                sender.sendMessage("§cUnable to modify this item.");
            }
                return true;
                
            case "setmultiplier":
                if (!sender.hasPermission("durabilityplus.edit")) {
                    sender.sendMessage("§cNo permission: durabilityplus.edit");
                    return true;
                }
                if (args.length != 2) {
                    sender.sendMessage("§eUsage: /" + label + " setmultiplier <value>");
                    return true;
                }
                try {
                    double v = Double.parseDouble(args[1]);
                    plugin.getConfig().set("globalMultiplier", v);
                    plugin.saveConfig();
                    plugin.reloadConfig();
                    plugin.getService().getClass(); // no-op; ensures service still alive
                    sender.sendMessage("§aGlobal multiplier set to §6" + v);
                } catch (NumberFormatException ex) {
                    sender.sendMessage("§cInvalid number: " + args[1]);
                }
                return true;

            case "add":
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§cPlayers only.");
                    return true;
                }
                if (!sender.hasPermission("durabilityplus.modify")) {
                    sender.sendMessage("§cNo permission: durabilityplus.modify");
                    return true;
                }
                if (args.length != 2) {
                    sender.sendMessage("§eUsage: /" + label + " add <amount>");
                    return true;
                }
                try {
                    int amt = Integer.parseInt(args[1]);
                    if (service.addDurability(p, amt)) {
                        sender.sendMessage("§aAdded §6" + amt + "§a durability to item in hand.");
                    } else {
                        sender.sendMessage("§cUnable to modify this item.");
                    }
                } catch (NumberFormatException ex) {
                    sender.sendMessage("§cInvalid number: " + args[1]);
                }
                return true;

            case "take":
                if (!(sender instanceof Player p2)) {
                    sender.sendMessage("§cPlayers only.");
                    return true;
                }
                if (!sender.hasPermission("durabilityplus.modify")) {
                    sender.sendMessage("§cNo permission: durabilityplus.modify");
                    return true;
                }
                if (args.length != 2) {
                    sender.sendMessage("§eUsage: /" + label + " take <amount>");
                    return true;
                }
                try {
                    int amt = Integer.parseInt(args[1]);
                    if (service.takeDurability(p2, amt)) {
                        sender.sendMessage("§aTook §6" + amt + "§a durability from item in hand.");
                    } else {
                        sender.sendMessage("§cUnable to modify this item.");
                    }
                } catch (NumberFormatException ex) {
                    sender.sendMessage("§cInvalid number: " + args[1]);
                }
                return true;

            case "set":
                if (!(sender instanceof Player p3)) {
                    sender.sendMessage("§cPlayers only.");
                    return true;
                }
                if (!sender.hasPermission("durabilityplus.modify")) {
                    sender.sendMessage("§cNo permission: durabilityplus.modify");
                    return true;
                }
                if (args.length != 2) {
                    sender.sendMessage("§eUsage: /" + label + " set <remaining>");
                    return true;
                }
                try {
                    int rem = Integer.parseInt(args[1]);
                    if (service.setRemaining(p3, rem)) {
                        sender.sendMessage("§aSet item remaining durability to §6" + rem + "§a.");
                    } else {
                        sender.sendMessage("§cUnable to modify this item.");
                    }
                } catch (NumberFormatException ex) {
                    sender.sendMessage("§cInvalid number: " + args[1]);
                }
                return true;

            case "reload":
                if (!sender.hasPermission("durabilityplus.edit")) {
                    sender.sendMessage("§cNo permission: durabilityplus.edit");
                    return true;
                }
                plugin.reloadConfig();
                // Clear caches on reload
                try {
                    var mm = new com.durabilityplus.logic.MaterialMatcher(plugin.getConfig());
                    // swap into service
                    var field = com.durabilityplus.logic.DurabilityService.class.getDeclaredField("matcher");
                    field.setAccessible(true);
                    field.set(plugin.getService(), mm);
                } catch (Exception ignored) {}
                sender.sendMessage("§aDurabilityPlus config reloaded.");
                return true;

            default:
                sender.sendMessage("§6DurabilityPlus Commands:");
                sender.sendMessage("§e/" + label + " setmultiplier <value> §7— set global multiplier (vanilla=1.0)");
                sender.sendMessage("§e/" + label + " add <amount> §7— add remaining durability to item in hand");
                sender.sendMessage("§e/" + label + " take <amount> §7— take remaining durability from item in hand");
                sender.sendMessage("§e/" + label + " set <remaining> §7— set exact remaining durability on item in hand");
                sender.sendMessage("§e/" + label + " reload §7— reload config");
                sender.sendMessage("§e/" + label + " unbreakable <true|false> §7— set Unbreakable on item in hand");
                sender.sendMessage("§e/" + label + " toggleunbreakable §7— toggle Unbreakable on item in hand");

                return true;
        }
    }
}
