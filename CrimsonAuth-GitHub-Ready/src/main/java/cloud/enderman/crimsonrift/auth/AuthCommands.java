package cloud.enderman.crimsonrift.auth;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AuthCommands implements CommandExecutor {

    private final CrimsonAuth plugin;

    public AuthCommands(CrimsonAuth plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String cmd = command.getName().toLowerCase();

        if (cmd.equals("authadmin")) {
            return handleAdmin(sender, args);
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        return switch (cmd) {
            case "register" -> handleRegister(player, args);
            case "login" -> handleLogin(player, args);
            case "changepassword" -> handleChangePassword(player, args);
            default -> true;
        };
    }

    private boolean handleRegister(Player player, String[] args) {
        if (plugin.isAuthenticated(player.getUniqueId())) {
            player.sendMessage(plugin.msg("already-logged-in"));
            return true;
        }
        if (plugin.getStorage().isRegistered(player.getName())) {
            player.sendMessage(plugin.msg("already-registered"));
            return true;
        }
        if (args.length < 2) {
            player.sendMessage(plugin.msg("register-prompt"));
            return true;
        }

        String pass = args[0];
        String confirm = args[1];
        int minLen = plugin.getConfig().getInt("settings.min-password-length", 6);
        int maxLen = plugin.getConfig().getInt("settings.max-password-length", 32);

        if (pass.length() < minLen || pass.length() > maxLen) {
            String text = plugin.rawMsg("prefix") + plugin.rawMsg("password-length")
                    .replace("{min}", String.valueOf(minLen))
                    .replace("{max}", String.valueOf(maxLen));
            player.sendMessage(ColorUtil.color(text));
            return true;
        }
        if (!pass.equals(confirm)) {
            player.sendMessage(plugin.msg("password-mismatch"));
            return true;
        }

        int iterations = Math.max(50000, plugin.getConfig().getInt("settings.pbkdf2-iterations", 120000));
        plugin.getStorage().register(player.getName(), pass, AuthListener.getIp(player), iterations);
        plugin.completeAuthentication(player);
        player.sendMessage(plugin.msg("register-success"));
        return true;
    }

    private boolean handleLogin(Player player, String[] args) {
        if (plugin.isAuthenticated(player.getUniqueId())) {
            player.sendMessage(plugin.msg("already-logged-in"));
            return true;
        }
        if (!plugin.getStorage().isRegistered(player.getName())) {
            player.sendMessage(plugin.msg("not-registered"));
            return true;
        }
        if (args.length < 1) {
            player.sendMessage(plugin.msg("login-prompt"));
            return true;
        }

        if (plugin.getStorage().verifyPassword(player.getName(), args[0])) {
            plugin.getStorage().updateSession(player.getName(), AuthListener.getIp(player));
            plugin.completeAuthentication(player);
            player.sendMessage(plugin.msg("login-success"));
            return true;
        }

        int maxAttempts = Math.max(1, plugin.getConfig().getInt("settings.max-login-attempts", 5));
        int attempts = plugin.incrementAttempts(player.getUniqueId());
        int left = Math.max(0, maxAttempts - attempts);

        if (attempts >= maxAttempts) {
            plugin.getListener().clearPlayerTasks(player.getUniqueId());
            player.kick(ColorUtil.color(plugin.rawMsg("kick-attempts")));
        } else {
            String text = plugin.rawMsg("prefix") + plugin.rawMsg("wrong-password")
                    .replace("{left}", String.valueOf(left));
            player.sendMessage(ColorUtil.color(text));
        }
        return true;
    }

    private boolean handleChangePassword(Player player, String[] args) {
        if (!plugin.isAuthenticated(player.getUniqueId())) {
            player.sendMessage(plugin.msg("cmd-blocked"));
            return true;
        }
        if (args.length < 2) {
            player.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Usage: &#FFB800/changepassword <oldPassword> <newPassword>"));
            return true;
        }

        if (!plugin.getStorage().verifyPassword(player.getName(), args[0])) {
            player.sendMessage(plugin.msg("change-wrong-old"));
            return true;
        }

        String newPass = args[1];
        int minLen = plugin.getConfig().getInt("settings.min-password-length", 6);
        int maxLen = plugin.getConfig().getInt("settings.max-password-length", 32);
        if (newPass.length() < minLen || newPass.length() > maxLen) {
            String text = plugin.rawMsg("prefix") + plugin.rawMsg("password-length")
                    .replace("{min}", String.valueOf(minLen))
                    .replace("{max}", String.valueOf(maxLen));
            player.sendMessage(ColorUtil.color(text));
            return true;
        }

        int iterations = Math.max(50000, plugin.getConfig().getInt("settings.pbkdf2-iterations", 120000));
        plugin.getStorage().updatePassword(player.getName(), newPass, iterations);
        player.sendMessage(plugin.msg("change-success"));
        return true;
    }

    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("crimsonauth.admin")) {
            sender.sendMessage(plugin.msg("no-permission"));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Usage: &#FFB800/authadmin <unregister|reload|status> [player]"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                plugin.reloadConfig();
                plugin.getStorage().load();
                sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&#38D399CrimsonAuth config & players reloaded."));
            }
            case "status" -> {
                sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Registered accounts: &#FFB800" +
                        plugin.getStorage().getRegisteredCount() + " &8| &7Online: &#38D399" + Bukkit.getOnlinePlayers().size()));
            }
            case "unregister" -> {
                if (args.length < 2) {
                    sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Usage: &#FFB800/authadmin unregister <player>"));
                    return true;
                }
                String targetName = args[1];
                boolean ok = plugin.getStorage().unregister(targetName);
                if (ok) {
                    Player online = Bukkit.getPlayerExact(targetName);
                    if (online != null) {
                        online.kick(ColorUtil.color("&#FF1E42&l✦ ᴄʀɪᴍꜱᴏɴ ʀɪꜰᴛ ✦\n\n&7Your account was reset by staff.\n&7Please rejoin and run &#FF6B35/register&7."));
                    }
                    sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&#38D399Unregistered &#FFB800" + targetName + "&#38D399."));
                } else {
                    sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&#FF1E42Account not found: &7" + targetName));
                }
            }
            default -> sender.sendMessage(ColorUtil.color(plugin.rawMsg("prefix") + "&7Usage: &#FFB800/authadmin <unregister|reload|status> [player]"));
        }
        return true;
    }
}
