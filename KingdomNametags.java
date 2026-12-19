package com.kingdom.nametags;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;
import java.lang.reflect.Method;
import java.util.*;

public final class KingdomNametags extends JavaPlugin implements Listener {
    private final Set<UUID> hidden = new HashSet<>();
    private final Map<UUID,String> teamNames = new HashMap<>();
    private Method papiMethod;

    @Override public void onEnable() {
        saveDefaultConfig();
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try { papiMethod = Class.forName("me.clip.placeholderapi.PlaceholderAPI").getMethod("setPlaceholders", Player.class, String.class); }
            catch (ReflectiveOperationException ex) { getLogger().warning("PlaceholderAPI hook unavailable."); }
        }
        Bukkit.getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("kingdomtags")).setExecutor(this);
        long ticks = Math.max(20L, getConfig().getLong("settings.refresh-ticks", 40));
        Bukkit.getScheduler().runTaskTimer(this, this::refreshAll, 1L, ticks);
        refreshAll();
        getLogger().info("KingdomNametags 2.0.3 enabled.");
    }
    @Override public void onDisable() {
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        for (String name : teamNames.values()) { Team t=board.getTeam(name); if(t!=null) t.unregister(); }
    }
    @EventHandler public void onJoin(PlayerJoinEvent e) { Bukkit.getScheduler().runTask(this, this::refreshAll); }
    @EventHandler public void onQuit(PlayerQuitEvent e) { teamNames.remove(e.getPlayer().getUniqueId()); hidden.remove(e.getPlayer().getUniqueId()); }
    private void refreshAll() { for(Player p:Bukkit.getOnlinePlayers()) refreshPlayer(p); }
    private void refreshPlayer(Player p) {
        Scoreboard board=Bukkit.getScoreboardManager().getMainScoreboard();
        String name=teamNames.computeIfAbsent(p.getUniqueId(), id -> "kt"+id.toString().replace("-","").substring(0,14));
        Team team=board.getTeam(name); if(team==null) team=board.registerNewTeam(name);
        if(!team.hasEntry(p.getName())) team.addEntry(p.getName());
        boolean disabled=getConfig().getStringList("settings.disabled-worlds").contains(p.getWorld().getName());
        if(hidden.contains(p.getUniqueId())||disabled){team.setOption(Team.Option.NAME_TAG_VISIBILITY,Team.OptionStatus.NEVER);return;}
        team.setOption(Team.Option.NAME_TAG_VISIBILITY,Team.OptionStatus.ALWAYS);
        String group=selectGroup(p);
        team.setPrefix(color(expand(p,getConfig().getString("groups."+group+".prefix",""))));
        team.setSuffix(color(expand(p,getConfig().getString("groups."+group+".suffix",""))));
        team.setColor(ChatColor.WHITE);
    }
    private String selectGroup(Player p) {
        var section=getConfig().getConfigurationSection("groups"); if(section==null)return "default";
        return section.getKeys(false).stream().sorted((a,b)->Integer.compare(getConfig().getInt("groups."+b+".priority"),getConfig().getInt("groups."+a+".priority")))
          .filter(k->{String perm=getConfig().getString("groups."+k+".permission","");return perm.isBlank()||p.hasPermission(perm);}).findFirst().orElse("default");
    }
    private String expand(Player p,String s) {
        String out=s.replace("%player_name%",p.getName()).replace("%player_displayname%",p.getDisplayName()).replace("%health%",String.valueOf((int)Math.ceil(p.getHealth()))).replace("%max_health%",String.valueOf((int)Math.ceil(p.getMaxHealth()))).replace("%world%",p.getWorld().getName());
        if(papiMethod!=null&&getConfig().getBoolean("settings.use-placeholderapi",true))try{out=(String)papiMethod.invoke(null,p,out);}catch(ReflectiveOperationException ignored){}
        return out;
    }
    private String color(String s) {
        var m=java.util.regex.Pattern.compile("&#([A-Fa-f0-9]{6})").matcher(s); StringBuffer b=new StringBuffer();
        while(m.find())m.appendReplacement(b,"§x§"+String.join("§",m.group(1).split("")));m.appendTail(b);
        return ChatColor.translateAlternateColorCodes('&',b.toString());
    }
    @Override public boolean onCommand(CommandSender sender,Command command,String label,String[] args) {
        if(args.length==0){sender.sendMessage(color("&#55FFFFKingdomNametags &7v2.0.3 | /"+label+" reload|toggle"));return true;}
        if(args[0].equalsIgnoreCase("reload")){if(!sender.hasPermission("kingdomtags.reload")){sender.sendMessage("§cNo permission.");return true;}reloadConfig();refreshAll();sender.sendMessage("§aConfig reloaded.");return true;}
        if(args[0].equalsIgnoreCase("toggle")){if(!(sender instanceof Player p)){sender.sendMessage("Players only.");return true;}if(!p.hasPermission("kingdomtags.toggle")){p.sendMessage("§cNo permission.");return true;}if(!hidden.add(p.getUniqueId()))hidden.remove(p.getUniqueId());refreshPlayer(p);p.sendMessage(hidden.contains(p.getUniqueId())?"§cNametag hidden.":"§aNametag visible.");return true;}
        sender.sendMessage("§cUsage: /"+label+" <reload|toggle>");return true;
    }
}
