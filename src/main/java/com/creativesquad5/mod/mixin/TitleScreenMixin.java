package com.creativesquad5.mod.mixin;

import com.creativesquad5.mod.CS5;
import com.creativesquad5.mod.CsButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void cs5$init(CallbackInfo ci) {
        AbstractWidget single = null;
        AbstractWidget multi = null;
        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget w && w.getMessage().getContents() instanceof TranslatableContents tc) {
                if (tc.getKey().equals("menu.singleplayer")) single = w;
                else if (tc.getKey().equals("menu.multiplayer")) multi = w;
            }
        }
        if (multi == null) return;

        // 1) abre espaco: empurra tudo que esta abaixo do "Multijogador" 24px para baixo
        int rowY = multi.getY();
        List<AbstractWidget> below = new ArrayList<>();
        for (GuiEventListener child : this.children()) {
            if (child instanceof AbstractWidget w && w.getY() > rowY) below.add(w);
        }
        for (AbstractWidget w : below) w.setY(w.getY() + 24);

        // 2) botao da Creative Squad 5, logo abaixo do Multijogador
        this.addRenderableWidget(new CsButton(multi.getX(), rowY + 24, multi.getWidth(), multi.getHeight(), btn -> {
            ServerData data = new ServerData(CS5.SERVER_NAME, CS5.SERVER_IP, ServerData.Type.OTHER);
            ConnectScreen.startConnecting(this, Minecraft.getInstance(),
                    ServerAddress.parseString(CS5.SERVER_IP), data, false, null);
        }));

        // 3) logo nova (a original do jogo fica transparente via resource override)
        int logoW = 256; // tamanho real da imagem (1:1, igual ao logo do jogo)
        int logoH = Math.round(logoW * (float) CS5.LOGO_H / CS5.LOGO_W);
        int bottom = (single != null ? single.getY() : rowY - 24) - 8;
        int top = Math.max(6, bottom - logoH);
        ImageWidget logo = ImageWidget.texture(logoW, logoH, CS5.LOGO, logoW, logoH);
        logo.setPosition(this.width / 2 - logoW / 2, top);
        this.addRenderableWidget(logo);
    }
}
