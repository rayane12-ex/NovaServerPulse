package dev.novaserverpulse;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class NovaServerPulse extends JavaPlugin implements Listener {
    private final PulseWindow window = new PulseWindow(12, 3);
    private final Set<UUID> viewers = new HashSet<>();
    private BukkitTask task;
    private long period;
    private boolean warnings;

    @Override public void onEnable() {
        saveDefaultConfig();
        period = PulseWindow.clampPeriod(getConfig().getLong("sample-period-ticks", 100));
        warnings = getConfig().getBoolean("console-warnings", false);
        PluginCommand command = getCommand("novapulse");
        if (command == null) throw new IllegalStateException("Missing novapulse command");
        command.setExecutor(this);
        command.setTabCompleter((sender, cmd, alias, args) -> {
            if (!sender.hasPermission("novapulse.view") || args.length != 1) return List.of();
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return List.of("status", "history", "worlds", "hud").stream()
                .filter(s -> s.startsWith(prefix))
                .filter(s -> !s.equals("worlds") || sender.hasPermission("novapulse.worlds"))
                .filter(s -> !s.equals("hud") || sender instanceof Player)
                .toList();
        });
        getServer().getPluginManager().registerEvents(this, this);
        task = getServer().getScheduler().runTaskTimer(this, this::sample, 1L, period);
        getLogger().info("Read-only performance monitor active; sample period " + period + " ticks.");
    }

    @Override public void onDisable() {
        if (task != null) task.cancel();
        viewers.clear();
    }

    @EventHandler public void onQuit(PlayerQuitEvent event) {
        viewers.remove(event.getPlayer().getUniqueId());
    }

    private void sample() {
        Runtime runtime = Runtime.getRuntime();
        double[] tps = getServer().getTPS();
        if (tps.length == 0 || !Double.isFinite(tps[0]) || tps[0] < 0) return;
        double mspt = getServer().getAverageTickTime();
        if (!Double.isFinite(mspt) || mspt < 0) return;
        PulseWindow.Sample point = new PulseWindow.Sample(tps[0], mspt,
            runtime.totalMemory() - runtime.freeMemory(), runtime.maxMemory(), getServer().getOnlinePlayers().size());
        PulseWindow.Transition transition = window.add(point);
        if (warnings && transition == PulseWindow.Transition.OVERLOAD_STARTED)
            getLogger().warning("Sustained tick overload: " + summary(point));
        else if (warnings && transition == PulseWindow.Transition.RECOVERED)
            getLogger().info("Tick load recovered: " + summary(point));

        viewers.removeIf(id -> {
            Player player = Bukkit.getPlayer(id);
            if (player == null || !player.isOnline() || !player.hasPermission("novapulse.view")) return true;
            player.sendActionBar(Component.text(String.format(Locale.ROOT, "TPS %.1f | MSPT %.1f | %s",
                point.tps(), point.mspt(), point.state()), color(point.state())));
            return false;
        });
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("novapulse.view")) {
            sender.sendMessage(Component.text("You do not have permission to view NovaServerPulse.", NamedTextColor.RED));
            return true;
        }
        if (args.length > 1) return false;
        String action = args.length == 0 ? "status" : args[0].toLowerCase(Locale.ROOT);
        switch (action) {
            case "status" -> {
                PulseWindow.Sample point = window.latest();
                if (point == null) sender.sendMessage(Component.text("Waiting for the first sample."));
                else {
                    sender.sendMessage(Component.text("NovaServerPulse | " + summary(point), color(point.state())));
                    sender.sendMessage(Component.text(String.format(Locale.ROOT,
                        "JVM heap: %.0f / %.0f MiB (%.0f%%) | Players: %d",
                        point.heapUsed()/1048576.0, point.heapMax()/1048576.0, point.heapPercent(), point.players())));
                    sender.sendMessage(Component.text("Heap is not total host RAM. TPS/MSPT describe server ticks, not client FPS.", NamedTextColor.GRAY));
                }
            }
            case "history" -> {
                List<PulseWindow.Sample> points = window.samples();
                if (points.isEmpty()) { sender.sendMessage(Component.text("Waiting for samples.")); return true; }
                sender.sendMessage(Component.text("Recent " + points.size() + " samples (oldest first):", NamedTextColor.AQUA));
                for (PulseWindow.Sample point : points)
                    sender.sendMessage(Component.text(summary(point), color(point.state())));
            }
            case "worlds" -> {
                if (!sender.hasPermission("novapulse.worlds")) {
                    sender.sendMessage(Component.text("You do not have permission to inspect worlds.", NamedTextColor.RED));
                    return true;
                }
                for (World world : getServer().getWorlds())
                    sender.sendMessage(Component.text(world.getName() + ": " + world.getLoadedChunks().length + " loaded chunks."));
            }
            case "hud" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage(Component.text("HUD can only be toggled in game."));
                    return true;
                }
                if (viewers.remove(player.getUniqueId())) {
                    player.sendActionBar(Component.empty());
                    sender.sendMessage(Component.text("NovaServerPulse HUD disabled."));
                } else {
                    viewers.add(player.getUniqueId());
                    sender.sendMessage(Component.text("NovaServerPulse HUD enabled for this session."));
                }
            }
            default -> { return false; }
        }
        return true;
    }

    private static String summary(PulseWindow.Sample point) {
        return String.format(Locale.ROOT, "%s | TPS %.1f | MSPT %.1f", point.state(), point.tps(), point.mspt());
    }
    private static NamedTextColor color(PulseWindow.State state) {
        return switch (state) {
            case HEALTHY -> NamedTextColor.GREEN;
            case BUSY -> NamedTextColor.YELLOW;
            case OVERLOADED -> NamedTextColor.RED;
        };
    }
}
