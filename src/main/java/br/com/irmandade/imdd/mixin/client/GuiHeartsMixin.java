package br.com.irmandade.imdd.mixin.client;

import br.com.irmandade.imdd.client.ImddClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Reserva dos corações de hardcore: o método que desenha UM coração recebe um boolean "hardcore" (primeiro boolean).
 * Se o jogador está no Hardcore, força true. Alvo: Hud#extractHeart;
 * com require = 0 é ignorado em silêncio se não bater (o HardcoreHeartsMixin já cobre o caso principal).
 */
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.Hud")
public abstract class GuiHeartsMixin {

    @ModifyVariable(method = "extractHeart", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private boolean imdd$coracaoHardcore(boolean hardcore) {
        return hardcore || ImddClient.hardcoreActive();
    }
}
