import java.io.*;
import java.util.*;
import forge.ITextureProvider;

// The values below are tuned for singleplayer Beta, not a Forge 1.4 runtime.
public final class SCPMobs {
    static final int FIRST=8400;
    static final String SHEET="/scpb/SCPItems.png";
    // Registry order is persistent. Append new entries instead of reordering.
    enum Kind {
        STATUE("173",254,2.6f,55,18,.96f),
        SHY("096Docile",254,2.2f,60,10,.88f),
        DOCTOR("049",254,1.9f,36,6,.45f),
        OLD("106",255,1.9f,60,6,.51f),
        REPTILE("682",255,1.5f,160,12,.64f),
        SLIME("999",253,.5f,20,0,.39f),
        EYE("131",253,.56f,20,0,.64f),
        FIRE("457",254,1.9f,20,4,.52f),
        DOG("023",254,.92f,100,0,.65f),
        CHILD("053",254,1.3f,9001,0,.31f),
        HEART("058",255,.9f,100,6,.81f),
        STAIR("087",254,2f,20,200,.3f),
        DRAGON("111",253,.75f,40,0,.45f),
        DARK("280",255,2f,9001,3,.2f),
        PERIPHERAL("372",254,1.3f,40,0,.77f),
        ROBOT("629",253,1.85f,30,0,.35f),
        BELLS("513",254,2.1f,9001,0,.42f),
        BIGFOOT("1000",254,2.3f,50,5,.4f),
        WANDERER("1440",255,1.9f,9001,0,.37f),
        SLEEP("966",254,2.0f,9001,4,.45f),
        PIPE("015",254,1.9f,60,7,.35f), VASE("019n2",255,.2f,20,3,.56f),
        RAT("Rat",254,.42f,10,1,.48f), HUMAN("ClassDGuy",253,1.8f,30,0,.4f),
        CAIN("073",254,1.8f,150,0,.4f), ABLE("076",255,1.9f,150,8,.7f),
        SHADOW("080",254,1.8f,9001,4,.5f), ASH("273",254,1.8f,30,0,.7f),
        EYE472("472",254,1.1f,9001,0,.36f), SPIDER("538",254,.7f,16,3,.5f),
        SHEEP("594Naked",254,1.3f,16,0,.23f), SOLDIER("846",253,.9f,40,0,.42f),
        RANCH("872",253,1.4f,9001,0,.36f), ORGANIC("997",253,1.2f,9001,0,.4f),
        MERC("50AEJ",254,1.8f,90,0,.5f),BUTLER("MrDeeds",253,1.8f,50,0,.45f);
        final String skin;
        final int icon,health,damage;
        final float height,speed;
        Kind(String s,int icon,float h,int hp,int d,float speed){
            skin=s;this.icon=icon;height=h;health=hp;damage=d;this.speed=speed;
        }
        String number(){return this==SHY?"096":skin;}
    }
    static final Kind[] kinds=Kind.values();
    static Kind kind(String number){
        for(Kind k:kinds)if(k.number().equals(number))return k;
        throw new IllegalArgumentException(number);
    }
    static void register(){
        ModLoader.RegisterEntityID(Creature.class,"SCPBetaCreature",ModLoader.getUniqueEntityId());
        for(SCPRooms.Plan type:SCPRooms.plans){
            int id=FIRST+SCPRooms.plans.indexOf(type);
            if(sv.f[id]!=null)throw new IllegalStateException("Occupied SCP document ID "+id);
            ModLoader.AddName(new Document(type,id),"Документ SCP-"+type.code);
        }
    }
    static class Document extends sv implements ITextureProvider {
        final SCPRooms.Plan plan;
        Document(SCPRooms.Plan t,int id){super(id-256);plan=t;d(t.icon);e(1);a("scpDoc"+t.code);}
        public String getTextureFile(){return SHEET;}
        public boolean a(ul stack,sz player,rv world,int x,int y,int z,int side){
            if(world.I)return false;
            if(side==0)y-=plan.blocks.isEmpty()?(int)Math.ceil(plan.spawns.get(0).kind.height):1;
            if(side==1)y++;
            if(side==2)z--; if(side==3)z++; if(side==4)x--; if(side==5)x++;
            if(SCPRooms.place(plan,world,player,x,y,z) && !ModLoader.getMinecraftInstance().c.h())stack.a--;
            return true;
        }
    }
    public static class Creature extends tz {
        Kind type;
        SCPLegacy.Jet jet;
        sz face;int flight,grip,cooldown;
        boolean armed,stay,vermin;int exposure;
        int wool,hunger=7000; boolean angry;
        int rage,ticks,feed,needed,veerTicks;
        PocketMaze.Hunt hunt;
        float veer;
        String owner=""; boolean eyeB;
        public Creature(rv world){this(world,Kind.STATUE);}
        Creature(rv world,Kind t){super(world);eyeB=t==Kind.EYE&&U.nextBoolean();setup(t);bz=t.health;}
        void setup(Kind t){
            type=t;cg=t.speed;ae=t==Kind.ASH||t==Kind.STAIR||t==Kind.FIRE;
            if(t==Kind.OLD)hunt=new PocketMaze.Hunt();
            a(t==Kind.VASE?.2f:t==Kind.SHEEP||t==Kind.STAIR?1f:t==Kind.HEART?.8f:t==Kind.DARK?.9f:t==Kind.REPTILE?1.8f:t.height<1?.52f:.63f,t.height);
            bn="/scpb/"+skin()+".png";
            if(t==Kind.HUMAN)sync217();
            d(o,p,q);
        }
        void sync217(){
            boolean changed=SCPExtras.clockwork!=null&&a(SCPExtras.clockwork);
            a(changed?.6f:.63f,type.height);
            bn=changed?"/scpb/SCPTestificate.png":"/scpb/"+skin()+".png";
            d(o,p,q);
        }
        protected void b(ade effect){
            super.b(effect);
            if(type==Kind.HUMAN&&effect.a()==23)sync217();
        }
        protected void d(ade effect){
            super.d(effect);
            if(type==Kind.HUMAN&&effect.a()==23)sync217();
        }
        String skin(){
            if(type==Kind.EYE&&eyeB)return "131B";
            if(type==Kind.ROBOT&&!armed)return "629UnArmed";
            if(type==Kind.SLEEP)return "966Invis";
            if(type==Kind.BELLS)return "513";
            if(type==Kind.SHEEP&&wool==0)return "594UnSheered";
            if(type!=Kind.SHY)return type.skin;
            return rage<0?"096Cry":rage>0?"096Aggro":"096Docile";
        }
        public void b(xb tag){super.b(tag);tag.a("SCPType",type.ordinal());tag.a("Rage",rage);
            tag.a("SCPArmed",armed);tag.a("SCPWait",stay);tag.a("SCP027",vermin);tag.a("Exposure",exposure);
            if(type==Kind.ROBOT||type==Kind.SOLDIER||type==Kind.BUTLER)tag.a("SCPCompanion",owner);
            if(type==Kind.SHEEP)tag.a("SCPWool",wool);
            if(type==Kind.ASH){tag.a("Hunger",hunger);tag.a("Aggro",angry);}
            if(type==Kind.OLD)hunt.save(tag);
            if(type==Kind.DRAGON)tag.a("DragonOwner",owner);
            if(type==Kind.EYE){tag.a("EyeB",eyeB);tag.a("EyeOwner",owner);tag.a("Gold",feed);tag.a("Needed",needed);}
        }
        public void a(xb tag){
            super.a(tag);
            int n=tag.e("SCPType");rage=tag.e("Rage");
            eyeB=tag.m("EyeB");owner=tag.i("EyeOwner");feed=tag.e("Gold");needed=tag.e("Needed");
            armed=tag.m("SCPArmed");stay=tag.m("SCPWait");vermin=tag.m("SCP027");exposure=tag.e("Exposure");
            if(tag.b("SCPCompanion"))owner=tag.i("SCPCompanion");
            wool=tag.e("SCPWool");hunger=tag.b("Hunger")?tag.e("Hunger"):7000;angry=tag.m("Aggro");
            setup(n>=0 && n<kinds.length?kinds[n]:Kind.STATUE);
            if(type==Kind.DRAGON)owner=tag.i("DragonOwner");
            if(type==Kind.OLD)hunt.load(tag);
        }
        public boolean a(je source,int damage){
            if(SCPLegacy.immune(this,source,damage))return false;
            if(type==Kind.ASH&&source.a() instanceof sz){angry=true;ar=source.a();}
            return type!=Kind.STATUE && type!=Kind.STAIR && type!=Kind.DARK && super.a(source,damage);
        }
        public void a(je cause){
            super.a(cause);
            if(type==Kind.PIPE&&!k.I){
                bn="/scpb/015BossPhaseDead.png";
                k.a("largeexplode",o,p+1,q,0,0,0);
                a(new ul(209,1,0),1f);
            }
            if(type==Kind.ASH&&!k.I)SCPFauna.ashes(this);
        }
        public boolean n(){return (type==Kind.HEART||type==Kind.SPIDER)&&A||super.n();}
        public void a(ade effect){if(type==Kind.SPIDER&&(effect.a()==20||effect.a()==ud.u.H))return;if(type!=Kind.HEART||effect.a()!=ud.u.H)super.a(effect);}
        public int a(float tick){return type==Kind.STAIR?15728880:super.a(tick);}
        public float b(float tick){return type==Kind.STAIR?1f:super.b(tick);}
        protected String j(){return type==Kind.ROBOT?"scpb.mrbrass":type==Kind.SHADOW?"scpb.stairs": type==Kind.HEART||type==Kind.SPIDER?"mob.spider":type==Kind.STAIR||type==Kind.DARK?"scpb.stairs":type==Kind.SHEEP?"mob.sheep":super.j();}
        protected String f_(){return type==Kind.SHEEP?"mob.sheep":super.f_();}
        protected String l(){return type==Kind.SHEEP?"mob.sheep":type==Kind.ASH?"fire.ignite":super.l();}
        protected void c(float fall){if(type!=Kind.SHEEP&&type!=Kind.STAIR)super.c(fall);}
        public void a_(sz p){
            if(k.I||!G()||k.v==0)return;
            if(type==Kind.SHEEP&&wool==0)p.a(new ade(21,k.v==1?30:k.v==2?70:150,1));
            if(type==Kind.ASH&&angry)p.a(je.a(this),k.v*2);
        }
        public boolean b(sz player){
            if(SCPLegacy.click(this,player))return true;
            if(type==Kind.SHEEP)return SCPFauna.shear(this,player);
            if(type==Kind.ASH)return SCPFauna.feed(this,player);
            if(type==Kind.DRAGON)return dragonClick(player);
            if(type!=Kind.EYE)return super.b(player);
            if(k.I)return true;
            if(!owner.isEmpty()){player.b("Хозяин SCP-131: "+owner);return true;}
            ul hand=player.aj();
            if(hand==null || hand.c!=266){player.b("SCP-131 интересуется золотыми слитками.");return true;}
            if(needed==0)needed=1+U.nextInt(3);
            player.as.a(player.as.c,1);
            if(++feed<needed){player.b("Ещё слитков для SCP-131: "+(needed-feed));return true;}
            owner=player.aD;
            ar=null;
            player.b("Вы приручили SCP-131!");
            for(int i=0;i<7;i++)k.a("heart",o+U.nextFloat()-.5,p+.6,q+U.nextFloat()-.5,0,.03,0);
            return true;
        }
        boolean dragonClick(sz player){
            if(k.I)return true;
            ul hand=player.aj();
            if(owner.isEmpty()){
                if(hand==null||hand.c!=260){player.b("Для приручения SCP-111 дайте ему яблоко.");return true;}
                player.as.a(player.as.c,1);
                owner=player.aD;
                ar=null;a((qu)null);stop();
                for(int n=0;n<7;n++)k.a("heart",o+U.nextFloat()-.5,p+.8,q+U.nextFloat()-.5,0,.03,0);
                player.b("Вы приручили SCP-111! Нажмите ПКМ, чтобы сесть.");
            }else if(!owner.equals(player.aD)){
                player.b("Хозяин SCP-111: "+owner);
            }else if(i==player){
                dismount(player);
            }else if(i==null && player.j==null){
                ar=null;a((qu)null);stop();
                player.g(this);
                player.b("SCP-111: движение WASD, прыжок - пробел, слезть - Shift.");
            }
            return true;
        }
        public double h(){return type==Kind.DRAGON?.25:super.h();}
        void dismount(sz player){
            player.g((kj)null);
            player.M=0;
            stop();
            for(int dy:new int[]{0,1,-1})for(int[] step:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
                int xx=(int)Math.floor(o)+step[0],yy=(int)Math.floor(y.b)+dy,zz=(int)Math.floor(q)+step[1];
                if(PocketMaze.safe(k,xx,yy,zz)&&k.a(xx,yy-1,zz)!=217){
                    PocketMaze.move(player,xx,yy,zz);return;
                }
            }
        }
        void ride(sz rider){
            if(!rider.G()||!owner.equals(rider.aD)){dismount(rider);return;}
            lp input=rider instanceof qs?((qs)rider).a:null;
            if(input!=null&&input.e){dismount(rider);return;}
            // Avoid Beta feeding the mount's turn back into the rider's camera.
            w=u=rider.u;x=v=0;cd=0;
            cb=(input==null?rider.cb:input.a)*.75F;
            cc=input==null?rider.cc:input.b;
            if(cc<0)cc*=.6F;
            ce=(input==null?rider.ce:input.d)||A();
            if(z&&!ce&&(cc!=0||cb!=0)){
                double yaw=Math.toRadians(u),len=Math.hypot(cc,cb);
                double dx=(cb*Math.cos(yaw)-cc*Math.sin(yaw))*.65/len;
                double dz=(cc*Math.cos(yaw)+cb*Math.sin(yaw))*.65/len;
                double xx=o+dx,yy=y.b,zz=q+dz;
                ce=!k.a(this,rp.b(xx-.24,yy+.05,zz-.24,xx+.24,yy+.9,zz+.24)).isEmpty()
                    &&k.a(this,rp.b(xx-.26,yy+1.01,zz-.26,xx+.26,yy+2.8,zz+.26)).isEmpty()
                    &&k.a(this,rp.b(o-.26,yy+1.01,q-.26,o+.26,yy+2.8,q+.26)).isEmpty();
            }
        }
        protected float t_(){
            return super.t_()*(type==Kind.DRAGON && i instanceof sz?2.25F:1F);
        }
        Creature nearby(Kind wanted){
            Creature result=null;
            float best=16;
            for(Object obj:k.a(Creature.class,y.b(16,16,16))){
                Creature c=(Creature)obj;
                if(c.type==wanted && c.G() && d(c)<best && c.i(this)){
                    result=c;best=d(c);
                }
            }
            return result;
        }
        protected boolean c_(){return false;}
        boolean seen(sz player,double threshold){
            if(player==null||!player.i(this))return false;
            ax gaze=player.h(1F);
            double dx=o-player.o,dy=y.b+J*.78-player.p-player.B(),dz=q-player.q;
            return gaze.a*dx+gaze.b*dy+gaze.c*dz>threshold*Math.sqrt(dx*dx+dy*dy+dz*dz);
        }
        protected kj i(){
            if(type==Kind.HEART||type==Kind.STAIR||type==Kind.DARK){
                sz target=k.a(this,16D);
                return target!=null&&k.v>0&&!target.aW.a&&i(target)?target:null;
            }
            if(type==Kind.ASH&&angry)return k.a(this,16D);
            if(type==Kind.SHEEP){
                sz p=k.a(this,10D);
                return p!=null&&p.aj()!=null&&p.aj().c==296?p:null;
            }
            if((type==Kind.EYE||type==Kind.DRAGON) && !owner.isEmpty())return k.a(owner);
            if(type==Kind.SHY && rage<=0)return null;
            if(type.damage==0 && type!=Kind.EYE && type!=Kind.SLIME)return null;
            sz player=k.a(this,24D);
            return player!=null && i(player)?player:null;
        }
        protected void o_(){
            ticks++;
            if(SCPLegacy.tick(this))return;
            if(type==Kind.HEART&&SCPThreats.heart(this,k.a(this,16D)))return;
            if(type==Kind.STAIR)SCPThreats.stairs(this,k.a(this,16D));
            if(type==Kind.DARK&&SCPThreats.shadow(this,k.a(this,16D)))return;
            if(type==Kind.SHEEP){
                if(wool>0&&--wool==0){bn="/scpb/"+skin()+".png";k.a(this,"mob.chickenplop",1,1);}
                if(ar instanceof sz&&(((sz)ar).aj()==null||((sz)ar).aj().c!=296)){ar=null;a((qu)null);}
            }
            if(type==Kind.ASH)SCPFauna.ashTick(this);
            if(type==Kind.DRAGON&&(ticks==1||ticks==201)&&!k.I)
                SCPRooms.repairPen(k,(int)Math.floor(o),(int)Math.floor(y.b),(int)Math.floor(q));
            if(type==Kind.DRAGON && !owner.isEmpty()){
                if(i instanceof sz){ride((sz)i);return;}
                sz master=k.a(owner);
                if(master==null||!master.G()||d(master)<3){ar=null;stop();return;}
                if(d(master)>12 && PocketMaze.follow(this,master)){ar=null;stop();return;}
            }
            if(type==Kind.SHY){
                ShyGuy.tick(this,k.a(this,rage==0?64D:256D));
                bn="/scpb/"+skin()+".png";
                return;
            }
            sz player=k.a(this,32D);
            if(type==Kind.STATUE && (seen(player,.64)||nearby(Kind.EYE)!=null)){stop();return;}
            if(type==Kind.EYE){
                Creature statue=nearby(Kind.STATUE);
                if(statue!=null){stop();a(statue,180,90);return;}
                if(!owner.isEmpty()){
                    player=k.a(owner);
                    if(player==null){ar=null;stop();return;}
                    if(d(player)>12 && PocketMaze.follow(this,player)){ar=null;stop();return;}
                }
            }
            if(type==Kind.OLD && hunt.tick(this,player))return;
            if(type==Kind.STATUE && player!=null && ticks%30==0)k.a(this,"scpb.173sound",.65F,1F);
            if(type==Kind.REPTILE && ticks%200==0)k.a(this,"scpb.roar",.6F,1F);
            if(type==Kind.OLD && ticks%380==0)k.a(this,"scpb.oldman",.5F,1F);
            if(type==Kind.REPTILE && ticks%40==0 && bz<type.health)bz++;
            if(type==Kind.FIRE)X=0;
            if((type==Kind.EYE||type==Kind.SLIME)&&player!=null&&d(player)<2.1f){
                if(type==Kind.SLIME && (!player.a(ud.l)||player.b(ud.l).b()<80)){
                    player.a(new ade(ud.l.H,180,0));
                    k.a("heart",o,p+.65,q,0,.03,0);
                }
                a(player,30,30);
                stop();return;
            }
            super.o_();
        }
        void stop(){cb=cc=cd=0;ce=false;r=t=0;}
        protected void a(kj target,float distance){
            if(type==Kind.HEART||type==Kind.OLD || type==Kind.SLIME || type==Kind.EYE)return;
            if(type==Kind.VASE&&k.v>0&&z&&distance>2&&distance<6&&U.nextInt(10)==0){
                double dx=target.o-o,dz=target.q-q,len=Math.max(.01,Math.sqrt(dx*dx+dz*dz));
                r=dx*.4/len+r*.2;t=dz*.4/len+t*.2;s=.4;return;
            }
            if(type.damage==0||k.v==0||bF>0||distance>(type==Kind.REPTILE?2.8f:1.9f))return;
            if(type==Kind.SHY && rage<=0)return;
            bF=24;
            if(type==Kind.DOCTOR && target instanceof sz){
                sz victim=(sz)target;
                if(!victim.a(ud.u))victim.b("SCP-049: вы заражены чумой!");
                SCPEffects.apply(victim,25,240,0);
                victim.a(je.a(this),1);
                return;
            }
            if(target.a(je.a(this),type==Kind.SPIDER?k.v*2:type==Kind.DARK?k.v+1:type.damage) && type==Kind.FIRE)target.X=160;
        }
    }

