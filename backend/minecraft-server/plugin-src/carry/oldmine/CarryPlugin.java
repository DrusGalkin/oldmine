package oldmine;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public final class CarryPlugin extends JavaPlugin implements Listener {
    private AuthPlugin auth;

    @Override
    public void onEnable() {
        auth = (AuthPlugin) getServer().getPluginManager().getPlugin("OldmineAuth");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void onDisable() {
        for (Player player : getServer().getOnlinePlayers()) {
            detach(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEntityEvent event) {
        Player carrier = event.getPlayer();
        if (!carrier.isSneaking() || !(event.getRightClicked() instanceof Player)) {
            return;
        }
        Player passenger = (Player) event.getRightClicked();
        if (!auth.isAuthenticated(carrier) || !auth.isAuthenticated(passenger)
                || carrier == passenger || carrier.isDead() || passenger.isDead()
                || carrier.getWorld() != passenger.getWorld()
                || carrier.getLocation().distanceSquared(passenger.getLocation()) > 9
                || carrier.isInsideVehicle() || !carrier.isEmpty()
                || passenger.isInsideVehicle() || !passenger.isEmpty()) {
            return;
        }
        if (carrier.setPassenger(passenger)) {
            event.setCancelled(true);
            carrier.sendMessage("Use /throw to throw " + passenger.getName() + ".");
            passenger.sendMessage(carrier.getName() + " picked you up. Press sneak to dismount.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (!(sender instanceof Player) || !auth.isAuthenticated((Player) sender)) {
            sender.sendMessage("Sign in as a player first.");
            return true;
        }
        Player carrier = (Player) sender;
        Entity passenger = carrier.getPassenger();
        if (!(passenger instanceof Player) || !auth.isAuthenticated((Player) passenger)) {
            carrier.sendMessage("You are not carrying a player.");
            return true;
        }
        if (carrier.eject()) {
            Vector direction = carrier.getEyeLocation().getDirection().multiply(1.25);
            direction.setY(Math.max(0.35, direction.getY() + 0.3));
            passenger.setVelocity(direction);
        }
        return true;
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        detach(event.getPlayer());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        detach(event.getEntity());
    }

    private void detach(Player player) {
        if (player.getPassenger() instanceof Player) {
            player.eject();
        }
        if (player.getVehicle() instanceof Player) {
            player.leaveVehicle();
        }
    }
}
