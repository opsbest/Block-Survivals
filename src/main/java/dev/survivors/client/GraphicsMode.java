package dev.survivors.client;

import static dev.survivors.ModLanguage.tr;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;
import java.io.IOException;

final class GraphicsMode {
    private static final Path PREF=FabricLoader.getInstance().getConfigDir().resolve("survivors-graphics.txt");
    static boolean high=read();
    private static boolean changed;
    private static boolean read(){
        try{return Files.readString(PREF).trim().equals("high");}
        catch(IOException ignored){return false;}
    }
    static String select(boolean value){
        if(value && !iris())return tr("Yüksek için Iris + Sodium gerekli.","High requires Iris and Sodium.");
        if(value && karma()==null)return tr("Karma ZIP dosyasını shaderpacks içine koy.","Put the Karma ZIP in shaderpacks.");
        try {
            Files.createDirectories(PREF.getParent());
            Files.writeString(PREF,value?"high":"low");
            high=value;
            return null;
        } catch(IOException e){return tr("Grafik ayarı kaydedilemedi.","Could not save graphics settings.");}
    }
    private static boolean iris(){return FabricLoader.getInstance().isModLoaded("iris");}
    private static String karma(){
        Path path=FabricLoader.getInstance().getGameDir().resolve("shaderpacks");
        try(var files=Files.list(path)){
            return files.filter(Files::isRegularFile).map(f->f.getFileName().toString())
                    .filter(n->n.toLowerCase(Locale.ROOT).matches("karma.*[.]zip"))
                    .sorted(Comparator.comparingInt(String::length)).findFirst().orElse(null);
        } catch(IOException e){return null;}
    }
    // Scope the shader to this run. Iris.reload restores the user's saved settings.
    static String apply(){
        if(!iris())return high?tr("Iris bulunamadı. Düşük ayarı seç.","Iris not found. Select Low."):null;
        try {
            String pack=karma();
            if(high && pack==null)return tr("Karma bulunamadı. Düşük ayarı seç.","Karma not found. Select Low.");
            Class<?> iris=Class.forName("net.irisshaders.iris.Iris");
            Object cfg=iris.getMethod("getIrisConfig").invoke(null);
            if(!high && !(boolean)cfg.getClass().getMethod("areShadersEnabled").invoke(cfg))return null;
            changed=true;
            if(high)cfg.getClass().getMethod("setShaderPackName",String.class).invoke(cfg,pack);
            cfg.getClass().getMethod("setShadersEnabled",boolean.class).invoke(cfg,high);
            iris.getMethod("loadShaderpack").invoke(null);
            if(high && ((Optional<?>)iris.getMethod("getCurrentPack").invoke(null)).isEmpty()){
                restore();
                return tr("Karma açılamadı. Iris ayarlarını kontrol et.","Cannot load Karma. Check Iris settings.");
            }
            return null;
        } catch(ReflectiveOperationException | RuntimeException | LinkageError e) {
            restore();
            return tr("Iris grafik ayarı uygulanamadı.","Could not apply Iris settings.");
        }
    }
    static void restore(){
        if(!changed)return;
        changed=false;
        try{Class.forName("net.irisshaders.iris.Iris").getMethod("reload").invoke(null);}
        catch(ReflectiveOperationException | RuntimeException | LinkageError e){System.err.println("Iris reload: "+e);}
    }
}
