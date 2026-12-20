package cloud.enderman.crimsonrift.auth;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class AuthStorage {

    private final JavaPlugin plugin;
    private final File file;
    private final SecureRandom random = new SecureRandom();
    private final Map<String, AuthRecord> cache = new ConcurrentHashMap<>();
    private final Object saveLock = new Object();

    public record AuthRecord(String key, String displayName, String hash, String salt,
                             int iterations, String lastIp, long lastLoginEpochMs) {}

    public AuthStorage(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        load();
    }

    private String normalize(String playerName) {
        return playerName.toLowerCase();
    }

    public void load() {
        cache.clear();
        if (!file.exists()) {
            plugin.getDataFolder().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not create players.yml", e);
            }
            return;
        }
        FileConfiguration data = YamlConfiguration.loadConfiguration(file);
        var section = data.getConfigurationSection("accounts");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            String base = "accounts." + key + ".";
            String displayName = data.getString(base + "name", key);
            String hash = data.getString(base + "hash");
            String salt = data.getString(base + "salt");
            int iterations = data.getInt(base + "iterations", 120000);
            String lastIp = data.getString(base + "last-ip", "");
            long lastLogin = data.getLong(base + "last-login", 0L);
            if (hash != null && salt != null) {
                cache.put(key.toLowerCase(), new AuthRecord(key.toLowerCase(), displayName, hash, salt, iterations, lastIp, lastLogin));
            }
        }
        plugin.getLogger().info("Loaded " + cache.size() + " registered account(s).");
    }

    public boolean isRegistered(String playerName) {
        return cache.containsKey(normalize(playerName));
    }

    public AuthRecord getRecord(String playerName) {
        return cache.get(normalize(playerName));
    }

    public int getRegisteredCount() {
        return cache.size();
    }

    public void register(String playerName, String rawPassword, String ip, int iterations) {
        String key = normalize(playerName);
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        String saltB64 = Base64.getEncoder().encodeToString(saltBytes);
        String hashB64 = hashPassword(rawPassword, saltBytes, iterations);
        cache.put(key, new AuthRecord(key, playerName, hashB64, saltB64, iterations, ip, System.currentTimeMillis()));
        saveAsync();
    }

    public boolean verifyPassword(String playerName, String rawPassword) {
        AuthRecord rec = cache.get(normalize(playerName));
        if (rec == null) return false;
        byte[] saltBytes = Base64.getDecoder().decode(rec.salt());
        String candidate = hashPassword(rawPassword, saltBytes, rec.iterations());
        return MessageDigest.isEqual(
                Base64.getDecoder().decode(rec.hash()),
                Base64.getDecoder().decode(candidate)
        );
    }

    public void updateSession(String playerName, String ip) {
        String key = normalize(playerName);
        AuthRecord rec = cache.get(key);
        if (rec == null) return;
        cache.put(key, new AuthRecord(key, playerName, rec.hash(), rec.salt(), rec.iterations(), ip, System.currentTimeMillis()));
        saveAsync();
    }

    public void updatePassword(String playerName, String newRawPassword, int iterations) {
        String key = normalize(playerName);
        AuthRecord rec = cache.get(key);
        if (rec == null) return;
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        String saltB64 = Base64.getEncoder().encodeToString(saltBytes);
        String hashB64 = hashPassword(newRawPassword, saltBytes, iterations);
        cache.put(key, new AuthRecord(key, playerName, hashB64, saltB64, iterations, rec.lastIp(), System.currentTimeMillis()));
        saveAsync();
    }

    public boolean unregister(String playerName) {
        AuthRecord removed = cache.remove(normalize(playerName));
        if (removed != null) {
            saveAsync();
            return true;
        }
        return false;
    }

    public boolean isValidSession(String playerName, String ip, int sessionTimeoutMinutes) {
        if (sessionTimeoutMinutes <= 0 || ip == null || ip.isEmpty()) return false;
        AuthRecord rec = cache.get(normalize(playerName));
        if (rec == null || rec.lastIp() == null || !rec.lastIp().equals(ip)) return false;
        long elapsedMs = System.currentTimeMillis() - rec.lastLoginEpochMs();
        return elapsedMs >= 0 && elapsedMs <= sessionTimeoutMinutes * 60_000L;
    }

    private String hashPassword(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] encoded = skf.generateSecret(spec).getEncoded();
            spec.clearPassword();
            return Base64.getEncoder().encodeToString(encoded);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    public void saveAsync() {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, this::saveSync);
    }

    public void saveSync() {
        synchronized (saveLock) {
            FileConfiguration data = new YamlConfiguration();
            for (AuthRecord rec : cache.values()) {
                String base = "accounts." + rec.key() + ".";
                data.set(base + "name", rec.displayName());
                data.set(base + "hash", rec.hash());
                data.set(base + "salt", rec.salt());
                data.set(base + "iterations", rec.iterations());
                data.set(base + "last-ip", rec.lastIp());
                data.set(base + "last-login", rec.lastLoginEpochMs());
            }
            try {
                data.save(file);
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not save players.yml", e);
            }
        }
    }
}
