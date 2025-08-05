package com.black.minecraft.medService.logic;

import com.black.minecraft.medService.MedService;
import com.black.minecraft.medService.config.ConfigService;
import com.black.minecraft.medService.config.MessagesService;
import com.black.minecraft.medService.domain.Call;
import com.black.minecraft.medService.econ.EconomyService;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.chat.ComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;

public class CallService {
    private final MedService plugin;
    private final ConfigService cfg;
    private final MessagesService msg;
    private final DutyService duty;
    private final PricingService pricing;
    private final EconomyService eco;
    private final ProtectionService protection;

    private final Map<UUID, Call> byPatient = new HashMap<>();
    private final Map<UUID, Long> cdPatient = new HashMap<>();
    private final Map<UUID, Long> cdDoctor = new HashMap<>();
    private BukkitTask expiryTask;

    public CallService(MedService plugin, ConfigService cfg, MessagesService msg, DutyService duty, PricingService pricing, EconomyService eco, ProtectionService protection) {
        this.plugin = plugin; this.cfg = cfg; this.msg = msg; this.duty = duty; this.pricing = pricing; this.eco = eco; this.protection = protection;
    }

    public void startExpiryTask(JavaPlugin p){
        stopExpiryTask();
        expiryTask = Bukkit.getScheduler().runTaskTimer(p, this::tickExpire, 20L, 20L);
    }
    public void stopExpiryTask(){ if (expiryTask != null) { expiryTask.cancel(); expiryTask = null; } }

    public boolean hasActiveCall(UUID patient){
        Call c = byPatient.get(patient);
        return c != null && c.state == Call.State.OPEN;
    }

    public String createCall(Player patient){
        long now = System.currentTimeMillis();
        Long last = cdPatient.get(patient.getUniqueId());
        if (last != null && now - last < cfg.cdPatientMs()) {
            long left = (cfg.cdPatientMs() - (now - last) + 999)/1000;
            return msg.fmt("patient-cd", map("sec",""+left));
        }

        if (cfg.requireBelowThreshold()) {
            double max = patient.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
            double cur = patient.getHealth();
            double missing = Math.max(0, max - cur);
            if (missing < cfg.patientMinHp()) return msg.get("hp-ok-get-lost");
        }

        if (hasActiveCall(patient.getUniqueId())) return msg.get("call-exISTS");

        double price = pricing.compute(patient);
        if (eco.handle().getBalance(patient) + 1e-9 < price)
            return msg.fmt("not-enough-for-call", map("price", fmt(price)));

        Call call = new Call(patient.getUniqueId(), price, now, now + cfg.expireMs());
        byPatient.put(patient.getUniqueId(), call);
        cdPatient.put(patient.getUniqueId(), now);

        pref(patient, msg.get("call-created"));
        broadcastCall(call);
        return null;
    }

    private void broadcastCall(Call call){
        Player p = Bukkit.getPlayer(call.patient);
        if (p == null) return;

        double max = p.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
        double hp = p.getHealth();

        String line = msg.fmt("call-broadcast", map(
                "patient", p.getName(),
                "hp", fmt(hp),
                "maxhp", fmt(max),
                "price", fmt(call.price)
        ));

        TextComponent accept = new TextComponent(colorStrip(msg.get("call-accept-btn")));
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/med take " + p.getName()));
        accept.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Взять вызов").create()));

        int sent = 0;
        for (UUID id : duty.online()){
            Player d = Bukkit.getPlayer(id);
            if (d == null || !d.isOnline()) continue;
            if (!d.hasPermission(cfg.permTake())) continue;
            Long last = cdDoctor.get(d.getUniqueId());
            if (last != null && System.currentTimeMillis() - last < cfg.cdDoctorMs()) continue;

            pref(d, line);
            sendClickable(d, accept);
            d.playSound(d.getLocation(), cfg.notifySound(), 1f, 1f);
            sent++;
        }

        if (sent == 0) {
            Player pp = Bukkit.getPlayer(call.patient);
            if (pp != null) pref(pp, msg.get("no-doctors-online"));
        }
    }

    public int notifyDoctorOfOpenCalls(Player doctor){
        if (doctor == null || !doctor.isOnline()) return 0;
        if (!doctor.hasPermission(cfg.permTake())) return 0;
        if (!duty.isOnDuty(doctor.getUniqueId())) return 0;

        int sent = 0;
        long now = System.currentTimeMillis();

        for (Call c : new ArrayList<>(byPatient.values())) {
            if (c.state != Call.State.OPEN) continue;
            if (c.expiresAt <= now) continue;

            Player p = Bukkit.getPlayer(c.patient);
            if (p == null || !p.isOnline()) continue;

            double max = p.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
            double hp = p.getHealth();

            String line = msg.fmt("call-broadcast", map(
                    "patient", p.getName(),
                    "hp", fmt(hp),
                    "maxhp", fmt(max),
                    "price", fmt(c.price)
            ));

            TextComponent accept = new TextComponent(colorStrip(msg.get("call-accept-btn")));
            accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/med take " + p.getName()));
            accept.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("Взять вызов").create()));

