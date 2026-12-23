package com.creativesquad5.mod;

import net.minecraft.resources.Identifier;

public final class CS5 {
    public static final String MOD_ID = "creativesquad5";

    /** IP do servidor Creative Squad 5. */
    public static final String SERVER_IP = "eclipse.enxada.gg";
    public static final String SERVER_NAME = "Creative Squad 5";

    public static final Identifier LOGO = Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/logo.png");
    public static final int LOGO_W = 256, LOGO_H = 64;

    public static final Identifier LOADING_BG = Identifier.fromNamespaceAndPath(MOD_ID, "textures/gui/loading_bg.png");
    public static final int BG_W = 1684, BG_H = 934;

    private CS5() {}
}
