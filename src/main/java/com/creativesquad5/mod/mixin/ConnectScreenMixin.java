package com.creativesquad5.mod.mixin;

import com.creativesquad5.mod.CS5;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tela "Iniciando sessao... / Conectando..." com a imagem da Ilha Central. */
@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin extends Screen {

    protected ConnectScreenMixin(Component title) {
        super(title);
    }

    // ImageWidget desenha a textura sem escalar (1:1); passar iw/ih como tamanho da textura estica a imagem inteira.
    // HEAD: a imagem e adicionada ANTES do botao "Cancelar", entao fica atras dele
    @Inject(method = "init", at = @At("HEAD"))
    private void cs5$background(CallbackInfo ci) {
        float aspect = (float) CS5.BG_W / CS5.BG_H;
        int w = this.width, h = this.height;
        int iw = w, ih = Math.round(w / aspect);
        if (ih < h) { ih = h; iw = Math.round(h * aspect); } // "cover"
        ImageWidget bg = ImageWidget.texture(iw, ih, CS5.LOADING_BG, iw, ih);
        bg.setPosition((w - iw) / 2, (h - ih) / 2);
        this.addRenderableWidget(bg);
    }
}
