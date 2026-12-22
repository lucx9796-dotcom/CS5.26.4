package br.com.irmandade.imdd.sync;

import br.com.irmandade.imdd.celestial.CelestialItems;
import br.com.irmandade.imdd.cs4.Cs4Relics;
import br.com.irmandade.imdd.relic.RelicRegistry;
import br.com.irmandade.imdd.season.Seasons;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Conserta o "bug visual" de itens que o servidor cancela ou trata de forma própria (armadura de netherite do renegado,
 * relíquias, itens lendários, celestiais e utilitários).
 *
 * Causa: o cliente prevê o uso vanilla (equipar a armadura, jogar a poção/pérola/vento, comer a batata, colocar o bloco)
 * e já tira o item da mão. O servidor cancela, mas como o inventário DELE não mudou, nunca avisa o cliente: o item fica
 * "usado/sumido" ou equipado só na tela. Aqui, depois de qualquer clique com um desses itens, o inventário é reenviado
 * no fim do tick (quando o servidor já decidiu tudo).
 */
public final class Resync {
    private static final Set<UUID> PENDING = new LinkedHashSet<>();

    private Resync() {}

    public static void init() {
        // fase própria ANTES da padrão: os outros callbacks devolvem SUCCESS/FAIL e cortariam a cadeia
        Identifier early = Identifier.fromNamespaceAndPath("imdd", "resync");
        UseItemCallback.EVENT.addPhaseOrdering(early, Event.DEFAULT_PHASE);
        UseBlockCallback.EVENT.addPhaseOrdering(early, Event.DEFAULT_PHASE);

        UseItemCallback.EVENT.register(early, (player, world, hand) -> {
            if (player instanceof ServerPlayer sp && special(sp, sp.getItemInHand(hand))) PENDING.add(sp.getUUID());
            return InteractionResult.PASS;
        });
        UseBlockCallback.EVENT.register(early, (player, world, hand, hit) -> {
            if (player instanceof ServerPlayer sp && special(sp, sp.getItemInHand(hand))) PENDING.add(sp.getUUID());
            return InteractionResult.PASS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (PENDING.isEmpty()) return;
            for (UUID id : PENDING) {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p != null && !p.hasDisconnected()) p.inventoryMenu.sendAllDataToRemote();
            }
            PENDING.clear();
        });
    }

    private static boolean special(ServerPlayer p, ItemStack s) {
        if (s.isEmpty()) return false;
        return RelicRegistry.isRelic(s) || Cs4Relics.isRelic(s) || !CelestialItems.idOf(s).isEmpty()
                || (Seasons.isNetheriteArmor(s) && Seasons.armorBlocked(p));
    }
}
