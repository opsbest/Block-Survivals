package dev.survivors.client;

import static dev.survivors.ModLanguage.tr;

import dev.survivors.Net;
import dev.survivors.ArrowKind;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import dev.survivors.Upgrade;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.item.Items;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public class SurvivorsClient implements ClientModInitializer {
    public static boolean active;
    private static int[] state;
    private static CameraType previous;
    private static KeyMapping rollKey,cycleKey,menuKey;
    private static boolean holding, pressed;
    public static void pressBow() { pressed=true; }
    private static long rollStart, drawStart;
    public static float rollPhase() { return active && state[EXTRA+8]>=0 ? elapsed(rollStart,450):1; }
    public static float rollYaw() { return state[EXTRA+10]; }
    public static boolean drawing() { return active && state[EXTRA+11]>=0; }
    public static float charge() { return drawing()?elapsed(drawStart,50*Upgrade.drawTicks(level(Upgrade.QUICK))):0; }

    private static KeyMapping bind(String title,int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(title,code,KeyMapping.Category.GAMEPLAY));
    }

    private static void action(int kind,float value) {
        ClientPlayNetworking.send(new Net.Action(kind,value));
    }

    private static void controls(Minecraft mc) {
        CourtyardMenu.tick(mc);
        while (menuKey.consumeClick()) {
            if (!active && mc.player!=null && mc.screen==null && mc.level!=null && mc.isLocalServer()
                    && mc.level.getBlockState(new net.minecraft.core.BlockPos(0,79,0)).is(net.minecraft.world.level.block.Blocks.LODESTONE))
                mc.setScreen(new CourtyardMenu(null));
        }
        boolean free=active && mc.player!=null && mc.screen==null && !air && rollPhase()>=1;
        while (rollKey.consumeClick()) if (free && state[EXTRA+9]==0) {
            var v=mc.player.input.getMoveVector();
            float yaw=mc.player.getYRot();
            if (v.x!=0 || v.y!=0) yaw-=(float)Math.toDegrees(Math.atan2(v.x,v.y));
            action(Net.Action.ROLL,yaw);
            free=false;
        }
        while (cycleKey.consumeClick()) if (free && level(Upgrade.BLAST)>0) action(Net.Action.CYCLE,0);
        boolean down=free && mc.options.keyUse.isDown();
        boolean tap=pressed;
        pressed=false;
        if (free && (tap || down) && state[EXTRA+12]==0 && !holding) {
            action(Net.Action.DRAW,0);
            holding=true;
        }
        if (holding && !down) {
            if (active) action(free?Net.Action.FIRE:Net.Action.CANCEL,free?mc.player.getYRot():0);
            holding=false;
        }
    }
    private static final float[] DISTANCES = {6.15f, 4.1f, 7.6f};
    private static final float[] PITCHES = {21, 13, 44};
    private static int view, auraTicks;
    private static float lastDistance = DISTANCES[0];
    private static long changed, frame;
    private static float run, cameraYaw;
    private static final Set<Integer> enemies = new HashSet<>();

    public static boolean shaderActive() { return active && GraphicsMode.high; }
    public static boolean enemy(int id) { return active && enemies.contains(id); }
    public static ItemStack equipment(Upgrade u) {
        var stack=new ItemStack(u.item(level(u)));
        if (u.netherite(level(u)) && (state[EXTRA+7] & u.glintMask())!=0)
            stack.set(net.minecraft.core.component.DataComponents.ENCHANTMENT_GLINT_OVERRIDE,true);
        return stack;
    }
    private static net.minecraft.client.KeyMapping claimKey;
    public static int combo() { return state[EXTRA+3]; }
    public static float swingPhase() { return elapsed(swing,Math.min(310,Upgrade.swingTicks(level(Upgrade.HASTE))*50)); }
    public static float landing() { return elapsed(landed,360); }

    public static void zoom(double scroll) {
        lastDistance = baseZoom();
        changed = System.nanoTime();
        DISTANCES[view] = Math.clamp((float)(DISTANCES[view]-scroll*.45),2.6f,10);
    }
    private static float baseZoom() {
        float t=elapsed(changed,280);
        return lastDistance+(DISTANCES[view]-lastDistance)*t*t*(3-2*t);
    }

    public static float yaw(float yaw) {
        var mc=Minecraft.getInstance();
        if (mc.player==null || mc.options.getCameraType()!=CameraType.THIRD_PERSON_BACK) return yaw;
        long now=System.nanoTime();
        float dt=Math.clamp((now-frame)/1e9f,0,1);
        frame=now;
        float diff=net.minecraft.util.Mth.wrapDegrees(yaw-cameraYaw);
        cameraYaw=yaw-Math.clamp((float)(diff*Math.exp(-24*dt)),-8f,8f);
        float target=mc.player.isSprinting() ? 1:0;
        run+=(target-run)*(1-(float)Math.exp(-6*dt));
        return cameraYaw;
    }

    public static int level(Upgrade u) { return active ? state[6+u.ordinal()] : 0; }

    private static void update(Minecraft mc, net.minecraft.client.KeyMapping camera) {
        controls(mc);
        while (claimKey.consumeClick()) {
            if (active && mc.screen==null && state[EXTRA+6]!=0 && !air) action(Net.Action.CLAIM,0);
        }
        while (camera.consumeClick()) {
            if (!active || mc.player==null || mc.screen!=null) continue;
            lastDistance = baseZoom();
            changed = System.nanoTime();
            view = (view+1)%DISTANCES.length;
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            mc.player.setXRot(PITCHES[view]);
            String label = switch(view) {case 1 -> tr("Yakın","Close"); case 2 -> tr("Yüksek","High"); default -> tr("Takip","Follow");};
            mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(tr("Kamera · ","Camera · ")+label),true);
        }
        int halo = level(Upgrade.HALO);
        if (halo==0 || mc.isPaused() || mc.player==null || mc.level==null || air) return;
        auraTicks++;
        double r = 3+.5*halo;
        for (int i=0;i<12;i++) {
            double a = i*Math.PI/6+auraTicks*.13;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                    mc.player.getX()+r*Math.cos(a),mc.player.getY()+.12,mc.player.getZ()+r*Math.sin(a),0,.006,0);
        }
    }
    private static final int EXTRA = 6 + Upgrade.values().length;
    private static long swing, landed, transition;
    private static float from;
    private static boolean air;
    private static final Map<Integer,Float> health = new HashMap<>();
    private record Damage(Vec3 at, int value, long time) {}
    private static final List<Damage> numbers = new ArrayList<>();

    private static float elapsed(long start, int ms) {
        return Math.clamp((System.nanoTime() - start) / (ms * 1_000_000f), 0, 1);
    }

    private static float lift() {
        float t = elapsed(transition, air ? 540 : 330);
        return from + ((air ? 1 : 0) - from) * t * t * (3 - 2 * t);
    }

    public static boolean flying() { return air; }
    public static float distance() {
        float kick = elapsed(landed, 360);
        float attack = (float)Math.sin(Math.PI*swingPhase());
        return baseZoom()+.62f*run+lift()*1.05f-.6f*(1-kick)-.22f*attack-.85f*charge();
    }
    public static float pitch(float pitch) {
        float t = elapsed(landed, 320);
        if (Minecraft.getInstance().options.getCameraType()!=CameraType.THIRD_PERSON_BACK) return pitch;
        float angle = pitch + 2.4f*run;
        return angle + (77-angle)*lift() + (float)Math.sin(t*19)*(1-t)*2.5f;
    }
    public static float twist() {
        float t = swingPhase();
        if (t >= 1) return 0;
        return switch (state[EXTRA + 3]) {
            case 2 -> 360 * t * t * (3 - 2 * t);
            case 1 -> (float) Math.sin(t * Math.PI * 2) * 48;
            default -> (float) Math.sin(t * Math.PI * 2) * -48;
        };
    }
    public static void attack() {
        var mc = Minecraft.getInstance();
        if (mc.screen == null && mc.player != null && !air)
            ClientPlayNetworking.send(new Net.Attack(mc.player.getYRot(), false));
    }
    public static boolean leap() {
        var player = Minecraft.getInstance().player;
        if (level(Upgrade.MACE)==0 || player == null || player.isShiftKeyDown()) return false;
        var hand = player.getMainHandItem();
        if (!hand.isEmpty() && !hand.is(Items.MACE) && !hand.is(net.minecraft.tags.ItemTags.SWORDS)) return false;
        if (state[EXTRA] == 0) ClientPlayNetworking.send(new Net.Attack(player.getYRot(), true));
        return true;
    }

    @Override
    public void onInitializeClient() {
        rollKey=bind("key.survivors.roll",org.lwjgl.glfw.GLFW.GLFW_KEY_C);
        cycleKey=bind("key.survivors.arrow",org.lwjgl.glfw.GLFW.GLFW_KEY_B);
        menuKey=bind("key.survivors.menu",org.lwjgl.glfw.GLFW.GLFW_KEY_M);
        claimKey=net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.KeyMapping("key.survivors.reward",org.lwjgl.glfw.GLFW.GLFW_KEY_Y,net.minecraft.client.KeyMapping.Category.GAMEPLAY));
        var camera = net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                new net.minecraft.client.KeyMapping("key.survivors.camera", org.lwjgl.glfw.GLFW.GLFW_KEY_V, net.minecraft.client.KeyMapping.Category.GAMEPLAY));
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> update(mc,camera));
        ClientPlayNetworking.registerGlobalReceiver(Net.State.TYPE, (payload, context) -> context.client().execute(() -> {
            int[] next = payload.data();
            if (next.length < EXTRA + Net.ENEMIES) return;
            if (active && next[EXTRA+8]!=state[EXTRA+8]) rollStart=System.nanoTime();
            if (active && next[EXTRA+11]>=0 && state[EXTRA+11]<0) drawStart=System.nanoTime();
            if (active && state[EXTRA + 2] != next[EXTRA + 2]) swing = System.nanoTime();
            if (air != (next[EXTRA + 1] == 1)) {
                from = lift();
                transition = System.nanoTime();
                air = !air;
                if (!air) landed = transition;
            }
            enemies.clear();
            for (int i=EXTRA+Net.ENEMIES; i<next.length; i++) enemies.add(next[i]);
            if (active && next[0]==0 && next[EXTRA+14]==1) CourtyardMenu.finished();
            state = next;
            setActive(context.client(), state[0] == 1);
        }));
        ClientPlayNetworking.registerGlobalReceiver(Net.Cards.TYPE, (payload, context) ->
            context.client().execute(() -> context.client().setScreen(new CardScreen(payload.data()))));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {CourtyardMenu.reset(); setActive(client, false);}));
        HudElementRegistry.addLast(Net.id("hud"), (g, delta) -> hud(g, delta.getGameTimeDeltaPartialTick(true)));
    }

    private static void setActive(Minecraft client, boolean value) {
        if (value == active) return;
        active = value;
        if (value) {
            if (client.player != null) {
                cameraYaw=client.player.getYRot();
                client.player.setXRot(PITCHES[view]);
                client.player.displayClientMessage(net.minecraft.network.chat.Component.literal(tr("V · Kamera    Tekerlek · Mesafe    Shift + Tekerlek · Eşya","V · Camera    Scroll · Zoom    Shift + Scroll · Item")),true);
            }
            previous = client.options.getCameraType();
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else {
            holding=pressed=false;
            health.clear();
            numbers.clear();
            air = false;
            from = 0;
            client.options.setCameraType(previous);
            if (client.screen instanceof CardScreen) client.setScreen(null);
        }
    }

    private static void hud(GuiGraphics g, float delta) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (!active || player == null || mc.level == null || mc.options.hideGui) return;
        var font = mc.font;
        int w = g.guiWidth(), h = g.guiHeight();
        int rx = w - 32, ry = 46;
        g.fill(rx-28, ry-28, rx+28, ry+28, 0xe0101019);
        g.fillGradient(rx-26, ry-26, rx+26, ry+26, 0xb444643f, 0xc01b302c);
        g.fill(rx,ry-26,rx+1,ry+26,0x305affca);
        g.fill(rx-26,ry,rx+26,ry+1,0x305affca);
        double yaw = Math.toRadians(player.getYRot());
        for (int i = EXTRA + Net.ENEMIES; i < state.length; i++) {
            if (!(mc.level.getEntity(state[i]) instanceof Mob m)) continue;
            Float old = health.put(m.getId(), m.getHealth());
            Vec3 top = m.getPosition(delta).add(0, m.getBbHeight() + .28, 0);
            if (old != null && old > m.getHealth())
                numbers.add(new Damage(top, Math.round(old - m.getHealth()), System.nanoTime()));
            if (!m.isAlive()) continue;
            Vec3 d = m.position().subtract(player.position());
            if (d.horizontalDistance() < 24) {
                int x = rx - (int)(d.x * Math.cos(yaw) + d.z * Math.sin(yaw));
                int y = ry - (int)(d.z * Math.cos(yaw) - d.x * Math.sin(yaw));
                if (m.getId()==state[EXTRA+4]) g.fill(x-2,y-2,x+2,y+2,0xffffcc45);
                else g.fill(x-1,y-1,x+1,y+1,0xffff6952);
            }
            if (d.lengthSqr() > 144 || m.getHealth() >= m.getMaxHealth()) continue;
            Vec3 v = mc.gameRenderer.projectPointToScreen(top);
            if (v.z < -1 || v.z > 1 || Math.abs(v.x)>1 || Math.abs(v.y)>1) continue;
            int x = (int)((1+v.x)*w/2), y = (int)((1-v.y)*h/2);
            g.fill(x-11,y-2,x+11,y+2,0xef190d17);
            g.fill(x-10,y-1,x-10+Math.round(20*m.getHealth()/m.getMaxHealth()),y+1,0xffed3635);
        }
        if (health.size() > 256) health.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        numbers.removeIf(n -> elapsed(n.time, 650) >= 1);
        for (Damage n : numbers) {
            float t = elapsed(n.time, 650);
            Vec3 v = mc.gameRenderer.projectPointToScreen(n.at);
            if (v.z < -1 || v.z > 1 || Math.abs(v.x)>1 || Math.abs(v.y)>1) continue;
            int color = n.value >= 15 ? 0xff8347 : 0xffffff;
            g.drawCenteredString(font, ""+n.value, (int)((1+v.x)*w/2), (int)((1-v.y)*h/2-11-22*t),
                    color | ((int)(255*Math.min(1, (1-t)*4)) << 24));
        }
        g.fill(rx-1,ry-1,rx+2,ry+2,0xffffffff);
        g.fill(rx,ry-4,rx+1,ry,0xffffffff);
        int timerY=state[EXTRA+4]==0 ? 1 : 32;
        int clock=state[1];
        g.fill(w/2-31,timerY,w/2+31,timerY+25,0x99080912);
        g.drawCenteredString(font,String.format(Locale.ROOT,"%02d:%02d",clock/60,clock%60),w/2,timerY+2,0xffffe39b);
        g.drawCenteredString(font,state[4]+" / "+state[5],w/2,timerY+12,0xffafff97);
        g.fill(w/2-30,timerY+23,w/2-30+60*state[4]/state[5],timerY+25,0xff73ff58);
        g.drawString(font,"☠ "+state[2]+tr("  §aSv. ","  §aLv. ")+state[3],w-64,5,0xffffffff,true);
        int reward=state[EXTRA+6];
        if (reward>0 && mc.screen==null) {
            String prompt="["+claimKey.getTranslatedKeyMessage().getString()+"] "+switch(reward) {
                case 3 -> tr("Büyü bas","Enchant");
                case 2 -> tr("Boss ödülü","Boss reward");
                default -> tr("Geliştir","Upgrade");
            };
            int size=font.width(prompt)/2+5;
            g.fill(w/2-size,timerY+26,w/2+size,timerY+39,0xdb191126);
            g.drawCenteredString(font,prompt,w/2,timerY+29,reward==3?0xfff3a4ff:0xffffd460);
        }
        if (level(Upgrade.MACE)>0) drawMace(g,w);
        drawSkills(g,w,h);
        float hurt = Math.clamp(1-player.getHealth()/Math.max(1,player.getMaxHealth()*.4f),0,1);
        int red = ((int)(hurt*155)<<24) | 0x990512;
        if (hurt>0) {
            g.fillGradient(0,0,w,h/4,red,0x00990512);
            g.fillGradient(0,h*3/4,w,h,0x00990512,red);
        }
    }

    private static void drawSkills(GuiGraphics g,int w,int h) {
        var mc=Minecraft.getInstance();
        var font=mc.font;
        ArrowKind arrow=ArrowKind.values()[state[EXTRA+13]];
        int y=h-73;
        String label=level(Upgrade.BLAST)==0?tr("Normal ok","Normal arrow"):cycleKey.getTranslatedKeyMessage().getString()+" · "+tr(arrow.title,arrow==ArrowKind.BLAST?"Explosive":"Normal");
        String bow=tr("Sağ tık","Right click")+" · "+(drawing()?tr("Bırak","Release"):state[EXTRA+12]>0?tr("Bekle","Wait"):tr("Yayı ger","Draw bow"));
        int x=w-28-Math.max(font.width(label),font.width(bow));
        g.fill(x,y,w-4,y+32,0xc10b0e19);
        g.renderItem(new ItemStack(arrow.icon),x+2,y+2);
        g.drawString(font,label,x+20,y+4,arrow.color,true);
        g.drawString(font,bow,x+20,y+17,drawing()?0xfff9dc5e:0xfff4f4ff,true);
        int total=arrow==ArrowKind.STANDARD?7:12;
        g.fill(x,y+30,w-4-(w-4-x)*Math.min(total,state[EXTRA+12])/total,y+32,arrow.color);
        int roll=state[EXTRA+9];
        String caption=rollKey.getTranslatedKeyMessage().getString()+" · "+(roll==0?tr("Takla","Roll"):String.format(Locale.ROOT,"%.1fs",roll*.05));
        g.drawString(font,caption,w-6-font.width(caption),y+36,roll==0?0xff80ffcc:0xffbbb5bb,true);
        if (drawing()) {
            int cx=w/2,cy=h/2-21;
            float t=charge();
            if (arrow==ArrowKind.BLAST) g.drawCenteredString(font,t>=.5f?tr("Patlayıcı hazır","Blast ready"):tr("Yarıya kadar ger","Draw halfway"),cx,cy-13,t>=.5f?arrow.color:0xfffff1e1);
            g.fill(cx-24,cy+9,cx+24,cy+14,0xdc0a0d15);
            g.fill(cx-23,cy+10,cx-23+(int)(46*t),cy+13,t==1?0xffffdc69:arrow.color);
            int offset=3+(int)((1-t)*7);
            g.fill(cx-offset-5,cy,cx-offset,cy+1,0xffffffff);
            g.fill(cx+offset,cy,cx+offset+5,cy+1,0xffffffff);
        }
    }

    private static void drawMace(GuiGraphics g,int w) {
        var font = Minecraft.getInstance().font;
        g.fill(w-25,77,w-4,99,0xb0101320);
        g.renderItem(new ItemStack(Items.MACE),w-23,79);
        int cd = state[EXTRA];
        if (cd > 0) g.fill(w-25,99-22*cd/Upgrade.maceTicks(level(Upgrade.MASTERY)),w-4,99,0xa0101220);
        g.drawCenteredString(font,cd>0 ? (cd+19)/20+"s" : Minecraft.getInstance().options.keyDrop.getTranslatedKeyMessage().getString(),w-20,101,cd>0?0xffffffff:0xff95ffb8);
    }
}
