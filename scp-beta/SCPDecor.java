import forge.ITextureProvider;
import java.util.*;

public final class SCPDecor {
    static final String[] names={"Мрамор","Каменный стол","Деревянный стол","Гранитный стол","Мраморный стол",
      "Мраморный стул","Деревянный стул","Каменный стул","Полка","Дубовая полка","Еловая полка","Берёзовая полка","Полка из тропического дерева",
      "Плакат SCP-173","Плакат SCP-106","Плакат SCP-079","Плакат SCP-914","Плакат SCP-372","Пульт дверей","Ржавая дверь","Раздвижная дверь","Дым","Вечный огонь","Камень с SCP-019-2"};
    static void register(){
        ModLoader.RegisterTileEntity(Slot.class,"SCPBetaShelf");
        for(int i=0;i<names.length;i++){
            int id=231+i;
            if(lr.m[id]!=null||sv.f[id]!=null)throw new IllegalStateException("Occupied SCP decor "+id);
            lr block=id==231?new mod_SCPBeta.Machine(id,38):id>=239&&id<=243?new Shelf(id):
                id==250||id==251?new Door(id):id==254?new Nest(id):new Fixture(id,0);
            if(block instanceof Door)ModLoader.RegisterBlock(block,DoorItem.class);else ModLoader.RegisterBlock(block);
            ModLoader.AddName(block,names[i].contains("SCP")?names[i]:"SCP "+names[i]);
        }
        int[] material={1,5,206,231,231,5,1};
        for(int i=0;i<7;i++){
            if(i<4)mod_SCPBeta.recipe(232+i,1,"MMM","S S",'M',material[i],'S',280);
            else mod_SCPBeta.recipe(232+i,1,"M  ","MMM","S S",'M',material[i],'S',280);
        }
        mod_SCPBeta.recipe(231,4,"SS","SS",'S',1);
        mod_SCPBeta.recipe(239,1,"III","   ","III",'I',191);
        for(int i=0;i<3;i++)mod_SCPBeta.recipe(240+i,1,"LLL","   ","LLL",'L',new ul(17,1,i));
        mod_SCPBeta.recipe(243,1,"LLL"," V ","LLL",'L',5,'V',106);
        mod_SCPBeta.recipe(249,1,"CCC","IRI","III",'C',8662,'I',265,'R',331);
        mod_SCPBeta.recipe(250,1,"II","II","II",'I',205);
        mod_SCPBeta.recipe(251,1,"II","RR","II",'I',191,'R',331);
        mod_SCPBeta.recipe(253,1,"C","N",'C',216,'N',87);
        mod_SCPBeta.recipe(252,1,"G","C",'C',263,'G',20);
        for(int i=0;i<5;i++)mod_SCPBeta.recipe(244+i,1,"P","D",'P',339,'D',8400+new int[]{0,3,28,45,14}[i]);
    }
    static boolean fixture(int id){return id==213||id==218||id==219||id==220||id==228||id>=232&&id<=249||id==252||id==253;}
    static boolean door(int id){return id==71||id==250||id==251;}
    static final class Door extends vs implements ITextureProvider {
        Door(int id){super(id,wa.f);a("scpBeta"+id);c(3f);}
        public String getTextureFile(){return "/scpb/SCPblox.png";}
        public int a(int side,int meta){return (bA==250?19:20)+((meta&8)==0?16:0);}
        public int a(int meta,Random r){return (meta&8)==0?bA:0;}
        public rp c(rv w,int x,int y,int z){return bA==251&&(w.e(x,y,z)&4)!=0?null:super.c(w,x,y,z);}
    }
    public static final class DoorItem extends qi implements ITextureProvider {
        public DoorItem(int index){super(index);e(1);}
        public String getTextureFile(){return "/scpb/SCPblox.png";}
        public boolean a(ul stack,sz p,rv w,int x,int y,int z,int face){
            if(face!=1||y>=126||!p.e(x,++y,z)||!p.e(x,y+1,z)||!lr.m[br].e(w,x,y,z))return false;
            ts.a(w,x,y,z,(int)Math.floor((p.u+180)/90+.5)&3,lr.m[br]);
            if(!p.aW.d)stack.a--;return true;
        }
    }
    static class Nest extends mod_SCPBeta.Machine {
        Nest(int id){super(id,0);c(.7f);}
        public String getTextureFile(){return "/terrain.png";}
        public int a(int side,int meta){return 36;}
        public int a(Random rng){return 0;}
        public void b(rv w,int x,int y,int z,int meta){
            if(!w.I&&w.v>0)SCPLegacy.spawn(w,x,y,z,SCPMobs.Kind.VASE);
        }
    }
    public static final class Slot extends ij {
        ul stored;
        public boolean canUpdate(){return false;}
        public void b(xb tag){super.b(tag);if(stored!=null)tag.a("ShelfItem",stored.b(new xb()));}
        public void a(xb tag){super.a(tag);stored=tag.b("ShelfItem")?ul.a(tag.k("ShelfItem")):null;}
    }
    static final class Shelf extends zt implements ITextureProvider {
        Shelf(int id){super(id,0,wa.f);a("scpBeta"+id);c(1.5f);}
        public String getTextureFile(){return mod_SCPBeta.ATLAS;}
        public ij m_(){return new Slot();}
        public boolean a(){return false;}
        public boolean b(){return false;}
        public int d(){return SCPVendor.model;}
        public void a(rv w,int x,int y,int z,wd who){w.f(x,y,z,turn(who));}
        public boolean b(rv w,int x,int y,int z,sz p){
            if(w.I)return true;
            Slot slot=(Slot)w.b(x,y,z);if(slot==null)return false;
            if(slot.stored!=null){ul item=slot.stored;slot.stored=null;SCPExtras.give(p,item);}
            else if(p.aj()!=null)slot.stored=p.as.a(p.as.c,1);
            else{p.b("Положите предмет на полку правой кнопкой мыши.");return true;}
            slot.l();w.f(x,y,z,(w.e(x,y,z)&3)|(slot.stored==null?0:4));return true;
        }
        public void b_(rv w,int x,int y,int z){
            ij tile=w.b(x,y,z);
            if(!w.I&&tile instanceof Slot&&((Slot)tile).stored!=null)
                w.a(new ee(w,x+.5,y+.5,z+.5,((Slot)tile).stored));
            super.b_(w,x,y,z);
        }
    }
    static int turn(wd who){return (int)Math.floor(who.u/90+.5)&3;}
    static final class Fixture extends mod_SCPBeta.Machine {
        Fixture(int id,int icon){
            super(id,icon);bounds(0);
            if(id==253)a(1f);
            if(id==252||id==253)c(0f);
        }
        public boolean a(){return false;}
        public boolean b(){return false;}
        public String getTextureFile(){return bA>=244&&bA<=248?"/scpb/SCPPosters.png":mod_SCPBeta.ATLAS;}
        public int d(){return SCPVendor.model;}
        void bounds(int turn){
            if(bA>=244&&bA<=248){
                switch(turn&3){
                    case 0:a(0,0,.94f,1,1,1);break;
                    case 1:a(0,0,0,.06f,1,1);break;
                    case 2:a(0,0,0,1,1,.06f);break;
                    default:a(.94f,0,0,1,1,1);
                }
            }else if(bA==218)a(.25f,0,.25f,.75f,.63f,.75f);
            else if(bA==228)a(.19f,0,.19f,.81f,.94f,.81f);
            else if(bA>=232&&bA<=235)a(0,0,0,1,.875f,1);
            else if(bA>=236&&bA<=238)a(.125f,0,.125f,.875f,.5f,.875f);
            else a(.1f,0,.1f,.9f,.93f,.9f);
        }
        public void a(rv w,int x,int y,int z,wd who){if(bA!=228)w.f(x,y,z,turn(who));}
        public void c(rv w,int x,int y,int z,int face){
            if(bA>=244&&bA<=248&&face>=2)w.f(x,y,z,new int[]{0,0,0,2,3,1}[face]);
        }
        public void a(adg w,int x,int y,int z){bounds(w.e(x,y,z));}
        public rp c(rv w,int x,int y,int z){bounds(w.e(x,y,z));return bA>=244&&bA<=248||bA==252||bA==253?null:super.c(w,x,y,z);}
        public void b(rv w,int x,int y,int z,Random r){
            if(bA==252||bA==253)w.a(bA==252?"largesmoke":"flame",x+.5,y+.36,z+.5,0,.02,0);
        }
        public void a(rv w,int x,int y,int z,kj mob){
            if(bA==253&&!w.I&&!mob.ae)mob.X=Math.max(mob.X,60);
            super.a(w,x,y,z,mob);
        }
        public boolean b(rv w,int x,int y,int z,sz p){
            if(w.I)return true;
            if(bA==249){
                boolean on=(w.e(x,y,z)&4)==0;
                w.f(x,y,z,w.e(x,y,z)^4);int count=0;
                for(int u=x-8;u<=x+8;u++)for(int v=z-8;v<=z+8;v++)for(int h=Math.max(1,y-3);h<=Math.min(126,y+3);h++){
                    int id=w.a(u,h,v);
                    if(door(id)&&(w.e(u,h,v)&8)==0){((vs)lr.m[id]).a(w,u,h,v,on);count++;}
                }
                p.b((on?"Открыто дверей — ":"Закрыто дверей — ")+count);return true;
            }
            if(bA>=236&&bA<=238||bA==220){
                if(!(p instanceof qs))return true;
                if(p.j instanceof Seat){p.g(null);return true;}
                if(p.j!=null||w.g(x,y+1,z))return false;
                Seat seat=new Seat(w,x,y,z);
                if(w.a(seat))p.g(seat);return true;
            }
            return super.b(w,x,y,z,p);
        }
    }
    static final class Seat extends kj {
        final int x,y0,z0,id;
        Seat(rv w,int x,int y,int z){super(w);this.x=x;y0=y;z0=z;id=w.a(x,y,z);a(.01f,.01f);c(x+.5,y+.5,z+.5,0,0);}
        protected void b(){}
        protected void a(xb tag){}
        protected void b(xb tag){}
        public double h(){return 0;}
        public void w_(){
            if(i==null||!i.G()||k.a(x,y0,z0)!=id||i instanceof sz&&((sz)i).P()){
                if(i!=null)i.g(null);v();
            }
        }
    }
}
