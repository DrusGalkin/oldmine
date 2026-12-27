import forge.ITextureProvider;
import java.util.Random;

// Beta 1.8.1 ModLoader / Forge 1.1.2. IDs are fixed to keep saved worlds stable.
public class mod_SCPBeta extends BaseMod {
    static final String ATLAS="/scp_beta.png";
    static final int CARD=8274, STEEL=191, CLOCK=192, VEND=193, CASE=194, SIREN=195, GRATE=196, READER=200;
    static final String[] tiers={"1","2","3","Омни"};
    static final String[] modes={"Очень грубо","Грубо","1:1","Тонко","Очень тонко"};
    public String Version(){return "SCPCraft Beta 0.18 (b1.8.1)";}
    public void GenerateSurface(rv world,Random random,int x,int z){SCPRuins.generate(world,x,z);}

    static final int[] equipment={CLOCK,VEND,SIREN,STEEL,CASE,GRATE,200,201,202,203,CARD,CARD+1,CARD+2,CARD+3};

    static final int[] catalog=SCPRooms.catalog(equipment);
    public void AddRenderer(java.util.Map<Class<? extends kj>,px> renderers){
        Anomalies.renderers(renderers);
        renderers.put(SCPMobs.Creature.class,new dt(new SCPMobs.Model(),.4f));
    }
    static void removeCatalog(java.util.List<ul> items){
        java.util.Iterator<ul> it=items.iterator();
        while(it.hasNext()){
            ul item=it.next();
            if(item==null)continue;
            for(int id:catalog)if(item.c==id){it.remove();break;}
        }
    }
    // TMI rebuilds its own list on opening a container.
    static boolean promote(java.util.List<ul> items,boolean stacks){
        int n=0;
        while(n<catalog.length && n<items.size() && items.get(n).c==catalog[n])n++;
        if(n==catalog.length)return false;
        removeCatalog(items);
        for(int i=0;i<catalog.length;i++){
            int id=catalog[i];
            items.add(i,new ul(id,stacks?sv.f[id].d():1,0));
        }
        return true;
    }
    @SuppressWarnings("unchecked")
    public boolean OnTickInGUI(float partial,net.minecraft.client.Minecraft mc,qr screen){
        if(screen!=null&&screen.getClass()==so.class&&mc.f!=null&&!mc.f.I&&mc.r==screen){
            mc.a(new SCPCommands.Chat((so)screen));return true;
        }
        if(!(screen instanceof em) || mc.f==null || mc.f.I)return true;
        if(screen instanceof on && ((on)screen).d instanceof li)SCPInventory.attach((on)screen);
        java.util.List<ul> list=TMIConfig.getInstance().getItems();
        if(list!=null && !list.isEmpty())promote(list,true);
        return true;
    }

    public void ModsLoaded(){
        // The legacy resource thread waits for a remote index before scanning local audio.
        net.minecraft.client.Minecraft client=ModLoader.getMinecraftInstance();
        for(String track:SCPItems.tracks){
            String key="streaming/scp"+track+"record.ogg";
            java.io.File file=new java.io.File(client.E,"resources/"+key);
            if(file.isFile())client.a(key,file);
        }
        for(String clip:new String[]{"096cry","096seen","096scream","heartbeat","stairs","rustle1","rustle2","rustle3","whispers","mrbrass","munch","scp789j","stonedooropen","cowbell","294use","914use","oldman","roar1","roar2"}){
            String key="newsound/scpb/"+clip+".wav";
            java.io.File file=new java.io.File(client.E,"resources/"+key);
            if(file.isFile())client.a(key,file);
            else System.err.println("Missing SCP sound: "+file);
        }
        for(String atlas:new String[]{ATLAS,SCPMobs.SHEET,"/scpb/SCPblox.png","/scpb/SCPPearls.png","/scpb/151.png","/scpb/294.png","/scpb/261.png","/scpb/019.png","/scpb/SCPPosters.png"})
            forge.MinecraftForgeClient.preloadTexture(atlas);
    }

