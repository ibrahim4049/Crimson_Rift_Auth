package cloud.enderman.crimsonrift.auth;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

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

        getLogger().info("CrimsonAuth enabled (Paper 1.21.11 | Ultra-Lightweight PBKDF2 Auth)");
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

    public void completeAuthentication(Player player) {
        UUID uuid = player.getUniqueId();
        markAuthenticated(uuid);
        listener.clearPlayerTasks(uuid);
        player.removePotionEffect(PotionEffectType.BLINDNESS);
        player.clearTitle();
        player.sendActionBar(Component.empty());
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