            pref(doctor, line);
            sendClickable(doctor, accept);
            doctor.playSound(doctor.getLocation(), cfg.notifySound(), 1f, 1f);
            sent++;
        }
        if (sent == 0) pref(doctor, msg.get("no-open-calls"));
        return sent;
    }

    public String take(Player doctor, String patientName){
        if (!doctor.hasPermission(cfg.permTake())) return msg.get("no-perm");
        if (!duty.isOnDuty(doctor.getUniqueId())) return msg.get("not-doctor");

        long now = System.currentTimeMillis();
        Long last = cdDoctor.get(doctor.getUniqueId());
        if (last != null && now - last < cfg.cdDoctorMs()) {
            long left = (cfg.cdDoctorMs() - (now - last) + 999) / 1000;
            return msg.fmt("doctor-cd", map("sec", String.valueOf(left)));
        }

        Player patient = Bukkit.getPlayerExact(patientName);
        if (patient == null || !patient.isOnline()) return msg.get("patient-offline");

        Call call = byPatient.get(patient.getUniqueId());
        if (call == null || call.state != Call.State.OPEN) return msg.get("call-taken");

        if (cfg.acceptLock()) { call.state = Call.State.ASSIGNED; call.doctor = doctor.getUniqueId(); }

        if (cfg.tpEnabled()) {
            if (cfg.tpSameWorldOnly() && !doctor.getWorld().equals(patient.getWorld())) return msg.get("tp-world-mismatch");
            doctor.teleport(patient.getLocation());
        }

        protection.bind(doctor.getUniqueId(), patient.getUniqueId());

        pref(doctor, msg.fmt("call-accepted-doctor", map("patient", patient.getName())));
        pref(patient, msg.fmt("call-accepted-patient", map("doctor", doctor.getName())));
        pref(doctor, msg.fmt("heal-ready", map("price", fmt(call.price))));
        return null;
    }

    public boolean completeOnRightClick(Player doctor, Player patient){
        Call call = byPatient.get(patient.getUniqueId());
        if (call == null) return false;
        if (call.state != Call.State.ASSIGNED || call.doctor == null || !call.doctor.equals(doctor.getUniqueId())) return false;

        if (doctor.getLocation().distanceSquared(patient.getLocation()) > cfg.healDistance() * cfg.healDistance()) {
            pref(doctor, msg.get("too-far"));
            return true;
        }

        double price = call.price;
        double balance = eco.handle().getBalance(patient);
        if (balance + 1e-9 < price){
            pref(doctor, msg.get("not-enough-funds"));
            pref(patient, msg.get("not-enough-funds"));
            return true;
        }
        eco.handle().withdrawPlayer(patient, price);
        eco.handle().depositPlayer(doctor, price);

        double add = pricing.healAmount(patient);
        double max = patient.getAttribute(Attribute.GENERIC_MAX_HEALTH).getBaseValue();
        double cur = patient.getHealth();
        double target = cfg.maxOverheal() ? cur + add : Math.min(max, cur + add);
        patient.setHealth(Math.max(0.1, Math.min(target, max)));
        double healed = target - cur;

        pref(patient, msg.fmt("paid", map("price", fmt(price))));
        pref(doctor, msg.fmt("doctor-paid", map("price", fmt(price))));
        pref(patient, msg.fmt("healed-patient", map("doctor", doctor.getName(), "amount", fmt(healed))));
        pref(doctor, msg.fmt("healed-doctor", map("patient", patient.getName(), "amount", fmt(healed))));

        call.state = Call.State.COMPLETED;
        byPatient.remove(patient.getUniqueId());
        protection.unbind(doctor.getUniqueId());
        cdDoctor.put(doctor.getUniqueId(), System.currentTimeMillis());
        return true;
    }

    private void tickExpire(){
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<UUID, Call>> it = byPatient.entrySet().iterator();
        while (it.hasNext()){
            Map.Entry<UUID, Call> e = it.next();
            Call c = e.getValue();
            if (c.state == Call.State.OPEN && c.expiresAt <= now){
                c.state = Call.State.EXPIRED;
                Player p = Bukkit.getPlayer(c.patient);
                if (p != null) pref(p, msg.get("call-expired-patient"));
                for (UUID id : duty.online()){
                    Player d = Bukkit.getPlayer(id);
                    if (d != null) pref(d, msg.fmt("call-expired-doctors", map("patient", p != null ? p.getName() : "unknown")));
                }
                it.remove();
            }
        }
    }

    public void cancelFor(Player p){
        Call c = byPatient.remove(p.getUniqueId());
        if (c != null && c.doctor != null) protection.unbind(c.doctor);
    }

    private void pref(Player p, String line){
        if (line == null || line.isEmpty()) return;
        p.sendMessage(msg.pref() + line);
    }

    private static String colorStrip(String s){
        return net.md_5.bungee.api.ChatColor.stripColor(org.bukkit.ChatColor.translateAlternateColorCodes('&', s));
    }

    private static Map<String,String> map(String... kv){
        Map<String,String> m = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i+1]);
        return m;
    }

    private static void sendClickable(Player p, TextComponent comp) {
        String json = ComponentSerializer.toString(comp);
        ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();
        Bukkit.dispatchCommand(console, "tellraw " + p.getName() + " " + json);
    }

    private static String fmt(double d){
        return (Math.abs(d - Math.rint(d)) < 1e-9) ? String.valueOf((long) Math.rint(d)) : String.format(java.util.Locale.US, "%.1f", d);
    }
}