    static class Model extends fo {
        final rx human=new rx();
        final kd spider=new kd();
        final Map<String,List<Part>> shapes=new HashMap<String,List<Part>>();
        Model(){this(false);}
        Model(boolean infectedOnly){
            if(infectedOnly){
                for(String name:new String[]{"Cow","Pig","Spider","Zombie","Creeper"})load("217"+name);
                return;
            }
            load("217Testificate");
            for(Kind kind:kinds)load(kind.skin);
            load("594UnSheered");load("096Cry");load("096Aggro");
        }
        float baseAngle(float degrees){return (float)Math.toRadians(degrees);}
        void load(String skin){
            if(SCPMobs.class.getResource("/scpb/"+skin+".model")==null)return;
            List<Part> parts=new ArrayList<Part>();
            try(BufferedReader in=new BufferedReader(new InputStreamReader(
                    SCPMobs.class.getResourceAsStream("/scpb/"+skin+".model"),"UTF-8"))){
                String line;
                while((line=in.readLine())!=null)parts.add(new Part(this,line.split(" ")));
            }catch(IOException ex){throw new IllegalStateException(skin,ex);}
            shapes.put(skin,parts);
        }
        public void a(kj mob,float walk,float weight,float time,float yaw,float pitch,float scale){
            wd living=(wd)mob;
            if(SCPExtras.clockwork!=null && living.a(SCPExtras.clockwork)){
                String kind=SCPExtras.skin(living);
                List<Part> parts=shapes.get("217"+kind);
                if(parts!=null){
                    for(Part part:parts){
                        part.clockwork(kind,walk,weight,yaw,pitch);
                        part.box.a(scale);
                    }
                    return;
                }
            }
            Creature c=(Creature)mob;
            float swing=c.type==Kind.STATUE?0:(float)Math.cos(walk*.6662f)*weight;
            if(c.type==Kind.SPIDER){spider.a(mob,walk,weight,time,yaw,pitch,scale);return;}
            String shape=shapes.containsKey(c.skin())?c.skin():c.type.skin;
            if(!shapes.containsKey(shape)){human.a(mob,walk,weight,time,yaw,pitch,scale);return;}
            for(Part part:shapes.get(shape)){
                if(c.type==Kind.VASE){
                    if(part.name.equals("head"))part.look(yaw,pitch);
                    else if(part.name.endsWith("1")||part.name.endsWith("2")){
                        part.box.f=(part.name.endsWith("1")?1.4f:-1.4f)*swing;
                        part.box.g=part.name.startsWith("back")?-.2f:0;
                    }
                }
                else if(c.type==Kind.REPTILE)part.reptile(swing,walk,weight,time,yaw,pitch);
                else if(c.type==Kind.HEART){
                    float spread=c.flight>0||c.face!=null?.47f:0;
                    part.box.f=part.angle+(part.name.startsWith("leg")?Math.signum(part.baseX)*(.45f*swing+spread):
                        part.name.startsWith("tentacle")?.21f*(float)Math.sin(time*.5)-spread:0);
                }
                else if(c.type==Kind.SHEEP){
                    if(part.name.startsWith("leg"))part.box.f=part.angle+(part.name.equals("leg1")||part.name.equals("leg4")?1:-1)*1.4f*swing;
                    if(part.name.equals("head")||part.name.startsWith("horn")){
                        part.box.g=baseAngle(yaw);part.box.f=baseAngle(pitch);
                    }
                }
                else part.box.f=part.angle+part.motion*swing;
                part.box.a(scale);
            }
        }
    }
    static class Part {
        final yn box;
        final float angle,motion,baseX,baseYaw;
        final String name;
        Part(fo owner,String[] row){
            float[] v=new float[row.length];
            for(int i=1;i<row.length;i++)v[i]=Float.parseFloat(row[i]);
            box=new yn(owner,(int)v[3],(int)v[4]);
            box.a((int)v[1],(int)v[2]);
            box.a(v[5],v[6],v[7],(int)v[8],(int)v[9],(int)v[10],v[11]);
            box.a(v[12],v[13],v[14]);
            angle=box.f=v[15];box.g=v[16];box.h=v[17];
            baseX=box.c;baseYaw=box.g;name=row[0].toLowerCase(Locale.ROOT);
            motion=name.equals("rightleg")||name.equals("leftarm")?.8f:
                name.equals("leftleg")||name.equals("rightarm")?-.8f:0;
        }
        void look(float yaw,float pitch){
            box.g=(float)Math.toRadians(yaw);
            box.f=(float)Math.toRadians(pitch);
        }
        static final float[] phase={0,3.1415927f,1.5707964f,4.712389f};
        void clockwork(String kind,float walk,float weight,float yaw,float pitch){
            float step=walk*.6662f,swing=1.4f*(float)Math.cos(step)*weight;
            if(name.startsWith("head")||name.startsWith("nose")||name.startsWith("cw")||
               kind.equals("Cow")&&(name.startsWith("horn")||name.startsWith("thing"))){
                look(yaw,pitch);
            }else if(kind.equals("Spider")&&name.startsWith("leg")){
                int index=name.charAt(3)-'1',pair=index/2;
                float side=(index&1)==0?1:-1;
                float spread=pair==0||pair==3?.7853982f:.7853982f*.74f;
                box.g=side*((pair<2?spreadBase(pair):-spreadBase(3-pair))-.4f*(float)Math.cos(step*2+phase[pair])*weight);
                box.h=side*(-spread+.4f*Math.abs((float)Math.sin(step+phase[pair]))*weight);
            }else if(name.startsWith("leg")){
                box.f=name.equals("leg2")||name.equals("leg3")?-swing:swing;
            }else if(name.equals("pegleg"))box.f=kind.equals("Cow")?-swing:swing;
            else if(name.equals("rightleg"))box.f=swing;
            else if(name.equals("leftleg"))box.f=-swing;
        }
        float spreadBase(int pair){return pair==0?.7853982f:.3926991f;}
        void reptile(float swing,float walk,float weight,float time,float yaw,float pitch){
            if(name.startsWith("leg")||name.startsWith("finger")||name.startsWith("knee")){
                box.f=angle+((baseX<0)==(box.e>0)?1:-1)*.71f*swing;
            }else if(name.equals("head")||name.equals("jaw")||name.equals("mouth")){
                box.g=baseYaw+Math.max(-.36f,Math.min(.36f,yaw*.012f));
                box.f=angle+Math.max(-.25f,Math.min(.25f,pitch*.012f))+.045f*Math.abs(swing);
            }else if(name.contains("tail")||name.equals("endspike")){
                float segment=name.equals("tail")||name.equals("tailspike")?0:name.equals("tailpiece")||name.equals("backtailspike")?1:2;
                float bend=.07f*(float)Math.sin(time*.10f-segment*.4f)+.21f*weight*(float)Math.sin(walk*.6662f-segment*.38f);
                box.g=baseYaw+bend;
                box.c=baseX+(name.contains("spike")?-12:segment*6)*bend;
            }
        }
    }
}