    public boolean OnTickInGame(float t,net.minecraft.client.Minecraft mc){
        if(mc.r==null && mc.f!=null && mc.h!=null)Anomalies.clean(mc.f,mc.h);
        PocketMaze.hud.render(mc);return true;
    }
    public boolean RenderWorldBlock(qo renderer,adg w,int x,int y,int z,lr block,int model){
        xe.a.b(block.c(w,x,y,z));
        if(block.bA==216)new SCPCandle.Mesh(x+.5,y,z+.5,1).draw();
        else if(SCPDecor.fixture(block.bA))new SCPCandle.Mesh(x+.5,y,z+.5,1).furniture(block.bA,w.e(x,y,z));
        else new SCPVendor.Mesh(x+.5,y,z+.5,w.e(x,y,z)&3).draw(block.bA);
        return true;
    }
    public void RenderInvBlock(qo renderer,lr block,int meta,int model){
        xe.a.b();
        if(block.bA==216)new SCPCandle.Mesh(0,-.52,0,1.3).draw();
        else if(SCPDecor.fixture(block.bA))new SCPCandle.Mesh(0,-.46,0,1).furniture(block.bA,2);
        else new SCPVendor.Mesh(0,-.66,0,2).draw(block.bA);
        xe.a.a();
    }
    public mod_SCPBeta(){
        SCPVendor.model=ModLoader.getUniqueBlockModelID(this,true);
        ModLoader.SetInGameHook(this,true,false);
        ModLoader.SetInGUIHook(this,true,false);
        SCPMobs.register();
        for(int id=191;id<=203;id++) if((id<=196||id>=200)&&(lr.m[id]!=null||sv.f[id]!=null))
            throw new IllegalStateException("SCP block ID occupied: "+id);
        for(int n=0;n<4;n++){
            if(sv.f[CARD+n]!=null) throw new IllegalStateException("SCP card ID occupied: "+(CARD+n));
            ModLoader.AddName(new Card(n),"Карта доступа SCP "+tiers[n]);
            block(READER+n,8+n,"Считыватель карт "+tiers[n]);
        }
        block(STEEL,23,"Укреплённое железо");
        block(CLOCK,6,"SCP-914 Часовой механизм");
        block(VEND,2,"SCP-261 Торговый автомат");
        block(CASE,21,"Корпус механизма");
        block(SIREN,4,"Сирена");
        block(GRATE,42,"Решётка");
        SCPRooms.register();
        SCPItems.register();
        Anomalies.register();
        SCPFauna.register();
        SCPLake.register();
        SCPEffects.register();Coffee.register();
        SCPDecor.register();SCPFacility.register();SCPExtras.register();
        recipe(8655,1,"P P"," P ",'P',230);
        recipe(STEEL,1," I ","IBI"," I ",'I',265,'B',42);
        recipe(CARD,1,"PPP","III",'P',339,'I',265);
        recipe(READER,4,"BBB","IRI","III",'B',77,'I',265,'R',331);
        recipe(GRATE,6,"BBB","BBB","BBB",'B',101);
        recipe(CASE,1," I ","IRI"," I ",'I',STEEL,'R',331);
        recipe(CLOCK,1,"IGI","CMC","IRI",'I',265,'G',266,'C',347,'M',CASE,'R',331);
        recipe(VEND,1,"IGI","IMI","IRI",'I',265,'G',20,'M',CASE,'R',331);
        recipe(SIREN,1," R ","ITI"," I ",'I',265,'R',331,'T',76);
        for(int n=1;n<4;n++) recipe(READER+n,1,"RX",'R',READER+n-1,'X',new int[]{0,265,266,264}[n]);
    }
    static void recipe(int id,int count,Object... parts){
        for(int i=0;i<parts.length;i++) if(parts[i] instanceof Integer)
            parts[i]=new ul((Integer)parts[i],1,0);
        ModLoader.AddRecipe(new ul(id,count,0),parts);
    }
    static void block(int id,int icon,String name){
        lr block;
        if(id==214)block=new SCPFacility.Sapling(id,icon);
        else if(id==229)block=new SCPFacility.Leaves(id,icon);
        else if(id==216)block=new SCPCandle(id,icon);
        else if(id==211||id==VEND||id==215||id==225)block=new SCPVendor(id,icon);
        else if(SCPDecor.fixture(id))block=new SCPDecor.Fixture(id,icon);
        else if(id>=READER&&id<READER+4)block=new Reader(id,icon);
        else block=new Machine(id,icon);
        ModLoader.RegisterBlock(block);
        ModLoader.AddName(block,name.contains("SCP") ? name : "SCP "+name);
    }
    static class Card extends sv implements ITextureProvider {
        Card(int n){super(CARD+n-256); d(22+n); e(1); a("scpCard"+n);}
        public String getTextureFile(){return SCPMobs.SHEET;}
    }
    static final class Reader extends Machine {
        Reader(int id,int icon){super(id,icon);}
        public boolean a(){return false;}
        public rp c(rv w,int x,int y,int z){return null;}

