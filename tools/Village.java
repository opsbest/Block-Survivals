package dev.survivors;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.Heightmap;
import static net.minecraft.world.level.block.Blocks.*;
import java.util.Random;

// Offline map generator for the bundled void template. Never run against player saves.
final class Village {
    final ServerLevel w;
    final Random r=new Random(937);
    Village(ServerLevel world) { w=world; }
    void put(int x,int y,int z,Block b) {
        var state=b.defaultBlockState();
        if(b instanceof LeavesBlock) state=state.setValue(LeavesBlock.PERSISTENT,true);
        if(b==WHEAT) state=state.setValue(CropBlock.AGE,7);
        w.setBlock(new BlockPos(x,y,z),state,2|16);
    }
    void tree(int x,int z,boolean cherry){
        int height=5+r.nextInt(3);
        for(int y=-3;y<height;y++) put(x,80+y,z,cherry?CHERRY_LOG:OAK_LOG);
        for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++)for(int y=-2;y<=2;y++)
            if(i*i+j*j+2*y*y<8+r.nextInt(5) && (i!=0||j!=0||y>=0))
                put(x+i,80+height+y,z+j,cherry?CHERRY_LEAVES:OAK_LEAVES);
        for(int i=-1;i<=1;i++) put(x+i,80,z+1,i==0?POPPY:AZALEA);
    }
    void house(int x,int z,Block roof,Block wall) {
        int dir=z>0?-1:1;
        for(int i=-4;i<=4;i++)for(int j=-3;j<=3;j++) {
            put(x+i,79,z+j,SPRUCE_PLANKS);
            if(Math.abs(i)!=4 && Math.abs(j)!=3) continue;
            for(int y=0;y<5;y++){
                Block b=y==0?COBBLESTONE:wall;
                if(Math.abs(i)==4&&Math.abs(j)==3||y==4||i==0) b=STRIPPED_SPRUCE_LOG;
                if(y==2 && (Math.abs(i)==2||j==0)) b=HONEYCOMB_BLOCK;
                if(i==0 && j==dir*3 && y<2) b=OAK_PLANKS;
                put(x+i,80+y,z+j,b);
            }
        }
        for(int i=-5;i<=5;i++)for(int j=-4;j<=4;j++) {
            int top=89-Math.abs(i);
            if(Math.abs(j)==3) for(int h=85;h<top;h++) put(x+i,h,z+j,i==0?SPRUCE_LOG:wall);
            put(x+i,top,z+j,Math.abs(j)==4||i==0?DARK_OAK_PLANKS:roof);
        }
        for(int y=86;y<91;y++) put(x+2,y,z-1,BRICKS);
        put(x+2,91,z-1,COBBLESTONE_SLAB);
        for(int i:new int[]{-3,3}) {
            put(x+i,80,z+4*dir,BARREL);
            put(x+i,81,z+4*dir,LANTERN);
        }
    }
    void build(){
        for(int x=-50;x<=50;x++)for(int z=-50;z<=50;z++) {
            double d=Math.hypot(x,z);
            int top=w.getHeight(Heightmap.Types.WORLD_SURFACE,x,z);
            for(int y=top-1;y>=80;y--) put(x,y,z,AIR);
            if(d>49)continue;
            int h=d>34?(int)Math.max(0,(d-34)*(.32+.15*Math.cos(x*.5)+.12*Math.sin(z*.4))):0;
            for(int y=76;y<79+h;y++)put(x,y,z,DIRT);
            double road=Math.min(Math.abs(x-2*Math.sin(z*.21)),Math.min(Math.abs(z+2*Math.sin(x*.25)),Math.abs(d-16)));
            boolean path=road<1.2+r.nextFloat()*.95||d<4;
            Block floor=path?switch(r.nextInt(9)){case 0 -> COARSE_DIRT;case 1 -> GRAVEL;default -> DIRT_PATH;}:GRASS_BLOCK;
            put(x,79+h,z,floor);
            if(d>=33 && d<34.6)for(int y=80;y<83;y++)put(x,y,z,BARRIER);
            else if(!path && d<14 && r.nextInt(5)==0)put(x,80+h,z,switch(r.nextInt(10)){case 0->POPPY; case 1->OXEYE_DAISY;case 2->DANDELION;default->SHORT_GRASS;});
        }
        put(0,79,0,LODESTONE);
        house(-15,19,BRICKS,WHITE_TERRACOTTA);
        house(14,20,WARPED_PLANKS,CALCITE);
        house(-16,-18,SPRUCE_PLANKS,YELLOW_TERRACOTTA);
        house(15,-18,BRICKS,SMOOTH_SANDSTONE);
        house(-26,5,WARPED_PLANKS,DIORITE);
        house(26,-6,SPRUCE_PLANKS,WHITE_TERRACOTTA);
        for(int i=0;i<30;i++) tree((int)(38*Math.cos(i*.20944)),(int)(38*Math.sin(i*.20944)),i%3==0);
        for(int[] a:new int[][]{{-9,8},{11,-6},{-21,-8},{22,11},{6,25},{-6,-25},{-26,14},{25,-15}})tree(a[0],a[1],a[0]%2==0);
        for(int sign:new int[]{-1,1}) {
            for(int x=4;x<=9;x++)for(int z=-23;z<=-18;z++){
                put(sign*x,79,sign*z,x==6?WATER:FARMLAND);
                put(sign*x,80,sign*z,x==6?AIR:WHEAT);
            }
            for(int[] a:new int[][]{{7,6},{-12,12},{-19,-4},{4,-14}}){
                int x=a[0]*sign,z=a[1]*sign;
                put(x,80,z,HAY_BLOCK);put(x+1,80,z,HAY_BLOCK);put(x,81,z,HAY_BLOCK);
                put(x,80,z-1,PUMPKIN);put(x-1,80,z,CRAFTING_TABLE);
            }
            for(int x:new int[]{-12,12}) {
                for(int y=80;y<84;y++) put(x,y,sign*4,OAK_FENCE);
                put(x,84,sign*4,LANTERN);
            }
        }
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++) {
            int x=i+5,z=j+13;
            if(Math.abs(i)==2||Math.abs(j)==2) put(x,80,z,MOSSY_COBBLESTONE);
            else put(x,80,z,WATER);
            if(Math.abs(i)==2&&Math.abs(j)==2)for(int y=81;y<84;y++)put(x,y,z,SPRUCE_FENCE);
            put(x,84,z,SPRUCE_SLAB);
        }
        System.out.println("VILLAGE COMPLETE");
    }
}
