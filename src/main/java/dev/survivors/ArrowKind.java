package dev.survivors;

import net.minecraft.world.item.*;

public enum ArrowKind {
    STANDARD("Normal",Items.ARROW,0xffffefcc),
    BLAST("Patlayıcı",Items.TNT,0xffff8063);
    public final String title;
    public final Item icon;
    public final int color;
    ArrowKind(String title,Item icon,int color) { this.title=title; this.icon=icon; this.color=color; }
}