        // Bit zero is power. Zero facing preserves existing saves and room plans.
        public void c(rv w,int x,int y,int z,int side){
            if(side>=0 && side<6)w.f(x,y,z,(side+1)<<1);
        }
        static final int[] dx={0,0,0,0,1,-1}, dz={0,0,1,-1,0,0};
        int facing(adg w,int x,int y,int z){
            int face=(w.e(x,y,z)>>1)-1;
            if(face>=0 && face<6)return face;
            int fallback=-1;
            for(int f=2;f<=5;f++){
                int u=x+dx[f],v=z+dz[f],id=w.a(u,y,v);
                if(id==0 || id==71 || id>=READER && id<READER+4)continue;
                if(w.a(u+dz[f],y,v+dx[f])==71 || w.a(u-dz[f],y,v-dx[f])==71)return f;
                if(fallback<0 || lr.m[id].b())fallback=f;
            }
            if(fallback>=0)return fallback;
            return w.a(x,y-1,z)==0 && w.a(x,y+1,z)!=0 ? 0 : 1;
        }
        public void a(adg w,int x,int y,int z){
            float lo=5/16f,hi=11/16f,t=3/16f;
            switch(facing(w,x,y,z)){
                case 0:a(lo,1-t,.25f,hi,1,.75f);break;
                case 1:a(lo,0,.25f,hi,t,.75f);break;
                case 2:a(lo,.25f,1-t,hi,.75f,1);break;
                case 3:a(lo,.25f,0,hi,.75f,t);break;
                case 4:a(1-t,.25f,lo,1,.75f,hi);break;
                case 5:a(0,.25f,lo,t,.75f,hi);break;
            }
        }
        public int d(adg w,int x,int y,int z,int side){
            return side==facing(w,x,y,z) ? 32+bA-READER+4*(w.e(x,y,z)&1) : 40;
        }
        // Large face for a readable inventory icon.
        public void h(){a(0,0,.3125f,1,1,.6875f);}
        public int a(int side,int meta){return side==2||side==3 ? super.a(side,meta) : 40;}
    }

