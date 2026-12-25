package dev.survivors.client;

import static dev.survivors.ModLanguage.tr;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import dev.survivors.Net;
import dev.survivors.Upgrade;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class CardScreen extends Screen {
    private static final int W = 104, H = 154, STEP = 112, WHITE = 0xffffffff, GOLD = 0xffffe348;
    private static final int[] TOP = {0xff717481,0xff13bd70,0xff285dde,0xff9725df,0xffe57817};
    private static final int[] BASE = {0xff444657,0xff087645,0xff183691,0xff561697,0xffa23517};
    private static final String[] TIER = {"NORMAL","SIRA DIŞI","NADİR","DESTANSI","EFSANEVİ"};
    private static final String[] EN_TIER={"COMMON","UNCOMMON","RARE","EPIC","LEGENDARY"};
    private final int[] data;
    private final long opened = System.nanoTime();
    private int selected = -3;
    private long chosen, lastHover;
    private int hovered=-3;
    private int mode() { return data[data.length-1]; }
    private void play(net.minecraft.sounds.SoundEvent sound,float pitch,float volume) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound,pitch,volume));
    }

    public CardScreen(int[] data) {
        super(Component.literal(tr("Seviye atladın","Level up")));
        this.data = data;
    }

    private int count() { return (data.length - 2) / 2; }
    private int center(int i) { return (2*i-count()+1)*STEP/2; }
    private float scale() { return Math.min(width/368f, height/502f); }
    private float age() { return (System.nanoTime()-opened)/1e6f; }
    private int target(double x, double y) {
        x = (x-width/2f)/scale();
        y = (y-height/2f)/scale();
        if (y >= -110 && y <= H/2)
            for (int i=0; i<count(); i++) if (Math.abs(x-center(i)) <= W/2) return i;
        if (y>=114 && y<=150) {
            if (mode()<2 && x>=-95 && x<=6) return -2;
            if (mode()>1 ? Math.abs(x)<=40 : x>=16 && x<=95) return -1;
        }
        return -3;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0,0,width,height,0x65040713);
        for (int i=0; i<24; i++) {
            int x = i*width/72, y = i*height/70;
            g.fill(x,0,(i+1)*width/72,height,0x92030710-i*0x06000000);
            g.fill(width-(i+1)*width/72,0,width-x,height,0x92030710-i*0x06000000);
            g.fill(0,y,width,(i+1)*height/70,0x80030710-i*0x05000000);
            g.fill(0,height-(i+1)*height/70,width,height-y,0x80030710-i*0x05000000);
        }
    }

    private void label(GuiGraphics g, String s, float x, float y, float size, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x,y);
        g.pose().scale(size,size);
        g.drawCenteredString(font,s,0,0,color);
        g.pose().popMatrix();
    }

    private void key(GuiGraphics g, int x, int y, String s, int color) {
        g.fill(x-13,y-12,x+13,y+15,0xff080913);
        g.fillGradient(x-11,y-10,x+11,y+11,0xff515976,0xff232c41);
        g.fill(x-10,y-10,x+10,y-9,0xffadb7ce);
        label(g,"§l"+s,x,y-5,1.25f,color);
    }

    private void button(GuiGraphics g, int x, int w, String hotkey, String title, boolean hover, boolean disabled) {
        int y = hover && !disabled ? 112 : 114;
        g.fill(x-2,y-2,x+w+2,y+39,0xff090a13);
        g.fill(x,y,x+w,y+36,0xff4a556d);
        g.fillGradient(x,y,x+w,y+31,disabled ? 0xff777b87 : hover ? 0xfffff6ad : 0xffedf4ff, disabled ? 0xff565864 : hover ? GOLD : 0xff99a9bf);
        for (int a : new int[]{x+3,x+w-5}) for (int b : new int[]{y+3,y+26}) g.fill(a,b,a+2,b+2,0xff444b62);
        key(g,x+19,y+15,hotkey,disabled ? 0xffaaaabb : WHITE);
        g.drawString(font,"§l"+title,x+39,y+12,0xff111525,false);
    }

    private void card(GuiGraphics g, int i, float time, boolean hover, float exit) {
        Upgrade u = Upgrade.values()[data[2+2*i]];
        int level = data[3+2*i], tier = u.tier(level);
        float t = Math.clamp((time-i*65)/250,0,1);
        if (t==0) return;
        float rise = (1-t)*(1-t)*(1-t);
        boolean picked = selected == i;
        float size = (picked ? 1.09f : hover ? 1.055f : 1) * (1-.25f*rise);
        if (selected != -3 && !picked) size *= Math.max(0,1-4*exit);
        if (size <= 0) return;
        g.pose().pushMatrix();
        g.pose().translate(center(i)*(picked ? Math.max(0,1-exit*2) : 1),rise*260-(hover ? 4 : 0));
        g.pose().scale(size,size);
        if (!picked) key(g,0,-96,""+(i+1),WHITE);
        g.pose().translate(-W/2,-H/2);
        g.fill(0,5,W,H+6,0x9903040d);
        int edge = hover || picked ? WHITE : 0xff161624;
        g.fill(-2,3,W+2,H-3,edge);
        g.fill(3,-2,W-3,H+2,edge);
        g.fillGradient(0,3,W,H-3,TOP[tier],BASE[tier]);
        g.fill(3,0,W-3,4,TOP[tier]);
        g.fill(3,H-4,W-3,H,BASE[tier]);
        g.fill(4,1,W-4,3,0x80ffffff);
        g.fill(1,4,3,H-4,0x45ffffff);
        for (int k=0; k<9; k++) {
            int x = 9+k*31%85, y = 82-(int)(time/42+k*17)%63;
            g.fill(x,y,x+2,y+8,0x35ffffff);
            for (int j=0; j<3; j++) g.fill(x-j,y+j,x+2+j,y+j+1,0x40ffffff);
        }
        label(g,tr(TIER[tier],EN_TIER[tier]),26,6,.72f,WHITE);
        label(g,u.max()==1?tr("TEK","ONCE"):tr("SV. ","LV. ")+level,86,6,.72f,WHITE);
        g.pose().pushMatrix();
        g.pose().translate(W/2f,43+(float)Math.sin(time/300+i)*2);
        float zoom = hover || picked ? 3.85f : 3.4f;
        g.pose().scale(zoom,zoom);
        g.renderItem(new ItemStack(u.item(level)),-8,-8);
        g.pose().popMatrix();
        label(g,"§l"+u.name(level),W/2,77,Math.min(1f,96f/font.width("§l"+u.name(level))),WHITE);
        int y = 93;
        for (var line : font.split(Component.literal(u.description()),W-10)) {
            g.drawCenteredString(font,line,W/2,y,0xffeaf3ff);
            y+=9;
        }
        if (picked) g.fill(1,3,W-1,H-3,((int)(145*(1-exit))<<24)|0xffffff);
        for (int j=0;j<u.stats.length;j++) {
            y = H-14-(u.stats.length-1-j)*12;
            g.fill(4,y-2,W-4,y+9,0x4404091a);
            String value = u.value(j,level-1)+" › §e"+u.value(j,level);
            String stat=u.stat(j);
            float fit=Math.min(1f,(W-15f)/(font.width(stat)+font.width(value)));
            g.pose().pushMatrix();
            g.pose().translate(6,y);
            g.pose().scale(fit,fit);
            g.drawString(font,stat,0,0,WHITE,true);
            g.drawString(font,value,(int)((W-12)/fit)-font.width(value),0,WHITE,true);
            g.pose().popMatrix();
        }
        g.pose().popMatrix();
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g,mx,my,delta);
        int hover = target(mx,my);
        if (hover!=hovered && selected==-3) {
            hovered=hover;
            if (hover!=-3 && age()>350 && System.nanoTime()-lastHover>90_000_000L) {
                lastHover=System.nanoTime();
                play(SoundEvents.AMETHYST_BLOCK_HIT,1.35f+.09f*hover,.24f);
            }
        }
        float time = age(), exit = selected == -3 ? 0 : Math.clamp((System.nanoTime()-chosen)/240_000_000f,0,1);
        g.pose().pushMatrix();
        g.pose().translate(width/2f,height/2f);
        g.pose().scale(scale(),scale());
        label(g,mode()>1 ? tr("§d§lBÜYÜ BAS","§d§lENCHANT") : mode()==1 ? tr("§6§lBOSS ÖDÜLÜ","§6§lBOSS REWARD") : tr("§lSEVİYE ATLADIN!  §6","§lLEVEL UP!  §6")+data[0],0,-159,2.1f,WHITE);
        label(g,mode()>1 ? Upgrade.values()[mode()-2].name(Upgrade.values()[mode()-2].max()) : tr("BİR GELİŞTİRME SEÇ","CHOOSE AN UPGRADE"),0,-132,.87f,WHITE);
        if (mode()<2) key(g,-45,96,""+data[1],GOLD);
        if (mode()<2) button(g,-95,101,"R",tr("YENİLE","REROLL"),hover==-2,data[1]==0);
        button(g,mode()>1?-40:16,79,"X",mode()>1?tr("SONRA","LATER"):tr("GEÇ","SKIP"),hover==-1,false);
        for (int i=0;i<count();i++) if (i!=selected) card(g,i,time,hover==i,exit);
        if (selected>=0) card(g,selected,time,false,exit);
        g.pose().popMatrix();
        if (exit>=1 && minecraft.screen==this) {
            minecraft.setScreen(null);
            ClientPlayNetworking.send(new Net.Pick(selected));
        }
    }

    private void choose(int choice) {
        if (age()<380 || selected!=-3 || choice==-3) return;
        if (choice==-2 && data[1]==0) {
            play(SoundEvents.UI_BUTTON_CLICK.value(),.55f,.36f);
            return;
        }
        play(SoundEvents.UI_BUTTON_CLICK.value(),choice==-1?.8f:1.12f,.64f);
        if (choice==-2) play(SoundEvents.BOOK_PAGE_TURN,1.18f,.7f);
        if (choice>=0) play(mode()>1?SoundEvents.ENCHANTMENT_TABLE_USE:SoundEvents.AMETHYST_BLOCK_CHIME,1.28f,.65f);
        selected = choice;
        chosen = System.nanoTime();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key >= '1' && key < '1' + count()) choose(key - '1');
        else if (key == 'R') choose(-2);
        else if (key == 'X') choose(-1);
        else return super.keyPressed(event);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button()!=0) return false;
        choose(target(event.x(),event.y()));
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean isPauseScreen() { return true; }
}
