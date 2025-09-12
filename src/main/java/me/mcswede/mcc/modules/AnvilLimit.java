package me.mcswede.mcc.modules;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerAbilities;

import me.mcswede.mcc.MyCraftCore;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.jetbrains.annotations.NotNull;

public class AnvilLimit implements Listener{
    private final MyCraftCore plugin;
    public AnvilLimit(MyCraftCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onInventoryOpen(@NotNull InventoryOpenEvent event) {
        if (!(event.getInventory() instanceof AnvilView)) {
            return;
        }

        ((AnvilView) event.getInventory()).setMaximumRepairCost(constrainAnvilMax(plugin.getConfig().getInt("anvillimit.limit", 32767)));

        if (event.getPlayer() instanceof Player
                && event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            setInstantBuild((Player) event.getPlayer(), true);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onInventoryClose(@NotNull InventoryCloseEvent event) {
        if (event.getInventory() instanceof AnvilView
                && event.getPlayer() instanceof Player
                && event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            setInstantBuild((Player) event.getPlayer(), false);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    private void onPrepareAnvil(@NotNull PrepareAnvilEvent event) {
        if (!(event.getView().getPlayer() instanceof Player)
                || event.getView().getPlayer().getGameMode() == GameMode.CREATIVE) {
            return;
        }

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            AnvilView anvil = event.getView();
            ItemStack input2 = anvil.getItem(1);
            setInstantBuild(
                    (Player) event.getView().getPlayer(),
                    // Prevent "Too Expensive!" with no secondary input.
                    input2 == null || input2.getType() == Material.AIR
                            // Display "Too Expensive!" if cost meets or exceeds maximum.
                            || anvil.getRepairCost() < anvil.getMaximumRepairCost());
        });
    }

    public void setInstantBuild(@NotNull Player player, boolean instantBuild) {
        WrapperPlayServerPlayerAbilities pkt = new WrapperPlayServerPlayerAbilities(
                player.isInvulnerable(),
                player.isFlying(),
                player.getAllowFlight(),
                instantBuild,
                player.getFlySpeed() / 2.0f,
                player.getWalkSpeed() / 2.0f
        );

        PacketEvents.getAPI().getPlayerManager().sendPacket(player, pkt);
    }

    private static int constrainAnvilMax(int actual) {
        return Math.min(Short.MAX_VALUE, Math.max(41, actual));
    }
}
