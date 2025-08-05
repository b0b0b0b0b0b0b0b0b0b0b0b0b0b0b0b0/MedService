package com.black.minecraft.medService.listeners;

import com.black.minecraft.medService.logic.CallService;
import com.black.minecraft.medService.config.ConfigService;
import com.black.minecraft.medService.config.MessagesService;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class InteractListener implements Listener {
    private final CallService calls;

    public InteractListener(com.black.minecraft.medService.MedService pl, CallService calls, ConfigService cfg, MessagesService msg){
        this.calls = calls;
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent e){
        if (!(e.getRightClicked() instanceof Player)) return;
        if (e.getHand() != EquipmentSlot.HAND) return;
        Player doctor = e.getPlayer();
        Player patient = (Player)e.getRightClicked();
        if (calls.completeOnRightClick(doctor, patient)) e.setCancelled(true);
    }
}
