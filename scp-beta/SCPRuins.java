import java.util.*;

final class SCPRuins {
    // One candidate per 12x12 chunks. Stay inside the vanilla +8..+23 decoration area.
    static Random candidate(long seed,int cx,int cz){
        Random r=new Random(seed ^ (Math.floorDiv(cx,12)*341873128712L + Math.floorDiv(cz,12)*132897987541L));
        int a=2+r.nextInt(8),b=2+r.nextInt(8);
        return Math.floorMod(cx,12)==a && Math.floorMod(cz,12)==b?r:null;
    }
    static void generate(rv w,int x,int z){
        if(w.I)return;
        Random r=candidate(w.s(),x>>4,z>>4);
        if(r==null)return;
        x+=16;z+=16;
        ps spawn=w.u();
        long dx=x-spawn.a,dz=z-spawn.c;
        if(dx*dx+dz*dz<128*128)return;
        build(w,x,z,SCPRooms.plans.get(r.nextInt(SCPRooms.plans.size())),r);
    }
    static boolean ground(int id){
        return id==1||id==2||id==3||id==12||id==13||id==24||id==80;
    }
    static boolean build(rv w,int x,int z,SCPRooms.Plan plan,Random r){
        int low=128,high=0;
        int[][] base=new int[9][9];
        for(int i=0;i<9;i++)for(int j=0;j<9;j++){
            int u=x+i-4,v=z+j-4,h=w.f(u,v)-1;
            if(h<2||h>120||!ground(w.a(u,h,v)))return false;
            base[i][j]=h;
            low=Math.min(low,h);high=Math.max(high,h);
            if(high-low>3)return false;
        }
        int y=(low+high+1)/2;
        if(plan.code.equals("409"))for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)
            for(int h=y-2;h<y;h++)if(!ground(w.a(x+i,h,z+j)))return false;
        for(int i=0;i<9;i++)for(int j=0;j<9;j++){
            int u=x+i-4,v=z+j-4;
            for(int h=Math.min(y,base[i][j]);h<=y+6;h++){
                int id=w.a(u,h,v);
                if(h<=base[i][j]?!ground(id):!SCPRooms.replaceable(id,1))return false;
            }
        }
        if(!w.a(kj.class,rp.b(x-4,low,z-4,x+5,y+7,z+5)).isEmpty())return false;
        int turn=r.nextInt(4),a=new int[]{1,0,-1,0}[turn],b=new int[]{0,1,0,-1}[turn];
        int breach=r.nextBoolean()?4:-4,depth=r.nextInt(5)-2;
        int roof=plan.code.equals("682")||plan.code.equals("173")?5:4;
        for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){
            int u=x+i*a-j*b,v=z+i*b+j*a;
            int edge=Math.max(Math.abs(i),Math.abs(j));
            for(int h=base[u-x+4][v-z+4];h<y;h++)w.b(u,h,v,48,0);
            for(int h=y+1;h<=y+6;h++)if(w.a(u,h,v)!=0)w.b(u,h,v,0,0);
            boolean grass=edge==3&&r.nextInt(3)==0;
            int floor=grass?2:r.nextInt(4)==0?48:r.nextBoolean()?98:191;
            w.b(u,y,v,floor,floor==98?r.nextInt(3):0);
            if(grass)w.b(u,y+1,v,31,1);
            if(edge==4){
                if(j==-4&&Math.abs(i)<=1)continue;
                int gap=Math.abs(i-breach)+Math.abs(j-depth);
                int height=gap<=1?0:gap==2?1:Math.abs(i)==4&&Math.abs(j)==4?roof:roof-r.nextInt(3);
                if(i==-2&&j==-4)height=2;
                for(int h=1;h<=height;h++){
                    int id=h==1&&r.nextBoolean()?48:r.nextInt(3)==0?205:191;
                    if(h==2&&!(i==-2&&j==-4)&&Math.abs(i)+Math.abs(j)<7)id=r.nextBoolean()?20:0;
                    w.b(u,y+h,v,id,0);
                }
                if(i==-2&&j==-4){
                    w.b(u,y+3,v,63,(8+4*turn)&15);
                    od sign=(od)w.b(u,y+3,v);
                    sign.a[0]="[ SCP ]";sign.a[1]="SCP-"+plan.code;sign.a[3]="! ! !";
                }else if(height>0&&r.nextBoolean())w.b(u,y+height+1,v,18,4);
            }else if(edge==3){
                if(j==-3&&Math.abs(i)<=1)continue;
                if(r.nextInt(4)==0)w.b(u,y+1,v,r.nextBoolean()?48:18,4);
                if(i*breach<0||j==3){
                    w.b(u,y+roof,v,r.nextBoolean()?196:205,0);
                    w.b(u,y+roof+1,v,18,4);
                }
            }
        }
        // Hanging vines on the intact rear lintel, attached toward local +Z.
        for(int i=-2;i<=2;i++){
            int u=x+i*a-3*b,v=z+i*b+3*a;
            w.b(u-b,y+roof,v+a,205,0);
            w.b(u-b,y+roof-1,v+a,205,0);
            int length=1+r.nextInt(roof-1);
            for(int h=1;h<=length;h++)if(w.a(u,y+roof-h,v)==0)w.b(u,y+roof-h,v,106,1<<turn);
        }
        contents(w,x,y,z,plan,r,turn);
        w.c(x-4,low,z-4,x+4,y+6,z+4);
        return true;
    }
    static void contents(rv w,int x,int y,int z,SCPRooms.Plan plan,Random r,int turn){
        Set<Integer> fixtures=new LinkedHashSet<Integer>();
        for(int[] block:plan.blocks){
            int id=block[3];
            if(id==192||id==193||id==204||id>=207&&id<=225)fixtures.add(id);
        }
        // 822's original room is a glass enclosure with a sand and iron core.
        if(plan.code.equals("822")){
            w.b(x,y,z,12,0);w.b(x,y+1,z,228,15);
            for(int i=-2;i<=2;i++)w.b(x+i,y+1,z+2,20,0);
        }
        int n=0;
        for(int id:fixtures){
            int u=x+n++;
            if(id==214)w.b(u,y,z,2,0);
            if(id==217){
                // Spread can reach down three blocks. Keep that entire volume granite.
                for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)
                    for(int h=-2;h<=0;h++)w.b(x+i,y+h,z+j,206,0);
            }
            w.b(u,y+1,z,id,id==193||id==225?turn:id==217||id==210?1:0);
        }
        if(r.nextInt(3)==0){
            w.b(x+2,y+1,z-2,54,0);
            fh chest=(fh)w.b(x+2,y+1,z-2);
            int item=r.nextInt(SCPItems.names.length+1);
            int id=SCPItems.FIRST+(item==SCPItems.names.length?24+r.nextInt(4):item);
            chest.a(r.nextInt(chest.a()),new ul(id,1,0));
        }
        Set<SCPMobs.Kind> seen=EnumSet.noneOf(SCPMobs.Kind.class);
        int slot=0;
        for(SCPRooms.Spawn s:plan.spawns){
            if(!seen.add(s.kind))continue;
            SCPMobs.Creature mob=new SCPMobs.Creature(w,s.kind);
            mob.vermin=plan.code.equals("027")&&s.kind==SCPMobs.Kind.HUMAN;
            mob.c(x+.5+(slot++==0?-1:1),y+1.02,z-.5,r.nextInt(360),0);
            w.a(mob);
        }
    }
}
