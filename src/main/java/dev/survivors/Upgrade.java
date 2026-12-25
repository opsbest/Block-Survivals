package dev.survivors;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public enum Upgrade {
    SWORD("Kılıç", "Darbelerin güçlenir ve daha uzağa ulaşır.", Items.WOODEN_SWORD, "Hasar", "Menzil"),
    AXES("Balta Darbesi", "Seri bitince yakındaki düşmanları geri iter.", Items.IRON_AXE, "Hedef", "Hasar"),
    ARROWS("Ok Yağmuru", "Son vuruşta en yakın düşmanlara ok yağar.", Items.BOW, "Ok", "Hasar"),
    LIGHTNING("Yıldırım", "Son vuruşta düşmanlara yıldırım düşer.", Items.LIGHTNING_ROD, "Hedef", "Hasar"),
    FROST("Buz Halkası", "Son vuruşun çevrendeki düşmanları yavaşlatır.", Items.BLUE_ICE, "Çap", "Hasar"),
    POWER("Güç", "Tüm saldırıların daha çok hasar verir.", Items.BLAZE_POWDER, "Hasar"),
    HASTE("Çabukluk", "Kılıcını daha hızlı savurursun.", Items.CLOCK, "Aralık"),
    BOOTS("Hız", "Daha hızlı hareket edersin.", Items.LEATHER_BOOTS, "Hız"),
    HEART("Can", "Can sınırın artar ve iki kalp yenilersin.", Items.GOLDEN_APPLE, "Ek kalp"),
    MAGNET("Mıknatıs", "Tecrübe kürelerini uzaktan çekersin.", Items.ENDER_PEARL, "Menzil"),
    MACE("Gürz", "Q ile yüksel ve yere çakıl.", Items.MACE, "Süre"),
    HELMET("Demir Miğfer", "Başını korur.", Items.IRON_HELMET, "Zırh", "Sertlik"),
    CHEST("Elmas Zırh", "Ağır darbeleri hafifletir.", Items.DIAMOND_CHESTPLATE, "Zırh", "Sertlik"),
    LEGS("Demir Tayt", "Bacaklarını korur.", Items.IRON_LEGGINGS, "Zırh", "Sertlik"),
    GREAVES("Demir Bot", "Ayaklarını korur.", Items.IRON_BOOTS, "Zırh", "Sertlik"),
    HALO("Ruh Çemberi", "Çevrene otomatik olarak hasar verir.", Items.SOUL_LANTERN, "Hasar", "Yarıçap"),
    EMBER("Kor Kılıç", "Kılıç darbeleri düşmanı yakar.", Items.FIRE_CHARGE, "Yanma"),
    BLOOM("Filiz", "Yenilenen can miktarını artırır.", Items.CHERRY_SAPLING, "Can/3s"),
    NOVA("Yıldız Yağmuru", "Yakındaki hedeflere yıldız düşürür.", Items.NETHER_STAR, "Hedef", "Hasar"),
    LEECH("Kan Bağı", "Seri bitirince can kazan.", Items.FERMENTED_SPIDER_EYE, "Can"),
    CRIT("Keskinlik", "İki kat kılıç hasarı şansı.", Items.QUARTZ, "Şans"),
    EXECUTE("İnfaz", "Zayıf düşmanı tek vuruşta bitir.", Items.NETHERITE_AXE, "Eşik"),
    THORNS("Dikenler", "Saldırana hasar yansıt.", Items.CACTUS, "Hasar"),
    DODGE("Gölge Adım", "Gelen darbeyi savuştur.", Items.RABBIT_FOOT, "Şans"),
    WARD("Siper", "Bir darbeyi otomatik engelle.", Items.SHIELD, "Süre"),
    WISDOM("Bilgelik", "Kürelerden fazla XP kazan.", Items.EXPERIENCE_BOTTLE, "XP"),
    POISON("Zehir", "Vurduğun düşmanı zehirle.", Items.SPIDER_EYE, "Süre"),
    WIND("Fırtına", "Yakındakileri geri savur.", Items.WIND_CHARGE, "Aralık"),
    VORTEX("Girdap", "Düşmanları hedefe çek.", Items.ENDER_EYE, "Hasar"),
    RAGE("Öfke", "Yarı can altında daha sert vur.", Items.REDSTONE, "Hasar"),
    REACH("Uzun Kol", "Kılıç menzilini artır.", Items.BAMBOO, "Menzil"),
    HUNTER("Dev Avcısı", "Boss hasarını artır.", Items.DRAGON_BREATH, "Hasar"),
    ECHO("Yankı", "Seri bitince ikinci bir dalga vurur.", Items.ECHO_SHARD, "Hasar"),
    METEOR("Göktaşı", "Altı saniyede bir alanı yak.", Items.MAGMA_CREAM, "Hasar"),
    PHOENIX("Anka", "Ölümcül darbede bir kez diril.", Items.TOTEM_OF_UNDYING, "Şans"),
    SUN("Güneş", "Seri bitince ışık patlaması yarat.", Items.BEACON, "Hasar"),
    MASTERY("Gürz Ustası", "Gürz daha hızlı hazır olur.", Items.HEAVY_CORE, "Süre"),
    FANGS("Diş Tuzağı", "Seri sonunda önüne dişler çıkar.", Items.BONE,"Hasar"),
    SHATTER("Buz Kıran", "Yavaş hedeflere ek hasar ver.", Items.PACKED_ICE,"Hasar"),
    QUARRY("Av Ödülü", "Her 20 leşte can yenile.", Items.GLISTERING_MELON_SLICE,"Can"),
    CINDER("Köz", "Yanan hedefler ek hasar alır.", Items.CAMPFIRE,"Hasar"),
    STORM("Paratoner", "Gürz inişinde şimşek yayılır.", Items.LIGHTNING_ROD,"Hedef"),
    CATALYST("Katalizör", "Öldürdükçe gürz süresi azalır.", Items.SCULK_CATALYST,"Süre"),
    FURY("Savaş Narası", "Her 12 leşte kısa süre hızlan.", Items.GOAT_HORN,"Süre"),
    QUICK("Seri Çekiş","Yayı daha hızlı ger.",Items.STRING,"Süre"),
    VOLLEY("Çoklu Atış","Tam çekişte ek oklar at.",Items.CROSSBOW,"Ek ok"),
    BOW_POWER("Güçlü Yay","Okların hasarı artar.",Items.BOW,"Hasar"),
    BLAST("Patlayıcı Ok","Yarım çekişte patlar. B ile değiştir.",Items.TNT,"Yarıçap"),
    QUICKSTEP("Çeviklik","Takla daha hızlı hazır olur.",Items.RABBIT_HIDE,"Süre"),
    ICE_ROLL("Buz İzi","Taklayla buz dalgası yarat.",Items.SNOWBALL,"Hasar"),
    SHADOW("Gölge Kesik","Takla sonrası ilk vuruş güçlenir.",Items.IRON_SWORD,"Hasar"),
    GUARD("Sert İniş","Takladan sonra direnç kazan.",Items.SHIELD,"Süre"),
    ARC_BOW("Sekme","Ok isabet edince ek hedef vur.",Items.SPECTRAL_ARROW,"Hasar"),
    RECOVERY("İkinci Nefes","Taklada az miktar can kazan.",Items.HONEY_BOTTLE,"Can"),
    RING("Alev Çemberi","Her 6 leşte çevreni yak.",Items.MAGMA_CREAM,"Hasar"),
    PULSE("Şok Dalgası","Takla bitince düşmanları savur.",Items.WIND_CHARGE,"Hasar"),
    FAN("Ok Yelpazesi","Her üçüncü kılıç darbesinde oklar saç.",Items.SPECTRAL_ARROW,"Ok"),
    BEACON("Yaşam Pınarı","Her 15 leşte can ve emilim kazan.",Items.GOLDEN_CARROT,"Can"),
    // The following enchantments are offered only by the netherite forge.
    CLEAVE("Yarma", "Yakın dövüş hasarını artır.", Items.ENCHANTED_BOOK,"Hasar"),
    SOUL("Ruh Emme", "Her 4 leşte can yenile.", Items.SOUL_TORCH,"Can"),
    ARC("Ark", "Seri sonu iki hedefe zincir vur.", Items.END_CRYSTAL,"Hasar"),
    AEGIS("Muhafız", "Darbe engelleme şansını artır.", Items.ENCHANTED_BOOK,"Şans"),
    REPAIR("Onarım", "Seviye atlayınca ek can kazan.", Items.ANVIL,"Can"),
    RETALIATE("Misilleme", "Darbe alınca çevreye vur.", Items.AMETHYST_CLUSTER,"Hasar"),
    FROSTSTEP("Kırağı", "Koşarken çevreni yavaşlat.", Items.BLUE_ICE,"Yarıçap"),
    BLINK("Rüzgâr", "Koşu ve yürüyüş hızı kazan.", Items.WIND_CHARGE,"Hız"),
    LANDING("Yıkım", "Gürz darbesi güçlenir.", Items.ENCHANTED_BOOK,"Hasar");

    public static final int MAX = 5;
    public final String title, text;
    public final Item icon;
    public final String[] stats;

    Upgrade(String title, String text, Item icon, String... stats) {
        this.title = title;
        this.text = text;
        this.icon = icon;
        this.stats = stats;
    }

    public boolean enchantment() { return ordinal()>=CLEAVE.ordinal(); }

    public int glintMask() { return 1<<ordinal(); }
    public boolean netherite(int n) {
        return (gear() || this==SWORD) && n==max();
    }

    public Upgrade[] runes() {
        return switch (this) {
            case SWORD -> new Upgrade[]{CLEAVE,SOUL,ARC};
            case HELMET, CHEST -> new Upgrade[]{AEGIS,REPAIR,RETALIATE};
            case LEGS, GREAVES -> new Upgrade[]{FROSTSTEP,BLINK,LANDING};
            default -> throw new IllegalStateException("Not a forge item");
        };
    }

    public static int drawTicks(int n) {return 18-3*n;}
    public static int rollTicks(int n) {return 46-5*n;}
    public int max() {
        if (this==VOLLEY) return 2;
        if (ordinal()>=QUICK.ordinal() && !enchantment()) return 3;
        if (enchantment()) return 2;
        return switch (this) {
            case MACE, PHOENIX, SUN -> 1;
            case HELMET, CHEST, LEGS, GREAVES -> 4;
            case LEECH, CRIT, EXECUTE, THORNS, DODGE, WARD, WISDOM, POISON, WIND, VORTEX, RAGE, REACH, HUNTER, ECHO, METEOR, MASTERY -> 3;
            case HALO, NOVA, EMBER, BLOOM, FANGS, SHATTER, QUARRY, CINDER, STORM, CATALYST, FURY -> 3;
            default -> MAX;
        };
    }

    public boolean gear() { return this==HELMET || this==CHEST || this==LEGS || this==GREAVES; }

    public int toughness(int n) { return gear() ? Math.max(0,n-2) : 0; }
    public int armor(int n) {
        if (n==0 || !gear()) return 0;
        return switch (this) {
            case CHEST -> n+4;
            case LEGS -> n+2;
            default -> Math.min(n,3);
        };
    }

    private static final Item[][] SETS = {
        {Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS},
        {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},
        {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS},
        {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS}
    };

    public Item item(int level) {
        if (gear() && level>0) return SETS[level-1][ordinal()-HELMET.ordinal()];
        if (this != SWORD) return icon;
        return switch (level) {
            case 2 -> Items.STONE_SWORD;
            case 3 -> Items.IRON_SWORD;
            case 4 -> Items.DIAMOND_SWORD;
            case 5 -> Items.NETHERITE_SWORD;
            default -> Items.WOODEN_SWORD;
        };
    }

    public String description() { return ModLanguage.card(name()+".text",text); }
    public String stat(int row) { return ModLanguage.card(stats[row],stats[row]); }
    public String name(int level) {
        if (ModLanguage.english()) {
            if (this==SWORD) return switch(level) {
                case 2 -> "Stone Sword";
                case 3 -> "Iron Sword";
                case 4 -> "Diamond Sword";
                case 5 -> "Netherite Sword";
                default -> "Wooden Sword";
            };
            String base=ModLanguage.card(name(),title);
            if (!gear()) return base;
            String material=switch(level) {
                case 1 -> "Leather"; case 2 -> "Iron"; case 3 -> "Diamond"; default -> "Netherite";
            };
            return material+" "+base;
        }
        if (gear()) {
            String material = switch(level) { case 1 -> "Deri"; case 2 -> "Demir"; case 3 -> "Elmas"; default -> "Netherit"; };
            return material+" "+title.substring(title.indexOf(' ')+1);
        }
        if (this != SWORD) return title;
        return switch (level) {
            case 2 -> "Taş Kılıç";
            case 3 -> "Demir Kılıç";
            case 4 -> "Elmas Kılıç";
            case 5 -> "Netherit Kılıç";
            default -> "Tahta Kılıç";
        };
    }

    public static int swingTicks(int level) { return Math.max(3, 8-level); }
    public static int maceTicks(int mastery) { return 20*(16-3*mastery); }

    public int tier(int n) {
        if (gear()) return switch(n) { case 1 -> 0; case 2 -> 1; case 3 -> 2; default -> 3; };
        if (this==SWORD) return n-1;
        int base = switch (this) {
            case RING, PULSE, FAN, BEACON -> 2;
            case QUICK, BLAST, QUICKSTEP -> 1;
            case BOW_POWER,ICE_ROLL,SHADOW,GUARD,ARC_BOW -> 2;
            case VOLLEY,RECOVERY -> 3;
            case SHATTER, CINDER, FURY -> 1;
            case STORM, CATALYST, FANGS, QUARRY -> 2;
            case CLEAVE, SOUL, ARC, AEGIS, REPAIR, RETALIATE, FROSTSTEP, BLINK, LANDING -> 3;
            case SUN, PHOENIX -> 4;
            case ECHO, METEOR, VORTEX, LEECH -> 3;
            case EXECUTE, WARD, DODGE, CRIT, HUNTER, MASTERY -> 2;
            case POISON, WIND, RAGE, THORNS -> 1;
            case REACH, WISDOM -> 0;
            case MAGNET, BOOTS -> 0;
            case SWORD, POWER, HASTE, HEART -> 1;
            case AXES, ARROWS, FROST -> 2;
            case MACE, CHEST, LIGHTNING, NOVA -> 3;
            case HALO, EMBER, LEGS -> 2;
            case HELMET, GREAVES, BLOOM -> 1;
        };
        return Math.min(4, base + n/2);
    }

    public String value(int row,int n) {
        String value=rawValue(row,n);
        if (!ModLanguage.english()) return value;
        return value.startsWith("%") ? value.substring(1)+"%" : value.replace(',','.');
    }
    private String rawValue(int row, int n) {
        if (n == 0 && ordinal() <= FROST.ordinal()) return "0";
        return switch (this) {
            case RING -> ""+6*n;
            case PULSE -> ""+4*n;
            case FAN -> ""+(n==0?0:1+n*2);
            case BEACON -> ""+2*n;
            case QUICK -> decimal(5*drawTicks(n))+"s";
            case QUICKSTEP -> decimal(5*rollTicks(n))+"s";
            case VOLLEY -> ""+2*n;
            case BOW_POWER -> "%"+20*n;
            case BLAST -> n==0?"0":decimal(440+70*(n-1));
            case ARC_BOW -> ""+4*n;
            case ICE_ROLL -> ""+5*n;
            case SHADOW -> "%"+30*n;
            case GUARD -> n+"s";
            case RECOVERY -> decimal(50*n);
            case SHATTER, CINDER -> "%"+(15*n);
            case FANGS -> ""+5*n;
            case QUARRY -> ""+2*n;
            case STORM -> ""+2*n;
            case CATALYST -> decimal(5*n)+"s";
            case FURY -> ""+2*n+"s";
            case CLEAVE -> "%"+(18*n);
            case SOUL -> ""+n;
            case ARC -> ""+9*n;
            case AEGIS -> "%"+4*n;
            case REPAIR -> ""+3*n;
            case RETALIATE -> ""+5*n;
            case FROSTSTEP -> n==0?"0":""+(2+n);
            case BLINK -> "%"+12*n;
            case LANDING -> "%"+20*n;
            case LEECH -> decimal(50*n);
            case CRIT -> "%"+(10*n);
            case EXECUTE, DODGE -> "%"+(6*n);
            case THORNS -> ""+(3*n);
            case WARD -> n==0 ? "-" : (15-3*n)+"s";
            case WISDOM, HUNTER -> "%"+(25*n);
            case POISON -> 2*n+"s";
            case WIND -> n==0 ? "-" : (8-n)+"s";
            case VORTEX -> ""+(4*n);
            case RAGE -> "%"+(20*n);
            case REACH -> decimal(n*35);
            case ECHO -> ""+(6*n);
            case METEOR -> ""+(12*n);
            case PHOENIX -> ""+n;
            case SUN -> ""+(30*n);
            case MASTERY -> maceTicks(n)/20+"s";
            case SWORD -> row == 0 ? "" + (5 + 2*n) : decimal(320 + 35*n);
            case AXES -> row == 0 ? "" + (1+n) : "6";
            case ARROWS -> row == 0 ? "" + n : "7";
            case LIGHTNING -> row == 0 ? "" + n : "14";
            case FROST -> row == 0 ? decimal(600 + 120*n) : "" + (1+n);
            case POWER -> "%" + (20*n);
            case HASTE -> decimal(5 * swingTicks(n)) + "s";
            case BOOTS -> "%" + (10*n);
            case HEART -> "" + (2*n);
            case MAGNET -> "" + (4+3*n);
            case HELMET, CHEST, LEGS, GREAVES -> "" + (row==0 ? armor(n) : toughness(n));
            case MACE -> n==0 ? "-" : maceTicks(0)/20+"s";
            case EMBER -> n+"s";
            case HALO -> n==0 ? "0" : row==0 ? ""+(2+n) : decimal(300+50*n);
            case NOVA -> n==0 ? "0" : row==0 ? ""+n : "10";
            case BLOOM -> decimal(150+50*n);
        };
    }

    private static String decimal(int hundredths) {
        return String.format(java.util.Locale.ROOT, "%.2f", hundredths / 100.0).replace('.', ',');
    }
}