    static class Machine extends lr implements ITextureProvider {
        Machine(int id,int icon){super(id,icon,wa.f); c(3F); b(15F); a(lr.i); a("scpBeta"+id);if(id==216)a(.94f);if(id==210||id==217||id==228)a(true);if(id==210)bO=1F;}
        public String getTextureFile(){return bA>=204||bA==STEEL||bA==CASE||bA==GRATE||bA==CLOCK?"/scpb/SCPblox.png":ATLAS;}
        boolean reader(){return bA>=READER && bA<READER+4;}
        public boolean b(){return !reader() && bA!=GRATE;}
        public boolean isBlockNormalCube(rv w,int x,int y,int z){return b();}
        public int a(int side,int meta){
            if(reader() && (meta&1)!=0)return bz+4;
            if(bA==SIREN && meta>=4)return 6;
            if(bA==222)return side<2?0:3;
            if(bA==CLOCK && side<2)return 21;
            return bz;
        }
        public boolean g(){return reader();}
        public boolean b(adg w,int x,int y,int z,int side){return reader() && (w.e(x,y,z)&1)!=0;}
        public boolean e(rv w,int x,int y,int z,int side){return b((adg)w,x,y,z,side);}
        void sound(rv w,int x,int y,int z,String s,float pitch){
            w.a(x+.5,y+.5,z+.5,s,0.7F,pitch);
        }
        void signal(rv w,int x,int y,int z,int value){
            w.f(x,y,z,(w.e(x,y,z)&14)|value); w.j(x,y,z,bA); SCPRooms.door(w,x,y,z,value!=0);
            sound(w,x,y,z,value==0?"scpb.doorclose":"scpb.dooropen",1F);
        }
        public void a(rv w,int x,int y,int z,Random rng){
            if(w.I)return;
            if(SCPFacility.timed(bA)||bA==228){SCPFacility.tick(w,x,y,z,bA,rng);return;}
            if(bA==210||bA==217){Anomalies.spread(w,x,y,z,bA,rng);return;}
            if(reader() && (w.e(x,y,z)&1)!=0)signal(w,x,y,z,0);
            if(bA==SIREN && w.e(x,y,z)>=4){
                if(!w.s(x,y,z)){w.f(x,y,z,w.e(x,y,z)%4);return;}
                sound(w,x,y,z,new String[]{"scpb.alarmclassic","scpb.alarmretro","scpb.alarmscary","scpb.alarmspeaker"}[w.e(x,y,z)%4],1F);
                w.a(x,y,z,bA,new int[]{56,72,512,136}[w.e(x,y,z)%4]);
            }
        }
        public void c(rv w,int x,int y,int z,int side){
            if(bA==210||bA==217)w.f(x,y,z,1);
        }
        public void a(rv w,int x,int y,int z){if(SCPFacility.timed(bA))w.a(x,y,z,bA,SCPFacility.delay(bA));a(w,x,y,z,0);}
        public void a(rv w,int x,int y,int z,int neighbor){
            if(bA!=SIREN || w.I)return;
            int m=w.e(x,y,z);
            boolean on=w.s(x,y,z);
            if(on!=(m>=4)){
                w.f(x,y,z,m%4+(on?4:0));
                if(on)w.a(x,y,z,bA,1);
            }
        }
        public rp c(rv w,int x,int y,int z){
            return bA==217?rp.b(x+.125,y+.125,z+.125,x+.875,y+.875,z+.875):super.c(w,x,y,z);
        }
        public void a(rv w,int x,int y,int z,kj mob){if(bA==228||bA==229||bA==219)SCPFacility.touch(w,x,y,z,bA,mob);if(bA==217)Anomalies.touch(w,x,y,z,mob);}
        public void b(rv w,int x,int y,int z,kj mob){if(bA==228||bA==229||bA==219)SCPFacility.touch(w,x,y,z,bA,mob);if(bA==217)Anomalies.touch(w,x,y,z,mob);}
        public void a(rv w,int x,int y,int z,sz p){if(bA==209)SCPFacility.splash(w,p);if(bA==217)Anomalies.touch(w,x,y,z,p);}
        public boolean b(rv w,int x,int y,int z,sz player){
            if(bA==217)Anomalies.touch(w,x,y,z,player);
            if(bA==210 && player.aj()!=null && player.aj().c==Anomalies.SERUM)
                return sv.f[Anomalies.SERUM].a(player.aj(),player,w,x,y,z,1);
            if(bA>=204)return SCPRooms.use(bA,w,x,y,z,player);
            if(!reader() && bA!=CLOCK && bA!=VEND && bA!=SIREN)return false;
            if(w.I)return true;
            ul held=player.aj();
            int id=held==null?-1:held.c, mode=w.e(x,y,z);
            if(reader()){
                if(!allowed(bA,id)){player.b("Доступ запрещён. Нужна карта уровня "+tiers[bA-READER]);return true;}
                if((mode&1)==0){signal(w,x,y,z,1);w.a(x,y,z,bA,55);}
            }else if(bA==SIREN){
                int tone=(mode+1)%4;
                w.f(x,y,z,mode/4*4+tone);
                sound(w,x,y,z,"note.harp",.65F+.32F*tone);
            }else if(bA==CLOCK && held==null){
                ModLoader.getMinecraftInstance().a(new SCPExtras.Dial(player,x,y,z));
            }else{
                int[] out=bA==CLOCK?process(mode,id):vend(id);
                if(out==null){player.b(bA==CLOCK?"SCP-914: "+modes[mode%5]+" - нет рецепта":"Вставьте железный слиток");return true;}
                player.as.a(player.as.c,1);
                ul result=new ul(out[1],out[2],out[3]);
                player.as.a(result); if(result.a>0)player.a(result);
                sound(w,x,y,z,bA==CLOCK?"scpb.914use":"random.pop",1F);
            }
            return true;
        }
    }
    static boolean allowed(int slot,int id){return id>=CARD+slot-READER && id<CARD+4;}
    static int[] vend(int id){return id==265?new int[]{265,257,1,0}:null;}
    // Input, output, count, metadata. Only recipes supported by this client.
    static final int[][][] recipes={
        { // Rough
            {191,204,1,0},
            {8608,15,2,0},
            {8642,15,3,0},
            {230,5,2,0},
            {8606,289,3,0},
            {4,318,1,0},
            {340,295,1,0},
            {42,15,1,0},
            {339,289,2,0},
            {358,296,3,0},
            {271,295,3,0},
            {268,295,2,0},
            {270,295,3,0},
            {269,295,1,0},
            {290,295,2,0},
            {275,4,1,0},
            {272,4,1,0},
            {274,4,1,0},
            {273,4,1,0},
            {291,4,1,0},
            {286,265,1,0},
            {283,265,1,0},
            {285,265,1,0},
            {284,265,1,0},
            {294,265,1,0},
            {279,263,2,0},
            {276,263,2,0},
            {278,263,2,0},
            {277,263,2,0},
            {293,263,2,0},
            {258,1,3,0},
            {267,1,2,0},
            {257,1,3,0},
            {256,1,1,0},
            {292,1,2,0},
            {264,263,1,0},
            {49,4,2,0},
            {87,24,2,0},
            {348,289,2,0},
            {261,280,1,0},
            {262,318,1,0},
            {98,1,1,0},
            {355,35,1,0},
            {89,348,2,0},
        },
        { // Coarse
            {8609,8600,1,0},
            {8608,265,2,0},
            {8642,265,3,0},
            {230,17,1,0},
            {8606,296,2,0},
            {8661,339,3,0},
            {213,8662,5,0},
            {24,12,1,0},
            {4,13,1,0},
            {13,318,1,0},
            {42,265,1,0},
            {266,14,1,0},
            {340,339,1,0},
            {339,338,1,0},
            {41,266,1,0},
            {80,332,1,0},
            {265,15,1,0},
            {264,56,1,0},
            {57,264,1,0},
            {47,340,1,0},
            {2,31,1,0},
            {258,265,3,0},
            {267,265,2,0},
            {257,265,3,0},
            {256,265,1,0},
            {292,265,2,0},
            {275,4,3,0},
            {272,4,2,0},
            {274,4,3,0},
            {273,4,1,0},
            {291,4,2,0},
            {286,266,3,0},
            {283,266,2,0},
            {285,266,3,0},
            {284,266,1,0},
            {294,266,2,0},
            {279,264,3,0},
            {276,264,2,0},
            {278,264,3,0},
            {277,264,1,0},
            {293,264,2,0},
            {356,76,1,0},
            {191,42,1,0},
            {358,339,3,0},
            {271,5,3,0},
            {268,5,2,0},
            {270,5,3,0},
            {269,5,1,0},
            {290,5,2,0},
            {87,49,1,0},
            {348,353,1,0},
            {261,287,2,0},
            {262,318,2,0},
            {355,5,2,0},
            {12,88,1,0},
            {98,4,1,0},
        },
        { // 1_1
            {4,1,1,0},
            {3,2,1,0},
            {8274,8275,1,0},
            {15,265,1,0},
            {76,50,1,0},
            {263,263,1,1},
            {326,79,3,0},
            {351,351,1,0},
        },
        { // Fine
            {8600,8609,1,0},
            {8642,8659,1,0},
            {8545,8532,1,0},
            {204,87,1,0},
            {12,24,1,0},
            {318,259,1,0},
            {8275,8276,1,0},
            {191,265,10,0},
            {347,266,12,0},
            {345,347,1,0},
            {352,351,5,15},
            {262,318,2,0},
            {355,35,2,14},
            {261,287,5,0},
            {324,330,1,0},
            {38,351,4,1},
            {37,351,4,11},
        },
        { // VeryFine
            {8600,8660,1,0},
            {8424,57,1,0},
            {1,206,1,0},
            {298,8620,1,0},
            {307,8625,1,0},
            {296,8606,1,0},
            {42,191,1,0},
            {8275,266,1,0},
            {15,42,1,0},
            {89,348,6,0},
            {266,41,1,0},
            {12,20,3,0},
            {270,257,1,0},
            {288,344,1,0},
            {297,92,1,0},
            {326,327,1,0},
            {339,358,1,0},
            {287,35,1,0},
            {8276,8277,1,0},
        },
    };
    static int[] process(int mode,int input){
        for(int[] row:recipes[mode%5])if(row[0]==input)return row;
        return null;
    }
}
