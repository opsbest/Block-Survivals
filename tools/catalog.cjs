// Regenerate the Turkish card reference with node tools/catalog.cjs.
const fs = require("node:fs");
const source=fs.readFileSync("src/main/java/dev/survivors/Upgrade.java","utf8");
const entries = [...source.matchAll(/^    ([A-Z_]+)\("([^"]+)",\s*"([^"]+)"/gm)];
const cards = new Map(entries.map(([,id,title,detail])=>[id,{title,detail}]));
const groups = {
  "Kılıç ve yakın dövüş":"SWORD POWER HASTE REACH CRIT EXECUTE EMBER POISON SHATTER CINDER RAGE HUNTER LEECH",
  "Seri bitiriciler":"AXES ARROWS LIGHTNING FROST ECHO FANGS SUN FAN",
  "Gürz":"MACE MASTERY CATALYST STORM",
  "Yay":"BLAST BOW_POWER QUICK VOLLEY ARC_BOW",
  "Takla ve hareket":"BOOTS QUICKSTEP ICE_ROLL SHADOW GUARD RECOVERY PULSE",
  "Set ve savunma":"HELMET CHEST LEGS GREAVES THORNS DODGE WARD HEART BLOOM PHOENIX QUARRY BEACON",
  "Alan etkileri ve destek":"HALO NOVA WIND VORTEX METEOR RING FURY MAGNET WISDOM",
  "Netherit kılıç büyüleri":"CLEAVE SOUL ARC",
  "Miğfer ve göğüslük büyüleri":"AEGIS REPAIR RETALIATE",
  "Tayt ve bot büyüleri":"FROSTSTEP BLINK LANDING"
};
const extra={
  SWORD:"Tahta → Taş → Demir → Elmas → Netherit. 6 seviyede bir ilk çekilişte çıkar.",
  AXES:"Üçüncü isabette 2–6 düşmana 6 hasar verir ve geri iter.",
  MACE:"2. seviyenin ilk seçiminde çıkar. Q ile sıçrayıp 4,5 blok çevrene vurursun.",
  MASTERY:"Bekleme süresi 16 → 13 → 10 → 7 saniye. Gürz açıldıktan sonra 4, 10 ve 16. seviyelerde önceliklidir.",
  CATALYST:"Her öldürme bekleme süresinden 0,05–0,15 sn düşürür. Alt sınır 6 sn.",
  BLAST:"3. seviyede çıkar. Sağ tıkla en az yarıya ger. B ile normal oka geç. Yarıçap 4,4 → 5,1 → 5,8 blok.",
  RING:"Her 6 öldürmede 6 blok çevrene 6 / 12 / 18 hasar verip düşmanları 3 sn yakarsın.",
  FAN:"İsabetli seri sonunda 3 / 5 / 7 ok atarsın.",
  BEACON:"Her 15 öldürmede 2 / 4 / 6 can ve 7 sn emilim kazanırsın.",
  PULSE:"Takla bitince 5 blok çevrendeki düşmanlara 4 / 8 / 12 hasar verir ve normal düşmanları savurur.",
  HALO:"2. seviyede çıkar. Her 1,5 sn çevrendeki düşmanlara vurur.",
  MAGNET:"XP kürelerini çekme mesafesi 7 bloktan başlayıp her kademede 3 blok artar."
};
let out="# Kiraz Köyü · "+entries.length+" geliştirme ve büyü\n\nSeviye atlayınca üç karttan birini seç. **R** kartları yeniler, **X** seçimi atlar. Netherit büyüsünü ertelersen **Y** ile tekrar açabilirsin.\n\nHer zırh parçası Deri → Demir → Elmas → Netherit sırasını izler. Dört parçayı tamamlayınca en düşük parçanın kademesine göre ek koruma ve iyileşme kazanırsın.\n";
for(const [title,ids] of Object.entries(groups)){
  out+="\n## "+title+"\n\n| Kart | Etki |\n|---|---|\n";
  for(const id of ids.split(" ")){
    const c=cards.get(id);
    if(!c) throw new Error(id);
    const name=["HELMET","CHEST","LEGS","GREAVES"].includes(id)?c.title.replace(/^\S+/,"Deri"):c.title;
    out+="| "+name+" | "+(extra[id]||c.detail)+" |\n";
    cards.delete(id);
  }
}
if(cards.size)throw new Error([...cards.keys()].join(","));
fs.writeFileSync("GELISTIRMELER.md",out);
