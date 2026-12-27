import java.io.*;
import java.util.*;
import forge.ITextureProvider;

// Local X runs along the facade. Local Z points from the entrance into the cell.
public final class SCPRooms {
    static final List<Plan> plans=new ArrayList<Plan>();
    static final int PEARL=8500;
    static final int[] decor={204,205,206,207,208,209,210,211,212,213,214,215,216,217,218,219,220,221,222,223,224,225};
    static final String[] names={"Блок крови","Ржавое железо","Гранит","Плоть","Кость","Трубы SCP-015","Красный лёд SCP-009","Ваза SCP-019","Саркофаг SCP-076","Терминал SCP-079","Саженец SCP-143","Картина SCP-151","Свеча SCP-310","Кристалл SCP-409","Колокольчик SCP-513","SCP-789-J","Унитаз","Стол документов SCP","Древесина SCP-143","Источник SCP-006","Красное озеро SCP-354","Кофейный автомат SCP-294"};
    static final int[] icons={7,22,13,62,63,41,71,35,43,54,4,36,37,5,15,38,38,24,17,3,7,27};
    static final class Plan {
        String code; int icon,pearl,entranceX,minZ=999,maxZ=-999,minX=999,maxX=-999,level;
        boolean door;
        List<int[]> blocks=new ArrayList<int[]>();
        List<Spawn> spawns=new ArrayList<Spawn>();
        void add(int[] b){
            blocks.add(b);
            minZ=Math.min(minZ,b[2]);maxZ=Math.max(maxZ,b[2]);
            minX=Math.min(minX,b[0]);maxX=Math.max(maxX,b[0]);
            if((b[3]==71||b[3]==64)&&b[4]<8&&!door){door=true;entranceX=b[0];}
            if(b[3]>=200 && b[3]<=203)level=Math.max(level,b[3]-199);
        }
        int width(){return maxX-minX+1;}
        int depth(){return maxZ-minZ+1;}
    }
    static class Spawn {
        final SCPMobs.Kind kind;final double x,y,z;
        Spawn(String[] fields){
            kind=SCPMobs.kind(fields[1]);x=Double.parseDouble(fields[2]);y=Double.parseDouble(fields[3]);z=Double.parseDouble(fields[4]);
        }
    }
    static {
        try(BufferedReader in=new BufferedReader(new InputStreamReader(SCPRooms.class.getResourceAsStream("/scpb/rooms.txt"),"UTF-8"))){
            String line;Plan plan=null;
            while((line=in.readLine())!=null){
                String[] t=line.split(" ");
                if(t[0].equals("@")){
                    plan=new Plan();plan.code=t[1];plan.icon=Integer.parseInt(t[2]);plan.pearl=Integer.parseInt(t[3]);plans.add(plan);
                }else if(t[0].equals("s"))plan.spawns.add(new Spawn(t));
                else{
                    int[] b=new int[5];
                    for(int i=0;i<5;i++)b[i]=Integer.parseInt(t[i]);
                    plan.add(b);
                }
            }
        }catch(IOException e){throw new ExceptionInInitializerError(e);}
        for(Plan p:plans)if(!p.door&&!p.blocks.isEmpty())p.entranceX=(p.minX+p.maxX)/2;
    }
    static int[] catalog(int[] equipment){
        List<Integer> ids=new ArrayList<Integer>();
        for(int i=0;i<plans.size();i++)ids.add(SCPMobs.FIRST+i);
        for(int id:equipment)ids.add(id);
        for(int id:decor){ids.add(id);if(id==210)ids.add(Anomalies.SERUM);}
        for(int i=231;i<=254;i++)ids.add(i);
        for(int i=0;i<Coffee.names.length;i++)ids.add(Coffee.id(i));
        for(int id:new int[]{228,229,230,8640})ids.add(id);
        SCPExtras.catalog(ids);for(int i=8655;i<=8680;i++)ids.add(i);
        ids.add(SCPFauna.WOOL);ids.add(SCPFauna.PILLAR);ids.add(SCPLake.BUCKET);
        for(int i=0;i<28;i++)ids.add(SCPItems.FIRST+i);
        for(int i=0;i<plans.size();i++)if(plans.get(i).pearl>=0)ids.add(PEARL+i);
        int[] result=new int[ids.size()];
        for(int i=0;i<result.length;i++)result[i]=ids.get(i);
        return result;
    }
    static class Pearl extends sv implements ITextureProvider {
        Pearl(int i,Plan p){super(PEARL+i-256);d(p.pearl);a("scpPearl"+p.code);}
        public String getTextureFile(){return "/scpb/SCPPearls.png";}
    }
    static void register(){
        for(int i=0;i<decor.length;i++){
            int id=decor[i];
            if(lr.m[id]!=null||sv.f[id]!=null)throw new IllegalStateException("Occupied SCP block "+id);
            if(id!=223&&id!=224)mod_SCPBeta.block(id,icons[i],names[i]);
        }
        mod_SCPBeta.recipe(221,1," S ","SWS"," S ",'S',191,'W',58);
        for(int i=0;i<plans.size();i++){
            Plan p=plans.get(i);
            if(p.pearl<0)continue;
            if(sv.f[PEARL+i]!=null)throw new IllegalStateException("Occupied pearl ID");
            ModLoader.AddName(new Pearl(i,p),"Жемчуг SCP-"+p.code);
        }
    }
    static class Transform {
        final int x,y,z,turn,offset,front,cos,sin;
        Transform(Plan p,int x,int y,int z,int rotation){
            this.x=x;this.y=y;this.z=z;turn=rotation&3;
            offset=p.entranceX;front=p.blocks.isEmpty()?0:p.minZ;
            cos=new int[]{1,0,-1,0}[turn];sin=new int[]{0,1,0,-1}[turn];
        }
        int x(int u,int v){return x+cos*(u-offset)-sin*(v-front);}
        int z(int u,int v){return z+sin*(u-offset)+cos*(v-front);}
        double sx(double u,double v){return x+.5+cos*(u-offset-.5)-sin*(v-front-.5);}
        double sz(double u,double v){return z+.5+sin*(u-offset-.5)+cos*(v-front-.5);}
        int meta(int id,int m){
            if(id==193||id==225||id==215||id==211||id==213||id==237||id==220||id==219)return turn;
            if(id==71||id==64||id==107)return (m&12)|((m+turn)&3);
            if(id==67||id==53)for(int i=0;i<turn;i++)m=new int[]{2,3,1,0}[m&3];
            if(id==50||id==76||id==77)for(int i=0;i<turn;i++)if(m>0&&m<5)m=new int[]{0,3,4,2,1}[m];
            return m;
        }
    }
    // Preserve builds, containers and bedrock. Permit normal terrain in foundations.
    static boolean replaceable(int old,int relativeY){
        switch(old){
            case 0:case 31:case 32:case 37:case 38:case 39:case 40:case 78:return true;
            case 1:case 2:case 3:case 12:case 13:case 14:case 15:case 16:case 21:case 24:case 56:case 73:case 74:case 82:return relativeY<=0;
            default:return false;
        }
    }
    static boolean place(Plan p,rv w,sz player,int x,int y,int z){
        int facing=(int)Math.floor(player.u/90F+.5F)&3;
        // Clip the anchor, never the chamber. Reserve headroom for the tall vendor.
        int bottom=0,top=0;
        for(int[] block:p.blocks){
            bottom=Math.min(bottom,block[1]);
            top=Math.max(top,block[1]+(block[3]==193||block[3]==225?1:0));
        }
        if(!p.blocks.isEmpty())y=Math.max(1-bottom,Math.min(127-top,y));
        Transform t=new Transform(p,x,y,z,facing);
        boolean relocate=false;
        for(int[] b:p.blocks){
            int xx=t.x(b[0],b[2]),yy=y+b[1],zz=t.z(b[0],b[2]);
            int height=b[3]==193||b[3]==225?2:1;
            if(b[3]!=0 && player.y.d>xx && player.y.a<xx+1 && player.y.e>yy && player.y.b<yy+height && player.y.f>zz && player.y.c<zz+1)
                relocate=true;
            // A document explicitly replaces its footprint, including tile entities.
            for(int h=0;h<height;h++)if(w.a(xx,yy+h,zz)!=0)w.b(xx,yy+h,zz,0,0);
        }
        if(p.blocks.isEmpty()){
            SCPMobs.Creature probe=new SCPMobs.Creature(w,p.spawns.get(0).kind);
            probe.c(x+.5,y+.02,z+.5,0,0);
            if(y<1||y+probe.J>=128||!w.a(probe,probe.y).isEmpty()){player.b("Недостаточно места");return false;}
        }
        // Place the shell before doors and attachments, then invalidate the whole region.
        for(int pass=0;pass<3;pass++)for(int[] b:p.blocks){
            int id=b[3],stage=id==0?0:(id==50||id==76||id==77||id==55||id==71||id==64||id==39)?2:1;
            if(pass!=stage)continue;
            int xx=t.x(b[0],b[2]),yy=y+b[1],zz=t.z(b[0],b[2]);
            w.b(xx,yy,zz,id,(id==210||id==217)?1:t.meta(id,b[4]));
        }
        if(!p.blocks.isEmpty()){
            int r=Math.max(p.width(),p.depth())+1;
            w.c(x-r,Math.max(0,y-51),z-r,x+r,Math.min(127,y+18),z+r);
        }
        if(relocate&&!w.a(player,player.y).isEmpty()){
            // Prefer a free spot just outside the entrance, then the roof or surface.
            escape:for(int h=0;h<128;h++)for(int dist=1;dist<=5;dist++){
                int u=x+t.sin*dist,v=z-t.cos*dist;
                for(int sign:new int[]{1,-1})if(PocketMaze.safe(w,u,y+h*sign,v)){
                    PocketMaze.move(player,u,y+h*sign,v);break escape;
                }
            }
        }
        for(Spawn s:p.spawns){
            SCPMobs.Creature mob=new SCPMobs.Creature(w,s.kind);
            mob.vermin=p.code.equals("027")&&s.kind==SCPMobs.Kind.HUMAN;
            mob.c(t.sx(s.x,s.z),y+s.y+.02,t.sz(s.x,s.z),player.u+180,0);
            if(!w.a(mob) && p.blocks.isEmpty())return false;
        }
        w.a(x+.5,y+.5,z+.5,"fire.ignite",.8F,1F);
        player.b("SCP-"+p.code+" создан"+(p.level>0?" | Карта уровня "+p.level+" и выше":""));
        return true;
    }
    // Pre-0.15 glass pens were generated with an air layer under the walls.
    // Identify one by its iron lintel, glass shell and intact roof near a dragon.
    static boolean repairPen(rv w,int x,int feet,int z){
        Plan pen=plans.get(12);
        if(!pen.code.equals("111"))return false;
        for(int y=feet;y<=feet+1;y++)for(int u=x-6;u<=x+6;u++)for(int v=z-6;v<=z+6;v++){
            if(!w.d(u,y,v)||w.a(u,y+2,v)!=42||w.a(u,y+4,v)!=20||w.a(u,y-1,v)!=0)continue;
            rotation:for(int turn=0;turn<4;turn++){
                Transform t=new Transform(pen,u,y,v,turn);
                int x1=t.x(pen.minX,pen.minZ),x2=t.x(pen.maxX,pen.maxZ);
                int z1=t.z(pen.minX,pen.minZ),z2=t.z(pen.maxX,pen.maxZ);
                int left=Math.min(x1,x2),right=Math.max(x1,x2),front=Math.min(z1,z2),back=Math.max(z1,z2);
                if(x<=left||x>=right||z<=front||z>=back)continue;
                for(int[] block:pen.blocks){
                    if(block[1]!=-1&&block[3]!=20)continue;
                    int a=t.x(block[0],block[2]),b=t.z(block[0],block[2]);
                    if(!w.d(a,y,b)||w.a(a,y+block[1],b)!=(block[1]==-1?0:20))continue rotation;
                }
                List occupants=w.a(kj.class,rp.b(left,y-1,front,right+1,y,back+1));
                for(Object obj:occupants){
                    if(!(obj instanceof SCPMobs.Creature))continue rotation;
                    SCPMobs.Creature dragon=(SCPMobs.Creature)obj;
                    if(dragon.type!=SCPMobs.Kind.DRAGON||dragon.i!=null||
                       !w.a(dragon,rp.b(dragon.y.a,y,dragon.y.c,dragon.y.d,y+1,dragon.y.f)).isEmpty())continue rotation;
                }
                for(Object obj:occupants){
                    kj dragon=(kj)obj;
                    dragon.d(dragon.o,y+.02,dragon.q);dragon.M=0;dragon.s=0;
                }
                for(int a=left;a<=right;a++)for(int b=front;b<=back;b++)w.b(a,y-1,b,191,0);
                w.c(left,y-1,front,right,y,back);
                return true;
            }
        }
        return false;
    }
    static void door(rv w,int x,int y,int z,boolean on){
        // Original readers sit diagonally to the top of the door.
        for(int a=x-1;a<=x+1;a++)for(int b=z-1;b<=z+1;b++){
            if(!SCPDecor.door(w.a(a,y-1,b)) || (w.e(a,y-1,b)&8)!=0)continue;
            boolean keep=on;
            if(!on)for(int u=a-1;u<=a+1;u++)for(int v=b-1;v<=b+1;v++)
                if(w.a(u,y,v)>=200 && w.a(u,y,v)<=203 && (w.e(u,y,v)&1)!=0)keep=true;
            ((vs)lr.m[w.a(a,y-1,b)]).a(w,a,y-1,b,keep||w.s(a,y,b)||w.s(a,y-1,b));
        }
    }
    static boolean use(int id,rv w,int x,int y,int z,sz player){
        if(w.I)return false;
        ul held=player.aj();
        if(id==221){
            if(held==null||held.c<PEARL||held.c>=PEARL+plans.size()){
                player.b("Возьмите жемчуг SCP в руку и положите бумагу в инвентарь");return true;
            }
            int output=SCPMobs.FIRST+held.c-PEARL;
            for(int i=0;i<player.as.a.length;i++)if(player.as.a[i]!=null&&player.as.a[i].c==339){
                player.as.a(i,1);player.as.a(player.as.c,1);
                ul item=new ul(output,1,0);player.as.a(item);if(item.a>0)player.a(item);
                w.a(x+.5,y+.5,z+.5,"random.pop",1F,.9F);return true;
            }
            player.b("Нужна бумага");return true;
        }
        if(id==212||id==218||id==211){
            if(!SCPFacility.spawner(w,x,y,z,id,player.U))player.b("Объект уже рядом или выход перекрыт.");
            return true;
        }
        if(id==209){SCPFacility.splash(w,player);return true;}
        if(id==214&&held!=null&&held.c==351&&held.i()==15){
            if(SCPFacility.tree(w,x,y,z)&&!player.aW.d)player.as.a(player.as.c,1);
            return true;
        }
        if(id==219){w.a(player,"scpb.scp789j",1,1);player.a(new ade(ud.k.H,160,1));return true;}
        if(id==213){SCPExtras.menu(player,79,null);return true;}
        if(id==225){
            ModLoader.getMinecraftInstance().a(new Coffee(w,x,y,z));
            return true;
        }

        return false;
    }
}
