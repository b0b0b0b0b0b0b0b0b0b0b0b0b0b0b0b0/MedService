package com.black.minecraft.medService.cmd;

import com.black.minecraft.medService.MedService;
import com.black.minecraft.medService.config.ConfigService;
import com.black.minecraft.medService.config.MessagesService;
import com.black.minecraft.medService.logic.CallService;
import com.black.minecraft.medService.logic.DutyService;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.*;

public class MedCommand implements CommandExecutor, TabCompleter {
    private final MedService pl;
    private final ConfigService cfg;
    private final MessagesService msg;
    private final DutyService duty;
    private final CallService calls;

    public MedCommand(MedService pl, ConfigService cfg, MessagesService msg, DutyService duty, CallService calls) {
        this.pl = pl; this.cfg = cfg; this.msg = msg; this.duty = duty; this.calls = calls;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) { prefSend(sender, msg.get("only-players")); return true; }
        Player p = (Player) sender;

        if (args.length == 0) {
            String res = calls.createCall(p);
            prefSend(p, res);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "duty":
                if (!p.hasPermission(cfg.permDuty())) { prefSend(p, msg.get("no-perm")); return true; }

                boolean becameOn = false;
                if (args.length >= 2) {
                    String mode = args[1].toLowerCase(Locale.ROOT);
                    if ("on".equals(mode))  { if (!duty.isOnDuty(p.getUniqueId())) duty.toggle(p); becameOn = true; }
                    else if ("off".equals(mode)) { if (duty.isOnDuty(p.getUniqueId())) duty.toggle(p); prefSend(p, msg.get("doctor-off-duty")); return true; }
                    else if (!"toggle".equals(mode)) { prefSend(p, msg.get("duty-usage")); return true; }
                }
                boolean on = duty.isOnDuty(p.getUniqueId()) ? !becameOn && duty.toggle(p) : duty.toggle(p);
                if (args.length >= 2 && "on".equalsIgnoreCase(args[1])) on = true;
                if (args.length >= 2 && "off".equalsIgnoreCase(args[1])) on = false;

                prefSend(p, on ? msg.get("doctor-on-duty") : msg.get("doctor-off-duty"));
                if (on) calls.notifyDoctorOfOpenCalls(p);
                return true;

            case "take":
                if (!p.hasPermission(cfg.permTake())) { prefSend(p, msg.get("no-perm")); return true; }
                if (args.length < 2) { prefSend(p, msg.get("take-usage")); return true; }
                String error = calls.take(p, args[1]);
                if (error != null && !error.isEmpty()) prefSend(p, error);
                return true;

            case "reload":
                if (!p.hasPermission(cfg.permReload())) { prefSend(p, msg.get("no-perm")); return true; }
                try { pl.cfg().reload(); pl.msg().load(pl.cfg().locale()); prefSend(p, msg.get("reloaded")); }
                catch (Exception ex) { pl.getLogger().warning("Reload failed: " + ex.getMessage()); prefSend(p, msg.get("reload-error")); }
                return true;

            default:
                if (p.hasPermission(cfg.permTake()) || p.hasPermission(cfg.permDuty())) prefSend(p, msg.get("help-doctor"));
                else prefSend(p, msg.get("help-patient"));
                return true;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!(sender instanceof Player)) return Collections.emptyList();
        Player p = (Player) sender;

        if (args.length == 1) {
            List<String> base = new ArrayList<>(3);
            if (p.hasPermission(cfg.permDuty())) base.add("duty");
            if (p.hasPermission(cfg.permTake())) base.add("take");
            if (p.hasPermission(cfg.permReload())) base.add("reload");
            return filter(base, args[0]);
        }

        if (args.length == 2) {
            if ("duty".equalsIgnoreCase(args[0]) && p.hasPermission(cfg.permDuty())) return filter(Arrays.asList("on", "off", "toggle"), args[1]);
            if ("take".equalsIgnoreCase(args[0]) && p.hasPermission(cfg.permTake())) {
                List<String> names = new ArrayList<>();
                for (Player plr : Bukkit.getOnlinePlayers()) names.add(plr.getName());
                return filter(names, args[1]);
            }
        }
        return Collections.emptyList();
    }

    private void prefSend(CommandSender s, String line) {
        if (line == null || line.isEmpty()) return;
        s.sendMessage(msg.pref() + line);
    }

    private static List<String> filter(List<String> src, String prefix) {
        String pre = prefix.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>(src.size());
        for (String s : src) if (s.toLowerCase(Locale.ROOT).startsWith(pre)) out.add(s);
        Collections.sort(out);
        return out;
    }
}
