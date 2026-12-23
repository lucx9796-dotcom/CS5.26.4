package com.creativesquad5.mod;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

/** Botao que troca o texto quando o mouse esta em cima (ou foco por teclado). */
public class CsButton extends Button.Plain {

    // Raiz vazia: o estilo de cada pedaco NAO vaza para os outros (append herda o estilo do pai)
    // "CS" em negrito (#edad36) + " - Entrar na Creative Squad 5" amarelo, SEM negrito
    private static final Component NORMAL = Component.empty()
            .append(Component.literal("CS").withStyle(Style.EMPTY.withBold(true).withColor(0xEDAD36)))
            .append(Component.literal(" - Entrar na Creative Squad 5").withStyle(ChatFormatting.YELLOW));

    // fonte da mesa de encantamento (alfabeto galactico), vermelho escuro, embaralhando (bug)
    private static final Style GALACTIC = Style.EMPTY
            .withColor(ChatFormatting.DARK_RED)
            .withObfuscated(true) // animacao de bug: os glifos trocam sozinhos
            .withFont(new FontDescription.Resource(Identifier.withDefaultNamespace("alt")));

    // 2 glifos "bugados" de cada lado, e PROTEJA SEU BIOMA normal no meio (vermelho escuro)
    private static final Component HOVER = Component.empty()
            .append(Component.literal("ab").withStyle(GALACTIC))
            .append(Component.literal(" PROTEJA SEU BIOMA ").withStyle(ChatFormatting.DARK_RED))
            .append(Component.literal("ab").withStyle(GALACTIC));

    public CsButton(int x, int y, int width, int height, OnPress onPress) {
        super(x, y, width, height, NORMAL, onPress, DEFAULT_NARRATION);
    }

    @Override
    public Component getMessage() {
        return (this.isHovered() || this.isFocused()) ? HOVER : NORMAL;
    }
}
