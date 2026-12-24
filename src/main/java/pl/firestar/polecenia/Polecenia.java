package pl.firestar.polecenia;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class Polecenia extends JavaPlugin {
    @Override public void onEnable() {
        saveDefaultConfig();
        getServer().getScheduler().runTaskTimer(this, this::check, 200L, 1200L);
    }

    private int minutes(Player p) { return p.getStatistic(Statistic.PLAY_ONE_MINUTE) / 1200; }

    private String ip(Player p) {
        return p.getAddress() == null ? "" : p.getAddress().getAddress().getHostAddress();
    }

    @Override public boolean onCommand(CommandSender s, Command c, String label, String[] a) {
        if (!(s instanceof Player p)) return true;
        if (a.length != 1) return false;
        String id = "dane." + p.getUniqueId();
        Player inviter = Bukkit.getPlayerExact(a[0]);
        String error = null;
        if (getConfig().contains(id)) error = "Juz wpisales polecenie.";
        else if (minutes(p) >= getConfig().getInt("minuty-gry")) error = "To tylko dla nowych graczy.";
        else if (inviter == null || inviter.equals(p)) error = "Ten gracz musi byc online (i nie mozesz to byc ty).";
        else if (ip(p).equals(ip(inviter)) || used(ip(p))) error = "To IP nie moze dostac nagrody.";
        if (error != null) {
            p.sendMessage("§c" + error);
            return true;
        }
        getConfig().set(id + ".od", inviter.getName());
        getConfig().set(id + ".ip", ip(p));
        saveConfig();
        p.sendMessage("§aZapisane! Pograj " + getConfig().getInt("minuty-gry") + " min, a obaj dostaniecie klucz.");
        return true;
    }

    private boolean used(String ip) {
        var data = getConfig().getConfigurationSection("dane");
        return data != null && data.getKeys(false).stream().anyMatch(k -> ip.equals(data.getString(k + ".ip")));
    }

    private void check() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            String id = "dane." + p.getUniqueId();
            if (!getConfig().contains(id) || getConfig().getBoolean(id + ".odebrane")) continue;
            if (minutes(p) < getConfig().getInt("minuty-gry")) continue;
            Player inviter = Bukkit.getPlayerExact(getConfig().getString(id + ".od", ""));
            if (inviter == null) continue; // poczekaj az zapraszajacy bedzie online
            getConfig().set(id + ".odebrane", true);
            saveConfig();
            for (Player w : new Player[]{p, inviter}) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                        getConfig().getString("nagroda", "").replace("{gracz}", w.getName()));
                w.sendMessage("§aDostajesz klucz za polecenie!");
            }
        }
    }
}
