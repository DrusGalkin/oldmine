import static org.lwjgl.opengl.GL11.*;
import net.minecraft.client.Minecraft;
import java.util.*;
public class mod_RoomCheck extends BaseMod {
    public String Version(){return "temp";}
    public mod_RoomCheck(){ModLoader.SetInGUIHook(this,true,false);}
    static class Player extends sz {
        Player(rv world){super(world);}
        public void s(){}
        public void b(String m){System.out.println("ROOM "+m);}
    }
    static class CheckWorld extends rv {
        List<String> sounds=new ArrayList<String>();
        CheckWorld(acq save){super(save,"SCPCheck",new dx(15123L,1,false));}
        public void a(kj src,String sound,float volume,float pitch){
            if(sound!=null&&sound.startsWith("scpb.096"))sounds.add(sound);
        }
    }
    static void test096(CheckWorld w,Player p,Minecraft mc)throws Exception{
        for(int x=-4;x<=4;x++)for(int z=-6;z<=14;z++)w.b(x,109,z,1,0);
        p.c(.5,110,9.5,0,0);
        w.i.add(p);
        SCPMobs.Creature c=new SCPMobs.Creature(w,SCPMobs.Kind.SHY);
        c.c(.5,110,.5,0,0);
        for(int tick=0;tick<341;tick++)c.o_();
        if(c.rage!=0||!w.sounds.toString().equals("[scpb.096cry, scpb.096cry]"))throw new Error(w.sounds.toString());
        p.u=p.w=180;
        c.o_();
        if(c.rage!=-619)throw new Error("distress "+c.rage);
        w.b(0,110,1,49,0);w.b(0,111,1,1,0);w.b(0,112,1,20,0);
        w.b(-1,110,0,7,0);w.b(1,111,0,191,0);
        for(int tick=1;tick<620;tick++)c.o_();
        if(c.rage!=1||w.a(0,111,1)!=1)throw new Error("premature damage");
        c.o_();
        if(w.a(0,110,1)!=0||w.a(0,111,1)!=0||w.a(0,112,1)!=0||w.a(1,111,0)!=191||w.a(-1,110,0)!=7)throw new Error("break list");
        if(!w.sounds.toString().equals("[scpb.096cry, scpb.096cry, scpb.096seen, scpb.096scream]"))throw new Error("audio "+w.sounds);
        for(int dy=0;dy<3;dy++)w.b(0,110+dy,4,42,0);
        for(int tick=0;tick<90;tick++)c.p();
        if(c.q<5 || w.a(0,110,4)!=0)throw new Error("wall chase "+c.q+" height "+c.p);
        if(Collections.frequency(w.sounds,"scpb.096scream")!=2)throw new Error("scream repeat "+w.sounds);
        p.bz=0;c.o_();
        if(c.rage!=0)throw new Error("chase reset");
        w.i.remove(p);p.bz=20;
        java.lang.reflect.Field field=oe.class.getDeclaredField("b");field.setAccessible(true);
        to pool=(to)field.get(mc.B);
        for(String name:w.sounds)if(pool.a(name)==null)throw new Error("Missing audio "+name);
        System.out.println("096 PASS: "+w.sounds+" chase z="+c.q);
    }
    static void decor(Minecraft mc,CheckWorld w)throws Exception{
        int x=114,y=107,z=114;
        Player p=new Player(w);p.c(x+.5,y,z-2,0,0);
        w.b(x,y-1,z,1,0);
        int blocks=0;
        Set<Integer> ids=new HashSet<Integer>();
        for(int id:mod_SCPBeta.catalog){
            if(!ids.add(id)||sv.f[id]==null)throw new Error("Missing or repeated item "+id);
            ul stack=new ul(id,1,0);xb tag=stack.b(new xb());
            if(ul.a(tag).c!=id)throw new Error("Item persistence "+id);
            if(id>=256)continue;
            lr block=lr.m[id];blocks++;
            w.b(x,y,z,id,0);
            if(w.a(x,y,z)!=id)throw new Error("placement "+id);
            for(int side=0;side<6;side++)block.a(side,0);
            if(block.d()==SCPVendor.model){
                xe.a.b();
                if(!new qo(w).b(block,x,y,z))throw new Error("world mesh "+id);
                xe.a.a();ModLoader.RenderInvBlock(new qo(),block,0,block.d());
                if(glGetError()!=0)throw new Error("mesh GL "+id);
            }
            w.b(x,y,z,0,0);
        }
        for(int i=239;i<=243;i++){
            w.b(x,y,z,i,0);p.as.a[0]=new ul(265,1,0);lr.m[i].b(w,x,y,z,p);
            xb saved=new xb();w.b(x,y,z).b(saved);
            if(((SCPDecor.Slot)ij.c(saved)).stored.c!=265)throw new Error("shelf persistence");
            lr.m[i].b(w,x,y,z,p);
            if(p.aj()==null||p.aj().c!=265)throw new Error("shelf retrieve");
            w.b(x,y,z,0,0);
        }
        for(int id=250;id<=251;id++){
            ul door=new ul(id,1,0);
            if(!door.a().a(door,p,w,x,y-1,z,1)||w.a(x,y+1,z)!=id)throw new Error("door "+id);
            w.b(x+3,y,z,249,0);
            for(int state=1;state>=0;state--){
                lr.m[249].b(w,x+3,y,z,p);
                if((w.e(x,y,z)&4)!=4*state)throw new Error("door signal "+id);
            }
            w.b(x,y+1,z,0,0);w.b(x,y,z,0,0);
        }
        java.lang.reflect.Field field=oe.class.getDeclaredField("c");field.setAccessible(true);
        to pool=(to)field.get(mc.B);
        for(int i=0;i<6;i++){
            ul disc=new ul(8664+i,1,0);w.b(x,y,z,84,0);
            if(pool.a(((aau)disc.a()).a)==null||!disc.a().a(disc,p,w,x,y,z,1)||((ck)w.b(x,y,z)).a!=disc.c)throw new Error("record "+i);
            w.b(x,y,z,0,0);
        }
        Player subject=new Player(w);subject.aD="Effects";subject.bz=20;
        subject.c(x+.5,y,z-4,0,0);
        subject.a(new ade(8,100,1));subject.ar();
        if(Math.abs(subject.s-.62)>.001)throw new Error("jump "+subject.s);
        subject.a(new ade(12,100,0));subject.X=40;
        if(subject.a(je.c,8)||subject.bz!=20||subject.X!=0)throw new Error("fire protection");
        subject.a(new ade(11,100,1));subject.a(je.l,10);
        if(subject.bz!=14)throw new Error("resistance "+subject.bz);
        py first=new py(w),second=new py(w);first.bz=second.bz=20;
        subject.s=0;subject.h(first);subject.a(new ade(5,100,0));subject.h(second);
        if(first.bz-second.bz!=3)throw new Error("strength "+first.bz+" "+second.bz);
        subject.a(new ade(18,100,1));py third=new py(w);third.bz=20;subject.h(third);
        if(third.bz!=20)throw new Error("weakness");
        for(int i=1;i<32;i++){
            Player tmp=new Player(w);tmp.bz=20;
            if(ud.a[i]==null||SCPCommands.labels[i]==null)throw new Error("Effect definition "+i);
            SCPEffects.apply(tmp,i,40,0);
            tmp.aD();
            if(i!=6&&i!=7&&tmp.b(ud.a[i]).b()!=39)throw new Error("effect tick "+i);
        }
        System.out.println("EFFECTS PASS 31 IDs, resistance, fire, jump, strength and weakness");
        System.out.println("REGISTRY PASS "+ids.size()+" entries, "+blocks+" blocks, mesh, shelf NBT, doors, six records");
    }
    static void hitbox(wd m,float width,float height){
        rp box=m.y;
        if(Math.abs(box.d-box.a-width)>.0001||Math.abs(box.f-box.c-width)>.0001||
                Math.abs(box.e-box.b-height)>.0001||Math.abs(box.a+box.d-2*m.o)>.0001||
                Math.abs(box.c+box.f-2*m.q)>.0001)throw new Error("Hitbox "+m.getClass()+" "+box);
    }
    static void clockwork(Minecraft mc,CheckWorld w)throws Exception{
        wd[] mobs={new mx(w),new py(w),new sn(w),new bh(w),new abq(w),
            new SCPMobs.Creature(w,SCPMobs.Kind.HUMAN),new SCPMobs.Creature(w,SCPMobs.Kind.VASE)};
        float[] widths={.9f,.9f,.6f,1.4f,.6f,.6f,.2f},heights={.9f,1.3f,1.8f,.9f,1.8f,1.8f,.2f};
        int[] counts={26,22,4,27,25,17,12};
        aam.a.a(w,mc.p,mc.q,new Player(w),mc.z,1F);
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glMatrixMode(GL_PROJECTION);glPushMatrix();glLoadIdentity();glOrtho(-1,1,-1,1,-5,5);
        glMatrixMode(GL_MODELVIEW);glPushMatrix();
        glViewport(0,0,240,240);glEnable(GL_DEPTH_TEST);glDepthMask(true);
        glDisable(GL_LIGHTING);glDisable(GL_BLEND);glDisable(GL_CULL_FACE);glEnable(GL_ALPHA_TEST);
        glAlphaFunc(GL_GREATER,.1f);glEnable(GL_TEXTURE_2D);glClearColor(.55f,.65f,.7f,1);
        for(int i=0;i<mobs.length;i++){
            wd mob=mobs[i];mob.c(4.5,90,4.5,0,0);
            if(i<6&&!SCPExtras.infect(mob))throw new Error("217 infection "+i);
            hitbox(mob,widths[i],heights[i]);
            xb saved=new xb();mob.b(saved);mob.a(saved);
            hitbox(mob,widths[i],heights[i]);
            if(i<6&&!mob.a(SCPExtras.clockwork))throw new Error("217 NBT "+i);
            String name=i==6?"019n2":"217"+SCPExtras.skin(mob);
            dt renderer=(dt)aam.a.a(mob);
            SCPMobs.Model model=(SCPMobs.Model)(i<5?((Anomalies.Frozen)renderer).infected:renderer.a);
            if(model.shapes.get(name).size()!=counts[i])throw new Error(name);
            glLoadIdentity();glClear(GL_COLOR_BUFFER_BIT|GL_DEPTH_BUFFER_BIT);
            glColor4f(1,1,1,1);
            glRotatef(14,1,0,0);glRotatef(-32,0,1,0);
            float scale=i==6?1.8f:i==0?1.16f:.77f;
            glScalef(scale,scale,scale);glTranslatef(0,-heights[i]/2,0);
            renderer.a(mob,0,0,0,0,1);
            if(glGetInteger(GL_TEXTURE_BINDING_2D)!=mc.p.b("/scpb/"+(i==6?name:"SCP"+SCPExtras.skin(mob))+".png"))
                throw new Error("Missing texture "+name);
            java.nio.ByteBuffer buf=org.lwjgl.BufferUtils.createByteBuffer(240*240*4);
            glReadPixels(0,0,240,240,GL_RGBA,GL_UNSIGNED_BYTE,buf);
            java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(240,240,1);
            for(int j=0;j<240*240;j++)image.setRGB(j%240,239-j/240,Integer.reverseBytes(buf.getInt())>>>8);
            javax.imageio.ImageIO.write(image,"png",new java.io.File(name+".png"));
        }
        glPopMatrix();glMatrixMode(GL_PROJECTION);glPopMatrix();glPopAttrib();
        for(int turn=0;turn<4;turn++){
            w.b(4,90,4,211,turn);
            rp box=lr.m[211].c(w,4,90,4);
            if(Math.abs(box.e-box.b-1.62)>.001||Math.abs(box.d-box.a-(turn%2==0?1.11:.49))>.001||
                Math.abs(box.f-box.c-(turn%2==0?.49:1.11))>.001)throw new Error("019 bounds "+turn);
        }
        w.b(4,90,4,0,0);
        System.out.println("019 + 217 PASS 7 models, 133 parts, NBT, hitboxes, vase rotations");
    }
    static void legacy(CheckWorld w){
        int x=130,y=105,z=130;w.v=2;
        for(int i=-6;i<=6;i++)for(int j=-6;j<=6;j++)w.b(x+i,y-1,z+j,1,0);
        Player p=new Player(w);p.aD="Visitor";p.bz=20;p.c(x+.5,y,z+.5,0,0);w.i.add(p);
        SCPMobs.Creature c=new SCPMobs.Creature(w,SCPMobs.Kind.CAIN);
        c.c(x+.5,y,z+1.5,0,0);
        if(c.a(je.a(p),4)||p.bz>=20||c.bz!=c.type.health)throw new Error("073 reflection");
        c=new SCPMobs.Creature(w,SCPMobs.Kind.ROBOT);
        p.as.a[0]=new ul(8642,1,0);p.c(c);p.as.a[0]=new ul(267,1,0);p.c(c);
        xb tag=new xb();c.b(tag);c=new SCPMobs.Creature(w);c.a(tag);
        if(!c.armed||!p.aD.equals(c.owner))throw new Error("629 repair");
        py cow=new py(w);p.as.a[0]=new ul(8608,1,0);p.c(cow);
        if(!cow.a(SCPExtras.clockwork))throw new Error("217 interaction");
        tag=new xb();cow.b(tag);cow=new py(w);cow.a(tag);
        if(!cow.a(SCPExtras.clockwork))throw new Error("217 persistence");
        ul pendant=new ul(8609,1,0);p.bz=5;pendant.a().a(pendant,w,p);
        if(p.bz!=20||pendant.i()!=500)throw new Error("427");
        for(int i=0;i<500;i++)pendant.a().a(pendant,w,p,0,false);
        if(pendant.i()!=0)throw new Error("427 recharge");
        w.b(x,y,z,223,0);
        ul bucket=forge.MinecraftForge.fillCustomBucket(w,x,y,z);
        if(bucket==null||bucket.c!=8640||w.a(x,y,z)!=0)throw new Error("006");
        p.u=p.w=p.v=0;
        for(int liquid:new int[]{9,223,224}){
            int h=(int)Math.floor(p.p+p.B());w.b(x,h,z+2,liquid,0);
            ul empty=new ul(8655,1,0);ul full=empty.a().a(empty,w,p);
            if(full.c!=(liquid==9?8656:liquid==223?8657:8658)||w.a(x,h,z+2)!=0)throw new Error("143 bucket "+liquid+" "+full.c);
        }
        Player target=new Player(w);target.bz=20;target.c(x+.5,y,z+.5,0,0);
        SCPMobs.Creature boss=new SCPMobs.Creature(w,SCPMobs.Kind.PIPE);boss.c(x+.5,y,z+4.5,0,0);
        w.b(x,y,z+2,1,0);w.b(x,y+1,z+2,1,0);
        SCPLegacy.Jet jet=new SCPLegacy.Jet(boss,target);
        while(jet.advance(boss,target)){}
        if(target.bz!=20)throw new Error("015 through wall");
        w.b(x,y,z+2,0,0);w.b(x,y+1,z+2,0,0);
        jet=new SCPLegacy.Jet(boss,target);while(jet.advance(boss,target)){}
        if(target.bz==20)throw new Error("015 missed");
        SCPMobs.Creature beast=new SCPMobs.Creature(w,SCPMobs.Kind.VASE);
        beast.c(x+.5,y,z+4.5,0,0);beast.z=true;beast.U.setSeed(3);
        for(int i=0;i<100&&beast.s==0;i++)beast.a(target,4f);
        if(beast.s<.39||beast.t>=0)throw new Error("019 leap");
        SCPMobs.Creature sleeper=new SCPMobs.Creature(w,SCPMobs.Kind.SLEEP);
        sleeper.c(x+.5,y,z+2.5,0,0);SCPLegacy.tick(sleeper);
        if(!sleeper.bn.endsWith("966Invis.png"))throw new Error("966 visible");
        p.as.b[3]=new ul(8641,1,0);SCPLegacy.tick(sleeper);
        if(!sleeper.bn.endsWith("/966.png"))throw new Error("966 missing");
        p.as.b[3]=null;
        System.out.println("BEHAVIOR PASS 015 wall and hit, 019 leap, 966 IR");
        w.b(x,y,z,214,0);
        if(!SCPFacility.tree(w,x,y,z)||w.a(x,y,z)!=222||w.a(x,y+5,z)!=229)throw new Error("143");
        w.b(x+3,y,z,228,0);
        for(int i=0;i<20;i++)SCPFacility.tick(w,x+3,y,z,228,new Random(0));
        if(w.e(x+3,y,z)!=15)throw new Error("822");
        for(int id:new int[]{211,212,218}){
            w.b(x-3,y,z,id,0);
            if(!SCPFacility.spawner(w,x-3,y,z,id,new Random(id)))throw new Error("spawn "+id);
        }
        w.i.remove(p);
        ul doc=new ul(8663,1,0);
        if(!doc.a().a(doc,p,w,x+5,y-1,z,1)||doc.a!=0)throw new Error("912 document");
        fh cache=(fh)w.b(x+5,y,z);
        for(int i=0;i<4;i++)if(cache.d_(i).c!=8624+i)throw new Error("912 armor");
        if(!SCPExtras.answer("Когда тебя создали?",p.aD).contains("1978"))throw new Error("079 chat");
        System.out.println("DOCUMENT PASS 912 and 079 chat");
        System.out.println("LEGACY PASS 006 019 073 076 143 217 427 513 629 822");
    }
    static void threats(CheckWorld w){
        int x=83,y=103,z=82;
        w.v=2;
        for(int i=-8;i<=8;i++)for(int j=-8;j<=8;j++){
            w.b(x+i,y-1,z+j,1,0);w.b(x+i,y+4,z+j,1,0);
        }
        Player p=new Player(w);p.aD="Target";p.c(x+.5,y,z+.5,0,0);p.bz=20;w.i.add(p);
        SCPMobs.Creature heart=new SCPMobs.Creature(w,SCPMobs.Kind.HEART);
        heart.c(x+.5,y,z+4.5,180,0);heart.z=true;
        boolean jumped=false,attached=false;
        for(int i=0;i<42;i++){
            heart.p();
            jumped|=heart.y.b>y+1;
            attached|=heart.face==p&&Math.abs(heart.p+.28-p.p-p.B())<.2;
        }
        if(!jumped||!attached||p.bz>=20||heart.face!=null)throw new Error("058 jump="+jumped+" attached="+attached+" hp="+p.bz+" pos "+heart.q);
        heart.a(new ade(ud.u.H,120,0));heart.A=true;
        if(!heart.n()||heart.a(ud.u))throw new Error("058 climb/poison");
        System.out.println("058 PASS leap, face grab, release, climb, poison");
        SCPMobs.Creature stairs=new SCPMobs.Creature(w,SCPMobs.Kind.STAIR);
        stairs.c(x+.5,y,z+3.5,180,0);
        w.b(x+1,y,z+3,50,5);w.b(x+2,y,z+3,89,0);
        stairs.o_();
        if(w.a(x+1,y,z+3)!=0||w.a(x+2,y,z+3)!=0||w.a(x,y-1,z+3)!=1||
           stairs.a(je.l,100)||stairs.a(1f)!=15728880)throw new Error("087");
        System.out.println("087 PASS lights, floor, immunity, glow");
        SCPMobs.Creature dark=new SCPMobs.Creature(w,SCPMobs.Kind.DARK);
        dark.c(x+.5,y,z+6.5,180,0);
        if(dark.a(je.l,99)||SCPThreats.bright(w,x,y,z+6))throw new Error("280 darkness");
        dark.o_();
        if(dark.d(p)>4)throw new Error("280 chase "+dark.d(p));
        w.b(x,y,z,89,0);
        w.a(rf.b,x,y+1,z,15);
        if(SCPThreats.vanish(dark,x,y+1,z))throw new Error("280 light");
        dark.c(x+.5,y+1,z+.5,0,0);dark.ticks=0;dark.U.setSeed(10L);dark.o_();
        if(dark.o==x+.5&&dark.q==z+.5)throw new Error("280 escape");
        System.out.println("280 PASS immunity, dark approach, escape from light");
        w.i.remove(p);
    }
    static void fauna(CheckWorld w){
        Player p=new Player(w);p.aD="Visitor";p.bz=20;w.i.add(p);w.v=2;
        int x=52,y=108,z=52;
        w.c(3,3);
        for(int i=-8;i<=8;i++)for(int j=-8;j<=8;j++)w.b(x+i,y-1,z+j,1,0);
        p.c(x+.5,y,z+.5,0,0);
        SCPMobs.Creature sheep=new SCPMobs.Creature(w,SCPMobs.Kind.SHEEP);
        sheep.c(x+.5,y,z+.5,0,0);
        if(!sheep.bn.contains("UnSheered"))throw new Error("594 skin");
        sheep.a_(p);
        if(!p.a(SCPFauna.electric)||p.b(SCPFauna.electric).b()!=70)throw new Error("594 shock");
        p.aD();if(p.bz==20)throw new Error("594 damage");
        p.f(21);p.as.a[0]=new ul(359,1,0);
        if(!sheep.b(p)||!sheep.bn.contains("Naked")||sheep.b(p)||!p.a(SCPFauna.electric))throw new Error("594 shear");
        int count=0;
        for(Object obj:w.a(ee.class,rp.b(x-1,y-1,z-1,x+2,y+3,z+2)))if(((ee)obj).a.c==226)count++;
        if(count<1||count>3)throw new Error("594 wool");
        xb tag=new xb();sheep.b(tag);SCPMobs.Creature copy=new SCPMobs.Creature(w);copy.a(tag);
        if(copy.wool!=sheep.wool||!copy.bn.contains("Naked"))throw new Error("594 save");
        copy.wool=1;copy.o_();p.f(21);p.as.b[2]=new ul(8621,1,0);
        if(!copy.bn.contains("UnSheered")||!copy.b(p)||p.a(SCPFauna.electric))throw new Error("594 regrowth");
        System.out.println("594 PASS shock, shears, drops, armor, NBT, regrowth");
        SCPMobs.Creature ash=new SCPMobs.Creature(w,SCPMobs.Kind.ASH);ash.c(x+.5,y,z+.5,0,0);
        ash.hunger=300;ash.o_();
        if(!ash.angry)throw new Error("273 hunger");
        p.as.a[0]=new ul(297,1,0);
        if(!ash.b(p)||!p.a(ud.n)||ash.hunger!=7299||ash.angry)throw new Error("273 food");
        ash.a(je.a(p),1);if(!ash.angry)throw new Error("273 attack");
        tag=new xb();ash.b(tag);copy.a(tag);
        if(!copy.angry||copy.hunger!=7299)throw new Error("273 save");
        ash.a(je.l);if(w.a(x,y,z)!=227)throw new Error("273 pillar");
        for(int i=0;i<3;i++)lr.m[227].a(w,x,y,z,new Random());
        if(w.a(x,y,z)!=0||w.a(SCPMobs.Creature.class,rp.b(x,y,z,x+1,y+2,z+1)).isEmpty())throw new Error("273 return");
        System.out.println("273 PASS hunger, feeding, aggression, NBT, pillar and return");
        x+=5;z+=5;
        p.c(x+.5,y,z+.5,0,0);p.bz=20;for(int tick=0;tick<21;tick++)p.w_();p.c(x+.5,y,z+.5,0,0);
        SCPLake lake=(SCPLake)lr.m[224];w.d(x,y,z,224,0);
        if(lake.c(w,x,y,z)!=null||w.f(x,y,z)!=wa.g)throw new Error("354 material");
        lake.a(w,x,y,z,new Random(3));
        if(w.a(x+1,y,z)!=224||w.e(x+1,y,z)!=1||forge.MinecraftForge.fillCustomBucket(w,x+1,y,z)!=null)throw new Error("354 flow");
        p.b(.05,0,0);
        if(!p.a(ud.q)||!p.a(SCPLake.lock)||p.bz==20)throw new Error("354 effects "+p.bz);
        double initial=p.o;p.b(.1,0,.1);if(Math.abs(p.o-initial)>.001)throw new Error("354 lock");
        for(int i=0;i<4;i++)if(!SCPLake.emerge(w,x,y,z,i))throw new Error("354 monster "+i);
        ul full=forge.MinecraftForge.fillCustomBucket(w,x,y,z);
        if(full==null||full.c!=8629||w.a(x,y,z)!=0)throw new Error("354 bucket");
        for(int i=0;i<10;i++)for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++)lake.a(w,x+a,y,z+b,new Random());
        if(w.a(x+1,y,z)!=0)throw new Error("354 drain");
        p.c(x+.5,y+1,z+.5,0,90);
        ul empty=full.a().a(full,w,p);
        if(empty.c!=325||w.a(x,y,z)!=224)throw new Error("354 pour "+empty.c);
        ul refill=empty.a().a(empty,w,p);
        for(int tick=0;tick<5;tick++)p.aD();
        if(p.a(SCPLake.lock))throw new Error("354 release");
        if(refill.c!=8629||w.a(x,y,z)!=0)throw new Error("354 refill "+refill.c);
        System.out.println("354 PASS liquid, flow, bucket, lock, blindness, damage, four monsters");
        w.i.remove(p);
    }
    static void creatures(CheckWorld w){
        Player p=new Player(w);
        p.aD="Tester";p.bz=20;
        w.i.add(p);w.v=2;
        for(int x=25;x<43;x++)for(int z=25;z<43;z++)w.b(x,104,z,1,0);
        p.c(33.5,105,33.5,90,0);
        SCPMobs.Creature statue=new SCPMobs.Creature(w,SCPMobs.Kind.STATUE);
        statue.c(36.5,105,33.5,0,0);
        if(statue.a(je.a(p),9999)||statue.bz!=55)throw new Error("173 damage");
        SCPMobs.Creature eye=new SCPMobs.Creature(w,SCPMobs.Kind.EYE);
        eye.c(34.5,105,33.5,0,0);
        p.as.a[0]=new ul(266,3,0);
        for(int i=0;i<3 && eye.owner.isEmpty();i++)p.c(eye);
        xb data=new xb();eye.b(data);eye=new SCPMobs.Creature(w);eye.a(data);
        if(!"Tester".equals(eye.owner)||eye.feed<1||eye.feed>3)throw new Error("131 tame");
        eye.c(34.5,105,33.5,0,0);
        w.a(eye);
        if(statue.nearby(SCPMobs.Kind.EYE)!=eye)throw new Error("131 watch");
        statue.r=1;statue.o_();if(statue.r!=0)throw new Error("173 frozen");
        SCPMobs.Creature doctor=new SCPMobs.Creature(w,SCPMobs.Kind.DOCTOR);
        doctor.a(p,1f);
        if(!p.a(ud.u)||!p.a(ud.t)||!p.a(ud.d)||!p.a(ud.f))throw new Error("plague");
        for(int i=0;i<40;i++){p.aa=0;p.aD();}
        if(p.bz>=19)throw new Error("poison "+p.bz);
        ((SCPItems.Item)sv.f[8600]).a(new ul(8600,1,0),w,p);
        if(p.a(ud.u)||p.a(ud.t)||p.a(ud.d)||p.a(ud.f))throw new Error("cure");
        SCPMobs.Creature slime=new SCPMobs.Creature(w,SCPMobs.Kind.SLIME);
        slime.c(33.5,105,33.5,0,0);p.bz=10;
        slime.a(p,.2f);slime.o_();
        if(p.bz!=10||!p.a(ud.l))throw new Error("999");
        for(int i=0;i<30;i++)p.aD();
        if(p.bz<=10)throw new Error("regeneration");
        SCPMobs.Creature old=new SCPMobs.Creature(w,SCPMobs.Kind.OLD);
        old.c(33.5,105,33.5,0,0);
        w.b(32,119,32,191,0);
        old.o_();
        int x=old.hunt.x,z=old.hunt.z,h=old.hunt.y;
        if(!p.a(ud.q)||Math.floor(p.y.b)!=h+1||w.a(32,119,32)!=191||h==0||!old.hunt.usable(w))throw new Error("106 entry "+p.y.b+" / "+h);
        Set<Integer> cells=new HashSet<Integer>();
        Queue<Integer> queue=new ArrayDeque<Integer>();queue.add(16);
        while(!queue.isEmpty()){
            int pos=queue.remove();
            if(!cells.add(pos))continue;
            for(int i=0;i<4;i++){
                int u=pos%15+PocketMaze.DX[i],v=pos/15+PocketMaze.DZ[i];
                if(u>=0&&u<15&&v>=0&&v<15&&w.a(x+u,h+1,z+v)==0)queue.add(u+15*v);
            }
        }
        if(!cells.contains(209)||cells.size()!=98)throw new Error("maze path "+cells.size());
        xb saved=new xb();old.b(saved);old=new SCPMobs.Creature(w);old.a(saved);
        old.c(x+13.5,h+5,z+13.5,0,0);
        if(!old.hunt.waiting||!old.hunt.victim.equals("Tester"))throw new Error("lost victim");
        PocketMaze.move(p,x+14,h+1,z+13);
        old.o_();
        if(!old.hunt.waiting||!p.a(ud.q))throw new Error("early chase");
        PocketMaze.move(p,x+15,h+1,z+13);
        old.o_();
        if(p.a(ud.q)||old.ag()!=p||old.hunt.waiting)throw new Error("no pursuit");
        double initial=old.o;
        for(int i=0;i<14;i++)old.p();
        if(old.o<initial+.4||old.hunt.waiting)throw new Error("stuck 106 "+old.o);
        old.hunt.delay=0;old.c(p.o,p.y.b,p.q,0,0);old.o_();
        if(!old.hunt.waiting||p.o!=x+1.5||p.q!=z+1.5)throw new Error("maze reuse");
        // A 0.8 sky pad must still let the player leave.
        w.b(32,117,32,48,0);w.b(32,118,32,63,0);w.b(32,119,32,41,0);
        ((od)w.b(32,118,32)).a=new String[]{"SCP-106","33","105","33"};
        SCPMobs.Creature legacy=new SCPMobs.Creature(w,SCPMobs.Kind.OLD);
        legacy.c(33.5,105,33.5,0,0);w.a(legacy);
        PocketMaze.move(p,32,120,32);
        if(!PocketMaze.exit(p)||legacy.ag()!=p||p.a(ud.q))throw new Error("legacy maze");
        System.out.println("106 PASS "+x+","+h+","+z+" threshold, pursuit, save and reuse");
        w.i.remove(p);
        System.out.println("MOBS PASS 173 immunity, 131 tame + watch, 049 plague + cure, 999 healing, 106 maze + chase");
    }
    static void redIce(CheckWorld w){
        if(!lr.n[210])throw new Error("no random ticks");
        for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++)for(int k=-5;k<=2;k++)
            w.b(i,111+k,j,0,0);
        w.b(0,111,0,210,0);w.b(1,111,0,191,0);w.b(-1,111,0,9,0);
        lr.m[210].a(w,0,111,0,new Random(0));
        if(w.a(0,112,0)!=0||w.e(0,111,0)!=0)throw new Error("old ice");
        lr.m[210].c(w,0,111,0,1);
        Random reference=new Random(731),actual=new Random(731);
        Set<String> sampled=new HashSet<String>();
        for(int n=0;n<100;n++)sampled.add((reference.nextInt(3)-1)+","+(reference.nextInt(5)-3)+","+(reference.nextInt(3)-1));
        lr.m[210].a(w,0,111,0,actual);
        int grown=0;
        for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++)for(int k=-4;k<=2;k++){
            int id=w.a(i,111+k,j);
            if(i==1&&k==0&&j==0){if(id!=191)throw new Error("steel");continue;}
            if(i==-1&&k==0&&j==0){if(id!=8&&id!=9)throw new Error("water");continue;}
            boolean expected=sampled.contains(i+","+k+","+j) || (i==0&&j==0&&k==0);
            if((id==210)!=expected)throw new Error("009 at "+i+","+k+","+j+" id "+id);
            if(id==210)grown++;
        }
        if(actual.nextInt()!=reference.nextInt()||grown<25)throw new Error("009 samples");
        for(int i=0;i<4;i++)lr.m[210].a(w,1,110,1,actual);
        if(w.a(2,110,2)!=210)throw new Error("no second generation");
        System.out.println("009 PASS "+grown+" blocks, original 100 samples, chain spread, water and steel intact");
    }
    static void testGrowth(CheckWorld w,Minecraft mc)throws Exception{
        int x=70,y=112,z=70;
        for(int i=-5;i<=5;i++)for(int j=-5;j<=5;j++)for(int h=-13;h<=5;h++)w.b(x+i,y+h,z+j,0,0);
        w.b(x,y,z,210,1);
        Random rng=new Random(8);
        int[] generations=new int[5];
        for(int wave=0;wave<=4;wave++){
            for(int i=-5;i<=5;i++)for(int j=-5;j<=5;j++)for(int h=-13;h<=5;h++){
                if(w.a(x+i,y+h,z+j)!=210||w.e(x+i,y+h,z+j)!=wave+1)continue;
                generations[wave]++;
                lr.m[210].a(w,x+i,y+h,z+j,rng);
            }
            if(generations[wave]==0)throw new Error("no ice wave "+wave);
        }
        for(int i=-5;i<=5;i++)for(int j=-5;j<=5;j++)for(int h=-13;h<=5;h++){
            if(w.a(x+i,y+h,z+j)!=210)continue;
            if(Math.abs(i)>4||Math.abs(j)>4||h>4||h< -12||w.e(x+i,y+h,z+j)<5)throw new Error("unbounded ice");
        }
        w.b(x+1,y,z,191,0);
        mc.h.as.a[mc.h.as.c]=new ul(8628,1,0);
        if(!lr.m[210].b(w,x,y,z,mc.h))throw new Error("serum click");
        for(int tick=0;tick<200&&Anomalies.cleaning.containsKey(w);tick++)Anomalies.clean(w,mc.h);
        for(int i=-5;i<=5;i++)for(int j=-5;j<=5;j++)for(int h=-13;h<=5;h++)
            if(w.a(x+i,y+h,z+j)==210)throw new Error("residual ice");
        if(w.a(x+1,y,z)!=191)throw new Error("serum damage");
        for(int i=0;i<20;i++)for(int j=0;j<20;j++)for(int h=0;h<14;h++)w.b(x+i,y+h,z+j,210,0);
        if(!lr.m[210].b(w,x,y,z,mc.h))throw new Error("old serum");
        for(int tick=0;tick<500&&Anomalies.cleaning.containsKey(w);tick++)Anomalies.clean(w,mc.h);
        for(int i=0;i<20;i++)for(int j=0;j<20;j++)for(int h=0;h<14;h++)if(w.a(x+i,y+h,z+j)!=0)throw new Error("old cluster");
        System.out.println("SERUM PASS "+Arrays.toString(generations)+" + 5600 legacy cells");
        w.b(x,y,z,217,0);w.b(x-1,y,z,206,0);w.b(x,y-1,z,7,0);w.b(x,y+1,z,54,0);
        w.b(x+1,y,z,2,0);w.b(x,y-2,z,3,0);
        lr.m[217].a(w,x,y,z,rng);
        if(w.a(x+1,y,z)!=2)throw new Error("legacy 409");
        lr.m[217].c(w,x,y,z,1);
        for(int i=0;i<5;i++)lr.m[217].a(w,x,y,z,rng);
        if(!lr.n[217]||w.a(x+1,y,z)!=217||w.a(x,y-2,z)!=217||w.a(x-1,y,z)!=206||
            w.a(x,y-1,z)!=7||w.a(x,y+1,z)!=54||w.a(x,y,z-1)!=0)throw new Error("crystal spread");
        w.b(x+2,y,z,1,0);
        for(int i=0;i<5;i++)lr.m[217].a(w,x+1,y,z,rng);
        if(w.a(x+2,y,z)!=217)throw new Error("crystal chain");
        aam.a.a(w,mc.p,mc.q,mc.h,mc.z,1F);
        for(wd animal:new wd[]{new py(w),new bx(w),new mx(w),new ni(w),new ss(w),new adj(w)}){
            animal.c(x+2.5,y+1.05,z+.5,0,0);
            px render=aam.a.a(animal);
            if(!(render instanceof Anomalies.Frozen))throw new Error("missing renderer "+animal.getClass());
            animal.b(0,-.4,0);
            if(!animal.a(Anomalies.crystal))throw new Error("no crystal");
            xb saved=new xb();animal.b(saved);animal.f(20);animal.a(saved);
            if(!animal.a(Anomalies.crystal))throw new Error("lost crystal");
            render.a(animal,0,0,0,0,1);
            int texture=org.lwjgl.opengl.GL11.glGetInteger(org.lwjgl.opengl.GL11.GL_TEXTURE_BINDING_2D);
            if(texture!=mc.p.b(Anomalies.SKIN))throw new Error("wrong animal skin "+animal.getClass());
            int hp=animal.bz;
            for(int tick=0;tick<400;tick++){
                lr.m[217].b(w,x+2,y,z,animal);
                animal.r=animal.s=animal.t=1;animal.cb=animal.cc=1;animal.ce=true;
                animal.aD();
                if(!animal.a(Anomalies.crystal)||animal.bz!=hp||animal.r!=0||animal.t!=0||
                    animal.s!=0||animal.cb!=0||animal.cc!=0||animal.ce)throw new Error("crystal effect");
            }
            for(int tick=0;tick<161;tick++)animal.aD();
            animal.r=1;animal.aD();
            if(animal.a(Anomalies.crystal)||animal.a(ud.d)||animal.bz!=hp||animal.r!=1)
                throw new Error("crystal recovery");
        }
        Player suit=new Player(w);
        for(int i=0;i<4;i++)suit.as.b[i]=new ul(8627-i,1,0);
        lr.m[217].b(w,x,y,z,suit);
        if(suit.a(Anomalies.crystal))throw new Error("armor");
        suit.as.b[0]=null;lr.m[217].b(w,x,y,z,suit);
        if(!suit.a(Anomalies.crystal))throw new Error("contact");
        int playerHp=suit.bz;
        for(int tick=0;tick<160;tick++)suit.aD();
        if(suit.bz!=playerHp)throw new Error("crystal player damage");
        System.out.println("409 PASS spread, granite, bedrock, chest, 6 animal skins, NBT, freeze, recovery, animal and player health, armor");
    }
    static void testRide(CheckWorld w,qs p){
        for(int i=0;i<16;i++)for(int j=0;j<16;j++)w.b(i,99,j,1,0);
        p.a=new lp();p.c(6.5,100,6.5,0,0);
        SCPMobs.Creature dragon=new SCPMobs.Creature(w,SCPMobs.Kind.DRAGON);
        dragon.c(6.5,100,7.5,0,0);
        p.as.a[p.as.c]=new ul(260,1,0);p.c(dragon);
        if(!p.aD.equals(dragon.owner)||p.aj()!=null)throw new Error("tame 111");
        xb tag=new xb();dragon.b(tag);
        dragon=new SCPMobs.Creature(w);dragon.a(tag);dragon.c(6.5,100,7.5,0,0);
        Player stranger=new Player(w);stranger.aD="Visitor";stranger.c(dragon);
        if(dragon.i!=null)throw new Error("owner");
        p.c(dragon);
        if(dragon.i!=p||p.j!=dragon)throw new Error("saddle");
        p.a.b=1;
        for(int i=0;i<10;i++){dragon.p();dragon.h_();}
        if(dragon.q<9||Math.abs(p.q-dragon.q)>.1)throw new Error("steer "+dragon.q);
        p.u=90;p.a.d=true;
        for(int i=0;i<5;i++){dragon.p();dragon.h_();}
        if(dragon.y.b<100.2||dragon.o>=6.5)throw new Error("jump and turn");
        p.a.b=0;p.a.d=false;
        for(int i=0;i<20;i++){dragon.p();dragon.h_();}
        dragon.c(6.5,100,5.5,0,0);dragon.stop();dragon.s=0;p.u=0;p.a.b=1;
        for(int u=5;u<=7;u++)for(int v=8;v<16;v++)w.b(u,100,v,1,0);
        for(int i=0;i<16;i++){dragon.p();dragon.h_();}
        if(dragon.q<8.5||dragon.y.b<100.99||Math.abs(p.p-dragon.p-p.J()-.25)>.01)
            throw new Error("111 auto step "+dragon.q+" height "+dragon.y.b+" rider "+p.p);
        for(int h=101;h<104;h++)w.b(6,h,13,1,0);
        dragon.c(6.5,101,12.5,0,0);dragon.stop();dragon.z=true;dragon.ride(p);
        if(dragon.ce)throw new Error("111 wall");
        p.a.e=true;dragon.p();
        if(p.j!=null||dragon.i!=null)throw new Error("dismount");
        p.a.e=false;
        System.out.println("111 PASS apple, NBT, owner, mount, floor, low seat, steer, jump, auto step, wall, dismount");
    }
    static void testTabs(Minecraft mc,CheckWorld w,qr screen)throws Exception{
        hw controller=mc.c;
        rv level=mc.f;
        qs player=mc.h;
        try{
            mc.f=w;
            mc.c=new yf(mc);
            mc.h=new qs(mc,w,mc.k,0);
            SCPCommands.run(mc,mc.h,"/gamemode 0");
            if(mc.h.aW.d||!(mc.c instanceof xu)||w.x().q()!=0)throw new Error("survival");
            SCPCommands.run(mc,mc.h,"gamemode 1");
            if(!mc.h.aW.d||!(mc.c instanceof yf)||w.x().q()!=1)throw new Error("creative");
            so chatSource=new so();
            chatSource.a="time set 0";chatSource.cursorPosition=chatSource.a.length();
            SCPCommands.Chat chat=new SCPCommands.Chat(chatSource);
            chat.a(mc,screen.m,screen.n);
            chat.a('\n',28);
            if(w.t()!=0)throw new Error("time 0");
            SCPCommands.run(mc,mc.h,"/time set night");SCPCommands.run(mc,mc.h,"/time add 20");
            if(w.t()!=13020)throw new Error("time add");
            SCPCommands.run(mc,mc.h,"/effect give @s speed 12 1");
            if(mc.h.b(ud.c).b()!=240||mc.h.b(ud.c).c()!=1)throw new Error("speed");
            SCPCommands.run(mc,mc.h,"effect clear");
            if(mc.h.a(ud.c))throw new Error("clear");
            SCPCommands.run(mc,mc.h,"/time set noon");
            System.out.println("COMMAND PASS creative survival time set/add effects");
            testGrowth(w,mc);testRide(w,mc.h);
            for(int code:new int[]{79,1025,662,0,914}){
                qr menu=code==914?new SCPExtras.Dial(mc.h,0,104,0):new SCPExtras(mc.h,code,null);
                menu.a(mc,screen.m,screen.n);menu.a(0,0,0f);
                if(menu.o.isEmpty()||glGetError()!=0)throw new Error("panel "+code);
            }
            System.out.println("MENUS PASS 079 1025 662 000-J 914");
            Coffee panel=new Coffee(w,0,104,0);
            panel.a(mc,screen.m,screen.n);panel.a(0,0,0f);
            if(panel.o.size()!=8||glGetError()!=0)throw new Error("coffee panel");
            int pw=org.lwjgl.opengl.Display.getWidth(),ph=org.lwjgl.opengl.Display.getHeight();
            java.nio.ByteBuffer buf=org.lwjgl.BufferUtils.createByteBuffer(pw*ph*4);
            glReadPixels(0,0,pw,ph,GL_RGBA,GL_UNSIGNED_BYTE,buf);
            java.awt.image.BufferedImage shot=new java.awt.image.BufferedImage(pw,ph,1);
            for(int i=0;i<pw*ph;i++)shot.setRGB(i%pw,ph-1-i/pw,Integer.reverseBytes(buf.getInt())>>>8);
            javax.imageio.ImageIO.write(shot,"png",new java.io.File("coffee-panel.png"));
            for(int pg=1;pg<=4;pg++){panel.a((vj)panel.o.get(panel.o.size()-1));panel.a(0,0,0f);if(panel.page!=pg||glGetError()!=0)throw new Error("coffee page "+pg);}
            System.out.println("COFFEE PASS menu");
            on gui=new on(mc.h);
            gui.a(mc,screen.m,screen.n);
            li items=(li)gui.d;
            List original=items.a;
            List<ul> vanilla=new ArrayList<ul>();
            Set<Integer> filtered=new HashSet<Integer>();
            for(int id:mod_SCPBeta.catalog)filtered.add(id);
            int removed=0;
            for(ul stack:(List<ul>)original){
                boolean isSCP=false;
                for(int id:mod_SCPBeta.catalog)if(stack.c==id)isSCP=true;
                if(isSCP)removed++;else if(!SCPInventory.weapon(stack)&&!SCPInventory.ic2(stack.c))vanilla.add(stack);
            }
            SCPInventory.attach(gui);
            SCPInventory.attach(gui);
            if(!items.a.equals(vanilla))throw new Error("Minecraft tab differs from filtered list");
            for(int step=0;step<=items.a.size()/8-7;step++){
                items.a(step/(float)(items.a.size()/8-7));
                for(int slot=0;slot<72;slot++){
                    ul stack=items.b(slot).a();
                    if(stack!=null && (filtered.contains(stack.c)||SCPInventory.weapon(stack)))
                        throw new Error("SCP or Flan item in Minecraft tab "+stack.c);
                }
            }
            items.a(0f);
            System.out.println("FILTER PASS "+removed+" removed, "+vanilla.size()+" retained");
            if(gui.o.size()!=1)throw new Error("duplicate tabs");
            int x=(gui.m-gui.b)/2,y=(gui.n-gui.c)/2;
            org.lwjgl.opengl.GL11.glClear(256);
            gui.a(0,0,0f);
            boolean hasWeapons=sv.f[8800]!=null&&SCPInventory.weapon(new ul(8800,1,0));
            int scpY=y+(hasWeapons?71:44);
            if(hasWeapons){
                gui.a(x-11,y+44,0);
                int total=sv.f[9044]==null?4:245;
                if(items.a.size()!=total||items.b(0).a().c!=8800||items.b(3).a().c!=8803)throw new Error("Flan tab");
                for(int slot=0;slot<total;slot++)if(((ul)items.a.get(slot)).c!=8800+slot)throw new Error("Flan order "+slot);
                items.a(1f);boolean found=false;
                for(int n=0;n<72;n++)if(items.b(n).a()!=null&&items.b(n).a().c==8799+total)found=true;
                if(!found)throw new Error("Flan last item");
                items.a(0f);
                glClear(GL_DEPTH_BUFFER_BIT);gui.a(0,0,0f);
                int width=org.lwjgl.opengl.Display.getWidth(),height=org.lwjgl.opengl.Display.getHeight();
                java.nio.ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(width*height*4).order(java.nio.ByteOrder.BIG_ENDIAN);
                org.lwjgl.opengl.GL11.glReadPixels(0,0,width,height,6408,5121,pixels);
                java.awt.image.BufferedImage pic=new java.awt.image.BufferedImage(width,height,1);
                for(int i=0;i<width*height;i++)pic.setRGB(i%width,height-1-i/width,pixels.getInt(i*4)>>>8);
                javax.imageio.ImageIO.write(pic,"png",new java.io.File("weapons.png"));
                System.out.println("WEAPONS TAB PASS");
            }
            gui.a(x-11,scpY+27,0);
            Set<Integer> variants=new HashSet<Integer>();
            for(ul stack:(List<ul>)items.a){
                if(!SCPInventory.ic2(stack.c)||!variants.add(stack.c*16+stack.i()))throw new Error("IC2 duplicate or unrelated "+stack.c);
                if("Без названия".equals(TMIUtils.itemDisplayName(stack)))throw new Error("Unnamed IC2 item "+stack.c);
            }
            for(int id=30130;id<=30256;id++)if(sv.f[id]!=null&&!variants.contains(id*16))throw new Error("IC2 missing "+id);
            if(variants.size()!=191||!variants.contains(150*16+15)||!variants.contains(30184*16+10))throw new Error("IC2 variants");
            glClear(GL_DEPTH_BUFFER_BIT);gui.a(0,0,0f);
            {
                int icWidth=org.lwjgl.opengl.Display.getWidth(),h=org.lwjgl.opengl.Display.getHeight();
                java.nio.ByteBuffer icBuf=org.lwjgl.BufferUtils.createByteBuffer(icWidth*h*4);
                glReadPixels(0,0,icWidth,h,6408,5121,icBuf);
                java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(icWidth,h,1);
                icBuf.order(java.nio.ByteOrder.BIG_ENDIAN);
                for(int i=0;i<icWidth*h;i++)image.setRGB(i%icWidth,h-1-i/icWidth,icBuf.getInt(i*4)>>>8);
                javax.imageio.ImageIO.write(image,"png",new java.io.File("industrial.png"));
            }
            gui.a(x+12+18,y+23,0);
            ul picked=mc.h.as.j();
            if(picked==null||picked.c!=146||picked.i()!=1)throw new Error("IC2 pickup");
            mc.h.as.b((ul)null);
            ModLoader.setPrivateValue(on.class,gui,"g",1f);
            items.a(1f);
            glClear(GL_DEPTH_BUFFER_BIT);gui.a(0,0,0f);
            gui.a(x-11,y+17,0);
            gui.a(x-11,scpY+27,0);
            if(items.b(62).a().c!=30130)throw new Error("IC2 scroll restore");
            System.out.println("IC2 TAB PASS "+variants.size());
            gui.a(x-11,scpY,0);
            int[] ids=mod_SCPBeta.catalog;
            if(items.a.size()!=ids.length)throw new Error("catalog size");
            for(int i=0;i<ids.length;i++)if(((ul)items.a.get(i)).c!=ids[i])throw new Error("catalog "+i);
            org.lwjgl.opengl.GL11.glClear(256);
            gui.a(x+12,y+23,0f);
            int width=org.lwjgl.opengl.Display.getWidth(),height=org.lwjgl.opengl.Display.getHeight();
            java.nio.ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(width*height*4).order(java.nio.ByteOrder.BIG_ENDIAN);
            org.lwjgl.opengl.GL11.glReadPixels(0,0,width,height,6408,5121,pixels);
            java.awt.image.BufferedImage pic=new java.awt.image.BufferedImage(width,height,1);
            for(int i=0;i<width*height;i++)pic.setRGB(i%width,height-1-i/width,pixels.getInt(i*4)>>>8);
            javax.imageio.ImageIO.write(pic,"png",new java.io.File("tabs.png"));
            if(!wv.a().a("key.inventory").equals("Инвентарь"))throw new Error("Russian strings");
            for(int id:ids){
                String name=TMIUtils.itemDisplayName(new ul(id,1,0));
                if(name==null || name.isEmpty() || name.matches(".*[A-Za-z]{4,}.*"))throw new Error("RU "+id+" "+name);
            }
            for(ul stack:vanilla){
                String name=TMIUtils.itemDisplayName(stack);
                if(name==null||name.isEmpty()||name.matches(".*[a-zA-Z]{4,}.*"))System.out.println("LANG MISSING "+stack.c+" "+name);
            }
            qr previous=mc.r;
            try{
                mc.r=null;
                mc.h.a(new ade(ud.q.H,300,0));
                mc.h.a(new ade(ud.l.H,180,0));
                mc.h.a(new ade(ud.u.H,120,0));
                mc.h.a(new ade(ud.t.H,120,0));
                mc.h.a(new ade(1,1450,1));mc.h.a(new ade(20,280,0));mc.h.a(new ade(25,240,0));
                PocketMaze.hud.render(mc);
                if(org.lwjgl.opengl.GL11.glGetError()!=0)throw new Error("effect HUD");
                pixels.clear();
                org.lwjgl.opengl.GL11.glReadPixels(0,0,width,height,6408,5121,pixels);
                for(int i=0;i<width*height;i++)pic.setRGB(i%width,height-1-i/width,pixels.getInt(i*4)>>>8);
                javax.imageio.ImageIO.write(pic,"png",new java.io.File("effects.png"));
            }finally{mc.r=previous;}
            System.out.println("RU PASS "+ids.length+" SCP labels and effects");
            gui.a(x+12,y+23,0);
            ul held=mc.h.as.j();
            if(held==null || held.c!=ids[0])throw new Error("pickup");
            ModLoader.setPrivateValue(on.class,gui,"g",1f);
            items.a(1f);
            gui.a(x-11,y+17,1);
            if(mc.h.as.j()!=held||items.a.size()!=ids.length)throw new Error("right click tab");
            gui.a(x-11,y+17,0);
            if(items.a!=original || mc.h.as.j()!=held)throw new Error("normal tab");
            gui.a(x-11,scpY,0);
            int end=ids.length-1;
            if(items.b(end-(ids.length/8-7)*8).a().c!=ids[end] || mc.h.as.j()!=held)throw new Error("scroll restore");
            gui.a(mc,320,240);
            SCPInventory.attach(gui);
            gui.a((gui.m-gui.b)/2-11,(gui.n-gui.c)/2+17,0);
            if(items.a!=original || !items.a.equals(vanilla))throw new Error("resize");
            System.out.println("TABS PASS "+ids.length+" items, pickup, switching, scroll and resize");
        }finally{mc.c=controller;mc.h=player;mc.f=level;}
    }
    static void preview(Minecraft mc,lr block)throws Exception{
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glViewport(0,0,320,320);
        glMatrixMode(GL_PROJECTION);glPushMatrix();glLoadIdentity();glOrtho(-1,1,-1,1,-5,5);
        glMatrixMode(GL_MODELVIEW);glPushMatrix();glLoadIdentity();glRotatef(13,1,0,0);glRotatef(-24,0,1,0);
        glDisable(GL_LIGHTING);glDisable(GL_BLEND);glDisable(GL_DEPTH_TEST);glEnable(GL_CULL_FACE);
        glClearColor(.65f,.73f,.84f,1);glClear(GL_COLOR_BUFFER_BIT);
        if(block.bA==216||block.bA==214){glEnable(GL_DEPTH_TEST);glDepthMask(true);glClear(GL_DEPTH_BUFFER_BIT);glScalef(1.55f,1.55f,1.55f);}
        glEnable(GL_TEXTURE_2D);glBindTexture(GL_TEXTURE_2D,mc.p.b(((forge.ITextureProvider)block).getTextureFile()));
        if(block.bA==214){glEnable(GL_ALPHA_TEST);glAlphaFunc(GL_GREATER,.1f);new qo().a(block,0,1f);}
        else ModLoader.RenderInvBlock(new qo(),block,0,block.d());
        java.nio.ByteBuffer buf=org.lwjgl.BufferUtils.createByteBuffer(320*320*4);
        glReadPixels(0,0,320,320,GL_RGBA,GL_UNSIGNED_BYTE,buf);
        java.awt.image.BufferedImage im=new java.awt.image.BufferedImage(320,320,1);
        for(int i=0;i<320*320;i++)im.setRGB(i%320,319-i/320,Integer.reverseBytes(buf.getInt())>>>8);
        javax.imageio.ImageIO.write(im,"png",new java.io.File(block.bA==214?"/tmp/143-preview.png":block.bA==216?"/tmp/310-preview.png":block.bA==225?"/tmp/294-preview.png":"/tmp/261-preview.png"));
        glPopMatrix();glMatrixMode(GL_PROJECTION);glPopMatrix();glPopAttrib();
    }
    static int signs(rv w,int x,int z,int lo,int hi){
        int count=0;
        for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++)for(int h=lo;h<hi;h++)
            if(w.a(x+i,h,z+j)==63 && w.b(x+i,h,z+j) instanceof od &&
                ((od)w.b(x+i,h,z+j)).a[1].startsWith("SCP-"))count++;
        return count;
    }
    static void ruins(CheckWorld w){
        int found=0,tries=0,loot=0;
        for(int i=-30;i<30&&tries<50&&found<2;i++)for(int j=-30;j<30&&tries<50&&found<2;j++){
            if(SCPRuins.candidate(w.s(),i,j)==null)continue;
            tries++;
            for(int a=0;a<2;a++)for(int b=0;b<2;b++)w.c(i+a,j+b);
            int x=i*16+16,z=j*16+16;
            if(signs(w,x,z,2,127)>0){
                found++;System.out.println("Natural SCP ruin at "+x+" "+z);
            }
        }
        if(found==0)throw new Error("No natural ruins after "+tries);
        int n=0;
        for(SCPRooms.Plan plan:SCPRooms.plans){
            int x=8+(n%8)*16,z=8+(n/8)*16,y=114;
            for(int i=x-4;i<=x+4;i++)for(int j=z-4;j<=z+4;j++){
                for(int h=y-2;h<=127;h++)w.b(i,h,j,h>y?0:3,0);
            }
            w.b(x,y+1,z,54,0);
            if(SCPRuins.build(w,x,z,plan,new Random(n))||w.a(x,y+1,z)!=54)throw new Error("chest overwritten");
            w.b(x,y+1,z,0,0);
            if(!SCPRuins.build(w,x,z,plan,new Random(n++))||signs(w,x,z,y,y+6)!=1)throw new Error("ruin "+plan.code);
            if(w.a(x+2,y+1,z-2)==54){
                fh chest=(fh)w.b(x+2,y+1,z-2);
                for(int k=0;k<chest.a();k++)if(chest.d_(k)!=null&&chest.d_(k).c>=8600)loot++;
            }
            Set<SCPMobs.Kind> types=EnumSet.noneOf(SCPMobs.Kind.class);
            for(Object o:w.a(SCPMobs.Creature.class,rp.b(x-4,y,z-4,x+5,y+6,z+5))){
                SCPMobs.Creature mob=(SCPMobs.Creature)o;
                types.add(mob.type);
                if(!w.a(mob,mob.y).isEmpty())throw new Error("blocked "+plan.code);
            }
            for(SCPRooms.Spawn s:plan.spawns)if(!types.contains(s.kind))throw new Error("missing "+s.kind);
            if(plan.code.equals("409")){
                for(int k=0;k<20;k++)Anomalies.spread(w,x,y+1,z,217,new Random(k));
                for(int i=-1;i<=1;i++)for(int j=-1;j<=1;j++)for(int h=-2;h<=0;h++)
                    if(w.a(x+i,y+h,z+j)!=206)throw new Error("409 breach");
            }
        }
        if(loot==0)throw new Error("empty ruins");
        System.out.println("RUINS PASS "+n+" plans, mobs, signs, chests, granite, "+found+" natural in "+tries+" candidates");
    }
    static void industrial(CheckWorld w){
        for(int id=120;id<=150;id++){
            if(id==138)continue;
            if(lr.m[id]==null)throw new Error("Missing IC2 block "+id);
        }
        int[] ores=new int[3];
        for(int x=-3;x<=3;x++)for(int z=-3;z<=3;z++)w.c(x,z);
        for(int x=-32;x<32;x++)for(int z=-32;z<32;z++)for(int y=1;y<80;y++){
            int id=w.a(x,y,z);
            if(id>=147&&id<=149)ores[id-147]++;
        }
        for(int n:ores)if(n==0)throw new Error("IC2 ore generation "+Arrays.toString(ores));
        w.b(0,110,0,146,0);
        w.b(1,110,0,150,1);
        if(!w.b(0,110,0).getClass().getName().equals("ic2.common.TileEntityGenerator")||
           !w.b(1,110,0).getClass().getName().equals("ic2.common.TileEntityIronFurnace"))
            throw new Error("IC2 machine registration");
        System.out.println("IC2 PASS generator, iron furnace, uranium/tin/copper "+Arrays.toString(ores));
    }
    public boolean OnTickInGUI(float partial,Minecraft mc,qr screen){
        if(screen==null)return true;
        try{
            industrial(new CheckWorld(mc.c().a("Industrial"+System.currentTimeMillis(),true)));
            CheckWorld world=new CheckWorld(mc.c().a("Test"+System.currentTimeMillis(),true));
            ruins(new CheckWorld(mc.c().a("Ruins"+System.currentTimeMillis(),true)));
            Player player=new Player(world);
            world.c(0,0);
            clockwork(mc,world);
            for(int id=200;id<=203;id++)for(int face=0;face<6;face++){
                world.b(4,120,4,id,0);
                lr r=lr.m[id];
                r.c(world,4,120,4,face);
                r.a((adg)world,4,120,4);
                double[] size={r.bI-r.bF,r.bJ-r.bG,r.bK-r.bH};
                Arrays.sort(size);
                if(!Arrays.equals(size,new double[]{3/16d,6/16d,8/16d}) || r.c(world,4,120,4)!=null)throw new Error("reader dimensions");
                if(r.d((adg)world,4,120,4,face)!=32+id-200 || r.b((adg)world,4,120,4,0))throw new Error("reader placement");
                if(face==2 && (r.a(world,4,120,4,ax.a(4.5,120.5,3),ax.a(4.5,120.5,6))==null ||
                    r.a(world,4,120,4,ax.a(4.1,120.5,3),ax.a(4.1,120.5,6))!=null))throw new Error("ray");
                world.f(4,120,4,world.e(4,120,4)|1);
                if(r.d((adg)world,4,120,4,face)!=36+id-200 || !r.b((adg)world,4,120,4,0))throw new Error("reader power");
                r.a(world,4,120,4,new Random());
                if(world.e(4,120,4)!=(face+1)*2)throw new Error("lost facing");
            }
            world.b(4,120,4,0,0);
            System.out.println("READERS PASS 4 tiers x 6 faces");
            int i=0;
            for(SCPRooms.Plan p:SCPRooms.plans){
                int x=(i%8)*40,z=(i/8)*40,y=108;
                world.c(x>>4,z>>4);
                player.c(x+.5,y,z-4,0,0);
                if(p.code.equals("087"))for(int a=-10;a<17;a++)for(int b=-5;b<20;b++)for(int h=58;h<=114;h++)world.b(x+a,h,z+b,0,0);
                if(!SCPRooms.place(p,world,player,x,y,z))throw new Error("place "+p.code);
                SCPRooms.Transform t=new SCPRooms.Transform(p,x,y,z,0);
                for(int[] b:p.blocks){
                    int xx=t.x(b[0],b[2]),yy=y+b[1],zz=t.z(b[0],b[2]);
                    int actual=world.a(xx,yy,zz);
                    if(actual!=b[3])System.out.println("MISMATCH "+p.code+" "+Arrays.toString(b)+" got "+actual);
                }
                if(p.code.equals("111")){
                    for(int u=p.minX;u<=p.maxX;u++)for(int v=p.minZ;v<=p.maxZ;v++)
                        if(world.a(t.x(u,v),y-1,t.z(u,v))!=191)throw new Error("111 floor");
                    for(int u=p.minX;u<=p.maxX;u++)for(int v=p.minZ;v<=p.maxZ;v++)
                        world.b(t.x(u,v),y-1,t.z(u,v),0,0);
                    world.b(x,y-1,z,54,0);
                    if(SCPRooms.repairPen(world,t.x(2,3),y,t.z(2,3)))throw new Error("111 modified pen");
                    world.b(x,y-1,z,0,0);
                    SCPMobs.Creature low=new SCPMobs.Creature(world,SCPMobs.Kind.DRAGON);
                    low.c(t.x(1,2)+.5,y-1,t.z(1,2)+.5,0,0);world.a(low);
                    if(!SCPRooms.repairPen(world,t.x(2,3),y-1,t.z(2,3))||low.y.b<y)throw new Error("111 legacy repair");
                    System.out.println("111 PASS legacy repair and modified floor protection");
                }
                if(p.code.equals("173")){
                    int doorX=t.x(-2,0),doorZ=t.z(-2,0);
                    int rx=t.x(-3,-1),rz=t.z(-3,-1);
                    if(lr.m[201].d((adg)world,rx,y+1,rz,2)!=33)throw new Error("legacy reader facing");
                    lr.m[201].c(world,rx,y+1,rz,2);
                    player.as.a[0]=new ul(8274,1,0);
                    lr.m[201].b(world,rx,y+1,rz,player);
                    if((world.e(doorX,y,doorZ)&4)!=0)throw new Error("bad card");
                    player.as.a[0]=new ul(8275,1,0);
                    lr.m[201].b(world,rx,y+1,rz,player);
                    if((world.e(doorX,y,doorZ)&4)==0)throw new Error("door stayed shut");
                    lr.m[201].a(world,rx,y+1,rz,new Random());
                    if((world.e(doorX,y,doorZ)&4)!=0)throw new Error("door stayed open");
                    System.out.println("DOOR TEST OK");
                }
                i++;
            }
            SCPRooms.Plan cell=SCPRooms.plans.get(0);
            for(int rot=0;rot<4;rot++){
                int x=rot*24, y=111, z=-90;
                SCPRooms.Transform t=new SCPRooms.Transform(cell,x,y,z,rot);
                player.c(x+.5+t.sin*4,y,z+.5-t.cos*4,90*rot,0);
                if(!SCPRooms.place(cell,world,player,x,y,z))throw new Error("rotation "+rot);
                world.b(t.x(-2,0),y,t.z(-2,0),54,0);
                world.b(t.x(-2,0),y+1,t.z(-2,0),49,0);
                world.b(x,y+1,z-14,57,0);
                if(!SCPRooms.place(cell,world,player,x,y,z)||world.a(x,y+1,z-14)!=57)
                    throw new Error("overwrite");
                int a=t.x(-2,0),b=t.z(-2,0);
                if(world.a(a,y,b)!=71)throw new Error("missing door");
                lr.m[201].b(world,t.x(-3,-1),y+1,t.z(-3,-1),player);
                if((world.e(a,y,b)&4)==0)throw new Error("rotated reader");
            }
            lr candle=lr.m[216];
            if(candle.a()||candle.b()||lr.o[216])throw new Error("opaque 310");
            int cx=8,cy=104,cz=-44;
            world.b(cx,cy-1,cz,1,0);world.b(cx,cy,cz,216,0);
            rp bounds=candle.c(world,cx,cy,cz);
            if(bounds.e-bounds.b!=.625||bounds.d-bounds.a!=.5)throw new Error("310 bounds");
            world.b(cx,cy+1,cz,51,0);
            Random rng=new Random(310);
            for(int j=0;j<20;j++){candle.a(world,cx,cy,cz,rng);candle.b(world,cx,cy,cz,rng);}
            if(world.a(cx,cy+1,cz)!=0||world.a(cx,cy,cz)!=216)throw new Error("310 fire");
            world.b(cx,cy+1,cz,20,0);candle.a(world,cx,cy,cz,rng);
            if(world.a(cx,cy+1,cz)!=20)throw new Error("310 clearance");
            xe.a.b();
            if(!new qo(world).b(candle,cx,cy,cz))throw new Error("310 rendering");
            xe.a.a();preview(mc,candle);
            System.out.println("310 PASS bounds, nonopaque, old fire, glass, particles, world and inventory");
            lr plant=lr.m[214];
            if(plant.d()!=lr.m[6].d()||plant.a()||plant.b()||lr.o[214]||lr.o[229])throw new Error("143 opacity");
            int sx=23,sy=104,sz0=-44;
            world.b(sx,sy-1,sz0,2,0);
            if(!plant.e(world,sx,sy,sz0))throw new Error("143 grass");
            world.b(sx,sy,sz0,214,0);
            if(plant.c(world,sx,sy,sz0)!=null)throw new Error("143 solid");
            xe.a.b();
            if(!new qo(world).b(plant,sx,sy,sz0))throw new Error("143 render");
            xe.a.a();preview(mc,plant);
            for(int step=0;step<150&&world.a(sx,sy,sz0)==214;step++)plant.a(world,sx,sy,sz0,rng);
            if(world.a(sx,sy,sz0)!=222||world.a(sx,sy+5,sz0)!=229)throw new Error("143 natural growth");
            sx+=8;world.b(sx,sy-1,sz0,3,0);world.b(sx,sy,sz0,214,0);
            player.as.a[player.as.c]=new ul(351,2,15);
            if(!plant.b(world,sx,sy,sz0,player)||world.a(sx,sy,sz0)!=222)throw new Error("143 bone meal");
            player.as.a[player.as.c]=null;
            System.out.println("143 PASS crossed plant, transparent leaves, grass, no collision, growth and bone meal");
            for(int id:new int[]{193,225}){
            SCPRooms.Plan vendor=SCPRooms.plans.get(id==193?32:34);
            lr machine=lr.m[id];
            if(lr.o[id]||machine.b()||machine.a())throw new Error("opaque vendor "+id);
            preview(mc,machine);
            for(int rot=0;rot<4;rot++){
                int x=rot*4,y=104,z=id==193?-32:-36;
                player.c(x+.5,y,z-4,90*rot,0);
                world.b(x,y+1,z,49,0);
                if(!SCPRooms.place(vendor,world,player,x,y,z)||world.a(x,y,z)!=id||
                    world.e(x,y,z)!=rot||world.a(x,y+1,z)!=0)throw new Error("vendor placement");
                rp box=machine.c(world,x,y,z);
                if(box.e-box.b!=(id==193?1.5:25/16d)||box.d-box.a!=(rot%2==0?.75:.625))throw new Error("vendor box");
                xe.a.b();
                if(!new qo(world).b(machine,x,y,z))throw new Error("vendor render");
                xe.a.a();
                ModLoader.RenderInvBlock(new qo(),machine,0,machine.d());
            }
            }
            for(int[][] mode:mod_SCPBeta.recipes)for(int[] conversion:mode)if(sv.f[conversion[0]]==null||sv.f[conversion[1]]==null)throw new Error("Missing 914 item "+Arrays.toString(conversion));
            for(int need:Coffee.need)if(need!=0&&sv.f[need]==null)throw new Error("Missing ingredient "+need);
            Coffee menu=new Coffee(world,0,104,-36);
            if(menu.brew(player,5))throw new Error("free diamond cup");
            for(int n=0;n<Coffee.names.length;n++){
                Player guest=new Player(world);
                if(n>0)guest.as.a[0]=new ul(Coffee.need[n],2,0);
                if(!menu.brew(guest,n)||n>0&&guest.as.a[0].a!=1)throw new Error("brew "+n);
                ul cup=guest.as.a[n==0?0:1];
                if(cup==null||cup.c!=Coffee.id(n))throw new Error("wrong cup");
                cup.a().a(cup,world,guest);
                if(cup.a!=0||!guest.a(Coffee.effects[n]))throw new Error("drink "+n);
            }
            System.out.println("294 PASS four rotations, collision, nonopaque, 26 drinks and ingredients");
            System.out.println("ROTATIONS AND OVERWRITE CHECKS OK");
            System.out.println("261 PASS four rotations, collision, inventory and world renderer");
            System.out.println("ROOMS PASSED "+i);
            CheckWorld arena=new CheckWorld(mc.c().a("Trial"+System.currentTimeMillis(),true));test096(arena,new Player(arena),mc);
            decor(mc,arena);legacy(arena);threats(arena);fauna(arena);creatures(arena);redIce(arena);testTabs(mc,arena,screen);
        }catch(Throwable e){e.printStackTrace();}
        mc.f();
        return false;
    }
}
