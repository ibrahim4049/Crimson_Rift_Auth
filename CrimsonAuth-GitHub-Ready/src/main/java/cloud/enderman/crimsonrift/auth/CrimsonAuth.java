package cloud.enderman.crimsonrift.auth;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CrimsonAuth extends JavaPlugin {

    private AuthStorage storage;
    private AuthListener listener;
    private final Set<UUID> authenticated = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> failedAttempts = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.storage = new AuthStorage(this);
        this.listener = new AuthListener(this);

        getServer().getPluginManager().registerEvents(listener, this);

        AuthCommands commands = new AuthCommands(this);
        for (String name : new String[]{"register", "login", "changepassword", "authadmin"}) {
            var cmd = getCommand(name);
            if (cmd != null) {
                cmd.setExecutor(commands);
            }
        }

        getLogger().info("CrimsonAuth v1.1.0 enabled (Paper 1.21.11 | PBKDF2 Auth + WorldSpawn Fix)");
    }

    @Override
    public void onDisable() {
        if (listener != null) listener.cleanupAll();
        if (storage != null) storage.saveSync();
        authenticated.clear();
        failedAttempts.clear();
    }

    public AuthStorage getStorage() {
        return storage;
    }

    public AuthListener getListener() {
        return listener;
    }

    public boolean isAuthenticated(UUID uuid) {
        return authenticated.contains(uuid);
    }

    public void markAuthenticated(UUID uuid) {
        authenticated.add(uuid);
        failedAttempts.remove(uuid);
    }

    public void markUnauthenticated(UUID uuid) {
        authenticated.remove(uuid);
    }

    /**
     * Resolves the configured lobby world spawn, falling back to the primary
     * server world's spawn location (/setworldspawn).
     */
    public Location getWorldSpawnLocation() {
        String lobbyName = getConfig().getString("settings.lobby-world", "lobby");
        if (lobbyName != null && !lobbyName.trim().isEmpty()) {
            World lobby = Bukkit.getWorld(lobbyName.trim());
            if (lobby != null) {
                return lobby.getSpawnLocation();
            }
        }
        List<World> worlds = Bukkit.getWorlds();
        if (!worlds.isEmpty()) {
            return worlds.get(0).getSpawnLocation();
        }
        return null;
    }

    public void teleportToWorldSpawn(Player player) {
        if (player == null || !player.isOnline()) return;
        Location spawn = getWorldSpawnLocation();
        if (spawn != null && spawn.getWorld() != null) {
            player.teleport(spawn);
        }
    }

    public void completeAuthentication(Player player) {
        UUID uuid = player.getUniqueId();
        markAuthenticated(uuid);
        listener.clearPlayerTasks(uuid);
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.clearTitle();
        player.sendActionBar(Component.empty());

        if (getConfig().getBoolean("settings.teleport-to-worldspawn-after-login", true)) {
            teleportToWorldSpawn(player);
        }
    }

    public int incrementAttempts(UUID uuid) {
        return failedAttempts.merge(uuid, 1, Integer::sum);
    }

    public void resetAttempts(UUID uuid) {
        failedAttempts.remove(uuid);
    }

    public void removePlayerState(UUID uuid) {
        authenticated.remove(uuid);
        failedAttempts.remove(uuid);
    }

    public String rawMsg(String key) {
        return getConfig().getString("messages." + key, "");
    }

    public Component msg(String key) {
        return ColorUtil.color(rawMsg("prefix") + rawMsg(key));
    }
}
