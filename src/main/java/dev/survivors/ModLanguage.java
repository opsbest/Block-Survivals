package dev.survivors;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** The single-player client and its integrated server share this setting. */
public final class ModLanguage {
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("survivors-language.txt");
    private static volatile boolean english=read();
    private static final Properties CARDS=new Properties();
    static {
        try (var stream=ModLanguage.class.getResourceAsStream("/assets/survivors/cards_en.properties")) {
            if (stream!=null) CARDS.load(new InputStreamReader(stream,StandardCharsets.UTF_8));
        } catch (IOException e) { System.err.println("Block Survivors translations: "+e); }
    }
    private ModLanguage(){}
    private static boolean read(){
        try { return "en".equals(Files.readString(FILE).trim()); }
        catch(IOException e){return false;}
    }
    public static boolean english(){return english;}
    public static String tr(String turkish,String en){return english ? en : turkish;}
    public static String select(boolean en){
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE,en?"en":"tr");
            english=en;
            return null;
        } catch(IOException e) {
            return tr("Dil ayarı kaydedilemedi.","Could not save language.");
        }
    }
    static String card(String key,String fallback){
        return english ? CARDS.getProperty(key,fallback) : fallback;
    }
}
