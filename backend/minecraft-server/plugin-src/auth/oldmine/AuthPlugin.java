package oldmine;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.plugin.java.JavaPlugin;

public final class AuthPlugin extends JavaPlugin implements Listener {
    private static final long SESSION_MS = TimeUnit.HOURS.toMillis(24);
    private static final long LOGIN_MS = TimeUnit.MINUTES.toMillis(1);
    private static final String SERVICE = "http://127.0.0.1:8124";
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_]{3,16}");

    private final Map<Player, Login> players = new ConcurrentHashMap<>();
    private boolean checkingPassword;

    private static final class Login {
        final long deadline = System.currentTimeMillis() + LOGIN_MS;
        volatile long expiresAt;
    }

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        for (Player player : getServer().getOnlinePlayers()) {
            beginLogin(player);
        }
        getServer().getScheduler().runTaskTimer(this, new Runnable() {
            @Override
            public void run() {
                kickExpiredPlayers();
            }
        }, 20L, 20L);
    }

    private void kickExpiredPlayers() {
        long now = System.currentTimeMillis();
        for (Map.Entry<Player, Login> entry : players.entrySet()) {
            Login login = entry.getValue();
            if (now >= (login.expiresAt == 0 ? login.deadline : login.expiresAt)) {
                entry.getKey().kickPlayer("Authentication expired. Reconnect and use /pass.");
            }
        }
    }

    @Override
    public void onDisable() {
        players.clear();
        checkingPassword = false;
    }

    public boolean isAuthenticated(Player player) {
        Login login = players.get(player);
        return isEnabled() && login != null && login.expiresAt > System.currentTimeMillis();
    }

    private static String key(Player player) {
        return player.getName().toLowerCase(Locale.ROOT);
    }

    private Path sessionFile(Player player) {
        return getDataFolder().toPath().resolve(key(player) + ".properties");
    }

    private long loadSession(Player player) {
        if (!NAME.matcher(player.getName()).matches()
                || !player.getAddress().getAddress().isLoopbackAddress()) {
            return 0;
        }
        Properties session = new Properties();
        Path file = sessionFile(player);
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        try (InputStream input = Files.newInputStream(file)) {
            session.load(input);
            if (player.getAddress().getAddress().getHostAddress().equals(session.getProperty("address"))) {
                long expiresAt = Long.parseLong(session.getProperty("expiresAt"));
                long now = System.currentTimeMillis();
                if (expiresAt > now && expiresAt <= now + SESSION_MS) {
                    return expiresAt;
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            getLogger().warning("Could not read the saved login session for " + player.getName());
        }
        return 0;
    }

    private void saveSession(Player player, long expiresAt) throws IOException {
        Path directory = Files.createDirectories(getDataFolder().toPath());
        Path temporary = Files.createTempFile(directory, "session-", ".tmp");
        try {
            Properties session = new Properties();
            session.setProperty("address", player.getAddress().getAddress().getHostAddress());
            session.setProperty("expiresAt", Long.toString(expiresAt));
            try (OutputStream output = Files.newOutputStream(temporary)) {
                session.store(output, null);
            }
            Files.move(temporary, sessionFile(player), StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    private static int request(String path, String password) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(SERVICE + path).openConnection(java.net.Proxy.NO_PROXY);
            connection.setConnectTimeout(1000);
            connection.setReadTimeout(2000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("X-Oldmine-Minecraft", "1");
            if (password != null) {
                byte[] form = ("password=" + URLEncoder.encode(password, "UTF-8"))
                        .getBytes(StandardCharsets.UTF_8);
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                connection.setFixedLengthStreamingMode(form.length);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(form);
                }
            }
            return connection.getResponseCode();
        } catch (IOException e) {
            return 503;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onLogin(PlayerLoginEvent event) {
        if (event.getResult() != PlayerLoginEvent.Result.ALLOWED) {
            return;
        }
        String name = event.getPlayer().getName();
        if (event.getAddress() == null || !event.getAddress().isLoopbackAddress()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "Connect from this computer.");
        } else if (!NAME.matcher(name).matches()) {
            event.disallow(PlayerLoginEvent.Result.KICK_OTHER, "Invalid Oldmine username.");
        } else {
            int status = request("/registered/" + name, null);
            if (status != 204) {
                event.disallow(PlayerLoginEvent.Result.KICK_OTHER, status == 404
                        ? "Register this username on the Oldmine website."
                        : "Oldmine authentication is unavailable.");
            }
        }
    }

    private void beginLogin(Player player) {
        Login login = new Login();
        login.expiresAt = loadSession(player);
        players.put(player, login);
        player.sendMessage(isAuthenticated(player)
                ? "Oldmine session restored." : "Use /pass PASSWORD within 60 seconds.");
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        beginLogin(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        players.remove(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        String message = event.getMessage();
        int separator = message.indexOf(' ');
        String label = (separator < 0 ? message : message.substring(0, separator)).toLowerCase(Locale.ROOT);
        if (label.equals("/pass") || label.equals("/oldmineauth:pass")) {
            event.setCancelled(true);
            event.setMessage("/pass");
            verify(event.getPlayer(), separator < 0 ? "" : message.substring(separator + 1));
        } else if (!isAuthenticated(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        sender.sendMessage("Use /pass PASSWORD directly in the Minecraft client.");
        return true;
    }

    private void verify(final Player player, final String password) {
        final Login login = players.get(player);
        if (login == null || System.currentTimeMillis() >= login.deadline || isAuthenticated(player)) {
            player.sendMessage(isAuthenticated(player) ? "You are already signed in." : "Reconnect to sign in.");
            return;
        }
        if (password.isEmpty() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            player.sendMessage("Use /pass PASSWORD.");
            return;
        }
        if (checkingPassword) {
            player.sendMessage("Try again in a moment.");
            return;
        }
        checkingPassword = true;
        final String name = player.getName();
        getServer().getScheduler().runTaskAsynchronously(this, new Runnable() {
            @Override
            public void run() {
                final int status = request("/login/" + name, password);
                if (isEnabled()) {
                    getServer().getScheduler().runTask(AuthPlugin.this, new Runnable() {
                        @Override
                        public void run() {
                            completeLogin(player, login, status);
                        }
                    });
                }
            }
        });
    }

    private void completeLogin(Player player, Login login, int status) {
        checkingPassword = false;
        if (players.get(player) != login || System.currentTimeMillis() >= login.deadline) {
            return;
        }
        switch (status) {
            case 204:
                long expiresAt = System.currentTimeMillis() + SESSION_MS;
                try {
                    saveSession(player, expiresAt);
                    login.expiresAt = expiresAt;
                    player.sendMessage("Signed in for 24 hours.");
                } catch (IOException e) {
                    getLogger().warning("Could not save the login session for " + player.getName());
                    player.sendMessage("Could not save your session. Contact the server administrator.");
                }
                break;
            case 400:
            case 401:
                player.sendMessage("Incorrect Oldmine password.");
                break;
            case 429:
                player.sendMessage("Try again in a moment.");
                break;
            default:
                player.sendMessage("Oldmine authentication is unavailable.");
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (!isAuthenticated(event.getPlayer()) && to != null
                && (from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onTeleport(PlayerTeleportEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onPortal(PlayerPortalEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        if (!isAuthenticated(event.getPlayer())
                || (event.getRightClicked() instanceof Player
                    && !isAuthenticated((Player) event.getRightClicked()))) event.setCancelled(true);
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event) {
        if (!isAuthenticated(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler
    public void onInventory(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player && !isAuthenticated((Player) event.getWhoClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onVehicle(VehicleEnterEvent event) {
        if (event.getEntered() instanceof Player && !isAuthenticated((Player) event.getEntered())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && !isAuthenticated((Player) event.getEntity())) {
            event.setCancelled(true);
        }
        if (event instanceof EntityDamageByEntityEvent) {
            Object attacker = ((EntityDamageByEntityEvent) event).getDamager();
            if (attacker instanceof Projectile) {
                attacker = ((Projectile) attacker).getShooter();
            }
            if (attacker instanceof Player && !isAuthenticated((Player) attacker)) {
                event.setCancelled(true);
            }
        }
    }
}
