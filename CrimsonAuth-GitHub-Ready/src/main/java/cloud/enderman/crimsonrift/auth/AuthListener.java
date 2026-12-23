package cloud.enderman.crimsonrift.auth;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthListener implements Listener {

    private static final Set<String> ALLOWED_COMMANDS = Set.of(
            "/login", "/log", "/register", "/reg"
    );

    private final CrimsonAuth plugin;
    private final Map<UUID, BukkitTask> timeoutTasks = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> remainingSeconds = new ConcurrentHashMap<>();

    public AuthListener(CrimsonAuth plugin) {
        this.plugin = plugin;
    }

    public void cleanupAll() {
        for (BukkitTask task : timeoutTasks.values()) {
            task.cancel();
        }
        timeoutTasks.clear();
        remainingSeconds.clear();
    }

    public void clearPlayerTasks(UUID uuid) {
        BukkitTask task = timeoutTasks.remove(uuid);
        if (task != null) task.cancel();
        remainingSeconds.remove(uuid);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (!plugin.getConfig().getBoolean("settings.prevent-duplicate-login", true)) return;
        String joiningName = event.getName();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getName().equalsIgnoreCase(joiningName)) {
                event.disallow(
                        AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                        ColorUtil.color("&#FF1E42&l✦ ᴄʀɪᴍꜱᴏɴ ʀɪꜰᴛ ✦\n\n&7That username is already online!")
                );
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        String ip = getIp(player);

        // Teleport to worldspawn on join (delayed so Paper/Multiverse does not override it)
        if (plugin.getConfig().getBoolean("settings.teleport-to-worldspawn-on-join", true)) {
            long delay = Math.max(0L, plugin.getConfig().getLong("settings.spawn-delay-ticks", 2L));
            if (delay <= 0L) {
                plugin.teleportToWorldSpawn(player);
            } else {
                Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.teleportToWorldSpawn(player), delay);
            }
        }

        // Reset failed attempts
        plugin.resetAttempts(uuid);

        // Check trusted IP session cache
        int sessionMinutes = plugin.getConfig().getInt("settings.session-timeout-minutes", 30);
        if (plugin.getStorage().isValidSession(player.getName(), ip, sessionMinutes)) {
            plugin.markAuthenticated(uuid);
            plugin.getStorage().updateSession(player.getName(), ip);
            player.sendMessage(plugin.msg("session-resumed"));
            return;
        }

        // Lock player until authenticated
        plugin.markUnauthenticated(uuid);
        if (plugin.getConfig().getBoolean("settings.apply-blindness", true)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, Integer.MAX_VALUE, 1, false, false, false));
        }

        boolean registered = plugin.getStorage().isRegistered(player.getName());
        sendPrompt(player, registered);
        startCountdownTask(player, registered);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        clearPlayerTasks(uuid);
        plugin.removePlayerState(uuid);
    }

    private void sendPrompt(Player player, boolean registered) {
        player.sendMessage(plugin.msg(registered ? "login-prompt" : "register-prompt"));
        String main = plugin.rawMsg("title-main");
        String sub = plugin.rawMsg(registered ? "title-login" : "title-register");
        player.showTitle(Title.title(
                ColorUtil.color(main),
                ColorUtil.color(sub),
                Title.Times.times(Duration.ofMillis(200), Duration.ofSeconds(4), Duration.ofMillis(400))
        ));
    }

    private void startCountdownTask(Player player, boolean registered) {
        UUID uuid = player.getUniqueId();
        clearPlayerTasks(uuid);

        int timeout = Math.max(10, plugin.getConfig().getInt("settings.auth-timeout-seconds", 60));
        int reminderInterval = Math.max(2, plugin.getConfig().getInt("settings.reminder-interval-seconds", 5));
        remainingSeconds.put(uuid, timeout);

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (!player.isOnline() || plugin.isAuthenticated(uuid)) {
                clearPlayerTasks(uuid);
                return;
            }
            int left = remainingSeconds.getOrDefault(uuid, 0) - 1;
            remainingSeconds.put(uuid, left);

            String abKey = registered ? "actionbar-login" : "actionbar-register";
            String abRaw = plugin.rawMsg(abKey).replace("{time}", String.valueOf(Math.max(0, left)));
            player.sendActionBar(ColorUtil.color(abRaw));

            if (left > 0 && left % reminderInterval == 0) {
                player.sendMessage(plugin.msg(registered ? "login-prompt" : "register-prompt"));
            }

            if (left <= 0) {
                clearPlayerTasks(uuid);
                player.kick(ColorUtil.color(plugin.rawMsg("kick-timeout")));
            }
        }, 20L, 20L);

        timeoutTasks.put(uuid, task);
    }

    public static String getIp(Player player) {
        var addr = player.getAddress();
        if (addr == null || addr.getAddress() == null) return "";
        return addr.getAddress().getHostAddress();
    }

    // --- Lockdown Event Handlers ---

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        if (plugin.isAuthenticated(event.getPlayer().getUniqueId())) return;
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;
        if (from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ()) {
            event.setTo(from.setDirection(to.getDirection()));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        if (!plugin.isAuthenticated(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(plugin.msg("chat-blocked"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (plugin.isAuthenticated(player.getUniqueId())) return;
        String lower = event.getMessage().toLowerCase().trim();
        String baseCmd = lower.split(" ")[0];
        if (!ALLOWED_COMMANDS.contains(baseCmd)) {
            event.setCancelled(true);
            player.sendMessage(plugin.msg("cmd-blocked"));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!plugin.isAuthenticated(event.getPlayer().getUniqueId())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.isAuthenticated(event.getPlayer().getUniqueId())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        if (!plugin.isAuthenticated(event.getPlayer().getUniqueId())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (!plugin.isAuthenticated(event.getPlayer().getUniqueId())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player p && !plugin.isAuthenticated(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player p && !plugin.isAuthenticated(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (event.getPlayer() instanceof Player p && !plugin.isAuthenticated(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player p && !plugin.isAuthenticated(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player p && !plugin.isAuthenticated(p.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
