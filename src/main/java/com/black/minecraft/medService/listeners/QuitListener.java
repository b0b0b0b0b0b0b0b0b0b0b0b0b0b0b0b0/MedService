package com.black.minecraft.medService.listeners;

import com.black.minecraft.medService.logic.CallService;
import com.black.minecraft.medService.logic.ProtectionService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class QuitListener implements Listener {
    private final CallService calls; private final ProtectionService prot;
    public QuitListener(CallService c, ProtectionService p){ this.calls=c; this.prot=p; }

    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        calls.cancelFor(e.getPlayer());
        prot.unbind(e.getPlayer().getUniqueId());
    }
}
