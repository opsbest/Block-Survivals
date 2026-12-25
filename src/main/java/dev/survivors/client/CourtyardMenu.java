package dev.survivors.client;

import dev.survivors.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;

import java.io.IOException;
import java.nio.file.*;
import java.util.zip.ZipInputStream;

public final class CourtyardMenu extends Screen {
    private static final String ROOT="Kiraz Koyu/";
    private static boolean launching,seen,returning,cleanup;
    private static int waiting;
    private static Path temporary;
    private final Screen parent;
    private boolean settings;
    private String error;
    private final long opened=System.nanoTime();

    public CourtyardMenu(Screen parent){
        super(Component.literal("Kiraz Köyü"));
        this.parent=parent;
    }

    private static void install(Path base) throws IOException {
        Files.createDirectories(base);
        temporary=Files.createTempDirectory(base,"survivors-run-");
        try(var in=CourtyardMenu.class.getResourceAsStream("/kiraz.zip")){
            if(in==null)throw new IOException("Missing map");
            try(var zip=new ZipInputStream(in)){
                for(var entry=zip.getNextEntry();entry!=null;entry=zip.getNextEntry()){
                    String name=entry.getName().replace((char)92,'/');
                    if(!name.startsWith(ROOT)||entry.isDirectory())continue;
                    Path file=temporary.resolve(name.substring(ROOT.length())).normalize();
                    if(!file.startsWith(temporary))throw new IOException("Invalid path");
                    Files.createDirectories(file.getParent());
                    Files.copy(zip,file);
                }
            }
        }
        if(!Files.isRegularFile(temporary.resolve("level.dat")))throw new IOException("Missing level");
    }
    private static void release(Minecraft mc){
        cleanup=false;
        GraphicsMode.restore();
        Path owned=temporary;
        temporary=null;
        if(owned==null || !owned.getParent().equals(mc.getLevelSource().getBaseDir())
                || Files.isSymbolicLink(owned) || !owned.getFileName().toString().startsWith("survivors-run-"))return;
        try(var access=mc.getLevelSource().validateAndCreateAccess(owned.getFileName().toString())){
            access.deleteLevel();
        }catch(Exception e){System.err.println("Temporary arena retained: "+e);}
    }
    public static void finished(){returning=true;}
    public static void reset(){seen=launching=false;waiting=0;cleanup=true;}
    public static void tick(Minecraft mc){
        if(returning || (temporary!=null && mc.screen instanceof DeathScreen)){
            returning=false;
            if(mc.level!=null)mc.disconnectFromWorld(Component.literal("Tur sona erdi"));
            reset();
            mc.setScreen(new CourtyardMenu(new TitleScreen()));
            return;
        }
        if(cleanup && mc.level==null && !mc.hasSingleplayerServer())release(mc);
        if(mc.player==null || mc.level==null || mc.screen!=null || mc.getOverlay()!=null || seen || !mc.isLocalServer())return;
        if(++waiting<6)return;
        if(!mc.level.getBlockState(new BlockPos(0,79,0)).is(Blocks.LODESTONE)
                || !mc.level.getBiome(new BlockPos(0,80,0)).is(net.minecraft.world.level.biome.Biomes.THE_VOID)){
            if(waiting>=140){seen=true;if(launching)finished();}
            return;
        }
        if(!ClientPlayNetworking.canSend(Net.Action.TYPE))return;
        seen=true;
        if(!launching){if(!SurvivorsClient.active)mc.setScreen(new CourtyardMenu(null));return;}
        launching=false;
        ClientPlayNetworking.send(new Net.Action(Net.Action.START,0));
    }

