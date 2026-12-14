package com.nsb.fasthopper;

import org.bukkit.ChatColor;
import org.bukkit.block.Hopper;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class FastHopperPlugin extends JavaPlugin implements Listener {

    private int transferAmount;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("nsb-fasthopper (Leaf 26.3) ay gumagana na! Speed: " + transferAmount + " items/transfer.");
    }

    private void loadSettings() {
        reloadConfig();
        transferAmount = Math.max(1, Math.min(64, getConfig().getInt("items-per-transfer", 8)));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHopperMove(InventoryMoveItemEvent event) {
        if (transferAmount <= 1) return;

        InventoryHolder initiator = event.getInitiator().getHolder();
        if (!(initiator instanceof Hopper)) return;

        Inventory source = event.getSource();
        Inventory destination = event.getDestination();
        ItemStack baseItem = event.getItem();

        int extraToMove = transferAmount - 1;

        for (int i = 0; i < source.getSize() && extraToMove > 0; i++) {
            ItemStack slotItem = source.getItem(i);
            if (slotItem == null || !slotItem.isSimilar(baseItem)) continue;

            int available = slotItem.getAmount();
            if (slotItem.equals(baseItem) && available > 1) {
                available -= 1;
            } else if (slotItem.equals(baseItem)) {
                continue;
            }

            int moveNow = Math.min(available, extraToMove);
            ItemStack toAdd = slotItem.clone();
            toAdd.setAmount(moveNow);

            var leftover = destination.addItem(toAdd);
            int notAdded = leftover.isEmpty() ? 0 : leftover.get(0).getAmount();
            int actuallyMoved = moveNow - notAdded;

            if (actuallyMoved > 0) {
                slotItem.setAmount(slotItem.getAmount() - actuallyMoved);
                extraToMove -= actuallyMoved;
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("fasthopper")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                loadSettings();
                sender.sendMessage(ChatColor.GREEN + "[nsb-fasthopper] Na-reload na ang config! Speed: " + transferAmount + " items.");
                return true;
            }
            sender.sendMessage(ChatColor.YELLOW + "Gamitin: /fasthopper reload");
            return true;
        }
        return false;
    }
}
