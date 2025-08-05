package com.black.minecraft.medService.listeners;

import com.black.minecraft.medService.logic.ProtectionService;
import com.black.minecraft.medService.config.ConfigService;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.UUID;

public class DamageListener implements Listener {
    private final ProtectionService prot;
    private final ConfigService cfg;

    public DamageListener(ProtectionService prot){
        this.prot = prot;
        this.cfg = prot.cfg();
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent e){
        if (!(e.getEntity() instanceof Player)) return;

        Player victim = (Player) e.getEntity();
        Player attacker = null;

        if (e.getDamager() instanceof Player) {
            attacker = (Player) e.getDamager();
        } else if (e.getDamager() instanceof Projectile) {
            Object sh = ((Projectile) e.getDamager()).getShooter();
            if (sh instanceof Player) attacker = (Player) sh;
        }
        if (attacker == null) return;

        UUID v = victim.getUniqueId();
        UUID a = attacker.getUniqueId();

        if (cfg.protect() && prot.isDoctor(a)) {
            UUID patient = prot.partner(a);
            if (patient != null && patient.equals(v)) { e.setCancelled(true); return; }
        }

        if (cfg.protectDoctorFromPatient() && prot.isDoctor(v)) {
            UUID doctor = prot.partner(v);
            UUID patient = prot.partner(doctor);
            if (patient != null && patient.equals(a)) { e.setCancelled(true); return; }
        }
        if (cfg.protectDoctorFromOthers() && prot.isDoctor(v)) {
            UUID patient = prot.partner(v);
            if (patient != null && !a.equals(patient)) { e.setCancelled(true); }
        }
    }
}
