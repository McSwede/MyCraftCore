package me.mcswede.mcc.modules;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.data.Orientable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Unstrip implements Listener {
    public static List<Material> axeArray = new ArrayList<>(Arrays.asList(Material.WOODEN_AXE, Material.STONE_AXE, Material.IRON_AXE, Material.GOLDEN_AXE, Material.DIAMOND_AXE, Material.NETHERITE_AXE));
    @EventHandler
    public void OnBlockRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!event.getPlayer().hasPermission("mycraftcore.unstrip")) {
            return;
        }

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK && axeArray.contains(event.getPlayer().getEquipment().getItemInMainHand().getType())) {

            Block block = event.getClickedBlock();
            if (block == null) {
                return;
            }
            Location blockLoc = block.getLocation();

            if (!block.getType().name().startsWith("STRIPPED_")) {
                return;
            }
            Material mat;
            try {
                mat = Material.valueOf(block.getType().name().replace("STRIPPED_", ""));
            } catch (IllegalArgumentException ignored) {
                return;
            }
            if (!(block.getBlockData() instanceof Orientable orientable)) {
                return;
            }
            Axis axis = orientable.getAxis();
            block.setType(mat);
            if (block.getBlockData() instanceof Orientable restored
                    && !restored.getAxis().equals(axis)) {
                restored.setAxis(axis);
                block.setBlockData(restored);
            }
            event.getPlayer().swingMainHand();
            event.getPlayer().playSound(blockLoc, Sound.ITEM_AXE_STRIP , SoundCategory.BLOCKS, 1f, 1f);
        }
    }
}
