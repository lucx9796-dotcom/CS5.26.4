package br.com.irmandade.imdd.renegado;

import net.minecraft.commands.CommandPermissionLevels;
import br.com.irmandade.imdd.Imdd;
import br.com.irmandade.imdd.dynamic.DynamicState;
import br.com.irmandade.imdd.expurgo.Expurgo;
import br.com.irmandade.imdd.season.Seasons;
import br.com.irmandade.imdd.tab.TabText;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Área proibida para renegados.
 *  /renpos1 e /renpos2: marcam os dois cantos (o bloco onde o op está) da área, que é uma caixa 3D;
 *  /renegado area on|off|status|limpar.
 * Com a área ligada, um renegado que encostar nela é jogado para trás (e colocado do lado de fora), então não consegue entrar.
 * Estado em config/imdd/renegado_area.json.
 */
public final class RenegadoArea {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final double PUSH = 0.6, PUSH_UP = 0.25, MARGIN = 0.05;

    private static final class Cfg {
        boolean enabled;
        String dim = "";
        boolean has1, has2;
        int x1, y1, z1, x2, y2, z2;
    }

    private static Cfg cfg = new Cfg();

    private RenegadoArea() {}

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(s -> load());
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> save());
        ServerTickEvents.END_SERVER_TICK.register(RenegadoArea::tick);
    }

    // ---------- comandos ----------

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("renpos1").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> setPos(c.getSource(), 1)));
        d.register(Commands.literal("renpos2").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)).executes(c -> setPos(c.getSource(), 2)));
        d.register(Commands.literal("renegado").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("area")
                        .then(Commands.literal("on").executes(c -> {
                            if (!cfg.has1 || !cfg.has2) return reply(c.getSource(), "&cDefina os dois cantos antes, com &e/renpos1 &ce &e/renpos2&c.");
                            cfg.enabled = true;
                            save();
                            return reply(c.getSource(), "Área dos renegados &aligada&f: " + describe() + ".");
                        }))
                        .then(Commands.literal("off").executes(c -> {
                            cfg.enabled = false;
                            save();
                            return reply(c.getSource(), "Área dos renegados &cdesligada&f (os cantos continuam salvos).");
                        }))
                        .then(Commands.literal("status").executes(c -> reply(c.getSource(),
                                "Área dos renegados: " + (cfg.enabled ? "&aligada" : "&cdesligada") + "&f. " + describe() + ".")))
                        .then(Commands.literal("limpar").executes(c -> {
                            cfg = new Cfg();
                            save();
                            return reply(c.getSource(), "Área apagada e desligada.");
                        }))));
    }

    private static int setPos(CommandSourceStack src, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        BlockPos b = p.blockPosition();
        String dim = dimId(p.level().dimension());
        boolean cleared = false;
        if ((cfg.has1 || cfg.has2) && !dim.equals(cfg.dim)) {   // a área é de uma dimensão só: recomeça
            cfg.has1 = false;
            cfg.has2 = false;
            cfg.enabled = false;
            cleared = true;
        }
        cfg.dim = dim;
        if (n == 1) { cfg.x1 = b.getX(); cfg.y1 = b.getY(); cfg.z1 = b.getZ(); cfg.has1 = true; }
        else { cfg.x2 = b.getX(); cfg.y2 = b.getY(); cfg.z2 = b.getZ(); cfg.has2 = true; }
        save();
        String msg = "Canto &b" + n + "&f definido em &e" + b.getX() + " " + b.getY() + " " + b.getZ() + "&f.";
        if (cleared) msg += " &7(outra dimensão: o outro canto foi apagado e a área desligada.)";
        if (cfg.has1 && cfg.has2) msg += " Ligue com &e/renegado area on&f.";
        return reply(src, msg);
    }

    private static String describe() {
        if (!cfg.has1 && !cfg.has2) return "nenhum canto definido";
        return "canto 1: " + (cfg.has1 ? cfg.x1 + " " + cfg.y1 + " " + cfg.z1 : "—")
                + " | canto 2: " + (cfg.has2 ? cfg.x2 + " " + cfg.y2 + " " + cfg.z2 : "—")
                + " (" + cfg.dim + ")";
    }

    private static int reply(CommandSourceStack src, String msg) {
        src.sendSuccess(() -> TabText.parse("&dECS &7» &f" + msg), true);
        return 1;
    }

    // ---------- empurrão ----------

    private static void tick(MinecraftServer s) {
        if (!cfg.enabled || !cfg.has1 || !cfg.has2) return;
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            if (p.isSpectator() || !Seasons.isRenegade(p)) continue;
            if (!cfg.dim.equals(dimId(p.level().dimension()))) continue;
            push(p);
        }
    }

    private static void push(ServerPlayer p) {
        double minX = Math.min(cfg.x1, cfg.x2), maxX = Math.max(cfg.x1, cfg.x2) + 1.0;
        double minY = Math.min(cfg.y1, cfg.y2), maxY = Math.max(cfg.y1, cfg.y2) + 1.0;
        double minZ = Math.min(cfg.z1, cfg.z2), maxZ = Math.max(cfg.z1, cfg.z2) + 1.0;
        if (!p.getBoundingBox().intersects(minX, minY, minZ, maxX, maxY, maxZ)) return;

        double hw = p.getBbWidth() / 2.0, h = p.getBbHeight();
        double x = p.getX(), y = p.getY(), z = p.getZ();
        // quanto o jogador precisa andar para sair por cada face; escolhe a mais próxima
        double[] dist = {x - (minX - hw), (maxX + hw) - x, z - (minZ - hw), (maxZ + hw) - z, (maxY) - y, y - (minY - h)};
        int best = 0;
        for (int i = 1; i < dist.length; i++) if (dist[i] < dist[best]) best = i;

        double nx = x, ny = y, nz = z, vx = 0, vy = PUSH_UP, vz = 0;
        switch (best) {
            case 0 -> { nx = minX - hw - MARGIN; vx = -PUSH; }
            case 1 -> { nx = maxX + hw + MARGIN; vx = PUSH; }
            case 2 -> { nz = minZ - hw - MARGIN; vz = -PUSH; }
            case 3 -> { nz = maxZ + hw + MARGIN; vz = PUSH; }
            case 4 -> { ny = maxY + MARGIN; vy = 0.4; }
            default -> { ny = minY - h - MARGIN; vy = -0.2; }
        }
        p.teleportTo((ServerLevel) p.level(), nx, ny, nz, Set.of(), p.getYRot(), p.getXRot(), false);
        p.setDeltaMovement(vx, vy, vz);
        p.connection.send(new ClientboundSetEntityMotionPacket(p));
        p.resetFallDistance();
        if (p.tickCount % 10 == 0) p.connection.send(new ClientboundSetActionBarTextPacket(TabText.parse("&cRenegados não podem entrar nessa área.")));
    }

    // ---------- persistência ----------

    /** ResourceKey#toString = "ResourceKey[minecraft:dimension / minecraft:overworld]" -> "minecraft:overworld". */
    private static String dimId(ResourceKey<?> k) {
        String s = k.toString();
        int i = s.lastIndexOf("/ ");
        return i >= 0 ? s.substring(i + 2, s.length() - 1) : s;
    }

    private static Path file() { return Expurgo.dir().resolve("renegado_area.json"); }

    private static void load() {
        cfg = new Cfg();
        try {
            Path f = file();
            if (Files.exists(f)) {
                Cfg c = GSON.fromJson(Files.readString(f), Cfg.class);
                if (c != null) cfg = c;
            }
        } catch (Exception e) {
            Imdd.LOGGER.error("Falha ao ler renegado_area.json", e);
        }
    }

    private static void save() {
        try {
            Files.writeString(file(), GSON.toJson(cfg));
        } catch (Exception e) {
            Imdd.LOGGER.error("Falha ao salvar renegado_area.json", e);
        }
    }
}