    private void activate(int index){
        if(index<0 || launching)return;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK,index==0?1.1f:.9f));
        error=null;
        if(index==1){settings=!settings;return;}
        if(index==2 || index==3){error=GraphicsMode.select(index==3);return;}
        if(minecraft.level!=null){
            minecraft.disconnectFromWorld(Component.literal("Tur sona erdi"));
            minecraft.setScreen(this);
        }
        if(temporary!=null || cleanup)release(minecraft);
        error=GraphicsMode.apply();
        if(error!=null)return;
        try {
            install(minecraft.getLevelSource().getBaseDir());
            launching=true;
            seen=cleanup=false;
            waiting=0;
            minecraft.createWorldOpenFlows().openWorld(temporary.getFileName().toString(),()->{
                reset();
                minecraft.setScreen(this);
            });
        }catch(IOException e){
            reset();
            error="Köy yüklenemedi. Kayıt klasörünü kontrol et.";
        }
    }
    @Override public void onClose(){
        if(settings){settings=false;error=null;return;}
        minecraft.setScreen(parent==null && minecraft.level==null?new TitleScreen():parent);
    }
    private float scale(){return Math.min(width/422f,height/254f);}
    private int target(double mx,double my){
        double x=mx/scale()-20,y=(my-height*.5)/scale()+127;
        if(x>=159 && x<185 && y>=19 && y<45)return 1;
        if(x<0 || x>=185)return -1;
        if(!settings)return y>=139 && y<172 ? 0:-1;
        if(y>=91 && y<118)return x<90?2:x>=95?3:-1;
        if(y>=154 && y<181)return 1;
        return -1;
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean twice){
        if(e.button()!=0)return false;
        activate(target(e.x(),e.y()));
        return true;
    }
    @Override public boolean keyPressed(KeyEvent e){
        switch(e.key()){
            case 257,335 -> activate(settings?1:0);
            case 79 -> activate(1);
            case 263,262 -> {if(settings)activate(e.key()==263?2:3);}
            default -> {return super.keyPressed(e);}
        }
        return true;
    }
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){
        float ratio=Math.max(width/854f,height/480f);
        int w=(int)Math.ceil(ratio*854),h=(int)Math.ceil(ratio*480);
        g.blit(RenderPipelines.GUI_TEXTURED,Net.id("textures/gui/courtyard.png"),(width-w)/2,(height-h)/2,0,0,w,h,854,480,854,480);
        g.fillGradient(0,0,width,height,0x150c1024,0x850e0c22);
        float time=(System.nanoTime()-opened)*1e-9f;
        for(int i=0;i<36;i++){
            int a=(int)((i*71+time*12+8*Math.sin(time+i)+width)%width);
            int b=(int)((i*29+time*(6+i%8))%height);
            g.fill(a,b,a+2+i%2,b+1,0xbfffcde4);
        }
        int end=(int)(scale()*225);
        g.fill(0,0,end,height,0xe8101022);
        g.fill(end,0,end+1,height,0xffdb9b91);
    }
    private void button(GuiGraphics g,int x,int y,int w,int h,String s,boolean on,boolean hover){
        g.fill(x,y,x+w,y+h,on?0xff185238:0xff131124);
        g.fillGradient(x,y,x+w,y+h-3,on?0xff56c57a:0xff49455e,on?0xff208052:0xff302b44);
        if(hover)g.fill(x,y,x+w,y+h-3,0x36ffffff);
        g.drawCenteredString(font,s,x+w/2,y+h/2-6,0xffffffff);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        int hover=target(mx,my);
        g.pose().pushMatrix();
        g.pose().translate(0,height*.5f);
        g.pose().scale(scale(),scale());
        g.pose().translate(20,-127);
        g.drawString(font,"§lBLOCK SURVIVORS",0,28,0xffffb3c9,true);
        button(g,159,19,26,26,settings?"×":"",false,hover==1);
        if(!settings) {
            for(int i=0;i<3;i++){
                int y=25+i*5,knob=i==1?175:168;
                g.fill(165,y,179,y+1,0xffffedda);
                g.fill(knob-1,y-1,knob+2,y+2,0xffffb2ca);
            }
        }
        if(hover==1 && !settings)g.drawString(font,"Ayarlar",154,49,0xffffffff,true);
        g.pose().pushMatrix();
        g.pose().translate(0,settings?49:75);
        g.pose().scale(2,2);
        g.drawString(font,settings?"§lAYARLAR":"§lKİRAZ KÖYÜ",0,0,0xfffff1d9,true);
        g.pose().popMatrix();
        if(settings){
            g.drawString(font,"Grafik",0,77,0xffe1defa,true);
            button(g,0,91,90,27,"Düşük",!GraphicsMode.high,hover==2);
            button(g,95,91,90,27,"Yüksek",GraphicsMode.high,hover==3);
            g.drawString(font,GraphicsMode.high?"Karma · X-Haider":"Gölgelendirici kapalı",0,123,0xffcfbedf,true);
            button(g,0,154,185,27,"Tamam",false,hover==1);
        }else{
            g.drawString(font,"Tek oyuncu  ·  Hayatta kal",0,105,0xffd8cfe8,true);
            button(g,0,139,185,33,"§lOYNA   ›",true,hover==0);
            g.drawString(font,"Enter  Oyna       O  Ayarlar",0,186,0xffc1bbd5,true);
        }
        if(error!=null)g.drawWordWrap(font,Component.literal(error),0,214,186,0xffff9898);
        else g.drawString(font,"Her oyun temiz bir köyde başlar.",0,225,0xffbbb2cc,true);
        int edge=(int)(width/scale())-38;
        String[] lines={"Sol tık    Kılıç","Sağ tık   Yayı ger ve bırak","Q   Gürz       C   Takla","B   Ok türü     V   Kamera","Y   Bekleyen ödül"};
        g.fill(edge-159,144,edge+3,226,0xda0e0c1e);
        g.fill(edge-159,139,edge-157,226,0xffffb3c9);
        for(int i=0;i<lines.length;i++)g.drawString(font,lines[i],edge-149,153+i*14,0xfffff0da,true);
        g.drawString(font,"Karma Shader · X-Haider",edge-143,234,0xfff7dfe8,true);
        g.pose().popMatrix();
    }
}
